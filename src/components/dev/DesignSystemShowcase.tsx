import React, { useState } from 'react';
import { StyleSheet, Text, View } from 'react-native';
import { useTheme } from '@/contexts/ThemeContext';
import { Typography } from '@/constants/typography';
import { Radius, Spacing } from '@/constants/spacing';
import { LocalImages } from '@/constants/assets';
import { SEED_RECIPES } from '@/data/seedRecipes';
import { AppearanceMode } from '@/types';
import {
  AppButton,
  AppDialog,
  AppInput,
  AppText,
  AssistantTypingBubble,
  BrandIdentity,
  CalloutCard,
  CameraFlashControl,
  ChatMessageBubble,
  ChoiceCheckItem,
  CookingStepIndicator,
  FeaturedRecipeCard,
  FIGMA_ICON_NAMES,
  FilterChip,
  FoodImageCard,
  Icon,
  IconButton,
  ListRow,
  NavigationItem,
  PhotoLibraryControl,
  PreferenceGroup,
  PRIMARY_NAV_ITEMS,
  RadioOptionItem,
  RecipeCard,
  RecipeStatTile,
  ScreenIntro,
  ScreenShell,
  StateCard,
  TimerDisplayCard,
  TopBar,
  VideoRecommendationCard,
} from '@/components';

/**
 * Development-only interactive preview of the Recipic Figma Design System (Section 01, node 2:2).
 * Demonstrates Light / Dark / System modes and all reusable components.
 */
