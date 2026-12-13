import React, { useState } from 'react';
import { StyleSheet, View } from 'react-native';
import { useRouter } from 'expo-router';
import { useApp } from '@/contexts/AppContext';
import { ScreenShell } from '@/components/common/ScreenShell';
import { TopBar } from '@/components/common/TopBar';
import { ScreenIntro } from '@/components/common/ScreenIntro';
import { ChoiceCheckItem } from '@/components/common/ChoiceCheckItem';
import { AppButton } from '@/components/buttons/AppButton';

/**
 * Exact Figma Sound and Haptics screen (nodes 2:132 Light / 2:133 Dark).
 */
export default function SoundHapticsScreen() {
  const { preferences, updatePreferences, triggerHaptic } = useApp();
  const router = useRouter();
  const [settings, setSettings] = useState(preferences.soundHaptics);
  const [saving, setSaving] = useState(false);

  const handleSave = async () => {
    setSaving(true);
    try {
      await updatePreferences({ soundHaptics: settings });
      triggerHaptic('success');
      router.back();
    } finally {
      setSaving(false);
    }
  };

  return (
    <ScreenShell
      topBar={<TopBar variant="inner" title="Sound and Haptics" />}
      bottomControls={<AppButton label="Save Settings" loading={saving} onPress={handleSave} />}
    >
      <ScreenIntro
        eyebrow="APP SETTINGS"
        title="Sound and haptics"
        subtitle="Customize feedback while you cook."
      />

      <View style={styles.stack}>
        <ChoiceCheckItem
          label="Timer sound"
          selected={settings.timerSound}
          onToggle={() => setSettings((s) => ({ ...s, timerSound: !s.timerSound }))}
        />
        <ChoiceCheckItem
          label="Haptic feedback"
          selected={settings.hapticFeedback}
          onToggle={() => setSettings((s) => ({ ...s, hapticFeedback: !s.hapticFeedback }))}
        />
        <ChoiceCheckItem
          label="Scan capture sound"
          selected={settings.scanCaptureSound}
          onToggle={() => setSettings((s) => ({ ...s, scanCaptureSound: !s.scanCaptureSound }))}
        />
      </View>
    </ScreenShell>
  );
}

const styles = StyleSheet.create({
  stack: {
    gap: 8,
  },
});
