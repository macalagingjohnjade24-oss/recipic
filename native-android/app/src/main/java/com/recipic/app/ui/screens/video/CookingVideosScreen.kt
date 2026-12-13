package com.recipic.app.ui.screens.video

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import com.recipic.app.data.model.YouTubeVideoItem
import com.recipic.app.data.video.YouTubeEmbedHelper
import com.recipic.app.i18n.RecipicStrings
import com.recipic.app.ui.components.RecipicButton
import com.recipic.app.ui.components.RecipicButtonVariant
import com.recipic.app.ui.components.RecipicIconName
import com.recipic.app.ui.components.RecipicInnerTopBar
import com.recipic.app.ui.components.RecipicScreenIntro
import com.recipic.app.ui.components.RecipicScreenShell
import com.recipic.app.ui.components.RecipicStateCard
import com.recipic.app.ui.components.RecipicTextField
import com.recipic.app.ui.theme.RecipicSpacing

/**
 * Exact Figma Cooking Videos search screen (Section 08, nodes 2:86-2:93).
 * Displays real YouTube Data API v3 results with loading, empty, quota/network error, and retry states.
 */
@Composable
fun CookingVideosScreen(
    state: VideoSearchUiState,
    strings: RecipicStrings,
    onUpdateQuery: (String) -> Unit,
    onSubmitSearch: () -> Unit,
    onRetry: () -> Unit,
    onOpenInAppPlayer: (YouTubeVideoItem) -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val headingDish = state.dishTitle.ifBlank { strings.videosHeader }
    val pageTitle = if (state.dishTitle.isNotBlank()) {
        "${state.dishTitle} ${strings.videosTitleSuffix}"
    } else {
        strings.videosHeader
    }

    RecipicScreenShell(
        topBar = {
            RecipicInnerTopBar(
                title = strings.videosHeader,
                onBack = onBack,
            )
        },
        bottomControls = {
            RecipicButton(
                label = if (state.phase == VideoSearchPhase.LOADED) strings.backToRecipe else strings.videosViewRecipeInstructions,
                variant = RecipicButtonVariant.Quiet,
                onClick = onBack,
            )
        },
    ) {
        RecipicScreenIntro(
            eyebrow = strings.videosEyebrow,
            title = pageTitle,
            subtitle = strings.videosSubtitle,
        )

        RecipicTextField(
            value = state.queryInput,
            onValueChange = onUpdateQuery,
            placeholder = strings.videosSearchPlaceholder,
            isSearch = true,
            imeAction = ImeAction.Search,
            onImeAction = onSubmitSearch,
            onClear = { onUpdateQuery("") },
        )

        when (state.phase) {
            VideoSearchPhase.IDLE,
            VideoSearchPhase.LOADING,
            -> {
                RecipicStateCard(
                    loading = true,
                    eyebrow = headingDish.uppercase(),
                    title = strings.videosLoadingTitle,
                    description = strings.videosLoadingSub,
                )
            }

            VideoSearchPhase.EMPTY -> {
                RecipicStateCard(
                    icon = RecipicIconName.Search,
                    eyebrow = headingDish.uppercase(),
                    title = strings.videosEmptyTitle,
                    description = strings.videosEmptySub,
                ) {
                    val searchUrl = state.searchUrl.ifBlank {
                        YouTubeEmbedHelper.buildSearchUrl(headingDish)
                    }
                    RecipicButton(
                        label = strings.videosSearchYouTube,
                        onClick = { openExternalHttpsUrl(context, searchUrl) },
                    )
                }
            }

            VideoSearchPhase.ERROR -> {
                RecipicStateCard(
                    icon = RecipicIconName.Alert,
                    eyebrow = headingDish.uppercase(),
                    title = strings.videosErrorTitle,
                    description = state.error?.safeMessage ?: strings.videosErrorSub,
                ) {
                    RecipicButton(
                        label = strings.chatErrorRetry,
                        onClick = onRetry,
                    )
                    val searchUrl = state.searchUrl.ifBlank {
                        YouTubeEmbedHelper.buildSearchUrl(headingDish)
                    }
                    RecipicButton(
                        label = strings.videosSearchYouTube,
                        variant = RecipicButtonVariant.Quiet,
                        onClick = { openExternalHttpsUrl(context, searchUrl) },
                    )
                }
            }

            VideoSearchPhase.LOADED -> {
                Column(
                    verticalArrangement = Arrangement.spacedBy(RecipicSpacing.sectionGap),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    state.videos.forEach { video ->
                        RecipicVideoCard(
                            video = video,
                            strings = strings,
                            onOpenInAppPlayer = { onOpenInAppPlayer(video) },
                            onWatchOnYouTube = { openExternalYouTubeVideo(context, video.videoId) },
                        )
                    }
                }
            }
        }
    }
}
