import React, { useEffect } from 'react';
import { useRouter } from 'expo-router';
import { DesignSystemShowcase } from '@/components/dev/DesignSystemShowcase';

/**
 * Dev-only route for previewing the Recipic design system (/dev-showcase).
 * Not linked from production navigation; redirects immediately in production builds.
 */
export default function DevShowcaseRoute() {
  const router = useRouter();

  useEffect(() => {
    if (!__DEV__) {
      router.replace('/(tabs)/home');
    }
  }, [router]);

  if (!__DEV__) return null;
  return <DesignSystemShowcase />;
}
