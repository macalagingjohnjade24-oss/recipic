package com.recipic.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.recipic.app.ui.theme.RecipicMetrics
import com.recipic.app.ui.theme.RecipicRadius
import com.recipic.app.ui.theme.RecipicSpacing
import com.recipic.app.ui.theme.RecipicTheme

enum class RecipicButtonVariant {
    Primary,
    Secondary,
    Quiet,
    Destructive,
}

@Composable
fun RecipicButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: RecipicButtonVariant = RecipicButtonVariant.Primary,
    icon: RecipicIconName? = null,
    enabled: Boolean = true,
    loading: Boolean = false,
    fullWidth: Boolean = true,
) {
    val colors = RecipicTheme.colors
    val shape = RoundedCornerShape(RecipicRadius.control)

    val containerColor = when (variant) {
        RecipicButtonVariant.Primary -> colors.orange
        RecipicButtonVariant.Secondary -> colors.tint
        RecipicButtonVariant.Quiet -> colors.surface
        RecipicButtonVariant.Destructive -> colors.bad
    }
    val contentColor = when (variant) {
        RecipicButtonVariant.Primary -> colors.paper
        RecipicButtonVariant.Secondary -> colors.accent
        RecipicButtonVariant.Quiet -> colors.ink
        RecipicButtonVariant.Destructive -> colors.paper
    }
    val border = when (variant) {
        RecipicButtonVariant.Quiet -> BorderStroke(1.dp, colors.line)
        else -> null
    }

    val isInteractive = enabled && !loading
    Button(
        onClick = onClick,
        enabled = isInteractive,
        shape = shape,
        border = border,
        contentPadding = PaddingValues(
            horizontal = RecipicSpacing.buttonPaddingX,
            vertical = RecipicSpacing.buttonPaddingY,
        ),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = containerColor.copy(alpha = 0.5f),
            disabledContentColor = contentColor.copy(alpha = 0.7f),
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 0.dp,
            pressedElevation = 0.dp,
            disabledElevation = 0.dp,
        ),
        modifier = modifier
            .then(if (fullWidth) Modifier.fillMaxWidth() else Modifier)
            .defaultMinSize(minHeight = RecipicMetrics.buttonMinHeight),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(RecipicSpacing.iconGap),
        ) {
            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp,
                    color = contentColor,
                )
            } else if (icon != null) {
                RecipicIcon(
                    name = icon,
                    size = 18.dp,
                    tint = contentColor,
                )
            }
            Text(
                text = label,
                style = RecipicTheme.typography.button,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun RecipicIconButton(
    icon: RecipicIconName,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = RecipicMetrics.iconButtonSize,
    iconSize: Dp = 18.dp,
    containerColor: Color = RecipicTheme.colors.surface,
    iconTint: Color = RecipicTheme.colors.ink,
    bordered: Boolean = true,
    enabled: Boolean = true,
) {
    val colors = RecipicTheme.colors
    val shape = RoundedCornerShape(RecipicRadius.control)
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .alpha(if (enabled) 1f else 0.45f)
            .clip(shape)
            .background(containerColor)
            .then(if (bordered) Modifier.border(1.dp, colors.line, shape) else Modifier)
            .clickable(
                enabled = enabled,
                role = Role.Button,
                onClickLabel = contentDescription,
                onClick = onClick,
            ),
    ) {
        RecipicIcon(
            name = icon,
            size = iconSize,
            tint = iconTint,
            contentDescription = contentDescription,
        )
    }
}
