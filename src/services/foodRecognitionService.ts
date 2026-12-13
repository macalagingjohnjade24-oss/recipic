import { Image as RNImage } from 'react-native';
import { File, Directory, Paths } from 'expo-file-system';
import { ImageManipulator, SaveFormat } from 'expo-image-manipulator';
import { AppConfig } from '@/constants/config';
import { apiRequest, ApiError } from '@/services/api';
import { FoodRecognitionResult, LanguageCode, RecognitionStatus } from '@/types';

const MAX_LONGEST_EDGE = 1536;
const FALLBACK_LONGEST_EDGE = 1024;
const TARGET_MAX_BASE64_LENGTH = 2_000_000; // ~1.5 MB decoded
const HARD_MAX_BASE64_LENGTH = 6_600_000; // ~5 MB decoded
const UNSUPPORTED_EXT_REGEX = /\.(gif|svg|pdf|mp4|mov|hevc|bmp|tiff?)(\?.*)?$/i;

export function createScanId(): string {
  return `scan-${Date.now()}-${Math.random().toString(36).slice(2, 7)}`;
}

/**
 * Copies the user's original selected/captured photograph into persistent document storage
 * so Scan History thumbnails remain accessible after restarts and cache eviction.
 */
export async function persistLocalImage(sourceUri: string, prefix = 'scan'): Promise<string> {
  try {
    const dir = new Directory(Paths.document, 'recipic-photos');
    if (sourceUri.startsWith(dir.uri)) {
      return sourceUri;
    }
    if (!dir.exists) {
      dir.create({ intermediates: true, idempotent: true });
    }
    const filename = `${prefix}-${Date.now()}-${Math.random().toString(36).slice(2, 6)}.jpg`;
    const dest = new File(dir, filename);
    const src = new File(sourceUri);
    if (src.exists) {
      src.copy(dest);
      return dest.uri;
    }
    return sourceUri;
  } catch {
    return sourceUri;
  }
}

function probeImageDimensions(uri: string): Promise<{ width: number; height: number } | null> {
  return new Promise((resolve) => {
    let settled = false;
    const done = (val: { width: number; height: number } | null) => {
      if (settled) return;
      settled = true;
      clearTimeout(timer);
      resolve(val);
    };
    const timer = setTimeout(() => done(null), 3000);
    try {
      RNImage.getSize(
        uri,
        (width, height) => done({ width, height }),
        () => done(null)
      );
    } catch {
      done(null);
    }
  });
}

/**
 * Detects actual image MIME type from base64-encoded file header magic bytes,
 * preventing extension-to-byte mismatches (e.g. JPEG bytes stored in a .png file).
 */
export function detectImageMimeFromBase64(
  base64: string
): 'image/jpeg' | 'image/png' | 'image/webp' | null {
  const sample = base64.replace(/[\r\n\s]/g, '').slice(0, 24);
  if (sample.startsWith('/9j/')) return 'image/jpeg'; // FF D8 FF
  if (sample.startsWith('iVBORw0KGgo')) return 'image/png'; // 89 50 4E 47 0D 0A 1A 0A
  if (sample.startsWith('UklGR') && sample.slice(12, 16) === 'RUJQ') return 'image/webp'; // RIFF....WEBP
  return null;
}

/**
 * Prepares an analysis-ready JPEG base64 payload without modifying the original scan image.
 * - Rejects obviously unsupported file formats.
 * - Resizes large images so the longest edge stays <= 1536px while preserving aspect ratio.
 * - Compresses to target < 1.5 MB; performs a secondary pass at 1024px if still too large.
 */
