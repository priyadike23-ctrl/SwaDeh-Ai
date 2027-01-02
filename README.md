<div align="center">

<img src="public/images/home_hero.jpg" alt="SwaDeh AI Banner" width="100%" />

# SwaDeh AI

**Understand your body. Track your health. In your own language.**

![React](https://img.shields.io/badge/React-19-2563EB?style=flat-square&logo=react&logoColor=white)
![TypeScript](https://img.shields.io/badge/TypeScript-5.8-3178C6?style=flat-square&logo=typescript&logoColor=white)
![Three.js](https://img.shields.io/badge/Three.js-0.188-111827?style=flat-square&logo=threedotjs&logoColor=white)
![Express](https://img.shields.io/badge/Express-5.1-0F766E?style=flat-square&logo=express&logoColor=white)
![Tailwind CSS](https://img.shields.io/badge/Tailwind-3.4-0EA5E9?style=flat-square&logo=tailwindcss&logoColor=white)
![Languages](https://img.shields.io/badge/Languages-EN%20%7C%20HI%20%7C%20MR-D97706?style=flat-square)

SwaDeh AI is a mobile-first health education and wellness companion built for everyday users in India—including people with limited medical knowledge—while keeping deeper anatomy learning accessible on demand. It combines real interactive **3D/4D human anatomy**, safety-first **symptom guidance**, **AI-assisted health, medicine, meal, and lab-report explanations**, and printable **doctor consultation summaries**.

</div>

---

## The Problem & Our Solution

- **The Problem:** Most health apps overwhelm ordinary users with dense medical jargon, English-only interfaces, flat diagrams, and unguided symptom search that creates panic or delays urgent care.
- **Our Solution:** SwaDeh AI leads with **plain language, voice read-aloud, and visual learning** across **English, Hindi, and Marathi**. Beginners see calm, simple workflows first; technical tools stay tucked inside an optional **Advanced View**.

---

## Key Features

| Feature | What It Does | How It Helps Users |
| :--- | :--- | :--- |
| **3D Anatomy (`Understand My Body`)** | Real CC BY 4.0 male (128 meshes) & female (133 meshes) GLBs, 12 joint anchors, 360° orbit, zoom, 4 views, isolate, procedural textures. | Clear head-to-toe exploration via 4 simple toggles: Skin, Muscles, Bones, Organs. |
| **4D Motion & Atlas (`Learn About Health`)** | 8 animations (*Heartbeat, Blood Flow, Breathing, Muscle Flex, Joint Bend, Digestion, Eye Blink, Nerve Signals*) + searchable 7-category Atlas. | Short visual stories with simple/medical names, real-life examples, and voice playback. |
| **Advanced View** | Collapsible drawer: Glass, Cutaway, Natural, X-Ray, 9 layers, opacity sliders, close-ups, `0.25x–2x` speed. | Deeper study tools hidden by default so beginners stay focused. |
| **Find My Pain & Safety Engine** | 4-step guided check-in screened against EN/HI/MR red-flag rules and pain level. | Immediate **112 / 108 / 14416** alerts; non-diagnostic educational guidance only. |
| **AI Health Guide & Medicine/QR** | Server-side Gemini proxy grounded in local facts, glossary terms, and 3 depth levels. | Explains health questions and medicine labels safely with zero client API keys. |
| **Lab Reports & AI OCR** | Extracts test values from report images for manual verification and organ linking. | Prepares clearer questions before a doctor visit. |
| **Nutrition & Family** | Everyday Indian food guide, text/voice/photo meal estimates, separate family profiles. | Supports practical, affordable habits across households. |
| **Tracker, Timeline & Report** | Tracks water, sleep, activity, mood, reminders, quizzes; prints consultation summary. | Organizes history and highlights related 3D regions from symptom keywords. |
| **EN / HI / MR + Voice** | Full localization with browser read-aloud (`rate: 0.94`) and voice dictation. | Helps users who prefer listening in their own language. |

> **Honest 3D Scope:** Source `open-anatomy-3d` v0.1.0 GLBs group hands, feet, and head into shared meshes (not separate fingers, toes, heel bone, plantar arch, ears, nasal cartilage, thyroid, brain lobes, facial muscles, or limb nerves). These are clearly labeled *Region-Mapped*.

---

## How It Works

```text
User → Dashboard (Home) → Health Modules → AI Assistance → Health Records → Medical Report
```

1. **User:** Picks language (EN/HI/MR), completes local onboarding, and optionally enables voice guidance.
2. **Dashboard:** Surfaces daily wellness overview and one-tap access to My Body, Tracker, AI Guide, and Care tools.
3. **Health Modules:** Users explore 3D/4D anatomy, log symptoms via *Find My Pain*, track habits, meals, or family profiles.
4. **AI Assistance:** Express routes call Gemini (`gemini-helium` → `gemini-3.5-flash-lite` fallback) with `store: false`, strict JSON schemas, and grounded reference facts.
5. **Health Records:** Symptoms, daily logs, meals, and manually verified lab reports persist locally and connect via keyword matching to 3D body regions.
6. **Medical Report:** Compiles saved history into a printable summary for clinic visits.

---

## Technology Stack

| Technology | Purpose | Where It Is Used |
| :--- | :--- | :--- |
| **React 19 + TypeScript** | Modular UI, state, and type safety | `src/App.tsx`, `src/screens/*`, `src/components/*` |
| **Vite 6 + Tailwind CSS 3** | Fast builds and responsive mobile-first styling | `vite.config.ts`, `src/index.css` |
| **Three.js + `open-anatomy-3d`** | Real GLB rendering, 4D motion, procedural UVs/PBR textures | `src/components/Anatomy3DViewer.tsx`, `src/utils/anatomyTextures.ts` |
| **Express 5 (`tsx`)** | Server-side AI proxy, static GLB MIME serving, SPA fallback | `server.ts` |
| **Gemini API (`@google/genai`)** | Multilingual health, medicine, meal, and report OCR | `POST /api/ai/*` in `server.ts` |
| **Web Speech API & Service Worker** | Read-aloud, dictation, and asset caching | `src/services/speech.ts`, `public/sw.js` |

---

## System Architecture

```mermaid
flowchart LR
    U[User · EN / HI / MR] --> FE[React + Vite Frontend]
    FE --> V3D[Three.js 3D/4D Engine]
    V3D --> GLB[(GLB Models<br/>133F / 128M)]
    FE --> SE[Safety Engine<br/>112 / 108 / 14416]
    FE --> LS[(Browser localStorage<br/>swadeh_ai_pwa_state_v1)]
    FE --> SW[Service Worker<br/>public/sw.js]
    FE -- POST /api/ai/* --> BE[Express 5 Server]
    BE --> AI[Gemini Interactions API<br/>Server-Side Key]
    FB[(Firebase / Cloud Sync<br/>Planned · Not Connected)] -. Future .-> FE
```

---

## Database & Offline Support

- **Local Persistence (Active):** All user profiles, symptoms, daily logs, reminders, meals, reports, and preferences are stored locally in browser `localStorage` (`swadeh_ai_pwa_state_v1`).
- **Firebase / Cloud Database:** **Not connected in this web build.** Multi-device cloud sync and authenticated remote backups are listed under Future Scope rather than simulated.
- **Offline / PWA Behavior:** `public/sw.js` uses network-first caching with offline fallback for app shell assets, while intentionally skipping `/api/` calls and large `.glb` binaries.
- **Privacy & Security:** All AI requests route through `server.ts` using `process.env.GEMINI_API_KEY`; no API keys are exposed client-side. AI context toggles (symptoms, logs, reports, profile) default to **off**. Application-level storage encryption is not yet implemented—avoid entering sensitive identifiers in local browser preview mode.

---

## Installation & Execution

**Prerequisites:** Node.js 18+, npm, and a Gemini API key (optional for browsing 3D anatomy and tracking; required for live AI features).

```bash
# 1. Clone and install dependencies
git clone <your-repo-url>
cd swadeh-ai
npm install

# 2. Configure server environment (.env from .env.example)
cp .env.example .env
# Set GEMINI_API_KEY=your_gemini_api_key_here and PORT=3000

# 3. Run development server (Express 5 + Vite middleware on port 3000)
npm run dev
```

| Script | Action |
| :--- | :--- |
| `npm run dev` | Starts Express + Vite dev server (`tsx server.ts`) |
| `npm run lint` | Runs TypeScript check (`tsc --noEmit`) |
| `npm run build` | Type-checks and builds production bundle (`vite build`) |
| `npm start` | Serves production build via Express (`node --import tsx server.ts`) |

---

## Visual Assets & Reference Plates

The repository includes the following verified SwaDeh AI visual assets used inside the app:

| Welcome & Auth Visual | Anatomy Reference Plate | Heart & Lungs Atlas Plate |
| :---: | :---: | :---: |
| <img src="public/images/welcome_hero.jpg" alt="SwaDeh AI Welcome Visual" width="240" /> | <img src="public/images/body_front.jpg" alt="Anatomy Front Reference Plate" width="200" /> | <img src="public/images/learning_atlas.jpg" alt="Heart and Lungs Atlas Plate" width="240" /> |

*(Note: 2D reference plates end at the knees; live 3D Explore renders the complete head-to-toe GLB models.)*

---

## Security & Medical Disclaimer

- **Server-Side Secrets:** `GEMINI_API_KEY` stays strictly in server environment variables. Input validation caps uploaded image payloads before calling Gemini.
- **Medical Disclaimer:** SwaDeh AI is strictly for **health education and self-tracking**. It does **not** diagnose conditions, prescribe medicines, or replace a qualified doctor. For emergencies in India, call **112** or **108** immediately (**Tele-MANAS: 14416** for mental health crisis support).
- **3D Model Attribution:** Anatomy: BodyParts3D © The Database Center for Life Science (CC BY 4.0); female organs: Human Reference Atlas 3D Reference Organs, HuBMAP (CC BY 4.0); female body: MakeHuman (CC0). Modified by [open-anatomy-3d](https://github.com/MervinR07/open-anatomy-3d), CC BY 4.0.

---

## Future Scope

- Connect **Firebase Auth & Firestore** with encrypted storage for secure cross-device family sync.
- Replace grouped hand, foot, ear, thyroid, and brain-lobe meshes with higher-resolution individually segmented GLB models.
- Add more Indian regional languages and verified clinic directory integration.
- Enable direct downloadable PDF export alongside browser print summaries.

---

## Closing

SwaDeh AI aims to make reliable body literacy simple, dignified, and accessible in the languages people actually think and speak. Issues, feedback, and pull requests from developers, designers, and medical educators are welcome—please keep plain language, anatomical honesty, and user safety at the center of every contribution.
