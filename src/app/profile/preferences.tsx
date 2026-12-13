import React, { useState } from 'react';
import { StyleSheet, View } from 'react-native';
import { useRouter } from 'expo-router';
import { useApp } from '@/contexts/AppContext';
import { DIETARY_OPTIONS } from '@/constants/config';
import { ScreenShell } from '@/components/common/ScreenShell';
import { TopBar } from '@/components/common/TopBar';
import { ScreenIntro } from '@/components/common/ScreenIntro';
import { ChoiceCheckItem } from '@/components/common/ChoiceCheckItem';
import { AppButton } from '@/components/buttons/AppButton';

/**
 * Exact Figma Update Dietary Preferences screen (nodes 2:114 Light / 2:115 Dark).
 */
export default function DietaryPreferencesScreen() {
  const { preferences, updatePreferences, triggerHaptic } = useApp();
  const router = useRouter();

  const [selected, setSelected] = useState<string[]>(
    preferences.dietaryPreferences.length
      ? preferences.dietaryPreferences
      : ['No specific preference']
  );
  const [saving, setSaving] = useState(false);

  const toggle = (opt: string) => {
    triggerHaptic('light');
    if (opt === 'No specific preference') {
      setSelected(['No specific preference']);
      return;
    }
    setSelected((prev) => {
      const cleaned = prev.filter((x) => x !== 'No specific preference');
      if (cleaned.includes(opt)) {
        const next = cleaned.filter((x) => x !== opt);
        return next.length ? next : ['No specific preference'];
      }
      return [...cleaned, opt];
    });
  };

  const handleSave = async () => {
    setSaving(true);
    try {
      await updatePreferences({ dietaryPreferences: selected });
      triggerHaptic('success');
      router.back();
    } finally {
      setSaving(false);
    }
  };

  return (
    <ScreenShell
      topBar={<TopBar variant="inner" title="Dietary Preferences" />}
      bottomControls={<AppButton label="Save Preferences" loading={saving} onPress={handleSave} />}
    >
      <ScreenIntro
        eyebrow="COOKING PREFERENCES"
        title="How do you like to eat?"
        subtitle="Choose as many preferences as you like. Recipic shares these with your AI assistant."
      />

      <View style={styles.stack}>
        {DIETARY_OPTIONS.map((opt) => (
          <ChoiceCheckItem
            key={opt}
            label={opt}
            selected={selected.includes(opt)}
            onToggle={() => toggle(opt)}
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
