# Recipic (ResiPic) — AI Food Recognition & Recipe Discovery App

**Recipic** is a Filipino-first, beginner-friendly mobile cooking app built with **React Native, Expo (SDK 58), Expo Router, TypeScript, SQLite**, and an **Express + TypeScript + Google Gemini AI** backend, faithfully reproducing the `RECIPIC-APP` Figma design across Light and Dark modes.

---

## Features

- **Onboarding & Personal Setup:** Splash screen, 3-step visual onboarding, profile nickname & photo picker, cooking experience, dietary preferences, and allergies/food restrictions stored in SQLite.
- **Home & Discovery:** Personalized time-of-day greeting, live recipe & ingredient search, Scan Food hero banner, horizontal category filters (Filipino Ulam, Rice Meals, Noodles, Vegetables, Chicken, Seafood, Snacks, Desserts, International), popular & featured recipes, and recent scan history.
- **AI Food Scanning:** Camera viewfinder with flash toggle & camera switch (`expo-camera`), gallery upload (`expo-image-picker`), photo preview, image optimization (`expo-image-manipulator`), Gemini vision dish recognition, manual dish correction, and full error/non-food/unclear/timeout handling.
- **AI Recipe Generation & Management:** Structured JSON recipes with beginner-friendly steps, interactive ingredient checklists, proportional serving adjustment (`1–20` servings), Philippine peso (`₱`) cost breakdown (clearly labeled as estimates), pantry substitutions, allergen notices, and persistent SQLite saving with duplicate prevention.
- **Cooking Mode & Background-Safe Timer:** Step-by-step full-screen cooking guide with progress segments, tips, exit confirmation dialog, and a wall-clock cooking timer that stays accurate even when the app moves into the background.
- **AI Cooking Assistant:** Persistent Gemini-powered kitchen chat aware of your experience level, dietary preferences, allergies, preferred language, and active recipe — with suggested questions, interactive in-chat recipe cards, and YouTube video links.
- **YouTube Cooking Tutorials:** Optional live YouTube Data API v3 video cards plus reliable direct YouTube cooking search links via `expo-linking` (never opens YouTube automatically without your tap, and never fakes video results).
- **My Recipes & Scan History:** Real SQLite-backed saved recipe collection with search, category filters, manage/delete confirmation, and persistent scan history.
- **Profile, Preferences & Themes:** Full Light Mode, Dark Mode, and System Default theme switching persisted across restarts; English, Filipino/Tagalog, and Cebuano/Bisaya translations; notifications, sound/haptics, privacy policy, AI disclaimer, and help screens.

---

## Technology Stack

| Layer | Technologies |
|---|---|
| Mobile App | React Native `0.88`, Expo SDK `58`, Expo Router, TypeScript, `react-native-svg`, `@expo-google-fonts/inter`, `expo-sqlite`, `expo-camera`, `expo-image-picker`, `expo-image-manipulator`, `expo-file-system`, `expo-haptics`, `expo-linking`, `expo-linear-gradient` |
| Backend | Node.js, Express, TypeScript, `@google/genai` (Google Gemini API), Zod, CORS |
| Local Persistence | SQLite via `expo-sqlite` (`user_profile`, `user_preferences`, `saved_recipes`, `scan_history`, `chat_conversations`, `chat_messages`) — no MySQL or cloud database required |

---

## Prerequisites

