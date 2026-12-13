import React, { useState } from 'react';
import { StyleSheet, View } from 'react-native';
import { useRouter } from 'expo-router';
import { useApp } from '@/contexts/AppContext';
import { ScreenShell } from '@/components/common/ScreenShell';
import { TopBar } from '@/components/common/TopBar';
import { ScreenIntro } from '@/components/common/ScreenIntro';
import { RadioOptionItem } from '@/components/common/RadioOptionItem';
import { AppButton } from '@/components/buttons/AppButton';

const SERVING_CHOICES = [
  { value: 2, title: '2 servings', subtitle: 'Small batch' },
  { value: 4, title: '4 servings', subtitle: 'Family size' },
  { value: 6, title: '6 servings', subtitle: 'A larger table' },
];

/**
 * Exact Figma Default Servings screen (nodes 2:118 Light / 2:119 Dark).
 */
export default function DefaultServingsScreen() {
  const { preferences, updatePreferences, triggerHaptic } = useApp();
  const router = useRouter();
  const [servings, setServings] = useState<number>(preferences.defaultServings || 4);
  const [saving, setSaving] = useState(false);

  const handleSave = async () => {
    setSaving(true);
    try {
      await updatePreferences({ defaultServings: servings });
      triggerHaptic('success');
      router.back();
    } finally {
      setSaving(false);
    }
  };

  return (
    <ScreenShell
      topBar={<TopBar variant="inner" title="Default Servings" />}
      bottomControls={<AppButton label="Save Default" loading={saving} onPress={handleSave} />}
    >
      <ScreenIntro
        eyebrow="COOKING PREFERENCES"
        title="Your usual serving size"
        subtitle="Recipes can start with your preferred portion count."
      />

      <View style={styles.stack}>
        {SERVING_CHOICES.map((opt) => (
          <RadioOptionItem
            key={opt.value}
            title={opt.title}
            subtitle={opt.subtitle}
            selected={servings === opt.value}
            onSelect={() => {
              triggerHaptic('light');
              setServings(opt.value);
            }}
          />
        ))}
      </View>
    </ScreenShell>
  );
}

const styles = StyleSheet.create({
  stack: {
    gap: 8,
  },
});
