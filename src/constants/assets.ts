import { ImageSourcePropType } from 'react-native';
import { LocalImageKey, Recipe } from '@/types';

export const LocalImages: Record<LocalImageKey, ImageSourcePropType> = {
  adobo: require('../../assets/images/adobo.png'),
  sinigang: require('../../assets/images/sinigang.png'),
  pancit: require('../../assets/images/pancit.png'),
  inasal: require('../../assets/images/inasal.png'),
  monggo: require('../../assets/images/monggo.png'),
  turon: require('../../assets/images/turon.png'),
  tinola: require('../../assets/images/tinolang_manok.png'),
  tapsilog: require('../../assets/images/beef_tapsilog.png'),
  tomatoEgg: require('../../assets/images/tomato-egg-stirfry.png'),
  prep: require('../../assets/images/prep.png'),
  avatar: require('../../assets/images/avatar.png'),
  ytPreview: require('../../assets/images/yt_preview.png'),
};

export function resolveRecipeImage(
  imageUri?: string | null,
  imageKey?: LocalImageKey
): ImageSourcePropType {
  if (
    imageUri &&
    (imageUri.startsWith('file://') ||
      imageUri.startsWith('http') ||
      imageUri.startsWith('content://') ||
      imageUri.startsWith('data:'))
  ) {
    return { uri: imageUri };
  }
  if (imageKey && LocalImages[imageKey]) {
    return LocalImages[imageKey];
  }
  return LocalImages.prep;
}

/**
 * Maps a dish name strictly to a genuine matching local dish photo asset.
 * Dishes without a dedicated local photo fall back to the neutral kitchen prep asset
 * instead of displaying an unrelated dish's photograph.
 */
export function matchLocalImageKey(dishName: string): LocalImageKey {
  const lower = dishName.trim().toLowerCase();
  if (
    lower.includes('adobo') &&
    !lower.includes('pork') &&
    !lower.includes('baboy') &&
    !lower.includes('pusit') &&
    !lower.includes('squid') &&
    !lower.includes('beef') &&
    !lower.includes('kangkong')
  ) {
    return 'adobo';
  }
  if (lower.includes('sinigang') && (lower.includes('hipon') || lower.includes('shrimp'))) {
    return 'sinigang';
  }
  if (lower.includes('pancit canton')) return 'pancit';
  if (lower.includes('inasal')) return 'inasal';
  if (lower.includes('monggo') || lower.includes('mung bean')) return 'monggo';
  if (lower.includes('turon')) return 'turon';
  if (lower.includes('tinola') && (lower.includes('manok') || lower.includes('chicken'))) {
    return 'tinola';
  }
  if (lower.includes('tapsilog') || lower.includes('beef tapa')) return 'tapsilog';
  if (lower.includes('tomato') && lower.includes('egg')) return 'tomatoEgg';
  return 'prep';
}

export function hasValidImageUri(uri?: string | null): boolean {
  if (!uri) return false;
  return (
    uri.startsWith('file://') ||
    uri.startsWith('http://') ||
    uri.startsWith('https://') ||
    uri.startsWith('content://') ||
    uri.startsWith('data:')
  );
}

/**
 * Returns whether an AI-generated or seeded recipe has a genuine displayable photo.
 * AI-generated recipes must never fall back to unrelated local food images.
 */
export function hasDisplayableRecipeImage(
  recipe: Pick<Recipe, 'dishName' | 'imageUri' | 'imageKey' | 'isAIGenerated'>,
  ignoreUri = false
): boolean {
  if (!ignoreUri && hasValidImageUri(recipe.imageUri)) return true;
  if (recipe.isAIGenerated) return false;
  return true;
}

/**
 * Canonical recipe image resolver shared across Home, Featured, Popular, My Recipes,
 * Recipe Details, Cooking Mode, and Cooking Completed.
 * Ensures consistent photos across all screens and automatically upgrades stale saved
 * SQLite records to the exact matching local dish asset (while always prioritizing real imageUri).
 */
export function resolveRecipeDisplayImage(
  recipe: Pick<Recipe, 'dishName' | 'imageUri' | 'imageKey'>,
  ignoreUri = false
): ImageSourcePropType {
  const canonicalKey = matchLocalImageKey(recipe.dishName);
  return resolveRecipeImage(ignoreUri ? null : recipe.imageUri, canonicalKey);
}
