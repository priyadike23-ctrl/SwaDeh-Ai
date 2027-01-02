import React, { useMemo, useRef, useState } from 'react';
import {
  Accessibility,
  BookOpen,
  Camera,
  CheckCircle2,
  FileText,
  Loader2,
  Printer,
  Sparkles,
  Trash2,
  XCircle,
} from 'lucide-react';
import { findOrgan, ORGANS } from '../data/anatomyData';
import { AppState, DoctorVisit, LearningProgress, MedicalReport, ScreenId, t } from '../data/types';
import { extractReportFromPhoto } from '../services/aiClient';
import { matchLabOrgan } from '../services/safetyEngine';
import { Card, DisclaimerBanner, FieldLabel, inputCls, PrimaryBtn, SecondaryBtn } from '../components/Ui';

export const ReportsScreen: React.FC<{
  state: AppState;
  today: string;
  onAddReport: (r: Omit<MedicalReport, 'id' | 'createdAt'>) => void;
  onDeleteReport: (id: string) => void;
  onNavigate: (s: ScreenId, organId?: string) => void;
  onToast: (msg: string) => void;
}> = ({ state, today, onAddReport, onDeleteReport, onNavigate, onToast }) => {
  const { language: lang, reports } = state;
  const [title, setTitle] = useState('');
  const [reportDate, setReportDate] = useState(today);
  const [labName, setLabName] = useState('');
  const [testsText, setTestsText] = useState('');
  const [verified, setVerified] = useState(false);
  const [sourceType, setSourceType] = useState<'MANUAL' | 'PHOTO_OCR'>('MANUAL');
  const [photoPreview, setPhotoPreview] = useState<string | null>(null);
  const [extracting, setExtracting] = useState(false);
  const [aiNote, setAiNote] = useState('');
  const fileRef = useRef<HTMLInputElement | null>(null);

  const handlePhoto = (file: File) => {
    const reader = new FileReader();
    reader.onload = () => {
      setPhotoPreview(String(reader.result));
      setSourceType('PHOTO_OCR');
      if (!title) setTitle(file.name.replace(/\.[^/.]+$/, '').slice(0, 40));
    };
    reader.readAsDataURL(file);
  };

  const handleExtractOcr = async () => {
    if (!photoPreview) return;
    setExtracting(true);
    const res = await extractReportFromPhoto(photoPreview, lang);
    if (res.error || !res.data) {
      onToast(res.error || 'Unable to read report photo.');
    } else {
      if (res.data.testsText) setTestsText(res.data.testsText);
      if (res.data.aiExplanation) setAiNote(res.data.aiExplanation);
      onToast(lang === 'HI' ? 'मान निकाले गए — कृपया रिपोर्ट से मिलाएँ।' : lang === 'MR' ? 'मूल्ये काढली — कृपया मूळ रिपोर्टशी तपासा.' : 'Values extracted — please verify against your paper report.');
    }
    setExtracting(false);
  };

  const handleSave = (e: React.FormEvent) => {
    e.preventDefault();
    if (!title.trim() || !testsText.trim()) {
      onToast(
        lang === 'HI' ? 'रिपोर्ट का नाम और मान लिखें।' : lang === 'MR' ? 'रिपोर्टचे नाव आणि मूल्ये लिहा.' : 'Please add a report title and test values.'
      );
      return;
    }
    const organId = matchLabOrgan(`${title} ${testsText}`);
    onAddReport({
      title: title.trim(),
      reportDate,
      labName: labName.trim() || 'Diagnostic Lab',
      sourceType,
      testsText: testsText.trim(),
      mappedOrganId: organId,
      aiExplanation:
        aiNote ||
        (lang === 'HI'
          ? 'रिपोर्ट के प्रिंटेड नॉर्मल रेंज को हमेशा अपने डॉक्टर के साथ मिलकर समझें।'
          : lang === 'MR'
          ? 'रिपोर्टमधील नॉर्मल रेंज नेहमी तुमच्या डॉक्टरांसोबत तपासा.'
          : 'Always review printed lab reference ranges together with a qualified doctor.'),
      userVerified: verified,
    });
    setTitle('');
    setLabName('');
    setTestsText('');
    setAiNote('');
    setVerified(false);
    setPhotoPreview(null);
    setSourceType('MANUAL');
    onToast(lang === 'HI' ? 'लैब रिपोर्ट सहेजी गई।' : lang === 'MR' ? 'लॅब रिपोर्ट जतन झाला.' : 'Lab report saved!');
  };

  return (
    <div className="screen-transition space-y-4 p-4 pb-6">
      <div>
        <h2 className="text-xl font-extrabold">
          {lang === 'HI' ? 'मेडिकल लैब रिपोर्ट' : lang === 'MR' ? 'वैद्यकीय लॅब रिपोर्ट' : 'Medical Lab Reports'}
        </h2>
        <p className="text-xs text-clinical-secondary dark:text-[#A8BDD8]">
          {lang === 'HI'
            ? 'रिपोर्ट दर्ज करें — यह अपने आप सही 3D अंग से जुड़ जाएगी।'
            : lang === 'MR'
            ? 'रिपोर्ट नोंदवा — तो आपोआप योग्य 3D अवयवाशी जोडला जाईल.'
            : 'Save lab values and automatically link them to the related body organ.'}
        </p>
      </div>

      <form onSubmit={handleSave} className="space-y-3 rounded-2xl border border-clinical-outlineVariant bg-clinical-surface p-4 shadow-sm dark:border-[#223550] dark:bg-[#111E30]">
        <input
          ref={fileRef}
          type="file"
          accept="image/*"
          className="hidden"
          onChange={(e) => {
            const f = e.target.files?.[0];
            if (f) handlePhoto(f);
          }}
        />
        <SecondaryBtn type="button" onClick={() => fileRef.current?.click()} className="w-full">
          <Camera className="h-4 w-4 text-brand" /> {lang === 'HI' ? 'रिपोर्ट की फ़ोटो जोड़ें' : lang === 'MR' ? 'रिपोर्टचा फोटो जोडा' : 'Attach Report Photo'}
        </SecondaryBtn>
        {photoPreview && (
          <div className="space-y-2">
            <img src={photoPreview} alt="Report preview" className="h-28 w-full rounded-xl object-cover border border-clinical-outlineVariant" />
            <SecondaryBtn type="button" onClick={handleExtractOcr} disabled={extracting} className="w-full">
              {extracting ? <Loader2 className="h-4 w-4 animate-spin text-brand" /> : <Sparkles className="h-4 w-4 text-brand" />}
              {lang === 'HI' ? 'फ़ोटो से मान निकालें (AI OCR)' : lang === 'MR' ? 'फोटोतून मूल्ये काढा (AI OCR)' : 'Extract Values from Photo (AI OCR)'}
            </SecondaryBtn>
          </div>
        )}
        <div>
          <FieldLabel>{lang === 'HI' ? 'रिपोर्ट का नाम' : lang === 'MR' ? 'रिपोर्टचे नाव' : 'Report Title'}</FieldLabel>
          <input type="text" value={title} onChange={(e) => setTitle(e.target.value)} placeholder="e.g., Blood Sugar & CBC Panel" className={inputCls} />
        </div>
        <div className="grid grid-cols-2 gap-2.5">
          <div>
            <FieldLabel>{lang === 'HI' ? 'तारीख' : lang === 'MR' ? 'तारीख' : 'Date'}</FieldLabel>
            <input type="date" value={reportDate} onChange={(e) => setReportDate(e.target.value)} className={inputCls} />
          </div>
          <div>
            <FieldLabel>{lang === 'HI' ? 'लैब का नाम' : lang === 'MR' ? 'लॅबचे नाव' : 'Lab Name'}</FieldLabel>
            <input type="text" value={labName} onChange={(e) => setLabName(e.target.value)} placeholder="e.g., District Lab" className={inputCls} />
          </div>
        </div>
        <div>
          <FieldLabel>{lang === 'HI' ? 'टेस्ट मान लिखें' : lang === 'MR' ? 'तपासणीची मूल्ये' : 'Test Values'}</FieldLabel>
          <textarea
            rows={3}
            value={testsText}
            onChange={(e) => setTestsText(e.target.value)}
            placeholder="e.g., Hemoglobin: 12.6 g/dL | HbA1c: 5.6% | TSH: 2.4 | Creatinine: 0.9"
            className={inputCls}
          />
        </div>
        <label className="touch-target flex cursor-pointer items-center gap-2.5 text-xs">
          <input type="checkbox" checked={verified} onChange={(e) => setVerified(e.target.checked)} className="h-5 w-5 accent-brand" />
          <span>{lang === 'HI' ? 'मैंने ये मान अपनी असली रिपोर्ट से मिला लिए हैं।' : lang === 'MR' ? 'मी ही मूल्ये मूळ रिपोर्टशी तपासली आहेत.' : 'I verified these numbers against my printed report.'}</span>
        </label>
        <PrimaryBtn type="submit" className="w-full">
          <FileText className="h-4 w-4" /> {lang === 'HI' ? 'रिपोर्ट सहेजें' : lang === 'MR' ? 'रिपोर्ट जतन करा' : 'Save Report'}
        </PrimaryBtn>
      </form>

      <div className="space-y-2.5">
        {reports.map((r) => {
          const organ = findOrgan(r.mappedOrganId);
          return (
            <Card key={r.id} className="space-y-2">
              <div className="flex items-start justify-between gap-2">
                <div>
                  <div className="flex flex-wrap items-center gap-1.5">
                    <span className="rounded-full bg-brand-container px-2 py-0.5 text-[10px] font-bold text-brand-onContainer">{r.reportDate}</span>
                    {r.userVerified && <span className="rounded-full bg-mint-container px-2 py-0.5 text-[10px] font-bold text-mint-onContainer">Verified</span>}
                    {r.sampleData && <span className="rounded-full bg-amber-container px-2 py-0.5 text-[10px] font-bold text-amber-onContainer">DEMO</span>}
                  </div>
                  <h4 className="mt-1 text-sm font-extrabold">{r.title}</h4>
                  <p className="text-[11px] text-clinical-muted">{r.labName}</p>
                </div>
                <button
                  type="button"
                  onClick={() => onDeleteReport(r.id)}
                  aria-label="Delete report"
                  className="touch-target flex items-center justify-center rounded-lg text-emergency-brand"
                >
                  <Trash2 className="h-4 w-4" />
                </button>
              </div>
              <p className="rounded-xl bg-clinical-variant/60 p-2.5 text-xs dark:bg-[#1A2A42]">{r.testsText}</p>
              <p className="text-xs text-clinical-secondary dark:text-[#A8BDD8]">{r.aiExplanation}</p>
              <button
                type="button"
                onClick={() => onNavigate('anatomy', organ.id)}
                className="min-h-[40px] inline-flex items-center gap-1.5 rounded-full bg-teal-container px-3.5 text-xs font-bold text-teal-onContainer"
              >
                <Accessibility className="h-3.5 w-3.5" /> {t(organ.name, lang)} — 3D
              </button>
            </Card>
          );
        })}
        {reports.length === 0 && (
          <Card className="text-center text-xs text-clinical-secondary dark:text-[#A8BDD8]">
            {lang === 'HI' ? 'अभी कोई रिपोर्ट सहेजी नहीं गई है।' : lang === 'MR' ? 'अजून कोणताही रिपोर्ट जतन केलेला नाही.' : 'No reports saved yet.'}
          </Card>
        )}
      </div>

      <DisclaimerBanner lang={lang} />
    </div>
  );
};

