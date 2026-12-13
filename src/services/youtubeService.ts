import * as Linking from 'expo-linking';
import { apiRequest, ApiError } from '@/services/api';
import { LanguageCode, YouTubeVideoItem } from '@/types';

export interface VideoSearchResponse {
  query: string;
  dish?: string;
  searchUrl: string;
  apiConfigured: boolean;
  cached: boolean;
  videos: YouTubeVideoItem[];
}

export type YouTubeEmbedErrorKind =
  | 'invalid_id'
  | 'embed_disabled'
  | 'unavailable'
  | 'age_restricted'
  | 'network'
  | 'playback_error';

export const YOUTUBE_EMBED_ORIGIN = 'https://com.recipic.app';
const YOUTUBE_VIDEO_ID_REGEX = /^[a-zA-Z0-9_-]{11}$/;

const sessionVideoCache = new Map<string, VideoSearchResponse>();

function normalizeCacheKey(term: string, language: LanguageCode): string {
  return `${term.replace(/\s+/g, ' ').trim().toLowerCase()}::${language}`;
}

export function isValidYouTubeVideoId(videoId: string): boolean {
  return YOUTUBE_VIDEO_ID_REGEX.test(videoId.trim());
}

export function buildYouTubeWatchUrl(videoId: string): string {
  return `https://www.youtube.com/watch?v=${encodeURIComponent(videoId.trim())}`;
}

/**
 * Builds the official YouTube embedded player URL for a validated video ID.
 * Explicitly disables autoplay (autoplay=0) and preserves native playback controls (controls=1).
 */
export function buildYouTubeEmbedUrl(videoId: string): string {
  const cleanId = videoId.trim();
  const params = new URLSearchParams({
    enablejsapi: '1',
    autoplay: '0',
    controls: '1',
    rel: '0',
    playsinline: '1',
    fs: '1',
    modestbranding: '1',
    origin: YOUTUBE_EMBED_ORIGIN,
  });
  return `https://www.youtube.com/embed/${encodeURIComponent(cleanId)}?${params.toString()}`;
}

/**
 * Wraps the official https://www.youtube.com/embed/VIDEO_ID iframe in a responsive HTML shell
 * with a strict-origin-when-cross-origin referrer policy (required by YouTube on Android WebView
 * to prevent Error 153) and attaches YouTube's official IFrame Player API listener to surface
 * real embed error codes (2, 5, 100, 101, 150, 153) to React Native without autoplaying.
 */
export function buildYouTubeEmbedHtml(videoId: string, backgroundColor = '#000000'): string {
  const cleanId = videoId.trim();
  const embedUrl = buildYouTubeEmbedUrl(cleanId);
  const safeBg = /^#[0-9a-fA-F]{3,8}$/.test(backgroundColor) ? backgroundColor : '#000000';
  return `<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="utf-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no" />
  <meta name="referrer" content="strict-origin-when-cross-origin" />
  <style>
    * { box-sizing: border-box; margin: 0; padding: 0; }
    html, body {
      width: 100%;
      height: 100%;
      overflow: hidden;
      background: ${safeBg};
    }
    iframe {
      position: fixed;
      top: 0;
      left: 0;
      width: 100%;
      height: 100%;
      border: 0;
      display: block;
    }
  </style>
</head>
<body>
  <iframe
    id="yt-player"
    src="${embedUrl}"
    title="YouTube cooking video player"
    referrerpolicy="strict-origin-when-cross-origin"
    allow="encrypted-media; fullscreen; picture-in-picture"
    allowfullscreen
  ></iframe>
  <script>
    (function () {
      function send(payload) {
        try {
          if (window.ReactNativeWebView && window.ReactNativeWebView.postMessage) {
            window.ReactNativeWebView.postMessage(JSON.stringify(payload));
          }
        } catch (e) {}
      }
      window.onYouTubeIframeAPIReady = function () {
        try {
          new YT.Player('yt-player', {
            events: {
              onReady: function () { send({ type: 'yt_ready' }); },
              onError: function (event) { send({ type: 'yt_error', code: Number(event && event.data) || 0 }); },
              onStateChange: function (event) { send({ type: 'yt_state', state: Number(event && event.data) }); }
            }
          });
        } catch (e) {
          send({ type: 'yt_api_attach_failed' });
        }
      };
      var tag = document.createElement('script');
      tag.src = 'https://www.youtube.com/iframe_api';
      tag.async = true;
      tag.onerror = function () { send({ type: 'yt_api_script_error' }); };
      var firstScript = document.getElementsByTagName('script')[0];
      if (firstScript && firstScript.parentNode) {
        firstScript.parentNode.insertBefore(tag, firstScript);
      } else {
        document.head.appendChild(tag);
      }
    })();
  </script>
</body>
</html>`;
}

