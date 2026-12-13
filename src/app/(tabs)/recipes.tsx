import React, { useMemo, useState } from 'react';
import { Image, Pressable, ScrollView, StyleSheet, Text, View } from 'react-native';
import { useRouter } from 'expo-router';
import { useTheme } from '@/contexts/ThemeContext';
import { useApp } from '@/contexts/AppContext';
import { FOOD_CATEGORIES } from '@/constants/config';
import { matchLocalImageKey, resolveRecipeImage } from '@/constants/assets';
import { Radius, Spacing } from '@/constants/spacing';
import { Typography } from '@/constants/typography';
import { findSeedRecipeByName } from '@/data/seedRecipes';
import { FoodCategory, SavedRecipeRecord, ScanHistoryRecord } from '@/types';
import { formatRelativeDate } from '@/utils/formatting';
import {
  AppButton,
  AppDialog,
  AppInput,
  FilterChip,
  Icon,
  ListRow,
  RecipeCard,
  ScreenIntro,
  ScreenShell,
  StateCard,
  TopBar,
} from '@/components';

/**
 * Exact Figma My Recipes & Scan History screens
 * (Section 09, nodes 2:95, 2:96, 2:97, 2:99, 2:101, 2:103, 2:105).
 */
export default function MyRecipesScreen() {
  const { colors } = useTheme();
  const {
    t,
    savedRecipes,
    scanHistory,
    setActiveRecipe,
    removeSavedRecipe,
    clearScanHistory,
    triggerHaptic,
  } = useApp();
  const router = useRouter();

  const [activeTab, setActiveTab] = useState<'saved' | 'history'>('saved');
  const [searchQuery, setSearchQuery] = useState('');
  const [selectedCategory, setSelectedCategory] = useState<FoodCategory>('All');
  const [managing, setManaging] = useState(false);
  const [deleteTarget, setDeleteTarget] = useState<SavedRecipeRecord | null>(null);
  const [clearHistoryOpen, setClearHistoryOpen] = useState(false);

  const filteredSaved = useMemo(() => {
    const q = searchQuery.trim().toLowerCase();
    return savedRecipes.filter((rec) => {
      const catMatch =
        selectedCategory === 'All' ||
        rec.category === selectedCategory ||
        (rec.recipeData.tags?.includes(selectedCategory) ?? false);
      if (!catMatch) return false;
      if (!q) return true;
      return (
        rec.dishName.toLowerCase().includes(q) ||
        rec.description.toLowerCase().includes(q) ||
        rec.recipeData.ingredients.some((i) => i.name.toLowerCase().includes(q))
      );
    });
  }, [savedRecipes, searchQuery, selectedCategory]);

  const filteredHistory = useMemo(() => {
    const q = searchQuery.trim().toLowerCase();
    if (!q) return scanHistory;
    return scanHistory.filter(
      (h) => h.dishName.toLowerCase().includes(q) || h.description.toLowerCase().includes(q)
    );
  }, [scanHistory, searchQuery]);

  const openSaved = (item: SavedRecipeRecord) => {
    triggerHaptic('light');
    setActiveRecipe(item.recipeData);
    router.push({ pathname: '/recipe/[id]', params: { id: item.recipeData.id } });
  };

  const openScanEntry = (entry: ScanHistoryRecord) => {
    triggerHaptic('light');
    if (entry.recipeData) {
      setActiveRecipe(entry.recipeData);
      router.push({ pathname: '/recipe/[id]', params: { id: entry.recipeData.id } });
      return;
    }
    const seed = findSeedRecipeByName(entry.dishName);
    if (seed) {
      setActiveRecipe(seed);
      router.push({ pathname: '/recipe/[id]', params: { id: seed.id } });
      return;
    }
    router.push({
      pathname: '/food/result',
      params: {
        scanId: entry.id,
        dishName: entry.dishName,
        description: entry.description,
        imageUri: entry.imageUri || '',
      },
    });
  };

  const showSavedEmpty = activeTab === 'saved' && savedRecipes.length === 0;
  const showHistoryEmpty = activeTab === 'history' && scanHistory.length === 0;

  return (
    <ScreenShell
      isTabScreen
      gap={14}
      topBar={
        <TopBar
          variant="tab"
          title={t.recipes.title}
          showLogoRight
          rightIcon="more"
          rightAccessibilityLabel="Manage collection"
          onRightPress={() => {
            if (activeTab === 'saved' && savedRecipes.length > 0) {
              setManaging((m) => !m);
            } else if (activeTab === 'history' && scanHistory.length > 0) {
              setClearHistoryOpen(true);
            }
          }}
        />
      }
    >
      {!showSavedEmpty && !showHistoryEmpty ? (
        <>
          <ScreenIntro
            eyebrow={t.recipes.eyebrow}
            title={activeTab === 'saved' ? t.recipes.title : 'Scan history'}
            subtitle={
              activeTab === 'saved'
                ? t.recipes.subtitle
                : "Return to dishes you've identified with Recipic."
            }
          />

          <AppInput
            variant="search"
            value={searchQuery}
            onChangeText={setSearchQuery}
            onClear={() => setSearchQuery('')}
            placeholder={
              activeTab === 'saved' ? t.recipes.searchPlaceholder : 'Search scan history'
            }
          />
        </>
      ) : null}

      {/* Collection Tabs (Saved Recipes | Scan History) */}
      <View style={styles.tabRow}>
        <FilterChip
          label={t.recipes.savedTab}
          selected={activeTab === 'saved'}
          onPress={() => {
            triggerHaptic('light');
            setActiveTab('saved');
          }}
        />
        <FilterChip
          label={t.recipes.historyTab}
          selected={activeTab === 'history'}
          onPress={() => {
            triggerHaptic('light');
            setActiveTab('history');
            setManaging(false);
          }}
        />
      </View>

      {activeTab === 'saved' ? (
        savedRecipes.length === 0 ? (
          /* Exact Figma Saved Recipes Empty state (node 2:97) */
          <View style={styles.emptyBlock}>
            <StateCard
              icon="book"
              eyebrow={t.recipes.eyebrow}
              title={t.recipes.emptySavedTitle}
              description={t.recipes.emptySavedSub}
            />
            <AppButton
              label="Explore Recipes"
              onPress={() => router.push('/(tabs)/home')}
            />
          </View>
        ) : (
          <>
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

            <View style={styles.sectionHeader}>
              <Text style={[Typography.sectionTitle, { color: colors.ink, flex: 1 }]}>
                {t.recipes.savedHeader}
              </Text>
              <Pressable onPress={() => setManaging((m) => !m)} hitSlop={8}>
                <Text style={[Typography.link, { color: colors.accent }]}>
                  {managing ? t.recipes.done : t.recipes.manage}
                </Text>
              </Pressable>
            </View>

            {filteredSaved.length === 0 ? (
              <View style={styles.emptyBlock}>
                <StateCard
                  icon="search"
                  eyebrow="NO SEARCH RESULTS"
                  title="No matching saved recipes"
                  description="Try another search term or clear your category filter."
                />
                <AppButton
                  label="Clear Filter"
                  variant="quiet"
                  onPress={() => {
                    setSearchQuery('');
                    setSelectedCategory('All');
                  }}
                />
              </View>
            ) : (
              <View style={styles.grid}>
                {filteredSaved.map((item) => (
                  <RecipeCard
                    key={item.id}
                    recipe={item.recipeData}
                    onPress={() => openSaved(item)}
                    onRemove={managing ? () => setDeleteTarget(item) : undefined}
                    style={styles.gridItem}
                    imageHeight={104}
                  />
                ))}
              </View>
            )}
          </>
        )
      ) : scanHistory.length === 0 ? (
        /* Exact Figma Scan History Empty state (node 2:99) */
        <View style={styles.emptyBlock}>
          <StateCard
            icon="scan"
            eyebrow="SCAN HISTORY"
            title={t.recipes.emptyHistoryTitle}
            description={t.recipes.emptyHistorySub}
          />
          <AppButton label="Scan Food" onPress={() => router.push('/(tabs)/scan')} />
        </View>
      ) : filteredHistory.length === 0 ? (
        <View style={styles.emptyBlock}>
          <StateCard
            icon="search"
            eyebrow="NO SEARCH RESULTS"
            title="No matching scan history"
            description="Try searching with a different dish name."
          />
          <AppButton label="Clear Search" variant="quiet" onPress={() => setSearchQuery('')} />
        </View>
      ) : (
        <View style={styles.historyStack}>
          {filteredHistory.map((entry) => (
            <Pressable
              key={entry.id}
              onPress={() => openScanEntry(entry)}
              style={({ pressed }) => [
                styles.historyCard,
                {
                  backgroundColor: colors.card,
                  borderColor: colors.line,
                  opacity: pressed ? 0.88 : 1,
                },
              ]}
            >
              <Image
                source={resolveRecipeImage(entry.imageUri, matchLocalImageKey(entry.dishName))}
                style={styles.historyThumb}
                resizeMode="cover"
              />
              <View style={styles.historyBody}>
                <Text style={[Typography.cardTitle, { color: colors.ink }]} numberOfLines={1}>
                  {entry.dishName}
                </Text>
                <Text style={[Typography.metaRegular, { color: colors.sub }]} numberOfLines={2}>
                  {formatRelativeDate(entry.scannedAt)} · {t.common.viewRecipe}
                </Text>
              </View>
              <Icon name="chev" size={16} color={colors.sub} />
            </Pressable>
          ))}

          <ListRow
            leftIcon="rotate"
            title={t.recipes.clearHistory}
            subtitle={t.recipes.clearHistorySub}
            onPress={() => setClearHistoryOpen(true)}
          />
        </View>
      )}

      {/* Confirm Delete Saved Recipe (Figma node 2:142) */}
      <AppDialog
        visible={Boolean(deleteTarget)}
        icon="alert"
        title="Delete saved recipe?"
        description={
          deleteTarget
            ? `Remove "${deleteTarget.dishName}" from your saved collection?`
            : ''
        }
        primaryLabel="Delete Recipe"
        destructive
        onPrimary={async () => {
          if (deleteTarget) {
            await removeSavedRecipe(deleteTarget.id);
            triggerHaptic('medium');
          }
          setDeleteTarget(null);
        }}
        secondaryLabel={t.common.cancel}
        onSecondary={() => setDeleteTarget(null)}
      />

      {/* Confirm Clear Scan History (Figma node 2:144) */}
      <AppDialog
        visible={clearHistoryOpen}
        icon="rotate"
        title="Clear scan history?"
        description="This removes all previously scanned dishes from this device. Your saved recipes will stay intact."
        primaryLabel="Clear History"
        destructive
        onPrimary={async () => {
          await clearScanHistory();
          triggerHaptic('medium');
          setClearHistoryOpen(false);
        }}
        secondaryLabel={t.common.cancel}
        onSecondary={() => setClearHistoryOpen(false)}
      />
    </ScreenShell>
  );
}

const styles = StyleSheet.create({
  tabRow: {
    flexDirection: 'row',
    gap: Spacing.sm,
  },
  categoryRow: {
    gap: 7,
  },
  sectionHeader: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: Spacing.sm,
  },
  emptyBlock: {
    gap: Spacing.base,
  },
  grid: {
    flexDirection: 'row',
    flexWrap: 'wrap',
    gap: Spacing.componentGap,
  },
  gridItem: {
    width: '48%',
  },
  historyStack: {
    gap: Spacing.componentGap,
  },
  historyCard: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: Spacing.md,
    padding: Spacing.recipeCardPadding,
    borderWidth: 1,
    borderRadius: Radius.card,
  },
  historyThumb: {
    width: 68,
    height: 68,
    borderRadius: Radius.thumb,
  },
  historyBody: {
    flex: 1,
    gap: 3,
  },
});
