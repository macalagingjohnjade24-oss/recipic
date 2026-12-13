import { Router } from 'express';
import {
  getCachedImage,
  getHealth,
  getRecipeImage,
  getVideos,
  postChat,
  postGenerateRecipe,
  postRecognizeFood,
  postReportAiContent,
} from '../controllers/apiController';
import {
  createConcurrencyLimiter,
  createDailyBudgetGuard,
  createRateLimiter,
} from '../middleware/rateLimit';

export const apiRouter = Router();

const maxConcurrentAi = Number(process.env.MAX_CONCURRENT_AI_REQUESTS || 6);
const dailyAiRequestLimit = Number(process.env.DAILY_AI_REQUEST_LIMIT || 1500);

const globalApiRateLimiter = createRateLimiter({
  windowMs: 60_000,
  maxRequests: 120,
  errorMessage: 'Too many requests from this network. Please slow down and try again shortly.',
});

const aiConcurrencyLimiter = createConcurrencyLimiter({
  maxConcurrent: Number.isFinite(maxConcurrentAi) && maxConcurrentAi > 0 ? maxConcurrentAi : 6,
});

const aiDailyBudgetGuard = createDailyBudgetGuard({
  maxDailyRequests:
    Number.isFinite(dailyAiRequestLimit) && dailyAiRequestLimit >= 0 ? dailyAiRequestLimit : 1500,
});

const foodRecognizeRateLimiter = createRateLimiter({
  windowMs: 60_000,
  maxRequests: 10,
  errorMessage: 'Too many food scans in a short time. Please wait a moment and try again.',
});

const recipeGenerateRateLimiter = createRateLimiter({
  windowMs: 60_000,
  maxRequests: 12,
  errorMessage: 'Too many recipe generation requests in a short time. Please wait a moment.',
});

const chatRateLimiter = createRateLimiter({
  windowMs: 60_000,
  maxRequests: 20,
  errorMessage: 'Too many chat messages in a short time. Please wait a moment and try again.',
});

const reportRateLimiter = createRateLimiter({
  windowMs: 60_000,
  maxRequests: 10,
  errorMessage: 'Too many reports submitted in a short time. Please wait a moment.',
});

const videoSearchRateLimiter = createRateLimiter({
  windowMs: 60_000,
  maxRequests: 25,
  errorMessage: 'Too many video searches in a short time. Please wait a moment and try again.',
});

const imageSearchRateLimiter = createRateLimiter({
  windowMs: 60_000,
  maxRequests: 30,
  errorMessage: 'Too many image searches in a short time. Please wait a moment and try again.',
});

// Keep /health lightweight and unthrottled for cloud platform liveness probes
apiRouter.get('/health', getHealth);

apiRouter.post(
  '/food/recognize',
  globalApiRateLimiter,
  foodRecognizeRateLimiter,
  aiDailyBudgetGuard,
  aiConcurrencyLimiter,
  postRecognizeFood
);
apiRouter.post(
  '/recipe/generate',
  globalApiRateLimiter,
  recipeGenerateRateLimiter,
  aiDailyBudgetGuard,
  aiConcurrencyLimiter,
  postGenerateRecipe
);
apiRouter.post(
  '/chat',
  globalApiRateLimiter,
  chatRateLimiter,
  aiDailyBudgetGuard,
  aiConcurrencyLimiter,
  postChat
);
apiRouter.post(
  '/reports/ai-content',
  globalApiRateLimiter,
  reportRateLimiter,
  postReportAiContent
);
apiRouter.get('/videos/search', globalApiRateLimiter, videoSearchRateLimiter, getVideos);
apiRouter.get('/videos', globalApiRateLimiter, videoSearchRateLimiter, getVideos);
apiRouter.get('/images/recipe', globalApiRateLimiter, imageSearchRateLimiter, getRecipeImage);
apiRouter.get('/images/cache/:filename', globalApiRateLimiter, getCachedImage);
