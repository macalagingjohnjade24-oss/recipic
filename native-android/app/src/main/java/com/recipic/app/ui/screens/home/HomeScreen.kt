package com.recipic.app.ui.screens.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.recipic.app.data.local.ScanHistoryEntity
import com.recipic.app.data.local.SeedRecipes
import com.recipic.app.data.model.RecipeModel
import com.recipic.app.data.repository.PersistedUserState
import com.recipic.app.i18n.RecipicLocalization
import com.recipic.app.i18n.RecipicStrings
import com.recipic.app.ui.components.RecipicBrandTopBar
import com.recipic.app.ui.components.RecipicButton
import com.recipic.app.ui.components.RecipicButtonVariant
import com.recipic.app.ui.components.RecipicFeaturedRecipeCard
import com.recipic.app.ui.components.RecipicFilterChip
import com.recipic.app.ui.components.RecipicIconName
import com.recipic.app.ui.components.RecipicListRow
import com.recipic.app.ui.components.RecipicRecipeCard
import com.recipic.app.ui.components.RecipicScanBanner
import com.recipic.app.ui.components.RecipicScreenIntro
import com.recipic.app.ui.components.RecipicStateCard
import com.recipic.app.ui.components.RecipicTextField
import com.recipic.app.ui.theme.RecipicSpacing
import com.recipic.app.ui.theme.RecipicTheme

/**
 * Exact Figma Home Dashboard (Section 03 / Home 2:20, nodes 2:21 Light / 2:22 Dark).
 */
