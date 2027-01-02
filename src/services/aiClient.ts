import {
  AppLanguage,
  ExplanationDepth,
  MedicalKnowledgeEntry,
  MedicineGuideInfo,
  StructuredAiResponse,
} from '../data/types';
import { retrieveKnowledge } from '../data/knowledgeBase';
import { cleanReadableHealthText } from '../data/strings';

export interface AiCallResult<T> {
  data: T | null;
  error?: string;
}

export interface MealAiEstimate {
  foodSummary: string;
  estimatedCalories: number;
  estimatedProteinG: number;
  estimatedCarbsG: number;
  estimatedFiberG: number;
  nutrientsContained: string[];
  affordableVarietySuggestions: string[];
  ageNote: string;
  safetyNote: string;
}

export interface ReportExtractionResult {
  testsText: string;
  aiExplanation: string;
}

export async function askHealthGuide(params: {
  question: string;
  lang: AppLanguage;
  depth: ExplanationDepth;
  contextBlock?: string;
  selectedOrganId?: string | null;
}): Promise<{
  response: StructuredAiResponse | null;
  retrieved: MedicalKnowledgeEntry[];
  error?: string;
}> {
  const retrieved = retrieveKnowledge(params.question, params.selectedOrganId, 4);

  try {
    const res = await fetch('/api/ai/health-guide', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        question: params.question,
        lang: params.lang,
        depth: params.depth,
        contextBlock: params.contextBlock || '',
        referenceFacts: retrieved.map((r) => ({
          id: r.id,
          organization: r.organization,
          verifiedSummary: r.verifiedSummary,
        })),
      }),
    });

    const payload = await res.json().catch(() => ({}));
    if (!res.ok) {
      return {
        response: null,
        retrieved,
        error: typeof payload?.error === 'string' ? payload.error : `Request failed (${res.status}).`,
      };
    }

    const validOrgans = new Set([
      'brain',
      'thyroid',
      'heart',
      'lungs',
      'liver',
      'stomach',
      'pancreas',
      'kidneys',
      'intestines',
      'bladder',
    ]);
    const cleanArr = (v: unknown) =>
      Array.isArray(v) ? v.map((x) => cleanReadableHealthText(String(x))).filter(Boolean) : [];

    return {
      response: {
        plainSummary: cleanReadableHealthText(String(payload.plainSummary || '')),
        confirmedFacts: retrieved.map((r) => ({ statement: r.verifiedSummary, sourceId: r.id })),
        possibleExplanations: Array.isArray(payload.possibleExplanations)
          ? payload.possibleExplanations.map((x: { title?: string; explanation?: string }) => ({
              title: cleanReadableHealthText(String(x?.title || '')),
              explanation: cleanReadableHealthText(String(x?.explanation || '')),
            }))
          : [],
        selfCareSteps: cleanArr(payload.selfCareSteps),
        whenToSeeDoctor: cleanReadableHealthText(String(payload.whenToSeeDoctor || '')),
        warningSigns: cleanArr(payload.warningSigns),
        glossaryTerms: Array.isArray(payload.glossaryTerms)
          ? payload.glossaryTerms.map((g: { term?: string; meaning?: string }) => ({
              term: cleanReadableHealthText(String(g?.term || '')),
              meaning: cleanReadableHealthText(String(g?.meaning || '')),
            }))
          : [],
        learnMoreText: cleanReadableHealthText(String(payload.learnMoreText || '')),
        doctorQuestions: cleanArr(payload.doctorQuestions),
        followUpSuggestions: cleanArr(payload.followUpSuggestions),
        relatedOrgans: Array.isArray(payload.relatedOrgans)
          ? payload.relatedOrgans
              .map((o: string) => String(o).toLowerCase())
              .filter((o: string) => validOrgans.has(o))
              .slice(0, 3)
          : retrieved.flatMap((r) => r.organIds).slice(0, 2),
        citationIds: retrieved.map((r) => r.id),
        contextLinks: [],
        safetyBannerNote: cleanReadableHealthText(
          String(payload.safetyBannerNote || 'Educational only — consult a doctor for medical advice.')
        ),
      },
      retrieved,
    };
  } catch {
    return {
      response: null,
      retrieved,
      error: 'Network error reaching the AI Health Guide. Please try again.',
    };
  }
}

