import { Request, Response, NextFunction } from 'express';
import { z } from 'zod';
import {
  chatWithGemini,
  generateRecipeWithGemini,
  isGeminiConfigured,
  recognizeFoodWithGemini,
  ServiceError,
} from '../services/geminiService';
import { isYouTubeConfigured, searchYouTubeTutorials } from '../services/youtubeService';
import {
  isPixabayConfigured,
  resolveCachedImageFile,
  searchRecipeImage,
} from '../services/imageSearchService';
import { aiContentReportSchema, saveAiContentReport } from '../services/reportService';

const BASE64_REGEX = /^[A-Za-z0-9+/=\r\n]+$/;
const MAX_DECODED_IMAGE_BYTES = 5 * 1024 * 1024; // 5 MB max decoded image payload

const recognizeSchema = z.object({
  imageBase64: z
    .string()
    .min(100, 'Image payload is too small or invalid.')
    .max(7_500_000, 'Image file exceeds maximum allowed size (5 MB).')
    .refine((val) => BASE64_REGEX.test(val), 'Invalid base64 image encoding.'),
  mimeType: z.enum(['image/jpeg', 'image/png', 'image/webp'], {
    errorMap: () => ({ message: 'Unsupported image format. Please use JPEG, PNG, or WebP.' }),
  }),
  language: z.enum(['en', 'tl', 'ceb']).default('en'),
});

const generateRecipeSchema = z.object({
  dishName: z.string().trim().min(1, 'Dish name is required.').max(120),
  recognitionDescription: z.string().trim().max(600).optional(),
  servings: z.number().int().min(1).max(20).default(4),
  cookingExperience: z.enum(['Beginner', 'Intermediate', 'Experienced']).default('Beginner'),
  dietaryPreferences: z.array(z.string()).default([]),
  allergies: z.array(z.string()).default([]),
  language: z.enum(['en', 'tl', 'ceb']).default('en'),
  visibleIngredients: z.array(z.string()).default([]),
});

const chatSchema = z.object({
  message: z.string().trim().min(1, 'Message cannot be empty.').max(2000),
  history: z
    .array(
      z.object({
        role: z.enum(['user', 'assistant']),
        content: z.string().trim().min(1).max(4000),
      })
    )
    .max(20)
    .default([]),
  context: z
    .object({
      nickname: z.string().trim().max(60).optional(),
      cookingExperience: z.string().max(40).optional(),
      dietaryPreferences: z.array(z.string().max(60)).max(12).optional(),
      allergies: z.array(z.string().max(60)).max(15).optional(),
      language: z.enum(['en', 'tl', 'ceb']).optional(),
      defaultServings: z.number().int().min(1).max(20).optional(),
      currentRecipe: z
        .object({
          dishName: z.string().max(120),
          servings: z.number().int().min(1).max(20),
          category: z.string().max(60).optional(),
          ingredients: z.array(z.string().max(100)).max(40),
        })
        .nullable()
        .optional(),
    })
    .default({}),
});

export function getHealth(_req: Request, res: Response): void {
  res.json({
    ok: true,
    service: 'recipic-backend',
    geminiConfigured: isGeminiConfigured(),
    youtubeConfigured: isYouTubeConfigured(),
    pixabayConfigured: isPixabayConfigured(),
    wikimediaFallbackAvailable: true,
    aiReportingEnabled: true,
    uptimeSeconds: Math.floor(process.uptime()),
    timestamp: new Date().toISOString(),
  });
}

export async function postRecognizeFood(
  req: Request,
  res: Response,
  next: NextFunction
): Promise<void> {
  try {
    const parsed = recognizeSchema.safeParse(req.body);
    if (!parsed.success) {
      throw new ServiceError(
        400,
        'VALIDATION_ERROR',
        parsed.error.issues[0]?.message || 'Invalid image request.'
      );
    }
    const decodedBytes = Buffer.byteLength(parsed.data.imageBase64, 'base64');
    if (decodedBytes < 128 || decodedBytes > MAX_DECODED_IMAGE_BYTES) {
      throw new ServiceError(
        400,
        'VALIDATION_ERROR',
        decodedBytes > MAX_DECODED_IMAGE_BYTES
          ? 'Image exceeds the 5 MB limit. Please select a smaller photo.'
          : 'Image payload is invalid or corrupted.'
      );
    }
    const result = await recognizeFoodWithGemini(parsed.data);
    res.json(result);
  } catch (err) {
    next(err);
  }
}

export async function postGenerateRecipe(
  req: Request,
  res: Response,
  next: NextFunction
): Promise<void> {
  try {
    const parsed = generateRecipeSchema.safeParse(req.body);
    if (!parsed.success) {
      throw new ServiceError(
        400,
        'VALIDATION_ERROR',
        parsed.error.issues[0]?.message || 'Invalid recipe request.'
      );
    }
    const recipe = await generateRecipeWithGemini(parsed.data);
    res.json({ recipe });
  } catch (err) {
    next(err);
  }
}

