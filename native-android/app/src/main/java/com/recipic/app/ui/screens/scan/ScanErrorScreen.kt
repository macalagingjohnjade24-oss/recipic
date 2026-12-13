package com.recipic.app.ui.screens.scan

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.recipic.app.data.scan.ClassifiedScanError
import com.recipic.app.data.scan.ScanFailureKind
import com.recipic.app.i18n.RecipicStrings
import com.recipic.app.ui.components.RecipicButton
import com.recipic.app.ui.components.RecipicButtonVariant
import com.recipic.app.ui.components.RecipicCalloutCard
import com.recipic.app.ui.components.RecipicIconName
import com.recipic.app.ui.components.RecipicInnerTopBar
import com.recipic.app.ui.components.RecipicListRow
import com.recipic.app.ui.components.RecipicScreenShell
import com.recipic.app.ui.components.RecipicStateCard
import com.recipic.app.ui.theme.RecipicSpacing

/**
 * Exact Figma Non-Food (2:38), Unclear (2:40), Analysis / Network Error (2:42),
 * and Scan Troubleshooting (2:3458) screens in Light & Dark modes.
 *
 * Preserves the selected image on network/API failures so Retry reuses the same scan photo & scanId.
 */
@Composable
fun ScanErrorScreen(
    mode: String, // "non_food" | "unclear" | "error" | "troubleshooting"
    error: ClassifiedScanError?,
    hasPreservedPhoto: Boolean,
    strings: RecipicStrings,
    onRetrySamePhoto: () -> Unit,
    onOpenCamera: () -> Unit,
    onChooseAnotherUri: (Uri) -> Unit,
    onEnterManually: () -> Unit,
    onOpenDiagnosticMode: (String) -> Unit,
    onReturnToScan: () -> Unit,
    onReturnHome: () -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val isTroubleshooting = mode == "troubleshooting"

    val pickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            onChooseAnotherUri(uri)
        }
    }

    fun launchGalleryPicker() {
        pickerLauncher.launch(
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

    val effectiveKind = when {
        isTroubleshooting -> null
        mode == "non_food" -> ScanFailureKind.NON_FOOD
        mode == "unclear" -> ScanFailureKind.UNCLEAR
        else -> error?.kind ?: ScanFailureKind.UPSTREAM_ERROR
    }

    val eyebrow: String
    val title: String
    val description: String
    val canRetrySamePhoto: Boolean
    val allowManualEntry: Boolean

    when (effectiveKind) {
        null -> {
            eyebrow = strings.troubleshootEyebrow
            title = strings.troubleshootTitle
            description = strings.troubleshootSub
            canRetrySamePhoto = false
            allowManualEntry = false
        }
        ScanFailureKind.NON_FOOD -> {
            eyebrow = strings.statusNonFoodEyebrow
            title = strings.statusNonFoodTitle
            description = error?.safeMessage?.takeIf { it.isNotBlank() } ?: strings.statusNonFoodDesc
            canRetrySamePhoto = false
            allowManualEntry = false
        }
        ScanFailureKind.UNCLEAR -> {
            eyebrow = strings.statusUnclearEyebrow
            title = strings.statusUnclearTitle
            description = error?.safeMessage?.takeIf { it.isNotBlank() } ?: strings.statusUnclearDesc
            canRetrySamePhoto = false
            allowManualEntry = true
        }
        ScanFailureKind.NETWORK_UNAVAILABLE -> {
            eyebrow = strings.statusNetworkEyebrow
            title = strings.statusNetworkTitle
            description = strings.statusNetworkDesc
            canRetrySamePhoto = hasPreservedPhoto
            allowManualEntry = true
        }
        ScanFailureKind.TIMEOUT -> {
            eyebrow = strings.statusTimeoutEyebrow
            title = strings.statusTimeoutTitle
            description = strings.statusTimeoutDesc
            canRetrySamePhoto = hasPreservedPhoto
            allowManualEntry = true
        }
        ScanFailureKind.RATE_LIMITED -> {
            eyebrow = strings.statusRateLimitEyebrow
            title = strings.statusRateLimitTitle
            description = strings.statusRateLimitDesc
            canRetrySamePhoto = hasPreservedPhoto
            allowManualEntry = true
        }
        ScanFailureKind.AI_NOT_CONFIGURED -> {
            eyebrow = strings.statusConfigEyebrow
            title = strings.statusConfigTitle
            description = strings.statusConfigDesc
            canRetrySamePhoto = hasPreservedPhoto
            allowManualEntry = true
        }
        ScanFailureKind.INVALID_IMAGE -> {
            eyebrow = strings.statusInvalidEyebrow
            title = strings.statusInvalidTitle
            description = error?.safeMessage?.takeIf { it.isNotBlank() } ?: strings.statusInvalidDesc
            canRetrySamePhoto = false
            allowManualEntry = true
        }
        ScanFailureKind.UPSTREAM_ERROR -> {
            eyebrow = strings.statusErrorEyebrow
            title = strings.statusErrorTitle
            description = error?.safeMessage?.takeIf { it.isNotBlank() } ?: strings.statusErrorDesc
            canRetrySamePhoto = hasPreservedPhoto
            allowManualEntry = true
        }
    }

    val primaryLabel = when {
        isTroubleshooting -> strings.troubleshootStartAgain
        effectiveKind == ScanFailureKind.NON_FOOD -> strings.statusUploadAnother
        effectiveKind == ScanFailureKind.UNCLEAR -> strings.retakePhoto
        canRetrySamePhoto -> strings.statusTryAgain
        else -> strings.retakePhoto
    }

    val primaryAction: () -> Unit = {
        when {
            isTroubleshooting -> onReturnToScan()
            effectiveKind == ScanFailureKind.NON_FOOD -> onOpenCamera()
            effectiveKind == ScanFailureKind.UNCLEAR -> onOpenCamera()
            canRetrySamePhoto -> onRetrySamePhoto()
            else -> onOpenCamera()
        }
    }

    RecipicScreenShell(
        topBar = {
            RecipicInnerTopBar(
                title = strings.statusHeader,
                onBack = onBack,
            )
        },
        bottomControls = {
            RecipicButton(
                label = primaryLabel,
                onClick = primaryAction,
            )
            if (!isTroubleshooting) {
                RecipicButton(
                    label = strings.chooseAnotherPhoto,
                    variant = RecipicButtonVariant.Quiet,
                    onClick = ::launchGalleryPicker,
                )
                if (allowManualEntry) {
                    RecipicButton(
                        label = strings.statusEnterManually,
                        variant = RecipicButtonVariant.Quiet,
                        onClick = onEnterManually,
                    )
                }
                RecipicButton(
                    label = if (effectiveKind == ScanFailureKind.UPSTREAM_ERROR ||
                        effectiveKind == ScanFailureKind.NETWORK_UNAVAILABLE
                    ) {
                        strings.statusReturnHome
                    } else {
                        strings.statusReturnScan
                    },
                    variant = RecipicButtonVariant.Quiet,
                    onClick = if (effectiveKind == ScanFailureKind.UPSTREAM_ERROR ||
                        effectiveKind == ScanFailureKind.NETWORK_UNAVAILABLE
                    ) {
                        onReturnHome
                    } else {
                        onReturnToScan
                    },
                )
            }
        },
    ) {
        RecipicStateCard(
            icon = RecipicIconName.Alert,
            eyebrow = eyebrow,
            title = title,
            description = description,
        )

        if (isTroubleshooting) {
            Column(
                verticalArrangement = Arrangement.spacedBy(RecipicSpacing.sm),
                modifier = Modifier.fillMaxWidth(),
            ) {
                RecipicListRow(
                    title = strings.troubleshootNoFood,
                    subtitle = strings.troubleshootNoFoodSub,
                    leadingIcon = RecipicIconName.Scan,
                    onClick = { onOpenDiagnosticMode("non_food") },
                )
                RecipicListRow(
                    title = strings.troubleshootUnclear,
                    subtitle = strings.troubleshootUnclearSub,
                    leadingIcon = RecipicIconName.Image,
                    onClick = { onOpenDiagnosticMode("unclear") },
                )
                RecipicListRow(
                    title = strings.troubleshootNetwork,
                    subtitle = strings.troubleshootNetworkSub,
                    leadingIcon = RecipicIconName.Alert,
                    onClick = { onOpenDiagnosticMode("error") },
                )
                RecipicListRow(
                    title = strings.troubleshootPermissions,
                    subtitle = strings.troubleshootPermissionsSub,
                    leadingIcon = RecipicIconName.Settings,
                    onClick = ::openAppSettings,
                )
            }
        } else {
            RecipicCalloutCard(
                icon = RecipicIconName.Camera,
                title = strings.statusTipTitle,
                description = strings.statusTipDesc,
            )
        }
    }
}