export function classifyYouTubeEmbedError(code: number): YouTubeEmbedErrorKind {
  switch (code) {
    case 2:
      return 'invalid_id';
    case 100:
      return 'unavailable';
    case 101:
    case 150:
    case 153:
      return 'embed_disabled';
    case 5:
      return 'playback_error';
    default:
      return 'playback_error';
  }
}

/**
 * Restricts in-app WebView navigation to our local embed origin and official YouTube embed frames,
 * preventing clicks inside the iframe from turning the 16:9 player container into a mobile browser.
 */
export function isAllowedEmbedNavigationUrl(url: string): boolean {
  if (!url) return false;
  const trimmed = url.trim();
  if (
    trimmed === 'about:blank' ||
    trimmed.startsWith('data:') ||
    trimmed.startsWith(`${YOUTUBE_EMBED_ORIGIN}`) ||
    trimmed.startsWith('https://www.youtube.com/embed/') ||
    trimmed.startsWith('https://www.youtube-nocookie.com/embed/') ||
    trimmed.startsWith('https://www.youtube.com/iframe_api') ||
    trimmed.startsWith('https://www.youtube.com/s/player/') ||
    trimmed.startsWith('https://accounts.google.com/') ||
    trimmed.startsWith('https://www.google.com/js/')
  ) {
    return true;
  }
  return false;
}

export function buildYouTubeSearchUrl(term: string): string {
  const clean = term.replace(/\s+/g, ' ').trim() || 'cooking tutorial';
  const query = /\b(recipe|tutorial|how to|cooking)\b/i.test(clean)
    ? clean
    : `${clean} cooking tutorial recipe`;
  return `https://www.youtube.com/results?search_query=${encodeURIComponent(query)}`;
}

export function getCachedCookingVideos(
  term: string,
  language: LanguageCode = 'en'
): VideoSearchResponse | null {
  const entry = sessionVideoCache.get(normalizeCacheKey(term, language));
  return entry ? { ...entry, cached: true } : null;
}

function validateVideoItem(raw: unknown): YouTubeVideoItem | null {
  if (!raw || typeof raw !== 'object') return null;
  const obj = raw as Record<string, unknown>;
  const videoId = typeof obj.videoId === 'string' ? obj.videoId.trim() : '';
  const title = typeof obj.title === 'string' ? obj.title.trim() : '';
  const channelName = typeof obj.channelName === 'string' ? obj.channelName.trim() : '';
  if (!videoId || !title || !channelName) return null;

  const thumbnailUrl =
    typeof obj.thumbnailUrl === 'string' && /^https?:\/\//i.test(obj.thumbnailUrl)
      ? obj.thumbnailUrl
      : undefined;
  const duration =
    typeof obj.duration === 'string' && obj.duration.trim() ? obj.duration.trim() : undefined;
  const publishedAt =
    typeof obj.publishedAt === 'string' && obj.publishedAt.trim()
      ? obj.publishedAt.trim()
      : undefined;
  const description =
    typeof obj.description === 'string' && obj.description.trim()
      ? obj.description.trim()
      : undefined;
  const url =
    typeof obj.url === 'string' &&
    (obj.url.startsWith('https://www.youtube.com/watch?v=') ||
      obj.url.startsWith('https://youtu.be/'))
      ? obj.url
      : buildYouTubeWatchUrl(videoId);

  const embeddable = typeof obj.embeddable === 'boolean' ? obj.embeddable : undefined;
  const ageRestricted = typeof obj.ageRestricted === 'boolean' ? obj.ageRestricted : undefined;

  return {
    videoId,
    title,
    channelName,
    ...(description ? { description } : {}),
    ...(thumbnailUrl ? { thumbnailUrl } : {}),
    ...(duration ? { duration } : {}),
    ...(publishedAt ? { publishedAt } : {}),
    ...(typeof embeddable === 'boolean' ? { embeddable } : {}),
    ...(ageRestricted ? { ageRestricted: true } : {}),
    url,
  };
}

