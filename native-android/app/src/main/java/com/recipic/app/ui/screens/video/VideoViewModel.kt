package com.recipic.app.ui.screens.video

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.recipic.app.data.model.LanguageCode
import com.recipic.app.data.model.YouTubeVideoItem
import com.recipic.app.data.repository.VideoRepository
import com.recipic.app.data.video.ClassifiedVideoError
import com.recipic.app.data.video.YouTubeEmbedHelper
import com.recipic.app.di.AppContainer
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class VideoSearchPhase {
    IDLE,
    LOADING,
    LOADED,
    EMPTY,
    ERROR,
}

data class VideoSearchUiState(
    val dishTitle: String = "",
    val queryInput: String = "",
    val activeQuery: String = "",
    val searchUrl: String = "",
    val phase: VideoSearchPhase = VideoSearchPhase.IDLE,
    val videos: List<YouTubeVideoItem> = emptyList(),
    val error: ClassifiedVideoError? = null,
    val cached: Boolean = false,
    val latencyMs: Long = 0L,
)

class VideoViewModel(
    private val videoRepository: VideoRepository,
) : ViewModel() {

    private val _searchState = MutableStateFlow(VideoSearchUiState())
    val searchState: StateFlow<VideoSearchUiState> = _searchState.asStateFlow()

    private val _selectedVideo = MutableStateFlow<YouTubeVideoItem?>(null)
    val selectedVideo: StateFlow<YouTubeVideoItem?> = _selectedVideo.asStateFlow()

    private var searchJob: Job? = null

    fun updateQueryInput(text: String) {
        _searchState.update { it.copy(queryInput = text) }
    }

    fun openSearchForDish(
        dishName: String,
        language: LanguageCode,
        forceRefresh: Boolean = false,
    ) {
        val clean = dishName.trim()
        if (clean.isEmpty()) return
        val current = _searchState.value
        if (!forceRefresh &&
            current.dishTitle.equals(clean, ignoreCase = true) &&
            (current.phase == VideoSearchPhase.LOADED || current.phase == VideoSearchPhase.LOADING)
        ) {
            return // Avoid duplicate YouTube searches for the exact same dish
        }
        _searchState.update {
            it.copy(
                dishTitle = clean,
                queryInput = clean,
            )
        }
        runSearch(query = clean, dish = clean, language = language, forceRefresh = forceRefresh)
    }

    fun submitCustomSearch(language: LanguageCode, forceRefresh: Boolean = false) {
        val clean = _searchState.value.queryInput.trim()
        if (clean.isEmpty()) return
        _searchState.update { it.copy(dishTitle = clean) }
        runSearch(query = clean, dish = clean, language = language, forceRefresh = forceRefresh)
    }

    fun retrySearch(language: LanguageCode) {
        val cur = _searchState.value
        val term = cur.queryInput.trim().ifEmpty { cur.dishTitle.trim() }
        if (term.isEmpty()) return
        runSearch(query = term, dish = term, language = language, forceRefresh = true)
    }

    private fun runSearch(
        query: String,
        dish: String?,
        language: LanguageCode,
        forceRefresh: Boolean,
    ) {
        searchJob?.cancel()
        _searchState.update {
            it.copy(
                activeQuery = query,
                searchUrl = YouTubeEmbedHelper.buildSearchUrl(query),
                phase = VideoSearchPhase.LOADING,
                error = null,
            )
        }

        searchJob = viewModelScope.launch {
            try {
                val outcome = videoRepository.searchCookingVideos(
                    query = query,
                    dish = dish,
                    maxResults = 6,
                    language = language,
                    forceRefresh = forceRefresh,
                )
                if (outcome.error != null) {
                    _searchState.update {
                        it.copy(
                            phase = VideoSearchPhase.ERROR,
                            error = outcome.error,
                            videos = emptyList(),
                            latencyMs = outcome.latencyMs,
                        )
                    }
                    return@launch
                }
                val parsed = outcome.result
                if (parsed == null || parsed.videos.isEmpty()) {
                    _searchState.update {
                        it.copy(
                            phase = VideoSearchPhase.EMPTY,
                            videos = emptyList(),
                            searchUrl = parsed?.searchUrl ?: YouTubeEmbedHelper.buildSearchUrl(query),
                            cached = parsed?.cached ?: false,
                            latencyMs = outcome.latencyMs,
                        )
                    }
                } else {
                    _searchState.update {
                        it.copy(
                            phase = VideoSearchPhase.LOADED,
                            videos = parsed.videos,
                            searchUrl = parsed.searchUrl,
                            cached = parsed.cached,
                            error = null,
                            latencyMs = outcome.latencyMs,
                        )
                    }
                }
            } catch (_: CancellationException) {
                // Cancelled cleanly when user changes query or leaves screen
            }
        }
    }

    fun selectVideoForPlayer(video: YouTubeVideoItem) {
        videoRepository.rememberVideo(video)
        _selectedVideo.value = video
    }

    fun resolveVideoForPlayer(videoId: String): YouTubeVideoItem? {
        val current = _selectedVideo.value
        if (current != null && current.videoId == videoId) return current
        val cached = videoRepository.findCachedVideoById(videoId)
        if (cached != null) {
            _selectedVideo.value = cached
            return cached
        }
        return if (YouTubeEmbedHelper.isValidVideoId(videoId)) {
            YouTubeVideoItem(
                videoId = videoId,
                title = "Cooking Video Tutorial",
                channelName = "YouTube",
                url = YouTubeEmbedHelper.buildWatchUrl(videoId),
            )
        } else {
            null
        }
    }

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            VideoViewModel(container.videoRepository) as T
    }
}
