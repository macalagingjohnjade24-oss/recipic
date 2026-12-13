import { apiRequest, ApiError } from '@/services/api';
import { AppConfig } from '@/constants/config';
import { matchLocalImageKey } from '@/constants/assets';
import { CookingExperience, FoodCategory, LanguageCode, Recipe, RecipeImageMetadata } from '@/types';
import { slugifyId } from '@/utils/formatting';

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

export function validateAndNormalizeRecipe(
  raw: Record<string, unknown>,
  options?: { imageUri?: string; scanId?: string; imageAttribution?: RecipeImageMetadata | null }
): Recipe {
  const dishName = typeof raw.dishName === 'string' ? raw.dishName.trim() : '';
  const description = typeof raw.description === 'string' ? raw.description.trim() : '';
  const rawIngredients = Array.isArray(raw.ingredients) ? raw.ingredients : [];
  const rawInstructions = Array.isArray(raw.instructions) ? raw.instructions : [];

  if (!dishName || rawIngredients.length === 0 || rawInstructions.length === 0) {
    throw new ApiError(
      'INVALID_RESPONSE',
      'The generated recipe was incomplete. Please try generating again.'
    );
  }

  const rawCategory = typeof raw.category === 'string' ? raw.category : 'Filipino Ulam';
  const category: Exclude<FoodCategory, 'All'> = VALID_CATEGORIES.includes(
    rawCategory as Exclude<FoodCategory, 'All'>
  )
    ? (rawCategory as Exclude<FoodCategory, 'All'>)
    : 'Filipino Ulam';

  const ingredients = rawIngredients
    .map((item, idx) => {
      if (!item || typeof item !== 'object') return null;
      const obj = item as Record<string, unknown>;
      const name = typeof obj.name === 'string' ? obj.name.trim() : '';
      if (!name) return null;
      const qtyNum = Number(obj.quantity);
      const quantity = Number.isFinite(qtyNum) && qtyNum >= 0 ? qtyNum : 1;
      const unit = typeof obj.unit === 'string' ? obj.unit.trim() : '';
      const optional = Boolean(obj.optional);
      let estimatedCostPHP: number | null | undefined = undefined;
      if (obj.estimatedCostPHP === null) {
        estimatedCostPHP = null;
      } else if (obj.estimatedCostPHP !== undefined) {
        const parsed = Number(obj.estimatedCostPHP);
        if (Number.isFinite(parsed) && parsed >= 0) {
          estimatedCostPHP = Math.round(parsed * 100) / 100;
        }
      }
      const unitPriceNote =
        typeof obj.unitPriceNote === 'string' && obj.unitPriceNote.trim()
          ? obj.unitPriceNote.trim()
          : undefined;
      const id =
        typeof obj.id === 'string' && obj.id.trim() ? obj.id.trim() : `ingredient-${idx + 1}`;
      return { id, name, quantity, unit, optional, estimatedCostPHP, unitPriceNote };
    })
    .filter((i): i is NonNullable<typeof i> => i !== null);

  const instructions = rawInstructions
    .map((item, idx) => {
      if (!item || typeof item !== 'object') return null;
      const obj = item as Record<string, unknown>;
      const title =
        typeof obj.title === 'string' && obj.title.trim() ? obj.title.trim() : `Step ${idx + 1}`;
      const desc = typeof obj.description === 'string' ? obj.description.trim() : '';
      if (!desc) return null;
      const dur = Number(obj.durationMinutes);
      return {
        step: idx + 1,
        title,
        description: desc,
        durationMinutes:
          Number.isFinite(dur) && dur >= 1 ? Math.min(360, Math.round(dur)) : undefined,
        tip: typeof obj.tip === 'string' && obj.tip.trim() ? obj.tip.trim() : undefined,
      };
    })
    .filter((s): s is NonNullable<typeof s> => s !== null);

  if (ingredients.length === 0 || instructions.length === 0) {
    throw new ApiError('INVALID_RESPONSE', 'Recipe ingredients or steps could not be validated.');
  }

  const substitutions = Array.isArray(raw.substitutions)
    ? raw.substitutions
        .map((s) => {
          if (!s || typeof s !== 'object') return null;
          const obj = s as Record<string, unknown>;
          const original = typeof obj.original === 'string' ? obj.original.trim() : '';
          const substitute = typeof obj.substitute === 'string' ? obj.substitute.trim() : '';
          const explanation = typeof obj.explanation === 'string' ? obj.explanation.trim() : '';
          if (!original || !substitute || !explanation) return null;
          const flavorNote =
            typeof obj.flavorNote === 'string' && obj.flavorNote.trim()
              ? obj.flavorNote.trim()
              : undefined;
          const quantityGuidance =
            typeof obj.quantityGuidance === 'string' && obj.quantityGuidance.trim()
              ? obj.quantityGuidance.trim()
              : undefined;
          return { original, substitute, explanation, flavorNote, quantityGuidance };
        })
        .filter((s): s is NonNullable<typeof s> => s !== null)
    : [];

  const tips = Array.isArray(raw.tips)
    ? raw.tips.filter((t): t is string => typeof t === 'string' && t.trim().length > 0)
    : [];

  const allergens = Array.isArray(raw.allergens)
    ? raw.allergens.filter((a): a is string => typeof a === 'string' && a.trim().length > 0)
    : [];

  const servings = Math.max(1, Math.min(20, Math.round(Number(raw.servings) || 4)));
  const prepTime = Math.max(1, Math.round(Number(raw.preparationTime) || 10));
  const cookTime = Math.max(1, Math.round(Number(raw.cookingTime) || 25));
  const totalTime = Math.max(
    prepTime + cookTime,
    Math.round(Number(raw.totalTime) || prepTime + cookTime)
  );

  // Calculate or preserve truthful cost estimate; never fabricate an arbitrary ₱180 if unavailable
  const pricedSum = ingredients.reduce(
    (acc, item) =>
      typeof item.estimatedCostPHP === 'number' && Number.isFinite(item.estimatedCostPHP)
        ? acc + item.estimatedCostPHP
        : acc,
    0
  );
  const hasAnyPricedItem = ingredients.some(
    (item) => typeof item.estimatedCostPHP === 'number' && Number.isFinite(item.estimatedCostPHP)
  );
  const rawTotal = Number(raw.estimatedCostPHP);
  let estimatedCostPHP = 0;
  let costEstimateUnavailable = false;
  if (raw.estimatedCostPHP === null) {
    if (hasAnyPricedItem) {
      estimatedCostPHP = Math.round(pricedSum);
    } else {
      costEstimateUnavailable = true;
    }
  } else if (Number.isFinite(rawTotal) && rawTotal >= 0) {
    estimatedCostPHP = Math.round(rawTotal);
  } else if (hasAnyPricedItem) {
    estimatedCostPHP = Math.round(pricedSum);
  } else {
    costEstimateUnavailable = true;
  }

  // Deterministic recipe ID when tied to a confirmed scanId so retries update instead of duplicating
  const recipeId = options?.scanId
    ? `recipe-${options.scanId}`
    : `${slugifyId(dishName)}-${Date.now().toString(36)}`;

  return {
    id: recipeId,
    scanId: options?.scanId,
    dishName,
    description: description || `A homemade ${dishName} recipe tailored for your kitchen.`,
    category,
    difficulty:
      raw.difficulty === 'Medium' ||
      raw.difficulty === 'Intermediate' ||
      raw.difficulty === 'Advanced' ||
      raw.difficulty === 'Easy' ||
      raw.difficulty === 'Beginner'
        ? raw.difficulty
        : 'Beginner',
    preparationTime: prepTime,
    cookingTime: cookTime,
    totalTime,
    servings,
    estimatedCostPHP,
    costEstimateUnavailable,
    imageKey: options?.imageUri ? undefined : matchLocalImageKey(dishName),
    imageUri: options?.imageUri,
    imageAttribution: options?.imageAttribution ?? null,
    ingredients,
    instructions,
    substitutions,
    tips,
    allergens,
    allergenNotice:
      allergens.length > 0
        ? `Allergens: ${allergens.join(', ')}. AI allergen information may be incomplete — always verify ingredient labels and cross-contact risks.`
        : 'AI allergen information may be incomplete — always check packaged ingredient labels for allergens.',
    isAIGenerated: true,
  };
}

