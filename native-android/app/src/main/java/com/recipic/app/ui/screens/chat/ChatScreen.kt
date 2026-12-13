package com.recipic.app.ui.screens.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import coil3.compose.AsyncImage
import com.recipic.app.data.chat.ChatParser
import com.recipic.app.data.model.ChatConversationModel
import com.recipic.app.data.model.ChatMessageModel
import com.recipic.app.data.model.ChatRecommendedRecipeItem
import com.recipic.app.data.model.YouTubeVideoItem
import com.recipic.app.data.recipe.AllergySafetyValidator
import com.recipic.app.data.repository.PersistedUserState
import com.recipic.app.i18n.RecipicLocalization
import com.recipic.app.i18n.RecipicStrings
import com.recipic.app.ui.components.RecipicButton
import com.recipic.app.ui.components.RecipicButtonVariant
import com.recipic.app.ui.components.RecipicCalloutCard
import com.recipic.app.ui.components.RecipicDialog
import com.recipic.app.ui.components.RecipicIcon
import com.recipic.app.ui.components.RecipicIconButton
import com.recipic.app.ui.components.RecipicIconName
import com.recipic.app.ui.components.RecipicImagePlaceholder
import com.recipic.app.ui.components.RecipicListRow
import com.recipic.app.ui.components.RecipicLogo
import com.recipic.app.ui.components.RecipicStateCard
import com.recipic.app.ui.components.RecipicTextField
import com.recipic.app.ui.screens.video.RecipicVideoCard
import com.recipic.app.ui.screens.video.openExternalYouTubeVideo
import com.recipic.app.ui.theme.RecipicMetrics
import com.recipic.app.ui.theme.RecipicRadius
import com.recipic.app.ui.theme.RecipicSpacing
import com.recipic.app.ui.theme.RecipicTheme

