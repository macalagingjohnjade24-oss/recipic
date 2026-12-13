export interface ThemeColors {
  bg: string;
  surface: string;
  input: string;
  card: string;
  line: string;
  ink: string;
  sub: string;
  muted: string;
  orange: string;
  accent: string;
  tint: string;
  paper: string;
  on: string;
  good: string;
  amber: string;
  bad: string;
  bannerEyebrow: string;
  bannerBase: string;
  scrim: string;
}

// Exact Figma tokens from RECIPIC-APP (node 2:2 Light and 2:22 Dark)
export const lightColors: ThemeColors = {
  bg: '#FFFFFF',
  surface: '#F5F5F5',
  input: '#F5F5F5',
  card: '#FFFFFF',
  line: '#EAEAEA',
  ink: '#111111',
  sub: '#646464',
  muted: '#757575',
  orange: '#F24E0F',
  accent: '#A7330B',
  tint: '#FFF0E8',
  paper: '#FFFFFF',
  on: '#FFFFFF',
  good: '#27864A',
  amber: '#E9A23B',
  bad: '#AA2C32',
  bannerEyebrow: '#FFAB83',
  bannerBase: '#111111',
  scrim: 'rgba(17, 17, 17, 0.48)',
};

export const darkColors: ThemeColors = {
  bg: '#121212',
  surface: '#1A1A1A',
  input: '#252525',
  card: '#202020',
  line: '#333333',
  ink: '#FFFFFF',
  sub: '#B3B3B3',
  muted: '#858585',
  orange: '#F24E0F',
  accent: '#FF8457',
  tint: '#392219',
  paper: '#FFFFFF',
  on: '#111111',
  good: '#4ADE80',
  amber: '#FBBF24',
  bad: '#F87171',
  bannerEyebrow: '#FFAB83',
  bannerBase: '#111111',
  scrim: 'rgba(0, 0, 0, 0.65)',
};

// Backwards-compatible aliases
export const LightColors = lightColors;
export const DarkColors = darkColors;