- **Node.js** 20+ (verified on Node.js 26) and **npm** 10+
- **Android phone** with the **Expo Go** app installed (compatible with Expo SDK 58), connected to the **same Wi-Fi network** as your development computer
- **No MySQL or external database required:** Recipic stores user preferences, saved recipes, scan history, and chat conversations locally on-device using SQLite (`expo-sqlite`)
- **No user account or registration required:** Recipic works without login, sign-up, or passwords
- **Google Gemini API key** from [Google AI Studio](https://aistudio.google.com/apikey) — required for live AI food scanning, recipe generation, and AI chat (configured in `backend/.env` only, never in the mobile app)
- *(Optional)* **YouTube Data API v3 key** from Google Cloud Console — required for live in-app YouTube video cards (configured in `backend/.env` only; without it, the app honestly shows a setup notice and direct YouTube search fallback)

---

## Project Structure

```text
resipic/
├── assets/
│   ├── icons/          # Exported Figma SVG icons
│   ├── images/         # Exported Figma food/prep/avatar PNGs
│   └── logo/           # Official Recipic symbol SVG
├── src/
│   ├── app/            # Expo Router file-based screens
│   │   ├── (tabs)/     # Home, Scan, AI Chat, My Recipes, Profile
│   │   ├── onboarding/ # 3-slide intro & 3-step setup
│   │   ├── food/       # Camera, Gallery, Preview, Analyzing, Result, Correct, Error
│   │   ├── recipe/     # [id], Substitutions, Servings, Cost
│   │   ├── cooking/    # Cooking Mode, Timer, Completed
│   │   ├── videos/     # YouTube tutorial recommendations
│   │   └── profile/    # All 13 Profile & Settings screens
│   ├── components/     # Reusable Figma UI primitives & FloatingTabBar
│   ├── constants/      # Colors, typography, spacing, assets, config
│   ├── contexts/       # ThemeContext, ProfileContext & AppContext
│   ├── data/           # Balanced Filipino & international discovery catalog
│   ├── database/       # SQLite initialization, migrations & repositories
│   ├── i18n/           # English, Tagalog, Cebuano translations
│   ├── services/       # Backend API, food recognition, recipes, chat, YouTube
│   ├── types/          # Shared TypeScript definitions
│   └── utils/          # Fraction, PHP currency scaling, allergen & timer helpers
├── backend/            # Secure Express + Gemini + YouTube API server
│   ├── src/
│   ├── .env.example
│   └── package.json
├── .env.example
└── app.json
```

---

## Setup & Installation

### 1. Configure & Start the Backend (Terminal 1)

From Windows PowerShell:

```powershell
cd D:\ReciPic\resipic\backend
npm install
```

Copy the environment template and configure your API keys:

```powershell
# PowerShell
Copy-Item .env.example .env
```

Edit `D:\ReciPic\resipic\backend\.env` (never place real API keys in the frontend `.env` or any `EXPO_PUBLIC_*` variable):

```env
PORT=4000
GEMINI_API_KEY=your_real_gemini_api_key_here
GEMINI_MODEL=gemini-2.5-flash
YOUTUBE_API_KEY=your_optional_youtube_api_key_here
YOUTUBE_CACHE_TTL_MS=600000
ALLOWED_ORIGINS=*
```

Start the backend server:

```powershell
npm run dev
```

Verify the server is running by opening `http://localhost:4000/api/health` in your browser (or running `Invoke-RestMethod http://localhost:4000/api/health` in PowerShell). It returns `"ok": true`, `"geminiConfigured": true/false`, and `"youtubeConfigured": true/false` without exposing any secret values.

> **Important:** Whenever you add or edit `GEMINI_API_KEY`, `YOUTUBE_API_KEY`, or other values in `backend/.env`, **stop (`Ctrl+C`) and restart (`npm run dev`) the backend** so the server loads the updated environment variables.

### 2. Find Your Computer's Local Wi-Fi IP Address (LAN Configuration)

An Android phone running **Expo Go** cannot reach `localhost` or `127.0.0.1` on your PC. Find your PC's reachable LAN IPv4 address:

- **Windows PowerShell:** run `ipconfig` and copy the `IPv4 Address` listed under your active Wi-Fi adapter (for example `192.168.1.42`).
- **macOS / Linux:** run `ifconfig` or `ip addr`.

### 3. Configure & Start the Frontend Expo App (Terminal 2)

```powershell
cd D:\ReciPic\resipic
npm install
```

Copy `.env.example` to `.env`:

```powershell
Copy-Item .env.example .env
```

Edit `D:\ReciPic\resipic\.env` so `EXPO_PUBLIC_API_BASE_URL` points to your computer's LAN IPv4 address (never `localhost` for a physical Android phone) or a deployed HTTPS backend URL:

```env
EXPO_PUBLIC_API_BASE_URL=http://192.168.1.42:4000
```

Start the Expo development server:

```powershell
npx expo start
```

*(If you edit `resipic/.env` or want a fresh Metro bundle cache, restart with `npx expo start --clear`.)*

### 4. Open on Your Android Phone with Expo Go

1. Install **Expo Go** from the Google Play Store on your Android device.
2. Connect your phone to the **same Wi-Fi network** as your PC.
3. Open **Expo Go** and scan the QR code displayed in the PowerShell terminal.
4. **Connection troubleshooting:** If your Wi-Fi router blocks peer-to-peer LAN traffic (AP isolation) and Expo Go cannot connect to the Metro dev server over LAN, try Expo's tunnel mode (`npx expo start --tunnel`) for the JS bundle, or switch both PC and phone to a standard private Wi-Fi / mobile hotspot so the phone can reach both Metro and your backend on port `4000`. Note that `localhost` on the phone refers to the phone itself, never your PC.

---

## Development & Verification Commands

```bash
# Frontend TypeScript check
cd resipic
npx tsc --noEmit

# Expo SDK compatibility check
npx expo-doctor

# Backend TypeScript check & production build
cd resipic/backend
npm run typecheck
npm run build
```

---

## Environment Variables

### Mobile App (`resipic/.env`)
| Variable | Required | Description |
|---|---|---|
| `EXPO_PUBLIC_API_BASE_URL` | Yes | Base URL of the Recipic backend reachable from your phone (e.g. `http://192.168.1.42:4000`) |

### Backend (`resipic/backend/.env` — server-side only)
| Variable | Required | Description |
|---|---|---|
| `PORT` | No | Server port (defaults to `4000`) |
| `GEMINI_API_KEY` | Yes (for AI) | Google Gemini API key (kept strictly server-side; restart backend after changing) |
| `GEMINI_MODEL` | No | Gemini vision+text model (defaults to `gemini-2.5-flash`) |
| `YOUTUBE_API_KEY` | No | Optional YouTube Data API v3 key for live video cards (server-side only; restart backend after changing) |
| `YOUTUBE_CACHE_TTL_MS` | No | Server-side TTL cache window in milliseconds for YouTube search results (defaults to `600000` = 10 min) |
| `ALLOWED_ORIGINS` | No | Comma-separated CORS origins or `*` |

---

## Testing Checklist

- **Launch & Onboarding:** Splash displays → 3 onboarding slides → Personal Setup (nickname, photo, experience, dietary, allergies) → Home opens with your nickname.
- **Discovery & Search:** Filter by category chips, search by dish or ingredient, toggle `See all`, open any recipe.
- **Food Scanning:** Grant camera/gallery permission, take or pick a photo, review preview, tap **Analyze Food** (requires running backend + `GEMINI_API_KEY`), confirm or manually correct dish, generate recipe.
- **Recipes & Persistence:** Check off ingredients, adjust servings (`+/-`), view PHP cost breakdown, view pantry substitutions, tap **Save Recipe**, close and reopen Expo Go — saved recipes, scan history, profile, and theme persist in SQLite.
- **Cooking Mode & Timer:** Step through instructions, start the timer, switch apps for 10+ seconds and return — timer remains accurate.
- **AI Chat:** Ask cooking questions or tap suggestions, open in-chat recipe cards and video links, start a new conversation via `...`.
- **YouTube Videos:** Tap **Watch Video** on any recipe to open relevant tutorials externally in YouTube.
- **Theme & Language:** Switch between Light Mode, Dark Mode, and System Default, and switch language between English, Filipino / Tagalog, and Cebuano / Bisaya.

---

## Known Limitations

- **Live AI & Video Credentials:** Food recognition, AI recipe generation, and AI chat require a valid `GEMINI_API_KEY` in `backend/.env` and a running backend reachable over LAN/HTTPS. Without a key, the backend returns a clear `AI_NOT_CONFIGURED` setup message rather than faking AI responses.
- **YouTube Cards:** Without `YOUTUBE_API_KEY`, the Videos screen provides an honest direct YouTube search destination instead of fake embedded cards.
- **Windows Firewall:** On Windows, you may need to allow Node.js through Windows Defender Firewall on Private networks so your phone on Wi-Fi can reach port `4000`.
- **Expo Go Timer Alerts:** When running inside Expo Go, the timer uses accurate wall-clock calculation + visual completion alerts + haptics while active; background OS alarm notifications require a custom development build (`expo-notifications` scheduling).
