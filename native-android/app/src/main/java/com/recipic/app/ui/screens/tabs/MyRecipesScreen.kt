package com.recipic.app.ui.screens.tabs

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.recipic.app.data.local.ScanHistoryEntity
import com.recipic.app.data.repository.SavedRecipeRecord
import com.recipic.app.i18n.RecipicStrings
import com.recipic.app.ui.components.RecipicButton
import com.recipic.app.ui.components.RecipicButtonVariant
import com.recipic.app.ui.components.RecipicDialog
import com.recipic.app.ui.components.RecipicFilterChip
import com.recipic.app.ui.components.RecipicIconButton
import com.recipic.app.ui.components.RecipicIconName
import com.recipic.app.ui.components.RecipicListRow
import com.recipic.app.ui.components.RecipicLogo
import com.recipic.app.ui.components.RecipicRecipeCard
import com.recipic.app.ui.components.RecipicScreenIntro
import com.recipic.app.ui.components.RecipicStateCard
import com.recipic.app.ui.components.RecipicTextField
import com.recipic.app.ui.theme.RecipicMetrics
import com.recipic.app.ui.theme.RecipicSpacing
import com.recipic.app.ui.theme.RecipicTheme
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Exact Figma My Recipes & Scan History tab (Section 09, nodes 2:95-2:106).
 * Reads persisted Room `saved_recipes` and `scan_history` records, supports live search,
 * category filtering, Manage/Remove saved recipes, and Clear Scan History confirmation.
 */
