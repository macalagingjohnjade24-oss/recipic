export type AppearanceMode = 'light' | 'dark' | 'system';

export type LanguageCode = 'en' | 'tl' | 'ceb';

export type CookingExperience = 'Beginner' | 'Intermediate' | 'Experienced';

export type FoodCategory =
  | 'All'
  | 'Filipino Ulam'
  | 'Rice Meals'
  | 'Noodles'
  | 'Vegetables'
  | 'Chicken'
  | 'Seafood'
  | 'Snacks'
  | 'Desserts'
  | 'International';

export interface Ingredient {
  id?: string;
  name: string;
  quantity: number;
  unit: string;
  optional?: boolean;
  estimatedCostPHP?: number | null;
  unitPriceNote?: string;
  notes?: string;
}

export interface InstructionStep {
  step: number;
  title: string;
  description: string;
  durationMinutes?: number;
  tip?: string;
}

export interface IngredientSubstitution {
  original: string;
  substitute: string;
  explanation: string;
  flavorNote?: string;
  quantityGuidance?: string;
}

export interface RecipeImageMetadata {
  imageUrl: string;
  dishName: string;
  provider: 'Pixabay' | 'Wikimedia Commons';
  photographer: string;
  license?: string;
  licenseUrl?: string;
  sourceUrl: string;
  attribution: string;
  width?: number;
  height?: number;
}

export interface Recipe {
  id: string;
  scanId?: string;
  dishName: string;
  description: string;
  category: Exclude<FoodCategory, 'All'>;
  tags?: Exclude<FoodCategory, 'All'>[];
  difficulty: 'Easy' | 'Beginner' | 'Medium' | 'Intermediate' | 'Advanced';
  preparationTime: number;
  cookingTime: number;
  totalTime?: number;
  servings: number;
  estimatedCostPHP: number;
  costEstimateUnavailable?: boolean;
  imageKey?: LocalImageKey;
  imageUri?: string;
  imageAttribution?: RecipeImageMetadata | null;
  ingredients: Ingredient[];
  instructions: InstructionStep[];
  substitutions: IngredientSubstitution[];
  tips: string[];
  allergens: string[];
  allergenNotice?: string;
  isAIGenerated?: boolean;
}

export type CookingTimerStatus = 'idle' | 'running' | 'paused' | 'complete';

export interface CookingTimerState {
  status: CookingTimerStatus;
  durationSeconds: number;
  remainingSeconds: number;
  endTimestampMs: number | null;
  recipeId: string | null;
  stepIndex: number;
  completionNotified: boolean;
}

export type LocalImageKey =
  | 'adobo'
  | 'sinigang'
  | 'pancit'
  | 'inasal'
  | 'monggo'
  | 'turon'
  | 'tinola'
  | 'tapsilog'
  | 'tomatoEgg'
  | 'prep'
  | 'avatar'
  | 'ytPreview';

export interface AlternativeDish {
  dishName: string;
  reason: string;
}

export type RecognitionStatus =
  | 'identified'
  | 'non_food'
  | 'unclear'
  | 'unsupported'
  | 'error';

export type ScanIdentificationSource = 'ai' | 'manual';

export interface FoodRecognitionResult {
  scanId?: string;
  status: RecognitionStatus;
  isFood: boolean;
  imageQuality: 'clear' | 'unclear' | 'dark' | 'blurry';
  dishName: string;
  description: string;
  category: string;
  visibleIngredients: string[];
  alternatives: AlternativeDish[];
  alternativeNames?: string[];
  confidenceLabel?: string;
  needsConfirmation?: boolean;
  uncertaintyNote?: string;
  source?: ScanIdentificationSource;
  confirmed?: boolean;
  imageUri: string;
}

export interface UserProfile {
  id: number;
  nickname: string;
  profileImage: string | null;
  cookingExperience: CookingExperience;
  onboardingCompleted: boolean;
  createdAt: string;
  updatedAt: string;
}

export interface NotificationSettings {
  cookingReminders: boolean;
  recipeSuggestions: boolean;
  appUpdates: boolean;
}

export interface SoundHapticsSettings {
  timerSound: boolean;
  hapticFeedback: boolean;
  scanCaptureSound: boolean;
}

export interface UserPreferences {
  id: number;
  language: LanguageCode;
  theme: AppearanceMode;
  defaultServings: number;
  dietaryPreferences: string[];
  allergies: string[];
  notifications: NotificationSettings;
  soundHaptics: SoundHapticsSettings;
}

export interface SavedRecipeRecord {
  id: string;
  scanId?: string | null;
  dishName: string;
  description: string;
  category: string;
  recipeData: Recipe;
  imageUri: string | null;
  createdAt: string;
}

export interface ScanHistoryRecord {
  id: string;
  dishName: string;
  description: string;
  category?: string;
  visibleIngredients?: string[];
  source?: ScanIdentificationSource;
  confirmed?: boolean;
  recipeId?: string | null;
  imageUri: string | null;
  recipeData: Recipe | null;
  scannedAt: string;
}

export interface ChatRecipeRecommendation {
  dishName: string;
  description: string;
  category?: Exclude<FoodCategory, 'All'>;
  difficulty?: Recipe['difficulty'];
  prepTime?: number;
  cookTime?: number;
  servings?: number;
  estimatedCostPHP?: number | null;
  ingredientPreview?: string[];
  allergens?: string[];
  recipeId?: string;
  recipe?: Recipe;
  imageMeta?: RecipeImageMetadata | null;
  imageLookupStatus?: 'pending' | 'found' | 'not_found';
}

export interface ChatVideoSuggestion {
  dishName: string;
  query: string;
}

export type ChatErrorKind = 'offline' | 'config' | 'rate-limit' | 'timeout' | 'error';

export type ChatMessageStatus = 'sending' | 'sent' | 'failed';

export interface ChatMessageRecord {
  id: string;
  conversationId: string;
  sender: 'user' | 'assistant';
  message: string;
  recommendedRecipe?: ChatRecipeRecommendation | null;
  videoSuggestion?: ChatVideoSuggestion | null;
  status?: ChatMessageStatus;
  error?: boolean;
  errorKind?: ChatErrorKind;
  retryPrompt?: string;
  createdAt: string;
}

export interface ChatConversationSummary {
  id: string;
  title: string;
  messageCount: number;
  createdAt: string;
  updatedAt: string;
}

export interface YouTubeVideoItem {
  videoId: string;
  title: string;
  description?: string;
  channelName: string;
  thumbnailUrl?: string;
  duration?: string;
  publishedAt?: string;
  embeddable?: boolean;
  ageRestricted?: boolean;
  url: string;
}
