package com.recipic.app.ui.screens.video

import android.annotation.SuppressLint
import android.graphics.Color
import android.util.Log
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.recipic.app.data.model.YouTubeVideoItem
import com.recipic.app.data.video.YouTubeEmbedErrorKind
import com.recipic.app.data.video.YouTubeEmbedHelper
import com.recipic.app.i18n.RecipicStrings
import com.recipic.app.ui.components.RecipicButton
import com.recipic.app.ui.components.RecipicButtonVariant
import com.recipic.app.ui.components.RecipicCalloutCard
import com.recipic.app.ui.components.RecipicIconName
import com.recipic.app.ui.components.RecipicInnerTopBar
import com.recipic.app.ui.components.RecipicScreenShell
import com.recipic.app.ui.components.RecipicStateCard
import com.recipic.app.ui.theme.RecipicRadius
import com.recipic.app.ui.theme.RecipicSpacing
import com.recipic.app.ui.theme.RecipicTheme
import kotlinx.coroutines.delay

/**
 * In-app YouTube embedded video player screen.
 *
 * Security & policy guarantees:
 * - Hosts ONLY the official YouTube IFrame Player API (`https://www.youtube.com/embed/{videoId}`)
 *   for strictly validated 11-character video IDs.
 * - Disables autoplay (`autoplay=0`), preserves native YouTube controls & branding, restricts
 *   top-frame navigation via [YouTubeEmbedHelper.isAllowedTopFrameUrl], and disables file/content
 *   WebView access.
 * - Exposes a single narrow read-only status bridge (`onPlayerReady`, `onPlayerError`, `onPlayerStateChange`).
 * - Releases the WebView cleanly on screen exit and pauses on Activity `ON_PAUSE`.
 * - Preserves the single visible external action button labeled "Watch on YouTube".
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun VideoPlayerScreen(
    video: YouTubeVideoItem?,
    requestedVideoId: String,
    strings: RecipicStrings,
    onBack: () -> Unit,
) {
    val colors = RecipicTheme.colors
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val cleanId = (video?.videoId ?: requestedVideoId).trim()
    val validId = YouTubeEmbedHelper.isValidVideoId(cleanId)

    val initialError: YouTubeEmbedErrorKind? = when {
        !validId -> YouTubeEmbedErrorKind.INVALID_ID
        video?.embeddable == false -> YouTubeEmbedErrorKind.EMBED_DISABLED
        video?.ageRestricted == true -> YouTubeEmbedErrorKind.AGE_RESTRICTED
        else -> null
    }

    var playerError by remember(cleanId) { mutableStateOf(initialError) }
    var isLoading by remember(cleanId) { mutableStateOf(initialError == null) }
    var playerReady by remember(cleanId) { mutableStateOf(false) }
    var ytStateCode by remember(cleanId) { mutableIntStateOf(-1) } // 1=playing, 2=paused, 3=buffering, 0=ended
    var reloadNonce by remember(cleanId) { mutableIntStateOf(0) }
    var externalLaunchError by remember(cleanId) { mutableStateOf<String?>(null) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    // Timeout guard in case YouTube iframe fails to load over a stalled connection
    LaunchedEffect(cleanId, playerError, reloadNonce) {
        if (playerError != null || !validId) return@LaunchedEffect
        isLoading = true
        playerReady = false
        delay(20_000L)
        if (!playerReady && isLoading) {
            isLoading = false
            playerError = YouTubeEmbedErrorKind.NETWORK
        }
    }

    // Proper Android WebView lifecycle management
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> webViewRef?.onPause()
                Lifecycle.Event.ON_RESUME -> webViewRef?.onResume()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            webViewRef?.let { wv ->
                runCatching {
                    wv.stopLoading()
                    wv.onPause()
                    wv.loadUrl("about:blank")
                    wv.removeJavascriptInterface("RecipicYouTubeBridge")
                    wv.destroy()
                }
            }
            webViewRef = null
        }
    }

    val errorDescription = when (playerError) {
        YouTubeEmbedErrorKind.INVALID_ID -> strings.playerErrorInvalidId
        YouTubeEmbedErrorKind.EMBED_DISABLED -> strings.playerErrorEmbedDisabled
        YouTubeEmbedErrorKind.UNAVAILABLE -> strings.playerErrorUnavailable
        YouTubeEmbedErrorKind.AGE_RESTRICTED -> strings.playerErrorAgeRestricted
        YouTubeEmbedErrorKind.NETWORK,
        YouTubeEmbedErrorKind.PLAYBACK_ERROR,
        null,
        -> strings.playerErrorNetwork
    }

    val playbackStatusLabel = when {
        playerError != null -> null
        isLoading -> strings.playerLoading
        ytStateCode == 1 -> strings.playerPlaying
        ytStateCode == 2 -> strings.playerPaused
        else -> strings.playerReady
    }

    RecipicScreenShell(
        topBar = {
            RecipicInnerTopBar(
                title = strings.playerHeader,
                onBack = onBack,
            )
        },
        bottomControls = {
            if (validId) {
                RecipicButton(
                    label = strings.watchOnYouTube,
                    icon = RecipicIconName.Play,
                    onClick = {
                        externalLaunchError = null
                        val opened = openExternalYouTubeVideo(context, cleanId)
                        if (!opened) {
                            externalLaunchError = strings.playerOpenExternalError
                        }
                    },
                )
            }
            RecipicButton(
                label = strings.back,
                variant = RecipicButtonVariant.Quiet,
                onClick = onBack,
            )
        },
    ) {
        val playerShape = RoundedCornerShape(RecipicRadius.card)

        if (playerError != null) {
            RecipicStateCard(
                icon = RecipicIconName.Alert,
                eyebrow = strings.videosGuideBadge,
                title = strings.videosErrorTitle,
                description = errorDescription,
            ) {
                if (playerError == YouTubeEmbedErrorKind.NETWORK || playerError == YouTubeEmbedErrorKind.PLAYBACK_ERROR) {
                    RecipicButton(
                        label = strings.chatErrorRetry,
                        variant = RecipicButtonVariant.Secondary,
                        onClick = {
                            playerError = null
                            isLoading = true
                            reloadNonce++
                        },
                    )
                }
            }
        } else {
            val embedHtml = remember(cleanId) {
                YouTubeEmbedHelper.buildEmbedHtml(cleanId, "#111111")
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(playerShape)
                    .background(androidx.compose.ui.graphics.Color(0xFF111111))
                    .border(1.dp, colors.line, playerShape),
            ) {
                AndroidView(
                    factory = { ctx ->
                        WebView(ctx).apply {
                            layoutParams = ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT,
                            )
                            setBackgroundColor(Color.parseColor("#111111"))
                            settings.apply {
                                javaScriptEnabled = true
                                domStorageEnabled = true
                                mediaPlaybackRequiresUserGesture = false
                                loadsImagesAutomatically = true
                                allowFileAccess = false
                                allowContentAccess = false
                                cacheMode = WebSettings.LOAD_DEFAULT
                                mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                            }
                            webChromeClient = WebChromeClient()
                            webViewClient = object : WebViewClient() {
                                override fun shouldOverrideUrlLoading(
                                    view: WebView?,
                                    request: WebResourceRequest?,
                                ): Boolean {
                                    if (request == null) return true
                                    // Allow YouTube's internal subframes; block top-frame escapes
                                    if (!request.isForMainFrame) return false
                                    return !YouTubeEmbedHelper.isAllowedTopFrameUrl(request.url?.toString())
                                }

                                override fun onPageFinished(view: WebView?, url: String?) {
                                    isLoading = false
                                }

                                override fun onReceivedError(
                                    view: WebView?,
                                    request: WebResourceRequest?,
                                    error: WebResourceError?,
                                ) {
                                    if (request?.isForMainFrame == true) {
                                        isLoading = false
                                        playerError = YouTubeEmbedErrorKind.NETWORK
                                    }
                                }
                            }

                            val bridge = object {
                                @JavascriptInterface
                                fun onPlayerReady() {
                                    Log.i("RecipicPlayer", "YouTube IFrame ready videoId=$cleanId")
                                    post {
                                        playerReady = true
                                        isLoading = false
                                    }
                                }

                                @JavascriptInterface
                                fun onPlayerError(code: Int) {
                                    Log.w("RecipicPlayer", "YouTube IFrame error videoId=$cleanId code=$code")
                                    post {
                                        isLoading = false
                                        playerError = YouTubeEmbedHelper.classifyEmbedErrorCode(code)
                                    }
                                }

                                @JavascriptInterface
                                fun onPlayerStateChange(state: Int) {
                                    Log.i("RecipicPlayer", "YouTube IFrame state videoId=$cleanId state=$state")
                                    post {
                                        ytStateCode = state
                                        if (state == 1 || state == 2 || state == 5) {
                                            playerReady = true
                                            isLoading = false
                                        }
                                    }
                                }
                            }
                            addJavascriptInterface(bridge, "RecipicYouTubeBridge")

                            loadDataWithBaseURL(
                                YouTubeEmbedHelper.YOUTUBE_EMBED_ORIGIN,
                                embedHtml,
                                "text/html",
                                "utf-8",
                                null,
                            )
                            webViewRef = this
                        }
                    },
                    update = { wv ->
                        val taggedNonce = wv.tag as? Int
                        if (taggedNonce != reloadNonce) {
                            wv.tag = reloadNonce
                            if (taggedNonce != null) {
                                wv.loadDataWithBaseURL(
                                    YouTubeEmbedHelper.YOUTUBE_EMBED_ORIGIN,
                                    embedHtml,
                                    "text/html",
                                    "utf-8",
                                    null,
                                )
                            }
                        }
                    },
                    modifier = Modifier.fillMaxSize(),
                )

                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(32.dp),
                        strokeWidth = 3.dp,
                        color = colors.orange,
                    )
                }
            }
        }

        // Real YouTube metadata + live player status badge
        Column(
            verticalArrangement = Arrangement.spacedBy(RecipicSpacing.sm),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = strings.videosGuideBadge,
                    style = RecipicTheme.typography.eyebrow,
                    color = colors.accent,
                )
                if (playbackStatusLabel != null) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(RecipicRadius.chip))
                            .background(if (ytStateCode == 1) colors.tint else colors.surface)
                            .border(
                                1.dp,
                                if (ytStateCode == 1) colors.orange else colors.line,
                                RoundedCornerShape(RecipicRadius.chip),
                            )
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                    ) {
                        Text(
                            text = playbackStatusLabel,
                            style = RecipicTheme.typography.meta,
                            color = if (ytStateCode == 1) colors.accent else colors.sub,
                        )
                    }
                }
            }

            if (video != null) {
                Text(
                    text = video.title,
                    style = RecipicTheme.typography.sectionTitle,
                    color = colors.ink,
                )
                val channelMeta = listOfNotNull(
                    video.channelName.takeIf { it.isNotBlank() },
                    video.duration?.takeIf { it.isNotBlank() },
                ).joinToString("  ·  ")
                if (channelMeta.isNotBlank()) {
                    Text(
                        text = channelMeta,
                        style = RecipicTheme.typography.subtitle,
                        color = colors.sub,
                    )
                }
                if (video.description.isNotBlank()) {
                    Text(
                        text = video.description,
                        style = RecipicTheme.typography.body,
                        color = colors.sub,
                    )
                }
            }
        }

        if (!externalLaunchError.isNullOrBlank()) {
            RecipicCalloutCard(
                icon = RecipicIconName.Alert,
                title = strings.watchOnYouTube,
                description = externalLaunchError.orEmpty(),
            )
        }
    }
}
