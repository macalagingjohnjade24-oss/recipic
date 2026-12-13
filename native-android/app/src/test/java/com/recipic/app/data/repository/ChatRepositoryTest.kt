package com.recipic.app.data.repository

import com.recipic.app.data.local.ChatConversationEntity
import com.recipic.app.data.local.ChatMessageEntity
import com.recipic.app.data.local.OnlineImageCacheEntity
import com.recipic.app.data.model.ChatRecipeContext
import com.recipic.app.data.model.LanguageCode
import com.recipic.app.data.remote.ApiClientFactory
import com.recipic.app.data.remote.ChatRecommendedRecipeDto
import com.recipic.app.data.remote.ChatRequestDto
import com.recipic.app.data.remote.ChatResponseDto
import com.recipic.app.data.remote.ChatVideoSuggestionDto
import com.recipic.app.data.remote.GenerateRecipeEnvelopeDto
import com.recipic.app.data.remote.GenerateRecipeRequestDto
import com.recipic.app.data.remote.HealthResponseDto
import com.recipic.app.data.remote.RecipeImageResultDto
import com.recipic.app.data.remote.RecipeImageSearchResponseDto
import com.recipic.app.data.remote.RecipicApiService
import com.recipic.app.data.remote.RecognizeFoodRequestDto
import com.recipic.app.data.remote.RecognizeFoodResponseDto
import com.recipic.app.data.remote.ReportAiContentRequestDto
import com.recipic.app.data.remote.ReportAiContentResponseDto
import com.recipic.app.data.remote.VideoSearchResponseDto
import com.recipic.app.data.remote.YouTubeVideoDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.ConnectException

class ChatRepositoryTest {

    private class InMemoryChatStore : ChatPersistenceStore {
        private val convs = linkedMapOf<String, ChatConversationEntity>()
        private val msgs = linkedMapOf<String, ChatMessageEntity>()
        private val convsFlow = MutableStateFlow<List<ChatConversationEntity>>(emptyList())
        private val msgsFlow = MutableStateFlow<List<ChatMessageEntity>>(emptyList())

        override fun observeConversations(): Flow<List<ChatConversationEntity>> = convsFlow
        override suspend fun getLatestConversation(): ChatConversationEntity? =
            convs.values.maxByOrNull { it.updatedAt }
        override suspend fun getConversationById(id: String): ChatConversationEntity? = convs[id]
        override suspend fun upsertConversation(entity: ChatConversationEntity) {
            convs[entity.id] = entity
            convsFlow.value = convs.values.sortedByDescending { it.updatedAt }
        }
        override fun observeMessages(conversationId: String): Flow<List<ChatMessageEntity>> = msgsFlow
        override suspend fun getMessagesOnce(conversationId: String): List<ChatMessageEntity> =
            msgs.values.filter { it.conversationId == conversationId }.sortedBy { it.createdAt }
        override suspend fun getMessageById(id: String): ChatMessageEntity? = msgs[id]
        override suspend fun upsertMessage(entity: ChatMessageEntity) {
            msgs[entity.id] = entity
            msgsFlow.value = msgs.values.sortedBy { it.createdAt }
        }
        override suspend fun deleteMessagesForConversation(conversationId: String) {
            msgs.entries.removeIf { it.value.conversationId == conversationId }
            msgsFlow.value = msgs.values.sortedBy { it.createdAt }
        }
        override suspend fun deleteConversation(conversationId: String) {
            convs.remove(conversationId)
            convsFlow.value = convs.values.sortedByDescending { it.updatedAt }
        }
        override suspend fun <T> runInTransaction(block: suspend () -> T): T = block()
    }

    private class InMemoryImageCacheStore : OnlineImageCacheStore {
        private val map = linkedMapOf<String, OnlineImageCacheEntity>()
        override suspend fun getByKey(cacheKey: String): OnlineImageCacheEntity? = map[cacheKey]
        override suspend fun upsert(entity: OnlineImageCacheEntity) {
            map[entity.cacheKey] = entity
        }
        override suspend fun deleteExpired(cutoffMs: Long) {
            map.entries.removeIf { it.value.fetchedAtMs < cutoffMs }
        }
    }

