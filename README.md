# SwaDeh AI

**Understand your body. Track your health. Speak in your own language.**

SwaDeh AI is a mobile-first, safety-first health education and wellness companion designed for ordinary people—including users with limited formal education or medical knowledge—while keeping deeper anatomical learning available for students and curious readers.

It combines real interactive **3D & 4D human anatomy**, plain-language **symptom awareness**, **English / Hindi / Marathi** localization with **voice read-aloud**, **AI-assisted health, medicine, meal, and lab-report explanations**, affordable **Indian nutrition guidance**, **family profiles**, and printable **doctor consultation summaries**—all in one clean web application.

---

## Why SwaDeh AI Stands Out

- **Simplicity First, Depth on Demand:** Default screens use everyday language, large touch targets, and minimal controls. Technical tools (X-Ray, Cutaway, 9 anatomical layers, opacity sliders, medical terminology, slow-motion speed controls) stay neatly tucked inside an expandable **Advanced View**.
- **Built for India's Languages & Realities:** Full **English**, **Hindi (हिंदी)**, and **Marathi (मराठी)** support across UI, explanations, warnings, and voice guidance, paired with affordable everyday Indian food guidance and India emergency numbers (**112**, **108**, and **14416**).
- **Safety Before Everything:** Educational only—never diagnoses, never prescribes, and never claims to replace a doctor. High-risk symptoms and severe pain levels automatically trigger clear emergency guidance.
- **Honest 3D Anatomy:** Uses real open-license anatomical GLB models (`open-anatomy-3d`, CC BY 4.0) with authentic colors and procedural tissue textures—never flat photos disguised as 3D models. Unsplit micro-structures are transparently labeled instead of misrepresented.

---

## Core Experience: At a Glance

### 1. My Body — Three Simple Paths

The upgraded **My Body** hub replaces cluttered medical dashboards with three understandable options:

| Path | What It Does | Key Capabilities |
| :--- | :--- | :--- |
| **Understand My Body** | Explore the real 3D human body from head to toes | Free 360° drag/zoom, double-tap focus, **Front / Back / Left / Right** views, 4 plain-language toggles (**Skin, Muscles, Bones, Organs**), **Listen** voice button, **Show Only This** (isolate), and one-tap **I feel pain here** link |
| **Find My Pain** | Guided 4-step symptom check-in in everyday words | Location → Feeling → Duration & 1–10 intensity → Associated symptoms → Safety check (**112 / 108 / 14416** when red flags appear), possible educational reasons (non-diagnostic), gentle comfort steps, when to see a doctor, save to Symptom History |
| **Learn About Health** | Interactive motion learning + searchable Atlas | **How Body Works (4D)**: 8 educational animations (*Heartbeat, Blood Flow, Breathing, Muscle Flex, Joint Bend, Digestion, Eye Blink, Nerve Signals*) with **Play / Pause / Replay** and simple explanations.<br>**Body Guide (Atlas)**: Searchable library organized into **Organs, Muscles, Bones, Joints, Blood Vessels, Nervous System, and Body Regions**—each showing simple name, medical name, location, function, real-life example, related parts, voice playback, and optional detailed explanation |

### 2. Optional Advanced View (For Students & Power Users)

Hidden by default so beginners stay comfortable; expands on demand to unlock:
- **Body Model Switch:** Female (**133 real 3D meshes**) and Male (**128 real 3D meshes**)
- **4 Visual Styles:** **Glass** (translucent contour), **Cutaway** (sagittal half-body skin slice over striated muscles and organs), **Natural**, and **X-Ray**
- **Close-Up Presets:** Foot & Ankle, Knee Joint, Hand & Fingers, Brain & Eyes
- **All 9 Body Layers Independently:** Skin, Muscular, Skeletal, Nervous, Circulatory, Respiratory, Digestive, Urinary, Reproductive
- **Opacity Controls:** Skin and muscle see-through sliders, Auto-Spin, Full-Screen view
- **4D Animation Speed:** `0.25x` (Slow-Mo) to `2x`
- **2D Reference Plates** and the transparent **Model Limits & Credits** sheet

### 3. Complete Health Companion Modules

| Module | Summary |
| :--- | :--- |
| **AI Health Guide** | Plain-language answers to everyday health questions with EN/HI/MR localization, depth switching, and glossary support via server-side Gemini AI |
| **Medicine & QR Guide** | Photo/text/QR medicine education explaining purpose, common usage considerations, and safety reminders via server-side AI |
| **Symptom Logger & Timeline** | Track symptoms over time with keyword-based links highlighting related regions in the 3D body (clearly separated from diagnoses) |
| **Daily Wellness Tracker** | Log water, sleep, activity, mood, and personal reminders |
| **Affordable Nutrition & Family** | Practical everyday Indian food guide, meal logging with AI nutrition estimates, and separate profiles for family members |
| **Lab Reports & AI OCR** | Upload lab report images to extract values with AI, verify manually, and connect findings to related organs |
| **Learning Centre & Quizzes** | Short bite-sized organ lessons and knowledge checks |
| **Doctor Report PDF** | Printable consultation summary compiling saved symptoms, notes, and tracked history to take to a clinic visit |
| **Care Finder & Settings** | Local settings, language switch, dark theme, reduced-motion preference, and clinic/emergency guidance |

---

## Real 3D Asset Verification & Honest Limitations

SwaDeh AI builds on verified, open-licensed anatomical geometry—and clearly documents what the source models include and what they group together:

