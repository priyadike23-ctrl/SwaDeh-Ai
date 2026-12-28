import React, { useState } from 'react';
import {
  BookOpen,
  ChevronRight,
  Clock,
  Download,
  FileText,
  Hospital,
  KeyRound,
  LogOut,
  MapPin,
  Moon,
  Phone,
  Settings,
  Smartphone,
  Sparkles,
  Stethoscope,
  Sun,
  Trash2,
  Users,
  Utensils,
} from 'lucide-react';
import { AGE_GROUPS } from '../data/nutritionData';
import { LANG_META } from '../data/strings';
import { AppLanguage, AppState, LearningMode, ScreenId } from '../data/types';
import { getSessionGeminiKey, setSessionGeminiKey } from '../services/storage';
import { Card, DisclaimerBanner, FieldLabel, inputCls, PrimaryBtn, SecondaryBtn } from '../components/Ui';

export const MoreHubScreen: React.FC<{
  state: AppState;
  canInstall: boolean;
  onInstall: () => void;
  onNavigate: (s: ScreenId) => void;
}> = ({ state, canInstall, onInstall, onNavigate }) => {
  const { language: lang, profile, learningProgress } = state;
  const completedLessons = learningProgress.filter((p) => p.lessonCompleted).length;

  const items: Array<{ id: ScreenId; icon: React.ComponentType<{ className?: string }>; label: string; sub: string; tint: string }> = [
    { id: 'symptoms', icon: Stethoscope, label: lang === 'HI' ? 'लक्षण जांचें' : lang === 'MR' ? 'लक्षण तपासा' : 'Symptom Check-In', sub: `${state.symptoms.length} logged`, tint: 'bg-brand-container text-brand' },
    { id: 'timeline', icon: Clock, label: lang === 'HI' ? 'स्वास्थ्य समयरेखा' : lang === 'MR' ? 'आरोग्य इतिहास' : 'Health Timeline', sub: 'Symptoms, logs & reports', tint: 'bg-teal-container text-teal-onContainer' },
    { id: 'nutrition', icon: Utensils, label: lang === 'HI' ? 'किफ़ायती भोजन गाइड' : lang === 'MR' ? 'परवडणारे अन्न गाइड' : 'Affordable Nutrition', sub: `${state.mealLogs.length} meals logged`, tint: 'bg-amber-container text-amber-onContainer' },
    { id: 'family', icon: Users, label: lang === 'HI' ? 'परिवार प्रोफ़ाइल' : lang === 'MR' ? 'कुटुंब प्रोफाईल' : 'Family Profiles', sub: `${state.familyMembers.length + 1} members`, tint: 'bg-mint-container text-mint-onContainer' },
    { id: 'reports', icon: FileText, label: lang === 'HI' ? 'मेडिकल लैब रिपोर्ट' : lang === 'MR' ? 'वैद्यकीय लॅब रिपोर्ट' : 'Lab Reports', sub: `${state.reports.length} saved`, tint: 'bg-brand-container text-brand' },
    { id: 'learning', icon: BookOpen, label: lang === 'HI' ? 'सीखने का केंद्र' : lang === 'MR' ? 'शिक्षण केंद्र' : 'Learning Centre', sub: `${completedLessons}/10 completed`, tint: 'bg-teal-container text-teal-onContainer' },
    { id: 'doctor_report', icon: FileText, label: lang === 'HI' ? 'डॉक्टर रिपोर्ट (PDF)' : lang === 'MR' ? 'डॉक्टर रिपोर्ट (PDF)' : 'Doctor Report PDF', sub: 'Print or save summary', tint: 'bg-mint-container text-mint-onContainer' },
    { id: 'finder', icon: MapPin, label: lang === 'HI' ? 'नज़दीकी अस्पताल / जन औषधि' : lang === 'MR' ? 'जवळचे रुग्णालय / जन औषधी' : 'Find Clinics & PHC', sub: 'Maps & 112 / 108', tint: 'bg-emergency-container text-emergency-brand' },
    { id: 'settings', icon: Settings, label: lang === 'HI' ? 'सेटिंग्स और गोपनीयता' : lang === 'MR' ? 'सेटिंग्ज आणि गोपनीयता' : 'Settings & Privacy', sub: `${LANG_META[lang].nativeLabel} • Data controls`, tint: 'bg-clinical-variant text-clinical-ink dark:bg-[#1A2A42] dark:text-white' },
  ];

  return (
    <div className="screen-transition space-y-4 p-4 pb-6">
      <Card tone="blue" className="flex items-center justify-between gap-3">
        <div>
          <h2 className="text-lg font-extrabold">{profile.displayName}</h2>
          <p className="text-xs opacity-85">
            {LANG_META[lang].nativeLabel} • {state.authUser?.isLocalPreview ? 'Local Preview' : state.authUser?.email}
          </p>
        </div>
        <span className="rounded-full bg-white/80 px-3 py-1 text-xs font-bold text-brand">
          {state.learningMode === 'FAMILY' ? 'Family' : state.learningMode === 'STUDENT' ? 'Detailed' : 'Basic'}
        </span>
      </Card>

      {canInstall && (
        <PrimaryBtn onClick={onInstall} className="w-full">
          <Smartphone className="h-4 w-4" />
          {lang === 'HI' ? 'होम स्क्रीन पर जोड़ें (ऐप जैसा)' : lang === 'MR' ? 'होम स्क्रीनवर जोडा (अॅपसारखे)' : 'Add to Home Screen (Install App)'}
        </PrimaryBtn>
      )}

      <div className="space-y-2">
        {items.map((item) => (
          <button
            key={item.id}
            type="button"
            onClick={() => onNavigate(item.id)}
            className="touch-target flex w-full items-center gap-3 rounded-2xl border border-clinical-outlineVariant bg-clinical-surface p-3.5 text-left shadow-sm transition active:scale-[0.99] dark:border-[#223550] dark:bg-[#111E30]"
          >
            <div className={`flex h-10 w-10 shrink-0 items-center justify-center rounded-xl ${item.tint}`}>
              <item.icon className="h-5 w-5" />
            </div>
            <div className="flex-1 min-w-0">
              <div className="text-sm font-bold truncate">{item.label}</div>
              <div className="text-[11px] text-clinical-secondary dark:text-[#A8BDD8]">{item.sub}</div>
            </div>
            <ChevronRight className="h-4 w-4 text-clinical-muted shrink-0" />
          </button>
        ))}
      </div>

      <DisclaimerBanner lang={lang} />
    </div>
  );
};

