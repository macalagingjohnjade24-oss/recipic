import React from 'react';
import Svg, { Path } from 'react-native-svg';
import { useTheme } from '@/contexts/ThemeContext';

interface RecipicLogoProps {
  size?: number;
  forceInkColor?: string;
}

/**
 * Exact vector reproduction of Figma's "Official Recipic symbol" (node 12:1318).
 * Transparent canvas; only the P body follows the appearance mode (ink).
 */
export function RecipicLogo({ size = 32, forceInkColor }: RecipicLogoProps) {
  const { colors } = useTheme();
  const bodyColor = forceInkColor ?? colors.ink;

  return (
    <Svg width={size} height={size} viewBox="0 0 32 32" fill="none">
      {/* P stem */}
      <Path
        d="M10.6667 8.53333C10.6667 7.06057 9.47276 5.86667 8 5.86667C6.52724 5.86667 5.33333 7.06057 5.33333 8.53333V25.6C5.33333 27.0728 6.52724 28.2667 8 28.2667C9.47276 28.2667 10.6667 27.0728 10.6667 25.6V8.53333Z"
        fill={bodyColor}
      />
      {/* P ring */}
      <Path
        d="M26.1333 15.4667C26.1333 19.5904 22.7904 22.9333 18.6667 22.9333C14.5429 22.9333 11.2 19.5904 11.2 15.4667C11.2 11.3429 14.5429 8 18.6667 8C22.7904 8 26.1333 11.3429 26.1333 15.4667Z"
        stroke={bodyColor}
        strokeWidth={4.26667}
      />
      {/* Orange inner circle */}
      <Path
        d="M18.6667 19.2C20.7285 19.2 22.4 17.5285 22.4 15.4667C22.4 13.4048 20.7285 11.7333 18.6667 11.7333C16.6048 11.7333 14.9333 13.4048 14.9333 15.4667C14.9333 17.5285 16.6048 19.2 18.6667 19.2Z"
        fill={colors.orange}
      />
      {/* White glint */}
      <Path
        d="M17.3333 15.4667C18.0697 15.4667 18.6667 14.8697 18.6667 14.1333C18.6667 13.397 18.0697 12.8 17.3333 12.8C16.597 12.8 16 13.397 16 14.1333C16 14.8697 16.597 15.4667 17.3333 15.4667Z"
        fill={colors.paper}
      />
      {/* Orange upper dot */}
      <Path
        d="M27.2 7.2C28.2309 7.2 29.0667 6.36426 29.0667 5.33333C29.0667 4.3024 28.2309 3.46667 27.2 3.46667C26.1691 3.46667 25.3333 4.3024 25.3333 5.33333C25.3333 6.36426 26.1691 7.2 27.2 7.2Z"
        fill={colors.orange}
      />
    </Svg>
  );
}
