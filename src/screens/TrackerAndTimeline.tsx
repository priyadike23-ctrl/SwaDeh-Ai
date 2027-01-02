import React, { useState } from 'react';
import {
  Activity,
  Bell,
  Clock,
  Droplets,
  Moon,
  Plus,
  Trash2,
  CheckCircle2,
  FileText,
} from 'lucide-react';
import { findOrgan } from '../data/anatomyData';
import { AppState, DailyHealthLog, Reminder, ScreenId, t } from '../data/types';
import { Card, DisclaimerBanner, FieldLabel, inputCls, PrimaryBtn, SecondaryBtn } from '../components/Ui';

export const TrackerScreen: React.FC<{
  state: AppState;
  today: string;
  onSaveDailyLog: (log: DailyHealthLog) => void;
  onAddReminder: (r: Omit<Reminder, 'id'>) => void;
  onToggleReminder: (id: string, enabled: boolean) => void;
  onDeleteReminder: (id: string) => void;
  onNavigate: (s: ScreenId) => void;
}> = ({ state, today, onSaveDailyLog, onAddReminder, onToggleReminder, onDeleteReminder, onNavigate }) => {
  const { language: lang, dailyLogs, reminders } = state;
  const existing = dailyLogs.find((d) => d.dateKey === today);

  const [waterMl, setWaterMl] = useState(existing?.waterMl ?? 1500);
  const [sleepHours, setSleepHours] = useState(existing?.sleepHours ?? 7);
  const [activityMinutes, setActivityMinutes] = useState(existing?.activityMinutes ?? 30);
  const [stressLevel, setStressLevel] = useState(existing?.stressLevel ?? 2);
  const [mood, setMood] = useState(existing?.mood ?? 'Good');
  const [mealsNote, setMealsNote] = useState(existing?.mealsNote ?? '');
  const [saved, setSaved] = useState(false);

  const [remTitle, setRemTitle] = useState('');
  const [remTime, setRemTime] = useState('09:00 AM');

  return (
    <div className="screen-transition space-y-4 p-4 pb-6">
      <div className="flex items-center justify-between">
        <h2 className="text-xl font-extrabold">
          {lang === 'HI' ? 'दैनिक स्वास्थ्य ट्रैकर' : lang === 'MR' ? 'दैनंदिन आरोग्य ट्रॅकर' : 'Daily Tracker'}
        </h2>
        <button
          type="button"
          onClick={() => onNavigate('timeline')}
          className="min-h-[40px] inline-flex items-center gap-1 rounded-full bg-brand-container px-3 text-xs font-bold text-brand-onContainer"
        >
          <Clock className="h-3.5 w-3.5" /> {lang === 'HI' ? 'इतिहास' : lang === 'MR' ? 'इतिहास' : 'Timeline'}
        </button>
      </div>

      <Card className="space-y-4">
        <div className="text-xs font-bold text-brand">{today}</div>

        {/* Water quick steppers */}
        <div>
          <div className="flex items-center justify-between text-sm font-bold">
            <span className="inline-flex items-center gap-1.5"><Droplets className="h-4 w-4 text-brand" /> {lang === 'HI' ? 'पानी' : lang === 'MR' ? 'पाणी' : 'Water'}</span>
            <span>{waterMl} ml / {state.profile.waterGoalMl} ml</span>
          </div>
          <div className="mt-2 flex gap-2">
            {[250, 500].map((amt) => (
              <SecondaryBtn key={amt} type="button" onClick={() => { setWaterMl((w) => w + amt); setSaved(false); }} className="flex-1 py-2 text-xs">
                + {amt} ml
              </SecondaryBtn>
            ))}
            <SecondaryBtn type="button" onClick={() => { setWaterMl((w) => Math.max(0, w - 250)); setSaved(false); }} className="py-2 text-xs">
              -250
            </SecondaryBtn>
          </div>
        </div>

        {/* Sleep */}
        <div>
          <div className="flex items-center justify-between text-sm font-bold">
            <span className="inline-flex items-center gap-1.5"><Moon className="h-4 w-4 text-teal-brand" /> {lang === 'HI' ? 'नींद' : lang === 'MR' ? 'झोप' : 'Sleep'}</span>
            <span>{sleepHours} hrs</span>
          </div>
          <input type="range" min={2} max={12} step={0.5} value={sleepHours} onChange={(e) => { setSleepHours(Number(e.target.value)); setSaved(false); }} className="mt-2 h-2 w-full accent-teal-brand" />
        </div>

        {/* Activity */}
        <div>
          <div className="flex items-center justify-between text-sm font-bold">
            <span className="inline-flex items-center gap-1.5"><Activity className="h-4 w-4 text-mint-brand" /> {lang === 'HI' ? 'गतिविधि' : lang === 'MR' ? 'हालचाल / चालणे' : 'Activity'}</span>
            <span>{activityMinutes} min</span>
          </div>
          <input type="range" min={0} max={150} step={5} value={activityMinutes} onChange={(e) => { setActivityMinutes(Number(e.target.value)); setSaved(false); }} className="mt-2 h-2 w-full accent-mint-brand" />
        </div>

        {/* Mood & Stress */}
        <div>
          <FieldLabel>{lang === 'HI' ? 'मूड' : lang === 'MR' ? 'मनःस्थिती' : 'Mood'}</FieldLabel>
          <div className="flex flex-wrap gap-2">
            {['Great', 'Good', 'Balanced', 'Tired', 'Stressed'].map((m) => (
              <button
                key={m}
                type="button"
                onClick={() => { setMood(m); setSaved(false); }}
                className={`min-h-[38px] rounded-full border px-3 text-xs font-semibold ${
                  mood === m ? 'border-brand bg-brand text-white' : 'border-clinical-outlineVariant bg-clinical-variant/50 dark:border-[#223550] dark:bg-[#1A2A42]'
                }`}
              >
                {m}
              </button>
            ))}
          </div>
        </div>

        <div>
          <FieldLabel>{lang === 'HI' ? 'भोजन नोट' : lang === 'MR' ? 'जेवणाची नोंद' : 'Meals note'}</FieldLabel>
          <input type="text" value={mealsNote} onChange={(e) => { setMealsNote(e.target.value); setSaved(false); }} placeholder="e.g., dal, roti, seasonal sabzi, curd" className={inputCls} />
        </div>

        <PrimaryBtn
          type="button"
          className="w-full"
          onClick={() => {
            onSaveDailyLog({
              id: `log_${today}`,
              dateKey: today,
              waterMl,
              sleepHours,
              activityMinutes,
              mealsNote,
              stressLevel,
              mood,
              energyLevel: 4,
              notes: '',
              updatedAt: Date.now(),
            });
            setSaved(true);
          }}
        >
          {saved ? <CheckCircle2 className="h-4 w-4" /> : null}
          {saved
            ? lang === 'HI' ? 'आज का रिकॉर्ड सहेजा गया' : lang === 'MR' ? 'आजची नोंद जतन झाली' : 'Saved for Today'
            : lang === 'HI' ? 'आज का रिकॉर्ड सहेजें' : lang === 'MR' ? 'आजची नोंद जतन करा' : 'Save Daily Log'}
        </PrimaryBtn>
      </Card>

      {/* Reminders */}
      <Card className="space-y-3">
        <div className="flex items-center gap-2 font-bold text-sm">
          <Bell className="h-4 w-4 text-brand" /> {lang === 'HI' ? 'याद दिलाने वाले (रिमाइंडर)' : lang === 'MR' ? 'स्मरणपत्रे (रिमाइंडर)' : 'Daily Reminders'}
        </div>
        {reminders.map((r) => (
          <div key={r.id} className="flex items-center justify-between gap-2 rounded-xl bg-clinical-variant/60 px-3 py-2.5 dark:bg-[#1A2A42]">
            <label className="flex flex-1 cursor-pointer items-center gap-2.5">
              <input type="checkbox" checked={r.enabled} onChange={(e) => onToggleReminder(r.id, e.target.checked)} className="h-5 w-5 accent-brand" />
              <div className="text-xs">
                <div className={`font-bold ${!r.enabled ? 'line-through opacity-50' : ''}`}>{r.title}</div>
                <div className="text-clinical-secondary dark:text-[#A8BDD8]">{r.timeLabel} • {r.frequency}</div>
              </div>
            </label>
            <button type="button" onClick={() => onDeleteReminder(r.id)} aria-label="Delete reminder" className="touch-target flex items-center justify-center rounded-lg text-emergency-brand">
              <Trash2 className="h-4 w-4" />
            </button>
          </div>
        ))}
        <div className="flex gap-2">
          <input type="text" value={remTitle} onChange={(e) => setRemTitle(e.target.value)} placeholder={lang === 'HI' ? 'नया रिमाइंडर…' : lang === 'MR' ? 'नवीन रिमाइंडर…' : 'New reminder…'} className={`${inputCls} flex-1`} />
          <input type="text" value={remTime} onChange={(e) => setRemTime(e.target.value)} className={`${inputCls} w-28`} />
          <button
            type="button"
            onClick={() => {
              if (!remTitle.trim()) return;
              onAddReminder({ title: remTitle.trim(), category: 'Habit', timeLabel: remTime, frequency: 'Daily', enabled: true });
              setRemTitle('');
            }}
            aria-label="Add reminder"
            className="touch-target flex items-center justify-center rounded-xl bg-brand px-3 text-white"
          >
            <Plus className="h-5 w-5" />
          </button>
        </div>
      </Card>

      <DisclaimerBanner lang={lang} />
    </div>
  );
};