export const FinderScreen: React.FC<{ state: AppState }> = ({ state }) => {
  const { language: lang } = state;
  const links = [
    { label: lang === 'HI' ? 'सरकारी अस्पताल / PHC' : lang === 'MR' ? 'सरकारी रुग्णालय / PHC' : 'Government Hospital / PHC', q: 'government hospital PHC near me' },
    { label: lang === 'HI' ? 'जन औषधि केंद्र (सस्ती दवा)' : lang === 'MR' ? 'जन औषधी केंद्र (स्वस्त औषधे)' : 'Jan Aushadhi Kendra (Generic Meds)', q: 'Jan Aushadhi Kendra near me' },
    { label: lang === 'HI' ? 'नज़दीकी मेडिकल स्टोर' : lang === 'MR' ? 'जवळचे मेडिकल स्टोअर' : 'Pharmacy / Chemist', q: 'pharmacy near me' },
    { label: lang === 'HI' ? 'डॉक्टर क्लिनिक' : lang === 'MR' ? 'डॉक्टर क्लिनिक' : 'General Physician Clinic', q: 'doctor clinic near me' },
    { label: lang === 'HI' ? 'जांच लैब' : lang === 'MR' ? 'तपासणी लॅब' : 'Diagnostic Lab', q: 'diagnostic pathology lab near me' },
  ];

  return (
    <div className="screen-transition space-y-4 p-4 pb-6">
      <div>
        <h2 className="text-xl font-extrabold">
          {lang === 'HI' ? 'नज़दीकी स्वास्थ्य सेवाएँ' : lang === 'MR' ? 'जवळच्या आरोग्य सेवा' : 'Find Care Nearby'}
        </h2>
        <p className="text-xs text-clinical-secondary dark:text-[#A8BDD8]">
          {lang === 'HI'
            ? 'किफ़ायती सरकारी अस्पताल, जन औषधि और क्लिनिक Google Maps में खोलें।'
            : lang === 'MR'
            ? 'सरकारी रुग्णालय, जन औषधी आणि क्लिनिक Google Maps मध्ये शोधा.'
            : 'Opens Google Maps directly for affordable care, generic medicines, and emergency hospitals.'}
        </p>
      </div>

      <Card tone="red" className="space-y-2.5">
        <div className="text-sm font-extrabold">
          {lang === 'HI' ? 'आपातकालीन हेल्पलाइन (भारत)' : lang === 'MR' ? 'आपत्कालीन हेल्पलाइन (भारत)' : 'Emergency Helplines (India)'}
        </div>
        <div className="grid grid-cols-3 gap-2">
          <a href="tel:112" className="touch-target flex flex-col items-center justify-center rounded-xl bg-emergency-brand py-2 text-white font-bold">
            <Phone className="h-4 w-4" /><span className="text-sm">112</span><span className="text-[10px]">All</span>
          </a>
          <a href="tel:108" className="touch-target flex flex-col items-center justify-center rounded-xl bg-white py-2 text-emergency-brand border border-emergency-brand/30 font-bold">
            <Phone className="h-4 w-4" /><span className="text-sm">108</span><span className="text-[10px]">Amb</span>
          </a>
          <a href="tel:14416" className="touch-target flex flex-col items-center justify-center rounded-xl bg-white py-2 text-emergency-brand border border-emergency-brand/30 font-bold">
            <Phone className="h-4 w-4" /><span className="text-sm">14416</span><span className="text-[10px]">Mind</span>
          </a>
        </div>
      </Card>

      <div className="space-y-2">
        {links.map((l) => (
          <a
            key={l.q}
            href={`https://www.google.com/maps/search/?api=1&query=${encodeURIComponent(l.q)}`}
            target="_blank"
            rel="noreferrer"
            className="touch-target flex items-center justify-between gap-3 rounded-2xl border border-clinical-outlineVariant bg-clinical-surface p-4 shadow-sm dark:border-[#223550] dark:bg-[#111E30]"
          >
            <span className="flex items-center gap-3 text-sm font-bold">
              <Hospital className="h-5 w-5 text-brand" /> {l.label}
            </span>
            <MapPin className="h-4 w-4 text-brand shrink-0" />
          </a>
        ))}
      </div>

      <DisclaimerBanner lang={lang} />
    </div>
  );
};

