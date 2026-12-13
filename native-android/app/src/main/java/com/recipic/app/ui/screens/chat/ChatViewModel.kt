package com.recipic.app.ui.screens.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.recipic.app.data.chat.ChatParser
import com.recipic.app.data.chat.ClassifiedChatError
import com.recipic.app.data.model.ChatConversationModel
import com.recipic.app.data.model.ChatMessageModel
import com.recipic.app.data.model.ChatRecipeContext
import com.recipic.app.data.repository.ChatRepository
import com.recipic.app.data.repository.PersistedUserState
import com.recipic.app.di.AppContainer
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ChatUiState(
    val activeConversationId: String? = null,
    val activeRecipeContext: ChatRecipeContext? = null,
    val draftInput: String = "",
    val isSending: Boolean = false,
    val error: ClassifiedChatError? = null,
    val failedPrompt: String? = null,
    val failedUserMessageId: String? = null,
    val lastLatencyMs: Long = 0L,
)

@OptIn(ExperimentalCoroutinesApi::class)
class ChatViewModel(
    private val chatRepository: ChatRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    val conversations: StateFlow<List<ChatConversationModel>> = chatRepository
        .observeConversations()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    private val activeConvIdFlow = MutableStateFlow<String?>(null)

    val messages: StateFlow<List<ChatMessageModel>> = activeConvIdFlow
        .flatMapLatest { id ->
            if (id.isNullOrBlank()) flowOf(emptyList()) else chatRepository.observeMessages(id)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    private var sendJob: Job? = null

    init {
        restoreMostRecentConversation()
    }

    private fun restoreMostRecentConversation() {
        viewModelScope.launch {
            val latest = chatRepository.getLatestConversation() ?: return@launch
            if (activeConvIdFlow.value == null) {
                activeConvIdFlow.value = latest.id
                _uiState.update {
                    it.copy(
                        activeConversationId = latest.id,
                        activeRecipeContext = latest.recipeContext,
                    )
                }
            }
        }
    }

    fun updateDraftInput(text: String) {
        _uiState.update { it.copy(draftInput = text) }
    }

    /**
     * Opens a context-aware AI Chat thread anchored to the currently viewed recipe
     * (e.g., user tapped "Ask AI about this recipe" in Recipe Details).
     */
    fun openWithRecipeContext(context: ChatRecipeContext) {
        viewModelScope.launch {
            val existingSameDish = conversations.value.firstOrNull {
                it.recipeContext?.dishName.equals(context.dishName, ignoreCase = true)
            }
            if (existingSameDish != null) {
                chatRepository.updateConversationRecipeContext(existingSameDish.id, context)
                selectConversationInternal(existingSameDish.id, context)
            } else {
                val created = chatRepository.createConversation(
                    recipeContext = context,
                    initialTitle = context.dishName,
                )
                selectConversationInternal(created.id, context)
            }
        }
    }

    fun clearActiveRecipeContext() {
        val convId = _uiState.value.activeConversationId
        _uiState.update { it.copy(activeRecipeContext = null) }
        if (!convId.isNullOrBlank()) {
            viewModelScope.launch {
                chatRepository.updateConversationRecipeContext(convId, null)
            }
        }
    }

    fun startNewConversation(keepRecipeContext: ChatRecipeContext? = null) {
        sendJob?.cancel()
        viewModelScope.launch {
            val created = chatRepository.createConversation(recipeContext = keepRecipeContext)
            selectConversationInternal(created.id, keepRecipeContext)
        }
    }

    fun selectConversation(conversation: ChatConversationModel) {
        sendJob?.cancel()
        selectConversationInternal(conversation.id, conversation.recipeContext)
    }

    private fun selectConversationInternal(conversationId: String, context: ChatRecipeContext?) {
        activeConvIdFlow.value = conversationId
        _uiState.update {
            it.copy(
                activeConversationId = conversationId,
                activeRecipeContext = context,
                isSending = false,
                error = null,
                failedPrompt = null,
                failedUserMessageId = null,
            )
        }
    }

    fun clearActiveConversation() {
        val convId = _uiState.value.activeConversationId ?: return
        sendJob?.cancel()
        viewModelScope.launch {
            chatRepository.clearConversationMessages(convId)
            _uiState.update {
                it.copy(
                    isSending = false,
                    error = null,
                    failedPrompt = null,
                    failedUserMessageId = null,
                )
            }
        }
    }

    fun deleteConversation(conversationId: String) {
        sendJob?.cancel()
        viewModelScope.launch {
            chatRepository.deleteConversation(conversationId)
            if (activeConvIdFlow.value == conversationId) {
                val next = chatRepository.getLatestConversation()
                activeConvIdFlow.value = next?.id
                _uiState.update {
                    it.copy(
                        activeConversationId = next?.id,
                        activeRecipeContext = next?.recipeContext,
                        isSending = false,
                        error = null,
                        failedPrompt = null,
                        failedUserMessageId = null,
                    )
                }
            }
        }
    }

    fun sendCurrentDraft(userState: PersistedUserState) {
        sendPrompt(_uiState.value.draftInput, userState)
    }

    fun sendPrompt(
        rawMessage: String,
        userState: PersistedUserState,
        retryUserMessageId: String? = null,
    ) {
        val clean = ChatParser.validateUserMessage(rawMessage) ?: return
        if (sendJob?.isActive == true || _uiState.value.isSending) return // Prevent duplicate submissions

        _uiState.update {
            it.copy(
                draftInput = if (retryUserMessageId == null) "" else it.draftInput,
                isSending = true,
                error = null,
                failedPrompt = null,
                failedUserMessageId = null,
            )
        }

        sendJob = viewModelScope.launch {
            try {
                val currentState = _uiState.value
                val convId = currentState.activeConversationId ?: run {
                    val created = chatRepository.createConversation(
                        recipeContext = currentState.activeRecipeContext,
                        initialTitle = ChatParser.buildConversationTitle(clean, currentState.activeRecipeContext),
                    )
                    activeConvIdFlow.value = created.id
                    _uiState.update { it.copy(activeConversationId = created.id) }
                    created.id
                }

                val result = chatRepository.sendMessage(
                    conversationId = convId,
                    userText = clean,
                    userState = userState,
                    recipeContext = _uiState.value.activeRecipeContext,
                    existingUserMessageId = retryUserMessageId,
                )

                if (result.error != null) {
                    _uiState.update {
                        it.copy(
                            isSending = false,
                            error = result.error,
                            failedPrompt = clean,
                            failedUserMessageId = result.userMessageId,
                            lastLatencyMs = result.apiMs,
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            isSending = false,
                            error = null,
                            failedPrompt = null,
                            failedUserMessageId = null,
                            lastLatencyMs = result.apiMs,
                        )
                    }
                }
            } catch (_: CancellationException) {
                _uiState.update { it.copy(isSending = false) }
            }
        }
    }

    fun retryFailedPrompt(userState: PersistedUserState) {
        val prompt = _uiState.value.failedPrompt ?: return
        val existingId = _uiState.value.failedUserMessageId
        sendPrompt(rawMessage = prompt, userState = userState, retryUserMessageId = existingId)
    }

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            ChatViewModel(container.chatRepository) as T
    }
}
