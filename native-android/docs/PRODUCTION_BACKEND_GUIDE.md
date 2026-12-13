# Recipic — Production Backend Deployment & Cost Guide

The Recipic Android **release** build strictly requires a publicly reachable **HTTPS** backend URL (`RECIPIC_RELEASE_API_BASE_URL=https://...`). Private LAN URLs (`http://192.168.x.x:4000`) are permitted only in debug builds and are rejected at Gradle build time for release builds.

---

## 1. Ready-to-Deploy Production Files Included in `backend/`

All production hardening and deployment configurations are already prepared inside `D:\ReciPic\resipic\backend\`:

| File | Purpose |
|---|---|
| `backend/Dockerfile` | Multi-stage Node 22-alpine production container (non-root `node` user, built-in `HEALTHCHECK` on `/api/health`, zero `.env` copied) |
| `backend/.dockerignore` | Excludes `.env`, `node_modules`, `dist`, `.data`, `.image-cache` from Docker builds |
| `backend/render.yaml` | Render Blueprint (`singapore` region, `/api/health` check, secret placeholders with `sync: false`) |
| `backend/fly.toml` | Fly.io production config (`sin` Singapore region, `force_https = true`, `/api/health` check) |
| `backend/railway.json` | Railway Dockerfile deployment config with `/api/health` check and restart policy |
| `backend/public/privacy-policy.html` & `terms-of-use.html` | Served automatically at `https://<your-backend>/privacy` and `https://<your-backend>/terms` |

---

## 2. Production Hardening Implemented in `backend/src/`

- **Reverse-Proxy IP Accuracy:** `app.set('trust proxy', 1)` in production (configurable via `TRUST_PROXY_HOPS`) so per-IP rate limits track real clients behind Render/Railway/Fly/Cloud Run proxies.
- **Security Headers:** `X-Content-Type-Options: nosniff`, `X-Frame-Options: DENY`, `Referrer-Policy: no-referrer`, `Permissions-Policy`, and `X-Powered-By` disabled.
- **Layered Abuse & Cost Protection (`middleware/rateLimit.ts`):**
  - Global per-IP limit: `120 req/min`
  - `POST /api/food/recognize`: `10 req/min` per IP + AI concurrency cap + daily UTC budget cap
  - `POST /api/recipe/generate`: `12 req/min` per IP + AI concurrency cap + daily UTC budget cap
  - `POST /api/chat`: `20 req/min` per IP + AI concurrency cap + daily UTC budget cap
  - `POST /api/reports/ai-content`: `10 req/min` per IP (persists non-PII JSONL reports)
  - `GET /api/videos/search`: `25 req/min` per IP (10-minute server cache)
  - `GET /api/images/recipe`: `30 req/min` per IP (24-hour server cache)
  - In-flight AI concurrency cap (`MAX_CONCURRENT_AI_REQUESTS`, default `6`) returning HTTP `503 SERVICE_BUSY`
  - Daily global AI budget cap (`DAILY_AI_REQUEST_LIMIT`, default `1500` requests/UTC day) returning HTTP `429 DAILY_QUOTA_REACHED`
  - Request JSON body ceiling: `8mb` (food images additionally capped at `5 MB` decoded)
- **Graceful Shutdown:** Handles `SIGTERM` and `SIGINT` cleanly with 10-second drain timeout.

---

## 3. Cloud Hosting Options & Current 2026 Pricing Comparison

Choose one HTTPS hosting provider (Singapore or Asia-Pacific region recommended for lowest latency in the Philippines):

| Provider | Free / Starter Tier | Paid Always-On Tier | Cold Start? | HTTPS Included? | Best For |
|---|---|---|---|---|---|
| **Render** (`render.yaml`) | Free Hobby (750 hrs/mo; sleeps after 15 min idle) | **Starter: $7/month** (512 MB RAM, always-on) | Free: 30–60s cold start; Starter: None | Yes (automatic TLS) | Simplest Git-connected setup with predictable flat monthly cost |
| **Railway** (`railway.json`) | Free trial ($1–$5 credit; sleeps after idle) | **Hobby: $5/month** base + metered usage | Trial sleeps; Hobby always-on | Yes (automatic TLS) | Fast Docker deployment & built-in persistent volumes |
| **Fly.io** (`fly.toml`) | Pay-as-you-go (card required; small usage often <$5/mo) | ~$3–$6/month for 1 shared-cpu 512 MB VM (`sin`) | Optional (`min_machines_running = 1` avoids cold starts) | Yes (automatic TLS) | Low latency in Singapore (`sin`) + persistent volume for `.data/` |
| **Google Cloud Run** (`Dockerfile`) | Always Free: 2M req/mo + 180k vCPU-s + 360k GiB-s (billing card required) | Metered beyond free tier | Scale-to-zero ~2–5s cold start (or set min-instances=1) | Yes (automatic TLS) | Unified Google Cloud billing with Gemini & YouTube APIs |

