import React, { useState } from 'react';
import { StyleSheet, View } from 'react-native';
import { useRouter } from 'expo-router';
import { useApp } from '@/contexts/AppContext';
import { LanguageCode } from '@/types';
import { ScreenShell } from '@/components/common/ScreenShell';
import { TopBar } from '@/components/common/TopBar';
import { ScreenIntro } from '@/components/common/ScreenIntro';
import { RadioOptionItem } from '@/components/common/RadioOptionItem';
import { AppButton } from '@/components/buttons/AppButton';

const LANGUAGES: { code: LanguageCode; title: string; subtitle: string }[] = [
  { code: 'en', title: 'English', subtitle: 'App interface, recipes, and AI chat in English' },
  {
    code: 'tl',
    title: 'Filipino / Tagalog',
    subtitle: 'Translated main screens and Tagalog AI cooking guidance',
  },
  {
    code: 'ceb',
    title: 'Cebuano / Bisaya',
    subtitle: 'Translated main screens and Bisaya AI cooking guidance',
  },
];

/**
 * Exact Figma Language Preferences screen (nodes 2:112 Light / 2:113 Dark).
 */
export default function LanguageScreen() {
  const { preferences, updatePreferences, triggerHaptic } = useApp();
  const router = useRouter();
  const [selected, setSelected] = useState<LanguageCode>(preferences.language);
  const [saving, setSaving] = useState(false);

  const handleSave = async () => {
    setSaving(true);
    try {
      await updatePreferences({ language: selected });
      triggerHaptic('success');
      router.back();
    } finally {
      setSaving(false);
    }
  };

  return (
    <ScreenShell
      topBar={<TopBar variant="inner" title="Preferred Language" />}
      bottomControls={<AppButton label="Save Language" loading={saving} onPress={handleSave} />}
    >
      <ScreenIntro
        eyebrow="COOKING PREFERENCES"
        title="Choose your language"
        subtitle="Pick the language you prefer for recipe guidance and assistant responses."
      />

      <View style={styles.stack}>
        {LANGUAGES.map((lang) => (
          <RadioOptionItem
            key={lang.code}
            title={lang.title}
            subtitle={lang.subtitle}
            selected={selected === lang.code}
            onSelect={() => {
              triggerHaptic('light');
              setSelected(lang.code);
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