export const LearningCentreScreen: React.FC<{
  state: AppState;
  initialOrganId?: string;
  onSaveProgress: (prog: LearningProgress) => void;
  onNavigate: (s: ScreenId, organId?: string) => void;
}> = ({ state, initialOrganId, onSaveProgress, onNavigate }) => {
  const { language: lang, learningProgress } = state;
  const [organId, setOrganId] = useState(initialOrganId || state.selectedOrganId || 'heart');
  const [detailed, setDetailed] = useState(state.learningMode === 'STUDENT');
  const [answers, setAnswers] = useState<Record<number, number>>({});

  const organ = findOrgan(organId);
  const completedCount = learningProgress.filter((p) => p.lessonCompleted).length;
  const existingProg = learningProgress.find((p) => p.organId === organ.id);

  const selectOrgan = (id: string) => {
    setOrganId(id);
    setAnswers({});
  };

  const correctCount = organ.quiz.reduce(
    (sum, q, idx) => sum + (answers[idx] === q.correctIndex ? 1 : 0),
    0
  );

  return (
    <div className="screen-transition space-y-4 p-4 pb-6">
      <div className="overflow-hidden rounded-3xl relative h-36 shadow-sm">
        <img src="/images/learning_atlas.jpg" alt="Body learning atlas" className="h-full w-full object-cover" />
        <div className="absolute inset-0 bg-gradient-to-t from-[#09182F]/90 to-[#09182F]/20 p-4 flex flex-col justify-end text-white">
          <div className="text-[10px] font-bold uppercase tracking-wider text-[#6FE0B0]">
            {completedCount} / {ORGANS.length} {lang === 'HI' ? 'पाठ पूर्ण' : lang === 'MR' ? 'धडे पूर्ण' : 'lessons completed'}
          </div>
          <h2 className="text-lg font-extrabold">
            {lang === 'HI' ? 'शरीर सीखने का केंद्र' : lang === 'MR' ? 'शरीर शिक्षण केंद्र' : 'Body Learning Centre'}
          </h2>
        </div>
      </div>

      {/* Organ pills */}
      <div className="flex gap-2 overflow-x-auto no-scrollbar">
        {ORGANS.map((o) => {
          const done = learningProgress.some((p) => p.organId === o.id && p.lessonCompleted);
          return (
            <button
              key={o.id}
              type="button"
              onClick={() => selectOrgan(o.id)}
              className={`min-h-[40px] shrink-0 inline-flex items-center gap-1 rounded-full border px-3 text-xs font-bold ${
                o.id === organ.id ? 'border-brand bg-brand text-white' : 'border-clinical-outlineVariant bg-white dark:border-[#223550] dark:bg-[#111E30]'
              }`}
            >
              {done && <CheckCircle2 className="h-3.5 w-3.5 text-mint-brand" />}
              {t(o.name, lang)}
            </button>
          );
        })}
      </div>

      <Card className="space-y-3">
        <div className="flex items-start justify-between gap-2">
          <div>
            <h3 className="text-lg font-extrabold">{t(organ.name, lang)}</h3>
            <p className="text-xs font-semibold text-brand">{t(organ.system, lang)}</p>
          </div>
          <button
            type="button"
            onClick={() => setDetailed((d) => !d)}
            className="min-h-[38px] rounded-full bg-brand-container px-3 text-xs font-bold text-brand-onContainer"
          >
            {detailed ? (lang === 'HI' ? 'विस्तृत' : lang === 'MR' ? 'सविस्तर' : 'Detailed') : (lang === 'HI' ? 'सरल' : lang === 'MR' ? 'सोपे' : 'Basic')}
          </button>
        </div>
        <p className="text-sm leading-relaxed">
          {detailed ? t(organ.studentFunction, lang) : t(organ.everydayFunction, lang)}
        </p>
        <div className="rounded-xl bg-clinical-variant/60 p-3 text-xs dark:bg-[#1A2A42]">
          <strong>{lang === 'HI' ? 'यह कैसे काम करता है:' : lang === 'MR' ? 'हे कसे काम करते:' : 'How it works:'}</strong> {t(organ.howItWorks, lang)}
        </div>
        <SecondaryBtn onClick={() => onNavigate('anatomy', organ.id)} className="w-full">
          <Accessibility className="h-4 w-4 text-brand" /> {lang === 'HI' ? '3D मॉडल में देखें' : lang === 'MR' ? '3D मॉडेलमध्ये पहा' : 'Explore in 3D Body'}
        </SecondaryBtn>
      </Card>

      {/* Interactive Quiz */}
      <Card className="space-y-3">
        <div className="flex items-center justify-between">
          <span className="flex items-center gap-1.5 text-sm font-bold">
            <BookOpen className="h-4 w-4 text-brand" /> {lang === 'HI' ? 'त्वरित क्विज़' : lang === 'MR' ? 'त्वरित प्रश्नमंजुषा' : 'Quick Quiz'}
          </span>
          {existingProg && (
            <span className="rounded-full bg-mint-container px-2.5 py-0.5 text-[11px] font-bold text-mint-onContainer">
              Best: {existingProg.quizScore}/{existingProg.quizTotal}
            </span>
          )}
        </div>

        {organ.quiz.map((q, qIdx) => {
          const picked = answers[qIdx];
          return (
            <div key={qIdx} className="space-y-2 rounded-xl bg-clinical-variant/40 p-3 dark:bg-[#1A2A42]/50">
              <div className="text-sm font-bold">{qIdx + 1}. {t(q.prompt, lang)}</div>
              <div className="grid gap-1.5">
                {q.options.map((opt, optIdx) => {
                  const isPicked = picked === optIdx;
                  const isRight = optIdx === q.correctIndex;
                  let cls = 'border-clinical-outlineVariant bg-white dark:border-[#223550] dark:bg-[#111E30]';
                  if (picked !== undefined && isRight) cls = 'border-mint-brand bg-mint-container text-mint-onContainer';
                  else if (isPicked && !isRight) cls = 'border-emergency-brand bg-emergency-container text-emergency-onContainer';
                  return (
                    <button
                      key={optIdx}
                      type="button"
                      onClick={() => setAnswers((prev) => ({ ...prev, [qIdx]: optIdx }))}
                      className={`min-h-[42px] flex items-center justify-between rounded-xl border px-3 py-2 text-left text-xs font-semibold ${cls}`}
                    >
                      <span>{t(opt, lang)}</span>
                      {picked !== undefined && isRight && <CheckCircle2 className="h-4 w-4 shrink-0 text-mint-brand" />}
                      {isPicked && !isRight && <XCircle className="h-4 w-4 shrink-0 text-emergency-brand" />}
                    </button>
                  );
                })}
              </div>
              {picked !== undefined && (
                <p className="text-xs text-clinical-secondary dark:text-[#A8BDD8]">{t(q.explanation, lang)}</p>
              )}
            </div>
          );
        })}

        <PrimaryBtn
          type="button"
          className="w-full"
          disabled={Object.keys(answers).length < organ.quiz.length}
          onClick={() =>
            onSaveProgress({
              organId: organ.id,
              quizScore: correctCount,
              quizTotal: organ.quiz.length,
              lessonCompleted: true,
              completedAt: Date.now(),
            })
          }
        >
          <CheckCircle2 className="h-4 w-4" />
          {lang === 'HI'
            ? `पाठ पूर्ण सहेजें (${correctCount}/${organ.quiz.length})`
            : lang === 'MR'
            ? `धडा पूर्ण जतन करा (${correctCount}/${organ.quiz.length})`
            : `Save Progress (${correctCount}/${organ.quiz.length})`}
        </PrimaryBtn>
      </Card>
    </div>
  );
};

