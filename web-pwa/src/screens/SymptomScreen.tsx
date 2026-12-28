import React, { useState } from 'react';
import {
  Accessibility,
  ArrowLeft,
  ArrowRight,
  BatteryWarning,
  Brain,
  Droplets,
  Frown,
  HeartPulse,
  MoreHorizontal,
  ShieldCheck,
  Sparkles,
  Square,
  Utensils,
  Volume2,
  Wind,
} from 'lucide-react';
import { findOrgan, ORGANS } from '../data/anatomyData';
import { AiGuideStrings, AppStrings } from '../data/strings';
import { AppState, SafetyAssessment, ScreenId, SymptomLog, t } from '../data/types';
import { assessSafety } from '../services/safetyEngine';
import { Card, DisclaimerBanner, EmergencyBanner, inputCls, PrimaryBtn, SecondaryBtn } from '../components/Ui';

const CAT_ICON: Record<string, React.ComponentType<{ className?: string }>> = {
  Pain: HeartPulse,
  Headache: Brain,
  Fatigue: BatteryWarning,
  'Breathing discomfort': Wind,
  'Digestive discomfort': Utensils,
  'Skin-related observations': Droplets,
  Dizziness: Frown,
  'Other symptoms': MoreHorizontal,
};

export const SymptomScreen: React.FC<{
  state: AppState;
  today: string;
  initialOrganId?: string;
  isSpeaking: boolean;
  onSaveSymptom: (sym: Omit<SymptomLog, 'id' | 'createdAt'>) => void;
  onSpeak: (text: string) => void;
  onStopSpeak: () => void;
  onNavigate: (s: ScreenId, organId?: string) => void;
  onAskAi: (prompt: string) => void;
}> = ({ state, today, initialOrganId, isSpeaking, onSaveSymptom, onSpeak, onStopSpeak, onNavigate, onAskAi }) => {
  const { language: lang } = state;
  const [step, setStep] = useState(0);
  const [organId, setOrganId] = useState(initialOrganId || state.selectedOrganId || 'brain');
  const [category, setCategory] = useState(AppStrings.symptomCategories[0]);
  const [startIdx, setStartIdx] = useState(0);
  const [freqIdx, setFreqIdx] = useState(0);
  const [trendIdx, setTrendIdx] = useState(1);
  const [severity, setSeverity] = useState(4);
  const [note, setNote] = useState('');
  const [safety, setSafety] = useState<SafetyAssessment | null>(null);

  const organ = findOrgan(organId);
  const startOpts = AiGuideStrings.startOptions(lang);
  const freqOpts = AiGuideStrings.freqOptions(lang);
  const trendOpts = AiGuideStrings.trendOptions(lang);
  const catLabel = AiGuideStrings.symptomCategoryLabel(category, lang);

  const handleSave = () => {
    const res = assessSafety(`${category} ${t(organ.name, lang)} ${note}`, severity, lang);
    setSafety(res);
    onSaveSymptom({
      organId,
      category,
      description: note.trim() || `${catLabel} (${t(organ.name, lang)})`,
      discomfortType: trendOpts[trendIdx],
      startedDate: today,
      durationText: startOpts[startIdx],
      frequency: freqOpts[freqIdx],
      severity,
      triggers: '',
      observations: '',
      emergencyFlag: res.isEmergency,
      aiSummary: res.guidance,
    });
    setStep(2);
  };

  return (
    <div className="screen-transition space-y-4 p-4 pb-6">
      <div>
        <h2 className="text-xl font-extrabold">
          {step === 0 ? t(AiGuideStrings.symStep0Title, lang) : step === 1 ? t(AiGuideStrings.symStep1Title, lang) : t(AiGuideStrings.symStep2Title, lang)}
        </h2>
        <div className="mt-2 flex gap-1.5">
          {[0, 1, 2].map((i) => (
            <div key={i} className={`h-1.5 flex-1 rounded-full ${i <= step ? 'bg-brand' : 'bg-clinical-outlineVariant dark:bg-[#223550]'}`} />
          ))}
        </div>
      </div>

      {step === 0 && (
        <>
          <div className="grid grid-cols-2 gap-2.5">
            {AppStrings.symptomCategories.map((cat) => {
              const Icon = CAT_ICON[cat] || MoreHorizontal;
              const selected = category === cat;
              return (
                <button
                  key={cat}
                  type="button"
                  onClick={() => setCategory(cat)}
                  className={`touch-target flex flex-col items-center gap-2 rounded-2xl border p-4 text-center transition ${
                    selected
                      ? 'border-brand bg-brand-container text-brand-onContainer dark:bg-[#143568] dark:text-[#DCEAFF]'
                      : 'border-clinical-outlineVariant bg-white dark:border-[#223550] dark:bg-[#111E30]'
                  }`}
                >
                  <div className={`flex h-11 w-11 items-center justify-center rounded-full ${selected ? 'bg-brand text-white' : 'bg-clinical-variant text-brand dark:bg-[#1A2A42]'}`}>
                    <Icon className="h-5 w-5" />
                  </div>
                  <span className="text-sm font-bold">{AiGuideStrings.symptomCategoryLabel(cat, lang)}</span>
                </button>
              );
            })}
          </div>

          <Card>
            <div className="flex items-center justify-between gap-2">
              <div className="text-sm font-bold">
                {lang === 'HI' ? 'शरीर के किस हिस्से में?' : lang === 'MR' ? 'शरीराच्या कोणत्या भागात?' : 'Which body area?'}
              </div>
              <button
                type="button"
                onClick={() => onNavigate('anatomy', organId)}
                className="min-h-[38px] inline-flex items-center gap-1 rounded-lg border border-brand/30 px-2.5 text-xs font-bold text-brand"
              >
                <Accessibility className="h-4 w-4" /> 3D
              </button>
            </div>
            <div className="mt-2.5 flex gap-2 overflow-x-auto no-scrollbar">
              {ORGANS.map((o) => (
                <button
                  key={o.id}
                  type="button"
                  onClick={() => setOrganId(o.id)}
                  className={`min-h-[40px] shrink-0 rounded-full border px-3 text-xs font-bold ${
                    organId === o.id ? 'border-brand bg-brand text-white' : 'border-clinical-outlineVariant bg-clinical-variant/50 dark:border-[#223550] dark:bg-[#1A2A42]'
                  }`}
                >
                  {t(o.name, lang)}
                </button>
              ))}
            </div>
          </Card>

          <PrimaryBtn onClick={() => setStep(1)} className="w-full">
            {lang === 'HI' ? 'आगे बढ़ें' : lang === 'MR' ? 'पुढे चला' : 'Continue'} <ArrowRight className="h-4 w-4" />
          </PrimaryBtn>
        </>
      )}

      {step === 1 && (
        <>
          <Card className="space-y-4">
            <div className="flex items-center justify-between">
              <span className="text-sm font-bold text-brand">{catLabel} • {t(organ.name, lang)}</span>
              <button type="button" onClick={() => setStep(0)} className="min-h-[38px] text-xs font-bold text-brand underline">
                {lang === 'HI' ? 'बदलें' : lang === 'MR' ? 'बदला' : 'Change'}
              </button>
            </div>

            <div>
              <div className="mb-1.5 text-sm font-bold">{t(AiGuideStrings.symQWhenStarted, lang)}</div>
              <div className="flex flex-wrap gap-2">
                {startOpts.map((opt, idx) => (
                  <button
                    key={opt}
                    type="button"
                    onClick={() => setStartIdx(idx)}
                    className={`min-h-[40px] rounded-full border px-3.5 text-xs font-semibold ${
                      startIdx === idx ? 'border-brand bg-brand text-white' : 'border-clinical-outlineVariant bg-clinical-variant/60 dark:border-[#223550] dark:bg-[#1A2A42]'
                    }`}
                  >
                    {opt}
                  </button>
                ))}
              </div>
            </div>

            <div>
              <div className="mb-1.5 text-sm font-bold">{t(AiGuideStrings.symQHowOften, lang)}</div>
              <div className="flex flex-wrap gap-2">
                {freqOpts.map((opt, idx) => (
                  <button
                    key={opt}
                    type="button"
                    onClick={() => setFreqIdx(idx)}
                    className={`min-h-[40px] rounded-full border px-3.5 text-xs font-semibold ${
                      freqIdx === idx ? 'border-brand bg-brand text-white' : 'border-clinical-outlineVariant bg-clinical-variant/60 dark:border-[#223550] dark:bg-[#1A2A42]'
                    }`}
                  >
                    {opt}
                  </button>
                ))}
              </div>
            </div>

            <div>
              <div className="mb-1.5 text-sm font-bold">{t(AiGuideStrings.symQTrend, lang)}</div>
              <div className="flex flex-wrap gap-2">
                {trendOpts.map((opt, idx) => (
                  <button
                    key={opt}
                    type="button"
                    onClick={() => setTrendIdx(idx)}
                    className={`min-h-[40px] rounded-full border px-3.5 text-xs font-semibold ${
                      trendIdx === idx ? 'border-brand bg-brand text-white' : 'border-clinical-outlineVariant bg-clinical-variant/60 dark:border-[#223550] dark:bg-[#1A2A42]'
                    }`}
                  >
                    {opt}
                  </button>
                ))}
              </div>
            </div>

            <div>
              <div className="flex items-center justify-between text-sm font-bold">
                <span>{t(AiGuideStrings.symQSeverity, lang)}</span>
                <span className={`rounded-full px-2.5 py-0.5 text-xs ${severity >= 7 ? 'bg-emergency-container text-emergency-brand' : 'bg-brand-container text-brand'}`}>
                  {severity} / 10
                </span>
              </div>
              <input type="range" min={1} max={10} value={severity} onChange={(e) => setSeverity(Number(e.target.value))} className="mt-2 h-2 w-full accent-brand" />
            </div>

            <textarea
              rows={2}
              value={note}
              onChange={(e) => setNote(e.target.value)}
              placeholder={lang === 'HI' ? 'अपने शब्दों में बताएं (वैकल्पिक)' : lang === 'MR' ? 'तुमच्या शब्दांत सांगा (ऐच्छिक)' : 'Short note in your own words (optional)'}
              className={inputCls}
            />
          </Card>

          <div className="flex gap-2.5">
            <SecondaryBtn onClick={() => setStep(0)}>
              <ArrowLeft className="h-4 w-4" /> {t(AppStrings.back, lang)}
            </SecondaryBtn>
            <PrimaryBtn onClick={handleSave} className="flex-1">
              <ShieldCheck className="h-4 w-4" /> {t(AiGuideStrings.symSaveCheck, lang)}
            </PrimaryBtn>
          </div>
        </>
      )}

      {step === 2 && safety && (
        <>
          {safety.isEmergency ? (
            <EmergencyBanner lang={lang} signals={safety.matchedSignals} isCrisis={safety.isCrisisHelpline} />
          ) : (
            <Card tone="mint">
              <div className="text-sm font-bold">{safety.urgencyLevel}</div>
              <p className="mt-1 text-sm">{safety.guidance}</p>
            </Card>
          )}

          <Card>
            <h3 className="text-sm font-bold">{t(AiGuideStrings.symSummaryReported, lang)}</h3>
            <p className="mt-1 text-sm font-bold text-brand">{catLabel} • {t(organ.name, lang)} • {severity}/10</p>
            <div className="mt-2 flex flex-wrap gap-1.5 text-xs">
              {[startOpts[startIdx], freqOpts[freqIdx], trendOpts[trendIdx]].map((c) => (
                <span key={c} className="rounded-full bg-clinical-variant px-2.5 py-1 font-medium dark:bg-[#1A2A42]">{c}</span>
              ))}
            </div>
            {note && <p className="mt-2 text-xs text-clinical-secondary dark:text-[#A8BDD8]">{note}</p>}
          </Card>

          <Card className="space-y-3">
            <div className="flex items-center justify-between">
              <span className="text-sm font-bold flex items-center gap-1.5">
                <Sparkles className="h-4 w-4 text-brand" /> {t(organ.name, lang)} — {lang === 'HI' ? 'सरल सलाह' : lang === 'MR' ? 'सोपा सल्ला' : 'Simple Guidance'}
              </span>
              <button
                type="button"
                onClick={() => (isSpeaking ? onStopSpeak() : onSpeak(`${safety.urgencyLevel}. ${t(organ.guidance.whatMayBeHappening, lang)}`))}
                className="touch-target flex items-center justify-center rounded-full bg-brand-container text-brand"
              >
                {isSpeaking ? <Square className="h-4 w-4" /> : <Volume2 className="h-4 w-4" />}
              </button>
            </div>
            <p className="text-sm">{t(organ.guidance.whatMayBeHappening, lang)}</p>
            <div className="grid grid-cols-2 gap-2">
              <SecondaryBtn onClick={() => onNavigate('anatomy', organId)}>
                <Accessibility className="h-4 w-4" /> {t(AiGuideStrings.btnExplore3D, lang)}
              </SecondaryBtn>
              <PrimaryBtn
                onClick={() =>
                  onAskAi(
                    lang === 'HI'
                      ? `मुझे ${t(organ.name, lang)} में ${catLabel} है (${startOpts[startIdx]} से, ${freqOpts[freqIdx]}, ${trendOpts[trendIdx]}, ${severity}/10)। ${note}`
                      : lang === 'MR'
                      ? `मला ${t(organ.name, lang)} मध्ये ${catLabel} आहे (${startOpts[startIdx]} पासून, ${freqOpts[freqIdx]}, ${trendOpts[trendIdx]}, ${severity}/10). ${note}`
                      : `I have ${catLabel} near my ${organ.name.en} (started ${startOpts[startIdx]}, ${freqOpts[freqIdx]}, ${trendOpts[trendIdx]}, ${severity}/10). ${note}`
                  )
                }
              >
                <Sparkles className="h-4 w-4" /> {t(AiGuideStrings.symAskAiBtn, lang)}
              </PrimaryBtn>
            </div>
          </Card>

          <PrimaryBtn onClick={() => { setStep(0); setNote(''); setSafety(null); }} className="w-full">
            {t(AiGuideStrings.symLogAnother, lang)}
          </PrimaryBtn>
        </>
      )}

      <DisclaimerBanner lang={lang} />
    </div>
  );
};
