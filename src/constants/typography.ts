import { TextStyle } from 'react-native';

export const FontFamily = {
  regular: 'Inter_400Regular',
  medium: 'Inter_500Medium',
  semiBold: 'Inter_600SemiBold',
  bold: 'Inter_700Bold',
} as const;

export type TypographyVariant =
  | 'splashBrand'
  | 'timerReadout'
  | 'display'
  | 'dialogTitle'
  | 'bannerTitle'
  | 'wordmark'
  | 'sectionTitle'
  | 'topBarTitle'
  | 'cardTitle'
  | 'subtitle'
  | 'body'
  | 'button'
  | 'rowTitle'
  | 'calloutTitle'
  | 'bodySmall'
  | 'hint'
  | 'hintSemiBold'
  | 'meta'
  | 'metaRegular'
  | 'chip'
  | 'link'
  | 'eyebrow'
  | 'bannerEyebrow'
  | 'navLabel';

export const Typography: Record<TypographyVariant, TextStyle> = {
  splashBrand: {
    fontFamily: FontFamily.bold,
    fontSize: 56,
    lineHeight: 62,
    letterSpacing: -1.68,
  },
  timerReadout: {
    fontFamily: FontFamily.bold,
    fontSize: 62,
    lineHeight: 69,
    letterSpacing: -1.86,
  },
  display: {
    fontFamily: FontFamily.bold,
    fontSize: 32,
    lineHeight: 36,
    letterSpacing: -0.96,
  },
  dialogTitle: {
    fontFamily: FontFamily.bold,
    fontSize: 24,
    lineHeight: 33,
    letterSpacing: -0.72,
  },
  bannerTitle: {
    fontFamily: FontFamily.bold,
    fontSize: 22,
    lineHeight: 30,
  },
  wordmark: {
    fontFamily: FontFamily.bold,
    fontSize: 21,
    lineHeight: 29,
  },
  sectionTitle: {
    fontFamily: FontFamily.bold,
    fontSize: 20,
    lineHeight: 27,
  },
  topBarTitle: {
    fontFamily: FontFamily.bold,
    fontSize: 17,
    lineHeight: 23,
  },
  cardTitle: {
    fontFamily: FontFamily.bold,
    fontSize: 16,
    lineHeight: 22,
  },
  subtitle: {
    fontFamily: FontFamily.medium,
    fontSize: 16,
    lineHeight: 22,
  },
  body: {
    fontFamily: FontFamily.regular,
    fontSize: 15,
    lineHeight: 21,
  },
  button: {
    fontFamily: FontFamily.semiBold,
    fontSize: 14,
    lineHeight: 19,
  },
  rowTitle: {
    fontFamily: FontFamily.semiBold,
    fontSize: 14,
    lineHeight: 19,
  },
  calloutTitle: {
    fontFamily: FontFamily.bold,
    fontSize: 14,
    lineHeight: 19,
  },
  bodySmall: {
    fontFamily: FontFamily.regular,
    fontSize: 14,
    lineHeight: 19,
  },
  hint: {
    fontFamily: FontFamily.regular,
    fontSize: 13,
    lineHeight: 18,
  },
  hintSemiBold: {
    fontFamily: FontFamily.semiBold,
    fontSize: 13,
    lineHeight: 18,
  },
  meta: {
    fontFamily: FontFamily.medium,
    fontSize: 12,
    lineHeight: 17,
  },
  metaRegular: {
    fontFamily: FontFamily.regular,
    fontSize: 12,
    lineHeight: 17,
  },
  chip: {
    fontFamily: FontFamily.semiBold,
    fontSize: 12,
    lineHeight: 17,
  },
  link: {
    fontFamily: FontFamily.bold,
    fontSize: 12,
    lineHeight: 17,
  },
  eyebrow: {
    fontFamily: FontFamily.bold,
    fontSize: 11,
    lineHeight: 15,
    letterSpacing: 1.32,
    textTransform: 'uppercase',
  },
  bannerEyebrow: {
    fontFamily: FontFamily.bold,
    fontSize: 10,
    lineHeight: 14,
    letterSpacing: 0.8,
    textTransform: 'uppercase',
  },
  navLabel: {
    fontFamily: FontFamily.semiBold,
    fontSize: 10,
    lineHeight: 14,
  },
};
