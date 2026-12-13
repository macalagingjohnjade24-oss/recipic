package com.recipic.app.data.repository

import android.util.Log
import androidx.room.withTransaction
import com.recipic.app.data.chat.ChatParser
import com.recipic.app.data.chat.ClassifiedChatError
import com.recipic.app.data.chat.ChatFailureKind
import com.recipic.app.data.local.ChatConversationEntity
import com.recipic.app.data.local.ChatMessageEntity
import com.recipic.app.data.local.RecipicDatabase
import com.recipic.app.data.model.ChatConversationModel
import com.recipic.app.data.model.ChatMessageModel
import com.recipic.app.data.model.ChatRecipeContext
import com.recipic.app.data.model.ChatRecommendedRecipeItem
import com.recipic.app.data.model.ChatVideoSuggestionRef
import com.recipic.app.data.model.YouTubeVideoItem
import com.recipic.app.data.remote.RecipicApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.Instant
import java.util.UUID

interface ChatPersistenceStore {
    fun observeConversations(): Flow<List<ChatConversationEntity>>
    suspend fun getLatestConversation(): ChatConversationEntity?
    suspend fun getConversationById(id: String): ChatConversationEntity?
    suspend fun upsertConversation(entity: ChatConversationEntity)
    fun observeMessages(conversationId: String): Flow<List<ChatMessageEntity>>
    suspend fun getMessagesOnce(conversationId: String): List<ChatMessageEntity>
    suspend fun getMessageById(id: String): ChatMessageEntity?
    suspend fun upsertMessage(entity: ChatMessageEntity)
    suspend fun deleteMessagesForConversation(conversationId: String)
    suspend fun deleteConversation(conversationId: String)
    suspend fun <T> runInTransaction(block: suspend () -> T): T
}

class RoomChatPersistenceStore(
    private val database: RecipicDatabase,
) : ChatPersistenceStore {
    private val dao = database.chatDao()
    override fun observeConversations(): Flow<List<ChatConversationEntity>> = dao.observeConversations()
    override suspend fun getLatestConversation(): ChatConversationEntity? = dao.getLatestConversation()
    override suspend fun getConversationById(id: String): ChatConversationEntity? = dao.getConversationById(id)
    override suspend fun upsertConversation(entity: ChatConversationEntity) = dao.upsertConversation(entity)
    override fun observeMessages(conversationId: String): Flow<List<ChatMessageEntity>> = dao.observeMessages(conversationId)
    override suspend fun getMessagesOnce(conversationId: String): List<ChatMessageEntity> = dao.getMessagesOnce(conversationId)
    override suspend fun getMessageById(id: String): ChatMessageEntity? = dao.getMessageById(id)
    override suspend fun upsertMessage(entity: ChatMessageEntity) = dao.upsertMessage(entity)
    override suspend fun deleteMessagesForConversation(conversationId: String) = dao.deleteMessagesForConversation(conversationId)
    override suspend fun deleteConversation(conversationId: String) = dao.deleteConversation(conversationId)
    override suspend fun <T> runInTransaction(block: suspend () -> T): T = database.withTransaction(block)
}

data class SendChatTurnResult(
    val conversationId: String,
    val userMessageId: String,
    val assistantMessage: ChatMessageModel? = null,
    val error: ClassifiedChatError? = null,
    val apiMs: Long = 0L,
    val enrichmentMs: Long = 0L,
)

/**
 * Coordinates multi-turn AI Cooking Assistant conversations via Express `POST /api/chat`,
 * Room conversation/message persistence, parallel dish-specific online photo lookup, and real
 * YouTube video resolution when Gemini returns a video suggestion.
 */
