package com.recipic.app.data.repository

import android.util.Log
import com.recipic.app.data.model.LanguageCode
import com.recipic.app.data.model.YouTubeVideoItem
import com.recipic.app.data.remote.RecipicApiService
import com.recipic.app.data.video.ClassifiedVideoError
import com.recipic.app.data.video.ParsedVideoSearchResult
import com.recipic.app.data.video.YouTubeEmbedHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.util.concurrent.ConcurrentHashMap

data class VideoSearchOutcome(
    val result: ParsedVideoSearchResult? = null,
    val error: ClassifiedVideoError? = null,
    val latencyMs: Long = 0L,
)

/**
 * Fetches real YouTube cooking tutorials exclusively via the Express backend (`GET /api/videos/search`),
 * validates every video ID/thumbnail/channel, and applies a bounded 10-minute session cache so
 * identical searches conserve YouTube Data API v3 quota.
 */
class VideoRepository(
    private val apiService: RecipicApiService,
    private val json: Json,
) {
    private data class CacheEntry(
        val expiresAtMs: Long,
        val result: ParsedVideoSearchResult,
    )

    private val sessionCache = ConcurrentHashMap<String, CacheEntry>()
    private val knownVideosById = ConcurrentHashMap<String, YouTubeVideoItem>()

    fun findCachedVideoById(videoId: String): YouTubeVideoItem? = knownVideosById[videoId.trim()]

    fun rememberVideo(video: YouTubeVideoItem) {
        if (YouTubeEmbedHelper.isValidVideoId(video.videoId)) {
            knownVideosById[video.videoId] = video
        }
    }

    suspend fun searchCookingVideos(
        query: String? = null,
        dish: String? = null,
        maxResults: Int = 6,
        language: LanguageCode = LanguageCode.EN,
        forceRefresh: Boolean = false,
    ): VideoSearchOutcome = withContext(Dispatchers.IO) {
        val cleanQuery = query?.replace(Regex("\\s+"), " ")?.trim()?.takeIf { it.isNotEmpty() }
        val cleanDish = dish?.replace(Regex("\\s+"), " ")?.trim()?.takeIf { it.isNotEmpty() }
        val effectiveTerm = cleanQuery ?: cleanDish
        if (effectiveTerm.isNullOrBlank()) {
            return@withContext VideoSearchOutcome(
                result = ParsedVideoSearchResult(
                    query = "",
                    dish = null,
                    searchUrl = YouTubeEmbedHelper.buildSearchUrl("Filipino cooking tutorial"),
                    apiConfigured = true,
                    cached = false,
                    videos = emptyList(),
                )
            )
        }

        val clampedMax = maxResults.coerceIn(1, 10)
        val cacheKey = "${effectiveTerm.lowercase()}::${cleanDish.orEmpty().lowercase()}::$clampedMax::${language.code}"
        val now = System.currentTimeMillis()
        if (!forceRefresh) {
            val hit = sessionCache[cacheKey]
            if (hit != null && hit.expiresAtMs > now) {
                hit.result.videos.forEach { rememberVideo(it) }
                return@withContext VideoSearchOutcome(
                    result = hit.result.copy(cached = true),
                    latencyMs = 0L,
                )
            }
        }

        val t0 = System.currentTimeMillis()
        try {
            val dto = apiService.searchVideos(
                query = cleanQuery,
                dish = cleanDish,
                maxResults = clampedMax,
                language = language.code,
            )
            val latencyMs = System.currentTimeMillis() - t0
            val parsed = YouTubeEmbedHelper.parseSearchResponse(dto)
            parsed.videos.forEach { rememberVideo(it) }

            if (sessionCache.size > MAX_CACHE_SIZE) {
                sessionCache.clear()
            }
            sessionCache[cacheKey] = CacheEntry(
                expiresAtMs = System.currentTimeMillis() + SESSION_CACHE_TTL_MS,
                result = parsed,
            )
            Log.i(TAG, "YouTube search term='$effectiveTerm' returned ${parsed.videos.size} real videos (${latencyMs}ms)")
            VideoSearchOutcome(result = parsed, latencyMs = latencyMs)
        } catch (err: Throwable) {
            val latencyMs = System.currentTimeMillis() - t0
            val classified = YouTubeEmbedHelper.classifyThrowable(err, json)
            Log.w(TAG, "YouTube search failed term='$effectiveTerm' kind=${classified.kind} (${latencyMs}ms)")
            VideoSearchOutcome(error = classified, latencyMs = latencyMs)
        }
    }

    companion object {
        private const val TAG = "RecipicVideoRepo"
        private const val SESSION_CACHE_TTL_MS = 10L * 60L * 1000L // 10 minutes
        private const val MAX_CACHE_SIZE = 80
    }
}
