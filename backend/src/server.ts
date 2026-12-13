import 'dotenv/config';
import fs from 'fs';
import path from 'path';
import express from 'express';
import cors from 'cors';
import { apiRouter } from './routes/api';
import { errorHandler } from './middleware/errorHandler';
import { isGeminiConfigured } from './services/geminiService';
import { isYouTubeConfigured } from './services/youtubeService';
import { isPixabayConfigured } from './services/imageSearchService';

const app = express();
const PORT = Number(process.env.PORT || 4000);
const isProduction = process.env.NODE_ENV === 'production';
const allowedOrigins = (process.env.ALLOWED_ORIGINS || '*').trim();

// Configure reverse-proxy hop trust safely for Render, Railway, Fly.io, and Cloud Run
const rawTrustProxy = process.env.TRUST_PROXY_HOPS?.trim();
if (rawTrustProxy !== undefined && rawTrustProxy !== '') {
  const hops = Number(rawTrustProxy);
  if (Number.isInteger(hops) && hops >= 0 && hops <= 5) {
    app.set('trust proxy', hops);
  }
} else if (isProduction) {
  app.set('trust proxy', 1);
}

app.disable('x-powered-by');

// Baseline HTTP security headers
app.use((_req, res, next) => {
  res.setHeader('X-Content-Type-Options', 'nosniff');
  res.setHeader('X-Frame-Options', 'DENY');
  res.setHeader('Referrer-Policy', 'no-referrer');
  res.setHeader('Permissions-Policy', 'camera=(), microphone=(), geolocation=()');
  next();
});

app.use(
  cors({
    origin: allowedOrigins === '*' ? true : allowedOrigins.split(',').map((s) => s.trim()),
  })
);
app.use(express.json({ limit: '8mb' }));

// Safe request logger (method + path + status + duration only; never logs payloads or secrets)
app.use((req, res, next) => {
  const start = Date.now();
  res.on('finish', () => {
    console.log(`${req.method} ${req.path} -> ${res.statusCode} (${Date.now() - start}ms)`);
  });
  next();
});

// Serve deployable legal HTML pages if bundled (enables https://<host>/privacy & /terms)
function resolveLegalHtml(filename: string): string | null {
  const candidates = [
    path.resolve(__dirname, '../public', filename),
    path.resolve(__dirname, '../../native-android/public-web', filename),
  ];
  for (const candidate of candidates) {
    if (fs.existsSync(candidate)) {
      return candidate;
    }
  }
  return null;
}

app.get('/privacy', (_req, res) => {
  const filePath = resolveLegalHtml('privacy-policy.html');
  if (!filePath) {
    res.status(404).type('text/plain').send('Privacy Policy page is not configured on this host.');
    return;
  }
  res.setHeader('Cache-Control', 'public, max-age=3600');
  res.sendFile(filePath);
});

app.get('/terms', (_req, res) => {
  const filePath = resolveLegalHtml('terms-of-use.html');
  if (!filePath) {
    res.status(404).type('text/plain').send('Terms of Use page is not configured on this host.');
    return;
  }
  res.setHeader('Cache-Control', 'public, max-age=3600');
  res.sendFile(filePath);
});

app.use('/api', apiRouter);

app.use((_req, res) => {
  res.status(404).json({ code: 'NOT_FOUND', error: 'Endpoint not found.' });
});

app.use(errorHandler);

const server = app.listen(PORT, '0.0.0.0', () => {
  console.log(`Recipic backend listening on http://0.0.0.0:${PORT} (env=${isProduction ? 'production' : 'development'})`);
  console.log(`  Gemini configured: ${isGeminiConfigured() ? 'YES' : 'NO (set GEMINI_API_KEY in environment)'}`);
  console.log(`  YouTube Data API configured: ${isYouTubeConfigured() ? 'YES' : 'NO (optional; external search links still work)'}`);
  console.log(`  Pixabay Image API configured: ${isPixabayConfigured() ? 'YES' : 'NO (using Wikimedia Commons API fallback)'}`);
  console.log('  AI content reporting endpoint: ENABLED (POST /api/reports/ai-content)');
});

function gracefulShutdown(signal: string): void {
  console.log(`[Recipic Backend] Received ${signal}. Closing HTTP server gracefully...`);
  server.close(() => {
    console.log('[Recipic Backend] HTTP server closed cleanly.');
    process.exit(0);
  });
  setTimeout(() => {
    console.error('[Recipic Backend] Forced shutdown after timeout.');
    process.exit(1);
  }, 10_000).unref();
}

process.on('SIGTERM', () => gracefulShutdown('SIGTERM'));
process.on('SIGINT', () => gracefulShutdown('SIGINT'));
process.on('unhandledRejection', (reason) => {
  const msg = reason instanceof Error ? reason.message : String(reason);
  console.error('[Recipic Backend] Unhandled promise rejection:', msg);
});