export function DesignSystemShowcase() {
  const { colors, mode, setMode } = useTheme();
  const [sampleInput, setSampleInput] = useState('');
  const [multilineInput, setMultilineInput] = useState('');
  const [selectedChip, setSelectedChip] = useState('All');
  const [checkedA, setCheckedA] = useState(true);
  const [checkedB, setCheckedB] = useState(false);
  const [radioVal, setRadioVal] = useState<'Beginner' | 'Intermediate' | 'Experienced'>('Beginner');
  const [flashOn, setFlashOn] = useState(false);
  const [previewTab, setPreviewTab] = useState<'home' | 'scan' | 'chat' | 'recipes' | 'profile'>('home');
  const [dialogVisible, setDialogVisible] = useState(false);

  const sampleRecipe = SEED_RECIPES[0];

  const themeOptions: { mode: AppearanceMode; label: string }[] = [
    { mode: 'light', label: 'Light' },
    { mode: 'dark', label: 'Dark' },
    { mode: 'system', label: 'System' },
  ];

  const swatchEntries: { key: string; hex: string }[] = [
    { key: 'orange', hex: colors.orange },
    { key: 'accent', hex: colors.accent },
    { key: 'tint', hex: colors.tint },
    { key: 'bg', hex: colors.bg },
    { key: 'surface', hex: colors.surface },
    { key: 'card', hex: colors.card },
    { key: 'ink', hex: colors.ink },
    { key: 'sub', hex: colors.sub },
    { key: 'good', hex: colors.good },
    { key: 'amber', hex: colors.amber },
    { key: 'bad', hex: colors.bad },
  ];

  return (
    <ScreenShell topBar={<TopBar variant="inner" title="Design System (Dev)" showLogoRight />}>
      <ScreenIntro
        eyebrow="DEV ONLY  /  FIGMA 2:2"
        title="Recipic Design System"
        subtitle="Visual verification showcase for tokens, typography, icons, and components."
      />

      {/* Theme Switcher */}
      <PreferenceGroup title="Theme Mode">
        <View style={styles.rowWrap}>
          {themeOptions.map((opt) => (
            <FilterChip
              key={opt.mode}
              label={opt.label}
              selected={mode === opt.mode}
              onPress={() => setMode(opt.mode)}
            />
          ))}
        </View>
      </PreferenceGroup>

      {/* Brand Identity */}
      <PreferenceGroup title="Brand Identity">
        <View style={[styles.surfaceBox, { backgroundColor: colors.surface }]}>
          <BrandIdentity logoSize={40} showTagline />
        </View>
      </PreferenceGroup>

      {/* Color Swatches */}
      <PreferenceGroup title="Color Tokens">
        <View style={styles.swatchGrid}>
          {swatchEntries.map((item) => (
            <View
              key={item.key}
              style={[
                styles.swatchCard,
                { backgroundColor: colors.card, borderColor: colors.line },
              ]}
            >
              <View style={[styles.swatchFill, { backgroundColor: item.hex }]} />
              <AppText variant="meta" color="ink">
                {item.key}
              </AppText>
              <AppText variant="navLabel" color="sub">
                {item.hex}
              </AppText>
            </View>
          ))}
        </View>
      </PreferenceGroup>

      {/* Buttons */}
      <PreferenceGroup title="Buttons">
        <AppButton label="Primary Action" onPress={() => {}} />
        <AppButton label="Secondary / Quiet" variant="secondary" onPress={() => {}} />
        <AppButton label="Outline Button" variant="outline" onPress={() => {}} />
        <AppButton label="Loading State" loading />
        <AppButton label="Disabled State" disabled />
        <View style={styles.rowWrap}>
          <AppButton label="Text Button" variant="text" fullWidth={false} onPress={() => {}} />
          <IconButton icon="back" accessibilityLabel="Back" onPress={() => {}} />
          <IconButton icon="heart" variant="tint" accessibilityLabel="Save" onPress={() => {}} />
          <CameraFlashControl enabled={flashOn} onToggle={() => setFlashOn((v) => !v)} />
          <PhotoLibraryControl onPress={() => {}} />
        </View>
      </PreferenceGroup>

      {/* Inputs */}
      <PreferenceGroup title="Inputs">
        <AppInput
          variant="search"
          value={sampleInput}
          onChangeText={setSampleInput}
          onClear={() => setSampleInput('')}
          placeholder="Search recipes"
        />
        <AppInput
          variant="standard"
          value="Chicken Adobo"
          error="Example validation error message"
        />
        <AppInput variant="standard" value="Disabled input" disabled />
        <AppInput
          variant="standard"
          multiline
          value={multilineInput}
          onChangeText={setMultilineInput}
          placeholder="Multiline notes..."
        />
      </PreferenceGroup>

      {/* Filter Chips */}
      <PreferenceGroup title="Filter Chips">
        <View style={styles.rowWrap}>
          {['All', 'Filipino Ulam', 'Rice Meals', 'Noodles'].map((c) => (
            <FilterChip
              key={c}
              label={c}
              selected={selectedChip === c}
              onPress={() => setSelectedChip(c)}
            />
          ))}
          <FilterChip label="Disabled" disabled />
        </View>
      </PreferenceGroup>

      {/* All 25 Figma SVG Icons */}
      <PreferenceGroup title={`Figma SVG Icons (${FIGMA_ICON_NAMES.length})`}>
        <View style={styles.iconGrid}>
          {FIGMA_ICON_NAMES.map((name) => (
            <View
              key={name}
              style={[styles.iconTile, { backgroundColor: colors.surface }]}
            >
              <Icon name={name} size={20} color={colors.ink} />
              <Text style={[Typography.navLabel, { color: colors.sub }]} numberOfLines={1}>
                {name}
              </Text>
            </View>
          ))}
        </View>
      </PreferenceGroup>

      {/* Floating Navigation Preview */}
      <PreferenceGroup title="Floating Navigation">
        <View
          style={[
            styles.navPreview,
            { backgroundColor: colors.card, borderColor: colors.line },
          ]}
        >
          {PRIMARY_NAV_ITEMS.map((item) => (
            <NavigationItem
              key={item.routeName}
              icon={item.icon}
              label={item.routeName === 'chat' ? 'AI Chat' : item.routeName === 'recipes' ? 'My Recipes' : item.routeName[0].toUpperCase() + item.routeName.slice(1)}
              selected={previewTab === item.routeName}
              onPress={() => setPreviewTab(item.routeName)}
            />
          ))}
        </View>
      </PreferenceGroup>

      {/* Chat Messages */}
      <PreferenceGroup title="Chat Messages">
        <ChatMessageBubble speaker="assistant" message="What would you like to cook?" />
        <ChatMessageBubble speaker="user" message="How do I make Chicken Adobo?" />
        <AssistantTypingBubble state="typing" />
        <AssistantTypingBubble state="loading" />
      </PreferenceGroup>

      {/* Choice, Radio & List Rows */}
      <PreferenceGroup title="Choice & Preference Controls">
        <ChoiceCheckItem
          label="Selected option"
          selected={checkedA}
          onToggle={() => setCheckedA((v) => !v)}
        />
        <ChoiceCheckItem
          label="Unselected option"
          selected={checkedB}
          onToggle={() => setCheckedB((v) => !v)}
        />
        {(['Beginner', 'Intermediate', 'Experienced'] as const).map((lvl) => (
          <RadioOptionItem
            key={lvl}
            title={lvl}
            subtitle={
              lvl === 'Beginner'
                ? 'Help me learn the basics'
                : lvl === 'Intermediate'
                ? 'I know my way around a kitchen'
                : 'I cook often and confidently'
            }
            selected={radioVal === lvl}
            onSelect={() => setRadioVal(lvl)}
          />
        ))}
        <ListRow
          leftIcon="settings"
          title="Preference list item"
          subtitle="Personal settings and preferences"
          onPress={() => {}}
        />
      </PreferenceGroup>

      {/* Cards, Recipe Patterns & Dialog */}
      <PreferenceGroup title="Cards, Cooking & Feedback">
        <View style={styles.rowWrap}>
          <RecipeCard
            recipe={sampleRecipe}
            onPress={() => {}}
            style={styles.halfCard}
          />
          <RecipeCard
            recipe={SEED_RECIPES[1]}
            onPress={() => {}}
            style={styles.halfCard}
          />
        </View>
        <FeaturedRecipeCard recipe={sampleRecipe} onPress={() => {}} />
        <FoodImageCard source={LocalImages.adobo} height={180} showScanReticle />
        <VideoRecommendationCard
          eyebrow="YOUTUBE · VIDEO GUIDE"
          title="Chicken Adobo: step-by-step"
          subtitle="Preview card layout matching Figma 2:84."
          thumbnail={LocalImages.adobo}
          duration="08:24"
          onPress={() => {}}
        />
        <View style={styles.statRow}>
          <RecipeStatTile value="4 servings" actionLabel="Adjust Servings" onPress={() => {}} />
          <RecipeStatTile value="₱228 est." actionLabel="Cost breakdown" onPress={() => {}} />
        </View>
        <CookingStepIndicator
          eyebrow="CHICKEN ADOBO  /  STEP 2 OF 4"
          totalSteps={4}
          currentStepIndex={1}
        />
        <TimerDisplayCard formattedTime="10:00" statusLabel="Ready to start" />
        <CalloutCard
          icon="camera"
          title="For the best match"
          description="Frame one dish, use good light, and keep the food in focus."
        />
        <StateCard
          icon="spark"
          eyebrow="FEEDBACK STATE"
          title="Clear status & recovery"
          description="Reusable state card for empty, loading, and error states."
        />
        <AppButton
          label="Preview App Dialog"
          variant="outline"
          onPress={() => setDialogVisible(true)}
        />
      </PreferenceGroup>

      <AppDialog
        visible={dialogVisible}
        icon="close"
        title="Exit cooking mode?"
        description="You can return to this step or go back to the recipe."
        primaryLabel="Exit Cooking"
        onPrimary={() => setDialogVisible(false)}
        secondaryLabel="Keep Cooking"
        onSecondary={() => setDialogVisible(false)}
      />
    </ScreenShell>
  );
}

