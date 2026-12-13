package com.recipic.app.di

import android.content.Context
import com.recipic.app.data.local.RecipicDatabase
import com.recipic.app.data.remote.ApiClientFactory
import com.recipic.app.data.remote.RecipicApiService
import com.recipic.app.data.repository.AiContentReportRepository
import com.recipic.app.data.repository.ChatRepository
import com.recipic.app.data.repository.OnlineImageRepository
import com.recipic.app.data.repository.RecipeRepository
import com.recipic.app.data.repository.RoomChatPersistenceStore
import com.recipic.app.data.repository.RoomOnlineImageCacheStore
import com.recipic.app.data.repository.RoomRecipePersistenceStore
import com.recipic.app.data.repository.RoomScanHistoryStore
import com.recipic.app.data.repository.ScanRepository
import com.recipic.app.data.repository.UserPreferencesRepository
import com.recipic.app.data.repository.VideoRepository
import com.recipic.app.data.scan.ImagePreprocessor
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient

/**
 * Lightweight manual dependency container keeping build configuration minimal while cleanly
 * wiring Room persistence, OkHttp/Retrofit backend networking, image preprocessing, and repositories.
 */
class AppContainer(context: Context) {
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val json: Json = ApiClientFactory.json
    val okHttpClient: OkHttpClient = ApiClientFactory.createOkHttpClient()
    val apiService: RecipicApiService = ApiClientFactory.createApiService(okHttpClient = okHttpClient)
    val database: RecipicDatabase = RecipicDatabase.create(context)
    val imagePreprocessor: ImagePreprocessor = ImagePreprocessor(context)
    val userRepository: UserPreferencesRepository = UserPreferencesRepository(database, json)
    val scanRepository: ScanRepository = ScanRepository(
        apiService = apiService,
        historyStore = RoomScanHistoryStore(database),
        imagePreprocessor = imagePreprocessor,
        json = json,
    )
    val recipeRepository: RecipeRepository = RecipeRepository(
        apiService = apiService,
        store = RoomRecipePersistenceStore(database),
        imagePreprocessor = imagePreprocessor,
        json = json,
    )
    val onlineImageRepository: OnlineImageRepository = OnlineImageRepository(
        apiService = apiService,
        cacheStore = RoomOnlineImageCacheStore(database.onlineImageCacheDao()),
    )
    val videoRepository: VideoRepository = VideoRepository(
        apiService = apiService,
        json = json,
    )
    val chatRepository: ChatRepository = ChatRepository(
        apiService = apiService,
        store = RoomChatPersistenceStore(database),
        onlineImageRepository = onlineImageRepository,
        videoRepository = videoRepository,
        json = json,
    )
    val aiReportRepository: AiContentReportRepository = AiContentReportRepository(
        apiService = apiService,
        json = json,
    )

    init {
        appScope.launch {
            userRepository.ensureDefaultsInitialized()
            scanRepository.cleanupStaleTempFiles()
            onlineImageRepository.pruneExpiredCache()
        }
    }
}
