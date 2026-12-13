import React, { useMemo, useState } from 'react';
import { Image, Pressable, ScrollView, StyleSheet, Text, View } from 'react-native';
import { useRouter } from 'expo-router';
import { LinearGradient } from 'expo-linear-gradient';
import { useTheme } from '@/contexts/ThemeContext';
import { useApp } from '@/contexts/AppContext';
import { useProfile } from '@/contexts/ProfileContext';
import { FOOD_CATEGORIES } from '@/constants/config';
import { LocalImages } from '@/constants/assets';
import { Radius, Spacing } from '@/constants/spacing';
import { Typography } from '@/constants/typography';
import { SEED_RECIPES, findSeedRecipeByName } from '@/data/seedRecipes';
import { FoodCategory, Recipe } from '@/types';
import { formatRelativeDate, getGreeting } from '@/utils/formatting';
import {
  AppButton,
  AppInput,
  FeaturedRecipeCard,
  FilterChip,
  ListRow,
  RecipeCard,
  ScreenIntro,
  ScreenShell,
  StateCard,
  TopBar,
} from '@/components';

const BANNER_SCRIM_COLORS = [
  'rgba(10,6,5,0.96)',
  'rgba(13,8,5,0.45)',
  'rgba(0,0,0,0.08)',
] as const;

/**
 * Exact Figma Home Dashboard (Section 03, nodes 2:21 Light / 2:22 Dark).
 */
