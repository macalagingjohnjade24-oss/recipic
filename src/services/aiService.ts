import { apiRequest, ApiError } from '@/services/api';
import { AppConfig } from '@/constants/config';
import {
  ChatMessageRecord,
  ChatRecipeRecommendation,
  ChatVideoSuggestion,
  CookingExperience,
  FoodCategory,
  LanguageCode,
  Recipe,
} from '@/types';

export interface ChatResponsePayload {
  reply: string;
  recommendedRecipe?: ChatRecipeRecommendation | null;
  videoSuggestion?: ChatVideoSuggestion | null;
}

const VALID_CATEGORIES: Exclude<FoodCategory, 'All'>[] = [
  'Filipino Ulam',
  'Rice Meals',
  'Noodles',
  'Vegetables',
  'Chicken',
  'Seafood',
  'Snacks',
  'Desserts',
  'International',
];

function validateRecommendedRecipe(raw: unknown): ChatRecipeRecommendation | null {
  if (!raw || typeof raw !== 'object') return null;
  const obj = raw as Record<string, unknown>;
  const dishName = typeof obj.dishName === 'string' ? obj.dishName.trim() : '';
  const description = typeof obj.description === 'string' ? obj.description.trim() : '';
  if (!dishName || !description) return null;

  const rawCategory = typeof obj.category === 'string' ? obj.category.trim() : '';
  const category = VALID_CATEGORIES.includes(rawCategory as Exclude<FoodCategory, 'All'>)
    ? (rawCategory as Exclude<FoodCategory, 'All'>)
    : undefined;

  const difficulty =
    obj.difficulty === 'Beginner' ||
    obj.difficulty === 'Easy' ||
    obj.difficulty === 'Intermediate' ||
    obj.difficulty === 'Medium' ||
    obj.difficulty === 'Advanced'
      ? obj.difficulty
      : undefined;

  const prepTime =
    Number.isFinite(Number(obj.prepTime)) && Number(obj.prepTime) >= 1
      ? Math.round(Number(obj.prepTime))
      : undefined;
  const cookTime =
    Number.isFinite(Number(obj.cookTime)) && Number(obj.cookTime) >= 1
      ? Math.round(Number(obj.cookTime))
      : undefined;
  const servings =
    Number.isFinite(Number(obj.servings)) && Number(obj.servings) >= 1
      ? Math.min(20, Math.round(Number(obj.servings)))
      : undefined;
  const estimatedCostPHP =
    obj.estimatedCostPHP === null
      ? null
      : Number.isFinite(Number(obj.estimatedCostPHP)) && Number(obj.estimatedCostPHP) >= 0
      ? Math.round(Number(obj.estimatedCostPHP))
      : undefined;

  const ingredientPreview = Array.isArray(obj.ingredientPreview)
    ? obj.ingredientPreview
        .filter((x): x is string => typeof x === 'string' && x.trim().length > 0)
        .map((x) => x.trim())
        .slice(0, 8)
    : undefined;

  const allergens = Array.isArray(obj.allergens)
    ? obj.allergens
        .filter((x): x is string => typeof x === 'string' && x.trim().length > 0)
        .map((x) => x.trim())
        .slice(0, 10)
    : undefined;

  return {
    dishName,
    description,
    category,
    difficulty,
    prepTime,
    cookTime,
    servings,
    estimatedCostPHP,
    ingredientPreview,
    allergens,
  };
}

function validateVideoSuggestion(raw: unknown): ChatVideoSuggestion | null {
  if (!raw || typeof raw !== 'object') return null;
  const obj = raw as Record<string, unknown>;
  const dishName = typeof obj.dishName === 'string' ? obj.dishName.trim() : '';
  if (!dishName) return null;
  const query =
    typeof obj.query === 'string' && obj.query.trim()
      ? obj.query.trim()
      : `${dishName} cooking tutorial`;
  return { dishName, query };
}

export async function sendChatToAssistant(params: {
  message: string;
  history: ChatMessageRecord[];
  context: {
    nickname?: string;
    cookingExperience: CookingExperience;
    dietaryPreferences: string[];
    allergies: string[];
    language: LanguageCode;
    defaultServings: number;
    currentRecipe?: Recipe | null;
  };
}): Promise<ChatResponsePayload> {
  const trimmed = params.message.trim();
  if (!trimmed) {
    throw new ApiError('VALIDATION_ERROR', 'Please enter a message before sending.');
  }

  // Send only prior completed turns (never double-send the current prompt)
  const recentHistory = params.history
    .filter((m) => !m.error && m.message.trim().length > 0)
    .slice(-12)
    .map((m) => ({
      role: m.sender === 'user' ? ('user' as const) : ('assistant' as const),
      content: m.message.trim(),
    }));

  if (
    recentHistory.length > 0 &&
    recentHistory[recentHistory.length - 1].role === 'user' &&
    recentHistory[recentHistory.length - 1].content === trimmed
  ) {
    recentHistory.pop();
  }

  const data = await apiRequest<Record<string, unknown>>('/api/chat', {
    method: 'POST',
    timeoutMs: AppConfig.aiTimeoutMs,
    body: {
      message: trimmed,
      history: recentHistory,
      context: {
        ...(params.context.nickname?.trim()
          ? { nickname: params.context.nickname.trim() }
          : {}),
        cookingExperience: params.context.cookingExperience,
        dietaryPreferences: params.context.dietaryPreferences,
        allergies: params.context.allergies,
        language: params.context.language,
        defaultServings: params.context.defaultServings,
        currentRecipe: params.context.currentRecipe
          ? {
              dishName: params.context.currentRecipe.dishName,
              servings: params.context.currentRecipe.servings,
              category: params.context.currentRecipe.category,
              ingredients: params.context.currentRecipe.ingredients.map((i) => i.name),
            }
          : null,
      },
    },
  });

  const reply = typeof data.reply === 'string' ? data.reply.trim() : '';
  if (!reply) {
    throw new ApiError('INVALID_RESPONSE', 'The cooking assistant returned an empty reply.');
  }

  return {
    reply,
    recommendedRecipe: validateRecommendedRecipe(data.recommendedRecipe),
    videoSuggestion: validateVideoSuggestion(data.videoSuggestion),
  };
}
