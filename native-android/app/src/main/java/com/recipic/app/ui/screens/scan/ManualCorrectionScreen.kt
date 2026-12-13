package com.recipic.app.ui.screens.scan

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.recipic.app.data.local.SeedRecipes
import com.recipic.app.i18n.RecipicStrings
import com.recipic.app.ui.components.RecipicButton
import com.recipic.app.ui.components.RecipicIcon
import com.recipic.app.ui.components.RecipicIconName
import com.recipic.app.ui.components.RecipicInnerTopBar
import com.recipic.app.ui.components.RecipicScreenIntro
import com.recipic.app.ui.components.RecipicScreenShell
import com.recipic.app.ui.components.RecipicTextField
import com.recipic.app.ui.theme.RecipicRadius
import com.recipic.app.ui.theme.RecipicSpacing
import com.recipic.app.ui.theme.RecipicTheme

/**
 * Exact Figma Manual Dish Correction screen (Section 04 — AI Food Scanning, nodes 2:36 Light / 2:37 Dark).
 * Updates the active scan record using the exact same stable scanId without creating duplicate rows.
 */
@Composable
fun ManualCorrectionScreen(
    activeResult: ActiveScanResult?,
    isSaving: Boolean,
    strings: RecipicStrings,
    onConfirmCorrectedDish: (String) -> Unit,
    onBack: () -> Unit,
) {
    val colors = RecipicTheme.colors
    var dishInput by rememberSaveable(activeResult?.scanId) {
        mutableStateOf(activeResult?.dishName.orEmpty())
    }

    val allSuggestions = remember(activeResult) {
        val ordered = linkedSetOf<String>()
        activeResult?.dishName?.takeIf { it.isNotBlank() }?.let { ordered.add(it) }
        activeResult?.alternatives?.forEach { alt ->
            if (alt.dishName.isNotBlank()) ordered.add(alt.dishName)
        }
        activeResult?.alternativeNames?.forEach { name ->
            if (name.isNotBlank()) ordered.add(name)
        }
        SeedRecipes.all.forEach { ordered.add(it.dishName) }
        listOf(
            "Pork Adobo",
            "Sinigang na Baboy",
            "Sinigang na Isda",
            "Kare-Kare",
            "Filipino Chicken Curry",
            "Bicol Express",
            "Bistek Tagalog",
            "Lechon Kawali",
            "Lumpiang Shanghai",
            "Arroz Caldo",
        ).forEach { ordered.add(it) }
        ordered.toList()
    }

    val filteredSuggestions = remember(allSuggestions, dishInput) {
        val q = dishInput.trim().lowercase()
        if (q.isEmpty()) {
            allSuggestions.take(8)
        } else {
            val matches = allSuggestions.filter { it.lowercase().contains(q) }
            if (matches.isEmpty()) allSuggestions.take(5) else matches.take(8)
        }
    }

    val canSubmit = dishInput.trim().isNotEmpty() && !isSaving

    RecipicScreenShell(
        keyboardAware = true,
        topBar = {
            RecipicInnerTopBar(
                title = strings.correctHeader,
                onBack = onBack,
            )
        },
        bottomControls = {
            RecipicButton(
                label = strings.correctConfirmDish,
                enabled = canSubmit,
                loading = isSaving,
                onClick = {
                    val trimmed = dishInput.trim()
                    if (trimmed.isNotEmpty()) {
                        onConfirmCorrectedDish(trimmed)
                    }
                },
            )
        },
    ) {
        RecipicScreenIntro(
            eyebrow = strings.correctEyebrow,
            title = strings.correctTitle,
            subtitle = strings.correctSub,
        )

        RecipicTextField(
            value = dishInput,
            onValueChange = { dishInput = it },
            placeholder = strings.correctPlaceholder,
            isSearch = true,
            maxLength = 100,
            imeAction = ImeAction.Done,
            onImeAction = {
                val trimmed = dishInput.trim()
                if (trimmed.isNotEmpty() && !isSaving) {
                    onConfirmCorrectedDish(trimmed)
                }
            },
            onClear = { dishInput = "" },
        )

        Text(
            text = strings.correctSuggestedTitle,
            style = RecipicTheme.typography.sectionTitle,
            color = colors.ink,
        )

        Column(
            verticalArrangement = Arrangement.spacedBy(RecipicSpacing.sm),
            modifier = Modifier.fillMaxWidth(),
        ) {
            filteredSuggestions.forEach { suggestion ->
                val isSelected = dishInput.trim().equals(suggestion, ignoreCase = true)
                val rowShape = RoundedCornerShape(RecipicRadius.row)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(RecipicSpacing.md),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(rowShape)
                        .background(if (isSelected) colors.tint else colors.surface)
                        .border(
                            width = 1.dp,
                            color = if (isSelected) colors.orange else colors.line,
                            shape = rowShape,
                        )
                        .clickable(role = Role.Button) {
                            dishInput = suggestion
                        }
                        .padding(
                            horizontal = RecipicSpacing.rowPaddingX,
                            vertical = RecipicSpacing.rowPaddingY,
                        ),
                ) {
                    RecipicIcon(
                        name = if (isSelected) RecipicIconName.Check else RecipicIconName.Search,
                        size = 18.dp,
                        tint = colors.accent,
                    )
                    Text(
                        text = suggestion,
                        style = RecipicTheme.typography.rowTitle,
                        color = colors.ink,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}
