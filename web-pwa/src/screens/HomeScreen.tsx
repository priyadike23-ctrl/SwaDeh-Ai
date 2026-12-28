import React from 'react';
import {
  Activity,
  ArrowRight,
  Droplets,
  FileText,
  HeartPulse,
  Moon,
  Sparkles,
  Stethoscope,
  Users,
  Utensils,
} from 'lucide-react';
import { AppState, ScreenId, t } from '../data/types';
import { AnatomyStrings } from '../data/strings';
import { Card, DisclaimerBanner } from '../components/Ui';

export const HomeScreen: React.FC<{
  state: AppState;
  today: string;
  onNavigate: (s: ScreenId) => void;
  onLoadDemo: () => void;
}> = ({ state, today, onNavigate, onLoadDemo }) => {
  const { language: lang, profile, symptoms, dailyLogs, reports, mealLogs } = state;
  const todayLog = dailyLogs.find((d) => d.dateKey === today);
  const waterPct = Math.min(100, Math.round(((todayLog?.waterMl || 0) / Math.max(500, profile.waterGoalMl)) * 100));
  const sleepPct = Math.min(100, Math.round(((todayLog?.sleepHours || 0) / Math.max(3, profile.sleepGoalHours)) * 100));
  const actPct = Math.min(100, Math.round(((todayLog?.activityMinutes || 0) / Math.max(10, profile.activityGoalMin)) * 100));

  const greeting =
    lang === 'HI'
      ? `नमस्ते, ${profile.displayName.split(' ')[0]}`
      : lang === 'MR'
      ? `नमस्कार, ${profile.displayName.split(' ')[0]}`
      : `Welcome, ${profile.displayName.split(' ')[0]}`;

  return (
    <div className="screen-transition space-y-4 p-4 pb-6">
      {/* Greeting */}
      <div className="flex items-center justify-between gap-2">
        <div>
          <h2 className="text-xl font-extrabold tracking-tight">{greeting}</h2>
          <p className="text-xs text-clinical-secondary dark:text-[#A8BDD8]">
            {lang === 'HI'
              ? 'अच्छे स्वास्थ्य की समझ सरल और किफ़ायती होनी चाहिए।'
              : lang === 'MR'
              ? 'चांगल्या आरोग्याची समज सोपी आणि परवडणारी असावी.'
              : 'Good health understanding should be simple & affordable.'}
          </p>
        </div>
        <button
          type="button"
          onClick={() => onNavigate('family')}
          className="touch-target flex items-center gap-1.5 rounded-full border border-clinical-outlineVariant bg-white px-3 py-1.5 text-xs font-semibold text-brand dark:border-[#223550] dark:bg-[#111E30] dark:text-[#8AB4FF]"
        >
          <Users className="h-4 w-4" />
          {state.familyMembers.length + 1}
        </button>
      </div>

      {/* Primary Hero Card: Explore My Body (3D Anatomy) */}
      <button
        type="button"
        onClick={() => onNavigate('anatomy')}
        className="group relative block w-full overflow-hidden rounded-3xl text-left shadow-md transition active:scale-[0.99]"
      >
        <img
          src="/images/home_hero.jpg"
          alt={t(AnatomyStrings.homeHeroTitle, lang)}
          className="h-48 w-full object-cover object-center transition duration-500 group-hover:scale-105"
        />
        <div className="absolute inset-0 bg-gradient-to-t from-[#09182F]/95 via-[#09182F]/45 to-transparent p-4 flex flex-col justify-end text-white">
          <span className="mb-1 inline-flex w-fit items-center gap-1 rounded-full bg-white/20 px-2.5 py-0.5 text-[10px] font-bold tracking-wider backdrop-blur-sm">
            {t(AnatomyStrings.homeHeroBadge, lang)}
          </span>
          <h3 className="text-lg font-extrabold leading-tight">{t(AnatomyStrings.homeHeroTitle, lang)}</h3>
          <p className="mt-0.5 line-clamp-2 text-xs text-white/85">{t(AnatomyStrings.homeHeroSubtitle, lang)}</p>
          <div className="mt-2 inline-flex items-center gap-1.5 text-xs font-bold text-[#6FE0B0]">
            <span>{lang === 'HI' ? '10 अंग • 4 कोण खोलें' : lang === 'MR' ? '10 अवयव • 4 कोन उघडा' : '10 organs • 4 views'}</span>
            <ArrowRight className="h-3.5 w-3.5" />
          </div>
        </div>
      </button>

      {/* Quick Actions 2x2 Grid */}
      <div className="grid grid-cols-2 gap-3">
        {[
          {
            id: 'symptoms' as ScreenId,
            icon: Stethoscope,
            bg: 'bg-brand-container text-brand-onContainer dark:bg-[#143568] dark:text-[#DCEAFF]',
            title: lang === 'HI' ? 'लक्षण जांचें' : lang === 'MR' ? 'लक्षण तपासा' : 'Check Symptom',
            sub: lang === 'HI' ? '4 सरल सवाल' : lang === 'MR' ? '4 सोपे प्रश्न' : '4 quick questions',
          },
          {
            id: 'ai_companion' as ScreenId,
            icon: Sparkles,
            bg: 'bg-mint-container text-mint-onContainer dark:bg-[#0E4530] dark:text-[#D2F9E8]',
            title: lang === 'HI' ? 'AI गाइड और दवा' : lang === 'MR' ? 'AI गाइड व औषध' : 'AI Guide & QR',
            sub: lang === 'HI' ? 'सरल हिंदी जवाब' : lang === 'MR' ? 'सोपे मराठी उत्तर' : 'Simple explanations',
          },
          {
            id: 'nutrition' as ScreenId,
            icon: Utensils,
            bg: 'bg-amber-container text-amber-onContainer dark:bg-[#4A2B04] dark:text-[#FFE3B0]',
            title: lang === 'HI' ? 'भोजन व पोषण' : lang === 'MR' ? 'अन्न व पोषण' : 'Food & Meals',
            sub: lang === 'HI' ? 'दाल, रागी, दही गाइड' : lang === 'MR' ? 'डाळ, नाचणी, दही' : 'Affordable Indian guide',
          },
          {
            id: 'reports' as ScreenId,
            icon: FileText,
            bg: 'bg-teal-container text-teal-onContainer dark:bg-[#0D4441] dark:text-[#D0FAF5]',
            title: lang === 'HI' ? 'जांच रिपोर्ट' : lang === 'MR' ? 'तपासणी रिपोर्ट' : 'Lab Reports',
            sub: `${reports.length} ${lang === 'HI' ? 'सहेजे गए' : lang === 'MR' ? 'जतन' : 'saved'}`,
          },
        ].map((item) => (
          <button
            key={item.id}
            type="button"
            onClick={() => onNavigate(item.id)}
            className="touch-target flex flex-col items-start gap-2 rounded-2xl border border-clinical-outlineVariant bg-clinical-surface p-3.5 text-left shadow-sm transition active:scale-[0.98] dark:border-[#223550] dark:bg-[#111E30]"
          >
            <div className={`flex h-10 w-10 items-center justify-center rounded-xl ${item.bg}`}>
              <item.icon className="h-5 w-5" />
            </div>
            <div>
              <div className="text-sm font-bold leading-tight">{item.title}</div>
              <div className="mt-0.5 text-[11px] text-clinical-secondary dark:text-[#A8BDD8]">{item.sub}</div>
            </div>
          </button>
        ))}
      </div>

      {/* Today's Wellness Progress */}
      <Card>
        <div className="mb-3 flex items-center justify-between">
          <div className="flex items-center gap-2">
            <HeartPulse className="h-4 w-4 text-brand" />
            <h3 className="text-sm font-bold">
              {lang === 'HI' ? 'आज की दिनचर्या' : lang === 'MR' ? 'आजची दैनंदिनी' : "Today's Wellness"}
            </h3>
          </div>
          <button
            type="button"
            onClick={() => onNavigate('tracker')}
            className="min-h-[36px] text-xs font-bold text-brand dark:text-[#8AB4FF]"
          >
            {lang === 'HI' ? 'अपडेट करें →' : lang === 'MR' ? 'अपडेट करा →' : 'Log →'}
          </button>
        </div>
        <div className="grid grid-cols-3 gap-2.5 text-center">
          {[
            { icon: Droplets, label: lang === 'HI' ? 'पानी' : lang === 'MR' ? 'पाणी' : 'Water', value: `${todayLog?.waterMl || 0}ml`, pct: waterPct, color: 'bg-brand' },
            { icon: Moon, label: lang === 'HI' ? 'नींद' : lang === 'MR' ? 'झोप' : 'Sleep', value: `${todayLog?.sleepHours || 0}h`, pct: sleepPct, color: 'bg-teal-brand' },
            { icon: Activity, label: lang === 'HI' ? 'चाल/व्यायाम' : lang === 'MR' ? 'हालचाल' : 'Active', value: `${todayLog?.activityMinutes || 0}m`, pct: actPct, color: 'bg-mint-brand' },
          ].map((stat) => (
            <div key={stat.label} className="rounded-xl bg-clinical-variant/60 p-2.5 dark:bg-[#1A2A42]/60">
              <stat.icon className="mx-auto h-4 w-4 text-clinical-secondary dark:text-[#A8BDD8]" />
              <div className="mt-1 text-sm font-extrabold">{stat.value}</div>
              <div className="text-[11px] text-clinical-secondary dark:text-[#A8BDD8]">{stat.label}</div>
              <div className="mt-1.5 h-1.5 overflow-hidden rounded-full bg-white dark:bg-[#0D192B]">
                <div className={`h-full rounded-full ${stat.color}`} style={{ width: `${stat.pct}%` }} />
              </div>
            </div>
          ))}
        </div>
      </Card>

      {/* Summary Counts Row + Load Demo Data if empty */}
      {symptoms.length === 0 && dailyLogs.length === 0 && mealLogs.length === 0 ? (
        <Card tone="blue">
          <div className="flex items-center justify-between gap-3">
            <div>
              <h4 className="text-sm font-bold">
                {lang === 'HI' ? 'ऐप को तुरंत आज़माएँ' : lang === 'MR' ? 'अॅप लगेच तपासून पहा' : 'Explore with sample data'}
              </h4>
              <p className="mt-0.5 text-xs opacity-85">
                {lang === 'HI'
                  ? 'उदाहरण लक्षण, भोजन और लैब रिपोर्ट जोड़ें (साफ़ लेबल के साथ)।'
                  : lang === 'MR'
                  ? 'उदाहरण लक्षणे, जेवण आणि रिपोर्ट जोडा.'
                  : 'Adds clearly marked DEMO records you can delete anytime.'}
              </p>
            </div>
            <button
              type="button"
              onClick={onLoadDemo}
              className="touch-target shrink-0 rounded-xl bg-brand px-3.5 py-2 text-xs font-bold text-white"
            >
              {lang === 'HI' ? 'जोड़ें' : lang === 'MR' ? 'जोडा' : 'Load Demo'}
            </button>
          </div>
        </Card>
      ) : (
        <div className="flex gap-2 overflow-x-auto no-scrollbar">
          {[
            { label: `${symptoms.length} ${lang === 'HI' ? 'लक्षण' : lang === 'MR' ? 'लक्षणे' : 'symptoms'}`, to: 'timeline' as ScreenId },
            { label: `${mealLogs.length} ${lang === 'HI' ? 'भोजन' : lang === 'MR' ? 'जेवण' : 'meals'}`, to: 'nutrition' as ScreenId },
            { label: lang === 'HI' ? 'डॉक्टर रिपोर्ट बनाएँ' : lang === 'MR' ? 'डॉक्टर रिपोर्ट बनवा' : 'Doctor PDF', to: 'doctor_report' as ScreenId },
            { label: lang === 'HI' ? 'नज़दीकी अस्पताल' : lang === 'MR' ? 'जवळचे रुग्णालय' : 'Find Clinics', to: 'finder' as ScreenId },
          ].map((chip) => (
            <button
              key={chip.label}
              type="button"
              onClick={() => onNavigate(chip.to)}
              className="min-h-[40px] shrink-0 rounded-full border border-clinical-outlineVariant bg-white px-3.5 text-xs font-semibold dark:border-[#223550] dark:bg-[#111E30]"
            >
              {chip.label}
            </button>
          ))}
        </div>
      )}

      <DisclaimerBanner lang={lang} />
    </div>
  );
};
