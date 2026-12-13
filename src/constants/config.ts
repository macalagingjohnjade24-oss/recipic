export const AppConfig = {
  appName: 'Recipic',
  appVersion: '1.0.0',
  apiBaseUrl: (process.env.EXPO_PUBLIC_API_BASE_URL || 'http://10.0.2.2:4000').replace(/\/+$/, ''),
  requestTimeoutMs: 30000,
  aiTimeoutMs: 45000,
} as const;

export const FOOD_CATEGORIES = [
  'All',
  'Filipino Ulam',
  'Rice Meals',
  'Noodles',
  'Vegetables',
  'Chicken',
  'Seafood',
  'Snacks',
  'Desserts',
  'International',
] as const;

export const DIETARY_OPTIONS = [
  'No specific preference',
  'Vegetarian',
  'Pescatarian',
  'Low-carb',
  'Dairy-free',
  'Other preferences',
] as const;

export const ALLERGY_OPTIONS = [
  'Peanuts',
  'Tree nuts',
  'Milk',
  'Eggs',
  'Soy',
  'Shellfish',
  'Fish',
  'Wheat',
  'Other',
] as const;

export const SUGGESTED_CHAT_QUESTIONS = [
  'What can I cook with chicken?',
  'How do I make Filipino adobo?',
  'What can I substitute for coconut milk?',
  'How do I make my soup more flavorful?',
  'Suggest an affordable meal under ₱100.',
  'What can I cook with eggs and tomatoes?',
  'How do I cook rice properly?',
  'Give me a beginner-friendly recipe.',
] as const;
