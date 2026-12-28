import React, { useEffect, useState } from 'react';
import {
  Accessibility,
  Activity,
  ArrowLeft,
  Home,
  LayoutGrid,
  Phone,
  Sparkles,
} from 'lucide-react';
import { AppStrings, LANG_META } from './data/strings';
import { AppLanguage, AppState, AuthUser, ChatMessage, ScreenId, t } from './data/types';
import { buildDemoData, clearAllSavedData, createDefaultState, loadState, saveState, todayKey } from './services/storage';
import { speakText, stopSpeaking } from './services/speech';
import { AuthScreen, OnboardingScreen } from './components/AuthOnboarding';
import { HomeScreen } from './screens/HomeScreen';
import { AnatomyScreen } from './screens/AnatomyScreen';
import { AiGuideScreen } from './screens/AiGuideScreen';
import { SymptomScreen } from './screens/SymptomScreen';
import { TimelineScreen, TrackerScreen } from './screens/TrackerAndTimeline';
import { FamilyProfilesScreen, NutritionScreen } from './screens/NutritionFamilyScreens';
import { DoctorReportScreen, LearningCentreScreen, ReportsScreen } from './screens/ReportsLearningDoctorScreens';
import { FinderScreen, MoreHubScreen, SettingsScreen } from './screens/MoreFinderSettingsScreens';

const PRIMARY_TABS: ScreenId[] = ['home', 'anatomy', 'tracker', 'ai_companion', 'more'];

interface BeforeInstallPromptEvent extends Event {
  prompt: () => Promise<void>;
  userChoice: Promise<{ outcome: 'accepted' | 'dismissed' }>;
}