export const SettingsScreen: React.FC<{
  state: AppState;
  canInstall: boolean;
  onInstall: () => void;
  onUpdateState: (patch: Partial<AppState>) => void;
  onUpdateProfile: (patch: Partial<AppState['profile']>) => void;
  onLoadDemo: () => void;
  onDeleteAll: () => void;
  onSignOut: () => void;
  onToast: (msg: string) => void;
}> = ({ state, canInstall, onInstall, onUpdateState, onUpdateProfile, onLoadDemo, onDeleteAll, onSignOut, onToast }) => {
  const { language: lang, profile } = state;
  const [aiKey, setAiKey] = useState(getSessionGeminiKey());
  const [confirmDelete, setConfirmDelete] = useState(false);

  const exportData = () => {
    const blob = new Blob([JSON.stringify(state, null, 2)], { type: 'application/json' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = `swadeh-ai-backup-${new Date().toISOString().slice(0, 10)}.json`;
    a.click();
    URL.revokeObjectURL(url);
    onToast('Backup JSON downloaded.');
  };

  return (
    <div className="screen-transition space-y-4 p-4 pb-6">
      <h2 className="text-xl font-extrabold">
        {lang === 'HI' ? 'सेटिंग्स और गोपनीयता' : lang === 'MR' ? 'सेटिंग्ज आणि गोपनीयता' : 'Settings & Privacy'}
      </h2>

      {/* Language & Level */}
      <Card className="space-y-3">
        <FieldLabel>{lang === 'HI' ? 'ऐप की भाषा' : lang === 'MR' ? 'अॅपची भाषा' : 'App Language'}</FieldLabel>
        <div className="flex rounded-xl bg-clinical-variant p-1 dark:bg-[#1A2A42]">
          {(['EN', 'HI', 'MR'] as AppLanguage[]).map((l) => (
            <button
              key={l}
              type="button"
              onClick={() => onUpdateState({ language: l, profile: { ...profile, language: l } })}
              className={`min-h-[40px] flex-1 rounded-lg text-xs font-bold ${
                lang === l ? 'bg-white text-brand shadow-sm dark:bg-[#111E30]' : 'text-clinical-secondary dark:text-[#A8BDD8]'
              }`}
            >
              {LANG_META[l].nativeLabel}
            </button>
          ))}
        </div>

        <FieldLabel>{lang === 'HI' ? 'समझाने का स्तर' : lang === 'MR' ? 'समजावण्याची पातळी' : 'Experience Level'}</FieldLabel>
        <div className="flex rounded-xl bg-clinical-variant p-1 dark:bg-[#1A2A42]">
          {([
            { id: 'EVERYDAY' as LearningMode, label: 'Basic' },
            { id: 'FAMILY' as LearningMode, label: 'Family' },
            { id: 'STUDENT' as LearningMode, label: 'Detailed' },
          ]).map((m) => (
            <button
              key={m.id}
              type="button"
              onClick={() => onUpdateState({ learningMode: m.id, profile: { ...profile, learningMode: m.id } })}
              className={`min-h-[40px] flex-1 rounded-lg text-xs font-bold ${
                state.learningMode === m.id ? 'bg-white text-brand shadow-sm dark:bg-[#111E30]' : 'text-clinical-secondary dark:text-[#A8BDD8]'
              }`}
            >
              {m.label}
            </button>
          ))}
        </div>

        <div className="flex items-center justify-between pt-1">
          <span className="flex items-center gap-2 text-sm font-semibold">
            {state.darkTheme ? <Moon className="h-4 w-4 text-brand" /> : <Sun className="h-4 w-4 text-amber-brand" />} Dark Theme
          </span>
          <input
            type="checkbox"
            checked={state.darkTheme}
            onChange={(e) => onUpdateState({ darkTheme: e.target.checked })}
            className="h-5 w-5 accent-brand"
          />
        </div>
        <div className="flex items-center justify-between">
          <span className="text-sm font-semibold">Reduced Motion</span>
          <input
            type="checkbox"
            checked={state.reducedMotion}
            onChange={(e) => onUpdateState({ reducedMotion: e.target.checked })}
            className="h-5 w-5 accent-brand"
          />
        </div>
      </Card>

      {/* Profile Edit */}
      <Card className="space-y-2.5">
        <h3 className="text-sm font-bold">{lang === 'HI' ? 'व्यक्तिगत प्रोफ़ाइल' : lang === 'MR' ? 'वैयक्तिक प्रोफाईल' : 'Personal Profile'}</h3>
        <input
          type="text"
          value={profile.displayName}
          onChange={(e) => onUpdateProfile({ displayName: e.target.value })}
          placeholder="Display Name"
          className={inputCls}
        />
        <div className="grid grid-cols-2 gap-2">
          <select value={profile.ageGroup} onChange={(e) => onUpdateProfile({ ageGroup: e.target.value })} className={inputCls}>
            {AGE_GROUPS.map((a) => <option key={a} value={a}>{a}</option>)}
          </select>
          <input
            type="text"
            value={profile.bloodGroup}
            onChange={(e) => onUpdateProfile({ bloodGroup: e.target.value })}
            placeholder="Blood Group (e.g. O+)"
            className={inputCls}
          />
        </div>
        <input
          type="text"
          value={profile.existingConditions}
          onChange={(e) => onUpdateProfile({ existingConditions: e.target.value })}
          placeholder="Existing conditions (optional)"
          className={inputCls}
        />
        <input
          type="text"
          value={profile.allergies}
          onChange={(e) => onUpdateProfile({ allergies: e.target.value })}
          placeholder="Allergies (optional)"
          className={inputCls}
        />
        <div className="grid grid-cols-3 gap-2">
          <div>
            <FieldLabel>Water (ml)</FieldLabel>
            <input type="number" value={profile.waterGoalMl} onChange={(e) => onUpdateProfile({ waterGoalMl: Number(e.target.value) || 2000 })} className={inputCls} />
          </div>
          <div>
            <FieldLabel>Sleep (h)</FieldLabel>
            <input type="number" step={0.5} value={profile.sleepGoalHours} onChange={(e) => onUpdateProfile({ sleepGoalHours: Number(e.target.value) || 7.5 })} className={inputCls} />
          </div>
          <div>
            <FieldLabel>Active (m)</FieldLabel>
            <input type="number" value={profile.activityGoalMin} onChange={(e) => onUpdateProfile({ activityGoalMin: Number(e.target.value) || 30 })} className={inputCls} />
          </div>
        </div>
      </Card>

      {/* Optional Gemini AI Key (session only) */}
      <Card className="space-y-2">
        <div className="flex items-center gap-2 text-sm font-bold">
          <KeyRound className="h-4 w-4 text-brand" /> Live Gemini AI Key (Optional)
        </div>
        <p className="text-xs text-clinical-secondary dark:text-[#A8BDD8]">
          Stored only for this browser tab session (never saved permanently). Without a key, SwaDeh AI provides verified public-health summaries (WHO / NHS / MedlinePlus / ICMR-NIN).
        </p>
        <div className="flex gap-2">
          <input
            type="password"
            value={aiKey}
            onChange={(e) => setAiKey(e.target.value)}
            placeholder="Paste Gemini API key (optional)"
            className={`${inputCls} flex-1`}
          />
          <SecondaryBtn
            type="button"
            onClick={() => {
              setSessionGeminiKey(aiKey);
              onToast(aiKey.trim() ? 'Session Gemini key active!' : 'Cleared session key.');
            }}
          >
            Save
          </SecondaryBtn>
        </div>
      </Card>

      {/* Install PWA */}
      <Card className="space-y-2">
        <div className="flex items-center gap-2 text-sm font-bold">
          <Smartphone className="h-4 w-4 text-mint-brand" /> Install as App (Add to Home Screen)
        </div>
        {canInstall ? (
          <PrimaryBtn onClick={onInstall} className="w-full">
            Install SwaDeh AI
          </PrimaryBtn>
        ) : (
          <p className="text-xs text-clinical-secondary dark:text-[#A8BDD8]">
            On Android Chrome tap <strong>⋮ → Add to Home screen</strong>. On iPhone Safari tap <strong>Share → Add to Home Screen</strong> to open full-screen like a native app.
          </p>
        )}
      </Card>

      {/* Data Controls */}
      <Card className="space-y-2.5">
        <SecondaryBtn onClick={onLoadDemo} className="w-full">
          <Sparkles className="h-4 w-4 text-brand" /> Load Demo Sample Data
        </SecondaryBtn>
        <SecondaryBtn onClick={exportData} className="w-full">
          <Download className="h-4 w-4 text-brand" /> Export My Data (JSON)
        </SecondaryBtn>
        {!confirmDelete ? (
          <SecondaryBtn onClick={() => setConfirmDelete(true)} className="w-full border-emergency-brand/40 text-emergency-brand">
            <Trash2 className="h-4 w-4" /> Delete All Local Data
          </SecondaryBtn>
        ) : (
          <div className="flex gap-2">
            <SecondaryBtn onClick={() => setConfirmDelete(false)} className="flex-1">Cancel</SecondaryBtn>
            <button
              type="button"
              onClick={() => {
                onDeleteAll();
                setConfirmDelete(false);
              }}
              className="touch-target flex-1 rounded-2xl bg-emergency-brand px-4 py-3 text-sm font-bold text-white"
            >
              Confirm Delete
            </button>
          </div>
        )}
        <SecondaryBtn onClick={onSignOut} className="w-full">
          <LogOut className="h-4 w-4" /> Sign Out
        </SecondaryBtn>
      </Card>
    </div>
  );
};
