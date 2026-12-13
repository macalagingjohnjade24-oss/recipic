package com.recipic.app.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import coil3.compose.AsyncImage
import com.recipic.app.R
import com.recipic.app.data.local.LocalDrawableResolver
import com.recipic.app.data.model.RecipeModel
import com.recipic.app.i18n.RecipicLocalization
import com.recipic.app.i18n.RecipicStrings
import com.recipic.app.ui.theme.RecipicRadius
import com.recipic.app.ui.theme.RecipicSpacing
import com.recipic.app.ui.theme.RecipicTheme

@Composable
fun RecipicScreenIntro(
    eyebrow: String,
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
) {
    val colors = RecipicTheme.colors
    Column(
        verticalArrangement = Arrangement.spacedBy(RecipicSpacing.xs),
        modifier = modifier.fillMaxWidth(),
    ) {
        Text(
            text = eyebrow.uppercase(),
            style = RecipicTheme.typography.eyebrow,
            color = colors.accent,
        )
        Text(
            text = title,
            style = RecipicTheme.typography.display,
            color = colors.ink,
        )
        if (!subtitle.isNullOrBlank()) {
            Text(
                text = subtitle,
                style = RecipicTheme.typography.body,
                color = colors.sub,
            )
        }
    }
}

@Composable
fun RecipicStateCard(
    eyebrow: String,
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    icon: RecipicIconName = RecipicIconName.Spark,
    loading: Boolean = false,
    content: (@Composable ColumnScope.() -> Unit)? = null,
) {
    val colors = RecipicTheme.colors
    Column(
        verticalArrangement = Arrangement.spacedBy(13.dp),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(RecipicRadius.feature))
            .background(colors.surface)
            .padding(RecipicSpacing.stateCardPadding),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .clip(RoundedCornerShape(RecipicRadius.card))
                .background(colors.tint)
                .padding(15.dp),
        ) {
            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(30.dp),
                    strokeWidth = 3.dp,
                    color = colors.orange,
                )
            } else {
                RecipicIcon(
                    name = icon,
                    size = 30.dp,
                    tint = colors.accent,
                )
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text(
                text = eyebrow.uppercase(),
                style = RecipicTheme.typography.eyebrow,
                color = colors.accent,
            )
            Text(
                text = title,
                style = RecipicTheme.typography.sectionTitle,
                color = colors.ink,
            )
            Text(
                text = description,
                style = RecipicTheme.typography.body,
                color = colors.sub,
            )
        }
        content?.invoke(this)
    }
}

@Composable
fun RecipicCalloutCard(
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    icon: RecipicIconName = RecipicIconName.Alert,
) {
    val colors = RecipicTheme.colors
    val shape = RoundedCornerShape(RecipicRadius.callout)
    Row(
        horizontalArrangement = Arrangement.spacedBy(RecipicSpacing.md),
        verticalAlignment = Alignment.Top,
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.tint)
            .padding(RecipicSpacing.cardPadding),
    ) {
        RecipicIcon(
            name = icon,
            size = 20.dp,
            tint = colors.accent,
        )
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = title,
                style = RecipicTheme.typography.calloutTitle,
                color = colors.ink,
            )
            Text(
                text = description,
                style = RecipicTheme.typography.hint,
                color = colors.sub,
            )
        }
    }
}