export default function App() {
  const [state, setState] = useState<AppState>(() => loadState());
  const [screen, setScreen] = useState<ScreenId>('home');
  const [history, setHistory] = useState<ScreenId[]>([]);
  const [messages, setMessages] = useState<ChatMessage[]>([]);
  const [pendingAiPrompt, setPendingAiPrompt] = useState<string | null>(null);
  const [toast, setToast] = useState<string | null>(null);
  const [isSpeaking, setIsSpeaking] = useState(false);
  const [deferredPrompt, setDeferredPrompt] = useState<BeforeInstallPromptEvent | null>(null);
  const today = todayKey();

  useEffect(() => {
    saveState(state);
  }, [state]);

  useEffect(() => {
    const root = document.documentElement;
    if (state.darkTheme) root.classList.add('dark');
    else root.classList.remove('dark');
    if (state.reducedMotion) root.classList.add('reduced-motion');
    else root.classList.remove('reduced-motion');
  }, [state.darkTheme, state.reducedMotion]);

  useEffect(() => {
    const onPrompt = (e: Event) => {
      e.preventDefault();
      setDeferredPrompt(e as BeforeInstallPromptEvent);
    };
    window.addEventListener('beforeinstallprompt', onPrompt);
    return () => window.removeEventListener('beforeinstallprompt', onPrompt);
  }, []);

  const showToast = (msg: string) => {
    setToast(msg);
    window.setTimeout(() => setToast((cur) => (cur === msg ? null : cur)), 3200);
  };

  const navigate = (next: ScreenId, organId?: string) => {
    if (organId) {
      setState((prev) => ({ ...prev, selectedOrganId: organId }));
    }
    if (PRIMARY_TABS.includes(next)) {
      setHistory([]);
    } else if (next !== screen) {
      setHistory((prev) => [...prev, screen]);
    }
    setScreen(next);
  };

  const goBack = () => {
    if (history.length > 0) {
      const prev = history[history.length - 1];
      setHistory((h) => h.slice(0, -1));
      setScreen(prev);
    } else {
      setScreen('home');
    }
  };

  const handleInstall = async () => {
    if (!deferredPrompt) return;
    await deferredPrompt.prompt();
    await deferredPrompt.userChoice;
    setDeferredPrompt(null);
  };

  const handleSpeak = (text: string, lang: AppLanguage = state.language) => {
    speakText(
      text,
      lang,
      () => setIsSpeaking(true),
      () => setIsSpeaking(false),
      (err) => showToast(err)
    );
  };

  const handleStopSpeak = () => {
    stopSpeaking();
    setIsSpeaking(false);
  };

  const handleAuth = (user: AuthUser) => {
    setState((prev) => ({
      ...prev,
      authUser: user,
      profile: { ...prev.profile, displayName: user.name },
    }));
  };

  const handleLoadDemo = () => {
    const demo = buildDemoData(today);
    setState((prev) => ({
      ...prev,
      symptoms: [...demo.symptoms, ...prev.symptoms.filter((s) => !s.sampleData)],
      dailyLogs: [...demo.dailyLogs, ...prev.dailyLogs.filter((d) => !d.sampleData)],
      reports: [...demo.reports, ...prev.reports.filter((r) => !r.sampleData)],
      familyMembers: [...demo.familyMembers, ...prev.familyMembers],
      mealLogs: [...demo.mealLogs, ...prev.mealLogs],
    }));
    showToast(state.language === 'HI' ? 'उदाहरण डेटा जोड़ा गया।' : state.language === 'MR' ? 'उदाहरण डेटा जोडला.' : 'Demo sample data added!');
  };

  const handleDeleteAll = () => {
    clearAllSavedData();
    setMessages([]);
    setState(createDefaultState(state.authUser));
    setScreen('home');
    showToast('All local data deleted.');
  };

  const cycleLanguage = () => {
    const next: AppLanguage = state.language === 'EN' ? 'HI' : state.language === 'HI' ? 'MR' : 'EN';
    setState((prev) => ({ ...prev, language: next, profile: { ...prev.profile, language: next } }));
    showToast(`Language: ${LANG_META[next].nativeLabel}`);
  };

  // Auth & Onboarding gates inside the centered mobile phone container
  const shellOuter = 'min-h-[100dvh] w-full bg-[#DCE6F5] dark:bg-[#060C16] flex justify-center';
  const shellFrame =
    'print-container relative w-full max-w-[440px] app-viewport flex flex-col bg-clinical-bg dark:bg-[#0A1320] text-clinical-ink dark:text-[#ECF3FC] shadow-2xl overflow-hidden md:border-x md:border-clinical-outlineVariant dark:md:border-[#223550]';

  if (!state.authUser) {
    return (
      <div className={shellOuter}>
        <div className={shellFrame}>
          <div className="flex-1 overflow-y-auto">
            <AuthScreen
              lang={state.language}
              onLanguageChange={(l) => setState((prev) => ({ ...prev, language: l, profile: { ...prev.profile, language: l } }))}
              onAuthSuccess={handleAuth}
            />
          </div>
        </div>
      </div>
    );
  }

  if (!state.onboardingDone) {
    return (
      <div className={shellOuter}>
        <div className={shellFrame}>
          <div className="flex-1 overflow-y-auto">
            <OnboardingScreen
              lang={state.language}
              mode={state.learningMode}
              onLanguageChange={(l) => setState((prev) => ({ ...prev, language: l, profile: { ...prev.profile, language: l } }))}
              onModeChange={(m) =>
                setState((prev) => ({
                  ...prev,
                  learningMode: m,
                  explanationDepth: m === 'STUDENT' ? 'DETAILED' : 'BASIC',
                  profile: { ...prev.profile, learningMode: m },
                }))
              }
              onComplete={() => setState((prev) => ({ ...prev, onboardingDone: true }))}
            />
          </div>
        </div>
      </div>
    );
  }

  const isPrimary = PRIMARY_TABS.includes(screen);
  const lang = state.language;

  const headerTitle: Record<ScreenId, string> = {
    home: 'SwaDeh AI',
    anatomy: t(AppStrings.navBody, lang),
    tracker: t(AppStrings.navTracker, lang),
    ai_companion: t(AppStrings.navAi, lang),
    more: t(AppStrings.navMore, lang),
    symptoms: lang === 'HI' ? 'लक्षण जांचें' : lang === 'MR' ? 'लक्षण तपासा' : 'Symptom Check-In',
    timeline: lang === 'HI' ? 'समयरेखा' : lang === 'MR' ? 'इतिहास' : 'Health Timeline',
    reports: lang === 'HI' ? 'लैब रिपोर्ट' : lang === 'MR' ? 'लॅब रिपोर्ट' : 'Lab Reports',
    nutrition: lang === 'HI' ? 'भोजन गाइड' : lang === 'MR' ? 'अन्न गाइड' : 'Food & Nutrition',
    family: lang === 'HI' ? 'परिवार' : lang === 'MR' ? 'कुटुंब' : 'Family Profiles',
    learning: lang === 'HI' ? 'सीखें' : lang === 'MR' ? 'शिक्षण' : 'Learning Centre',
    doctor_report: lang === 'HI' ? 'डॉक्टर PDF' : lang === 'MR' ? 'डॉक्टर PDF' : 'Doctor Report',
    finder: lang === 'HI' ? 'अस्पताल' : lang === 'MR' ? 'रुग्णालय' : 'Find Care',
    settings: lang === 'HI' ? 'सेटिंग्स' : lang === 'MR' ? 'सेटिंग्ज' : 'Settings',
  };

  return (
    <div className={shellOuter}>
      <div className={shellFrame}>
        {/* Sticky Top Header */}
        <header className="no-print sticky top-0 z-30 flex items-center justify-between gap-2 border-b border-clinical-outlineVariant bg-clinical-surface/95 px-3 py-2 backdrop-blur-md safe-pt dark:border-[#223550] dark:bg-[#111E30]/95">
          <div className="flex items-center gap-2 min-w-0">
            {!isPrimary ? (
              <button
                type="button"
                onClick={goBack}
                aria-label="Go back"
                className="touch-target flex items-center justify-center rounded-full hover:bg-clinical-variant dark:hover:bg-[#1A2A42]"
              >
                <ArrowLeft className="h-5 w-5" />
              </button>
            ) : (
              <img src="/icons/app-icon.jpg" alt="SwaDeh AI" className="h-9 w-9 rounded-xl object-cover shadow-sm" />
            )}
            <h1 className="truncate text-base font-extrabold tracking-tight">{headerTitle[screen]}</h1>
          </div>
          <div className="flex items-center gap-1.5 shrink-0">
            <button
              type="button"
              onClick={cycleLanguage}
              className="min-h-[40px] rounded-full border border-clinical-outlineVariant bg-clinical-variant/70 px-3 text-xs font-bold text-brand dark:border-[#223550] dark:bg-[#1A2A42] dark:text-[#8AB4FF]"
            >
              {lang}
            </button>
            <a
              href="tel:112"
              aria-label="Call Emergency 112"
              className="touch-target flex items-center justify-center rounded-full bg-emergency-container text-emergency-brand"
            >
              <Phone className="h-4 w-4" />
            </a>
          </div>
        </header>

        {/* Scrollable Screen Viewport */}
        <main className="flex-1 overflow-y-auto overscroll-contain">
          {screen === 'home' && (
            <HomeScreen state={state} today={today} onNavigate={navigate} onLoadDemo={handleLoadDemo} />
          )}

          {screen === 'anatomy' && (
            <AnatomyScreen
              state={state}
              isSpeaking={isSpeaking}
              onSelectOrgan={(id) => setState((prev) => ({ ...prev, selectedOrganId: id }))}
              onSpeak={(txt) => handleSpeak(txt, lang)}
              onStopSpeak={handleStopSpeak}
              onSaveQuickSymptom={(organId, cat, desc, sev) => {
                setState((prev) => ({
                  ...prev,
                  symptoms: [
                    {
                      id: `sym_${Date.now()}`,
                      organId,
                      category: cat,
                      description: desc,
                      discomfortType: 'From 3D Anatomy',
                      startedDate: today,
                      durationText: 'Today',
                      frequency: 'First time',
                      severity: sev,
                      triggers: '',
                      observations: '',
                      emergencyFlag: sev >= 9,
                      aiSummary: 'Logged from 3D body view.',
                      createdAt: Date.now(),
                    },
                    ...prev.symptoms,
                  ],
                }));
                showToast(lang === 'HI' ? 'लक्षण सहेजा गया।' : lang === 'MR' ? 'लक्षण जतन झाले.' : 'Saved to Symptoms & Report.');
              }}
              onNavigate={navigate}
            />
          )}

          {screen === 'ai_companion' && (
            <AiGuideScreen
              state={state}
              messages={messages}
              setMessages={setMessages}
              isSpeaking={isSpeaking}
              onLanguageChange={(l) => setState((prev) => ({ ...prev, language: l, profile: { ...prev.profile, language: l } }))}
              onDepthChange={(d) => setState((prev) => ({ ...prev, explanationDepth: d }))}
              onUpdateContextConfig={(cfg) => setState((prev) => ({ ...prev, aiContextConfig: cfg }))}
              onSpeak={handleSpeak}
              onStopSpeak={handleStopSpeak}
              onNavigate={navigate}
              onToast={showToast}
              initialPrompt={pendingAiPrompt}
              onClearInitialPrompt={() => setPendingAiPrompt(null)}
            />
          )}

          {screen === 'symptoms' && (
            <SymptomScreen
              state={state}
              today={today}
              initialOrganId={state.selectedOrganId || undefined}
              isSpeaking={isSpeaking}
              onSaveSymptom={(sym) => {
                setState((prev) => ({
                  ...prev,
                  symptoms: [{ ...sym, id: `sym_${Date.now()}`, createdAt: Date.now() }, ...prev.symptoms],
                }));
                showToast(lang === 'HI' ? 'सुरक्षा जांच पूरी।' : lang === 'MR' ? 'सुरक्षा तपासणी पूर्ण.' : 'Symptom saved safely.');
              }}
              onSpeak={(txt) => handleSpeak(txt, lang)}
              onStopSpeak={handleStopSpeak}
              onNavigate={navigate}
              onAskAi={(prompt) => {
                setPendingAiPrompt(prompt);
                navigate('ai_companion');
              }}
            />
          )}

          {screen === 'tracker' && (
            <TrackerScreen
              state={state}
              today={today}
              onSaveDailyLog={(log) => {
                setState((prev) => ({
                  ...prev,
                  dailyLogs: [log, ...prev.dailyLogs.filter((d) => d.dateKey !== log.dateKey)],
                }));
                showToast(lang === 'HI' ? 'दैनिक रिकॉर्ड सहेजा गया।' : lang === 'MR' ? 'दैनंदिन नोंद जतन.' : 'Daily log saved!');
              }}
              onAddReminder={(r) => setState((prev) => ({ ...prev, reminders: [...prev.reminders, { ...r, id: `rem_${Date.now()}` }] }))}
              onToggleReminder={(id, enabled) =>
                setState((prev) => ({ ...prev, reminders: prev.reminders.map((r) => (r.id === id ? { ...r, enabled } : r)) }))
              }
              onDeleteReminder={(id) =>
                setState((prev) => ({ ...prev, reminders: prev.reminders.filter((r) => r.id !== id) }))
              }
              onNavigate={navigate}
            />
          )}

          {screen === 'timeline' && (
            <TimelineScreen
              state={state}
              onDeleteSymptom={(id) => setState((prev) => ({ ...prev, symptoms: prev.symptoms.filter((s) => s.id !== id) }))}
              onNavigate={navigate}
            />
          )}

          {screen === 'nutrition' && (
            <NutritionScreen
              state={state}
              today={today}
              onSelectFamilyMember={(id) => setState((prev) => ({ ...prev, selectedFamilyMemberId: id }))}
              onSaveMeal={(meal) =>
                setState((prev) => ({ ...prev, mealLogs: [{ ...meal, id: `meal_${Date.now()}`, createdAt: Date.now() }, ...prev.mealLogs] }))
              }
              onDeleteMeal={(id) => setState((prev) => ({ ...prev, mealLogs: prev.mealLogs.filter((m) => m.id !== id) }))}
              onNavigate={navigate}
              onToast={showToast}
            />
          )}

          {screen === 'family' && (
            <FamilyProfilesScreen
              state={state}
              onSelectFamilyMember={(id) => setState((prev) => ({ ...prev, selectedFamilyMemberId: id }))}
              onAddFamilyMember={(m) =>
                setState((prev) => ({
                  ...prev,
                  familyMembers: [{ ...m, id: `fam_${Date.now()}`, createdAt: Date.now() }, ...prev.familyMembers],
                }))
              }
              onDeleteFamilyMember={(id) =>
                setState((prev) => ({
                  ...prev,
                  familyMembers: prev.familyMembers.filter((f) => f.id !== id),
                  selectedFamilyMemberId: prev.selectedFamilyMemberId === id ? '' : prev.selectedFamilyMemberId,
                }))
              }
              onToast={showToast}
            />
          )}

          {screen === 'reports' && (
            <ReportsScreen
              state={state}
              today={today}
              onAddReport={(r) =>
                setState((prev) => ({ ...prev, reports: [{ ...r, id: `rep_${Date.now()}`, createdAt: Date.now() }, ...prev.reports] }))
              }
              onDeleteReport={(id) => setState((prev) => ({ ...prev, reports: prev.reports.filter((r) => r.id !== id) }))}
              onNavigate={navigate}
              onToast={showToast}
            />
          )}

          {screen === 'learning' && (
            <LearningCentreScreen
              state={state}
              initialOrganId={state.selectedOrganId || undefined}
              onSaveProgress={(prog) => {
                setState((prev) => ({
                  ...prev,
                  learningProgress: [prog, ...prev.learningProgress.filter((p) => p.organId !== prog.organId)],
                }));
                showToast(lang === 'HI' ? 'प्रगति सहेजी गई!' : lang === 'MR' ? 'प्रगती जतन झाली!' : 'Lesson progress saved!');
              }}
              onNavigate={navigate}
            />
          )}

          {screen === 'doctor_report' && (
            <DoctorReportScreen
              state={state}
              onSaveVisit={(v) =>
                setState((prev) => ({ ...prev, doctorVisits: [{ ...v, id: `dv_${Date.now()}`, createdAt: Date.now() }, ...prev.doctorVisits] }))
              }
              onToast={showToast}
            />
          )}

          {screen === 'finder' && <FinderScreen state={state} />}

          {screen === 'more' && (
            <MoreHubScreen state={state} canInstall={Boolean(deferredPrompt)} onInstall={handleInstall} onNavigate={navigate} />
          )}

          {screen === 'settings' && (
            <SettingsScreen
              state={state}
              canInstall={Boolean(deferredPrompt)}
              onInstall={handleInstall}
              onUpdateState={(patch) => setState((prev) => ({ ...prev, ...patch }))}
              onUpdateProfile={(patch) => setState((prev) => ({ ...prev, profile: { ...prev.profile, ...patch } }))}
              onLoadDemo={handleLoadDemo}
              onDeleteAll={handleDeleteAll}
              onSignOut={() => setState((prev) => ({ ...prev, authUser: null }))}
              onToast={showToast}
            />
          )}
        </main>

        {/* Floating Toast */}
        {toast && (
          <div className="no-print pointer-events-none absolute bottom-20 left-4 right-4 z-40 flex justify-center">
            <div className="rounded-full bg-[#0D192B]/95 px-4 py-2 text-xs font-semibold text-white shadow-lg">
              {toast}
            </div>
          </div>
        )}

        {/* Sticky Bottom 5-Tab Navigation Bar */}
        <nav
          aria-label="Primary navigation"
          className="no-print sticky bottom-0 z-30 grid grid-cols-5 border-t border-clinical-outlineVariant bg-clinical-surface/95 px-1 pt-1 safe-pb backdrop-blur-md dark:border-[#223550] dark:bg-[#111E30]/95"
        >
          {([
            { id: 'home' as ScreenId, label: t(AppStrings.navHome, lang), icon: Home },
            { id: 'anatomy' as ScreenId, label: t(AppStrings.navBody, lang), icon: Accessibility },
            { id: 'tracker' as ScreenId, label: t(AppStrings.navTracker, lang), icon: Activity },
            { id: 'ai_companion' as ScreenId, label: t(AppStrings.navAi, lang), icon: Sparkles },
            { id: 'more' as ScreenId, label: t(AppStrings.navMore, lang), icon: LayoutGrid },
          ]).map((tab) => {
            const active = screen === tab.id || (!isPrimary && tab.id === 'more');
            return (
              <button
                key={tab.id}
                type="button"
                onClick={() => navigate(tab.id)}
                className={`min-h-[56px] flex flex-col items-center justify-center gap-0.5 rounded-xl px-1 transition ${
                  active ? 'text-brand dark:text-[#8AB4FF]' : 'text-clinical-muted dark:text-[#8FA5C0]'
                }`}
              >
                <span className={`flex h-7 w-12 items-center justify-center rounded-full transition ${active ? 'bg-brand-container dark:bg-[#143568]' : ''}`}>
                  <tab.icon className="h-5 w-5" />
                </span>
                <span className={`text-[10px] leading-tight truncate max-w-full ${active ? 'font-extrabold' : 'font-medium'}`}>
                  {tab.label}
                </span>
              </button>
            );
          })}
        </nav>
      </div>
    </div>
  );
}
