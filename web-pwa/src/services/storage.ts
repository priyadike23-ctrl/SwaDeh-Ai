import { AppState, AuthUser } from '../data/types';

const STORAGE_KEY = 'swadeh_ai_pwa_state_v1';
const SESSION_AI_KEY = 'swadeh_gemini_session_key';

export function todayKey(): string {
  const d = new Date();
  const y = d.getFullYear();
  const m = String(d.getMonth() + 1).padStart(2, '0');
  const day = String(d.getDate()).padStart(2, '0');
  return `${y}-${m}-${day}`;
}

export function createDefaultState(authUser: AuthUser | null = null): AppState {
  return {
    authUser,
    onboardingDone: false,
    darkTheme: false,
    reducedMotion: false,
    language: 'EN',
    learningMode: 'EVERYDAY',
    explanationDepth: 'BASIC',
    profile: {
      displayName: authUser?.name || 'SwaDeh Member',
      ageGroup: 'Adult (18-59)',
      bloodGroup: '',
      language: 'EN',
      learningMode: 'EVERYDAY',
      waterGoalMl: 2500,
      sleepGoalHours: 7.5,
      activityGoalMin: 40,
      existingConditions: '',
      allergies: '',
      dpdpConsentAccepted: true,
    },
    symptoms: [],
    dailyLogs: [],
    reports: [],
    learningProgress: [],
    reminders: [
      {
        id: 'rem_water',
        title: 'Drink a glass of clean water',
        category: 'Hydration',
        timeLabel: '10:00 AM',
        frequency: 'Daily',
        enabled: true,
      },
      {
        id: 'rem_walk',
        title: 'Evening 20-minute walk',
        category: 'Activity',
        timeLabel: '06:30 PM',
        frequency: 'Daily',
        enabled: true,
      },
    ],
    doctorVisits: [],
    familyMembers: [],
    mealLogs: [],
    aiContextConfig: {
      includeSymptomHistory: false,
      includeDailyObservations: false,
      includeMedicalReports: false,
      includeProfileBasics: false,
      include3dOrganFocus: true,
    },
    selectedOrganId: 'heart',
    selectedFamilyMemberId: '',
  };
}

export function loadState(): AppState {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (!raw) return createDefaultState(null);
    const parsed = JSON.parse(raw) as Partial<AppState>;
    const defaults = createDefaultState(parsed.authUser || null);
    return {
      ...defaults,
      ...parsed,
      profile: { ...defaults.profile, ...(parsed.profile || {}) },
      aiContextConfig: { ...defaults.aiContextConfig, ...(parsed.aiContextConfig || {}) },
    };
  } catch {
    return createDefaultState(null);
  }
}

export function saveState(state: AppState): void {
  try {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
  } catch {
    // Ignore storage quota issues gracefully
  }
}

export function clearAllSavedData(): void {
  try {
    localStorage.removeItem(STORAGE_KEY);
    sessionStorage.removeItem(SESSION_AI_KEY);
  } catch {
    // Ignore
  }
}

export function getSessionGeminiKey(): string {
  const envKey = (import.meta.env.VITE_GEMINI_API_KEY as string | undefined)?.trim();
  if (envKey) return envKey;
  try {
    return sessionStorage.getItem(SESSION_AI_KEY)?.trim() || '';
  } catch {
    return '';
  }
}

export function setSessionGeminiKey(key: string): void {
  try {
    if (key.trim()) sessionStorage.setItem(SESSION_AI_KEY, key.trim());
    else sessionStorage.removeItem(SESSION_AI_KEY);
  } catch {
    // Ignore
  }
}

export function buildDemoData(today: string) {
  const now = Date.now();
  const yesterday = new Date(Date.now() - 86400000);
  const yKey = `${yesterday.getFullYear()}-${String(yesterday.getMonth() + 1).padStart(2, '0')}-${String(yesterday.getDate()).padStart(2, '0')}`;
  return {
    symptoms: [
      {
        id: 'demo_sym_1',
        organId: 'brain',
        category: 'Headache',
        description: 'Mild evening pressure after screen work (DEMO)',
        discomfortType: 'Staying the same',
        startedDate: today,
        durationText: 'Today',
        frequency: 'Sometimes',
        severity: 4,
        triggers: 'Short sleep',
        observations: 'Improved after water & rest',
        emergencyFlag: false,
        aiSummary: 'Routine observation — hydrate & rest eyes.',
        sampleData: true,
        createdAt: now - 3600000,
      },
      {
        id: 'demo_sym_2',
        organId: 'stomach',
        category: 'Digestive discomfort',
        description: 'Mild acidity after late spicy dinner (DEMO)',
        discomfortType: 'Getting better',
        startedDate: yKey,
        durationText: '1–3 days ago',
        frequency: 'First time',
        severity: 3,
        triggers: 'Late meal',
        observations: 'Better after chaas',
        emergencyFlag: false,
        aiSummary: 'Light home meals and timely dinner help.',
        sampleData: true,
        createdAt: now - 86400000,
      },
    ],
    dailyLogs: [
      {
        id: `log_${today}`,
        dateKey: today,
        waterMl: 2000,
        sleepHours: 7,
        activityMinutes: 35,
        mealsNote: 'Dal, roti, palak sabzi, curd',
        stressLevel: 2,
        mood: 'Good',
        energyLevel: 4,
        notes: 'Demo wellness entry',
        sampleData: true,
        updatedAt: now,
      },
      {
        id: `log_${yKey}`,
        dateKey: yKey,
        waterMl: 1750,
        sleepHours: 6.5,
        activityMinutes: 25,
        mealsNote: 'Poha, chana chaat, khichdi',
        stressLevel: 3,
        mood: 'Balanced',
        energyLevel: 3,
        notes: 'Demo wellness entry',
        sampleData: true,
        updatedAt: now - 86400000,
      },
    ],
    reports: [
      {
        id: 'demo_rep_1',
        title: 'Annual Basic Health Panel (DEMO)',
        reportDate: today,
        labName: 'Sample Diagnostic Lab',
        sourceType: 'MANUAL' as const,
        testsText: 'Hemoglobin: 12.8 g/dL | HbA1c: 5.5% | TSH: 2.3 mIU/L | Creatinine: 0.8 mg/dL',
        mappedOrganId: 'heart',
        aiExplanation: 'Demo summary: Review printed reference ranges on your lab report with a qualified doctor.',
        userVerified: true,
        sampleData: true,
        createdAt: now - 7200000,
      },
    ],
    familyMembers: [
      {
        id: 'demo_fam_1',
        name: 'Aai (Mother)',
        relationship: 'Mother',
        ageGroup: 'Senior (60+)',
        dietPreference: 'Vegetarian',
        notes: 'Prefers warm dal, ragi porridge, curd',
        consentConfirmed: true,
        createdAt: now - 100000,
      },
    ],
    mealLogs: [
      {
        id: 'demo_meal_1',
        dateKey: today,
        mealType: 'Lunch',
        familyMemberId: '',
        familyMemberName: 'Self',
        foodText: '2 roti, moong dal, palak sabzi, fresh curd',
        sourceType: 'TEXT' as const,
        estimatedProteinG: 18,
        estimatedCarbsG: 56,
        estimatedFiberG: 10,
        estimatedCalories: 420,
        nutrientsSummary: 'Protein, Iron, Calcium, Fiber',
        aiExplanation: 'Balanced everyday home meal giving steady energy and gut-friendly curd.',
        affordableSuggestions: 'Add a squeeze of lemon on dal or 1 local guava.',
        createdAt: now - 1800000,
      },
    ],
  };
}
