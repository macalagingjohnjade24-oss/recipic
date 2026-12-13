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
 * Exact Figma Notifications screen (nodes 2:120 Light / 2:121 Dark).
 */
export default function NotificationsScreen() {
  const { preferences, updatePreferences, triggerHaptic } = useApp();
  const router = useRouter();
  const [settings, setSettings] = useState(preferences.notifications);
  const [saving, setSaving] = useState(false);

  const handleSave = async () => {
    setSaving(true);
    try {
      await updatePreferences({ notifications: settings });
      triggerHaptic('success');
      router.back();
    } finally {
      setSaving(false);
    }
  };

  return (
    <ScreenShell
      topBar={<TopBar variant="inner" title="Notifications" />}
      bottomControls={<AppButton label="Save Settings" loading={saving} onPress={handleSave} />}
    >
      <ScreenIntro
        eyebrow="APP SETTINGS"
        title="Your notifications"
        subtitle="Choose which updates you receive."
      />

      <View style={styles.stack}>
        <ChoiceCheckItem
          label="Cooking reminders"
          selected={settings.cookingReminders}
          onToggle={() => {
            triggerHaptic('light');
            setSettings((s) => ({ ...s, cookingReminders: !s.cookingReminders }));
          }}
        />
        <ChoiceCheckItem
          label="Recipe suggestions"
          selected={settings.recipeSuggestions}
          onToggle={() => {
            triggerHaptic('light');
            setSettings((s) => ({ ...s, recipeSuggestions: !s.recipeSuggestions }));
          }}
        />
        <ChoiceCheckItem
          label="Application updates"
          selected={settings.appUpdates}
          onToggle={() => {
            triggerHaptic('light');
            setSettings((s) => ({ ...s, appUpdates: !s.appUpdates }));
          }}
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
