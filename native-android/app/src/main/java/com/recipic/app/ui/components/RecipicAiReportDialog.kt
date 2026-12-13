package com.recipic.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.recipic.app.data.repository.AiReportCategory
import com.recipic.app.data.repository.AiReportTarget
import com.recipic.app.i18n.RecipicStrings
import com.recipic.app.ui.theme.RecipicRadius
import com.recipic.app.ui.theme.RecipicSpacing
import com.recipic.app.ui.theme.RecipicTheme

data class AiReportDialogUiState(
    val target: AiReportTarget? = null,
    val isSubmitting: Boolean = false,
    val submittedReportId: String? = null,
    val errorMessage: String? = null,
)

/**
 * In-app AI content reporting dialog satisfying Google Play's AI-Generated Content policy
 * without leaving the current conversation or recipe screen.
 */
@Composable
fun RecipicAiReportDialog(
    state: AiReportDialogUiState,
    strings: RecipicStrings,
    onSubmit: (category: AiReportCategory, note: String) -> Unit,
    onDismiss: () -> Unit,
) {
    val target = state.target ?: return
    val colors = RecipicTheme.colors

    var selectedCategory by remember(target) { mutableStateOf(AiReportCategory.UNSAFE_COOKING) }
    var note by remember(target) { mutableStateOf("") }

    val categories = listOf(
        AiReportCategory.UNSAFE_COOKING to strings.reportCatUnsafeCooking,
        AiReportCategory.ALLERGY_DIETARY_SAFETY to strings.reportCatAllergySafety,
        AiReportCategory.HARMFUL_INAPPROPRIATE to strings.reportCatHarmful,
        AiReportCategory.MISLEADING_INFO to strings.reportCatMisleading,
        AiReportCategory.OTHER to strings.reportCatOther,
    )

    Dialog(onDismissRequest = { if (!state.isSubmitting) onDismiss() }) {
        Column(
            verticalArrangement = Arrangement.spacedBy(RecipicSpacing.md),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 620.dp)
                .clip(RoundedCornerShape(RecipicRadius.dialog))
                .background(colors.card)
                .border(1.dp, colors.line, RoundedCornerShape(RecipicRadius.dialog))
                .padding(RecipicSpacing.dialogPadding)
                .verticalScroll(rememberScrollState()),
        ) {
            if (!state.submittedReportId.isNullOrBlank()) {
                // Real server-confirmed report receipt
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(RecipicRadius.item))
                        .background(colors.tint),
                ) {
                    RecipicIcon(
                        name = RecipicIconName.Check,
                        size = 20.dp,
                        tint = colors.accent,
                    )
                }
                Text(
                    text = strings.reportSuccessTitle,
                    style = RecipicTheme.typography.dialogTitle,
                    color = colors.ink,
                )
                Text(
                    text = strings.reportSuccessBody,
                    style = RecipicTheme.typography.body,
                    color = colors.sub,
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(RecipicRadius.control))
                        .background(colors.surface)
                        .border(1.dp, colors.line, RoundedCornerShape(RecipicRadius.control))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                ) {
                    Text(
                        text = "${strings.reportReferencePrefix} ${state.submittedReportId}",
                        style = RecipicTheme.typography.meta,
                        color = colors.ink,
                    )
                }
                RecipicButton(
                    label = strings.doneLabel,
                    onClick = onDismiss,
                )
            } else {
                Text(
                    text = strings.reportDialogTitle,
                    style = RecipicTheme.typography.dialogTitle,
                    color = colors.ink,
                )
                Text(
                    text = strings.reportDialogSub,
                    style = RecipicTheme.typography.bodySmall,
                    color = colors.sub,
                )

                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    categories.forEach { (category, label) ->
                        val selected = selectedCategory == category
                        val rowShape = RoundedCornerShape(RecipicRadius.row)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(rowShape)
                                .background(if (selected) colors.tint else colors.surface)
                                .border(
                                    1.dp,
                                    if (selected) colors.orange else colors.line,
                                    rowShape,
                                )
                                .clickable(enabled = !state.isSubmitting, role = Role.RadioButton) {
                                    selectedCategory = category
                                }
                                .padding(horizontal = 12.dp, vertical = 11.dp),
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .border(
                                        width = if (selected) 5.dp else 1.5.dp,
                                        color = if (selected) colors.orange else colors.muted,
                                        shape = CircleShape,
                                    ),
                            ) {}
                            Text(
                                text = label,
                                style = RecipicTheme.typography.rowTitle,
                                color = colors.ink,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }

                RecipicTextField(
                    value = note,
                    onValueChange = { note = it },
                    placeholder = strings.reportNotePlaceholder,
                    enabled = !state.isSubmitting,
                    singleLine = false,
                    maxLines = 3,
                    maxLength = 500,
                    imeAction = ImeAction.Done,
                )

                if (!state.errorMessage.isNullOrBlank()) {
                    RecipicCalloutCard(
                        icon = RecipicIconName.Alert,
                        title = strings.reportErrorTitle,
                        description = state.errorMessage,
                    )
                }

                RecipicButton(
                    label = strings.reportSubmitLabel,
                    loading = state.isSubmitting,
                    enabled = !state.isSubmitting,
                    onClick = { onSubmit(selectedCategory, note) },
                )
                RecipicButton(
                    label = strings.cancel,
                    variant = RecipicButtonVariant.Quiet,
                    enabled = !state.isSubmitting,
                    onClick = onDismiss,
                )
            }
        }
    }
}
