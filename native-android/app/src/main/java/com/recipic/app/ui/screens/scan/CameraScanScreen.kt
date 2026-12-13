package com.recipic.app.ui.screens.scan

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.recipic.app.i18n.RecipicStrings
import com.recipic.app.ui.components.RecipicButton
import com.recipic.app.ui.components.RecipicButtonVariant
import com.recipic.app.ui.components.RecipicDialog
import com.recipic.app.ui.components.RecipicIcon
import com.recipic.app.ui.components.RecipicIconName
import com.recipic.app.ui.components.RecipicInnerTopBar
import com.recipic.app.ui.components.RecipicScreenShell
import com.recipic.app.ui.components.RecipicStateCard
import com.recipic.app.ui.theme.RecipicRadius
import com.recipic.app.ui.theme.RecipicSpacing
import com.recipic.app.ui.theme.RecipicTheme

/**
 * Exact Figma Camera screen (Section 04 — AI Food Scanning, nodes 2:26 Light / 2:27 Dark).
 * Uses native CameraX (ProcessCameraProvider + Preview + ImageCapture) with proper lifecycle
 * release, flash control, front/back lens toggle, gallery picker shortcut, and permission dialogs.
 */
@Composable
fun CameraScanScreen(
    strings: RecipicStrings,
    isPersistingPhoto: Boolean,
    createTempCaptureFile: () -> Pair<String, java.io.File>,
    onPhotoCaptured: (scanId: String, uri: Uri) -> Unit,
    onGalleryPhotoPicked: (Uri) -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val colors = RecipicTheme.colors

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var hasRequestedOnce by rememberSaveable { mutableStateOf(false) }
    var isPermanentlyDenied by rememberSaveable { mutableStateOf(false) }
    var showPermissionDialog by rememberSaveable { mutableStateOf(false) }

    var lensFacing by rememberSaveable { mutableIntStateOf(CameraSelector.LENS_FACING_BACK) }
    var flashEnabled by rememberSaveable { mutableStateOf(false) }
    var hasFlashUnit by remember { mutableStateOf(false) }
    var isCapturing by remember { mutableStateOf(false) }
    var cameraErrorMessage by remember { mutableStateOf<String?>(null) }

    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }
    var boundCamera by remember { mutableStateOf<Camera?>(null) }
    val previewView = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
        }
    }

    // Re-check camera permission when returning from Android App Settings
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val granted = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.CAMERA,
                ) == PackageManager.PERMISSION_GRANTED
                hasCameraPermission = granted
                if (granted) {
                    isPermanentlyDenied = false
                    showPermissionDialog = false
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasCameraPermission = granted
        hasRequestedOnce = true
        if (!granted) {
            val activity = context.findActivity()
            val canAskAgain = activity != null &&
                ActivityCompat.shouldShowRequestPermissionRationale(
                    activity,
                    Manifest.permission.CAMERA,
                )
            isPermanentlyDenied = !canAskAgain
            showPermissionDialog = true
        } else {
            isPermanentlyDenied = false
            showPermissionDialog = false
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            onGalleryPhotoPicked(uri)
        }
    }

    // Ask camera permission once automatically on first visit if not granted yet
    LaunchedEffect(Unit) {
        if (!hasCameraPermission && !hasRequestedOnce) {
            hasRequestedOnce = true
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    // Bind CameraX Preview + ImageCapture whenever permission or lensFacing changes, and release on exit
    DisposableEffect(hasCameraPermission, lensFacing, lifecycleOwner) {
        if (!hasCameraPermission) {
            return@DisposableEffect onDispose {}
        }

        val providerFuture = ProcessCameraProvider.getInstance(context)
        var activeProvider: ProcessCameraProvider? = null
        val mainExecutor = ContextCompat.getMainExecutor(context)

        providerFuture.addListener(
            {
                try {
                    val provider = providerFuture.get()
                    activeProvider = provider
                    val selector = CameraSelector.Builder()
                        .requireLensFacing(lensFacing)
                        .build()

                    val previewUseCase = Preview.Builder().build().also {
                        it.surfaceProvider = previewView.surfaceProvider
                    }
                    val captureUseCase = ImageCapture.Builder()
                        .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                        .setFlashMode(
                            if (flashEnabled) ImageCapture.FLASH_MODE_ON else ImageCapture.FLASH_MODE_OFF
                        )
                        .build()

                    provider.unbindAll()
                    val camera = provider.bindToLifecycle(
                        lifecycleOwner,
                        selector,
                        previewUseCase,
                        captureUseCase,
                    )
                    boundCamera = camera
                    imageCapture = captureUseCase
                    hasFlashUnit = camera.cameraInfo.hasFlashUnit()
                    if (!hasFlashUnit) {
                        flashEnabled = false
                    }
                    cameraErrorMessage = null
                } catch (err: Exception) {
                    Log.e("RecipicCameraX", "CameraX bind failed: ${err.message}")
                    cameraErrorMessage = strings.cameraErrorDesc
                }
            },
            mainExecutor,
        )

        onDispose {
            runCatching { activeProvider?.unbindAll() }
            boundCamera = null
            imageCapture = null
        }
    }

    // Keep ImageCapture flash mode synced with toggle button
    LaunchedEffect(flashEnabled, imageCapture) {
        imageCapture?.flashMode = if (flashEnabled && hasFlashUnit) {
            ImageCapture.FLASH_MODE_ON
        } else {
            ImageCapture.FLASH_MODE_OFF
        }
    }

    fun openGalleryPicker() {
        photoPickerLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    fun openAppSettings() {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", context.packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    fun capturePhoto() {
        val capture = imageCapture ?: return
        if (isCapturing || isPersistingPhoto) return
        isCapturing = true
        val (scanId, tempFile) = createTempCaptureFile()
        val outputOptions = ImageCapture.OutputFileOptions.Builder(tempFile).build()

        capture.takePicture(
            outputOptions,
            ContextCompat.getMainExecutor(context),
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                    isCapturing = false
                    val savedUri = outputFileResults.savedUri ?: Uri.fromFile(tempFile)
                    onPhotoCaptured(scanId, savedUri)
                }

                override fun onError(exception: ImageCaptureException) {
                    isCapturing = false
                    runCatching { tempFile.delete() }
                    Log.e("RecipicCameraX", "Photo capture failed code=${exception.imageCaptureError}")
                    cameraErrorMessage = strings.cameraErrorDesc
                }
            },
        )
    }

    // Permission-denied or Camera-error fallback view (never loops system permission prompts)
    if (!hasCameraPermission || cameraErrorMessage != null) {
        RecipicScreenShell(
            topBar = {
                RecipicInnerTopBar(
                    title = strings.scanFood,
                    onBack = onBack,
                )
            },
            bottomControls = {
                if (!hasCameraPermission) {
                    RecipicButton(
                        label = if (isPermanentlyDenied) strings.openSettings else strings.grantCameraPermission,
                        onClick = {
                            if (isPermanentlyDenied) {
                                openAppSettings()
                            } else {
                                permissionLauncher.launch(Manifest.permission.CAMERA)
                            }
                        },
                    )
                } else {
                    RecipicButton(
                        label = strings.statusTryAgain,
                        onClick = {
                            cameraErrorMessage = null
                            lensFacing = CameraSelector.LENS_FACING_BACK
                        },
                    )
                }
                RecipicButton(
                    label = strings.scanUploadGallery,
                    variant = RecipicButtonVariant.Quiet,
                    icon = RecipicIconName.Image,
                    onClick = ::openGalleryPicker,
                )
            },
        ) {
            RecipicStateCard(
                icon = RecipicIconName.Camera,
                eyebrow = strings.scanEyebrow,
                title = if (!hasCameraPermission) strings.cameraPermissionTitle else strings.cameraErrorTitle,
                description = when {
                    !hasCameraPermission && isPermanentlyDenied -> strings.cameraPermissionPermanentDesc
                    !hasCameraPermission -> strings.cameraPermissionDesc
                    else -> cameraErrorMessage ?: strings.cameraErrorDesc
                },
            )
        }

        if (showPermissionDialog && !hasCameraPermission) {
            RecipicDialog(
                title = strings.cameraPermissionTitle,
                body = if (isPermanentlyDenied) {
                    strings.cameraPermissionPermanentDesc
                } else {
                    strings.cameraPermissionDesc
                },
                confirmLabel = if (isPermanentlyDenied) strings.openSettings else strings.grantCameraPermission,
                dismissLabel = strings.notNow,
                onConfirm = {
                    showPermissionDialog = false
                    if (isPermanentlyDenied) {
                        openAppSettings()
                    } else {
                        permissionLauncher.launch(Manifest.permission.CAMERA)
                    }
                },
                onDismiss = { showPermissionDialog = false },
            )
        }
        return
    }

    // Live CameraX viewfinder layout matching Figma 2:26 / 2:27
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) {
            AndroidView(
                factory = { previewView },
                modifier = Modifier.fillMaxSize(),
            )

            // Top gradient scrim + Close & Flash buttons
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0x99000000), Color.Transparent)
                        )
                    )
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(41.dp)
                        .clip(CircleShape)
                        .background(Color(0xA6141414))
                        .clickable(role = Role.Button, onClick = onBack),
                ) {
                    RecipicIcon(
                        name = RecipicIconName.Close,
                        size = 20.dp,
                        tint = Color.White,
                        contentDescription = strings.back,
                    )
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(41.dp)
                        .clip(CircleShape)
                        .background(
                            if (flashEnabled && hasFlashUnit) colors.orange else Color(0xA6141414)
                        )
                        .clickable(
                            enabled = hasFlashUnit,
                            role = Role.Button,
                            onClick = { flashEnabled = !flashEnabled },
                        ),
                ) {
                    RecipicIcon(
                        name = RecipicIconName.Flash,
                        size = 20.dp,
                        tint = if (hasFlashUnit) Color.White else Color.White.copy(alpha = 0.4f),
                        contentDescription = "Flash",
                    )
                }
            }

            // Center viewfinder reticle + dark pill hint
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(28.dp),
                modifier = Modifier.align(Alignment.Center),
            ) {
                RecipicIcon(
                    name = RecipicIconName.Scan,
                    size = 220.dp,
                    tint = Color.White.copy(alpha = 0.92f),
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(RecipicRadius.chip))
                        .background(Color(0xC8141414))
                        .padding(horizontal = 20.dp, vertical = 9.dp),
                ) {
                    Text(
                        text = strings.cameraHint,
                        style = RecipicTheme.typography.meta,
                        color = Color.White,
                    )
                }
            }
        }

        // Bottom camera controls deck (matches Figma 2:26 Light / 2:27 Dark)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.bg)
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 18.dp),
        ) {
            // Left: Gallery shortcut
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(RecipicRadius.control))
                    .background(colors.surface)
                    .border(1.dp, colors.line, RoundedCornerShape(RecipicRadius.control))
                    .clickable(
                        enabled = !isCapturing && !isPersistingPhoto,
                        role = Role.Button,
                        onClick = ::openGalleryPicker,
                    ),
            ) {
                RecipicIcon(
                    name = RecipicIconName.Image,
                    size = 22.dp,
                    tint = colors.ink,
                    contentDescription = strings.scanUploadGallery,
                )
            }

            // Center: Orange Shutter button
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(66.dp)
                    .clip(CircleShape)
                    .border(2.5.dp, colors.orange, CircleShape)
                    .padding(5.dp)
                    .clip(CircleShape)
                    .background(colors.orange)
                    .clickable(
                        enabled = !isCapturing && !isPersistingPhoto,
                        role = Role.Button,
                        onClick = ::capturePhoto,
                    ),
            ) {
                if (isCapturing || isPersistingPhoto) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.5.dp,
                        color = Color.White,
                    )
                }
            }

            // Right: Switch front/back camera
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(RecipicRadius.control))
                    .background(colors.surface)
                    .border(1.dp, colors.line, RoundedCornerShape(RecipicRadius.control))
                    .clickable(
                        enabled = !isCapturing && !isPersistingPhoto,
                        role = Role.Button,
                        onClick = {
                            lensFacing = if (lensFacing == CameraSelector.LENS_FACING_BACK) {
                                flashEnabled = false
                                CameraSelector.LENS_FACING_FRONT
                            } else {
                                CameraSelector.LENS_FACING_BACK
                            }
                        },
                    ),
            ) {
                RecipicIcon(
                    name = RecipicIconName.Rotate,
                    size = 22.dp,
                    tint = colors.ink,
                    contentDescription = "Switch camera",
                )
            }
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
