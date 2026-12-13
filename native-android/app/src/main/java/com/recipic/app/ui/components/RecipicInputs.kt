package com.recipic.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.recipic.app.ui.theme.RecipicMetrics
import com.recipic.app.ui.theme.RecipicRadius
import com.recipic.app.ui.theme.RecipicSpacing
import com.recipic.app.ui.theme.RecipicTheme

@Composable
fun RecipicTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    isSearch: Boolean = false,
    enabled: Boolean = true,
    singleLine: Boolean = true,
    maxLines: Int = if (singleLine) 1 else 4,
    maxLength: Int? = null,
    imeAction: ImeAction = if (isSearch) ImeAction.Search else ImeAction.Done,
    onImeAction: (() -> Unit)? = null,
    onClear: (() -> Unit)? = null,
) {
    val colors = RecipicTheme.colors
    val shape = RoundedCornerShape(RecipicRadius.control)

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(RecipicSpacing.sm),
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = RecipicMetrics.inputMinHeight)
            .clip(shape)
            .background(colors.input)
            .border(1.dp, colors.line, shape)
            .padding(
                horizontal = RecipicSpacing.inputPaddingX,
                vertical = RecipicSpacing.inputPaddingY,
            ),
    ) {
        if (isSearch) {
            RecipicIcon(
                name = RecipicIconName.Search,
                size = 18.dp,
                tint = colors.muted,
            )
        }

        Box(modifier = Modifier.weight(1f)) {
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    style = RecipicTheme.typography.body,
                    color = colors.muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            BasicTextField(
                value = value,
                onValueChange = { incoming ->
                    if (maxLength == null || incoming.length <= maxLength) {
                        onValueChange(incoming)
                    }
                },
                enabled = enabled,
                singleLine = singleLine,
                maxLines = maxLines,
                textStyle = RecipicTheme.typography.body.copy(color = colors.ink),
                cursorBrush = SolidColor(colors.orange),
                keyboardOptions = KeyboardOptions(imeAction = imeAction),
                keyboardActions = KeyboardActions(
                    onSearch = { onImeAction?.invoke() },
                    onDone = { onImeAction?.invoke() },
                    onSend = { onImeAction?.invoke() },
                ),
                modifier = Modifier.fillMaxWidth(),
            )
        }

        if (value.isNotEmpty() && onClear != null && enabled) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .clip(RoundedCornerShape(RecipicRadius.chip))
                    .clickable(role = Role.Button, onClick = onClear)
                    .padding(4.dp),
            ) {
                RecipicIcon(
                    name = RecipicIconName.Close,
                    size = 16.dp,
                    tint = colors.muted,
                    contentDescription = "Clear",
                )
            }
        }
    }
}

/**
 * Exact Figma category FilterChip (Home node 2:21):
 * Selected -> warm tint background (#FFF0E8 / #392219) + accent text.
 * Unselected -> neutral surface background + sub text.
 */
@Composable
fun RecipicFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = RecipicTheme.colors
    val shape = RoundedCornerShape(RecipicRadius.chip)
    val bg = if (selected) colors.tint else colors.surface
    val fg = if (selected) colors.accent else colors.sub

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .defaultMinSize(minHeight = RecipicMetrics.chipMinHeight)
            .clip(shape)
            .background(bg)
            .clickable(role = Role.Tab, onClick = onClick)
            .padding(
                horizontal = RecipicSpacing.chipPaddingX,
                vertical = RecipicSpacing.chipPaddingY,
            ),
    ) {
        Text(
            text = label,
            style = RecipicTheme.typography.chip,
            color = fg,
            maxLines = 1,
        )
    }
}

/**
 * Exact Figma single-choice RadioOptionItem (Personal Setup node 2:12):
 * minHeight 54dp, rounded-14, tint when selected else surface, 22dp circle with orange fill + check.
 */
@Composable
fun RecipicRadioOptionItem(
    title: String,
    selected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
) {
    val colors = RecipicTheme.colors
    val rowShape = RoundedCornerShape(RecipicRadius.control)

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 54.dp)
            .clip(rowShape)
            .background(if (selected) colors.tint else colors.surface)
            .clickable(role = Role.RadioButton, onClick = onSelect)
            .padding(horizontal = 14.dp, vertical = 11.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(if (selected) colors.orange else colors.card)
                .border(
                    width = 1.5.dp,
                    color = if (selected) colors.orange else colors.line,
                    shape = CircleShape,
                ),
        ) {
            if (selected) {
                RecipicIcon(
                    name = RecipicIconName.Check,
                    size = 12.dp,
                    tint = colors.paper,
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
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = RecipicTheme.typography.metaRegular,
                    color = colors.sub,
                )
            }
        }
    }
}

/**
 * Exact Figma multi-choice ChoiceCheckItem (Dietary & Allergies nodes 2:14, 2:16):
 * minHeight 48dp, rounded-14, tint when selected else surface, rounded-6 square with check or plus.
 */
@Composable
fun RecipicChoiceCheckItem(
    label: String,
    selected: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
) {
    val colors = RecipicTheme.colors
    val rowShape = RoundedCornerShape(RecipicRadius.control)
    val boxShape = RoundedCornerShape(RecipicRadius.xs)

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = RecipicMetrics.choiceMinHeight)
            .clip(rowShape)
            .background(if (selected) colors.tint else colors.surface)
            .clickable(role = Role.Checkbox, onClick = onToggle)
            .padding(horizontal = 14.dp, vertical = 10.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(22.dp)
                .clip(boxShape)
                .background(if (selected) colors.orange else colors.card)
                .border(
                    width = 1.dp,
                    color = if (selected) colors.orange else colors.line,
                    shape = boxShape,
                ),
        ) {
            RecipicIcon(
                name = if (selected) RecipicIconName.Check else RecipicIconName.Plus,
                size = 14.dp,
                tint = if (selected) colors.paper else colors.sub,
            )
        }
        Column(
            verticalArrangement = Arrangement.spacedBy(2.dp),
            modifier = Modifier.weight(1f),
        ) {
            Text(
                text = label,
                style = RecipicTheme.typography.rowTitle,
                color = colors.ink,
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = RecipicTheme.typography.metaRegular,
                    color = colors.sub,
                )
            }
        }
    }
}