export async function analyzeMedicine(
  query: string,
  scannedCode: string,
  lang: AppLanguage,
  imageDataUrl?: string | null
): Promise<AiCallResult<MedicineGuideInfo>> {
  try {
    const res = await fetch('/api/ai/medicine', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        query: query.trim(),
        scannedCode: scannedCode.trim(),
        lang,
        imageDataUrl: imageDataUrl || null,
      }),
    });
    const parsed = await res.json().catch(() => ({}));
    if (!res.ok) {
      return {
        data: null,
        error: typeof parsed?.error === 'string' ? parsed.error : `Unable to explain medicine (${res.status}).`,
      };
    }
    return {
      data: {
        medicineName: String(parsed.medicineName || query || scannedCode || 'Medicine'),
        activeIngredient: String(parsed.activeIngredient || ''),
        category: String(parsed.category || ''),
        scannedCode,
        usesAndSymptoms: Array.isArray(parsed.usesAndSymptoms) ? parsed.usesAndSymptoms.map(String) : [],
        howItWorks: String(parsed.howItWorks || ''),
        whenToTake: Array.isArray(parsed.whenToTake) ? parsed.whenToTake.map(String) : [],
        expectedResults: String(parsed.expectedResults || ''),
        sideEffects: Array.isArray(parsed.sideEffects) ? parsed.sideEffects.map(String) : [],
        precautionsAndAvoid: Array.isArray(parsed.precautionsAndAvoid) ? parsed.precautionsAndAvoid.map(String) : [],
        warningSigns: Array.isArray(parsed.warningSigns) ? parsed.warningSigns.map(String) : [],
        pharmacistQuestions: Array.isArray(parsed.pharmacistQuestions) ? parsed.pharmacistQuestions.map(String) : [],
        relatedOrgans: Array.isArray(parsed.relatedOrgans) ? parsed.relatedOrgans.map(String).slice(0, 3) : ['stomach', 'liver'],
        safetyNote: String(parsed.safetyNote || ''),
        isLiveAi: true,
      },
    };
  } catch {
    return { data: null, error: 'Network error while analyzing medicine.' };
  }
}

export async function analyzeMealWithAi(params: {
  foodText: string;
  mealType: string;
  ageGroup: string;
  dietPreference: string;
  lang: AppLanguage;
  imageDataUrl?: string | null;
}): Promise<AiCallResult<MealAiEstimate>> {
  try {
    const res = await fetch('/api/ai/meal', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        foodText: params.foodText.trim(),
        mealType: params.mealType,
        ageGroup: params.ageGroup,
        dietPreference: params.dietPreference,
        lang: params.lang,
        imageDataUrl: params.imageDataUrl || null,
      }),
    });
    const parsed = await res.json().catch(() => ({}));
    if (!res.ok) {
      return {
        data: null,
        error: typeof parsed?.error === 'string' ? parsed.error : `Unable to analyze meal (${res.status}).`,
      };
    }
    return {
      data: {
        foodSummary: String(parsed.foodSummary || params.foodText || 'Home Meal'),
        estimatedCalories: Number(parsed.estimatedCalories) || 0,
        estimatedProteinG: Number(parsed.estimatedProteinG) || 0,
        estimatedCarbsG: Number(parsed.estimatedCarbsG) || 0,
        estimatedFiberG: Number(parsed.estimatedFiberG) || 0,
        nutrientsContained: Array.isArray(parsed.nutrientsContained) ? parsed.nutrientsContained.map(String) : [],
        affordableVarietySuggestions: Array.isArray(parsed.affordableVarietySuggestions)
          ? parsed.affordableVarietySuggestions.map(String)
          : [],
        ageNote: String(parsed.ageNote || ''),
        safetyNote: String(parsed.safetyNote || ''),
      },
    };
  } catch {
    return { data: null, error: 'Network error while analyzing meal.' };
  }
}

export async function extractReportFromPhoto(
  imageDataUrl: string,
  lang: AppLanguage
): Promise<AiCallResult<ReportExtractionResult>> {
  try {
    const res = await fetch('/api/ai/extract-report', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ imageDataUrl, lang }),
    });
    const parsed = await res.json().catch(() => ({}));
    if (!res.ok) {
      return {
        data: null,
        error: typeof parsed?.error === 'string' ? parsed.error : `Unable to extract report (${res.status}).`,
      };
    }
    return {
      data: {
        testsText: String(parsed.testsText || ''),
        aiExplanation: String(parsed.aiExplanation || ''),
      },
    };
  } catch {
    return { data: null, error: 'Network error while reading report image.' };
  }
}
