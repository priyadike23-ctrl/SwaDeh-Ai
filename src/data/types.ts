export type AppLanguage = 'EN' | 'HI' | 'MR';

export type LearningMode = 'EVERYDAY' | 'FAMILY' | 'STUDENT';

export type ExplanationDepth = 'BASIC' | 'DETAILED' | 'LEARNING';

export type AnatomyLayer =
  | 'skin'
  | 'skeletal'
  | 'muscular'
  | 'nervous'
  | 'circulatory'
  | 'respiratory'
  | 'digestive'
  | 'urinary'
  | 'reproductive'
  | 'organs';

export type BodyRegionId =
  | 'head'
  | 'neck'
  | 'chest'
  | 'abdomen'
  | 'pelvis'
  | 'back'
  | 'upper_limbs'
  | 'lower_limbs';

export type FourDAnimationId =
  | 'heartbeat'
  | 'breathing'
  | 'circulation'
  | 'muscle'
  | 'joints'
  | 'digestion'
  | 'blinking'
  | 'neural';

export type VisualStyleMode = 'translucent' | 'cutaway' | 'natural' | 'xray';

export type AnatomyAssetStatus = 'glb_mesh' | 'glb_joint' | 'region_mapped';

export type AnatomySex = 'female' | 'male';

export type BodyAngle = 'FRONT' | 'RIGHT_SIDE' | 'BACK' | 'LEFT_SIDE';

export type ScreenId =
  | 'home'
  | 'anatomy'
  | 'tracker'
  | 'ai_companion'
  | 'more'
  | 'symptoms'
  | 'timeline'
  | 'reports'
  | 'nutrition'
  | 'family'
  | 'learning'
  | 'doctor_report'
  | 'finder'
  | 'settings';

export type SafetyTier = 'ROUTINE' | 'PROMPT_REVIEW' | 'URGENT_WARNING' | 'EMERGENCY';

export interface LocalizedText {
  en: string;
  hi: string;
  mr: string;
}

export interface LocalizedList {
  en: string[];
  hi: string[];
  mr: string[];
}

export function t(item: LocalizedText, lang: AppLanguage): string {
  return lang === 'HI' ? item.hi : lang === 'MR' ? item.mr : item.en;
}

export function tList(item: LocalizedList, lang: AppLanguage): string[] {
  return lang === 'HI' ? item.hi : lang === 'MR' ? item.mr : item.en;
}

export interface AuthUser {
  uid: string;
  name: string;
  email: string;
  isLocalPreview: boolean;
}

export interface HealthProfile {
  displayName: string;
  ageGroup: string;
  bloodGroup: string;
  language: AppLanguage;
  learningMode: LearningMode;
  waterGoalMl: number;
  sleepGoalHours: number;
  activityGoalMin: number;
  existingConditions: string;
  allergies: string;
  dpdpConsentAccepted: boolean;
}

export interface SymptomLog {
  id: string;
  organId: string;
  category: string;
  description: string;
  discomfortType: string;
  startedDate: string;
  durationText: string;
  frequency: string;
  severity: number;
  triggers: string;
  observations: string;
  emergencyFlag: boolean;
  aiSummary: string;
  sampleData?: boolean;
  createdAt: number;
}

export interface DailyHealthLog {
  id: string;
  dateKey: string;
  waterMl: number;
  sleepHours: number;
  activityMinutes: number;
  mealsNote: string;
  stressLevel: number;
  mood: string;
  energyLevel: number;
  notes: string;
  sampleData?: boolean;
  updatedAt: number;
}

export interface MedicalReport {
  id: string;
  title: string;
  reportDate: string;
  labName: string;
  sourceType: 'MANUAL' | 'PHOTO_OCR';
  testsText: string;
  mappedOrganId: string;
  aiExplanation: string;
  userVerified: boolean;
  sampleData?: boolean;
  createdAt: number;
}

export interface LearningProgress {
  organId: string;
  quizScore: number;
  quizTotal: number;
  lessonCompleted: boolean;
  completedAt: number;
}

export interface Reminder {
  id: string;
  title: string;
  category: string;
  timeLabel: string;
  frequency: string;
  enabled: boolean;
}

export interface DoctorVisit {
  id: string;
  title: string;
  periodLabel: string;
  chiefConcern: string;
  questionsText: string;
  notesSummary: string;
  createdAt: number;
}

export interface FamilyMember {
  id: string;
  name: string;
  relationship: string;
  ageGroup: string;
  dietPreference: string;
  notes: string;
  consentConfirmed: boolean;
  createdAt: number;
}

export interface MealLog {
  id: string;
  dateKey: string;
  mealType: string;
  familyMemberId: string;
  familyMemberName: string;
  foodText: string;
  sourceType: 'TEXT' | 'VOICE' | 'PHOTO';
  estimatedProteinG: number;
  estimatedCarbsG: number;
  estimatedFiberG: number;
  estimatedCalories: number;
  nutrientsSummary: string;
  aiExplanation: string;
  affordableSuggestions: string;
  createdAt: number;
}

