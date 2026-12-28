<div align="center">

# 🩺 SwaDeh AI

**Understand your body simply. Stay safe every day.**

*A safety-first, multilingual, affordable health education companion built for everyday Indian families — available as both a **Native Android App (Kotlin + Jetpack Compose)** and an **Installable Mobile-First Web App / PWA (React + TypeScript + Tailwind CSS)**.*

![Platform](https://img.shields.io/badge/Android-Kotlin%20%2B%20Jetpack%20Compose-3DDC84?logo=android&logoColor=white)
![Platform](https://img.shields.io/badge/Web%20PWA-React%2019%20%2B%20Tailwind%20CSS-38BDF8?logo=react&logoColor=white)
![Languages](https://img.shields.io/badge/Languages-English%20%7C%20%E0%A4%B9%E0%A4%BF%E0%A4%A8%E0%A5%8D%E0%A4%A6%E0%A5%80%20%7C%20%E0%A4%AE%E0%A4%B0%E0%A4%BE%E0%A4%A0%E0%A5%80-F59E0B)
![AI](https://img.shields.io/badge/AI-Gemini%20%2B%20Verified%20Fallbacks-175CD3)
![Safety](https://img.shields.io/badge/Safety-Deterministic%20Red--Flag%20Engine-DC2626)

> **Core Principle:** *"Good health understanding should not be complicated or expensive."*

</div>

---

## 📌 Table of Contents

1. [The Problem We Solve](#-the-problem-we-solve)
2. [Why SwaDeh AI Stands Out (Winning Differentiators)](#-why-swadeh-ai-stands-out)
3. [Complete Feature Matrix](#-complete-feature-matrix)
4. [High-Level System Architecture](#-high-level-system-architecture)
5. [Every System Workflow — Explained Simply](#-every-system-workflow--explained-simply)
   - [1. Auth, Direct Preview & Onboarding Flow](#1-auth-direct-preview--onboarding-flow)
   - [2. Interactive 4-Angle Anatomy Explorer Flow](#2-interactive-4-angle-anatomy-explorer-flow)
   - [3. Deterministic Safety & Emergency Screening Flow](#3-deterministic-safety--emergency-screening-flow)
   - [4. Simple-First AI Health Guide Flow](#4-simple-first-ai-health-guide-flow)
   - [5. Medicine Identification & QR/Barcode Flow](#5-medicine-identification--qrbarcode-flow)
   - [6. 4-Question Symptom Check-In → AI Handoff Flow](#6-4-question-symptom-check-in--ai-handoff-flow)
   - [7. Affordable Indian Nutrition & Family Profiles Flow](#7-affordable-indian-nutrition--family-profiles-flow)
   - [8. Lab Report Auto-Mapping to Body Organs Flow](#8-lab-report-auto-mapping-to-body-organs-flow)
   - [9. Doctor Visit Summary (PDF) Flow](#9-doctor-visit-summary-pdf-flow)
   - [10. Multilingual, Voice & Accessibility Flow](#10-multilingual-voice--accessibility-flow)
   - [11. Privacy, Consent & Data Control Flow](#11-privacy-consent--data-control-flow)
   - [12. PWA Offline & Home Screen Install Flow](#12-pwa-offline--home-screen-install-flow)
6. [Tech Stack (Dual Platform)](#-tech-stack-dual-platform)
7. [Project Structure](#-project-structure)
8. [How to Run Locally](#-how-to-run-locally)
9. [2-Minute Demo Script for Judges](#-2-minute-demo-script-for-judges)
10. [Safety & Medical Disclaimer](#-safety--medical-disclaimer)

---

## 🎯 The Problem We Solve

Ordinary middle-class families, elderly parents, and citizens with limited medical training face four everyday barriers:

1. **Confusing Medical Language:** Health apps and search results overwhelm users with long English textbook paragraphs full of jargon.
2. **Language Gaps:** Even when app menus switch languages, the actual health advice often stays in English.
3. **Unsafe AI Guessing:** Generic chatbots jump straight into long answers without reliably screening emergency warning signs first.
4. **Expensive Default Advice:** Many wellness platforms recommend imported foods, costly supplements, or unnecessary tests instead of practical everyday Indian foods and affordable public healthcare.

**SwaDeh AI** bridges this gap by combining **visual body exploration**, **deterministic safety-first screening**, **verified public-health grounding**, **100% EN / HI / MR simplicity**, **budget-friendly Indian nutrition**, and **ready-to-print doctor visit summaries** in one calm, accessible app.

---

## 🏆 Why SwaDeh AI Stands Out

| Pillar | What Typical Health Apps Do | How SwaDeh AI Does It Better |
|---|---|---|
| **Language** | Translate buttons only; AI replies stay in English | Full **English, Hindi (हिन्दी), and Marathi (मराठी)** across screens, symptoms, precautions, AI replies, medicine guides, and voice read-aloud |
| **Clarity** | Walls of technical medical text | **Simple-First 5-Part Format:** 2–3 easy sentences → short possibilities → practical steps → when to see a doctor → safety note, with instant **Basic / Detailed / Learning** switching |
| **Safety** | Rely on LLM prompts alone for emergencies | **Rule-based Safety Engine runs BEFORE any AI call** in EN/HI/MR and surfaces instant **112 / 108 / Tele-MANAS 14416** call buttons |
| **Visual Body** | Flat text lists or abstract cartoons | **Interactive 4-Angle Anatomy (Front, R-Side, Back, L-Side)** with 10 organs, color-coded symptom pins, precautions, avoid lists, and pain check-in |
| **Affordability** | Expensive supplements & imported meal plans | **9 Everyday Indian Staples** (Dal, Chana, Sprouts, Seasonal Veg, Local Fruits, Ragi, Milk, Curd, Eggs) + **PHC & Jan Aushadhi Kendra** finder |
| **Privacy & Trust** | Silent background data collection | **Zero hidden sharing** — explicit opt-in checkboxes decide what context goes to AI, no hardcoded API keys, one-tap JSON export & Delete All |
| **Honest Resilience** | Break completely when offline or without API keys | **Graceful offline/fallback mode** serves verified public-health summaries (WHO, NHS, MedlinePlus, ICMR, NIN India) without faking live AI |

---

## ✅ Complete Feature Matrix

- **Auth & Quick Entry:** Sign In, Sign Up, and **Direct Local Preview** for instant exploration without mandatory cloud setup.
- **3-Step Onboarding:** Language picker (EN/HI/MR), Experience Level (`Basic`, `Family`, `Detailed`), and Safety/Privacy consent.
- **Home Dashboard:** Personalized greeting, photorealistic **Explore My Body** hero card, 2×2 quick actions, today's water/sleep/activity progress bars, and optional **Load Demo Data** button.
- **Interactive 4-Angle Anatomy Explorer:** Swipe/tap rotation across Front, Right Side, Back, and Left Side views; zoom/reset controls; 10 mapped organs (`Brain`, `Heart`, `Lungs`, `Liver`, `Stomach`, `Kidneys`, `Pancreas`, `Intestines`, `Thyroid`, `Bladder`); live status pins (Info / Logged / Urgent); organ precautions, avoid list, warning signs, related lab reports, and quick pain check-in.
- **Simple-First AI Health Guide:** Structured answers, medical-word glossary, expandable verified facts, **Explain More / Explain Simply**, **Listen / Stop**, **Translate (EN ↔ HI ↔ MR)**, **Explore in 3D** chips, voice input, follow-up suggestions, and opt-in context sheet.
- **Medicine & QR/Barcode Guide:** Type a medicine name or snap/upload a pack or QR/barcode to view uses, how it works, when to take, expected effects, side effects, precautions, warning signs, and pharmacist questions.
- **4-Question Symptom Check-In:** Category grid + body organ selector + quick-tap timing, frequency, trend, and severity slider → instant safety summary + direct **Ask AI Guide** handoff.
- **Daily Wellness Tracker & Reminders:** Water steppers, sleep & activity sliders, mood chips, meal notes, and full reminders CRUD.
- **Health Timeline:** Filterable history of symptoms, daily logs, and lab reports with delete controls.
- **Affordable Nutrition & Family Profiles:** Separate member profiles (Self, Mother, Father, Child, Grandparent) with consent checkbox + text/voice/photo meal logging with non-diagnostic rough estimates and Indian food variety tips.
- **Medical Lab Reports:** Photo attach or manual entry with **automatic organ mapping** and direct link into the 3D body view.
- **Body Learning Centre:** Organ lessons (Basic vs Detailed toggle) and interactive quizzes with score tracking.
- **Doctor Visit Summary (PDF):** Aggregates symptoms, daily averages, verified lab reports, meals, and doctor questions over 7 / 30 / 90 days into a clean printable PDF.
- **Find Care Nearby:** One-tap Google Maps launchers for Government Hospitals / PHC, Jan Aushadhi Kendra (generic medicines), pharmacies, clinics, and diagnostic labs + India emergency dialers (`112`, `108`, `14416`).
- **Settings & Privacy:** Language, experience level, dark theme, reduced motion, profile & daily goals editor, session-only Gemini key (PWA), PWA Install button, Load Demo Data, Export JSON Backup, Delete All Data, and Sign Out.

---

## 🏗 High-Level System Architecture

```text
┌─────────────────────────────────────────────────────────────────────────┐
│                          USER INTERFACE LAYER                           │
│   Native Android (Kotlin + Jetpack Compose)   |   Web PWA (React 19 +   │
│   Material 3 • Navigation • Dark Mode         |   Tailwind CSS • 100dvh │
└───────────────────────────────────┬─────────────────────────────────────┘
                                    │
                                    ▼
┌─────────────────────────────────────────────────────────────────────────┐
│                 EXPERIENCE, LOCALIZATION & VOICE LAYER                  │
│   EN / HI / MR Strings  •  Basic / Family / Detailed  •  TTS + Voice    │
└───────────────────────────────────┬─────────────────────────────────────┘
                                    │
                                    ▼
┌─────────────────────────────────────────────────────────────────────────┐
│                  SAFETY & VERIFIED GROUNDING PIPELINE                   │
│                                                                         │
│   [User Input] ──► Deterministic SafetyEngine (EN/HI/MR + Severity)     │
│                          │                                              │
│                 ┌────────┴─────────┐                                    │
│                 │ Emergency?       │                                    │
│                 ▼                  ▼                                    │
│        YES: Instant Alert    NO: Knowledge Retrieval                    │
│        112 / 108 / 14416     (WHO • NHS • MedlinePlus • ICMR/NIN)       │
│        (Blocks AI guessing)        │                                    │
│                                    ▼                                    │
│                        Opt-in Context Builder                           │
│                 (Only user-checked logs/organs/labs)                    │
│                                    │                                    │
│                                    ▼                                    │
│                    Gemini AI  OR  Verified Offline Summary              │
└───────────────────────────────────┬─────────────────────────────────────┘
                                    │
                                    ▼
┌─────────────────────────────────────────────────────────────────────────┐
│                           DATA & EXPORT LAYER                           │
│  Android: DataStore + Firebase Firestore (Auth) + Native PDF Generator  │
│  Web PWA: localStorage + sessionStorage (AI key) + Service Worker +     │
│           @media print PDF + One-Tap JSON Export / Delete All           │
└─────────────────────────────────────────────────────────────────────────┘
```

---

## 🔄 Every System Workflow — Explained Simply

### 1. Auth, Direct Preview & Onboarding Flow
```text
App Launch
  ├─► Sign In / Sign Up (Email validation + password check)
  ├─► OR Direct Local Preview (instant access, no cloud setup needed)
  ▼
3-Step Onboarding
  Step 1: Pick Language (English / हिन्दी / मराठी)
  Step 2: Pick Mode (Basic [default] / Family / Detailed)
  Step 3: Read Safety Promise & tick consent checkbox
  ▼
Home Dashboard (persisted automatically across refreshes/restarts)
```
*Why it works well:* First-time users and judges can enter the entire app in one tap, while every preference immediately persists in `localStorage` (PWA) or `AuthPrefs` / Firestore (Android).

---

### 2. Interactive 4-Angle Anatomy Explorer Flow
```text
Home Hero ("Explore My Body") OR Bottom Tab ("My Body")
  ▼
Select View: [Front] [R-Side] [Back] [L-Side]  (Swipe left/right or tap pills)
  ▼
Zoom (+ / − / Reset) & Tap Organ Pin (color = Info | Logged | Urgent)
  ▼
Organ Card Loads in Selected Language:
  • Everyday / Detailed function + Read-Aloud button
  • Quick Symptom Chips + Pain Slider (1–10)
  • Automatic Safety Screening (Pain ≥ 8 or red-flag words → 112/108 alert)
  • Pain 5–7 → Advises clinic visit + "Find Doctor" & "Doctor Report" buttons
  • Precautions, What to Avoid, Warning Signs, Related Lab Reports
  • Save directly to Symptoms & Doctor Visit Report
```
*Implementation:* Normalized `(nx, ny)` coordinates map every organ precisely on all 4 photorealistic body angles (`body_front.jpg`, `body_right.jpg`, `body_back.jpg`, `body_left.jpg`), implemented in `InteractiveBodyCanvas.kt` (Android) and `AnatomyScreen.tsx` (Web PWA).

---

### 3. Deterministic Safety & Emergency Screening Flow
```text
ANY user input (Symptom Check-In, Anatomy Pain Slider, AI Guide Question)
  ▼
SafetyEngine checks BEFORE calling AI:
  • Multilingual regex rules (EN / HI / MR) for:
      - Severe chest pain / heart attack warning
      - Severe breathing difficulty / choking
      - Stroke signs (face droop, arm weakness, slurred speech)
      - Sudden worst headache / loss of consciousness / seizure
      - Severe bleeding / poisoning / allergic throat swelling
      - Mental health crisis signals → Tele-MANAS 14416
  • Severity score >= 9 → EMERGENCY
  • Severity score 7–8 → URGENT_WARNING (prompt medical review)
  • Severity score 5–6 → PROMPT_REVIEW (monitor & book clinic visit)
  • Severity score 1–4 → ROUTINE (no red flags detected)
  ▼
If EMERGENCY: Immediate red banner with direct tel:112 / tel:108 / tel:14416
```
*Why judges love this:* Safety never depends on whether an LLM happens to behave or whether the internet is fast — critical emergencies are caught deterministically in milliseconds.

---

### 4. Simple-First AI Health Guide Flow
```text
User asks by typing, tapping a starter chip, or speaking via mic
  ▼
1. SafetyEngine screens the question first
  ▼
2. KnowledgeBase retrieves relevant entries (WHO, NHS, MedlinePlus, ICMR, NIN)
  ▼
3. Context Builder attaches ONLY items user toggled ON in "Logs" consent sheet
  ▼
4. Gemini API generates response in chosen language + depth (Basic/Detailed/Learning)
   (If no API key / offline → renders clean Verified Public-Health Summary instead)
  ▼
5. Response Card displays in Simple-First Order:
      ① Main Answer (2–3 easy sentences)
      ② Medical Words Made Simple (plain glossary)
      ③ Possible Explanations (labeled "Not a diagnosis")
      ④ Practical Precautions / What You Can Do
      ⑤ When to Consult a Doctor + Warning Signs
      ⑥ Expandable Facts, Learn More & Trusted Source Links
      ⑦ One-Tap Actions: Listen | Explain More | Explain Simply | Translate | Explore in 3D
```
*No raw clutter:* Helper `cleanReadableHealthText()` strips internal reference IDs and markdown symbols so elderly and non-technical users always see calm, readable text.

---

### 5. Medicine Identification & QR/Barcode Flow
```text
AI Guide → Switch to "Medicine & QR" Tab
  ▼
Option A: Snap / upload pack photo or QR/barcode
          • Web PWA: Native BarcodeDetector API (when supported by browser)
          • Android: ML Kit Barcode Scanning (MedicineBarcodeHelper.kt)
Option B: Type or speak medicine name (e.g., Paracetamol, Cetirizine, ORS)
  ▼
Generates Educational Medicine Guide Card (in EN / HI / MR):
  • Active ingredient & category
  • Uses & symptoms it addresses
  • How it works in simple terms
  • When & how it is generally taken
  • Side effects, precautions, warning signs & pharmacist questions
  • Related 3D body organ links + Read-Aloud button
```
*Safety guard:* Explicitly reminds users never to start, stop, or change prescription doses without consulting a doctor or pharmacist.

---

### 6. 4-Question Symptom Check-In → AI Handoff Flow
```text
Step 1: Pick symptom category (2×4 grid) + body organ chip
  ▼
Step 2: Answer 4 quick-tap questions (no intimidating long forms!)
        1. When did it start?
        2. How often does it happen?
        3. Is it getting better or worse?
        4. How strong does it feel? (1–10 slider)
        + Optional short note in own words
  ▼
Step 3: Safe Summary Screen
        • Deterministic safety banner + "What you reported" summary
        • Read-Aloud guidance + "Explore in 3D" button
        • "Ask AI Guide" button → automatically switches to AI Guide & sends
          a formatted question in the user's selected language!
```

---

### 7. Affordable Indian Nutrition & Family Profiles Flow
```text
Family Profiles
  • Add members (Mother, Father, Child, Grandparent, Spouse)
  • Capture Age Group, Diet (Veg / Egg / Non-Veg), Notes & Consent
  ▼
Affordable Nutrition Screen
  • Switch active member chip (Self / Aai / Child...)
  • Log meal via Text, Voice Mic, or Meal Photo
  • Live Non-Diagnostic Estimator computes rough kcal / protein / carbs / fiber
    & suggests low-cost Indian pairings (e.g., add lemon on dal, curd, guava)
  • Browse 9 Everyday Indian Staples Card Library in EN/HI/MR:
      Dal • Chana • Sprouts • Seasonal Vegetables • Local Fruits
      Ragi (Nachni) • Milk • Curd/Buttermilk • Eggs (optional)
  • Budget Care Tip highlights PHC & Jan Aushadhi Kendra over costly supplements
```

---

### 8. Lab Report Auto-Mapping to Body Organs Flow
```text
Lab Reports Screen → Attach Photo OR Enter Values Manually
  ▼
matchLabOrgan() automatically connects biomarkers to the right 3D organ:
  • HbA1c / glucose / sugar / insulin     ──► Pancreas
  • TSH / T3 / T4 / thyroid               ──► Thyroid
  • Creatinine / eGFR / urea / urine      ──► Kidneys
  • ALT / AST / SGPT / SGOT / bilirubin   ──► Liver
  • Hemoglobin / Hb / CBC / lipid / BP    ──► Heart
  • Other values                          ──► Brain / General
  ▼
User confirms verification checkbox ("matched against printed report")
  ▼
Report appears inside BOTH Lab Reports AND that organ's 3D Explorer panel!
```

---

### 9. Doctor Visit Summary (PDF) Flow
```text
Doctor Visit Report Screen
  ▼
Select Time Window: [7 days] [30 days] [90 days]
Add Main Concern & Questions for your Doctor
  ▼
Live Aggregation Preview:
  • Patient profile, conditions & allergies
  • Average water intake & sleep duration
  • Recorded symptoms with organ & severity
  • Lab reports & recent logged meals
  • Questions list & clear "Patient-prepared — not a diagnosis" footer
  ▼
Save Visit Record  OR  Export / Print PDF
  • Android: Native multi-page PDF via DoctorPdfGenerator.kt
  • Web PWA: Clean @media print stylesheet hides nav/buttons → Save as PDF
```

---

### 10. Multilingual, Voice & Accessibility Flow
```text
Header Language Toggle (EN ↔ HI ↔ MR) OR Settings OR AI Guide Bar
  ▼
Updates global state → persists automatically across reloads
  ▼
Every screen updates simultaneously:
  • Navigation labels, forms, buttons, placeholders & safety alerts
  • Organ names, precautions, avoid lists & quiz questions
  • AI Guide output language & Speech Synthesis voice tag (en-IN / hi-IN / mr-IN)
  • Speech Recognition dictation locale tag matches chosen language
  ▼
Accessibility built-in:
  • Dark Mode + Reduced Motion toggle
  • Minimum 44px (Web) / 48dp (Android) touch targets
  • Proper semantic labels, focus rings & high-contrast clinical palette
```

---

### 11. Privacy, Consent & Data Control Flow
```text
1. Zero Hardcoded API Keys
   • Android: Firebase AI Logic (no embedded client key)
   • Web PWA: Optional VITE_GEMINI_API_KEY env var OR sessionStorage-only key
              entered in Settings (automatically cleared when tab closes)
2. Explicit AI Context Consent Sheet
   • Users individually toggle: Symptoms, Daily Logs, Verified Labs,
     Profile Basics, and 3D Organ Focus before sending context to AI
3. Cloud Rules & Local Ownership
   • Android Firestore rules enforce authenticated per-user access
   • Web PWA stores records locally on device with one-tap:
       - Export My Data (JSON download)
       - Delete All Local Data (two-step confirmation)
```

---

### 12. PWA Offline & Home Screen Install Flow
```text
Browser visits web-pwa
  ▼
manifest.json enables standalone app launch + shortcuts (My Body, AI Guide, Symptoms)
  ▼
main.tsx registers /sw.js Service Worker on page load:
  • Install event pre-caches shell + all 7 anatomy/hero images + app icon
  • Navigation requests: Network-first with cached index.html fallback
  • Static assets: Cache-first for fast mobile loading even on weak networks
  ▼
beforeinstallprompt triggers a native "Add to Home Screen (Install App)" button
inside More Hub & Settings (plus iOS Safari Share → Add to Home Screen instructions)
```

---

## 🛠 Tech Stack (Dual Platform)

| Layer | Native Android App (`/app`) | Web App / PWA (`/web-pwa`) |
|---|---|---|
| **Language** | Kotlin | TypeScript 5.8 (strict) |
| **UI Framework** | Jetpack Compose + Material Design 3 | React 19 + Tailwind CSS 3.4 |
| **Build Tool** | Gradle (Kotlin DSL) | Vite 6.4 |
| **Icons** | Material Symbols / Icons | `lucide-react` |
| **Fonts** | Local bundled typography | `Plus Jakarta Sans` + `Noto Sans Devanagari` |
| **AI Integration** | Firebase AI Logic (`GeminiAiService.kt`) | Gemini REST API + verified offline summary fallback |
| **QR / Barcode** | ML Kit (`MedicineBarcodeHelper.kt`) | Browser `BarcodeDetector` API + photo upload |
| **Voice / TTS** | Android `TextToSpeech` + Voice Input | Web Speech API (`speechSynthesis` + `SpeechRecognition`) |
| **Storage** | Firebase Firestore + DataStore/Prefs | `localStorage` + `sessionStorage` (optional API key) |
| **PDF Export** | Android `PdfDocument` (`DoctorPdfGenerator.kt`) | CSS `@media print` clean PDF layout |
| **Offline / Install** | Native APK | `manifest.json` + Service Worker (`sw.js`) |

---

## 📁 Project Structure

```text
.
├── README.md                          # Master documentation & system workflows (this file)
├── metadata.json                      # AI Studio app metadata
├── firebase.json / firestore.rules    # Firebase config & per-user security rules
├── app/                               # Native Android App (Kotlin + Jetpack Compose)
│   └── src/main/java/com/example/
│       ├── MainActivity.kt
│       ├── core/                      # SafetyEngine, GeminiAiService, AuthHelper,
│       │                              # DoctorPdfGenerator, MedicineBarcodeHelper, ViewModel
│       ├── data/                      # Models, AiGuideStrings, AnatomyCatalog,
│       │                              # AnatomyGuidanceCatalog, FamilyNutritionModels,
│       │                              # MedicalKnowledgeBase, MedicineModels, Localization
│       └── ui/
│           ├── theme/
│           ├── components/
│           └── screens/               # Dashboard, InteractiveBodyCanvas, AnatomyExplorer,
│                                      # AiCompanion, AiResponseCards, MedicineGuidePanel,
│                                      # Symptom, Tracker, Timeline, Nutrition, FamilyProfiles,
│                                      # Reports, LearningCentre, DoctorReport, Finder, More
└── web-pwa/                           # Standalone Installable Mobile-First Web PWA
    ├── index.html                     # Viewport, PWA meta tags & Devanagari/Sans fonts
    ├── package.json
    ├── vite.config.ts
    ├── tailwind.config.js
    ├── public/
    │   ├── manifest.json              # Standalone PWA manifest + app shortcuts
    │   ├── sw.js                      # Offline-capable service worker
    │   ├── icons/app-icon.jpg
    │   └── images/                    # body_front/back/left/right, home_hero, welcome_hero,
    │                                  # learning_atlas
    └── src/
        ├── main.tsx                   # React root + service worker registration
        ├── App.tsx                    # Centered 440px phone frame, sticky header & 5-tab nav
        ├── index.css                  # 100dvh, safe-area padding, reduced motion & print CSS
        ├── components/
        │   ├── Ui.tsx                 # Card, Banners, Accordion, BottomSheet, Buttons
        │   └── AuthOnboarding.tsx     # Auth (Sign In/Up/Direct Preview) + 3-step Onboarding
        ├── data/
        │   ├── types.ts               # Shared TypeScript models
        │   ├── strings.ts             # Complete EN / HI / MR strings & text cleaner
        │   ├── anatomyData.ts         # 10 organs, 4-angle hotspots, precautions & quizzes
        │   ├── nutritionData.ts       # 9 affordable Indian staples & family constants
        │   └── knowledgeBase.ts       # Verified WHO/NHS/MedlinePlus/ICMR-NIN entries
        ├── services/
        │   ├── safetyEngine.ts        # Deterministic multilingual red-flag engine
        │   ├── aiClient.ts            # Gemini client + verified offline summary fallback
        │   ├── speech.ts              # Multilingual TTS read-aloud & voice dictation
        │   └── storage.ts             # localStorage state, session key & demo data builder
        └── screens/
            ├── HomeScreen.tsx
            ├── AnatomyScreen.tsx
            ├── AiGuideScreen.tsx
            ├── SymptomScreen.tsx
            ├── TrackerAndTimeline.tsx
            ├── NutritionFamilyScreens.tsx
            ├── ReportsLearningDoctorScreens.tsx
            └── MoreFinderSettingsScreens.tsx
```

---

## 🚀 How to Run Locally

### Option A: Web App / PWA (`web-pwa/`)

```bash
cd web-pwa
npm install
npm run dev
```

Open **`http://localhost:3000`** on your browser (resize or view on mobile for the full app-like experience).

To build a production bundle:

```bash
npm run build
npm run preview
```

**Optional Live Gemini AI Setup (PWA):**
- **Build-time:** Add `VITE_GEMINI_API_KEY=your_key_here` in a `.env` file inside `web-pwa/` (never commit `.env`).
- **Runtime (no rebuild):** Open **More → Settings → Live Gemini AI Key** and paste a key for the current browser tab session only.
- **Without a key:** Everything still works seamlessly using verified public-health summaries.

### Option B: Native Android App (`app/`)

1. Open the repository root in **Android Studio** (or build via Gradle wrapper).
2. Configure Firebase in your project for Firestore + AI Logic (or use **Local Preview** mode to test immediately).
3. Run:
   ```bash
   ./gradlew :app:assembleDebug
   ```

---

## 🎤 2-Minute Demo Script for Judges

1. **Instant Entry (10 sec):** Tap **Enter Directly (Local Preview)** → pick **हिन्दी / मराठी / English** → land on Home.
2. **Load Realistic Story (10 sec):** Tap **Load Demo** on Home to populate clearly labeled `DEMO` symptoms, daily logs, family member, meal, and blood panel.
3. **Interactive 4-Angle Body (25 sec):** Tap **Explore My Body** → swipe Front / Right / Back / Left → tap **Heart** or **Stomach** → drag pain slider to **9/10** to trigger the deterministic **112 / 108 Emergency Banner** instantly.
4. **Simple-First AI + Language Switch (30 sec):** Open **AI Guide** → tap a starter prompt → show the short plain answer, glossary, precautions, and warning signs → tap **Translate** to convert the whole reply to Hindi/Marathi → tap **Listen** for voice read-aloud → switch to **Medicine & QR** tab and explain *Paracetamol 500 mg*.
5. **Symptom → AI Handoff (15 sec):** Open **Check Symptom** → answer 4 quick taps → tap **Ask AI Guide** to jump directly into chat with full context.
6. **Inclusive Indian Impact + Doctor PDF (30 sec):** Open **Food & Meals** (9 everyday staples: Dal, Chana, Ragi, Curd…) → **Find Care** (PHC & Jan Aushadhi Kendra) → **Doctor Report PDF** → tap **Print / PDF** to export a clean doctor consultation sheet.

---

## ⚠️ Safety & Medical Disclaimer

**SwaDeh AI is strictly for health education, self-awareness, and doctor consultation preparation.**

- It **does not diagnose diseases**, **interpret tests as definitive medical findings**, or **prescribe/change medicines**.
- Dietary estimates from meal logs are rough educational approximations and never diagnose nutritional deficiencies.
- For medical emergencies in India, call **112** (Emergency) or **108** (Ambulance) immediately.
- For mental health crisis support in India, call **Tele-MANAS 14416** (24×7, toll-free).

---

<div align="center">

Built with care for accessible, multilingual, and affordable family health understanding.

**SwaDeh AI** — *Simple. Safe. Everyday.*

</div>
