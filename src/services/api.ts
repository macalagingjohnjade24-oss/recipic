import { AppConfig } from '@/constants/config';

export type ApiErrorCode =
  | 'NETWORK_UNAVAILABLE'
  | 'TIMEOUT'
  | 'BACKEND_UNAVAILABLE'
  | 'INVALID_RESPONSE'
  | 'VALIDATION_ERROR'
  | 'AI_NOT_CONFIGURED'
  | 'YOUTUBE_NOT_CONFIGURED'
  | 'YOUTUBE_QUOTA_EXCEEDED'
  | 'YOUTUBE_UPSTREAM_ERROR'
  | 'RATE_LIMITED'
  | 'AI_UPSTREAM_ERROR'
  | 'SERVER_ERROR';

export class ApiError extends Error {
  code: ApiErrorCode;
  status?: number;

  constructor(code: ApiErrorCode, message: string, status?: number) {
    super(message);
    this.name = 'ApiError';
    this.code = code;
    this.status = status;
  }
}

export async function apiRequest<T>(
  path: string,
  options: {
    method?: 'GET' | 'POST';
    body?: unknown;
    timeoutMs?: number;
  } = {}
): Promise<T> {
  const { method = 'GET', body, timeoutMs = AppConfig.requestTimeoutMs } = options;
  const controller = new AbortController();
  const timer = setTimeout(() => controller.abort(), timeoutMs);
  const url = `${AppConfig.apiBaseUrl}${path}`;

  try {
    const response = await fetch(url, {
      method,
      headers: {
        'Content-Type': 'application/json',
        Accept: 'application/json',
      },
      body: body !== undefined ? JSON.stringify(body) : undefined,
      signal: controller.signal,
    });

    const text = await response.text();
    let parsed: Record<string, unknown> | null = null;
    if (text) {
      try {
        parsed = JSON.parse(text) as Record<string, unknown>;
      } catch {
        parsed = null;
      }
    }

    if (!response.ok) {
      const serverMsg =
        (parsed && typeof parsed.error === 'string' && parsed.error) ||
        (parsed && typeof parsed.message === 'string' && parsed.message) ||
        `Request failed (${response.status})`;
      const serverCode =
        parsed && typeof parsed.code === 'string' ? (parsed.code as ApiErrorCode) : undefined;

      if (serverCode === 'AI_NOT_CONFIGURED' || serverCode === 'YOUTUBE_NOT_CONFIGURED') {
        throw new ApiError(serverCode, serverMsg, response.status);
      }
      if (
        response.status === 429 ||
        serverCode === 'RATE_LIMITED' ||
        serverCode === 'YOUTUBE_QUOTA_EXCEEDED'
      ) {
        throw new ApiError(
          serverCode === 'YOUTUBE_QUOTA_EXCEEDED' ? 'YOUTUBE_QUOTA_EXCEEDED' : 'RATE_LIMITED',
          serverMsg,
          response.status
        );
      }
      if (response.status === 504 || serverCode === 'TIMEOUT') {
        throw new ApiError('TIMEOUT', serverMsg, response.status);
      }
      if (response.status >= 400 && response.status < 500) {
        throw new ApiError(serverCode || 'VALIDATION_ERROR', serverMsg, response.status);
      }
      throw new ApiError(serverCode || 'SERVER_ERROR', serverMsg, response.status);
    }

    if (!parsed) {
      throw new ApiError('INVALID_RESPONSE', 'The server returned an unexpected response.');
    }

    return parsed as T;
  } catch (err) {
    if (err instanceof ApiError) throw err;
    if (err instanceof Error && err.name === 'AbortError') {
      throw new ApiError(
        'TIMEOUT',
        'The AI request timed out. Please check your connection and try again.'
      );
    }
    throw new ApiError(
      'NETWORK_UNAVAILABLE',
      `Unable to reach the Recipic backend at ${AppConfig.apiBaseUrl}. Check that the server is running and your phone is on the same Wi-Fi network.`
    );
  } finally {
    clearTimeout(timer);
  }
}

export async function checkBackendHealth(): Promise<{
  ok: boolean;
  geminiConfigured: boolean;
  youtubeConfigured: boolean;
}> {
  return apiRequest('/api/health', { timeoutMs: 8000 });
}