export async function fetchCookingVideos(params: {
  query: string;
  dish?: string;
  maxResults?: number;
  language?: LanguageCode;
}): Promise<VideoSearchResponse> {
  const cleanQuery = params.query.replace(/\s+/g, ' ').trim();
  if (!cleanQuery) {
    throw new ApiError('VALIDATION_ERROR', 'Please enter a dish name or search term.');
  }
  const language = params.language || 'en';
  const maxResults = Math.max(1, Math.min(10, Math.round(params.maxResults ?? 6)));
  const fallbackSearchUrl = buildYouTubeSearchUrl(cleanQuery);

  const searchParams = new URLSearchParams();
  searchParams.set('q', cleanQuery);
  if (params.dish?.trim()) {
    searchParams.set('dish', params.dish.trim());
  }
  searchParams.set('maxResults', String(maxResults));
  searchParams.set('language', language);

  const response = await apiRequest<Record<string, unknown>>(
    `/api/videos/search?${searchParams.toString()}`,
    { method: 'GET', timeoutMs: 15_000 }
  );

  const rawVideos = Array.isArray(response.videos) ? response.videos : [];
  const videos = rawVideos
    .map(validateVideoItem)
    .filter((v): v is YouTubeVideoItem => v !== null);

  const normalized: VideoSearchResponse = {
    query: typeof response.query === 'string' && response.query.trim() ? response.query : cleanQuery,
    dish: typeof response.dish === 'string' ? response.dish : params.dish,
    searchUrl:
      typeof response.searchUrl === 'string' &&
      response.searchUrl.startsWith('https://www.youtube.com/')
        ? response.searchUrl
        : fallbackSearchUrl,
    apiConfigured: Boolean(response.apiConfigured),
    cached: Boolean(response.cached),
    videos,
  };

  if (normalized.apiConfigured && normalized.videos.length > 0) {
    sessionVideoCache.set(normalizeCacheKey(cleanQuery, language), normalized);
  }

  return normalized;
}

export async function openYouTubeVideo(videoId: string): Promise<{ ok: boolean; error?: string }> {
  const cleanId = videoId.trim();
  if (!cleanId || !isValidYouTubeVideoId(cleanId)) {
    return { ok: false, error: 'Invalid or missing YouTube video ID.' };
  }
  const watchUrl = buildYouTubeWatchUrl(cleanId);
  return openExternalYouTubeUrl(watchUrl);
}

export async function openExternalYouTubeUrl(url: string): Promise<{ ok: boolean; error?: string }> {
  if (
    !url ||
    (!url.startsWith('https://www.youtube.com/') && !url.startsWith('https://youtu.be/'))
  ) {
    return { ok: false, error: 'Invalid YouTube link.' };
  }
  try {
    await Linking.openURL(url);
    return { ok: true };
  } catch {
    return {
      ok: false,
      error: 'Could not launch YouTube. Please check your browser or YouTube app.',
    };
  }
}
