import { Ingredient, IngredientSubstitution, Recipe } from '@/types';

const ALLERGEN_KEYWORDS: Record<string, string[]> = {
  peanuts: ['peanut', 'mani', 'kare-kare', 'peanut butter'],
  'tree nuts': ['almond', 'cashew', 'walnut', 'pecan', 'pistachio', 'hazelnut', 'macadamia', 'kasoy'],
  shellfish: ['shrimp', 'prawn', 'hipon', 'crab', 'alimango', 'lobster', 'mussel', 'tahong', 'clam', 'oyster', 'scallop', 'squid', 'pusit', 'bagoong', 'alamang', 'oyster sauce'],
  seafood: ['shrimp', 'prawn', 'hipon', 'crab', 'fish', 'isda', 'tilapia', 'bangus', 'salmon', 'tuna', 'patis', 'fish sauce', 'bagoong', 'squid', 'mussel', 'oyster', 'shellfish', 'anchovy'],
  fish: ['fish', 'isda', 'tilapia', 'bangus', 'galunggong', 'salmon', 'tuna', 'patis', 'fish sauce', 'anchovy', 'tuyo', 'tinapa', 'dilis'],
  soy: ['soy', 'toyo', 'tofu', 'tokwa', 'tamari', 'miso', 'edamame', 'taho', 'soybean'],
  wheat: ['wheat', 'flour', 'harina', 'bread', 'pasta', 'noodle', 'canton', 'bihon', 'lumpia wrapper', 'wrapper', 'breadcrumbs', 'soy sauce', 'toyo'],
  gluten: ['wheat', 'flour', 'harina', 'bread', 'pasta', 'noodle', 'canton', 'soy sauce', 'toyo', 'barley', 'rye', 'malt'],
  dairy: ['milk', 'gatas', 'butter', 'cheese', 'keso', 'cream', 'yogurt', 'evaporated milk', 'condensed milk', 'whey', 'casein'],
  milk: ['milk', 'gatas', 'butter', 'cheese', 'keso', 'cream', 'yogurt', 'evaporated milk', 'condensed milk'],
  eggs: ['egg', 'itlog', 'mayonnaise', 'mayo', 'meringue', 'custard', 'leche flan'],
  sesame: ['sesame', 'linga', 'tahini', 'sesame oil'],
};

function escapeRegExp(str: string): string {
  return str.replace(/[.*+?^${}()|[\]\\]/g, '\\$&');
}

function matchesAllergenTerm(text: string, term: string): boolean {
  const escaped = escapeRegExp(term.trim());
  if (!escaped) return false;
  return new RegExp(`(^|[^a-z0-9])${escaped}(?:s|es)?([^a-z0-9]|$)`, 'i').test(text);
}

export interface MatchedAllergyWarning {
  allergy: string;
  matchedIn: string[];
}

/**
 * Checks a user's saved allergy preferences against a recipe's declared allergens,
 * ingredient names, and any active user-selected substitutions.
 * NOTE: Heuristic assistance only — AI and local keyword checks can be incomplete
 * and users must always verify product labels and cross-contact risks.
 */
export function detectUserAllergyMatches(
  recipe: Recipe,
  userAllergies: string[],
  activeSubstitutions: Record<string, IngredientSubstitution> = {}
): MatchedAllergyWarning[] {
  const cleanedAllergies = userAllergies
    .map((a) => a.trim())
    .filter((a) => a.length > 0 && a.toLowerCase() !== 'none');

  if (cleanedAllergies.length === 0) return [];

  const effectiveIngredients: string[] = recipe.ingredients.map((ing: Ingredient) => {
    const swap = activeSubstitutions[ing.name.toLowerCase()];
    return swap ? swap.substitute : ing.name;
  });

  const declaredAllergens = recipe.allergens || [];
  const warnings: MatchedAllergyWarning[] = [];

  for (const allergy of cleanedAllergies) {
    const lowerAllergy = allergy.toLowerCase();
    const keywords = ALLERGEN_KEYWORDS[lowerAllergy] || [lowerAllergy];
    const matchedIn = new Set<string>();

    for (const declared of declaredAllergens) {
      const lowerDeclared = declared.toLowerCase();
      if (
        lowerDeclared === lowerAllergy ||
        matchesAllergenTerm(lowerDeclared, lowerAllergy) ||
        keywords.some((kw) => matchesAllergenTerm(lowerDeclared, kw))
      ) {
        matchedIn.add(declared);
      }
    }

    for (const ingName of effectiveIngredients) {
      const lowerIng = ingName.toLowerCase();
      if (keywords.some((kw) => matchesAllergenTerm(lowerIng, kw))) {
        matchedIn.add(ingName);
      }
    }

    if (matchedIn.size > 0) {
      warnings.push({
        allergy,
        matchedIn: Array.from(matchedIn),
      });
    }
  }

  return warnings;
}

/**
 * Returns the effective displayed ingredient name when a user has applied
 * a session substitution (without mutating the stored recipe).
 */
export function resolveDisplayedIngredient(
  ingredient: Ingredient,
  activeSubstitutions: Record<string, IngredientSubstitution>
): { ingredient: Ingredient; appliedSwap?: IngredientSubstitution } {
  const key = ingredient.name.toLowerCase();
  const exact = activeSubstitutions[key];
  if (exact) {
    return {
      ingredient: { ...ingredient, name: exact.substitute },
      appliedSwap: exact,
    };
  }
  // Also match partial original name (e.g., "Chicken thighs" swap matching "Chicken" or vice-versa)
  for (const [origKey, swap] of Object.entries(activeSubstitutions)) {
    if (key.includes(origKey) || origKey.includes(key)) {
      return {
        ingredient: { ...ingredient, name: swap.substitute },
        appliedSwap: swap,
      };
    }
  }
  return { ingredient };
}
