import React, { useEffect, useRef, useState } from 'react';
import {
  Accessibility,
  Camera,
  CheckCircle2,
  ExternalLink,
  Heart,
  HelpCircle,
  Hospital,
  Lightbulb,
  Loader2,
  Mic,
  Pill,
  QrCode,
  Send,
  Shield,
  Sparkles,
  Square,
  Trash2,
  Languages,
  Upload,
  Volume2,
  SlidersHorizontal,
  ChevronUp,
  ChevronDown,
} from 'lucide-react';
import {
  AppLanguage,
  AppState,
  ChatMessage,
  ExplanationDepth,
  MedicalKnowledgeEntry,
  MedicineGuideInfo,
  ScreenId,
  t,
} from '../data/types';
import { AiGuideStrings, cleanReadableHealthText, LANG_META } from '../data/strings';
import { findOrgan } from '../data/anatomyData';
import { findKnowledgeById } from '../data/knowledgeBase';
import { askHealthGuide, analyzeMedicine } from '../services/aiClient';
import { assessSafety } from '../services/safetyEngine';
import { startVoiceDictation } from '../services/speech';
import {
  Accordion,
  BottomSheet,
  Card,
  DisclaimerBanner,
  EmergencyBanner,
  inputCls,
  PrimaryBtn,
  SecondaryBtn,
} from '../components/Ui';