/**
 * Exact Figma AI Cooking Assistant tab (Section 07, nodes 2:63-2:82).
 *
 * Features:
 * - Multi-turn Gemini AI conversation persisted in Room across cold restarts.
 * - Context-aware support for active recipes ("Ask AI about this recipe") and user profile
 *   preferences (experience, dietary preferences, allergies, language, default servings).
 * - Dish-specific verified online photographs + attribution for recipe recommendations
 *   (falling back cleanly to neutral branded placeholder when no trustworthy match exists).
 * - Real YouTube video recommendation cards whose thumbnail opens the in-app YouTube player.
 * - Conversation history switcher, New Conversation, Clear Conversation, and inline Retry.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChatScreen(
    uiState: ChatUiState,
    messages: List<ChatMessageModel>,
    conversations: List<ChatConversationModel>,
    userState: PersistedUserState,
    strings: RecipicStrings,
    onUpdateDraft: (String) -> Unit,
    onSendDraft: () -> Unit,
    onSendSuggested: (String) -> Unit,
    onRetryFailed: () -> Unit,
    onStartNewConversation: () -> Unit,
    onSelectConversation: (ChatConversationModel) -> Unit,
    onClearConversation: () -> Unit,
    onDeleteConversation: (String) -> Unit,
    onClearRecipeContext: () -> Unit,
    onOpenRecommendedRecipe: (ChatRecommendedRecipeItem) -> Unit,
    onOpenCookingVideos: (dishName: String) -> Unit,
    onOpenVideoPlayer: (YouTubeVideoItem) -> Unit,
    onReportAiMessage: (ChatMessageModel) -> Unit,
) {
    val colors = RecipicTheme.colors
    val context = LocalContext.current
    val listState = rememberLazyListState()

    var showConversationMenu by remember { mutableStateOf(false) }
    var showClearConfirm by remember { mutableStateOf(false) }

    val suggestedQuestions = remember(uiState.activeRecipeContext, userState.language) {
        ChatParser.buildSuggestedQuestions(uiState.activeRecipeContext, userState.language)
    }

    // Smooth auto-scroll whenever messages, typing indicator, or error card updates
    LaunchedEffect(messages.size, uiState.isSending, uiState.error != null) {
        val totalItems = listState.layoutInfo.totalItemsCount
        if (totalItems > 0 && messages.isNotEmpty()) {
            listState.animateScrollToItem(totalItems - 1)
        }
    }

    if (showClearConfirm) {
        RecipicDialog(
            title = strings.chatClearConfirmTitle,
            body = strings.chatClearConfirmBody,
            confirmLabel = strings.chatClearConversation,
            dismissLabel = strings.cancel,
            destructive = true,
            onConfirm = {
                showClearConfirm = false
                onClearConversation()
            },
            onDismiss = { showClearConfirm = false },
        )
    }

    if (showConversationMenu) {
        ConversationManagerDialog(
            conversations = conversations,
            activeConversationId = uiState.activeConversationId,
            hasMessages = messages.isNotEmpty(),
            strings = strings,
            onNewConversation = {
                showConversationMenu = false
                onStartNewConversation()
            },
            onRequestClear = {
                showConversationMenu = false
                showClearConfirm = true
            },
            onSelectConversation = { conv ->
                showConversationMenu = false
                onSelectConversation(conv)
            },
            onDeleteConversation = { id ->
                onDeleteConversation(id)
            },
            onDismiss = { showConversationMenu = false },
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg)
            .imePadding(),
    ) {
        // Exact Figma AI Chat Top Bar (matches 2:63 Light / 2:64 Dark)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(RecipicSpacing.md),
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.bg)
                .statusBarsPadding()
                .height(RecipicMetrics.topBarHeight)
                .padding(horizontal = RecipicSpacing.toolbarHorizontal),
        ) {
            Text(
                text = strings.chatHeader,
                style = RecipicTheme.typography.topBarTitle,
                color = colors.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            RecipicLogo(size = 28.dp)
            RecipicIconButton(
                icon = RecipicIconName.More,
                contentDescription = strings.chatConversationsTitle,
                onClick = { showConversationMenu = true },
            )
        }

        // Active Recipe Context Banner (when opened via "Ask AI about this recipe")
        val recipeCtx = uiState.activeRecipeContext
        if (recipeCtx != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(RecipicSpacing.sm),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = RecipicSpacing.screenHorizontal, vertical = 4.dp)
                    .clip(RoundedCornerShape(RecipicRadius.control))
                    .background(colors.tint)
                    .border(1.dp, colors.orange.copy(alpha = 0.35f), RoundedCornerShape(RecipicRadius.control))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            ) {
                RecipicIcon(
                    name = RecipicIconName.Book,
                    size = 16.dp,
                    tint = colors.accent,
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.chatContextBannerPrefix.uppercase(),
                        style = RecipicTheme.typography.bannerEyebrow,
                        color = colors.accent,
                    )
                    Text(
                        text = "${recipeCtx.dishName} · ${recipeCtx.servings} ${strings.servingsSuffix}",
                        style = RecipicTheme.typography.rowTitle,
                        color = colors.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(RecipicRadius.chip))
                        .clickable(role = Role.Button, onClickLabel = "Clear recipe context", onClick = onClearRecipeContext),
                ) {
                    RecipicIcon(
                        name = RecipicIconName.Close,
                        size = 15.dp,
                        tint = colors.sub,
                    )
                }
            }
        }

        // Conversation message list or Welcome / Suggested Questions state
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(
                horizontal = RecipicSpacing.screenHorizontal,
                vertical = RecipicSpacing.md,
            ),
            verticalArrangement = Arrangement.spacedBy(RecipicSpacing.md),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) {
            if (messages.isEmpty()) {
                // Exact Figma 2:63 Welcome Identity & Suggested Questions
                item(key = "welcome_header") {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(RecipicSpacing.md),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(RecipicRadius.badge))
                                .background(colors.tint),
                        ) {
                            RecipicIcon(
                                name = RecipicIconName.Spark,
                                size = 24.dp,
                                tint = colors.accent,
                            )
                        }
                        Column(
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(
                                text = strings.chatEyebrow,
                                style = RecipicTheme.typography.eyebrow,
                                color = colors.accent,
                            )
                            Text(
                                text = strings.chatTitle,
                                style = RecipicTheme.typography.sectionTitle,
                                color = colors.ink,
                            )
                        }
                    }
                }

                item(key = "welcome_bubble") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(RecipicRadius.bubble))
                            .background(colors.surface)
                            .border(1.dp, colors.line, RoundedCornerShape(RecipicRadius.bubble))
                            .padding(RecipicSpacing.base),
                    ) {
                        Text(
                            text = strings.chatWelcome,
                            style = RecipicTheme.typography.body,
                            color = colors.ink,
                        )
                    }
                }

                item(key = "try_asking_title") {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = strings.chatTryAsking,
                        style = RecipicTheme.typography.sectionTitle,
                        color = colors.ink,
                    )
                }

                items(suggestedQuestions, key = { "sug-$it" }) { suggestion ->
                    RecipicListRow(
                        title = suggestion,
                        leadingIcon = RecipicIconName.Spark,
                        onClick = { onSendSuggested(suggestion) },
                    )
                }
            } else {
                // Active conversation identity row matching Figma 2:67
                item(key = "active_assistant_badge") {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(RecipicSpacing.sm),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(RecipicRadius.item))
                                .background(colors.tint),
                        ) {
                            RecipicIcon(
                                name = RecipicIconName.Spark,
                                size = 18.dp,
                                tint = colors.accent,
                            )
                        }
                        Text(
                            text = strings.chatAssistantName,
                            style = RecipicTheme.typography.cardTitle,
                            color = colors.ink,
                        )
                    }
                }

                items(messages, key = { it.id }) { msg ->
                    val isUser = msg.sender == "user"
                    Column(
                        verticalArrangement = Arrangement.spacedBy(RecipicSpacing.md),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        // Message bubble matching Figma 2:67
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(RecipicRadius.bubble))
                                .background(if (isUser) colors.tint else colors.surface)
                                .border(
                                    width = 1.dp,
                                    color = if (isUser) colors.orange.copy(alpha = 0.25f) else colors.line,
                                    shape = RoundedCornerShape(RecipicRadius.bubble),
                                )
                                .padding(RecipicSpacing.base),
                        ) {
                            Text(
                                text = msg.message,
                                style = if (isUser) RecipicTheme.typography.rowTitle else RecipicTheme.typography.body,
                                color = colors.ink,
                            )
                        }

                        // Subtle in-app AI content reporting action (Google Play AI policy)
                        if (!isUser) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(RecipicRadius.chip))
                                    .clickable(role = Role.Button) { onReportAiMessage(msg) }
                                    .padding(horizontal = 6.dp, vertical = 2.dp),
                            ) {
                                RecipicIcon(
                                    name = RecipicIconName.Alert,
                                    size = 13.dp,
                                    tint = colors.muted,
                                )
                                Text(
                                    text = strings.reportActionLabel,
                                    style = RecipicTheme.typography.metaRegular,
                                    color = colors.muted,
                                )
                            }
                        }

                        // Dish-specific online-photo Recipe Recommendation Card(s)
                        if (!isUser && msg.recommendedRecipes.isNotEmpty()) {
                            msg.recommendedRecipes.forEach { rec ->
                                ChatRecipeRecommendationCard(
                                    recommendation = rec,
                                    userAllergies = userState.allergies,
                                    strings = strings,
                                    onViewFullRecipe = { onOpenRecommendedRecipe(rec) },
                                )
                            }
                        }

                        // Real YouTube Video Recommendation Card(s) (ONLY shown when verified real results exist)
                        if (!isUser && msg.resolvedVideos.isNotEmpty()) {
                            msg.resolvedVideos.forEach { video ->
                                RecipicVideoCard(
                                    video = video,
                                    strings = strings,
                                    primaryExternalButton = true,
                                    onOpenInAppPlayer = { onOpenVideoPlayer(video) },
                                    onWatchOnYouTube = { openExternalYouTubeVideo(context, video.videoId) },
                                )
                            }
                        }

                        // Optional "Find Cooking Videos" row matching Figma 2:67
                        if (!isUser && msg.videoSuggestion != null) {
                            RecipicListRow(
                                title = strings.chatFindCookingVideos,
                                subtitle = msg.videoSuggestion.dishName,
                                leadingIcon = RecipicIconName.Play,
                                onClick = { onOpenCookingVideos(msg.videoSuggestion.dishName) },
                            )
                        }
                    }
                }
            }

            // Assistant Typing Indicator matching Figma 2:69
            if (uiState.isSending) {
                item(key = "assistant_typing") {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(RecipicSpacing.md),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(RecipicRadius.bubble))
                            .background(colors.tint)
                            .padding(RecipicSpacing.base),
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.5.dp,
                            color = colors.orange,
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = strings.chatTypingTitle,
                                style = RecipicTheme.typography.calloutTitle,
                                color = colors.ink,
                            )
                            Text(
                                text = strings.chatTypingSub,
                                style = RecipicTheme.typography.hint,
                                color = colors.sub,
                            )
                        }
                    }
                }
            }

            // Inline Chat Error + Retry Card matching Figma 2:79 / 2:81
            if (uiState.error != null) {
                item(key = "chat_error") {
                    RecipicStateCard(
                        icon = RecipicIconName.Alert,
                        eyebrow = strings.chatErrorEyebrow,
                        title = strings.chatErrorTitle,
                        description = uiState.error.safeMessage,
                    ) {
                        RecipicButton(
                            label = strings.chatErrorRetry,
                            onClick = onRetryFailed,
                        )
                    }
                }
            }
        }

        // Bottom Message Composer Bar (IME-aware, multiline, proper disabled state)
        val canSend = uiState.draftInput.trim().isNotEmpty() && !uiState.isSending
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(RecipicSpacing.sm),
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.bg)
                .padding(horizontal = RecipicSpacing.screenHorizontal, vertical = RecipicSpacing.sm),
        ) {
            RecipicTextField(
                value = uiState.draftInput,
                onValueChange = onUpdateDraft,
                placeholder = strings.chatPlaceholder,
                isSearch = true,
                enabled = !uiState.isSending,
                singleLine = false,
                maxLines = 4,
                maxLength = 2000,
                imeAction = ImeAction.Send,
                onImeAction = { if (canSend) onSendDraft() },
                modifier = Modifier.weight(1f),
            )
            RecipicIconButton(
                icon = RecipicIconName.Send,
                contentDescription = strings.chatSendContentDesc,
                size = RecipicMetrics.inputMinHeight,
                iconSize = 20.dp,
                containerColor = if (canSend) colors.tint else colors.surface,
                iconTint = if (canSend) colors.orange else colors.muted,
                bordered = true,
                enabled = canSend,
                onClick = onSendDraft,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChatRecipeRecommendationCard(
    recommendation: ChatRecommendedRecipeItem,
    userAllergies: List<String>,
    strings: RecipicStrings,
    onViewFullRecipe: () -> Unit,
) {
    val colors = RecipicTheme.colors
    val cardShape = RoundedCornerShape(RecipicRadius.card)
    val thumbShape = RoundedCornerShape(RecipicRadius.thumb)

    val allergyConflicts = remember(recommendation, userAllergies) {
        val text = buildString {
            append(recommendation.dishName).append(' ')
            recommendation.allergens.forEach { append(it).append(' ') }
            recommendation.ingredientPreview.forEach { append(it).append(' ') }
        }
        AllergySafetyValidator.findConflictingAllergies(text, userAllergies)
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(RecipicSpacing.md),
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(colors.card)
            .border(1.dp, colors.line, cardShape)
            .padding(RecipicSpacing.cardPadding),
    ) {
        // Dish-specific verified online food image OR neutral branded unavailable placeholder
        val meta = recommendation.imageMetadata
        if (meta != null) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp)
                        .clip(thumbShape)
                        .background(colors.surface),
                ) {
                    AsyncImage(
                        model = meta.imageUrl,
                        contentDescription = recommendation.dishName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                Text(
                    text = meta.attribution,
                    style = RecipicTheme.typography.metaRegular,
                    color = colors.muted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        } else {
            RecipicImagePlaceholder(
                height = 152.dp,
                loading = !recommendation.imageLookupCompleted,
                label = strings.chatImageUnavailable,
                cornerRadius = RecipicRadius.thumb,
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = recommendation.dishName,
                style = RecipicTheme.typography.sectionTitle,
                color = colors.ink,
            )
            val metaParts = buildList {
                recommendation.prepTime?.let { add("$it ${strings.minSuffix} ${strings.prepLabel.lowercase()}") }
                recommendation.cookTime?.let { add("$it ${strings.minSuffix} ${strings.cookLabel.lowercase()}") }
                recommendation.servings?.let { add("$it ${strings.servingsSuffix}") }
                recommendation.estimatedCostPHP?.let { add("${RecipicLocalization.formatPhp(it)} ${strings.estSuffix}") }
            }
            if (metaParts.isNotEmpty()) {
                Text(
                    text = metaParts.joinToString(" · "),
                    style = RecipicTheme.typography.meta,
                    color = colors.sub,
                )
            }
            Text(
                text = recommendation.description,
                style = RecipicTheme.typography.body,
                color = colors.sub,
            )
        }

        if (recommendation.ingredientPreview.isNotEmpty()) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                recommendation.ingredientPreview.forEach { ing ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(RecipicRadius.chip))
                            .background(colors.surface)
                            .border(1.dp, colors.line, RoundedCornerShape(RecipicRadius.chip))
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                    ) {
                        Text(
                            text = ing,
                            style = RecipicTheme.typography.meta,
                            color = colors.sub,
                            maxLines = 1,
                        )
                    }
                }
            }
        }

        if (allergyConflicts.isNotEmpty()) {
            RecipicCalloutCard(
                icon = RecipicIconName.Alert,
                title = strings.recipeAllergyWarningTitle,
                description = "${strings.recipeAllergyWarningPrefix} ${allergyConflicts.joinToString(", ")}. ${strings.allergyCalloutDesc}",
            )
        }

        RecipicButton(
            label = strings.chatViewFullRecipe,
            onClick = onViewFullRecipe,
        )
    }
}

@Composable
private fun ConversationManagerDialog(
    conversations: List<ChatConversationModel>,
    activeConversationId: String?,
    hasMessages: Boolean,
    strings: RecipicStrings,
    onNewConversation: () -> Unit,
    onRequestClear: () -> Unit,
    onSelectConversation: (ChatConversationModel) -> Unit,
    onDeleteConversation: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = RecipicTheme.colors
    Dialog(onDismissRequest = onDismiss) {
        Column(
            verticalArrangement = Arrangement.spacedBy(RecipicSpacing.md),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(RecipicRadius.dialog))
                .background(colors.card)
                .border(1.dp, colors.line, RoundedCornerShape(RecipicRadius.dialog))
                .padding(RecipicSpacing.dialogPadding),
        ) {
            Text(
                text = strings.chatConversationsTitle,
                style = RecipicTheme.typography.dialogTitle,
                color = colors.ink,
            )

            RecipicButton(
                label = strings.chatNewConversation,
                icon = RecipicIconName.Plus,
                onClick = onNewConversation,
            )

            if (hasMessages) {
                RecipicButton(
                    label = strings.chatClearConversation,
                    variant = RecipicButtonVariant.Quiet,
                    onClick = onRequestClear,
                )
            }

            if (conversations.isEmpty()) {
                Text(
                    text = strings.chatNoConversations,
                    style = RecipicTheme.typography.hint,
                    color = colors.sub,
                )
            } else {
                Column(
                    verticalArrangement = Arrangement.spacedBy(RecipicSpacing.sm),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 260.dp)
                        .verticalScroll(rememberScrollState()),
                ) {
                    conversations.forEach { conv ->
                        val isActive = conv.id == activeConversationId
                        val rowShape = RoundedCornerShape(RecipicRadius.row)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(RecipicSpacing.sm),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(rowShape)
                                .background(if (isActive) colors.tint else colors.surface)
                                .border(
                                    1.dp,
                                    if (isActive) colors.orange else colors.line,
                                    rowShape,
                                )
                                .clickable(role = Role.Button) { onSelectConversation(conv) }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = conv.title,
                                    style = RecipicTheme.typography.rowTitle,
                                    color = colors.ink,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (conv.recipeContext != null) {
                                    Text(
                                        text = "${strings.chatContextBannerPrefix}: ${conv.recipeContext.dishName}",
                                        style = RecipicTheme.typography.metaRegular,
                                        color = colors.accent,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                            RecipicIconButton(
                                icon = RecipicIconName.Close,
                                contentDescription = strings.chatDeleteConversation,
                                size = 32.dp,
                                iconSize = 14.dp,
                                containerColor = colors.card,
                                iconTint = colors.muted,
                                onClick = { onDeleteConversation(conv.id) },
                            )
                        }
                    }
                }
            }

            RecipicButton(
                label = strings.cancel,
                variant = RecipicButtonVariant.Quiet,
                onClick = onDismiss,
            )
        }
    }
}