    private fun stubApi(
        failChatOnce: Boolean = false,
        failVideos: Boolean = false,
    ): RecipicApiService = object : RecipicApiService {
        private var chatAttempts = 0

        override suspend fun sendChat(request: ChatRequestDto): ChatResponseDto {
            chatAttempts++
            if (failChatOnce && chatAttempts == 1) {
                throw ConnectException("Offline")
            }
            return ChatResponseDto(
                reply = "Try Chicken Adobo or Tinolang Manok!",
                recommendedRecipe = ChatRecommendedRecipeDto("Chicken Adobo", "Braised chicken"),
                recommendedRecipes = listOf(
                    ChatRecommendedRecipeDto("Chicken Adobo", "Braised chicken"),
                    ChatRecommendedRecipeDto("Tinolang Manok", "Ginger soup"),
                ),
                videoSuggestion = ChatVideoSuggestionDto("Chicken Adobo", "Chicken Adobo tutorial"),
            )
        }

        override suspend fun searchVideos(
            query: String?,
            dish: String?,
            maxResults: Int,
            language: String,
        ): VideoSearchResponseDto {
            if (failVideos) throw ConnectException("YouTube offline")
            return VideoSearchResponseDto(
                query = query.orEmpty(),
                dish = dish,
                searchUrl = "https://www.youtube.com/results?search_query=adobo",
                apiConfigured = true,
                videos = listOf(
                    YouTubeVideoDto(
                        videoId = "aBcDeFgHiJk",
                        title = "Chicken Adobo Recipe",
                        channelName = "Pinoy Chef",
                        thumbnailUrl = "https://i.ytimg.com/vi/aBcDeFgHiJk/hqdefault.jpg",
                        duration = "6:12",
                        embeddable = true,
                        url = "https://www.youtube.com/watch?v=aBcDeFgHiJk",
                    )
                ),
            )
        }

        override suspend fun searchRecipeImage(
            dish: String,
            ingredients: String?,
            category: String?,
            language: String,
        ): RecipeImageSearchResponseDto {
            val slug = dish.lowercase().replace(' ', '_')
            return RecipeImageSearchResponseDto(
                success = true,
                image = RecipeImageResultDto(
                    imageUrl = "https://commons.wikimedia.org/img/$slug.jpg",
                    dishName = dish,
                    provider = "Wikimedia Commons",
                    photographer = "Contributor",
                    license = "CC BY-SA 4.0",
                    sourceUrl = "https://commons.wikimedia.org/wiki/File:$slug.jpg",
                    attribution = "Photo by Contributor (CC BY-SA 4.0) via Wikimedia Commons",
                    width = 800,
                    height = 600,
                ),
            )
        }

        override suspend fun getHealth(): HealthResponseDto = HealthResponseDto(true, "recipic", true, true)
        override suspend fun recognizeFood(request: RecognizeFoodRequestDto): RecognizeFoodResponseDto =
            throw UnsupportedOperationException()
        override suspend fun generateRecipe(request: GenerateRecipeRequestDto): GenerateRecipeEnvelopeDto =
            throw UnsupportedOperationException()
        override suspend fun submitAiContentReport(request: ReportAiContentRequestDto): ReportAiContentResponseDto =
            throw UnsupportedOperationException()
    }

    @Test
    fun retryPreservesConversationIdAndDoesNotDuplicateUserMessage() = runTest {
        val chatStore = InMemoryChatStore()
        val imgStore = InMemoryImageCacheStore()
        val api = stubApi(failChatOnce = true)
        val imgRepo = OnlineImageRepository(api, imgStore, "https://example.invalid")
        val vidRepo = VideoRepository(api, ApiClientFactory.json)
        val repo = ChatRepository(api, chatStore, imgRepo, vidRepo, ApiClientFactory.json)

        val conv = repo.createConversation(
            recipeContext = ChatRecipeContext(dishName = "Chicken Adobo", servings = 6)
        )
        val userState = PersistedUserState(isHydrated = true, language = LanguageCode.EN)

        // First attempt fails offline -> user message saved once, no assistant message yet
        val failed = repo.sendMessage(conv.id, "Suggest two Filipino dishes", userState, conv.recipeContext)
        assertNotNull(failed.error)
        assertNull(failed.assistantMessage)
        assertEquals(1, chatStore.getMessagesOnce(conv.id).size)

        // Retry with existingUserMessageId -> still only ONE user message + ONE enriched assistant reply
        val retried = repo.sendMessage(
            conversationId = conv.id,
            userText = "Suggest two Filipino dishes",
            userState = userState,
            recipeContext = conv.recipeContext,
            existingUserMessageId = failed.userMessageId,
        )
        assertNull(retried.error)
        assertNotNull(retried.assistantMessage)

        val persisted = repo.observeMessages(conv.id).first()
        assertEquals(2, persisted.size)
        assertEquals("user", persisted[0].sender)
        assertEquals("assistant", persisted[1].sender)

        // Each recommended dish gets its own unique verified dish-specific photo!
        val recs = persisted[1].recommendedRecipes
        assertEquals(2, recs.size)
        assertNotNull(recs[0].imageMetadata)
        assertNotNull(recs[1].imageMetadata)
        assertNotEquals(recs[0].imageMetadata?.imageUrl, recs[1].imageMetadata?.imageUrl)

        // Real YouTube video attached
        assertEquals(1, persisted[1].resolvedVideos.size)
        assertEquals("aBcDeFgHiJk", persisted[1].resolvedVideos[0].videoId)
    }

    @Test
    fun failedYouTubeEnrichmentDoesNotFabricateVideoCards() = runTest {
        val chatStore = InMemoryChatStore()
        val imgStore = InMemoryImageCacheStore()
        val api = stubApi(failChatOnce = false, failVideos = true)
        val imgRepo = OnlineImageRepository(api, imgStore, "https://example.invalid")
        val vidRepo = VideoRepository(api, ApiClientFactory.json)
        val repo = ChatRepository(api, chatStore, imgRepo, vidRepo, ApiClientFactory.json)

        val conv = repo.createConversation()
        val res = repo.sendMessage(conv.id, "How do I cook Adobo?", PersistedUserState(isHydrated = true), null)
        assertNull(res.error)
        assertNotNull(res.assistantMessage)
        assertTrue(res.assistantMessage?.resolvedVideos?.isEmpty() == true)
    }
}
