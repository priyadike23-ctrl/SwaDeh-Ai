import React, { useMemo, useRef, useState } from 'react';
import {
  AlertTriangle,
  BookOpen,
  CheckCircle2,
  FileText,
  MapPin,
  Phone,
  Plus,
  RotateCcw,
  ShieldAlert,
  Square,
  Volume2,
  ZoomIn,
  ZoomOut,
} from 'lucide-react';
import {
  ANGLE_HOTSPOTS,
  BODY_ANGLE_IMAGES,
  findOrgan,
  ORGAN_PREFERRED_ANGLE,
  ORGANS,
} from '../data/anatomyData';
import { AnatomyStrings } from '../data/strings';
import { AppState, BodyAngle, ScreenId, t, tList } from '../data/types';
import { assessSafety } from '../services/safetyEngine';
import { Card, DisclaimerBanner, EmergencyBanner, inputCls, PrimaryBtn, SecondaryBtn } from '../components/Ui';

const ANGLES: BodyAngle[] = ['FRONT', 'RIGHT_SIDE', 'BACK', 'LEFT_SIDE'];

export const AnatomyScreen: React.FC<{
  state: AppState;
  isSpeaking: boolean;
  onSelectOrgan: (id: string) => void;
  onSpeak: (text: string) => void;
  onStopSpeak: () => void;
  onSaveQuickSymptom: (organId: string, cat: string, desc: string, sev: number) => void;
  onNavigate: (screen: ScreenId, organId?: string) => void;
}> = ({ state, isSpeaking, onSelectOrgan, onSpeak, onStopSpeak, onSaveQuickSymptom, onNavigate }) => {
  const { language: lang, learningMode, symptoms, reports, selectedOrganId } = state;
  const [angle, setAngle] = useState<BodyAngle>('FRONT');
  const [zoom, setZoom] = useState(1);
  const [checkInText, setCheckInText] = useState('');
  const [painLevel, setPainLevel] = useState(4);
  const [savedNotice, setSavedNotice] = useState(false);
  const dragStartX = useRef<number | null>(null);

  const organ = findOrgan(selectedOrganId || 'heart');

  const symptomSummaryMap = useMemo(() => {
    const map: Record<string, { count: number; urgent: boolean }> = {};
    symptoms.forEach((s) => {
      const k = s.organId.toLowerCase();
      map[k] = {
        count: (map[k]?.count || 0) + 1,
        urgent: (map[k]?.urgent || false) || s.emergencyFlag || s.severity >= 8,
      };
    });
    return map;
  }, [symptoms]);

  const activeSafety = useMemo(
    () => assessSafety(`${organ.name.en} ${checkInText}`, painLevel, lang),
    [organ.name.en, checkInText, painLevel, lang]
  );

  const relatedReports = useMemo(
    () =>
      reports.filter(
        (r) =>
          r.mappedOrganId === organ.id ||
          organ.guidance.linkedLabKeywords.some((kw) => `${r.title} ${r.testsText}`.toLowerCase().includes(kw))
      ),
    [reports, organ]
  );

  const rotateAngle = (dir: 1 | -1) => {
    const idx = ANGLES.indexOf(angle);
    setAngle(ANGLES[(idx + dir + ANGLES.length) % ANGLES.length]);
  };

  const handleSelectOrgan = (id: string) => {
    onSelectOrgan(id);
    setSavedNotice(false);
    const pref = ORGAN_PREFERRED_ANGLE[id];
    if (pref) setAngle(pref);
  };

  return (
    <div className="screen-transition space-y-4 p-4 pb-6">
      {/* Angle Controls */}
      <div className="flex items-center justify-between gap-2">
        <div className="flex flex-1 rounded-2xl bg-clinical-variant p-1 dark:bg-[#1A2A42]">
          {ANGLES.map((a) => {
            const label =
              a === 'FRONT'
                ? t(AnatomyStrings.front, lang)
                : a === 'RIGHT_SIDE'
                ? t(AnatomyStrings.rightSide, lang)
                : a === 'BACK'
                ? t(AnatomyStrings.back, lang)
                : t(AnatomyStrings.leftSide, lang);
            return (
              <button
                key={a}
                type="button"
                onClick={() => setAngle(a)}
                className={`min-h-[40px] flex-1 rounded-xl text-xs font-bold transition ${
                  angle === a ? 'bg-white text-brand shadow-sm dark:bg-[#111E30] dark:text-[#8AB4FF]' : 'text-clinical-secondary dark:text-[#A8BDD8]'
                }`}
              >
                {label}
              </button>
            );
          })}
        </div>
      </div>

      {/* Interactive 4-Angle Photorealistic Turntable */}
      <div
        className="relative overflow-hidden rounded-3xl border border-clinical-outlineVariant bg-[#0B1726] shadow-md select-none touch-pan-y"
        style={{ height: '420px' }}
        onPointerDown={(e) => {
          dragStartX.current = e.clientX;
        }}
        onPointerUp={(e) => {
          if (dragStartX.current !== null) {
            const dx = e.clientX - dragStartX.current;
            if (Math.abs(dx) > 45) rotateAngle(dx < 0 ? 1 : -1);
          }
          dragStartX.current = null;
        }}
      >
        <div
          className="relative mx-auto h-full w-full transition-transform duration-300"
          style={{ transform: `scale(${zoom})`, transformOrigin: 'center center' }}
        >
          <img
            src={BODY_ANGLE_IMAGES[angle]}
            alt={`Human anatomy ${angle.toLowerCase()} view`}
            className="h-full w-full object-contain pointer-events-none"
            draggable={false}
          />
          {ANGLE_HOTSPOTS[angle].map((spot) => {
            const spotOrgan = findOrgan(spot.organId);
            const active = organ.id === spot.organId;
            const summary = symptomSummaryMap[spot.organId];
            const dotColor = summary?.urgent
              ? 'bg-emergency-brand ring-emergency-brand/40'
              : summary
              ? 'bg-amber-brand ring-amber-brand/40'
              : active
              ? 'bg-mint-brand ring-mint-brand/50'
              : 'bg-sky-400/90 ring-white/40';
            return (
              <button
                key={`${angle}_${spot.organId}`}
                type="button"
                aria-label={t(spotOrgan.name, lang)}
                onClick={(e) => {
                  e.stopPropagation();
                  handleSelectOrgan(spot.organId);
                }}
                style={{ left: `${spot.nx * 100}%`, top: `${spot.ny * 100}%` }}
                className={`absolute -translate-x-1/2 -translate-y-1/2 flex h-11 w-11 items-center justify-center rounded-full transition ${
                  active ? 'z-20' : 'z-10'
                }`}
              >
                <span className={`block rounded-full ring-4 transition-all ${dotColor} ${active ? 'h-4 w-4 scale-125' : spot.secondaryHighlight ? 'h-2.5 w-2.5 opacity-80' : 'h-3 w-3'}`} />
                {active && (
                  <span className="absolute -top-6 whitespace-nowrap rounded-full bg-[#09182F]/90 px-2.5 py-0.5 text-[11px] font-bold text-white shadow">
                    {t(spotOrgan.name, lang)}
                  </span>
                )}
              </button>
            );
          })}
        </div>

        {/* Zoom Controls */}
        <div className="absolute right-2.5 top-2.5 flex flex-col gap-1.5">
          <button
            type="button"
            aria-label="Zoom in"
            onClick={() => setZoom((z) => Math.min(2, Number((z + 0.25).toFixed(2))))}
            className="touch-target flex h-10 w-10 items-center justify-center rounded-full bg-white/90 text-clinical-ink shadow"
          >
            <ZoomIn className="h-4 w-4" />
          </button>
          <button
            type="button"
            aria-label="Zoom out"
            onClick={() => setZoom((z) => Math.max(1, Number((z - 0.25).toFixed(2))))}
            className="touch-target flex h-10 w-10 items-center justify-center rounded-full bg-white/90 text-clinical-ink shadow"
          >
            <ZoomOut className="h-4 w-4" />
          </button>
          <button
            type="button"
            aria-label="Reset zoom"
            onClick={() => {
              setZoom(1);
              setAngle('FRONT');
            }}
            className="touch-target flex h-10 w-10 items-center justify-center rounded-full bg-white/90 text-clinical-ink shadow"
          >
            <RotateCcw className="h-4 w-4" />
          </button>
        </div>

        {/* Legend & Swipe Hint */}
        <div className="absolute bottom-2 left-2 right-2 flex items-center justify-between rounded-full bg-[#09182F]/80 px-3 py-1.5 text-[10px] font-semibold text-white backdrop-blur-sm">
          <span>{lang === 'HI' ? 'दाएँ/बाएँ स्वाइप • अंग पर टैप करें' : lang === 'MR' ? 'डावीकडे/उजवीकडे स्वाइप करा • अवयवावर टॅप करा' : 'Swipe to rotate • Tap organ pin'}</span>
          <span className="flex items-center gap-2">
            <span className="inline-flex items-center gap-1"><span className="h-2 w-2 rounded-full bg-sky-400" />Info</span>
            <span className="inline-flex items-center gap-1"><span className="h-2 w-2 rounded-full bg-amber-brand" />Log</span>
            <span className="inline-flex items-center gap-1"><span className="h-2 w-2 rounded-full bg-emergency-brand" />Urgent</span>
          </span>
        </div>
      </div>

      {/* Organ Selector Pills */}
      <div className="flex gap-2 overflow-x-auto no-scrollbar pb-1">
        {ORGANS.map((o) => (
          <button
            key={o.id}
            type="button"
            onClick={() => handleSelectOrgan(o.id)}
            className={`min-h-[42px] shrink-0 rounded-full border px-3.5 text-xs font-bold transition ${
              o.id === organ.id
                ? 'border-brand bg-brand text-white'
                : 'border-clinical-outlineVariant bg-white text-clinical-ink dark:border-[#223550] dark:bg-[#111E30] dark:text-[#ECF3FC]'
            }`}
          >
            {t(o.name, lang)}
          </button>
        ))}
      </div>

      {/* Selected Organ Details Card */}
      <Card>
        <div className="flex items-start justify-between gap-2">
          <div>
            <h3 className="text-lg font-extrabold">{t(organ.name, lang)}</h3>
            <p className="text-xs font-semibold text-brand dark:text-[#8AB4FF]">{t(organ.system, lang)}</p>
          </div>
          <button
            type="button"
            onClick={() =>
              isSpeaking
                ? onStopSpeak()
                : onSpeak(
                    `${t(organ.name, lang)}. ${t(organ.everydayFunction, lang)} ${t(organ.guidance.whatMayBeHappening, lang)}`
                  )
            }
            aria-label={isSpeaking ? 'Stop reading' : 'Read aloud'}
            className="touch-target flex items-center justify-center rounded-full bg-brand-container text-brand dark:bg-[#143568] dark:text-[#8AB4FF]"
          >
            {isSpeaking ? <Square className="h-4 w-4" /> : <Volume2 className="h-5 w-5" />}
          </button>
        </div>

        <p className="mt-2.5 text-sm leading-relaxed">
          {learningMode === 'STUDENT' ? t(organ.studentFunction, lang) : t(organ.everydayFunction, lang)}
        </p>

        <div className="mt-3 flex gap-2">
          <PrimaryBtn onClick={() => onNavigate('symptoms', organ.id)} className="flex-1">
            <Plus className="h-4 w-4" />
            {lang === 'HI' ? 'लक्षण दर्ज करें' : lang === 'MR' ? 'लक्षण नोंदवा' : 'Log Symptom'}
          </PrimaryBtn>
          <SecondaryBtn onClick={() => onNavigate('learning', organ.id)}>
            <BookOpen className="h-4 w-4" />
            {lang === 'HI' ? 'पाठ' : lang === 'MR' ? 'धडा' : 'Lesson'}
          </SecondaryBtn>
        </div>
      </Card>

      {/* Organ Symptom Check-In */}
      <Card>
        <h4 className="text-sm font-bold">
          {lang === 'HI' ? 'यहाँ क्या परेशानी हो रही है?' : lang === 'MR' ? 'येथे काय त्रास होत आहे?' : 'Explain what you feel here'}
        </h4>
        <div className="mt-2 flex flex-wrap gap-1.5">
          {tList(organ.guidance.quickSymptoms, lang).map((sym) => (
            <button
              key={sym}
              type="button"
              onClick={() => setCheckInText((prev) => (prev.includes(sym) ? prev : prev ? `${prev}, ${sym}` : sym))}
              className="min-h-[38px] rounded-full border border-clinical-outlineVariant bg-clinical-variant/60 px-3 text-xs font-semibold dark:border-[#223550] dark:bg-[#1A2A42]"
            >
              + {sym}
            </button>
          ))}
        </div>
        <input
          type="text"
          value={checkInText}
          onChange={(e) => {
            setCheckInText(e.target.value);
            setSavedNotice(false);
          }}
          placeholder={lang === 'HI' ? 'जैसे: हल्का दर्द, जलन…' : lang === 'MR' ? 'उदा.: दुखणे, जळजळ…' : 'e.g., dull ache, burning, tightness…'}
          className={`${inputCls} mt-3`}
        />
        <div className="mt-3">
          <div className="flex items-center justify-between text-xs font-semibold">
            <span>{lang === 'HI' ? 'दर्द का स्तर' : lang === 'MR' ? 'वेदना पातळी' : 'Pain / Discomfort Level'}</span>
            <span className={`rounded-full px-2.5 py-0.5 font-bold ${painLevel >= 8 ? 'bg-emergency-container text-emergency-brand' : 'bg-brand-container text-brand'}`}>
              {painLevel} / 10
            </span>
          </div>
          <input
            type="range"
            min={1}
            max={10}
            value={painLevel}
            onChange={(e) => setPainLevel(Number(e.target.value))}
            className="mt-2 h-2 w-full accent-brand"
          />
        </div>

        {(activeSafety.isEmergency || painLevel >= 8) && (
          <div className="mt-3">
            <EmergencyBanner lang={lang} signals={activeSafety.matchedSignals} />
          </div>
        )}

        {!activeSafety.isEmergency && painLevel >= 5 && (
          <div className="mt-3 rounded-xl border border-amber-brand/40 bg-amber-container/70 p-3 text-xs text-amber-onContainer">
            <div className="font-bold flex items-center gap-1.5">
              <AlertTriangle className="h-4 w-4 text-amber-brand" />
              {t(AnatomyStrings.appointmentTitle, lang)}
            </div>
            <p className="mt-1">{activeSafety.guidance}</p>
            <div className="mt-2 flex gap-2">
              <button type="button" onClick={() => onNavigate('finder')} className="min-h-[38px] flex-1 rounded-lg bg-amber-brand px-2.5 font-bold text-white inline-flex items-center justify-center gap-1">
                <MapPin className="h-3.5 w-3.5" /> {lang === 'HI' ? 'डॉक्टर खोजें' : lang === 'MR' ? 'डॉक्टर शोधा' : 'Find Doctor'}
              </button>
              <button type="button" onClick={() => onNavigate('doctor_report')} className="min-h-[38px] flex-1 rounded-lg bg-white px-2.5 font-bold text-amber-onContainer border border-amber-brand/30 inline-flex items-center justify-center gap-1">
                <FileText className="h-3.5 w-3.5" /> {lang === 'HI' ? 'रिपोर्ट बनाएँ' : lang === 'MR' ? 'रिपोर्ट बनवा' : 'Doctor Report'}
              </button>
            </div>
          </div>
        )}

        <PrimaryBtn
          type="button"
          className="mt-3 w-full"
          onClick={() => {
            onSaveQuickSymptom(organ.id, 'Pain', checkInText.trim() || `${t(organ.name, lang)} check-in`, painLevel);
            setSavedNotice(true);
          }}
        >
          {savedNotice ? <CheckCircle2 className="h-4 w-4" /> : <Plus className="h-4 w-4" />}
          {savedNotice
            ? lang === 'HI' ? 'लक्षण सहेज लिया गया' : lang === 'MR' ? 'लक्षण जतन झाले' : 'Saved to Symptoms & Report'
            : lang === 'HI' ? 'लक्षण व रिपोर्ट में सेव करें' : lang === 'MR' ? 'लक्षण व रिपोर्टमध्ये सेव्ह करा' : 'Save to Symptoms & Report'}
        </PrimaryBtn>
      </Card>

      {/* Precautions, What to Avoid & Warning Signs */}
      <Card tone="mint">
        <h4 className="flex items-center gap-1.5 text-sm font-bold">
          <CheckCircle2 className="h-4 w-4 text-mint-brand" /> {t(AnatomyStrings.whatMayHappen, lang)}
        </h4>
        <p className="mt-1.5 text-sm">{t(organ.guidance.whatMayBeHappening, lang)}</p>
        <h5 className="mt-3 text-xs font-bold uppercase tracking-wide opacity-80">{t(AnatomyStrings.precautionsTitle, lang)}</h5>
        <ul className="mt-1.5 space-y-1 text-sm">
          {tList(organ.guidance.precautions, lang).map((p) => (
            <li key={p}>• {p}</li>
          ))}
        </ul>
      </Card>

      <Card tone="amber">
        <h4 className="text-sm font-bold">{t(AnatomyStrings.avoidTitle, lang)}</h4>
        <ul className="mt-1.5 space-y-1 text-sm">
          {tList(organ.guidance.avoidList, lang).map((a) => (
            <li key={a}>• {a}</li>
          ))}
        </ul>
      </Card>

      <Card tone="red">
        <h4 className="flex items-center gap-1.5 text-sm font-bold">
          <ShieldAlert className="h-4 w-4 text-emergency-brand" /> {t(AnatomyStrings.warningSignsTitle, lang)}
        </h4>
        <ul className="mt-1.5 space-y-1 text-sm">
          {tList(organ.guidance.warningSigns, lang).map((w) => (
            <li key={w}>• {w}</li>
          ))}
        </ul>
        <div className="mt-3 flex gap-2">
          <a href="tel:112" className="touch-target flex-1 inline-flex items-center justify-center gap-1.5 rounded-xl bg-emergency-brand text-xs font-bold text-white">
            <Phone className="h-3.5 w-3.5" /> 112
          </a>
          <a href="tel:108" className="touch-target flex-1 inline-flex items-center justify-center gap-1.5 rounded-xl bg-white text-xs font-bold text-emergency-brand border border-emergency-brand/30">
            <Phone className="h-3.5 w-3.5" /> 108
          </a>
        </div>
      </Card>

      {relatedReports.length > 0 && (
        <Card>
          <h4 className="text-sm font-bold">{lang === 'HI' ? 'संबंधित लैब रिपोर्ट' : lang === 'MR' ? 'संबंधित लॅब रिपोर्ट' : 'Related Lab Reports'}</h4>
          <div className="mt-2 space-y-2">
            {relatedReports.map((r) => (
              <div key={r.id} className="rounded-xl bg-clinical-variant/60 p-2.5 text-xs dark:bg-[#1A2A42]">
                <div className="font-bold">{r.title}</div>
                <div className="text-clinical-secondary dark:text-[#A8BDD8]">{r.testsText}</div>
              </div>
            ))}
          </div>
        </Card>
      )}

      <DisclaimerBanner lang={lang} />
    </div>
  );
};