export interface SafetyAssessment {
  isEmergency: boolean;
  matchedSignals: string[];
  urgencyLevel: string;
  guidance: string;
  tier: SafetyTier;
  isCrisisHelpline: boolean;
  recommendedHelplines: string[];
}

export interface SimpleTermExplanation {
  term: string;
  meaning: string;
}

export interface SourcedClaim {
  statement: string;
  sourceId: string;
}

export interface PossibleExplanation {
  title: string;
  explanation: string;
  sourceId?: string;
}

export interface StructuredAiResponse {
  plainSummary: string;
  confirmedFacts: SourcedClaim[];
  possibleExplanations: PossibleExplanation[];
  selfCareSteps: string[];
  whenToSeeDoctor: string;
  warningSigns: string[];
  glossaryTerms: SimpleTermExplanation[];
  learnMoreText: string;
  doctorQuestions: string[];
  followUpSuggestions: string[];
  relatedOrgans: string[];
  citationIds: string[];
  contextLinks: string[];
  safetyBannerNote: string;
}

export interface AuthorizedHealthContextConfig {
  includeSymptomHistory: boolean;
  includeDailyObservations: boolean;
  includeMedicalReports: boolean;
  includeProfileBasics: boolean;
  include3dOrganFocus: boolean;
}

export interface ChatMessage {
  id: string;
  isUser: boolean;
  text: string;
  emergencyFlag?: boolean;
  sources?: string[];
  structured?: StructuredAiResponse;
  retrievedSourceIds?: string[];
  safetyAssessment?: SafetyAssessment;
  contextUsedBadges?: string[];
  isError?: boolean;
  isOfflineSummary?: boolean;
  originalQuestion?: string;
  languageCode: AppLanguage;
  explanationDepth: ExplanationDepth;
  createdAt: number;
}

export interface MedicineGuideInfo {
  medicineName: string;
  activeIngredient: string;
  category: string;
  scannedCode?: string;
  usesAndSymptoms: string[];
  howItWorks: string;
  whenToTake: string[];
  expectedResults: string;
  sideEffects: string[];
  precautionsAndAvoid: string[];
  warningSigns: string[];
  pharmacistQuestions: string[];
  relatedOrgans: string[];
  safetyNote: string;
  isLiveAi: boolean;
}

export interface QuizQuestion {
  prompt: LocalizedText;
  options: LocalizedText[];
  correctIndex: number;
  explanation: LocalizedText;
}

export interface OrganInfo {
  id: string;
  name: LocalizedText;
  system: LocalizedText;
  location: LocalizedText;
  everydayFunction: LocalizedText;
  studentFunction: LocalizedText;
  howItWorks: LocalizedText;
  relatedSystems: string[];
  commonConditions: string[];
  warningSigns: string[];
  prevention: string[];
  sources: string[];
  quiz: QuizQuestion[];
  guidance: {
    quickSymptoms: LocalizedList;
    whatMayBeHappening: LocalizedText;
    precautions: LocalizedList;
    avoidList: LocalizedList;
    warningSigns: LocalizedList;
    conditions: LocalizedList;
    linkedLabKeywords: string[];
  };
}

export interface AngleHotspot {
  organId: string;
  nx: number;
  ny: number;
  primaryLayer: AnatomyLayer;
  secondaryHighlight?: boolean;
}

export interface MedicalKnowledgeEntry {
  id: string;
  title: string;
  organization: string;
  organIds: string[];
  categoryTags: string[];
  keywords: string[];
  verifiedSummary: string;
  referenceLabel: string;
  url: string;
  reviewedPeriod: string;
}

export interface AffordableFoodItem {
  id: string;
  name: LocalizedText;
  keyNutrients: LocalizedText;
  whyHelpful: LocalizedText;
  simpleMealIdea: LocalizedText;
  bestFor: LocalizedText;
  categoryTag: LocalizedText;
}

export interface AppState {
  authUser: AuthUser | null;
  onboardingDone: boolean;
  darkTheme: boolean;
  reducedMotion: boolean;
  language: AppLanguage;
  learningMode: LearningMode;
  explanationDepth: ExplanationDepth;
  profile: HealthProfile;
  symptoms: SymptomLog[];
  dailyLogs: DailyHealthLog[];
  reports: MedicalReport[];
  learningProgress: LearningProgress[];
  reminders: Reminder[];
  doctorVisits: DoctorVisit[];
  familyMembers: FamilyMember[];
  mealLogs: MealLog[];
  aiContextConfig: AuthorizedHealthContextConfig;
  selectedOrganId: string | null;
  selectedFamilyMemberId: string;
}
