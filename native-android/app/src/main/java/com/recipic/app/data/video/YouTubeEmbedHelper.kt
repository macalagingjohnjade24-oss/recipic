package com.recipic.app.data.video

import com.recipic.app.data.model.YouTubeVideoItem
import com.recipic.app.data.remote.ApiErrorResponseDto
import com.recipic.app.data.remote.BackendNotConfiguredException
import com.recipic.app.data.remote.VideoSearchResponseDto
import com.recipic.app.data.remote.YouTubeVideoDto
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.io.IOException
import java.net.ConnectException
import java.net.NoRouteToHostException
import java.net.SocketTimeoutException
import java.net.URI
import java.net.URLEncoder
import java.net.UnknownHostException

enum class YouTubeEmbedErrorKind {
    INVALID_ID,
    EMBED_DISABLED,
    UNAVAILABLE,
    AGE_RESTRICTED,
    NETWORK,
    PLAYBACK_ERROR,
}

enum class VideoSearchFailureKind {
    NETWORK_UNAVAILABLE,
    TIMEOUT,
    QUOTA_EXCEEDED,
    NOT_CONFIGURED,
    UPSTREAM_ERROR,
}

data class ClassifiedVideoError(
    val kind: VideoSearchFailureKind,
    val httpStatus: Int? = null,
    val safeMessage: String,
)

data class ParsedVideoSearchResult(
    val query: String,
    val dish: String?,
    val searchUrl: String,
    val apiConfigured: Boolean,
    val cached: Boolean,
    val videos: List<YouTubeVideoItem>,
)

/**
 * Pure JVM-testable YouTube video ID validation, DTO parsing, safe Android WebView IFrame
 * HTML construction, embed URL allowlisting, and error classification.
 */
object YouTubeEmbedHelper {

    const val YOUTUBE_EMBED_ORIGIN = "https://com.recipic.app"
    private val VIDEO_ID_REGEX = Regex("^[a-zA-Z0-9_-]{11}$")
    private val HEX_COLOR_REGEX = Regex("^#[0-9a-fA-F]{3,8}$")

    fun isValidVideoId(videoId: String?): Boolean {
        val clean = videoId?.trim() ?: return false
        return VIDEO_ID_REGEX.matches(clean)
    }

    fun buildWatchUrl(videoId: String): String {
        val clean = videoId.trim()
        require(isValidVideoId(clean)) { "Invalid YouTube video ID" }
        return "https://www.youtube.com/watch?v=$clean"
    }

    fun buildSearchUrl(query: String): String {
        val clean = query.trim().ifEmpty { "Filipino cooking tutorial" }
        val encoded = URLEncoder.encode(clean, "UTF-8")
        return "https://www.youtube.com/results?search_query=$encoded"
    }

    fun buildEmbedUrl(videoId: String): String {
        val clean = videoId.trim()
        require(isValidVideoId(clean)) { "Invalid YouTube video ID" }
        val encodedOrigin = URLEncoder.encode(YOUTUBE_EMBED_ORIGIN, "UTF-8")
        return "https://www.youtube.com/embed/$clean" +
            "?enablejsapi=1&autoplay=0&controls=1&rel=0&playsinline=1&fs=1&modestbranding=1&origin=$encodedOrigin"
    }