@Composable
fun MyRecipesScreen(
    savedRecords: List<SavedRecipeRecord>,
    scanHistory: List<ScanHistoryEntity>,
    strings: RecipicStrings,
    onOpenSavedRecipe: (recipeId: String, scanId: String?) -> Unit,
    onRemoveSavedRecipe: (recipeId: String) -> Unit,
    onOpenScannedDish: (scanId: String) -> Unit,
    onOpenScanLinkedRecipe: (recipeId: String, scanId: String) -> Unit,
    onDeleteScanEntry: (scanId: String) -> Unit,
    onClearAllScanHistory: () -> Unit,
    onOpenScanTab: () -> Unit,
) {
    val colors = RecipicTheme.colors
    var activeSegment by rememberSaveable { mutableIntStateOf(0) } // 0 = Saved Recipes, 1 = Scan History
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf("All") }
    var isManageMode by rememberSaveable { mutableStateOf(false) }
    var showClearDialog by remember { mutableStateOf(false) }

    val categories = remember(savedRecords) {
        val base = linkedSetOf("All", "Filipino Ulam", "Rice Meals", "Noodles", "Soup", "Snacks & Desserts")
        savedRecords.forEach { rec ->
            if (rec.recipe.category.isNotBlank()) base.add(rec.recipe.category)
        }
        base.toList()
    }

    val filteredSaved = remember(savedRecords, searchQuery, selectedCategory) {
        val q = searchQuery.trim().lowercase()
        savedRecords.filter { rec ->
            val matchesCat = selectedCategory == "All" ||
                rec.recipe.category.equals(selectedCategory, ignoreCase = true)
            val matchesQuery = q.isEmpty() ||
                rec.recipe.dishName.lowercase().contains(q) ||
                rec.recipe.category.lowercase().contains(q) ||
                rec.recipe.description.lowercase().contains(q) ||
                rec.recipe.ingredients.any { it.name.lowercase().contains(q) }
            matchesCat && matchesQuery
        }
    }

    val filteredScans = remember(scanHistory, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) {
            scanHistory
        } else {
            scanHistory.filter { entry ->
                entry.dishName.lowercase().contains(q) ||
                    entry.category.lowercase().contains(q)
            }
        }
    }

    if (showClearDialog) {
        RecipicDialog(
            title = strings.clearScanConfirmTitle,
            body = strings.clearScanConfirmBody,
            confirmLabel = strings.clearAllLabel,
            dismissLabel = strings.cancel,
            destructive = true,
            onConfirm = {
                showClearDialog = false
                onClearAllScanHistory()
            },
            onDismiss = { showClearDialog = false },
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg),
    ) {
        // Exact Figma My Recipes Top Bar: Title left, Recipic symbol + More icon button right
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
                text = strings.recipesTitle,
                style = RecipicTheme.typography.topBarTitle,
                color = colors.ink,
                modifier = Modifier.weight(1f),
            )
            RecipicLogo(size = 28.dp)
            RecipicIconButton(
                icon = RecipicIconName.More,
                contentDescription = if (activeSegment == 0) strings.manageLabel else strings.clearScanHistory,
                onClick = {
                    if (activeSegment == 0) {
                        if (savedRecords.isNotEmpty()) isManageMode = !isManageMode
                    } else if (scanHistory.isNotEmpty()) {
                        showClearDialog = true
                    }
                },
            )
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(RecipicSpacing.sectionGap),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = RecipicSpacing.screenHorizontal, vertical = RecipicSpacing.md),
        ) {
            RecipicScreenIntro(
                eyebrow = strings.recipesEyebrow,
                title = if (activeSegment == 0) strings.recipesTitle else strings.scanHistoryTitle,
                subtitle = if (activeSegment == 0) strings.recipesSub else strings.scanHistorySub,
            )

            // Search input (matches Figma 2:95)
            RecipicTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = strings.myRecipesSearchPlaceholder,
                isSearch = true,
                onClear = { searchQuery = "" },
            )

            // Segment switcher: Saved Recipes | Scan History
            Row(horizontalArrangement = Arrangement.spacedBy(RecipicSpacing.sm)) {
                RecipicFilterChip(
                    label = strings.savedRecipesTab,
                    selected = activeSegment == 0,
                    onClick = {
                        activeSegment = 0
                        isManageMode = false
                    },
                )
                RecipicFilterChip(
                    label = strings.scanHistoryTab,
                    selected = activeSegment == 1,
                    onClick = {
                        activeSegment = 1
                        isManageMode = false
                    },
                )
            }

            if (activeSegment == 0) {
                // Category filter chips
                LazyRow(horizontalArrangement = Arrangement.spacedBy(RecipicSpacing.sm)) {
                    items(categories, key = { it }) { cat ->
                        RecipicFilterChip(
                            label = cat,
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                        )
                    }
                }

                // Section header with Manage / Done toggle
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = strings.savedRecipesSection,
                        style = RecipicTheme.typography.sectionTitle,
                        color = colors.ink,
                    )
                    if (savedRecords.isNotEmpty()) {
                        Text(
                            text = if (isManageMode) strings.doneLabel else strings.manageLabel,
                            style = RecipicTheme.typography.link,
                            color = colors.accent,
                            modifier = Modifier
                                .clickable(role = Role.Button) { isManageMode = !isManageMode }
                                .padding(horizontal = 4.dp, vertical = 4.dp),
                        )
                    }
                }

                when {
                    savedRecords.isEmpty() -> {
                        RecipicStateCard(
                            icon = RecipicIconName.Book,
                            eyebrow = strings.recipesEyebrow,
                            title = strings.recipesEmptyTitle,
                            description = strings.recipesEmptySub,
                        ) {
                            RecipicButton(
                                label = strings.scanFood,
                                onClick = onOpenScanTab,
                            )
                        }
                    }
                    filteredSaved.isEmpty() -> {
                        RecipicStateCard(
                            icon = RecipicIconName.Search,
                            eyebrow = strings.noResultsEyebrow,
                            title = strings.noResultsTitle,
                            description = strings.noResultsSub,
                        ) {
                            RecipicButton(
                                label = strings.resetFilters,
                                variant = RecipicButtonVariant.Quiet,
                                onClick = {
                                    searchQuery = ""
                                    selectedCategory = "All"
                                },
                            )
                        }
                    }
                    else -> {
                        // 2-column responsive saved recipe grid matching Figma 2:95
                        Column(
                            verticalArrangement = Arrangement.spacedBy(RecipicSpacing.md),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            filteredSaved.chunked(2).forEach { pair ->
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(RecipicSpacing.md),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    pair.forEach { rec ->
                                        Column(
                                            verticalArrangement = Arrangement.spacedBy(6.dp),
                                            modifier = Modifier.weight(1f),
                                        ) {
                                            RecipicRecipeCard(
                                                recipe = rec.recipe,
                                                strings = strings,
                                                imageHeight = 110.dp,
                                                onClick = { onOpenSavedRecipe(rec.recipe.id, rec.scanId) },
                                                modifier = Modifier.fillMaxWidth(),
                                            )
                                            if (isManageMode) {
                                                RecipicButton(
                                                    label = strings.removeSaved,
                                                    variant = RecipicButtonVariant.Destructive,
                                                    onClick = { onRemoveSavedRecipe(rec.recipe.id) },
                                                )
                                            }
                                        }
                                    }
                                    if (pair.size == 1) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // Scan History segment matching Figma 2:105
                if (filteredScans.isEmpty()) {
                    RecipicStateCard(
                        icon = RecipicIconName.Scan,
                        eyebrow = strings.recipesEyebrow,
                        title = strings.scanHistoryEmptyTitle,
                        description = strings.scanHistoryEmptySub,
                    ) {
                        RecipicButton(
                            label = strings.scanFood,
                            onClick = onOpenScanTab,
                        )
                    }
                } else {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(RecipicSpacing.componentGap),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        filteredScans.forEach { entry ->
                            val linkedRecipeId = entry.recipeId?.takeIf {
                                it.isNotBlank() && !entry.recipeDataJson.isNullOrBlank()
                            }
                            val dateLabel = formatScanDateLabel(entry.scannedAt)
                            val actionHint = if (linkedRecipeId != null) {
                                strings.viewRecipe
                            } else {
                                strings.recentScanSubtitle
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                RecipicListRow(
                                    title = entry.dishName,
                                    subtitle = "$dateLabel  ·  $actionHint",
                                    leadingIcon = RecipicIconName.Scan,
                                    leadingImageUri = entry.imageUri,
                                    onClick = {
                                        if (linkedRecipeId != null) {
                                            onOpenScanLinkedRecipe(linkedRecipeId, entry.id)
                                        } else {
                                            onOpenScannedDish(entry.id)
                                        }
                                    },
                                )
                                if (isManageMode) {
                                    RecipicButton(
                                        label = strings.removeSaved,
                                        variant = RecipicButtonVariant.Quiet,
                                        onClick = { onDeleteScanEntry(entry.id) },
                                    )
                                }
                            }
                        }

                        // Clear Scan History row matching Figma 2:105
                        RecipicListRow(
                            title = strings.clearScanHistory,
                            subtitle = strings.clearScanHistorySub,
                            leadingIcon = RecipicIconName.Rotate,
                            onClick = { showClearDialog = true },
                        )
                    }
                }
            }
        }
    }
}

private fun formatScanDateLabel(isoTimestamp: String): String {
    val parsed = runCatching { Instant.parse(isoTimestamp) }.getOrNull() ?: return "Recent"
    val diffHours = (System.currentTimeMillis() - parsed.toEpochMilli()) / (1000L * 60L * 60L)
    if (diffHours < 24L) return "Today"
    if (diffHours < 48L) return "Yesterday"
    return DateTimeFormatter.ofPattern("MMM d", Locale.US)
        .withZone(ZoneId.systemDefault())
        .format(parsed)
}