export async function postChat(
  req: Request,
  res: Response,
  next: NextFunction
): Promise<void> {
  try {
    const parsed = chatSchema.safeParse(req.body);
    if (!parsed.success) {
      throw new ServiceError(
        400,
        'VALIDATION_ERROR',
        parsed.error.issues[0]?.message || 'Invalid chat message.'
      );
    }
    const data = await chatWithGemini(parsed.data);
    res.json(data);
  } catch (err) {
    next(err);
  }
}

const videoSearchQuerySchema = z
  .object({
    q: z.string().trim().max(120, 'Search query must be 120 characters or fewer.').optional(),
    dish: z.string().trim().max(120, 'Dish name must be 120 characters or fewer.').optional(),
    maxResults: z
      .union([z.string(), z.number()])
      .optional()
      .transform((val) => {
        if (val === undefined || val === '') return 6;
        const num = Number(val);
        return num;
      })
      .refine((n) => Number.isInteger(n) && n >= 1 && n <= 10, {
        message: 'maxResults must be an integer between 1 and 10.',
      }),
    language: z.enum(['en', 'tl', 'ceb']).default('en'),
  })
  .strict();

export async function getVideos(
  req: Request,
  res: Response,
  next: NextFunction
): Promise<void> {
  try {
    const parsed = videoSearchQuerySchema.safeParse(req.query);
    if (!parsed.success) {
      throw new ServiceError(
        400,
        'VALIDATION_ERROR',
        parsed.error.issues[0]?.message || 'Invalid video search parameters.'
      );
    }

    const q = parsed.data.q || '';
    const dish = parsed.data.dish || '';
    const effectiveInput = (q || dish).trim();
    if (!effectiveInput) {
      throw new ServiceError(
        400,
        'VALIDATION_ERROR',
        'Please provide a non-empty dish name or search query ("q" or "dish").'
      );
    }

    const payload = await searchYouTubeTutorials({
      query: effectiveInput,
      dish: dish || undefined,
      maxResults: parsed.data.maxResults,
      language: parsed.data.language,
    });
    res.json(payload);
  } catch (err) {
    next(err);
  }
}

const recipeImageQuerySchema = z
  .object({
    dish: z
      .string()
      .trim()
      .min(2, 'Dish name must be at least 2 characters.')
      .max(120, 'Dish name must be 120 characters or fewer.'),
    ingredients: z.string().trim().max(400).optional(),
    category: z.string().trim().max(60).optional(),
    language: z.enum(['en', 'tl', 'ceb']).default('en'),
  })
  .strict();

export async function getRecipeImage(
  req: Request,
  res: Response,
  next: NextFunction
): Promise<void> {
  try {
    const parsed = recipeImageQuerySchema.safeParse(req.query);
    if (!parsed.success) {
      throw new ServiceError(
        400,
        'VALIDATION_ERROR',
        parsed.error.issues[0]?.message || 'Invalid recipe image search parameters.'
      );
    }

    const ingredients = parsed.data.ingredients
      ? parsed.data.ingredients
          .split(',')
          .map((s) => s.trim())
          .filter(Boolean)
          .slice(0, 10)
      : undefined;

    const host = req.get('host') || `127.0.0.1:${process.env.PORT || 4000}`;
    const protocol = req.protocol === 'https' ? 'https' : 'http';
    const publicBaseUrl = `${protocol}://${host}`;

    const payload = await searchRecipeImage(
      {
        dishName: parsed.data.dish,
        ingredients,
        category: parsed.data.category,
        language: parsed.data.language,
      },
      publicBaseUrl
    );
    res.json(payload);
  } catch (err) {
    next(err);
  }
}

export function getCachedImage(req: Request, res: Response, next: NextFunction): void {
  try {
    const filename = typeof req.params.filename === 'string' ? req.params.filename : '';
    const resolved = resolveCachedImageFile(filename);
    if (!resolved) {
      res.status(404).json({ code: 'NOT_FOUND', error: 'Cached image not found.' });
      return;
    }
    res.setHeader('Content-Type', resolved.mimeType);
    res.setHeader('Cache-Control', 'public, max-age=86400');
    res.sendFile(resolved.filePath);
  } catch (err) {
    next(err);
  }
}

export async function postReportAiContent(
  req: Request,
  res: Response,
  next: NextFunction
): Promise<void> {
  try {
    const parsed = aiContentReportSchema.safeParse(req.body);
    if (!parsed.success) {
      throw new ServiceError(
        400,
        'VALIDATION_ERROR',
        parsed.error.issues[0]?.message || 'Invalid AI content report.'
      );
    }
    const receipt = await saveAiContentReport(parsed.data);
    res.status(201).json(receipt);
  } catch (err) {
    next(err);
  }
}