export async function generateRecipeFromDish(params: {
  dishName: string;
  recognitionDescription?: string;
  scanId?: string;
  servings: number;
  cookingExperience: CookingExperience;
  dietaryPreferences: string[];
  allergies: string[];
  language: LanguageCode;
  visibleIngredients?: string[];
  imageUri?: string;
  imageAttribution?: RecipeImageMetadata | null;
}): Promise<Recipe> {
  const response = await apiRequest<{ recipe: Record<string, unknown> }>('/api/recipe/generate', {
    method: 'POST',
    timeoutMs: AppConfig.aiTimeoutMs,
    body: {
      dishName: params.dishName,
      ...(params.recognitionDescription
        ? { recognitionDescription: params.recognitionDescription }
        : {}),
      servings: params.servings,
      cookingExperience: params.cookingExperience,
      dietaryPreferences: params.dietaryPreferences,
      allergies: params.allergies,
      language: params.language,
      visibleIngredients: params.visibleIngredients || [],
    },
  });

  if (!response.recipe || typeof response.recipe !== 'object') {
    throw new ApiError('INVALID_RESPONSE', 'Recipe data was missing from the server response.');
  }

  return validateAndNormalizeRecipe(response.recipe, {
    imageUri: params.imageUri,
    scanId: params.scanId,
    imageAttribution: params.imageAttribution ?? null,
  });
}
