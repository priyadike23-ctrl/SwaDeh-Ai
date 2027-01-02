# SwaDeh AI

Interactive 3D human anatomy explorer, safety-first symptom awareness, multilingual (English, Hindi, Marathi) AI health guide, affordable Indian nutrition planner, daily wellness tracker, lab report explainer, and printable doctor consultation summary.

Rewritten as a full-stack **React + Vite + Tailwind CSS + Express** web application powered by server-side Gemini AI endpoints.

## Running Locally

```bash
npm install
npm run dev
```

Set `GEMINI_API_KEY` in your environment (see `.env.example`) to enable live AI Health Guide, Medicine/QR explanation, Meal nutrition analysis, and Lab Report OCR extraction.

## Features

- **3D Interactive Anatomy & 4-Angle Atlas**: Explore 10 major organs via the embedded WebGL 3D viewer (`public/anatomy_viewer.html`) with anatomical layer toggles and a 4-angle atlas mode.
- **Safety-First Symptom Check-In**: Guided 3-step symptom logger with automatic emergency/crisis detection and India helplines (112 / 108 / 14416).
- **AI Health Guide & Medicine/QR Scanner**: Server-side Gemini endpoints (`/api/ai/health-guide`, `/api/ai/medicine`) with plain-language explanations, glossary terms, depth switching, and EN/HI/MR localization.
- **Affordable Nutrition & Family Profiles**: Everyday Indian food guide, voice/text/photo meal logging with AI nutrition estimates (`/api/ai/meal`), and separate family profiles.
- **Lab Reports & AI OCR**: Upload lab report photos to extract values via `/api/ai/extract-report`, verify manually, and link them to related organs.
- **Daily Tracker, Health Timeline, Learning Centre & Doctor Report PDF**: Track water, sleep, activity, mood, and reminders; take organ quizzes; and print consultation summaries.