export const AiGuideScreen: React.FC<{
  state: AppState;
  messages: ChatMessage[];
  setMessages: React.Dispatch<React.SetStateAction<ChatMessage[]>>;
  isSpeaking: boolean;
  onLanguageChange: (l: AppLanguage) => void;
  onDepthChange: (d: ExplanationDepth) => void;
  onUpdateContextConfig: (cfg: AppState['aiContextConfig']) => void;
  onSpeak: (text: string, lang: AppLanguage) => void;
  onStopSpeak: () => void;
  onNavigate: (s: ScreenId, organId?: string) => void;
  onToast: (msg: string) => void;
  initialPrompt?: string | null;
  onClearInitialPrompt?: () => void;
}> = ({
  state,
  messages,
  setMessages,
  isSpeaking,
  onLanguageChange,
  onDepthChange,
  onUpdateContextConfig,
  onSpeak,
  onStopSpeak,
  onNavigate,
  onToast,
  initialPrompt,
  onClearInitialPrompt,
}) => {
  const { language: lang, explanationDepth: depth, aiContextConfig } = state;
  const [tab, setTab] = useState<'chat' | 'medicine'>('chat');
  const [input, setInput] = useState('');
  const [loading, setLoading] = useState(false);
  const [showConsent, setShowConsent] = useState(false);
  const [inspectedSource, setInspectedSource] = useState<MedicalKnowledgeEntry | null>(null);

  // Medicine & QR tab state
  const [medQuery, setMedQuery] = useState('');
  const [medCode, setMedCode] = useState('');
  const [medPhotoPreview, setMedPhotoPreview] = useState<string | null>(null);
  const [medLoading, setMedLoading] = useState(false);
  const [medResult, setMedResult] = useState<MedicineGuideInfo | null>(null);
  const fileRef = useRef<HTMLInputElement | null>(null);

  const buildContextBlock = () => {
    const parts: string[] = [];
    if (aiContextConfig.include3dOrganFocus && state.selectedOrganId) {
      parts.push(`Focused organ: ${findOrgan(state.selectedOrganId).name.en}`);
    }
    if (aiContextConfig.includeProfileBasics) {
      parts.push(`Profile age: ${state.profile.ageGroup}, conditions: ${state.profile.existingConditions || 'none'}, allergies: ${state.profile.allergies || 'none'}`);
    }
    if (aiContextConfig.includeSymptomHistory && state.symptoms.length > 0) {
      parts.push(`Recent symptoms: ${state.symptoms.slice(0, 4).map((s) => `${s.category} (${s.severity}/10)`).join('; ')}`);
    }
    if (aiContextConfig.includeDailyObservations && state.dailyLogs.length > 0) {
      const l = state.dailyLogs[0];
      parts.push(`Latest daily log: ${l.waterMl}ml water, ${l.sleepHours}h sleep, ${l.activityMinutes}min active`);
    }
    if (aiContextConfig.includeMedicalReports && state.reports.filter((r) => r.userVerified).length > 0) {
      parts.push(`Verified lab reports: ${state.reports.filter((r) => r.userVerified).slice(0, 2).map((r) => `${r.title}: ${r.testsText}`).join(' | ')}`);
    }
    return parts.join('\n');
  };

  const sendMessage = async (question: string) => {
    const trimmed = question.trim();
    if (!trimmed || loading) return;
    setInput('');

    const safety = assessSafety(trimmed, 1, lang);
    const userMsg: ChatMessage = {
      id: `u_${Date.now()}`,
      isUser: true,
      text: trimmed,
      languageCode: lang,
      explanationDepth: depth,
      createdAt: Date.now(),
    };
    setMessages((prev) => [...prev, userMsg]);

    if (safety.isEmergency) {
      setMessages((prev) => [
        ...prev,
        {
          id: `e_${Date.now()}`,
          isUser: false,
          text: `${safety.urgencyLevel}\n\n${safety.guidance}`,
          emergencyFlag: true,
          safetyAssessment: safety,
          languageCode: lang,
          explanationDepth: depth,
          createdAt: Date.now(),
        },
      ]);
      return;
    }

    setLoading(true);
    const { response, retrieved, error } = await askHealthGuide({
      question: trimmed,
      lang,
      depth,
      contextBlock: buildContextBlock(),
      selectedOrganId: aiContextConfig.include3dOrganFocus ? state.selectedOrganId : null,
    });
    if (error || !response) {
      setMessages((prev) => [
        ...prev,
        {
          id: `err_${Date.now()}`,
          isUser: false,
          text: error || 'Unable to reach AI Health Guide right now. Please try again.',
          isError: true,
          retrievedSourceIds: retrieved.map((r) => r.id),
          safetyAssessment: safety,
          originalQuestion: trimmed,
          languageCode: lang,
          explanationDepth: depth,
          createdAt: Date.now(),
        },
      ]);
      setLoading(false);
      return;
    }
    setMessages((prev) => [
      ...prev,
      {
        id: `a_${Date.now()}`,
        isUser: false,
        text: response.plainSummary,
        structured: response,
        retrievedSourceIds: retrieved.map((r) => r.id),
        safetyAssessment: safety,
        isOfflineSummary: false,
        originalQuestion: trimmed,
        languageCode: lang,
        explanationDepth: depth,
        createdAt: Date.now(),
      },
    ]);
    setLoading(false);
  };

  useEffect(() => {
    if (initialPrompt && initialPrompt.trim()) {
      setTab('chat');
      const promptText = initialPrompt;
      onClearInitialPrompt?.();
      void sendMessage(promptText);
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [initialPrompt]);

  const transformMessage = async (msg: ChatMessage, newDepth: ExplanationDepth, newLang: AppLanguage) => {
    if (!msg.originalQuestion || loading) return;
    setLoading(true);
    const { response, retrieved, error } = await askHealthGuide({
      question: msg.originalQuestion,
      lang: newLang,
      depth: newDepth,
      contextBlock: buildContextBlock(),
      selectedOrganId: aiContextConfig.include3dOrganFocus ? state.selectedOrganId : null,
    });
    if (error || !response) {
      onToast(error || 'Unable to refresh response.');
      setLoading(false);
      return;
    }
    setMessages((prev) =>
      prev.map((m) =>
        m.id === msg.id
          ? {
              ...m,
              text: response.plainSummary,
              structured: response,
              retrievedSourceIds: retrieved.map((r) => r.id),
              isOfflineSummary: false,
              isError: false,
              languageCode: newLang,
              explanationDepth: newDepth,
            }
          : m
      )
    );
    setLoading(false);
  };

  const handleVoice = () => {
    startVoiceDictation(
      lang,
      (txt) => {
        if (tab === 'chat') setInput(txt);
        else setMedQuery(txt);
      },
      (err) => onToast(err)
    );
  };

  const handleMedPhoto = async (file: File) => {
    const reader = new FileReader();
    reader.onload = () => setMedPhotoPreview(String(reader.result));
    reader.readAsDataURL(file);

    // Try native BarcodeDetector when available in mobile browsers
    const win = window as unknown as {
      BarcodeDetector?: new (opts?: { formats: string[] }) => {
        detect: (img: ImageBitmap) => Promise<Array<{ rawValue: string }>>;
      };
    };
    if (win.BarcodeDetector) {
      try {
        const bitmap = await createImageBitmap(file);
        const det = new win.BarcodeDetector({ formats: ['qr_code', 'ean_13', 'code_128', 'data_matrix'] });
        const codes = await det.detect(bitmap);
        if (codes[0]?.rawValue) {
          setMedCode(codes[0].rawValue);
          onToast(`QR / Barcode read: ${codes[0].rawValue}`);
        }
      } catch {
        // Silent fallback if format unreadable
      }
    }
  };

  const handleIdentifyMedicine = async () => {
    if (!medQuery.trim() && !medCode.trim() && !medPhotoPreview) {
      onToast(
        lang === 'HI' ? 'पहले दवा का नाम लिखें या फ़ोटो चुनें।' : lang === 'MR' ? 'आधी औषधाचे नाव लिहा किंवा फोटो निवडा.' : 'Enter a medicine name or pick a photo/QR first.'
      );
      return;
    }
    setMedLoading(true);
    const result = await analyzeMedicine(medQuery, medCode, lang, medPhotoPreview);
    if (result.error || !result.data) {
      onToast(result.error || 'Unable to explain medicine right now.');
      setMedResult(null);
    } else {
      setMedResult(result.data);
    }
    setMedLoading(false);
  };

  const activeContextCount = Object.values(aiContextConfig).filter(Boolean).length;

  return (
    <div className="screen-transition flex flex-col gap-3 p-4 pb-6">
      {/* Language + Depth + Chat/Medicine Switchers */}
      <div className="space-y-2">
        <div className="flex rounded-xl bg-clinical-variant p-1 dark:bg-[#1A2A42]">
          {(['EN', 'HI', 'MR'] as AppLanguage[]).map((l) => (
            <button
              key={l}
              type="button"
              onClick={() => onLanguageChange(l)}
              className={`min-h-[38px] flex-1 rounded-lg text-xs font-bold transition ${
                lang === l ? 'bg-white text-brand shadow-sm dark:bg-[#111E30] dark:text-[#8AB4FF]' : 'text-clinical-secondary dark:text-[#A8BDD8]'
              }`}
            >
              {LANG_META[l].nativeLabel}
            </button>
          ))}
        </div>
        <div className="flex rounded-xl bg-clinical-variant p-1 dark:bg-[#1A2A42]">
          {(['BASIC', 'DETAILED', 'LEARNING'] as ExplanationDepth[]).map((d) => (
            <button
              key={d}
              type="button"
              onClick={() => onDepthChange(d)}
              className={`min-h-[38px] flex-1 rounded-lg text-xs font-bold transition ${
                depth === d ? 'bg-white text-brand shadow-sm dark:bg-[#111E30] dark:text-[#8AB4FF]' : 'text-clinical-secondary dark:text-[#A8BDD8]'
              }`}
            >
              {d === 'BASIC' ? t(AiGuideStrings.depthBasic, lang) : d === 'DETAILED' ? t(AiGuideStrings.depthDetailed, lang) : t(AiGuideStrings.depthLearning, lang)}
            </button>
          ))}
        </div>
        <div className="flex rounded-xl bg-clinical-variant p-1 dark:bg-[#1A2A42]">
          <button
            type="button"
            onClick={() => setTab('chat')}
            className={`min-h-[42px] flex-1 inline-flex items-center justify-center gap-1.5 rounded-lg text-xs font-bold transition ${
              tab === 'chat' ? 'bg-brand text-white shadow-sm' : 'text-clinical-secondary dark:text-[#A8BDD8]'
            }`}
          >
            <Sparkles className="h-4 w-4" /> {t(AiGuideStrings.tabChat, lang)}
          </button>
          <button
            type="button"
            onClick={() => setTab('medicine')}
            className={`min-h-[42px] flex-1 inline-flex items-center justify-center gap-1.5 rounded-lg text-xs font-bold transition ${
              tab === 'medicine' ? 'bg-brand text-white shadow-sm' : 'text-clinical-secondary dark:text-[#A8BDD8]'
            }`}
          >
            <QrCode className="h-4 w-4" /> {t(AiGuideStrings.tabMedicine, lang)}
          </button>
        </div>
      </div>

      {tab === 'medicine' ? (
        <div className="space-y-3">
          <Card>
            <div className="flex items-center gap-2">
              <Pill className="h-5 w-5 text-brand" />
              <h3 className="text-base font-extrabold">
                {lang === 'HI' ? 'दवा पहचान और QR गाइड' : lang === 'MR' ? 'औषध ओळख आणि QR गाइड' : 'Medicine & QR Guide'}
              </h3>
            </div>
            <p className="mt-1 text-xs text-clinical-secondary dark:text-[#A8BDD8]">
              {lang === 'HI'
                ? 'दवा का नाम लिखें या पत्ते / QR कोड की फ़ोटो लें — उपयोग, समय और सावधानियाँ जानें।'
                : lang === 'MR'
                ? 'औषधाचे नाव लिहा किंवा पॅक / QR चा फोटो घ्या — उपयोग, वेळ आणि काळजी समजून घ्या.'
                : 'Type a medicine name or scan a pack/QR code to learn uses, timing, effects, and warning signs.'}
            </p>
            <input
              ref={fileRef}
              type="file"
              accept="image/*"
              capture="environment"
              className="hidden"
              onChange={(e) => {
                const f = e.target.files?.[0];
                if (f) handleMedPhoto(f);
              }}
            />
            <div className="mt-3 grid grid-cols-2 gap-2">
              <SecondaryBtn type="button" onClick={() => fileRef.current?.click()}>
                <Camera className="h-4 w-4" /> {lang === 'HI' ? 'कैमरा / QR' : lang === 'MR' ? 'कॅमेरा / QR' : 'Scan / Photo'}
              </SecondaryBtn>
              <SecondaryBtn type="button" onClick={() => fileRef.current?.click()}>
                <Upload className="h-4 w-4" /> {lang === 'HI' ? 'अपलोड करें' : lang === 'MR' ? 'अपलोड करा' : 'Upload Pack'}
              </SecondaryBtn>
            </div>
            {medPhotoPreview && (
              <div className="mt-3 flex items-center gap-3 rounded-xl bg-clinical-variant/60 p-2 dark:bg-[#1A2A42]">
                <img src={medPhotoPreview} alt="Medicine preview" className="h-14 w-14 rounded-lg object-cover" />
                <div className="flex-1 text-xs">
                  <div className="font-bold">{lang === 'HI' ? 'फ़ोटो तैयार है' : lang === 'MR' ? 'फोटो तयार आहे' : 'Pack image ready'}</div>
                  {medCode && <div className="text-mint-brand font-semibold">QR: {medCode}</div>}
                </div>
              </div>
            )}
            <input
              type="text"
              value={medQuery}
              onChange={(e) => setMedQuery(e.target.value)}
              placeholder={lang === 'HI' ? 'जैसे: Paracetamol, ORS…' : lang === 'MR' ? 'उदा.: Paracetamol, ORS…' : 'e.g., Paracetamol 500 mg, ORS…'}
              className={`${inputCls} mt-3`}
            />
            <div className="mt-2 flex flex-wrap gap-1.5">
              {['Paracetamol 500 mg', 'Cetirizine', 'Omeprazole', 'ORS'].map((ex) => (
                <button
                  key={ex}
                  type="button"
                  onClick={() => setMedQuery(ex)}
                  className="min-h-[34px] rounded-full border border-clinical-outlineVariant bg-clinical-variant/50 px-3 text-xs font-medium dark:border-[#223550] dark:bg-[#1A2A42]"
                >
                  {ex}
                </button>
              ))}
            </div>
            <div className="mt-3 flex gap-2">
              <PrimaryBtn type="button" onClick={handleIdentifyMedicine} disabled={medLoading} className="flex-1">
                {medLoading && <Loader2 className="h-4 w-4 animate-spin" />}
                {lang === 'HI' ? 'दवा समझाएँ' : lang === 'MR' ? 'औषध समजावून सांगा' : 'Explain Medicine'}
              </PrimaryBtn>
              {(medResult || medQuery || medPhotoPreview) && (
                <SecondaryBtn
                  type="button"
                  onClick={() => {
                    setMedResult(null);
                    setMedQuery('');
                    setMedCode('');
                    setMedPhotoPreview(null);
                  }}
                >
                  {lang === 'HI' ? 'साफ़' : lang === 'MR' ? 'साफ' : 'Clear'}
                </SecondaryBtn>
              )}
            </div>
          </Card>

          {medResult && (
            <Card className="space-y-3">
              <div className="flex items-start justify-between gap-2">
                <div>
                  <h4 className="text-lg font-extrabold">{medResult.medicineName}</h4>
                  <p className="text-xs font-semibold text-brand">{medResult.activeIngredient || medResult.category}</p>
                </div>
                <button
                  type="button"
                  onClick={() => (isSpeaking ? onStopSpeak() : onSpeak(`${medResult.medicineName}. ${medResult.howItWorks} ${medResult.safetyNote}`, lang))}
                  className="touch-target flex items-center justify-center rounded-full bg-brand-container text-brand"
                >
                  {isSpeaking ? <Square className="h-4 w-4" /> : <Volume2 className="h-4 w-4" />}
                </button>
              </div>
              <div className="space-y-2 text-sm">
                <p>{medResult.howItWorks}</p>
                <div className="rounded-xl bg-mint-container/50 p-3 dark:bg-[#0E4530]/40">
                  <div className="font-bold text-xs uppercase">{lang === 'HI' ? 'उपयोग / लक्षण' : lang === 'MR' ? 'उपयोग / लक्षणे' : 'Uses & Symptoms'}</div>
                  <ul className="mt-1 space-y-0.5 text-sm">{medResult.usesAndSymptoms.map((x) => <li key={x}>• {x}</li>)}</ul>
                </div>
                <div className="rounded-xl bg-brand-container/50 p-3 dark:bg-[#143568]/40">
                  <div className="font-bold text-xs uppercase">{lang === 'HI' ? 'कब व कैसे लें' : lang === 'MR' ? 'केव्हा व कसे घ्यावे' : 'When & How Taken'}</div>
                  <ul className="mt-1 space-y-0.5 text-sm">{medResult.whenToTake.map((x) => <li key={x}>• {x}</li>)}</ul>
                </div>
                <div className="rounded-xl bg-emergency-container/60 p-3 text-emergency-onContainer dark:bg-[#4E1111]/60 dark:text-[#FFD6D6]">
                  <div className="font-bold text-xs uppercase">{lang === 'HI' ? 'खतरे के संकेत' : lang === 'MR' ? 'धोक्याची चिन्हे' : 'Warning Signs'}</div>
                  <ul className="mt-1 space-y-0.5 text-sm">{medResult.warningSigns.map((x) => <li key={x}>• {x}</li>)}</ul>
                </div>
                <p className="text-xs text-clinical-secondary dark:text-[#A8BDD8]">{medResult.safetyNote}</p>
              </div>
              <div className="flex flex-wrap gap-2">
                {medResult.relatedOrgans.map((oid) => (
                  <button
                    key={oid}
                    type="button"
                    onClick={() => onNavigate('anatomy', oid)}
                    className="min-h-[40px] inline-flex items-center gap-1.5 rounded-full bg-teal-container px-3.5 text-xs font-bold text-teal-onContainer"
                  >
                    <Accessibility className="h-3.5 w-3.5" /> {t(findOrgan(oid).name, lang)}
                  </button>
                ))}
              </div>
            </Card>
          )}
          <DisclaimerBanner lang={lang} />
        </div>
      ) : (
        <div className="flex flex-col gap-3">
          {/* Safety & Context Row */}
          <div className="flex items-center justify-between gap-2">
            <span className="inline-flex items-center gap-1.5 rounded-full bg-mint-container px-3 py-1.5 text-xs font-bold text-mint-onContainer">
              <Shield className="h-3.5 w-3.5" /> {t(AiGuideStrings.safetyActive, lang)}
            </span>
            <div className="flex items-center gap-1.5">
              <button
                type="button"
                onClick={() => setShowConsent(true)}
                className="min-h-[40px] inline-flex items-center gap-1.5 rounded-full bg-brand-container px-3 text-xs font-bold text-brand-onContainer dark:bg-[#143568] dark:text-[#DCEAFF]"
              >
                <SlidersHorizontal className="h-3.5 w-3.5" /> {t(AiGuideStrings.contextLabel, lang)} ({activeContextCount})
              </button>
              {messages.length > 0 && (
                <button
                  type="button"
                  onClick={() => setMessages([])}
                  aria-label="Clear chat"
                  className="touch-target flex items-center justify-center rounded-full bg-clinical-variant dark:bg-[#1A2A42]"
                >
                  <Trash2 className="h-4 w-4 text-clinical-secondary" />
                </button>
              )}
            </div>
          </div>

          {/* Empty Welcome State */}
          {messages.length === 0 && (
            <div className="space-y-3">
              <Card tone="blue">
                <div className="flex items-center gap-2 font-bold">
                  <Sparkles className="h-4 w-4 text-brand" /> {t(AiGuideStrings.welcomeTitle, lang)}
                </div>
                <p className="mt-1.5 text-sm opacity-90">{t(AiGuideStrings.welcomeBody, lang)}</p>
              </Card>
              <div className="flex flex-wrap gap-2">
                {AiGuideStrings.starterPrompts(lang).map((q) => (
                  <button
                    key={q}
                    type="button"
                    onClick={() => sendMessage(q)}
                    className="min-h-[40px] rounded-2xl border border-clinical-outlineVariant bg-white px-3.5 py-2 text-left text-xs font-semibold shadow-sm dark:border-[#223550] dark:bg-[#111E30]"
                  >
                    {q}
                  </button>
                ))}
              </div>
            </div>
          )}

          {/* Messages */}
          <div className="space-y-3">
            {messages.map((msg) => {
              if (msg.isUser) {
                return (
                  <div key={msg.id} className="flex justify-end">
                    <div className="max-w-[85%] rounded-2xl rounded-br-sm bg-brand px-4 py-3 text-sm text-white shadow-sm">
                      {msg.text}
                    </div>
                  </div>
                );
              }
              if (msg.emergencyFlag) {
                return <EmergencyBanner key={msg.id} lang={msg.languageCode} signals={msg.safetyAssessment?.matchedSignals} isCrisis={msg.safetyAssessment?.isCrisisHelpline} />;
              }
              if (msg.isError) {
                return (
                  <Card key={msg.id} tone="amber" className="space-y-2.5">
                    <div className="text-sm font-bold">
                      {msg.languageCode === 'HI' ? 'AI उत्तर उपलब्ध नहीं' : msg.languageCode === 'MR' ? 'AI उत्तर उपलब्ध नाही' : 'AI Guide Unavailable'}
                    </div>
                    <p className="text-xs leading-relaxed">{msg.text}</p>
                    {msg.originalQuestion && (
                      <SecondaryBtn type="button" onClick={() => sendMessage(msg.originalQuestion!)}>
                        {msg.languageCode === 'HI' ? 'फिर कोशिश करें' : msg.languageCode === 'MR' ? 'पुन्हा प्रयत्न करा' : 'Retry'}
                      </SecondaryBtn>
                    )}
                    {msg.retrievedSourceIds && msg.retrievedSourceIds.length > 0 && (
                      <Accordion title={`${t(AiGuideStrings.sourcesTitle, msg.languageCode)} (${msg.retrievedSourceIds.length})`}>
                        <div className="space-y-2">
                          {msg.retrievedSourceIds.map((sid) => {
                            const entry = findKnowledgeById(sid);
                            if (!entry) return null;
                            return (
                              <button
                                key={sid}
                                type="button"
                                onClick={() => setInspectedSource(entry)}
                                className="w-full rounded-xl border border-clinical-outlineVariant bg-white p-2.5 text-left text-xs dark:border-[#223550] dark:bg-[#111E30]"
                              >
                                <div className="font-bold text-brand">{entry.organization}</div>
                                <div className="font-semibold">{entry.title}</div>
                              </button>
                            );
                          })}
                        </div>
                      </Accordion>
                    )}
                  </Card>
                );
              }
              const s = msg.structured;
              const nextLang: AppLanguage = msg.languageCode === 'EN' ? 'HI' : msg.languageCode === 'HI' ? 'MR' : 'EN';
              const nextDepth: ExplanationDepth = msg.explanationDepth === 'BASIC' ? 'DETAILED' : 'LEARNING';
              return (
                <Card key={msg.id} className="space-y-3">
                  {/* Header */}
                  <div className="flex items-center justify-between gap-2">
                    <span className="inline-flex items-center gap-1.5 text-xs font-bold text-mint-brand">
                      <Sparkles className="h-4 w-4" />
                      {msg.isOfflineSummary ? t(AiGuideStrings.fallbackHeader, msg.languageCode) : t(AiGuideStrings.guideHeader, msg.languageCode)}
                    </span>
                    <span className="rounded-full bg-brand-container px-2.5 py-0.5 text-[11px] font-bold text-brand-onContainer dark:bg-[#143568] dark:text-[#DCEAFF]">
                      {msg.explanationDepth === 'BASIC'
                        ? t(AiGuideStrings.depthBasic, msg.languageCode)
                        : msg.explanationDepth === 'DETAILED'
                        ? t(AiGuideStrings.depthDetailed, msg.languageCode)
                        : t(AiGuideStrings.depthLearning, msg.languageCode)}
                    </span>
                  </div>

                  {/* Main answer */}
                  <p className="text-[15px] leading-relaxed">{cleanReadableHealthText(s?.plainSummary || msg.text)}</p>

                  {/* Glossary */}
                  {s && s.glossaryTerms.length > 0 && (
                    <div className="rounded-xl bg-teal-container/45 p-3 text-xs dark:bg-[#0D4441]/50">
                      <div className="flex items-center gap-1.5 font-bold text-teal-onContainer dark:text-[#D0FAF5]">
                        <Lightbulb className="h-3.5 w-3.5" /> {t(AiGuideStrings.medicalWordsExplained, msg.languageCode)}
                      </div>
                      <ul className="mt-1.5 space-y-1">
                        {s.glossaryTerms.map((g, i) => (
                          <li key={i}><strong>{g.term}:</strong> {g.meaning}</li>
                        ))}
                      </ul>
                    </div>
                  )}

                  {/* Possible explanations */}
                  {s && s.possibleExplanations.length > 0 && (
                    <div className="rounded-xl border border-amber-brand/25 bg-amber-container/45 p-3 text-sm dark:bg-[#4A2B04]/40">
                      <div className="flex items-center gap-1.5 font-bold text-amber-onContainer dark:text-[#FFE3B0]">
                        <HelpCircle className="h-4 w-4 text-amber-brand" /> {t(AiGuideStrings.possibleExplanations, msg.languageCode)}
                      </div>
                      <div className="text-[11px] opacity-80">{t(AiGuideStrings.notADiagnosis, msg.languageCode)}</div>
                      <ul className="mt-1.5 space-y-1">
                        {s.possibleExplanations.map((p, i) => (
                          <li key={i}>• <strong>{p.title}</strong> — {p.explanation}</li>
                        ))}
                      </ul>
                    </div>
                  )}

                  {/* What you can do */}
                  {s && s.selfCareSteps.length > 0 && (
                    <div className="rounded-xl border border-mint-brand/25 bg-mint-container/45 p-3 text-sm dark:bg-[#0E4530]/40">
                      <div className="flex items-center gap-1.5 font-bold text-mint-onContainer dark:text-[#D2F9E8]">
                        <Heart className="h-4 w-4 text-mint-brand" /> {t(AiGuideStrings.whatYouCanDo, msg.languageCode)}
                      </div>
                      <ul className="mt-1.5 space-y-1">{s.selfCareSteps.map((st, i) => <li key={i}>• {st}</li>)}</ul>
                    </div>
                  )}

                  {/* When to consult doctor */}
                  {s && (s.whenToSeeDoctor || s.warningSigns.length > 0) && (
                    <div className="rounded-xl border border-emergency-brand/25 bg-emergency-container/50 p-3 text-sm text-emergency-onContainer dark:bg-[#4E1111]/50 dark:text-[#FFD6D6]">
                      <div className="flex items-center gap-1.5 font-bold">
                        <Hospital className="h-4 w-4 text-emergency-brand" /> {t(AiGuideStrings.whenToConsultDoctor, msg.languageCode)}
                      </div>
                      <p className="mt-1">{s.whenToSeeDoctor}</p>
                      <ul className="mt-1 space-y-0.5 text-xs">{s.warningSigns.map((w, i) => <li key={i}>• {w}</li>)}</ul>
                    </div>
                  )}

                  {/* 3D organ links */}
                  {s && s.relatedOrgans.length > 0 && (
                    <div className="flex gap-2 overflow-x-auto no-scrollbar">
                      {s.relatedOrgans.map((oid) => (
                        <button
                          key={oid}
                          type="button"
                          onClick={() => onNavigate('anatomy', oid)}
                          className="min-h-[40px] shrink-0 inline-flex items-center gap-1.5 rounded-full bg-teal-container px-3.5 text-xs font-bold text-teal-onContainer"
                        >
                          <Accessibility className="h-3.5 w-3.5" /> {t(AiGuideStrings.btnExplore3D, msg.languageCode)} • {t(findOrgan(oid).name, msg.languageCode)}
                        </button>
                      ))}
                    </div>
                  )}

                  {/* Expandable What We Know / Learn More / Sources */}
                  {s && s.confirmedFacts.length > 0 && (
                    <Accordion title={`${t(AiGuideStrings.whatWeKnow, msg.languageCode)} (${s.confirmedFacts.length})`}>
                      <ul className="space-y-2 text-xs">
                        {s.confirmedFacts.map((f, i) => (
                          <li key={i} className="flex gap-1.5">
                            <CheckCircle2 className="h-3.5 w-3.5 shrink-0 text-mint-brand mt-0.5" />
                            <span>{cleanReadableHealthText(f.statement)}</span>
                          </li>
                        ))}
                      </ul>
                    </Accordion>
                  )}

                  {s && s.learnMoreText && (
                    <Accordion title={t(AiGuideStrings.learnMore, msg.languageCode)} defaultOpen={msg.explanationDepth === 'LEARNING'}>
                      <p className="text-xs leading-relaxed">{s.learnMoreText}</p>
                    </Accordion>
                  )}

                  {msg.retrievedSourceIds && msg.retrievedSourceIds.length > 0 && (
                    <Accordion title={`${t(AiGuideStrings.sourcesTitle, msg.languageCode)} (${msg.retrievedSourceIds.length})`}>
                      <div className="space-y-2">
                        {msg.retrievedSourceIds.map((sid) => {
                          const entry = findKnowledgeById(sid);
                          if (!entry) return null;
                          return (
                            <button
                              key={sid}
                              type="button"
                              onClick={() => setInspectedSource(entry)}
                              className="w-full rounded-xl border border-clinical-outlineVariant bg-white p-2.5 text-left text-xs dark:border-[#223550] dark:bg-[#111E30]"
                            >
                              <div className="font-bold text-brand">{entry.organization}</div>
                              <div className="font-semibold">{entry.title}</div>
                            </button>
                          );
                        })}
                      </div>
                    </Accordion>
                  )}

                  {/* One-tap action bar */}
                  <div className="flex gap-2 overflow-x-auto no-scrollbar pt-1">
                    <button
                      type="button"
                      onClick={() =>
                        isSpeaking
                          ? onStopSpeak()
                          : onSpeak(`${s?.plainSummary || msg.text}. ${s?.whenToSeeDoctor || ''}`, msg.languageCode)
                      }
                      className="min-h-[42px] shrink-0 inline-flex items-center gap-1.5 rounded-full bg-brand-container px-3.5 text-xs font-bold text-brand-onContainer"
                    >
                      {isSpeaking ? <Square className="h-3.5 w-3.5" /> : <Volume2 className="h-3.5 w-3.5" />}
                      {isSpeaking ? t(AiGuideStrings.btnStop, msg.languageCode) : t(AiGuideStrings.btnListen, msg.languageCode)}
                    </button>
                    {msg.explanationDepth !== 'LEARNING' && (
                      <button
                        type="button"
                        disabled={loading}
                        onClick={() => transformMessage(msg, nextDepth, msg.languageCode)}
                        className="min-h-[42px] shrink-0 inline-flex items-center gap-1.5 rounded-full border border-clinical-outlineVariant bg-clinical-variant px-3.5 text-xs font-bold dark:border-[#223550] dark:bg-[#1A2A42]"
                      >
                        <ChevronDown className="h-3.5 w-3.5" /> {t(AiGuideStrings.btnExplainMore, msg.languageCode)}
                      </button>
                    )}
                    {msg.explanationDepth !== 'BASIC' && (
                      <button
                        type="button"
                        disabled={loading}
                        onClick={() => transformMessage(msg, 'BASIC', msg.languageCode)}
                        className="min-h-[42px] shrink-0 inline-flex items-center gap-1.5 rounded-full border border-clinical-outlineVariant bg-clinical-variant px-3.5 text-xs font-bold dark:border-[#223550] dark:bg-[#1A2A42]"
                      >
                        <ChevronUp className="h-3.5 w-3.5" /> {t(AiGuideStrings.btnExplainSimply, msg.languageCode)}
                      </button>
                    )}
                    <button
                      type="button"
                      disabled={loading}
                      onClick={() => transformMessage(msg, msg.explanationDepth, nextLang)}
                      className="min-h-[42px] shrink-0 inline-flex items-center gap-1.5 rounded-full border border-clinical-outlineVariant bg-clinical-variant px-3.5 text-xs font-bold dark:border-[#223550] dark:bg-[#1A2A42]"
                    >
                      <Languages className="h-3.5 w-3.5" /> {t(AiGuideStrings.btnTranslate, msg.languageCode)} ({LANG_META[nextLang].nativeLabel})
                    </button>
                  </div>

                  {/* Follow-up chips */}
                  {s && s.followUpSuggestions.length > 0 && (
                    <div className="space-y-1">
                      <div className="text-[11px] font-bold text-clinical-secondary dark:text-[#A8BDD8]">
                        {t(AiGuideStrings.followUpTitle, msg.languageCode)}
                      </div>
                      <div className="flex gap-2 overflow-x-auto no-scrollbar">
                        {s.followUpSuggestions.map((fq) => (
                          <button
                            key={fq}
                            type="button"
                            onClick={() => sendMessage(fq)}
                            className="min-h-[38px] shrink-0 rounded-full border border-brand/25 bg-brand-container/40 px-3 text-xs font-semibold text-brand-onContainer dark:bg-[#143568]/60 dark:text-[#DCEAFF]"
                          >
                            {fq}
                          </button>
                        ))}
                      </div>
                    </div>
                  )}

                  <p className="text-[11px] text-clinical-muted">{s?.safetyBannerNote}</p>
                </Card>
              );
            })}

            {loading && (
              <div className="flex items-center gap-2 rounded-2xl bg-clinical-variant px-4 py-3 text-xs font-semibold dark:bg-[#1A2A42]">
                <Loader2 className="h-4 w-4 animate-spin text-brand" />
                {lang === 'HI' ? 'सरल और सुरक्षित जवाब तैयार हो रहा है…' : lang === 'MR' ? 'सोपे आणि सुरक्षित उत्तर तयार होत आहे…' : 'Preparing a simple, safe answer…'}
              </div>
            )}
          </div>

          <DisclaimerBanner lang={lang} />

          {/* Input Bar */}
          <form
            onSubmit={(e) => {
              e.preventDefault();
              sendMessage(input);
            }}
            className="flex items-center gap-1.5 rounded-full border border-clinical-outline bg-white p-1.5 shadow-sm dark:border-[#2D4363] dark:bg-[#111E30]"
          >
            <button
              type="button"
              onClick={handleVoice}
              aria-label="Voice input"
              className="touch-target flex items-center justify-center rounded-full text-brand hover:bg-brand-container/60"
            >
              <Mic className="h-5 w-5" />
            </button>
            <input
              type="text"
              value={input}
              onChange={(e) => setInput(e.target.value)}
              placeholder={t(AiGuideStrings.inputPlaceholder, lang)}
              className="min-h-[44px] flex-1 bg-transparent px-1 text-sm focus:outline-none"
            />
            <button
              type="submit"
              disabled={loading || !input.trim()}
              aria-label="Send message"
              className="touch-target flex items-center justify-center rounded-full bg-brand text-white disabled:opacity-40"
            >
              <Send className="h-4 w-4" />
            </button>
          </form>
        </div>
      )}

      {/* Consent Bottom Sheet */}
      <BottomSheet
        open={showConsent}
        title={lang === 'HI' ? 'कौन सी जानकारी शामिल करें' : lang === 'MR' ? 'कोणती माहिती शेअर करायची' : 'Choose what to share'}
        onClose={() => setShowConsent(false)}
      >
        <div className="space-y-2.5">
          {[
            { key: 'includeSymptomHistory' as const, label: lang === 'HI' ? 'लक्षण इतिहास' : lang === 'MR' ? 'लक्षणांचा इतिहास' : 'Symptom History' },
            { key: 'includeDailyObservations' as const, label: lang === 'HI' ? 'दैनिक आदतें' : lang === 'MR' ? 'दैनंदिन सवयी' : 'Daily Wellness Logs' },
            { key: 'includeMedicalReports' as const, label: lang === 'HI' ? 'सत्यापित लैब रिपोर्ट' : lang === 'MR' ? 'तपासलेले रिपोर्ट' : 'Verified Lab Reports' },
            { key: 'includeProfileBasics' as const, label: lang === 'HI' ? 'बुनियादी प्रोफ़ाइल' : lang === 'MR' ? 'मूळ प्रोफाईल' : 'Basic Profile Context' },
            { key: 'include3dOrganFocus' as const, label: lang === 'HI' ? 'चुना गया 3D अंग' : lang === 'MR' ? 'निवडलेला 3D अवयव' : 'Selected 3D Body Part' },
          ].map((item) => (
            <label key={item.key} className="touch-target flex cursor-pointer items-center justify-between rounded-xl bg-clinical-variant/60 px-3.5 py-2.5 text-sm font-semibold dark:bg-[#1A2A42]">
              <span>{item.label}</span>
              <input
                type="checkbox"
                checked={aiContextConfig[item.key]}
                onChange={(e) => onUpdateContextConfig({ ...aiContextConfig, [item.key]: e.target.checked })}
                className="h-5 w-5 accent-brand"
              />
            </label>
          ))}
        </div>
      </BottomSheet>

      {/* Source Detail Bottom Sheet */}
      <BottomSheet
        open={Boolean(inspectedSource)}
        title={inspectedSource?.organization || 'Source'}
        onClose={() => setInspectedSource(null)}
      >
        {inspectedSource && (
          <div className="space-y-3 text-sm">
            <h4 className="font-bold">{inspectedSource.title}</h4>
            <p className="text-clinical-secondary dark:text-[#A8BDD8]">{inspectedSource.verifiedSummary}</p>
            <div className="rounded-xl bg-clinical-variant/60 p-3 text-xs dark:bg-[#1A2A42]">{inspectedSource.referenceLabel}</div>
            <a
              href={inspectedSource.url}
              target="_blank"
              rel="noreferrer"
              className="touch-target inline-flex w-full items-center justify-center gap-2 rounded-xl border border-brand px-4 py-2.5 font-bold text-brand"
            >
              <ExternalLink className="h-4 w-4" /> Open Official Health Page
            </a>
          </div>
        )}
      </BottomSheet>
    </div>
  );
};
