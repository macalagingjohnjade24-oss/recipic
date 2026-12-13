import React, { useState } from 'react';
import { StyleSheet, View } from 'react-native';
import { useRouter } from 'expo-router';
import { useApp } from '@/contexts/AppContext';
import { ALLERGY_OPTIONS } from '@/constants/config';
import { ScreenShell } from '@/components/common/ScreenShell';
import { TopBar } from '@/components/common/TopBar';
import { ScreenIntro } from '@/components/common/ScreenIntro';
import { CalloutCard } from '@/components/common/CalloutCard';
import { ChoiceCheckItem } from '@/components/common/ChoiceCheckItem';
import { AppButton } from '@/components/buttons/AppButton';

/**
 * Exact Figma Update Allergies screen (nodes 2:116 Light / 2:117 Dark).
 */
export default function AllergiesScreen() {
  const { preferences, updatePreferences, triggerHaptic } = useApp();
  const router = useRouter();
  const [selected, setSelected] = useState<string[]>(preferences.allergies);
  const [saving, setSaving] = useState(false);

  const toggle = (item: string) => {
    triggerHaptic('light');
    setSelected((prev) =>
      prev.includes(item) ? prev.filter((x) => x !== item) : [...prev, item]
    );
  };

  const handleSave = async () => {
    setSaving(true);
    try {
      await updatePreferences({ allergies: selected });
      triggerHaptic('success');
      router.back();
    } finally {
      setSaving(false);
    }
  };

  return (
    <ScreenShell
      topBar={<TopBar variant="inner" title="Allergies" />}
      bottomControls={<AppButton label="Save Allergies" loading={saving} onPress={handleSave} />}
    >
      <ScreenIntro
        eyebrow="COOKING PREFERENCES"
        title="Allergies & restrictions"
        subtitle="Choose ingredients you'd like to avoid so Recipic can personalize suggestions."
      />

      <CalloutCard
        icon="alert"
        title="Verify allergens yourself"
        description="AI can miss allergens. Always check ingredient labels and cross-contact risks before cooking."
      />

      <View style={styles.stack}>
        {ALLERGY_OPTIONS.map((opt) => (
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
