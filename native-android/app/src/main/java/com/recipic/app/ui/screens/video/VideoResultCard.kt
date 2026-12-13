package com.recipic.app.ui.screens.video

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.recipic.app.data.model.YouTubeVideoItem
import com.recipic.app.data.video.YouTubeEmbedHelper
import com.recipic.app.i18n.RecipicStrings
import com.recipic.app.ui.components.RecipicButton
import com.recipic.app.ui.components.RecipicButtonVariant
import com.recipic.app.ui.components.RecipicIcon
import com.recipic.app.ui.components.RecipicIconName
import com.recipic.app.ui.theme.RecipicRadius
import com.recipic.app.ui.theme.RecipicSpacing
import com.recipic.app.ui.theme.RecipicTheme

/**
 * Safely opens an official HTTPS YouTube URL in the YouTube app or device browser.
 */
fun openExternalHttpsUrl(context: Context, url: String): Boolean {
    val clean = url.trim()
    if (!clean.startsWith("https://")) return false
    return runCatching {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(clean)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        true
    }.getOrDefault(false)
}

fun openExternalYouTubeVideo(context: Context, videoId: String): Boolean {
    if (!YouTubeEmbedHelper.isValidVideoId(videoId)) return false
    return openExternalHttpsUrl(context, YouTubeEmbedHelper.buildWatchUrl(videoId))
}

/**
 * Exact Figma YouTube Video Recommendation / Search Result card (Section 08, nodes 2:86 / 2:87).
 *
 * Interaction contract:
 * - Tapping the video thumbnail or card opens the in-app YouTube player directly (no separate
 *   "Play inside Recipic" / "Play in App" button).
 * - Displays ONLY real YouTube thumbnails returned by the YouTube Data API v3.
 * - Preserves the visible "Watch on YouTube" button for external playback.
 */
@Composable
fun RecipicVideoCard(
    video: YouTubeVideoItem,
    strings: RecipicStrings,
    onOpenInAppPlayer: () -> Unit,
    onWatchOnYouTube: () -> Unit,
    modifier: Modifier = Modifier,
    primaryExternalButton: Boolean = false,
) {
    val colors = RecipicTheme.colors
    val cardShape = RoundedCornerShape(RecipicRadius.card)
    val thumbShape = RoundedCornerShape(RecipicRadius.thumb)

    Column(
        verticalArrangement = Arrangement.spacedBy(RecipicSpacing.md),
        modifier = modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(colors.card)
            .border(1.dp, colors.line, cardShape)
            .clickable(role = Role.Button, onClickLabel = video.title, onClick = onOpenInAppPlayer)
            .padding(RecipicSpacing.cardPadding),
    ) {
        // Real 16:9 YouTube thumbnail — tapping opens the in-app player directly
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clip(thumbShape)
                .background(colors.surface)
                .clickable(role = Role.Button, onClickLabel = "Play ${video.title}", onClick = onOpenInAppPlayer),
        ) {
            if (!video.thumbnailUrl.isNullOrBlank()) {
                AsyncImage(
                    model = video.thumbnailUrl,
                    contentDescription = video.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                RecipicIcon(
                    name = RecipicIconName.Play,
                    size = 32.dp,
                    tint = colors.muted,
                )
            }

            // Centered circular play indicator matching Figma video cards
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(colors.orange),
            ) {
                RecipicIcon(
                    name = RecipicIconName.Play,
                    size = 22.dp,
                    tint = colors.paper,
                    filled = true,
                )
            }

            if (!video.duration.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(10.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xCC111111))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = video.duration,
                        style = RecipicTheme.typography.meta,
                        color = Color.White,
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = strings.videosGuideBadge,
                style = RecipicTheme.typography.eyebrow,
                color = colors.accent,
            )
            Text(
                text = video.title,
                style = RecipicTheme.typography.cardTitle,
                color = colors.ink,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            val metaLine = listOfNotNull(
                video.channelName.takeIf { it.isNotBlank() },
                video.duration?.takeIf { it.isNotBlank() },
            ).joinToString("  ·  ")
            if (metaLine.isNotBlank()) {
                Text(
                    text = metaLine,
                    style = RecipicTheme.typography.hint,
                    color = colors.sub,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        RecipicButton(
            label = strings.watchOnYouTube,
            icon = RecipicIconName.Play,
            variant = if (primaryExternalButton) RecipicButtonVariant.Primary else RecipicButtonVariant.Quiet,
            onClick = onWatchOnYouTube,
        )
    }
}