@Composable
fun RecipicListRow(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    leadingIcon: RecipicIconName? = null,
    leadingImageUri: String? = null,
    trailingText: String? = null,
    showChevron: Boolean = true,
    onClick: (() -> Unit)? = null,
) {
    val colors = RecipicTheme.colors
    val shape = RoundedCornerShape(RecipicRadius.row)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(RecipicSpacing.md),
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.card)
            .border(1.dp, colors.line, shape)
            .then(
                if (onClick != null) {
                    Modifier.clickable(role = Role.Button, onClick = onClick)
                } else {
                    Modifier
                }
            )
            .padding(
                horizontal = RecipicSpacing.rowPaddingX,
                vertical = RecipicSpacing.rowPaddingY,
            ),
    ) {
        if (!leadingImageUri.isNullOrBlank()) {
            AsyncImage(
                model = leadingImageUri,
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(RecipicRadius.item))
                    .background(colors.surface),
            )
        } else if (leadingIcon != null) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(RecipicRadius.item))
                    .background(colors.tint),
            ) {
                RecipicIcon(
                    name = leadingIcon,
                    size = 18.dp,
                    tint = colors.accent,
                )
            }
        }
        Column(
            verticalArrangement = Arrangement.spacedBy(2.dp),
            modifier = Modifier.weight(1f),
        ) {
            Text(
                text = title,
                style = RecipicTheme.typography.rowTitle,
                color = colors.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = RecipicTheme.typography.hint,
                    color = colors.sub,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (!trailingText.isNullOrBlank()) {
            Text(
                text = trailingText,
                style = RecipicTheme.typography.meta,
                color = colors.muted,
            )
        }
        if (showChevron && onClick != null) {
            RecipicIcon(
                name = RecipicIconName.Chevron,
                size = 16.dp,
                tint = colors.muted,
            )
        }
    }
}

@Composable
fun RecipicImagePlaceholder(
    height: Dp,
    modifier: Modifier = Modifier,
    loading: Boolean = false,
    label: String = "Image unavailable",
    cornerRadius: Dp = RecipicRadius.card,
) {
    val colors = RecipicTheme.colors
    val shape = RoundedCornerShape(cornerRadius)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(shape)
            .background(colors.surface)
            .border(1.dp, colors.line, shape),
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                strokeWidth = 2.dp,
                color = colors.orange,
            )
        } else {
            RecipicIcon(
                name = RecipicIconName.Image,
                size = 24.dp,
                tint = colors.muted,
            )
        }
        Spacer(modifier = Modifier.height(RecipicSpacing.xs))
        Text(
            text = if (loading) "Finding dish photo..." else label,
            style = RecipicTheme.typography.metaRegular,
            color = colors.muted,
        )
    }
}

@Composable
fun RecipicDialog(
    title: String,
    body: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    dismissLabel: String? = "Cancel",
    destructive: Boolean = false,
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
                text = title,
                style = RecipicTheme.typography.dialogTitle,
                color = colors.ink,
            )
            Text(
                text = body,
                style = RecipicTheme.typography.body,
                color = colors.sub,
            )
            RecipicButton(
                label = confirmLabel,
                variant = if (destructive) RecipicButtonVariant.Destructive else RecipicButtonVariant.Primary,
                onClick = onConfirm,
            )
            if (dismissLabel != null) {
                RecipicButton(
                    label = dismissLabel,
                    variant = RecipicButtonVariant.Quiet,
                    onClick = onDismiss,
                )
            }
        }
    }
}

/**
 * Exact Figma Scan Food feature banner on Home Dashboard (node 2:21):
 * 190dp height, radius 24, adobo photo at 76% alpha, left-to-right dark gradient scrim.
 */
@Composable
fun RecipicScanBanner(
    eyebrow: String,
    title: String,
    subtitle: String,
    ctaLabel: String,
    onScanClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = RecipicTheme.colors
    val shape = RoundedCornerShape(RecipicRadius.feature)
    val scrimBrush = Brush.horizontalGradient(
        colorStops = arrayOf(
            0.0f to Color(0xF50A0605),
            0.65f to Color(0x730D0805),
            1.0f to Color(0x14000000),
        )
    )

    Box(
        contentAlignment = Alignment.CenterStart,
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 190.dp)
            .clip(shape)
            .background(colors.bannerBase),
    ) {
        Image(
            painter = painterResource(id = R.drawable.adobo),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .matchParentSize()
                .alpha(0.76f),
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(scrimBrush),
        )
        Column(
            verticalArrangement = Arrangement.spacedBy(7.dp),
            modifier = Modifier
                .fillMaxWidth(0.74f)
                .widthIn(min = 215.dp)
                .padding(17.dp),
        ) {
            Text(
                text = eyebrow.uppercase(),
                style = RecipicTheme.typography.bannerEyebrow,
                color = colors.bannerEyebrow,
            )
            Text(
                text = title,
                style = RecipicTheme.typography.bannerTitle,
                color = colors.paper,
            )
            Text(
                text = subtitle,
                style = RecipicTheme.typography.meta,
                color = colors.paper,
            )
            Spacer(modifier = Modifier.height(RecipicSpacing.xs))
            RecipicButton(
                label = ctaLabel,
                fullWidth = false,
                onClick = onScanClick,
                modifier = Modifier.widthIn(min = 145.dp),
            )
        }
    }
}