- **Included as real separate 3D meshes:**
  - **Female model (`anatomy-female.glb`):** **133 meshes** (full body skin, skeleton, muscles, organs, major vessels, nerves, and female reproductive anatomy)
  - **Male model (`anatomy-male.glb`):** **128 meshes** (full body skin, skeleton, muscles, organs, major vessels, nerves, and male reproductive anatomy)
  - **Joint anchor points:** **12 anchors** (shoulders, elbows, wrists, hips, knees, ankles)
- **Runtime realism pipeline:** Because the source GLBs ship with zero baked materials and zero UV maps, SwaDeh AI assigns each structure's authentic anatomical hex color from `open-anatomy-3d`, computes fast box-projected UVs on load, and applies procedural PBR textures for muscle striations, trabecular bone grain, cortical brain folds, and lung lobules.
- **Not individually split in source GLB v0.1.0** (transparently marked in-app as **Region-Mapped / Inside larger mesh**):
  - Individual finger phalanges, individual toe bones, heel bone (calcaneus), and plantar arch (grouped inside the whole hand/foot skeleton & muscle meshes)
  - Outer/inner ear canals, nasal cartilage, thyroid gland, individual brain lobes, facial expression muscles, and peripheral limb nerve trunks beyond the spinal cord and cranial nerves
- **2D Reference Plates:** The optional 2D photographs end at the knees; the **3D Explore** viewer covers the full body from head to toes.

---

## Safety & Privacy Architecture

- **Emergency Detection (`src/services/safetyEngine.ts`):** Screens user text and pain intensity (9–10/10) across English, Hindi, and Marathi for urgent warning signs (chest pressure, breathing trouble, stroke signs, severe bleeding, crisis language) and displays direct **112 / 108 / 14416** alerts.
- **Server-Side AI Proxy:** All Gemini API calls run exclusively through Express routes on the server (`server.ts`) using `process.env.GEMINI_API_KEY`. API keys are never exposed to the browser or requested in the UI.
- **Local Preview Storage:** User profiles, symptom history, reminders, meals, and preferences currently persist in browser `localStorage` (no external cloud database or remote authentication is connected yet).

---

## Architecture & Tech Stack

- **Frontend:** React 19, TypeScript, Vite 6, Tailwind CSS 3, Lucide Icons
- **3D Engine:** Three.js (`GLTFLoader`, `OrbitControls`, `MeshoptDecoder`, `RoomEnvironment`), `open-anatomy-3d`
- **Backend:** Express 5 (`server.ts`), `@google/genai` (server-side Gemini endpoints)
- **PWA Ready:** Service worker (`public/sw.js`) and web manifest (`public/manifest.json`) configured for fast updates without runtime-caching large `.glb` binaries

### Server API Endpoints

| Route | Purpose |
| :--- | :--- |
| `POST /api/ai/health-guide` | Multilingual plain-language health education assistant |
| `POST /api/ai/medicine` | Medicine label / QR educational explanation |
| `POST /api/ai/meal` | Indian meal nutrition estimation from text/photo |
| `POST /api/ai/extract-report` | Lab report OCR value extraction and structuring |

### Project Structure

```text
├── public/
│   ├── images/                # Hero, login, and optional 2D reference plates
│   ├── models/                # anatomy-female.glb (133 meshes) & anatomy-male.glb (128 meshes)
│   ├── manifest.json          # PWA metadata
│   └── sw.js                  # Service worker (skips large GLB caching)
├── src/
│   ├── components/            # Anatomy3DViewer, AuthOnboarding, shared UI primitives
│   ├── data/                  # anatomyCatalog, plainLanguageGuide, nutritionData, strings, types
│   ├── screens/               # Anatomy, Home, AI Guide, Symptoms, Tracker/Timeline, Nutrition/Family, Reports/Doctor, Finder/Settings
│   ├── services/              # aiClient, safetyEngine, speech (TTS), localStorage helpers
│   ├── utils/                 # anatomyTextures (procedural PBR + box-projected UVs)
│   └── App.tsx                # App shell, navigation, global state & voice playback
├── server.ts                  # Express 5 + Vite middleware + Gemini API routes
├── .env.example               # Required server environment variable template
└── package.json               # Scripts & dependencies
```

---

## Running Locally

### Prerequisites
- Node.js 18+ and npm
- A Gemini API key (optional for browsing 3D anatomy and tracking; required for live AI features)

### Setup

1. **Install dependencies:**
   ```bash
   npm install
   ```

2. **Configure environment variables:**
   Copy `.env.example` to `.env` and add your server-side key:
   ```env
   GEMINI_API_KEY=your_gemini_api_key_here
   PORT=3000
   ```

3. **Start the development server:**
   ```bash
   npm run dev
   ```
   Open `http://localhost:3000`.

### Available Scripts

| Command | Description |
| :--- | :--- |
| `npm run dev` | Runs Express + Vite development server via `tsx server.ts` |
| `npm run lint` | Type-checks the project (`tsc --noEmit`) |
| `npm run build` | Type-checks and creates the production client bundle (`vite build`) |
| `npm start` | Starts the production Express server (`node --import tsx server.ts`) |

---

## Credits & Attribution

- **3D Anatomy Models:** Anatomy: BodyParts3D © The Database Center for Life Science (CC BY 4.0); female organs: Human Reference Atlas 3D Reference Organs, HuBMAP (CC BY 4.0); female body: MakeHuman (CC0). Modified by [open-anatomy-3d](https://github.com/MervinR07/open-anatomy-3d), CC BY 4.0.
- **Medical Disclaimer:** SwaDeh AI is an educational and self-tracking tool. It does not provide medical diagnoses, prescriptions, or clinical advice, and it does not replace consultation with a qualified healthcare professional. In any emergency in India, call **112** or **108** immediately (mental health helpline **Tele-MANAS: 14416**).