export default function HomeScreen() {
  const { colors } = useTheme();
  const { profile, preferences } = useProfile();
  const { t, scanHistory, savedRecipes, setActiveRecipe, triggerHaptic } = useApp();
  const router = useRouter();

  const [searchQuery, setSearchQuery] = useState('');
  const [selectedCategory, setSelectedCategory] = useState<FoodCategory>('All');
  const [showAllPopular, setShowAllPopular] = useState(false);

  const catalog = useMemo(() => {
    const merged: Recipe[] = [...SEED_RECIPES];
    for (const saved of savedRecipes) {
      if (!merged.some((r) => r.id === saved.recipeData.id)) {
        merged.push(saved.recipeData);
      }
    }
    return merged;
  }, [savedRecipes]);

  const filteredRecipes = useMemo(() => {
    const q = searchQuery.trim().toLowerCase();
    return catalog.filter((recipe) => {
      const catMatch =
        selectedCategory === 'All' ||
        recipe.category === selectedCategory ||
        (recipe.tags?.includes(selectedCategory) ?? false);
      if (!catMatch) return false;
      if (!q) return true;
      const inName = recipe.dishName.toLowerCase().includes(q);
      const inDesc = recipe.description.toLowerCase().includes(q);
      const inCat = recipe.category.toLowerCase().includes(q);
      const inIng = recipe.ingredients.some((i) => i.name.toLowerCase().includes(q));
      return inName || inDesc || inCat || inIng;
    });
  }, [catalog, searchQuery, selectedCategory]);

  const featuredRecipe = filteredRecipes[0] || SEED_RECIPES[0];

  const openRecipe = (recipe: Recipe) => {
    triggerHaptic('light');
    setActiveRecipe(recipe);
    router.push({ pathname: '/recipe/[id]', params: { id: recipe.id } });
  };

  return (
    <ScreenShell
      isTabScreen
      gap={Spacing.homeGap}
      topBar={<TopBar variant="brand" showAvatar />}
    >
      <ScreenIntro
        eyebrow={t.home.eyebrow}
        title={t.home.title}
        subtitle={getGreeting(preferences.language, profile.nickname)}
      />

      <AppInput
        variant="search"
        value={searchQuery}
        onChangeText={setSearchQuery}
        onClear={() => setSearchQuery('')}
        placeholder={t.home.searchPlaceholder}
        returnKeyType="search"
      />

      {/* Scan Food Feature Banner (190px height, radius 24, adobo photo 76% + left-to-right scrim) */}
      <View style={[styles.banner, { backgroundColor: colors.bannerBase }]}>
        <Image
          source={LocalImages.adobo}
          style={styles.bannerPhoto}
          resizeMode="cover"
        />
        <LinearGradient
          colors={BANNER_SCRIM_COLORS}
          locations={[0, 0.65, 1]}
          start={{ x: 0, y: 0.5 }}
          end={{ x: 1, y: 0.5 }}
          style={StyleSheet.absoluteFill}
        />
        <View style={styles.bannerCopy}>
          <Text style={[Typography.bannerEyebrow, { color: colors.bannerEyebrow }]}>
            {t.home.bannerEyebrow}
          </Text>
          <Text style={[Typography.bannerTitle, { color: colors.paper }]}>
            {t.home.bannerTitle}
          </Text>
          <Text style={[Typography.meta, { color: colors.paper }]}>
            {t.home.bannerSub}
          </Text>
          <AppButton
            label={t.home.scanFood}
            fullWidth={false}
            style={styles.bannerButton}
            onPress={() => {
              triggerHaptic('light');
              router.push('/(tabs)/scan');
            }}
          />
        </View>
      </View>

      {/* Category Carousel */}
      <ScrollView
        horizontal
        showsHorizontalScrollIndicator={false}
        contentContainerStyle={styles.categoryRow}
      >
        {FOOD_CATEGORIES.map((category) => (
          <FilterChip
            key={category}
            label={category}
            selected={selectedCategory === category}
            onPress={() => {
              triggerHaptic('light');
              setSelectedCategory(category);
            }}
          />
        ))}
      </ScrollView>

      {/* Popular Recipes Header */}
      <View style={styles.sectionHeader}>
        <Text style={[Typography.sectionTitle, { color: colors.ink, flex: 1 }]}>
          {t.home.popularRecipes}
        </Text>
        <Pressable
          onPress={() => {
            triggerHaptic('light');
            setShowAllPopular((prev) => !prev);
          }}
          hitSlop={8}
        >
          <Text style={[Typography.link, { color: colors.accent }]}>
            {showAllPopular ? 'Carousel' : t.home.seeAll}
          </Text>
        </Pressable>
      </View>

      {filteredRecipes.length === 0 ? (
        <StateCard
          icon="search"
          eyebrow="NO SEARCH RESULTS"
          title={t.home.noResults}
          description={t.home.noResultsSub}
        >
          <AppButton
            label="Reset Filters"
            variant="quiet"
            onPress={() => {
              setSearchQuery('');
              setSelectedCategory('All');
            }}
          />
        </StateCard>
      ) : showAllPopular ? (
        <View style={styles.grid}>
          {filteredRecipes.map((recipe) => (
            <RecipeCard
              key={recipe.id}
              recipe={recipe}
              onPress={() => openRecipe(recipe)}
              style={styles.gridItem}
              imageHeight={104}
            />
          ))}
        </View>
      ) : (
        <ScrollView
          horizontal
          showsHorizontalScrollIndicator={false}
          contentContainerStyle={styles.recipeRow}
        >
          {filteredRecipes.map((recipe) => (
            <RecipeCard
              key={recipe.id}
              recipe={recipe}
              onPress={() => openRecipe(recipe)}
              style={styles.carouselCard}
              imageHeight={92}
            />
          ))}
        </ScrollView>
      )}

      {/* Featured Recipe (exact Figma node 2:496) */}
      {filteredRecipes.length > 0 ? (
        <>
          <Text style={[Typography.sectionTitle, { color: colors.ink }]}>
            {t.home.featuredRecipe}
          </Text>
          <FeaturedRecipeCard
            recipe={featuredRecipe}
            actionText={t.common.viewRecipe}
            onPress={() => openRecipe(featuredRecipe)}
          />
        </>
      ) : null}

      {/* Recently Scanned (backed by SQLite scan_history) */}
      <Text style={[Typography.sectionTitle, { color: colors.ink }]}>
        {t.home.recentlyScanned}
      </Text>
      {scanHistory.length > 0 ? (
        <View style={styles.recentStack}>
          {scanHistory.slice(0, 3).map((entry) => (
            <ListRow
              key={entry.id}
              leftIcon="scan"
              title={entry.dishName}
              subtitle={`${formatRelativeDate(entry.scannedAt)} · ${t.common.viewRecipe}`}
              onPress={() => {
                if (entry.recipeData) {
                  openRecipe(entry.recipeData);
                } else {
                  const matched = findSeedRecipeByName(entry.dishName);
                  if (matched) {
                    openRecipe(matched);
                  } else {
                    router.push({
                      pathname: '/food/result',
                      params: {
                        scanId: entry.id,
                        dishName: entry.dishName,
                        description: entry.description,
                        imageUri: entry.imageUri || '',
                      },
                    });
                  }
                }
              }}
            />
          ))}
        </View>
      ) : (
        <ListRow
          leftIcon="scan"
          title="No dishes scanned yet"
          subtitle="Scan a food photo to see your recent dishes here"
          onPress={() => router.push('/(tabs)/scan')}
        />
      )}
    </ScreenShell>
  );
}

const styles = StyleSheet.create({
  banner: {
    width: '100%',
    minHeight: 190,
    borderRadius: Radius.feature,
    overflow: 'hidden',
    position: 'relative',
    justifyContent: 'center',
  },
  bannerPhoto: {
    position: 'absolute',
    top: 0,
    right: 0,
    bottom: 0,
    left: 0,
    opacity: 0.76,
  },
  bannerCopy: {
    width: '70%',
    minWidth: 215,
    padding: 17,
    gap: 7,
  },
  bannerButton: {
    alignSelf: 'flex-start',
    minWidth: 145,
    marginTop: Spacing.xs,
  },
  categoryRow: {
    gap: 7,
    paddingVertical: 1,
  },
  sectionHeader: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: Spacing.sm,
  },
  recipeRow: {
    gap: Spacing.componentGap,
  },
  carouselCard: {
    width: 165,
  },
  grid: {
    flexDirection: 'row',
    flexWrap: 'wrap',
    gap: Spacing.componentGap,
  },
  gridItem: {
    width: '48%',
  },
  recentStack: {
    gap: Spacing.sm,
  },
});
