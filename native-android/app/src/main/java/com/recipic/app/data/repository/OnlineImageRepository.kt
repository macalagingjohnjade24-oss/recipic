package com.recipic.app.data.repository

import android.util.Log
import com.recipic.app.BuildConfig
import com.recipic.app.data.image.OnlineImageValidator
import com.recipic.app.data.local.OnlineImageCacheDao
import com.recipic.app.data.local.OnlineImageCacheEntity
import com.recipic.app.data.model.LanguageCode
import com.recipic.app.data.model.RecipeImageMetadata
import com.recipic.app.data.remote.RecipicApiService
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap

interface OnlineImageCacheStore {
    suspend fun getByKey(cacheKey: String): OnlineImageCacheEntity?
    suspend fun upsert(entity: OnlineImageCacheEntity)
    suspend fun deleteExpired(cutoffMs: Long)
}

class RoomOnlineImageCacheStore(
    private val dao: OnlineImageCacheDao,
) : OnlineImageCacheStore {
    override suspend fun getByKey(cacheKey: String): OnlineImageCacheEntity? = dao.getByKey(cacheKey)
    override suspend fun upsert(entity: OnlineImageCacheEntity) = dao.upsert(entity)
    override suspend fun deleteExpired(cutoffMs: Long) = dao.deleteExpired(cutoffMs)
}

data class OnlineImageLookupResult(
    val metadata: RecipeImageMetadata? = null,
    val fromCache: Boolean = false,
    val failed: Boolean = false,
    val latencyMs: Long = 0L,
)

/**
 * Fetches dish-specific online food photographs strictly via the Express backend (`GET /api/images/recipe`),
 * caches verified metadata in Room (24-hour TTL), deduplicates concurrent requests for the same dish,
 * and rejects mismatched or untrusted URLs in favor of a neutral placeholder.
 */
class OnlineImageRepository(
    private val apiService: RecipicApiService,
    private val cacheStore: OnlineImageCacheStore,
    private val allowedBackendBaseUrl: String = BuildConfig.API_BASE_URL,
) {
    private val inFlight = ConcurrentHashMap<String, CompletableDeferred<OnlineImageLookupResult>>()

    suspend fun findDishImage(
        dishName: String,
        ingredients: List<String> = emptyList(),
        category: String? = null,
        language: LanguageCode = LanguageCode.EN,
        forceRefresh: Boolean = false,
    ): OnlineImageLookupResult = withContext(Dispatchers.IO) {
        val cleanDish = dishName.trim()
        if (cleanDish.length < 2) {
            return@withContext OnlineImageLookupResult(metadata = null)
        }

        val cacheKey = OnlineImageValidator.normalizeCacheKey(cleanDish, category)
        val now = System.currentTimeMillis()

        // 1. Check 24-hour Room cache first
        if (!forceRefresh) {
            val cached = cacheStore.getByKey(cacheKey)
            if (cached != null && (now - cached.fetchedAtMs) < CACHE_TTL_MS) {
                if (OnlineImageValidator.isTrustedImageUrl(cached.imageUrl, allowedBackendBaseUrl) &&
                    !OnlineImageValidator.hasDishContradiction(cleanDish, cached.dishName, cached.sourceUrl)
                ) {
                    return@withContext OnlineImageLookupResult(
                        metadata = cached.toMetadata(),
                        fromCache = true,
                        latencyMs = System.currentTimeMillis() - now,
                    )
                }
            }
        }

        // 2. Deduplicate identical concurrent lookups
        val existingDeferred = inFlight[cacheKey]
        if (existingDeferred != null && !forceRefresh) {
            return@withContext existingDeferred.await()
        }

        val deferred = CompletableDeferred<OnlineImageLookupResult>()
        val prev = inFlight.putIfAbsent(cacheKey, deferred)
        if (prev != null && !forceRefresh) {
            return@withContext prev.await()
        }

        try {
            val t0 = System.currentTimeMillis()
            val ingredientsQuery = ingredients
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .take(6)
                .joinToString(",")
                .takeIf { it.isNotEmpty() }

            val response = apiService.searchRecipeImage(
                dish = cleanDish,
                ingredients = ingredientsQuery,
                category = category?.trim()?.takeIf { it.isNotEmpty() },
                language = language.code,
            )
            val latencyMs = System.currentTimeMillis() - t0

            val validated = OnlineImageValidator.validateAndMap(
                dto = response.image,
                requestedDishName = cleanDish,
                allowedBackendBaseUrl = allowedBackendBaseUrl,
            )

            if (validated != null) {
                cacheStore.upsert(
                    OnlineImageCacheEntity(
                        cacheKey = cacheKey,
                        dishName = validated.dishName,
                        imageUrl = validated.imageUrl,
                        provider = validated.provider,
                        photographer = validated.photographer,
                        license = validated.license,
                        licenseUrl = validated.licenseUrl,
                        sourceUrl = validated.sourceUrl,
                        attribution = validated.attribution,
                        width = validated.width ?: 0,
                        height = validated.height ?: 0,
                        fetchedAtMs = System.currentTimeMillis(),
                    )
                )
                Log.i(TAG, "Online image matched dish=$cleanDish provider=${validated.provider} (${latencyMs}ms)")
            } else {
                Log.i(TAG, "No verified online image for dish=$cleanDish (${latencyMs}ms)")
            }

            val result = OnlineImageLookupResult(
                metadata = validated,
                fromCache = response.cached,
                failed = false,
                latencyMs = latencyMs,
            )
            deferred.complete(result)
            result
        } catch (err: Throwable) {
            Log.w(TAG, "Online image lookup failed dish=$cleanDish: ${err.javaClass.simpleName}")
            val result = OnlineImageLookupResult(
                metadata = null,
                fromCache = false,
                failed = true,
            )
            deferred.complete(result)
            result
        } finally {
            inFlight.remove(cacheKey, deferred)
        }
    }

    suspend fun pruneExpiredCache() = withContext(Dispatchers.IO) {
        runCatching {
            cacheStore.deleteExpired(System.currentTimeMillis() - CACHE_TTL_MS)
        }
    }

    private fun OnlineImageCacheEntity.toMetadata(): RecipeImageMetadata = RecipeImageMetadata(
        imageUrl = imageUrl,
        dishName = dishName,
        provider = provider,
        photographer = photographer,
        license = license,
        licenseUrl = licenseUrl,
        sourceUrl = sourceUrl,
        attribution = attribution,
        width = width.takeIf { it > 0 },
        height = height.takeIf { it > 0 },
    )

    companion object {
        private const val TAG = "RecipicImageRepo"
        private const val CACHE_TTL_MS = 24L * 60L * 60L * 1000L // 24 hours
    }
}
