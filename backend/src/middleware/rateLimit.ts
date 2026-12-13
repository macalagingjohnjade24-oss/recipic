import { Request, Response, NextFunction } from 'express';

interface RateEntry {
  timestamps: number[];
}

/**
 * Lightweight in-memory sliding-window per-IP rate limiter to protect external API quotas
 * without introducing heavy dependencies. Sets standard Retry-After and X-RateLimit headers.
 */
export function createRateLimiter(options: {
  windowMs: number;
  maxRequests: number;
  errorMessage?: string;
}) {
  const store = new Map<string, RateEntry>();
  const {
    windowMs,
    maxRequests,
    errorMessage = 'Too many requests in a short time. Please wait a moment and try again.',
  } = options;

  return function rateLimitMiddleware(req: Request, res: Response, next: NextFunction): void {
    const key = req.ip || req.socket.remoteAddress || 'unknown';
    const now = Date.now();
    const cutoff = now - windowMs;

    const entry = store.get(key) || { timestamps: [] };
    entry.timestamps = entry.timestamps.filter((ts) => ts > cutoff);

    res.setHeader('X-RateLimit-Limit', String(maxRequests));

    if (entry.timestamps.length >= maxRequests) {
      const oldestInWindow = entry.timestamps[0] ?? now;
      const retryAfterSeconds = Math.max(1, Math.ceil((oldestInWindow + windowMs - now) / 1000));
      res.setHeader('X-RateLimit-Remaining', '0');
      res.setHeader('Retry-After', String(retryAfterSeconds));
      res.status(429).json({
        code: 'RATE_LIMITED',
        error: errorMessage,
      });
      return;
    }

    entry.timestamps.push(now);
    store.set(key, entry);
    res.setHeader('X-RateLimit-Remaining', String(Math.max(0, maxRequests - entry.timestamps.length)));

    // Opportunistic cleanup when store grows
    if (store.size > 500) {
      for (const [k, v] of store.entries()) {
        if (v.timestamps.every((ts) => ts <= cutoff)) {
          store.delete(k);
        }
      }
    }

    next();
  };
}

/**
 * Limits concurrent in-flight upstream AI requests so traffic bursts cannot exhaust
 * memory, sockets, or upstream API rate quotas. Always releases on finish or socket close.
 */
export function createConcurrencyLimiter(options: {
  maxConcurrent: number;
  errorMessage?: string;
}) {
  let active = 0;
  const maxConcurrent = Math.max(1, options.maxConcurrent);
  const errorMessage =
    options.errorMessage ||
    'Recipic AI is currently handling high demand. Please wait a few seconds and try again.';

  return function concurrencyMiddleware(_req: Request, res: Response, next: NextFunction): void {
    if (active >= maxConcurrent) {
      res.setHeader('Retry-After', '5');
      res.status(503).json({
        code: 'SERVICE_BUSY',
        error: errorMessage,
      });
      return;
    }

    active += 1;
    let released = false;
    const release = () => {
      if (!released) {
        released = true;
        active = Math.max(0, active - 1);
      }
    };

    res.on('finish', release);
    res.on('close', release);
    next();
  };
}

/**
 * Global UTC-day request cap for billable AI endpoints (Gemini) to prevent runaway API spend.
 * Set maxDailyRequests <= 0 to disable.
 */
export function createDailyBudgetGuard(options: {
  maxDailyRequests: number;
  errorMessage?: string;
}) {
  const maxDailyRequests = Math.floor(options.maxDailyRequests);
  const errorMessage =
    options.errorMessage ||
    'Daily AI service capacity has been reached. Saved recipes and local cooking tools remain available.';

  let currentUtcDay = new Date().toISOString().slice(0, 10);
  let countToday = 0;

  return function dailyBudgetMiddleware(_req: Request, res: Response, next: NextFunction): void {
    if (maxDailyRequests <= 0) {
      next();
      return;
    }

    const today = new Date().toISOString().slice(0, 10);
    if (today !== currentUtcDay) {
      currentUtcDay = today;
      countToday = 0;
    }

    if (countToday >= maxDailyRequests) {
      res.setHeader('Retry-After', '3600');
      res.status(429).json({
        code: 'DAILY_QUOTA_REACHED',
        error: errorMessage,
      });
      return;
    }

    countToday += 1;
    next();
  };
}