export const DoctorReportScreen: React.FC<{
  state: AppState;
  onSaveVisit: (v: Omit<DoctorVisit, 'id' | 'createdAt'>) => void;
  onToast: (msg: string) => void;
}> = ({ state, onSaveVisit, onToast }) => {
  const { language: lang, profile, symptoms, dailyLogs, reports, mealLogs, doctorVisits } = state;
  const [days, setDays] = useState(30);
  const [chiefConcern, setChiefConcern] = useState('');
  const [questions, setQuestions] = useState('');

  const cutoff = useMemo(() => Date.now() - days * 86400000, [days]);
  const recentSymptoms = symptoms.filter((s) => s.createdAt >= cutoff);
  const recentLogs = dailyLogs.slice(0, Math.min(dailyLogs.length, days));
  const avgWater = recentLogs.length ? Math.round(recentLogs.reduce((a, b) => a + b.waterMl, 0) / recentLogs.length) : 0;
  const avgSleep = recentLogs.length ? (recentLogs.reduce((a, b) => a + b.sleepHours, 0) / recentLogs.length).toFixed(1) : '0';

  const handleSave = () => {
    onSaveVisit({
      title: `Doctor Summary (${days}d)`,
      periodLabel: `Last ${days} days`,
      chiefConcern: chiefConcern.trim() || 'General review',
      questionsText: questions.trim(),
      notesSummary: `${recentSymptoms.length} symptoms, ${reports.length} lab reports, avg water ${avgWater}ml, avg sleep ${avgSleep}h.`,
    });
    onToast(lang === 'HI' ? 'विज़िट सारांश सहेजा गया।' : lang === 'MR' ? 'भेट सारांश जतन झाला.' : 'Visit record saved!');
  };

  return (
    <div className="screen-transition space-y-4 p-4 pb-6">
      <div className="no-print space-y-3">
        <h2 className="text-xl font-extrabold">
          {lang === 'HI' ? 'डॉक्टर विज़िट रिपोर्ट (PDF)' : lang === 'MR' ? 'डॉक्टर भेट रिपोर्ट (PDF)' : 'Doctor Visit Report'}
        </h2>
        <div className="flex gap-2">
          {[7, 30, 90].map((d) => (
            <button
              key={d}
              type="button"
              onClick={() => setDays(d)}
              className={`min-h-[40px] flex-1 rounded-xl border text-xs font-bold ${
                days === d ? 'border-brand bg-brand text-white' : 'border-clinical-outlineVariant bg-white dark:border-[#223550] dark:bg-[#111E30]'
              }`}
            >
              {d} {lang === 'HI' ? 'दिन' : lang === 'MR' ? 'दिवस' : 'days'}
            </button>
          ))}
        </div>
        <div>
          <FieldLabel>{lang === 'HI' ? 'मुख्य परेशानी' : lang === 'MR' ? 'मुख्य त्रास' : 'Main concern'}</FieldLabel>
          <input type="text" value={chiefConcern} onChange={(e) => setChiefConcern(e.target.value)} placeholder="e.g., Tiredness & evening headaches" className={inputCls} />
        </div>
        <div>
          <FieldLabel>{lang === 'HI' ? 'डॉक्टर से पूछने के प्रश्न' : lang === 'MR' ? 'डॉक्टरांना विचारायचे प्रश्न' : 'Questions for your doctor'}</FieldLabel>
          <textarea rows={2} value={questions} onChange={(e) => setQuestions(e.target.value)} placeholder="e.g., Should I check iron or vitamin D?" className={inputCls} />
        </div>
        <div className="grid grid-cols-2 gap-2">
          <SecondaryBtn type="button" onClick={handleSave}>
            <CheckCircle2 className="h-4 w-4 text-brand" /> {lang === 'HI' ? 'सहेजें' : lang === 'MR' ? 'जतन करा' : 'Save Record'}
          </SecondaryBtn>
          <PrimaryBtn type="button" onClick={() => window.print()}>
            <Printer className="h-4 w-4" /> {lang === 'HI' ? 'प्रिंट / PDF' : lang === 'MR' ? 'प्रिंट / PDF' : 'Print / PDF'}
          </PrimaryBtn>
        </div>
      </div>

      {/* Printable Preview Card */}
      <Card className="space-y-3 border-2 border-brand/20">
        <div className="border-b border-clinical-outlineVariant pb-2">
          <div className="text-[10px] font-bold uppercase tracking-wider text-brand">SwaDeh AI • Patient-Prepared Summary</div>
          <h3 className="text-lg font-extrabold">{profile.displayName}</h3>
          <p className="text-xs text-clinical-secondary">
            {profile.ageGroup} {profile.bloodGroup ? `• Blood Group: ${profile.bloodGroup}` : ''} • Period: Last {days} days
          </p>
        </div>

        <div className="text-xs space-y-1">
          <div><strong>Main concern:</strong> {chiefConcern || 'General wellness review'}</div>
          <div><strong>Existing conditions:</strong> {profile.existingConditions || 'None listed'}</div>
          <div><strong>Allergies:</strong> {profile.allergies || 'None listed'}</div>
        </div>

        <div className="grid grid-cols-3 gap-2 rounded-xl bg-clinical-variant/60 p-2.5 text-center text-xs dark:bg-[#1A2A42]">
          <div><div className="font-extrabold text-sm">{recentSymptoms.length}</div><div>Symptoms</div></div>
          <div><div className="font-extrabold text-sm">{avgWater} ml</div><div>Avg Water</div></div>
          <div><div className="font-extrabold text-sm">{avgSleep} h</div><div>Avg Sleep</div></div>
        </div>

        {recentSymptoms.length > 0 && (
          <div className="text-xs space-y-1">
            <div className="font-bold">Recorded Symptoms</div>
            {recentSymptoms.slice(0, 6).map((s) => (
              <div key={s.id} className="rounded-lg bg-clinical-variant/40 px-2.5 py-1.5 dark:bg-[#1A2A42]/60">
                • <strong>{s.category}</strong> ({t(findOrgan(s.organId).name, lang)}, {s.severity}/10) — {s.description} [{s.startedDate}]
              </div>
            ))}
          </div>
        )}

        {reports.length > 0 && (
          <div className="text-xs space-y-1">
            <div className="font-bold">Lab Reports ({reports.length})</div>
            {reports.slice(0, 4).map((r) => (
              <div key={r.id} className="rounded-lg bg-clinical-variant/40 px-2.5 py-1.5 dark:bg-[#1A2A42]/60">
                • <strong>{r.title}</strong> ({r.reportDate}): {r.testsText}
              </div>
            ))}
          </div>
        )}

        {mealLogs.length > 0 && (
          <div className="text-xs">
            <strong>Recent Meals Logged:</strong> {mealLogs.slice(0, 3).map((m) => m.foodText).join(' | ')}
          </div>
        )}

        {questions.trim() && (
          <div className="text-xs rounded-xl bg-brand-container/40 p-2.5">
            <strong>Questions for Doctor:</strong> {questions}
          </div>
        )}

        <p className="text-[10px] text-clinical-muted">
          Prepared by the patient for consultation support. Not a medical diagnosis. Generated by SwaDeh AI.
        </p>
      </Card>

      {doctorVisits.length > 0 && (
        <div className="no-print space-y-2">
          <h4 className="text-sm font-bold">{lang === 'HI' ? 'पिछली सहेजी गई रिपोर्ट' : lang === 'MR' ? 'मागील जतन केलेले रिपोर्ट' : 'Saved Visit Summaries'}</h4>
          {doctorVisits.map((dv) => (
            <Card key={dv.id} className="text-xs space-y-0.5">
              <div className="font-bold">{dv.title} — {dv.chiefConcern}</div>
              <div className="text-clinical-secondary dark:text-[#A8BDD8]">{dv.notesSummary}</div>
            </Card>
          ))}
        </div>
      )}
    </div>
  );
};