const styles = StyleSheet.create({
  surfaceBox: {
    padding: Spacing.base,
    borderRadius: Radius.card,
  },
  rowWrap: {
    flexDirection: 'row',
    flexWrap: 'wrap',
    alignItems: 'center',
    gap: Spacing.sm,
  },
  swatchGrid: {
    flexDirection: 'row',
    flexWrap: 'wrap',
    gap: Spacing.sm,
  },
  swatchCard: {
    width: '31%',
    borderWidth: 1,
    borderRadius: Radius.control,
    padding: Spacing.sm,
    gap: 2,
  },
  swatchFill: {
    height: 32,
    borderRadius: Radius.xs,
    marginBottom: Spacing.xs,
  },
  iconGrid: {
    flexDirection: 'row',
    flexWrap: 'wrap',
    gap: Spacing.sm,
  },
  iconTile: {
    width: '22.5%',
    paddingVertical: Spacing.sm,
    paddingHorizontal: Spacing.xs,
    borderRadius: Radius.control,
    alignItems: 'center',
    gap: Spacing.xs,
  },
  navPreview: {
    flexDirection: 'row',
    alignItems: 'center',
    borderWidth: 1,
    borderRadius: Radius.navBar,
    padding: Spacing.navPadding,
    gap: Spacing.navItemGap,
  },
  halfCard: {
    width: '48%',
  },
  statRow: {
    flexDirection: 'row',
    gap: Spacing.componentGap,
  },
});