export const TimelineScreen: React.FC<{
  state: AppState;
  onDeleteSymptom: (id: string) => void;
  onNavigate: (s: ScreenId, organId?: string) => void;
}> = ({ state, onDeleteSymptom, onNavigate }) => {
  const { language: lang, symptoms, dailyLogs, reports } = state;
  const [filter, setFilter] = useState<'all' | 'symptoms' | 'habits' | 'reports'>('all');

  return (
    <div className="screen-transition space-y-4 p-4 pb-6">
      <div className="flex items-center justify-between">
        <h2 className="text-xl font-extrabold">
          {lang === 'HI' ? 'स्वास्थ्य समयरेखा' : lang === 'MR' ? 'आरोग्य इतिहास' : 'Health Timeline'}
        </h2>
        <button type="button" onClick={() => onNavigate('doctor_report')} className="min-h-[40px] inline-flex items-center gap-1 rounded-full bg-brand-container px-3 text-xs font-bold text-brand-onContainer">
          <FileText className="h-3.5 w-3.5" /> PDF
        </button>
      </div>

      <div className="flex gap-2 overflow-x-auto no-scrollbar">
        {(['all', 'symptoms', 'habits', 'reports'] as const).map((f) => (
          <button
            key={f}
            type="button"
            onClick={() => setFilter(f)}
            className={`min-h-[38px] shrink-0 rounded-full border px-3.5 text-xs font-bold capitalize ${
              filter === f ? 'border-brand bg-brand text-white' : 'border-clinical-outlineVariant bg-white dark:border-[#223550] dark:bg-[#111E30]'
            }`}
          >
            {f}
          </button>
        ))}
      </div>

      {(filter === 'all' || filter === 'symptoms') && symptoms.map((s) => (
        <Card key={s.id} className="space-y-1.5">
          <div className="flex items-start justify-between gap-2">
            <div>
              <span className={`inline-block rounded-full px-2 py-0.5 text-[10px] font-bold ${s.emergencyFlag ? 'bg-emergency-container text-emergency-brand' : 'bg-amber-container text-amber-onContainer'}`}>
                Symptom • {s.severity}/10
              </span>
              <h4 className="mt-1 text-sm font-bold">{s.category} — {t(findOrgan(s.organId).name, lang)}</h4>
              <p className="text-xs text-clinical-secondary dark:text-[#A8BDD8]">{s.description}</p>
              <p className="text-[11px] text-clinical-muted">{s.startedDate} • {s.frequency}</p>
            </div>
            <button type="button" onClick={() => onDeleteSymptom(s.id)} aria-label="Delete symptom" className="touch-target flex items-center justify-center rounded-lg text-emergency-brand">
              <Trash2 className="h-4 w-4" />
            </button>
          </div>
        </Card>
      ))}

      {(filter === 'all' || filter === 'habits') && dailyLogs.map((d) => (
        <Card key={d.id}>
          <span className="inline-block rounded-full bg-mint-container px-2 py-0.5 text-[10px] font-bold text-mint-onContainer">Daily Log • {d.dateKey}</span>
          <div className="mt-1 text-sm font-bold">{d.waterMl}ml water • {d.sleepHours}h sleep • {d.activityMinutes}m active</div>
          {d.mealsNote && <p className="text-xs text-clinical-secondary dark:text-[#A8BDD8]">{d.mealsNote}</p>}
        </Card>
      ))}

      {(filter === 'all' || filter === 'reports') && reports.map((r) => (
        <Card key={r.id}>
          <span className="inline-block rounded-full bg-brand-container px-2 py-0.5 text-[10px] font-bold text-brand-onContainer">Lab Report • {r.reportDate}</span>
          <div className="mt-1 text-sm font-bold">{r.title}</div>
          <p className="text-xs text-clinical-secondary dark:text-[#A8BDD8]">{r.testsText}</p>
        </Card>
      ))}

      {symptoms.length === 0 && dailyLogs.length === 0 && reports.length === 0 && (
        <Card className="text-center text-sm text-clinical-secondary dark:text-[#A8BDD8]">
          {lang === 'HI' ? 'अभी कोई रिकॉर्ड नहीं है। लक्षण या दैनिक लॉग जोड़ें।' : lang === 'MR' ? 'अजून कोणतीही नोंद नाही.' : 'No records yet. Log a symptom, daily habit, or lab report to see your timeline.'}
        </Card>
      )}
    </div>
  );
};