class ChatRepository(
    private val apiService: RecipicApiService,
    private val store: ChatPersistenceStore,
    private val onlineImageRepository: OnlineImageRepository,
    private val videoRepository: VideoRepository,
    private val json: Json,
) {
    fun observeConversations(): Flow<List<ChatConversationModel>> =
        store.observeConversations().map { list -> list.map { it.toModel() } }

    fun observeMessages(conversationId: String): Flow<List<ChatMessageModel>> =
        store.observeMessages(conversationId).map { list -> list.map { it.toModel() } }

    suspend fun getLatestConversation(): ChatConversationModel? = withContext(Dispatchers.IO) {
        store.getLatestConversation()?.toModel()
    }

    suspend fun getConversation(conversationId: String): ChatConversationModel? = withContext(Dispatchers.IO) {
        store.getConversationById(conversationId)?.toModel()
    }

    suspend fun createConversation(
        recipeContext: ChatRecipeContext? = null,
        initialTitle: String? = null,
    ): ChatConversationModel = withContext(Dispatchers.IO) {
        val now = Instant.now().toString()
        val id = "conv-${System.currentTimeMillis()}-${UUID.randomUUID().toString().take(8)}"
        val title = initialTitle?.trim()?.takeIf { it.isNotEmpty() }
            ?: recipeContext?.dishName?.trim()?.takeIf { it.isNotEmpty() }
            ?: "New conversation"
        val entity = ChatConversationEntity(
            id = id,
            title = title,
            recipeContextJson = recipeContext?.let { json.encodeToString(it) },
            createdAt = now,
            updatedAt = now,
        )
        store.upsertConversation(entity)
        entity.toModel()
    }

    suspend fun updateConversationRecipeContext(
        conversationId: String,
        recipeContext: ChatRecipeContext?,
    ) = withContext(Dispatchers.IO) {
        store.runInTransaction {
            val existing = store.getConversationById(conversationId) ?: return@runInTransaction
            store.upsertConversation(
                existing.copy(
                    recipeContextJson = recipeContext?.let { json.encodeToString(it) },
                    updatedAt = Instant.now().toString(),
                )
            )
        }
    }

    suspend fun deleteConversation(conversationId: String) = withContext(Dispatchers.IO) {
        store.runInTransaction {
            store.deleteMessagesForConversation(conversationId)
            store.deleteConversation(conversationId)
        }
    }

    suspend fun clearConversationMessages(conversationId: String) = withContext(Dispatchers.IO) {
        store.runInTransaction {
            store.deleteMessagesForConversation(conversationId)
            val existing = store.getConversationById(conversationId)
            if (existing != null) {
                store.upsertConversation(
                    existing.copy(
                        title = existing.toModel().recipeContext?.dishName ?: "New conversation",
                        updatedAt = Instant.now().toString(),
                    )
                )
            }
        }
    }

    /**
     * Sends a user turn to `POST /api/chat`.
     * - Reuses [existingUserMessageId] on retries so duplicate user bubbles are NEVER created.
     * - Enriches each AI recommended dish with its own verified online food image in parallel.
     * - Enriches optional AI video suggestions with REAL YouTube Data API v3 results (never fake cards).
     */
    suspend fun sendMessage(
        conversationId: String,
        userText: String,
        userState: PersistedUserState,
        recipeContext: ChatRecipeContext?,
        existingUserMessageId: String? = null,
    ): SendChatTurnResult = withContext(Dispatchers.IO) {
        val cleanText = ChatParser.validateUserMessage(userText)
            ?: return@withContext SendChatTurnResult(
                conversationId = conversationId,
                userMessageId = existingUserMessageId.orEmpty(),
                error = ClassifiedChatError(
                    kind = ChatFailureKind.INVALID_RESPONSE,
                    safeMessage = "Please enter a cooking question.",
                ),
            )

        // 1. Ensure conversation exists & persist user turn exactly once
        val userMsgId = existingUserMessageId?.takeIf { it.isNotBlank() }
            ?: "msg-u-${System.currentTimeMillis()}-${UUID.randomUUID().toString().take(8)}"

        val priorModels = store.runInTransaction {
            val existingConv = store.getConversationById(conversationId)
            val now = Instant.now().toString()
            val priorEntities = store.getMessagesOnce(conversationId)
            val title = if (existingConv == null || existingConv.title == "New conversation") {
                ChatParser.buildConversationTitle(cleanText, recipeContext)
            } else {
                existingConv.title
            }
            store.upsertConversation(
                ChatConversationEntity(
                    id = conversationId,
                    title = title,
                    recipeContextJson = recipeContext?.let { json.encodeToString(it) }
                        ?: existingConv?.recipeContextJson,
                    createdAt = existingConv?.createdAt ?: now,
                    updatedAt = now,
                )
            )
            if (store.getMessageById(userMsgId) == null) {
                store.upsertMessage(
                    ChatMessageEntity(
                        id = userMsgId,
                        conversationId = conversationId,
                        sender = "user",
                        message = cleanText,
                        createdAt = now,
                    )
                )
            }
            priorEntities.map { it.toModel() }
        }

        // 2. Build sanitized multi-turn request with active recipe & profile context
        val request = ChatParser.buildChatRequest(
            message = cleanText,
            priorMessages = priorModels,
            userState = userState,
            recipeContext = recipeContext,
        )

        val tApiStart = System.currentTimeMillis()
        val responseDto = try {
            apiService.sendChat(request)
        } catch (err: Throwable) {
            val apiMs = System.currentTimeMillis() - tApiStart
            val classified = ChatParser.classifyThrowable(err, json)
            Log.w(TAG, "Chat API failed conv=$conversationId kind=${classified.kind} (${apiMs}ms)")
            return@withContext SendChatTurnResult(
                conversationId = conversationId,
                userMessageId = userMsgId,
                error = classified,
                apiMs = apiMs,
            )
        }
        val apiMs = System.currentTimeMillis() - tApiStart

        val parsed = ChatParser.parseChatResponse(responseDto)
            ?: return@withContext SendChatTurnResult(
                conversationId = conversationId,
                userMessageId = userMsgId,
                error = ClassifiedChatError(
                    kind = ChatFailureKind.INVALID_RESPONSE,
                    safeMessage = "The assistant returned an empty response. Tap Retry.",
                ),
                apiMs = apiMs,
            )

        // 3. Resolve dish-specific online food images & real YouTube videos in parallel
        val tEnrichStart = System.currentTimeMillis()
        val (enrichedRecipes, resolvedVideos) = coroutineScope {
            val recipesDeferred = parsed.recommendedRecipes.map { rec ->
                async {
                    val lookup = onlineImageRepository.findDishImage(
                        dishName = rec.dishName,
                        ingredients = rec.ingredientPreview,
                        category = rec.category,
                        language = userState.language,
                    )
                    rec.copy(
                        imageMetadata = lookup.metadata,
                        imageLookupCompleted = true,
                    )
                }
            }

            val videosDeferred = async {
                val vidSug = parsed.videoSuggestion ?: return@async emptyList<YouTubeVideoItem>()
                val outcome = videoRepository.searchCookingVideos(
                    query = vidSug.query,
                    dish = vidSug.dishName,
                    maxResults = 3,
                    language = userState.language,
                )
                // Only attach verified YouTube results; never fabricate video cards if search fails/empty
                outcome.result?.videos?.take(2).orEmpty()
            }

            recipesDeferred.awaitAll() to videosDeferred.await()
        }
        val enrichmentMs = System.currentTimeMillis() - tEnrichStart

        // 4. Persist assistant turn in Room with enriched image & real video metadata
        val assistantNow = Instant.now().toString()
        val assistantMsgId = "msg-a-${System.currentTimeMillis()}-${UUID.randomUUID().toString().take(8)}"
        val assistantEntity = ChatMessageEntity(
            id = assistantMsgId,
            conversationId = conversationId,
            sender = "assistant",
            message = parsed.reply,
            recommendedRecipeJson = enrichedRecipes.firstOrNull()?.let { json.encodeToString(it) },
            recommendedRecipesJson = if (enrichedRecipes.isNotEmpty()) json.encodeToString(enrichedRecipes) else null,
            videoSuggestionJson = parsed.videoSuggestion?.let { json.encodeToString(it) },
            resolvedVideosJson = if (resolvedVideos.isNotEmpty()) json.encodeToString(resolvedVideos) else null,
            createdAt = assistantNow,
        )

        store.runInTransaction {
            store.upsertMessage(assistantEntity)
            val conv = store.getConversationById(conversationId)
            if (conv != null) {
                store.upsertConversation(conv.copy(updatedAt = assistantNow))
            }
        }

        Log.i(
            TAG,
            "Chat turn saved conv=$conversationId recs=${enrichedRecipes.size} videos=${resolvedVideos.size} " +
                "api=${apiMs}ms enrich=${enrichmentMs}ms"
        )

        SendChatTurnResult(
            conversationId = conversationId,
            userMessageId = userMsgId,
            assistantMessage = assistantEntity.toModel(),
            apiMs = apiMs,
            enrichmentMs = enrichmentMs,
        )
    }

    private fun ChatConversationEntity.toModel(): ChatConversationModel = ChatConversationModel(
        id = id,
        title = title,
        recipeContext = recipeContextJson?.let { raw ->
            runCatching { json.decodeFromString<ChatRecipeContext>(raw) }.getOrNull()
        },
        createdAt = createdAt,
        updatedAt = updatedAt,
    )

    private fun ChatMessageEntity.toModel(): ChatMessageModel {
        val multiRecs = recommendedRecipesJson?.let { raw ->
            runCatching { json.decodeFromString<List<ChatRecommendedRecipeItem>>(raw) }.getOrNull()
        }.orEmpty()
        val finalRecs = if (multiRecs.isNotEmpty()) {
            multiRecs
        } else {
            recommendedRecipeJson?.let { raw ->
                runCatching { json.decodeFromString<ChatRecommendedRecipeItem>(raw) }.getOrNull()
            }?.let { listOf(it) }.orEmpty()
        }
        val vidSug = videoSuggestionJson?.let { raw ->
            runCatching { json.decodeFromString<ChatVideoSuggestionRef>(raw) }.getOrNull()
        }
        val videos = resolvedVideosJson?.let { raw ->
            runCatching { json.decodeFromString<List<YouTubeVideoItem>>(raw) }.getOrNull()
        }.orEmpty()
        videos.forEach { videoRepository.rememberVideo(it) }

        return ChatMessageModel(
            id = id,
            conversationId = conversationId,
            sender = sender,
            message = message,
            recommendedRecipes = finalRecs,
            videoSuggestion = vidSug,
            resolvedVideos = videos,
            createdAt = createdAt,
        )
    }

    companion object {
        private const val TAG = "RecipicChatRepo"
    }
}
