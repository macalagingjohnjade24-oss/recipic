import { z } from 'zod';
import { ServiceError } from './geminiService';

export interface YouTubeVideoResult {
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

export interface VideoSearchPayload {
  query: string;
  dish?: string;
  searchUrl: string;
  apiConfigured: boolean;
  cached: boolean;
  videos: YouTubeVideoResult[];
}

interface CacheEntry {
  expiresAt: number;
  payload: VideoSearchPayload;
}

const YOUTUBE_REQUEST_TIMEOUT_MS = 12_000;
const MAX_CACHE_ENTRIES = 200;
const videoSearchCache = new Map<string, CacheEntry>();

const youtubeSearchResponseSchema = z.object({
  items: z
    .array(
      z.object({
        id: z
          .object({
            videoId: z.string().min(1).optional(),
          })
          .optional(),
        snippet: z
          .object({
            title: z.string().optional(),
            description: z.string().optional(),
            channelTitle: z.string().optional(),
            publishedAt: z.string().optional(),
            thumbnails: z
              .object({
                high: z.object({ url: z.string().url() }).optional(),
                medium: z.object({ url: z.string().url() }).optional(),
                default: z.object({ url: z.string().url() }).optional(),
              })
              .optional(),
          })
          .optional(),
      })
    )
    .default([]),
});

const youtubeVideoDetailsSchema = z.object({
  items: z
    .array(
      z.object({
        id: z.string().min(1),
        contentDetails: z
          .object({
            duration: z.string().optional(),
            contentRating: z
              .object({
                ytRating: z.string().optional(),
              })
              .optional(),
          })
          .optional(),
        status: z
          .object({
            embeddable: z.boolean().optional(),
            privacyStatus: z.string().optional(),
          })
          .optional(),
      })
    )
    .default([]),
});

function getCacheTtlMs(): number {
  const parsed = Number(process.env.YOUTUBE_CACHE_TTL_MS);
  if (Number.isFinite(parsed) && parsed >= 10_000 && parsed <= 24 * 60 * 60 * 1000) {
    return parsed;
  }
  return 10 * 60 * 1000; // 10 minutes default
}

export function clearYouTubeCache(): void {
  videoSearchCache.clear();
}

export function decodeHtmlEntities(input: string): string {
  return input
    .replace(/&amp;/g, '&')
    .replace(/&quot;/g, '"')
    .replace(/&#39;/g, "'")
    .replace(/&apos;/g, "'")
    .replace(/&lt;/g, '<')
    .replace(/&gt;/g, '>')
    .replace(/&#(\d+);/g, (_match, dec: string) => {
      const code = Number(dec);
      return Number.isFinite(code) ? String.fromCharCode(code) : '';
    });
}

export function parseIsoDuration(iso?: string): string | undefined {
  if (!iso) return undefined;
  const match = iso.match(/^PT(?:(\d+)H)?(?:(\d+)M)?(?:(\d+)S)?$/);
  if (!match) return undefined;
  const h = Number(match[1] || 0);
  const m = Number(match[2] || 0);
  const s = Number(match[3] || 0);
  if (h === 0 && m === 0 && s === 0) return undefined;
  if (h > 0) return `${h}:${String(m).padStart(2, '0')}:${String(s).padStart(2, '0')}`;
  return `${m}:${String(s).padStart(2, '0')}`;
}

export function isYouTubeConfigured(): boolean {
  const key = (process.env.YOUTUBE_API_KEY || '').trim();
  return key.length > 10 && key !== 'your_youtube_api_key_here';
}

/**
 * Builds a clean, relevant cooking-video search query without adding redundant keywords
 * or artificially restricting results to one country/cuisine.
 */
export function buildCookingVideoQuery(rawInput: string): string {
  const clean = rawInput.replace(/\s+/g, ' ').trim();
  if (/\b(recipe|tutorial|how to|cooking|lutuin|luto)\b/i.test(clean)) {
    return clean;
  }
  return `${clean} cooking tutorial recipe`;
}

async function fetchWithTimeout(url: string, timeoutMs: number): Promise<Response> {
  const controller = new AbortController();
  const timer = setTimeout(() => controller.abort(), timeoutMs);
  try {
    return await fetch(url, { signal: controller.signal });
  } catch (err) {
    if (err instanceof Error && err.name === 'AbortError') {
      throw new ServiceError(
        504,
        'TIMEOUT',
        'YouTube took too long to respond. Please try again.'
      );
    }
    throw new ServiceError(
      502,
      'YOUTUBE_UPSTREAM_ERROR',
      'Unable to reach YouTube right now. Check your connection and try again.'
    );
  } finally {
    clearTimeout(timer);
  }
}

async function mapYouTubeErrorResponse(res: Response): Promise<never> {
  let reason = '';
  let message = '';
  try {
    const body = (await res.json()) as {
      error?: {
        message?: string;
        errors?: Array<{ reason?: string; message?: string }>;
      };
    };
    reason = body.error?.errors?.[0]?.reason || '';
    message = body.error?.message || '';
  } catch {
    // Ignore non-JSON error body
  }

  const lower = `${reason} ${message}`.toLowerCase();
  if (
    res.status === 429 ||
    lower.includes('quotaexceeded') ||
    lower.includes('dailylimitexceeded') ||
    lower.includes('ratelimitexceeded') ||
    lower.includes('quota')
  ) {
    throw new ServiceError(
      429,
      'YOUTUBE_QUOTA_EXCEEDED',
      'YouTube search quota is temporarily exceeded. You can still search YouTube directly.'
    );
  }

  if (
    res.status === 401 ||
    lower.includes('keyinvalid') ||
    lower.includes('accessnotconfigured') ||
    lower.includes('api key')
  ) {
    throw new ServiceError(
      503,
      'YOUTUBE_NOT_CONFIGURED',
      'YouTube video search is not configured properly on the server.'
    );
  }

  throw new ServiceError(
    502,
    'YOUTUBE_UPSTREAM_ERROR',
    'Could not load cooking videos from YouTube right now. Please try again.'
  );
}

export async function searchYouTubeTutorials(params: {
  query: string;
  dish?: string;
  maxResults?: number;
  language?: 'en' | 'tl' | 'ceb';
}): Promise<VideoSearchPayload> {
  const baseTerm = params.query.replace(/\s+/g, ' ').trim();
  const maxResults = Math.max(1, Math.min(10, Math.round(params.maxResults ?? 6)));
  const language = params.language || 'en';
  const effectiveQuery = buildCookingVideoQuery(baseTerm);
  const searchUrl = `https://www.youtube.com/results?search_query=${encodeURIComponent(effectiveQuery)}`;

  if (!isYouTubeConfigured()) {
    throw new ServiceError(
      503,
      'YOUTUBE_NOT_CONFIGURED',
      'YouTube video search is not configured on the server yet.'
    );
  }

  const cacheKey = `${effectiveQuery.toLowerCase()}::${maxResults}::${language}`;
  const now = Date.now();
  const cachedEntry = videoSearchCache.get(cacheKey);
  if (cachedEntry && cachedEntry.expiresAt > now) {
    return {
      ...cachedEntry.payload,
      cached: true,
    };
  }

  const apiKey = (process.env.YOUTUBE_API_KEY || '').trim();
  const searchEndpoint = new URL('https://www.googleapis.com/youtube/v3/search');
  searchEndpoint.searchParams.set('part', 'snippet');
  searchEndpoint.searchParams.set('type', 'video');
  searchEndpoint.searchParams.set('maxResults', String(maxResults));
  searchEndpoint.searchParams.set('safeSearch', 'strict');
  searchEndpoint.searchParams.set('videoEmbeddable', 'true');
  searchEndpoint.searchParams.set('q', effectiveQuery);
  if (language === 'tl') {
    searchEndpoint.searchParams.set('relevanceLanguage', 'tl');
  }
  searchEndpoint.searchParams.set('key', apiKey);

  const searchRes = await fetchWithTimeout(searchEndpoint.toString(), YOUTUBE_REQUEST_TIMEOUT_MS);
  if (!searchRes.ok) {
    await mapYouTubeErrorResponse(searchRes);
  }

  let rawSearchJson: unknown;
  try {
    rawSearchJson = await searchRes.json();
  } catch {
    throw new ServiceError(502, 'INVALID_RESPONSE', 'YouTube returned an invalid JSON response.');
  }

  const parsedSearch = youtubeSearchResponseSchema.safeParse(rawSearchJson);
  if (!parsedSearch.success) {
    throw new ServiceError(
      502,
      'INVALID_RESPONSE',
      'YouTube returned an unexpected search response format.'
    );
  }

  const items = parsedSearch.data.items;
  const videoIds = items
    .map((item) => item.id?.videoId)
    .filter((id): id is string => typeof id === 'string' && id.length > 0);

  // Batch fetch real durations + embeddable/age-restriction status via official videos.list (single 1-unit call)
  const durations = new Map<string, string>();
  const embeddableFlags = new Map<string, boolean>();
  const ageRestrictedFlags = new Map<string, boolean>();
  if (videoIds.length > 0) {
    try {
      const detailsUrl = new URL('https://www.googleapis.com/youtube/v3/videos');
      detailsUrl.searchParams.set('part', 'contentDetails,status');
      detailsUrl.searchParams.set('id', videoIds.join(','));
      detailsUrl.searchParams.set('key', apiKey);
      const detRes = await fetchWithTimeout(detailsUrl.toString(), YOUTUBE_REQUEST_TIMEOUT_MS);
      if (detRes.ok) {
        const detJson = await detRes.json();
        const parsedDetails = youtubeVideoDetailsSchema.safeParse(detJson);
        if (parsedDetails.success) {
          for (const v of parsedDetails.data.items) {
            const parsedDuration = parseIsoDuration(v.contentDetails?.duration);
            if (parsedDuration) durations.set(v.id, parsedDuration);
            if (typeof v.status?.embeddable === 'boolean') {
              embeddableFlags.set(v.id, v.status.embeddable);
            }
            if (v.contentDetails?.contentRating?.ytRating === 'ytAgeRestricted') {
              ageRestrictedFlags.set(v.id, true);
            }
          }
        }
      }
    } catch {
      // Optional enrichment: preserve base verified search snippets if duration/status call fails
    }
  }

  const videos: YouTubeVideoResult[] = [];
  for (const item of items) {
    const videoId = item.id?.videoId?.trim();
    const rawTitle = item.snippet?.title?.trim();
    const rawChannel = item.snippet?.channelTitle?.trim();
    // Never fabricate titles, channel names, thumbnails, or IDs
    if (!videoId || !rawTitle || !rawChannel) continue;

    const thumbnailUrl =
      item.snippet?.thumbnails?.high?.url ||
      item.snippet?.thumbnails?.medium?.url ||
      item.snippet?.thumbnails?.default?.url;
    const description = item.snippet?.description?.trim();
    const publishedAt = item.snippet?.publishedAt?.trim();
    const duration = durations.get(videoId);
    const embeddable = embeddableFlags.get(videoId);
    const ageRestricted = ageRestrictedFlags.get(videoId);

    videos.push({
      videoId,
      title: decodeHtmlEntities(rawTitle),
      channelName: decodeHtmlEntities(rawChannel),
      ...(description ? { description: decodeHtmlEntities(description) } : {}),
      ...(thumbnailUrl ? { thumbnailUrl } : {}),
      ...(duration ? { duration } : {}),
      ...(publishedAt ? { publishedAt } : {}),
      ...(typeof embeddable === 'boolean' ? { embeddable } : {}),
      ...(ageRestricted ? { ageRestricted: true } : {}),
      url: `https://www.youtube.com/watch?v=${videoId}`,
    });
  }

  const payload: VideoSearchPayload = {
    query: effectiveQuery,
    ...(params.dish ? { dish: params.dish } : {}),
    searchUrl,
    apiConfigured: true,
    cached: false,
    videos,
  };

  // Bounded TTL cache write
  if (videoSearchCache.size >= MAX_CACHE_ENTRIES) {
    const oldestKey = videoSearchCache.keys().next().value;
    if (oldestKey) videoSearchCache.delete(oldestKey);
  }
  videoSearchCache.set(cacheKey, {
    expiresAt: now + getCacheTtlMs(),
    payload,
  });

  return payload;
}