> **Recommendation for Public Play Store Launch:** Use an **always-on** tier (such as Render Starter `$7/mo` or Fly.io `min_machines_running = 1`) so users never hit 30–60s cold-start timeouts during food scanning or AI chat. Mount a small persistent disk/volume on `/app/.data` (or forward reports to a database/webhook) so `ai-content-reports.jsonl` persists across redeploys.

---

## 4. Upstream API Quota & Monthly Cost Exposure (2026 Verified)

| External Service | Free Tier / Quota | Paid / Scaling Cost | Recipic Mitigations |
|---|---|---|---|
| **Google Gemini API** (`gemini-3.5-flash-lite`) | Free Tier available (`$0`), rate-limited; **Note:** Google's Free Tier terms permit Google to use prompts/data to improve products. | Paid Pay-as-you-go: ~`$0.25–$0.30` / 1M input tokens, ~`$1.50–$2.50` / 1M output tokens (data NOT used for model training). | Per-IP rate limits, `MAX_CONCURRENT_AI_REQUESTS=6`, `DAILY_AI_REQUEST_LIMIT=1500` budget cap, locally resized food images. **For public release, enable a Paid Gemini API billing tier with a hard monthly budget alert.** |
| **YouTube Data API v3** | Default **10,000 quota units / day** (`search.list` = 100 units -> ~100 uncached searches/day; `videos.list` = 1 unit). | Quota extension requires Google Cloud audit approval (not direct pay-per-unit). | 10-minute server cache + per-IP rate limit (`25 req/min`) + graceful external YouTube search fallback when quota is exhausted. |
| **Wikimedia Commons API** | Free public API (requires descriptive `User-Agent` and license attribution). | `$0` | 24-hour disk/memory cache (`IMAGE_CACHE_TTL_MS=86400000`) + attribution stored and shown in UI. |
| **Pixabay API (Optional)** | Free key (100 req/min; requires >= 24h caching). | `$0` | Optional (`PIXABAY_API_KEY`); automatically falls back to Wikimedia Commons if unset. |

---

## 5. Required Production Environment Variables

Configure these ONLY in your hosting provider's secret/environment dashboard (never commit `.env`):

```text
NODE_ENV=production
TRUST_PROXY_HOPS=1
GEMINI_API_KEY=<your-server-side-gemini-api-key>
GEMINI_MODEL=gemini-3.5-flash-lite
GEMINI_CHAT_MODEL=gemini-3.5-flash-lite
YOUTUBE_API_KEY=<your-server-side-youtube-api-key>
PIXABAY_API_KEY=<optional>
MAX_CONCURRENT_AI_REQUESTS=6
DAILY_AI_REQUEST_LIMIT=1500
REPORTS_STORAGE_PATH=/app/.data/ai-content-reports.jsonl
ALLOWED_ORIGINS=*
```

---

## 6. Post-Deployment Verification Checklist

After deploying to your HTTPS host (e.g., `https://<your-deployed-host>`):

1. `GET https://<your-deployed-host>/api/health` -> verify HTTP `200`, `ok: true`, `geminiConfigured: true`, `youtubeConfigured: true`, `aiReportingEnabled: true`.
2. `GET https://<your-deployed-host>/privacy` -> verify HTTP `200` and confirm you replaced every `[USER_REQUIRED: ...]` placeholder in `backend/public/privacy-policy.html` first!
3. `POST https://<your-deployed-host>/api/food/recognize` with a real food photo -> verify dish identification returns `200`.
4. `POST https://<your-deployed-host>/api/recipe/generate` -> verify structured recipe returns `200`.
5. `POST https://<your-deployed-host>/api/chat` -> verify reply returns `200`.
6. `GET https://<your-deployed-host>/api/videos/search?dish=Chicken%20Adobo` -> verify real YouTube video IDs return `200`.
7. `POST https://<your-deployed-host>/api/reports/ai-content` -> verify HTTP `201` with `reportId`.
8. Rebuild your signed Android release `.aab` pointing to your live HTTPS URL:
   ```powershell
   cd D:\ReciPic\resipic\native-android
   $env:JAVA_HOME = 'C:\Users\Administrator\.jdks\temurin-17'
   .\gradlew.bat :app:bundleRelease -PRECIPIC_RELEASE_API_BASE_URL=https://<your-deployed-host> -PRECIPIC_PRIVACY_POLICY_URL=https://<your-deployed-host>/privacy --no-daemon --max-workers=2
   ```