@Composable
fun RecipicDishPhoto(
    recipe: RecipeModel,
    height: Dp,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = RecipicRadius.thumb,
) {
    val colors = RecipicTheme.colors
    val shape = RoundedCornerShape(cornerRadius)
    val localRes = if (!recipe.isAIGenerated) {
        LocalDrawableResolver.resolveByKey(recipe.imageKey)
            ?: LocalDrawableResolver.matchSeededDishDrawable(recipe.dishName)
    } else {
        null
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(shape)
            .background(colors.surface),
    ) {
        when {
            !recipe.imageUri.isNullOrBlank() -> {
                AsyncImage(
                    model = recipe.imageUri,
                    contentDescription = recipe.dishName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            localRes != null -> {
                Image(
                    painter = painterResource(id = localRes),
                    contentDescription = recipe.dishName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            else -> {
                RecipicIcon(
                    name = RecipicIconName.Image,
                    size = 22.dp,
                    tint = colors.muted,
                )
            }
        }
    }
}

/**
 * Exact Figma Recipe card (Home Popular carousel & 2-col grid):
 * bg: card, 1dp line border, rounded-20, padding 10, gap 8, rounded-13 photo, 16sp bold title, 12sp meta.
 */
@Composable
fun RecipicRecipeCard(
    recipe: RecipeModel,
    strings: RecipicStrings,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    imageHeight: Dp = 92.dp,
) {
    val colors = RecipicTheme.colors
    val shape = RoundedCornerShape(RecipicRadius.card)
    val totalMinutes = recipe.preparationTime + recipe.cookingTime
    val costPart = if (recipe.estimatedCostPHP != null) {
        "  ·  ${RecipicLocalization.formatPhp(recipe.estimatedCostPHP)} ${strings.estSuffix}"
    } else {
        ""
    }
    val meta = "$totalMinutes ${strings.minSuffix}  ·  ${recipe.difficulty}$costPart"

    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
            .clip(shape)
            .background(colors.card)
            .border(1.dp, colors.line, shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(RecipicSpacing.recipeCardPadding),
    ) {
        RecipicDishPhoto(
            recipe = recipe,
            height = imageHeight,
            cornerRadius = RecipicRadius.thumb,
        )
        Text(
            text = recipe.dishName,
            style = RecipicTheme.typography.cardTitle,
            color = colors.ink,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = meta,
            style = RecipicTheme.typography.meta,
            color = colors.sub,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * Exact Figma Featured Recipe card (Home node 2:496):
 * bg: card, 1dp line border, rounded-20, padding 10, gap 9, inset 178dp rounded-13 photo.
 */
@Composable
fun RecipicFeaturedRecipeCard(
    recipe: RecipeModel,
    strings: RecipicStrings,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = RecipicTheme.colors
    val shape = RoundedCornerShape(RecipicRadius.card)
    val totalMinutes = recipe.preparationTime + recipe.cookingTime

    Column(
        verticalArrangement = Arrangement.spacedBy(9.dp),
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.card)
            .border(1.dp, colors.line, shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(RecipicSpacing.recipeCardPadding),
    ) {
        RecipicDishPhoto(
            recipe = recipe,
            height = 178.dp,
            cornerRadius = RecipicRadius.thumb,
        )
        Text(
            text = recipe.dishName,
            style = RecipicTheme.typography.cardTitle,
            color = colors.ink,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = "$totalMinutes ${strings.minSuffix}  ·  ${strings.viewRecipe}",
            style = RecipicTheme.typography.meta,
            color = colors.sub,
            maxLines = 1,
        )
        Text(
            text = recipe.description,
            style = RecipicTheme.typography.hint,
            color = colors.sub,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
