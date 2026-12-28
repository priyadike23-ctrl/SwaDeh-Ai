# SwaDeh AI — Responsive Mobile-First Web App (PWA)

Installable Progressive Web App built with **React 19**, **TypeScript**, **Vite**, and **Tailwind CSS**, styled as a native-like mobile app (`max-w-[440px]` centered shell on desktop, `100dvh`, safe-area padding, sticky header, and 5-tab bottom navigation).

For the complete architecture, system workflow diagrams, Android comparison, and judge demo script, see the root [`../README.md`](../README.md).

## Quick Start

```bash
npm install
npm run dev      # Starts dev server at http://localhost:3000
```

## Production Build

```bash
npm run build    # Type-checks (tsc --noEmit) and builds to dist/
npm run preview  # Previews production build on port 3000
```

## Optional Live Gemini AI Key

Without an API key, the app stays fully usable with verified public-health summaries (WHO, NHS, MedlinePlus, ICMR, NIN India).

To enable live Gemini responses:
- **Env variable (build-time):** create `web-pwa/.env` with `VITE_GEMINI_API_KEY=your_key_here` (do not commit).
- **Session-only (in-app):** open **More → Settings → Live Gemini AI Key** to store a key in `sessionStorage` only (cleared when the tab closes).

## Install as an App (Add to Home Screen)

- **Android (Chrome / Edge):** Tap **More → Add to Home Screen (Install App)** or browser menu **⋮ → Add to Home screen**.
- **iPhone / iPad (Safari):** Tap **Share → Add to Home Screen**.

The manifest (`public/manifest.json`) and service worker (`public/sw.js`) cache the app shell and anatomy/hero images for fast repeat launches and offline asset availability.

## Key Folders

- `src/App.tsx` — Mobile frame shell, sticky header/bottom nav, install prompt, and routing.
- `src/screens/` — Home, Anatomy (4-angle), AI Guide & Medicine/QR, Symptom Check-In, Tracker & Timeline, Nutrition & Family, Reports / Learning / Doctor PDF, More / Finder / Settings.
- `src/services/` — Deterministic EN/HI/MR `safetyEngine.ts`, `aiClient.ts`, `speech.ts` (TTS + dictation), and `storage.ts`.
- `src/data/` — Organs/hotspots, affordable Indian foods, verified knowledge entries, and full EN/HI/MR strings.
- `public/images/` — Anatomy views (`body_front/back/left/right.jpg`) and hero artwork.
