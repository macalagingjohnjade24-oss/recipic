import * as Linking from 'expo-linking';
import { apiRequest } from '@/services/api';
import { LanguageCode, RecipeImageMetadata } from '@/types';

interface ImageSearchApiResponse {
  success?: boolean;
  cached?: boolean;
  image?: Record<string, unknown> | null;
}

// Session cache avoids repeating identical backend lookups when navigating between Chat & Recipe screens
const sessionImageCache = new Map<string, RecipeImageMetadata | null>();

function normalizeCacheKey(dishName: string, category?: string): string {
  return `${dishName.replace(/\s+/g, ' ').trim().toLowerCase()}::${(category || '').trim().toLowerCase()}`;
}

function validateImageMetadata(raw: unknown): RecipeImageMetadata | null {
  if (!raw || typeof raw !== 'object') return null;
  const obj = raw as Record<string, unknown>;
  const imageUrl = typeof obj.imageUrl === 'string' ? obj.imageUrl.trim() : '';
  const dishName = typeof obj.dishName === 'string' ? obj.dishName.trim() : '';
  const photographer = typeof obj.photographer === 'string' ? obj.photographer.trim() : '';
  const sourceUrl = typeof obj.sourceUrl === 'string' ? obj.sourceUrl.trim() : '';
  const attribution = typeof obj.attribution === 'string' ? obj.attribution.trim() : '';
  const provider =
    obj.provider === 'Pixabay' || obj.provider === 'Wikimedia Commons' ? obj.provider : null;

  if (
    !provider ||
    !dishName ||
    !photographer ||
    !attribution ||
    !/^https?:\/\//i.test(imageUrl) ||
    !/^https?:\/\//i.test(sourceUrl)
  ) {
    return null;
  }

  return {
    imageUrl,
    dishName,
    provider,
    photographer,
    ...(typeof obj.license === 'string' && obj.license.trim() ? { license: obj.license.trim() } : {}),
    ...(typeof obj.licenseUrl === 'string' && /^https?:\/\//i.test(obj.licenseUrl)
      ? { licenseUrl: obj.licenseUrl.trim() }
      : {}),
    sourceUrl,
    attribution,
    ...(typeof obj.width === 'number' && Number.isFinite(obj.width) ? { width: obj.width } : {}),
    ...(typeof obj.height === 'number' && Number.isFinite(obj.height) ? { height: obj.height } : {}),
  };
}

export async function fetchRecipeOnlineImage(params: {
  dishName: string;
  ingredients?: string[];
  category?: string;
  language?: LanguageCode;
}): Promise<RecipeImageMetadata | null> {
  const cleanDish = params.dishName.replace(/\s+/g, ' ').trim();
  if (cleanDish.length < 2) return null;

  const cacheKey = normalizeCacheKey(cleanDish, params.category);
  if (sessionImageCache.has(cacheKey)) {
    return sessionImageCache.get(cacheKey) ?? null;
  }

  const query = new URLSearchParams();
  query.set('dish', cleanDish);
  if (params.ingredients && params.ingredients.length > 0) {
    query.set('ingredients', params.ingredients.slice(0, 8).join(','));
  }
  if (params.category?.trim()) {
    query.set('category', params.category.trim());
  }
  if (params.language) {
    query.set('language', params.language);
  }

  try {
    const data = await apiRequest<ImageSearchApiResponse>(
      `/api/images/recipe?${query.toString()}`,
      { method: 'GET', timeoutMs: 15_000 }
    );
    const validated = validateImageMetadata(data.image);
    sessionImageCache.set(cacheKey, validated);
    return validated;
  } catch {
    // Do not cache transient network failures so retry / revisit can succeed later
    return null;
  }
}

export async function openImageSourceUrl(url: string): Promise<boolean> {
  if (
    !url ||
    (!url.startsWith('https://pixabay.com/') &&
      !url.startsWith('https://commons.wikimedia.org/') &&
      !url.startsWith('https://creativecommons.org/'))
  ) {
    return false;
  }
  try {
    await Linking.openURL(url);
    return true;
  } catch {
    return false;
  }
}