@Composable
fun HomeScreen(
    userState: PersistedUserState,
    savedRecipes: List<RecipeModel>,
    scanHistory: List<ScanHistoryEntity>,
    strings: RecipicStrings,
    onOpenScanTab: () -> Unit,
    onOpenProfileTab: () -> Unit,
    onOpenRecipe: (String) -> Unit,
    onOpenScannedDish: (String) -> Unit = {},
) {
    val colors = RecipicTheme.colors
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf("All") }
    var showAllPopular by rememberSaveable { mutableStateOf(false) }

    val catalog = remember(savedRecipes) {
        val merged = SeedRecipes.all.toMutableList()
        savedRecipes.forEach { saved ->
            if (merged.none { it.id == saved.id }) {
                merged.add(saved)
            }
        }
        merged.toList()
    }

    val filteredRecipes = remember(catalog, searchQuery, selectedCategory) {
        val q = searchQuery.trim().lowercase()
        catalog.filter { recipe ->
            val categoryMatches = selectedCategory == "All" ||
                recipe.category.equals(selectedCategory, ignoreCase = true) ||
                recipe.tags.any { it.equals(selectedCategory, ignoreCase = true) }
            if (!categoryMatches) return@filter false
            if (q.isEmpty()) return@filter true
            recipe.dishName.lowercase().contains(q) ||
                recipe.description.lowercase().contains(q) ||
                recipe.category.lowercase().contains(q) ||
                recipe.ingredients.any { it.name.lowercase().contains(q) }
        }
    }

    val featuredRecipe = filteredRecipes.firstOrNull() ?: SeedRecipes.all.first()

    Column(modifier = Modifier.fillMaxSize()) {
        RecipicBrandTopBar(
            showAvatar = true,
            avatarUri = userState.profileImageUri,
            onAvatarClick = onOpenProfileTab,
        )

        Column(
            verticalArrangement = Arrangement.spacedBy(RecipicSpacing.homeGap),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(vertical = RecipicSpacing.md),
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(RecipicSpacing.homeGap),
                modifier = Modifier.padding(horizontal = RecipicSpacing.screenHorizontal),
            ) {
                RecipicScreenIntro(
                    eyebrow = strings.homeEyebrow,
                    title = strings.homeTitle,
                    subtitle = RecipicLocalization.formatGreeting(strings, userState.nickname),
                )

                RecipicTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = strings.homeSearchPlaceholder,
                    isSearch = true,
                    onClear = { searchQuery = "" },
                )

                RecipicScanBanner(
                    eyebrow = strings.bannerEyebrow,
                    title = strings.bannerTitle,
                    subtitle = strings.bannerSub,
                    ctaLabel = strings.scanFood,
                    onScanClick = onOpenScanTab,
                )
            }

            // Horizontal category carousel (edge-to-edge padded matching Figma)
            LazyRow(
                contentPadding = PaddingValues(horizontal = RecipicSpacing.screenHorizontal),
                horizontalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                items(SeedRecipes.categories, key = { it }) { category ->
                    RecipicFilterChip(
                        label = category,
                        selected = selectedCategory == category,
                        onClick = { selectedCategory = category },
                    )
                }
            }

            // Popular Recipes Header + See All toggle
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = RecipicSpacing.screenHorizontal),
            ) {
                Text(
                    text = strings.popularRecipes,
                    style = RecipicTheme.typography.sectionTitle,
                    color = colors.ink,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = if (showAllPopular) strings.carouselLabel else strings.seeAll,
                    style = RecipicTheme.typography.link,
                    color = colors.accent,
                    modifier = Modifier
                        .clickable(role = Role.Button) { showAllPopular = !showAllPopular }
                        .padding(vertical = 4.dp, horizontal = 4.dp),
                )
            }

            // Popular Recipes Results / Empty Search State
            if (filteredRecipes.isEmpty()) {
                Column(modifier = Modifier.padding(horizontal = RecipicSpacing.screenHorizontal)) {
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
            } else if (showAllPopular) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(RecipicSpacing.componentGap),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = RecipicSpacing.screenHorizontal),
                ) {
                    filteredRecipes.chunked(2).forEach { pair ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(RecipicSpacing.componentGap),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            pair.forEach { recipe ->
                                RecipicRecipeCard(
                                    recipe = recipe,
                                    strings = strings,
                                    imageHeight = 104.dp,
                                    onClick = { onOpenRecipe(recipe.id) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            if (pair.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            } else {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = RecipicSpacing.screenHorizontal),
                    horizontalArrangement = Arrangement.spacedBy(RecipicSpacing.componentGap),
                ) {
                    items(filteredRecipes, key = { it.id }) { recipe ->
                        RecipicRecipeCard(
                            recipe = recipe,
                            strings = strings,
                            imageHeight = 92.dp,
                            onClick = { onOpenRecipe(recipe.id) },
                            modifier = Modifier.width(165.dp),
                        )
                    }
                }
            }

            // Featured Recipe + Recently Scanned
            Column(
                verticalArrangement = Arrangement.spacedBy(RecipicSpacing.homeGap),
                modifier = Modifier.padding(horizontal = RecipicSpacing.screenHorizontal),
            ) {
                if (filteredRecipes.isNotEmpty()) {
                    Text(
                        text = strings.featuredRecipe,
                        style = RecipicTheme.typography.sectionTitle,
                        color = colors.ink,
                    )
                    RecipicFeaturedRecipeCard(
                        recipe = featuredRecipe,
                        strings = strings,
                        onClick = { onOpenRecipe(featuredRecipe.id) },
                    )
                }

                Text(
                    text = strings.recentlyScanned,
                    style = RecipicTheme.typography.sectionTitle,
                    color = colors.ink,
                )
                if (scanHistory.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(RecipicSpacing.sm)) {
                        scanHistory.take(5).forEach { entry ->
                            RecipicListRow(
                                title = entry.dishName,
                                subtitle = "${entry.category} · ${strings.recentScanSubtitle}",
                                leadingIcon = RecipicIconName.Scan,
                                leadingImageUri = entry.imageUri,
                                onClick = {
                                    if (!entry.recipeId.isNullOrBlank()) {
                                        onOpenRecipe(entry.recipeId)
                                    } else {
                                        onOpenScannedDish(entry.id)
                                    }
                                },
                            )
                        }
                    }
                } else {
                    RecipicListRow(
                        title = strings.noScansYetTitle,
                        subtitle = strings.noScansYetSub,
                        leadingIcon = RecipicIconName.Scan,
                        onClick = onOpenScanTab,
                    )
                }
            }
        }
    }
}