async function prepareImageBase64(uri: string): Promise<{ base64: string; mimeType: 'image/jpeg' | 'image/png' | 'image/webp' }> {
  if (UNSUPPORTED_EXT_REGEX.test(uri)) {
    throw new ApiError(
      'VALIDATION_ERROR',
      'This file format is not supported. Please choose a JPEG, PNG, or WebP food photo.'
    );
  }

  const dims = await probeImageDimensions(uri);

  const renderCompressed = async (maxEdge: number, compress: number) => {
    const ctx = ImageManipulator.manipulate(uri);
    if (dims) {
      const longest = Math.max(dims.width, dims.height);
      if (longest > maxEdge) {
        if (dims.width >= dims.height) {
          ctx.resize({ width: maxEdge });
        } else {
          ctx.resize({ height: maxEdge });
        }
      }
    } else {
      ctx.resize({ width: maxEdge });
    }
    const rendered = await ctx.renderAsync();
    return rendered.saveAsync({
      compress,
      format: SaveFormat.JPEG,
      base64: true,
    });
  };

  try {
    let saved = await renderCompressed(MAX_LONGEST_EDGE, 0.8);
    if (saved.base64 && saved.base64.length > TARGET_MAX_BASE64_LENGTH) {
      saved = await renderCompressed(FALLBACK_LONGEST_EDGE, 0.68);
    }
    if (saved.base64) {
      if (saved.base64.length > HARD_MAX_BASE64_LENGTH) {
        throw new ApiError(
          'VALIDATION_ERROR',
          'This photo is still too large after compression. Please select a smaller image.'
        );
      }
      return { base64: saved.base64, mimeType: 'image/jpeg' };
    }
  } catch (err) {
    if (err instanceof ApiError) throw err;
  }

  // Fallback: read directly using SDK 58 File API
  const file = new File(uri);
  if (!file.exists) {
    throw new ApiError(
      'VALIDATION_ERROR',
      'The selected photo could not be read. Please choose another image.'
    );
  }
  const base64 = await file.base64();
  if (!base64 || base64.length < 100) {
    throw new ApiError('VALIDATION_ERROR', 'Could not read or encode this image file.');
  }
  if (base64.length > HARD_MAX_BASE64_LENGTH) {
    throw new ApiError(
      'VALIDATION_ERROR',
      'This image file exceeds the 5 MB upload limit. Please select a smaller photo.'
    );
  }
  const detectedMime = detectImageMimeFromBase64(base64);
  if (!detectedMime) {
    throw new ApiError(
      'VALIDATION_ERROR',
      'Unsupported or corrupted image bytes. Please choose a valid JPEG, PNG, or WebP photo.'
    );
  }
  return { base64, mimeType: detectedMime };
}

export async function analyzeFoodPhoto(params: {
  imageUri: string;
  language: LanguageCode;
}): Promise<FoodRecognitionResult> {
  if (!params.imageUri) {
    throw new ApiError('VALIDATION_ERROR', 'No image was provided for analysis.');
  }

  const { base64, mimeType } = await prepareImageBase64(params.imageUri);

  const response = await apiRequest<{
    status?: RecognitionStatus;
    isFood?: boolean;
    imageQuality?: 'clear' | 'unclear' | 'dark' | 'blurry';
    dishName?: string;
    description?: string;
    category?: string;
    visibleIngredients?: string[];
    alternatives?: { dishName: string; reason: string }[];
    alternativeNames?: string[];
    confidenceLabel?: string;
    needsConfirmation?: boolean;
    uncertaintyNote?: string;
  }>('/api/food/recognize', {
    method: 'POST',
    timeoutMs: AppConfig.aiTimeoutMs,
    body: {
      imageBase64: base64,
      mimeType,
      language: params.language,
    },
  });

  if (typeof response.isFood !== 'boolean' && !response.status) {
    throw new ApiError(
      'INVALID_RESPONSE',
      'AI recognition returned an unexpected format. Please try again.'
    );
  }

  const dishName = (response.dishName || '').trim();
  const imageQuality = response.imageQuality || 'clear';
  const status: RecognitionStatus =
    response.status === 'identified' ||
    response.status === 'non_food' ||
    response.status === 'unclear' ||
    response.status === 'unsupported'
      ? response.status
      : response.isFood === false
      ? 'non_food'
      : !dishName && imageQuality !== 'clear'
      ? 'unclear'
      : dishName
      ? 'identified'
      : 'unclear';

  return {
    status,
    isFood: status !== 'non_food' && response.isFood !== false,
    imageQuality,
    dishName,
    description: (response.description || '').trim(),
    category: (response.category || 'Filipino Ulam').trim(),
    visibleIngredients: Array.isArray(response.visibleIngredients)
      ? response.visibleIngredients.filter((s): s is string => typeof s === 'string' && s.trim().length > 0)
      : [],
    alternatives: Array.isArray(response.alternatives)
      ? response.alternatives.filter(
          (a) => a && typeof a.dishName === 'string' && a.dishName.trim().length > 0
        )
      : [],
    alternativeNames: Array.isArray(response.alternativeNames)
      ? response.alternativeNames.filter((s): s is string => typeof s === 'string' && s.trim().length > 0)
      : [],
    confidenceLabel: (response.confidenceLabel || 'Possible match').trim(),
    needsConfirmation: response.needsConfirmation ?? true,
    uncertaintyNote: (response.uncertaintyNote || '').trim(),
    source: 'ai',
    confirmed: false,
    imageUri: params.imageUri,
  };
}