    /**
     * Generates a self-contained HTML shell wrapping the official YouTube IFrame Player API
     * for a validated 11-character video ID. Uses strict-origin-when-cross-origin referrer policy
     * (required on Android WebView to prevent YouTube Error 153) and disables autoplay (`autoplay=0`).
     * Communicates strictly read-only playback readiness/state/error events via `window.RecipicYouTubeBridge`.
     */
    fun buildEmbedHtml(videoId: String, backgroundHex: String = "#000000"): String {
        val clean = videoId.trim()
        if (!isValidVideoId(clean)) return ""
        val embedUrl = buildEmbedUrl(clean)
        val safeBg = if (HEX_COLOR_REGEX.matches(backgroundHex)) backgroundHex else "#000000"

        return """
            <!DOCTYPE html>
            <html lang="en">
            <head>
              <meta charset="utf-8" />
              <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no" />
              <meta name="referrer" content="strict-origin-when-cross-origin" />
              <style>
                * { box-sizing: border-box; margin: 0; padding: 0; }
                html, body { width: 100%; height: 100%; overflow: hidden; background: $safeBg; }
                iframe { position: fixed; top: 0; left: 0; width: 100%; height: 100%; border: 0; display: block; }
              </style>
            </head>
            <body>
              <iframe
                id="yt-player"
                src="$embedUrl"
                title="YouTube cooking video player"
                referrerpolicy="strict-origin-when-cross-origin"
                allow="autoplay; encrypted-media; fullscreen; picture-in-picture"
                allowfullscreen
              ></iframe>
              <script>
                (function () {
                  function notifyReady() {
                    try { if (window.RecipicYouTubeBridge) window.RecipicYouTubeBridge.onPlayerReady(); } catch (e) {}
                  }
                  function notifyError(code) {
                    try { if (window.RecipicYouTubeBridge) window.RecipicYouTubeBridge.onPlayerError(Number(code) || 0); } catch (e) {}
                  }
                  function notifyState(state) {
                    try { if (window.RecipicYouTubeBridge) window.RecipicYouTubeBridge.onPlayerStateChange(Number(state)); } catch (e) {}
                  }
                  window.onYouTubeIframeAPIReady = function () {
                    try {
                      new YT.Player('yt-player', {
                        events: {
                          onReady: function () { notifyReady(); },
                          onError: function (ev) { notifyError(ev && ev.data); },
                          onStateChange: function (ev) { notifyState(ev && ev.data); }
                        }
                      });
                    } catch (e) {}
                  };
                  var tag = document.createElement('script');
                  tag.src = 'https://www.youtube.com/iframe_api';
                  tag.async = true;
                  var first = document.getElementsByTagName('script')[0];
                  if (first && first.parentNode) first.parentNode.insertBefore(tag, first);
                  else document.head.appendChild(tag);
                })();
              </script>
            </body>
            </html>
        """.trimIndent()
    }

    fun classifyEmbedErrorCode(code: Int): YouTubeEmbedErrorKind = when (code) {
        2 -> YouTubeEmbedErrorKind.INVALID_ID
        100 -> YouTubeEmbedErrorKind.UNAVAILABLE
        101, 150, 153 -> YouTubeEmbedErrorKind.EMBED_DISABLED
        5 -> YouTubeEmbedErrorKind.PLAYBACK_ERROR
        else -> YouTubeEmbedErrorKind.PLAYBACK_ERROR
    }

    /**
     * Restricts top-level WebView navigation strictly to our local embed origin and official
     * YouTube embed domains so tapping links inside the player cannot hijack the WebView.
     */
    fun isAllowedTopFrameUrl(rawUrl: String?): Boolean {
        val url = rawUrl?.trim()?.takeIf { it.isNotEmpty() } ?: return false
        if (url == "about:blank") return true
        val uri = runCatching { URI(url) }.getOrNull() ?: return false
        val scheme = uri.scheme?.lowercase() ?: return false
        if (scheme != "https") return false
        val host = uri.host?.lowercase() ?: return false
        val path = uri.path.orEmpty()
        return when (host) {
            "com.recipic.app" -> true
            "www.youtube.com", "youtube.com", "m.youtube.com", "www.youtube-nocookie.com" ->
                path.startsWith("/embed/") || path.startsWith("/iframe_api") || path.startsWith("/s/player/")
            else -> false
        }
    }

    private val DECIMAL_ENTITY_REGEX = Regex("&#(\\d{1,7});")
    private val HEX_ENTITY_REGEX = Regex("&#x([0-9a-fA-F]{1,6});")

    /**
     * Decodes HTML entities commonly returned by YouTube Data API v3 snippets
     * (e.g., `&amp;`, `&#39;`, `&quot;`, and numeric emoji code points like `&#127477;&#127469;`).
     */
    fun decodeHtmlEntities(raw: String): String {
        if (!raw.contains('&')) return raw
        val decodedNumeric = DECIMAL_ENTITY_REGEX.replace(raw) { match ->
            val cp = match.groupValues[1].toIntOrNull()
            if (cp != null && Character.isValidCodePoint(cp)) String(Character.toChars(cp)) else match.value
        }
        val decodedHex = HEX_ENTITY_REGEX.replace(decodedNumeric) { match ->
            val cp = match.groupValues[1].toIntOrNull(16)
            if (cp != null && Character.isValidCodePoint(cp)) String(Character.toChars(cp)) else match.value
        }
        return decodedHex
            .replace("&quot;", "\"")
            .replace("&apos;", "'")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&nbsp;", " ")
            .replace("&amp;", "&")
    }

    fun parseVideoDto(dto: YouTubeVideoDto): YouTubeVideoItem? {
        val id = dto.videoId.trim()
        val title = decodeHtmlEntities(dto.title.trim())
        val channel = decodeHtmlEntities(dto.channelName.trim())
        if (!isValidVideoId(id) || title.isEmpty() || channel.isEmpty()) return null

        val safeThumb = dto.thumbnailUrl?.trim()?.takeIf {
            it.startsWith("https://") &&
                (it.contains("ytimg.com") || it.contains("ggpht.com") || it.contains("youtube.com"))
        }
        val watchUrl = buildWatchUrl(id)

        return YouTubeVideoItem(
            videoId = id,
            title = title,
            description = decodeHtmlEntities(dto.description?.trim().orEmpty()),
            channelName = channel,
            thumbnailUrl = safeThumb,
            duration = dto.duration?.trim()?.takeIf { it.isNotEmpty() },
            publishedAt = dto.publishedAt?.trim()?.takeIf { it.isNotEmpty() },
            embeddable = dto.embeddable ?: true,
            ageRestricted = dto.ageRestricted ?: false,
            url = watchUrl,
        )
    }

    fun parseSearchResponse(dto: VideoSearchResponseDto): ParsedVideoSearchResult {
        val seenIds = mutableSetOf<String>()
        val validVideos = dto.videos.mapNotNull { item ->
            val parsed = parseVideoDto(item) ?: return@mapNotNull null
            if (seenIds.add(parsed.videoId)) parsed else null
        }
        return ParsedVideoSearchResult(
            query = dto.query.trim(),
            dish = dto.dish?.trim()?.takeIf { it.isNotEmpty() },
            searchUrl = dto.searchUrl.trim().takeIf { it.startsWith("https://") }
                ?: buildSearchUrl(dto.query),
            apiConfigured = dto.apiConfigured,
            cached = dto.cached,
            videos = validVideos,
        )
    }

    fun classifyThrowable(throwable: Throwable, json: Json): ClassifiedVideoError {
        if (throwable is BackendNotConfiguredException) {
            return ClassifiedVideoError(
                kind = VideoSearchFailureKind.NOT_CONFIGURED,
                safeMessage = throwable.userMessage,
            )
        }
        if (throwable is HttpException) {
            val status = throwable.code()
            val bodyText = runCatching { throwable.response()?.errorBody()?.string() }.getOrNull()
            val parsed = bodyText?.let { raw ->
                runCatching { json.decodeFromString<ApiErrorResponseDto>(raw) }.getOrNull()
            }
            val code = parsed?.code?.trim()?.uppercase()
            val msg = sanitizeMessage(parsed?.error)
            return when {
                status == 429 || code == "YOUTUBE_QUOTA_EXCEEDED" || code == "RATE_LIMITED" ->
                    ClassifiedVideoError(
                        kind = VideoSearchFailureKind.QUOTA_EXCEEDED,
                        httpStatus = status,
                        safeMessage = msg ?: "YouTube search quota is temporarily exceeded. You can still search YouTube directly.",
                    )
                status == 504 || code == "TIMEOUT" ->
                    ClassifiedVideoError(
                        kind = VideoSearchFailureKind.TIMEOUT,
                        httpStatus = status,
                        safeMessage = msg ?: "YouTube took too long to respond. Please try again.",
                    )
                code == "YOUTUBE_NOT_CONFIGURED" ->
                    ClassifiedVideoError(
                        kind = VideoSearchFailureKind.NOT_CONFIGURED,
                        httpStatus = status,
                        safeMessage = "YouTube video search is not configured on the backend right now.",
                    )
                else ->
                    ClassifiedVideoError(
                        kind = VideoSearchFailureKind.UPSTREAM_ERROR,
                        httpStatus = status,
                        safeMessage = msg ?: "Couldn't load cooking videos right now. Please try again.",
                    )
            }
        }

        return when (throwable) {
            is SocketTimeoutException -> ClassifiedVideoError(
                kind = VideoSearchFailureKind.TIMEOUT,
                safeMessage = "Video search timed out. Check your connection and tap Retry.",
            )
            is UnknownHostException,
            is ConnectException,
            is NoRouteToHostException,
            is IOException,
            -> ClassifiedVideoError(
                kind = VideoSearchFailureKind.NETWORK_UNAVAILABLE,
                safeMessage = "Couldn't reach the Recipic backend for cooking videos. Check your connection and retry.",
            )
            else -> ClassifiedVideoError(
                kind = VideoSearchFailureKind.UPSTREAM_ERROR,
                safeMessage = "Couldn't load cooking videos right now. Please try again.",
            )
        }
    }

    private fun sanitizeMessage(raw: String?): String? {
        val text = raw?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        val low = text.lowercase()
        val sensitive = listOf("api_key", "apikey", ".env", "youtube_api_key", "stack", "exception")
        if (sensitive.any { low.contains(it) }) return null
        return text.take(220)
    }
}
