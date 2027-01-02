import React, { useState } from 'react';
import {
  ArrowRight,
  CheckCircle2,
  Eye,
  EyeOff,
  Info,
  Shield,
  ShieldCheck,
  Sparkles,
  X,
} from 'lucide-react';
import { AppLanguage, AuthUser, LearningMode } from '../data/types';
import { LANG_META } from '../data/strings';
import { PrimaryBtn, SecondaryBtn } from './Ui';

export const AuthScreen: React.FC<{
  lang: AppLanguage;
  onLanguageChange: (l: AppLanguage) => void;
  onAuthSuccess: (user: AuthUser) => void;
}> = ({ lang, onLanguageChange, onAuthSuccess }) => {
  const [isSignUp, setIsSignUp] = useState(false);
  const [name, setName] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [rememberMe, setRememberMe] = useState(true);
  const [showPw, setShowPw] = useState(false);
  const [error, setError] = useState('');
  const [infoSheet, setInfoSheet] = useState<'forgot' | 'google' | null>(null);

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    if (!email.trim() || !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email.trim())) {
      setError(
        lang === 'HI'
          ? 'कृपया सही ईमेल पता लिखें।'
          : lang === 'MR'
          ? 'कृपया योग्य ईमेल पत्ता लिहा.'
          : 'Please enter a valid email address.'
      );
      return;
    }
    if (password.length < 6) {
      setError(
        lang === 'HI'
          ? 'पासवर्ड कम से कम 6 अक्षर का रखें।'
          : lang === 'MR'
          ? 'पासवर्ड किमान 6 अक्षरांचा ठेवा.'
          : 'Password must be at least 6 characters.'
      );
      return;
    }
    const cleanName = name.trim() || email.split('@')[0];
    onAuthSuccess({
      uid: `local_${email.trim().toLowerCase().replace(/[^a-z0-9]/g, '_')}`,
      name: cleanName,
      email: email.trim(),
      isLocalPreview: true,
    });
  };

  const enterDirectly = () => {
    onAuthSuccess({
      uid: 'preview_user',
      name: lang === 'HI' ? 'स्वादेह सदस्य' : lang === 'MR' ? 'स्वादेह सदस्य' : 'SwaDeh Guest',
      email: 'local-preview@swadeh.app',
      isLocalPreview: true,
    });
  };

  return (
    <div className="screen-transition relative flex min-h-[100dvh] flex-col bg-white px-6 pb-8 pt-5 safe-pt safe-pb dark:bg-[#0A1320]">
      {/* Subtle Top Bar: Centered Shield + Brand & unobtrusive Language pill */}
      <div className="relative flex items-center justify-center py-1">
        <div className="flex items-center gap-2">
          <span className="flex h-7 w-7 items-center justify-center rounded-full bg-[#EAF2FF] text-[#2563EB] dark:bg-[#143568] dark:text-[#8AB4FF]">
            <Shield className="h-4 w-4 fill-current" />
          </span>
          <span className="text-[15px] font-semibold tracking-tight text-[#1E293B] dark:text-white">
            SwaDeh AI
          </span>
        </div>
        <div className="absolute right-0 flex items-center gap-1">
          {(['EN', 'HI', 'MR'] as AppLanguage[]).map((l) => (
            <button
              key={l}
              type="button"
              onClick={() => onLanguageChange(l)}
              className={`min-h-[30px] rounded-full px-2 text-[10px] font-bold transition ${
                lang === l
                  ? 'bg-[#EEF4FF] text-[#2563EB] dark:bg-[#143568] dark:text-[#8AB4FF]'
                  : 'text-[#94A3B8] hover:text-[#475569] dark:text-[#6B84A3]'
              }`}
            >
              {l}
            </button>
          ))}
        </div>
      </div>

      {/* Centered Circular Anatomy Head Illustration */}
      <div className="mt-4 flex flex-col items-center text-center">
        <div className="relative flex h-44 w-44 items-center justify-center overflow-hidden rounded-full bg-[#F8FBFF] shadow-[0_8px_30px_rgba(37,99,235,0.06)] ring-1 ring-[#EAF1FA] dark:bg-[#102036] dark:ring-[#1E3554]">
          <img
            src="/images/login_head_anatomy.jpg"
            alt="SwaDeh AI anatomical head and nervous system"
            className="h-full w-full object-cover mix-blend-multiply dark:mix-blend-normal dark:opacity-90"
          />
        </div>

        <h1 className="mt-5 text-[28px] font-medium tracking-tight text-[#2D75EE] dark:text-[#6BA2FF]">
          {isSignUp
            ? lang === 'HI'
              ? 'खाता बनाएँ'
              : lang === 'MR'
              ? 'खाते तयार करा'
              : 'Sign up'
            : lang === 'HI'
            ? 'लॉग इन'
            : lang === 'MR'
            ? 'लॉग इन'
            : 'Log in'}
        </h1>
        <p className="mt-1 text-[13.5px] text-[#64748B] dark:text-[#9CB2CE]">
          {isSignUp
            ? lang === 'HI'
              ? 'अपनी निजी स्वास्थ्य डायरी शुरू करें'
              : lang === 'MR'
              ? 'तुमची वैयक्तिक आरोग्य जागा सुरू करा'
              : 'Create your personal health space'
            : lang === 'HI'
            ? 'आपके निजी स्वास्थ्य स्थान में स्वागत है'
            : lang === 'MR'
            ? 'तुमच्या वैयक्तिक आरोग्य जागेत स्वागत आहे'
            : 'Welcome back to your personal health space'}
        </p>
      </div>

      {/* Minimal Login Form */}
      <form onSubmit={handleSubmit} className="mt-6 flex flex-col gap-4">
        {isSignUp && (
          <div>
            <label className="mb-1.5 block text-[12.5px] font-medium text-[#334155] dark:text-[#CBD5E1]">
              {lang === 'HI' ? 'पूरा नाम' : lang === 'MR' ? 'पूर्ण नाव' : 'Full Name'}
            </label>
            <input
              type="text"
              value={name}
              onChange={(e) => setName(e.target.value)}
              placeholder={lang === 'HI' ? 'अपना नाम लिखें' : lang === 'MR' ? 'तुमचे नाव लिहा' : 'Enter your full name'}
              className="min-h-[48px] w-full rounded-xl border border-[#EEF2F7] bg-[#F8FAFC] px-4 text-sm text-[#0F172A] placeholder:text-[#94A3B8] focus:border-[#2D75EE] focus:bg-white focus:outline-none focus:ring-2 focus:ring-[#2D75EE]/15 dark:border-[#223550] dark:bg-[#111E30] dark:text-white"
              autoComplete="name"
            />
          </div>
        )}

        <div>
          <label className="mb-1.5 block text-[12.5px] font-medium text-[#334155] dark:text-[#CBD5E1]">
            {lang === 'HI' ? 'ईमेल पता' : lang === 'MR' ? 'ईमेल पत्ता' : 'Email Address'}
          </label>
          <input
            type="email"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            placeholder={lang === 'HI' ? 'अपना ईमेल पता लिखें' : lang === 'MR' ? 'तुमचा ईमेल पत्ता लिहा' : 'Enter your email address'}
            className="min-h-[48px] w-full rounded-xl border border-[#EEF2F7] bg-[#F8FAFC] px-4 text-sm text-[#0F172A] placeholder:text-[#94A3B8] focus:border-[#2D75EE] focus:bg-white focus:outline-none focus:ring-2 focus:ring-[#2D75EE]/15 dark:border-[#223550] dark:bg-[#111E30] dark:text-white"
            autoComplete="email"
          />
        </div>

        <div>
          <label className="mb-1.5 block text-[12.5px] font-medium text-[#334155] dark:text-[#CBD5E1]">
            {lang === 'HI' ? 'पासवर्ड' : lang === 'MR' ? 'पासवर्ड' : 'Password'}
          </label>
          <div className="relative">
            <input
              type={showPw ? 'text' : 'password'}
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              placeholder={lang === 'HI' ? 'अपना पासवर्ड लिखें' : lang === 'MR' ? 'तुमचा पासवर्ड लिहा' : 'Enter your password'}
              className="min-h-[48px] w-full rounded-xl border border-[#EEF2F7] bg-[#F8FAFC] px-4 pr-12 text-sm text-[#0F172A] placeholder:text-[#94A3B8] focus:border-[#2D75EE] focus:bg-white focus:outline-none focus:ring-2 focus:ring-[#2D75EE]/15 dark:border-[#223550] dark:bg-[#111E30] dark:text-white"
              autoComplete={isSignUp ? 'new-password' : 'current-password'}
            />
            <button
              type="button"
              onClick={() => setShowPw((s) => !s)}
              aria-label={showPw ? 'Hide password' : 'Show password'}
              className="touch-target absolute right-1 top-1/2 -translate-y-1/2 flex h-10 w-10 items-center justify-center rounded-lg text-[#64748B] hover:text-[#334155] dark:text-[#94A3B8]"
            >
              {showPw ? <EyeOff className="h-4 w-4" /> : <Eye className="h-4 w-4" />}
            </button>
          </div>
        </div>

        {/* Remember Me & Forgot Password */}
        {!isSignUp && (
          <div className="flex items-center justify-between pt-0.5 text-[12.5px]">
            <label className="flex cursor-pointer items-center gap-2 text-[#475569] dark:text-[#A8BDD8]">
              <input
                type="checkbox"
                checked={rememberMe}
                onChange={(e) => setRememberMe(e.target.checked)}
                className="h-4 w-4 rounded border-[#CBD5E1] accent-[#2D75EE]"
              />
              <span>{lang === 'HI' ? 'मुझे याद रखें' : lang === 'MR' ? 'मला लक्षात ठेवा' : 'Remember me'}</span>
            </label>
            <button
              type="button"
              onClick={() => setInfoSheet('forgot')}
              className="min-h-[36px] font-medium text-[#2D75EE] hover:underline dark:text-[#7BB0FF]"
            >
              {lang === 'HI' ? 'पासवर्ड भूल गए?' : lang === 'MR' ? 'पासवर्ड विसरलात?' : 'Forgot Password?'}
            </button>
          </div>
        )}

        {error && (
          <p className="rounded-lg bg-red-50 px-3 py-2 text-xs font-medium text-emergency-brand dark:bg-red-950/40">
            {error}
          </p>
        )}

        {/* Solid Blue Primary Login Button */}
        <button
          type="submit"
          className="mt-1 min-h-[48px] w-full rounded-xl bg-[#2D75EE] px-4 text-[15px] font-medium text-white shadow-[0_6px_18px_rgba(45,117,238,0.28)] transition hover:bg-[#2364D4] active:scale-[0.99]"
        >
          {isSignUp
            ? lang === 'HI'
              ? 'खाता बनाएँ'
              : lang === 'MR'
              ? 'खाते तयार करा'
              : 'Create Account'
            : lang === 'HI'
            ? 'लॉग इन'
            : lang === 'MR'
            ? 'लॉग इन'
            : 'Login'}
        </button>

        {/* Divider */}
        <div className="my-1 flex items-center gap-3 text-[12px] text-[#94A3B8]">
          <div className="h-px flex-1 bg-[#F1F5F9] dark:bg-[#1E314A]" />
          <span>{lang === 'HI' ? 'या इससे लॉग इन करें' : lang === 'MR' ? 'किंवा यासह लॉग इन करा' : 'or login with'}</span>
          <div className="h-px flex-1 bg-[#F1F5F9] dark:bg-[#1E314A]" />
        </div>

        {/* Continue with Google (Clean outlined white button matching reference) */}
        <button
          type="button"
          onClick={() => setInfoSheet('google')}
          className="min-h-[48px] w-full inline-flex items-center justify-center gap-2.5 rounded-xl border border-[#E2E8F0] bg-white px-4 text-[13.5px] font-medium text-[#1E293B] shadow-[0_1px_2px_rgba(15,23,42,0.03)] transition hover:bg-[#F8FAFC] active:scale-[0.99] dark:border-[#223550] dark:bg-[#111E30] dark:text-[#ECF3FC]"
        >
          <svg className="h-4 w-4" viewBox="0 0 24 24" aria-hidden="true">
            <path
              fill="#4285F4"
              d="M23.49 12.27c0-.8-.07-1.57-.2-2.31H12v4.37h6.45c-.28 1.5-1.12 2.77-2.39 3.62v3h3.87c2.26-2.08 3.56-5.15 3.56-8.68z"
            />
            <path
              fill="#34A853"
              d="M12 24c3.24 0 5.95-1.07 7.93-2.9l-3.87-3c-1.07.72-2.44 1.15-4.06 1.15-3.12 0-5.77-2.11-6.72-4.95H1.28v3.11A12 12 0 0012 24z"
            />
            <path
              fill="#FBBC05"
              d="M5.28 14.3a7.2 7.2 0 010-4.6V6.59H1.28a12 12 0 000 10.82l4-3.11z"
            />
            <path
              fill="#EA4335"
              d="M12 4.75c1.76 0 3.34.61 4.58 1.8l3.44-3.44C17.95 1.19 15.24 0 12 0A12 12 0 001.28 6.59l4 3.11C6.23 6.86 8.88 4.75 12 4.75z"
            />
          </svg>
          {lang === 'HI' ? 'Google से जारी रखें' : lang === 'MR' ? 'Google सह सुरू ठेवा' : 'Continue with Google'}
        </button>

        {/* Explore App Directly */}
        <button
          type="button"
          onClick={enterDirectly}
          className="min-h-[46px] w-full inline-flex items-center justify-center gap-1.5 rounded-xl bg-[#F4F8FF] px-4 text-[13.5px] font-medium text-[#2D75EE] transition hover:bg-[#E8F1FF] active:scale-[0.99] dark:bg-[#142B4F] dark:text-[#8AB4FF]"
        >
          {lang === 'HI' ? 'सीधे ऐप देखें' : lang === 'MR' ? 'थेट अॅप पहा' : 'Explore App Directly'}
          <ArrowRight className="h-4 w-4" />
        </button>

        <p className="px-4 text-center text-[11px] leading-relaxed text-[#94A3B8] dark:text-[#6E86A4]">
          {lang === 'HI'
            ? 'लोकल प्रीव्यू मोड में खुलता है (क्लाउड डेटाबेस से सिंक नहीं)'
            : lang === 'MR'
            ? 'लोकल प्रीव्यू मोडमध्ये उघडते (क्लाउड डेटाबेसशी सिंक नाही)'
            : 'Opens in local preview mode (not synced to cloud database)'}
        </p>

        <div className="pt-1 text-center text-[12.5px] text-[#64748B] dark:text-[#9CB2CE]">
          {isSignUp
            ? lang === 'HI'
              ? 'पहले से खाता है? '
              : lang === 'MR'
              ? 'आधीच खाते आहे? '
              : 'Already have an account? '
            : lang === 'HI'
            ? 'नए हैं? '
            : lang === 'MR'
            ? 'नवीन आहात? '
            : 'New to SwaDeh AI? '}
          <button
            type="button"
            onClick={() => {
              setIsSignUp((v) => !v);
              setError('');
            }}
            className="font-semibold text-[#2D75EE] hover:underline dark:text-[#7BB0FF]"
          >
            {isSignUp
              ? lang === 'HI'
                ? 'लॉग इन करें'
                : lang === 'MR'
                ? 'लॉग इन करा'
                : 'Log in'
              : lang === 'HI'
              ? 'खाता बनाएँ'
              : lang === 'MR'
              ? 'खाते तयार करा'
              : 'Create account'}
          </button>
        </div>
      </form>

      {/* Inline Info Modal (replaces window.alert) */}
      {infoSheet && (
        <div className="fixed inset-0 z-50 flex items-end justify-center bg-black/40 p-0 sm:items-center sm:p-4">
          <div className="w-full max-w-[400px] rounded-t-3xl bg-white p-5 shadow-2xl sm:rounded-3xl dark:bg-[#111E30]">
            <div className="flex items-center justify-between">
              <div className="flex items-center gap-2 text-sm font-bold text-[#1E293B] dark:text-white">
                <Info className="h-4 w-4 text-[#2D75EE]" />
                {infoSheet === 'google'
                  ? lang === 'HI'
                    ? 'Google साइन-इन स्थिति'
                    : lang === 'MR'
                    ? 'Google साइन-इन स्थिती'
                    : 'Google Sign-In Status'
                  : lang === 'HI'
                  ? 'पासवर्ड सहायता'
                  : lang === 'MR'
                  ? 'पासवर्ड मदत'
                  : 'Password Help'}
              </div>
              <button
                type="button"
                onClick={() => setInfoSheet(null)}
                aria-label="Close"
                className="touch-target flex h-9 w-9 items-center justify-center rounded-full bg-[#F1F5F9] text-[#475569] dark:bg-[#1A2A42] dark:text-[#A8BDD8]"
              >
                <X className="h-4 w-4" />
              </button>
            </div>
            <p className="mt-3 text-xs leading-relaxed text-[#475569] dark:text-[#A8BDD8]">
              {infoSheet === 'google'
                ? lang === 'HI'
                  ? 'यह वेब संस्करण अभी लोकल प्रीव्यू स्टोरेज का उपयोग करता है (Firebase क्लाउड लॉगिन कॉन्फ़िगर नहीं है)। आप सीधे ऐप खोलकर सभी 3D/4D शरीर और AI सुविधाओं का उपयोग कर सकते हैं।'
                  : lang === 'MR'
                  ? 'हे वेब व्हर्जन सध्या लोकल प्रीव्यू स्टोरेज वापरते (Firebase क्लाउड लॉगिन जोडलेले नाही). तुम्ही थेट अॅप उघडून सर्व 3D/4D आणि AI सुविधा वापरू शकता.'
                  : 'This web build currently runs in local browser preview mode (cloud Google/Firebase sign-in is not connected yet). You can continue directly in preview mode with full access to 3D/4D anatomy and AI features.'
                : lang === 'HI'
                ? 'लोकल प्रीव्यू मोड में पासवर्ड आपके ब्राउज़र से बाहर नहीं भेजा जाता। आप किसी भी वैध ईमेल व 6+ अक्षर के पासवर्ड से या "सीधे ऐप देखें" बटन से तुरंत आगे बढ़ सकते हैं।'
                : lang === 'MR'
                ? 'लोकल प्रीव्यू मोडमध्ये पासवर्ड तुमच्या ब्राउझरबाहेर पाठवला जात नाही. तुम्ही "थेट अॅप पहा" वर क्लिक करून पुढे जाऊ शकता.'
                : 'In local preview mode no password is sent to an external account server. You can enter with any valid email and 6+ character password, or tap "Explore App Directly".'}
            </p>
            <div className="mt-4 flex gap-2">
              <SecondaryBtn className="flex-1" onClick={() => setInfoSheet(null)}>
                {lang === 'HI' ? 'बंद करें' : lang === 'MR' ? 'बंद करा' : 'Close'}
              </SecondaryBtn>
              <PrimaryBtn
                className="flex-1 bg-[#2D75EE]"
                onClick={() => {
                  setInfoSheet(null);
                  enterDirectly();
                }}
              >
                {lang === 'HI' ? 'आगे बढ़ें' : lang === 'MR' ? 'पुढे चला' : 'Explore Now'}
              </PrimaryBtn>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export const OnboardingScreen: React.FC<{
  lang: AppLanguage;
  mode: LearningMode;
  onLanguageChange: (l: AppLanguage) => void;
  onModeChange: (m: LearningMode) => void;
  onComplete: () => void;
}> = ({ lang, mode, onLanguageChange, onModeChange, onComplete }) => {
  const [step, setStep] = useState(0);
  const [consent, setConsent] = useState(true);

  return (
    <div className="screen-transition flex min-h-[100dvh] flex-col bg-clinical-bg px-5 py-6 safe-pt safe-pb dark:bg-[#0A1320]">
      <div className="mb-4 flex gap-1.5">
        {[0, 1, 2].map((i) => (
          <div
            key={i}
            className={`h-1.5 flex-1 rounded-full ${
              i <= step ? 'bg-brand' : 'bg-clinical-outlineVariant dark:bg-[#223550]'
            }`}
          />
        ))}
      </div>

      {step === 0 && (
        <div className="flex flex-1 flex-col justify-between gap-5">
          <div>
            <img
              src="/images/welcome_hero.jpg"
              alt="Family wellness"
              className="h-52 w-full rounded-3xl object-cover shadow-sm"
            />
            <h2 className="mt-5 text-2xl font-extrabold">
              {lang === 'HI' ? 'अपनी भाषा चुनें' : lang === 'MR' ? 'तुमची भाषा निवडा' : 'Choose your language'}
            </h2>
            <p className="mt-1 text-sm text-clinical-secondary dark:text-[#A8BDD8]">
              {lang === 'HI'
                ? 'हर स्क्रीन और AI गाइड आपकी चुनी भाषा में दिखेगा।'
                : lang === 'MR'
                ? 'सर्व स्क्रीन आणि AI गाइड तुमच्या निवडलेल्या भाषेत दिसतील.'
                : 'Every screen, safety alert, and AI reply adapts to your chosen language.'}
            </p>
            <div className="mt-4 grid gap-2.5">
              {(['EN', 'HI', 'MR'] as AppLanguage[]).map((l) => (
                <button
                  key={l}
                  type="button"
                  onClick={() => onLanguageChange(l)}
                  className={`touch-target flex items-center justify-between rounded-2xl border px-4 py-3 text-left font-semibold transition ${
                    lang === l
                      ? 'border-brand bg-brand-container text-brand-onContainer dark:bg-[#143568] dark:text-[#DCEAFF]'
                      : 'border-clinical-outlineVariant bg-white dark:border-[#223550] dark:bg-[#111E30]'
                  }`}
                >
                  <span>
                    {LANG_META[l].nativeLabel} ({LANG_META[l].label})
                  </span>
                  {lang === l && <CheckCircle2 className="h-5 w-5 text-brand" />}
                </button>
              ))}
            </div>
          </div>
          <PrimaryBtn onClick={() => setStep(1)} className="w-full">
            {lang === 'HI' ? 'आगे बढ़ें' : lang === 'MR' ? 'पुढे चला' : 'Continue'}{' '}
            <ArrowRight className="h-4 w-4" />
          </PrimaryBtn>
        </div>
      )}

      {step === 1 && (
        <div className="flex flex-1 flex-col justify-between gap-5">
          <div>
            <div className="inline-flex items-center gap-1.5 rounded-full bg-mint-container px-3 py-1 text-xs font-bold text-mint-onContainer">
              <Sparkles className="h-3.5 w-3.5" />
              {lang === 'HI' ? 'सीखने का स्तर' : lang === 'MR' ? 'समजण्याची पातळी' : 'EXPERIENCE LEVEL'}
            </div>
            <h2 className="mt-3 text-2xl font-extrabold">
              {lang === 'HI' ? 'आप कैसे समझना पसंद करेंगे?' : lang === 'MR' ? 'तुम्हाला कशी माहिती हवी?' : 'How should we explain?'}
            </h2>
            <div className="mt-4 grid gap-3">
              {[
                {
                  id: 'EVERYDAY' as LearningMode,
                  title:
                    lang === 'HI'
                      ? 'सरल मोड (डिफ़ॉल्ट)'
                      : lang === 'MR'
                      ? 'सोपे मोड (डिफॉल्ट)'
                      : 'Basic Mode (Recommended)',
                  desc:
                    lang === 'HI'
                      ? 'आसान शब्द और सिर्फ़ ज़रूरी बात।'
                      : lang === 'MR'
                      ? 'सोप्या शब्दांत गरजेची माहिती.'
                      : 'Short, everyday language and essential tips.',
                },
                {
                  id: 'FAMILY' as LearningMode,
                  title: lang === 'HI' ? 'परिवार मोड' : lang === 'MR' ? 'कुटुंब मोड' : 'Family Mode',
                  desc:
                    lang === 'HI'
                      ? 'किफ़ायती भारतीय भोजन व परिवार की आदतें।'
                      : lang === 'MR'
                      ? 'स्वस्त भारतीय अन्न आणि कुटुंबाची काळजी.'
                      : 'Affordable Indian nutrition & family habits.',
                },
                {
                  id: 'STUDENT' as LearningMode,
                  title: lang === 'HI' ? 'विस्तृत मोड' : lang === 'MR' ? 'सविस्तर मोड' : 'Detailed Mode',
                  desc:
                    lang === 'HI'
                      ? 'गहरी शरीर रचना और मेडिकल शब्दावली।'
                      : lang === 'MR'
                      ? 'सविस्तर शरीररचना आणि वैद्यकीय संज्ञा.'
                      : 'Deeper anatomy, nutrients, and science terms.',
                },
              ].map((item) => (
                <button
                  key={item.id}
                  type="button"
                  onClick={() => onModeChange(item.id)}
                  className={`touch-target rounded-2xl border p-4 text-left transition ${
                    mode === item.id
                      ? 'border-brand bg-brand-container/70 dark:bg-[#143568]'
                      : 'border-clinical-outlineVariant bg-white dark:border-[#223550] dark:bg-[#111E30]'
                  }`}
                >
                  <div className="flex items-center justify-between">
                    <span className="font-bold">{item.title}</span>
                    {mode === item.id && <CheckCircle2 className="h-5 w-5 text-brand" />}
                  </div>
                  <p className="mt-1 text-xs text-clinical-secondary dark:text-[#A8BDD8]">{item.desc}</p>
                </button>
              ))}
            </div>
          </div>
          <div className="flex gap-2.5">
            <SecondaryBtn onClick={() => setStep(0)}>
              {lang === 'HI' ? 'पीछे' : lang === 'MR' ? 'मागे' : 'Back'}
            </SecondaryBtn>
            <PrimaryBtn onClick={() => setStep(2)} className="flex-1">
              {lang === 'HI' ? 'आगे बढ़ें' : lang === 'MR' ? 'पुढे चला' : 'Continue'}
            </PrimaryBtn>
          </div>
        </div>
      )}

      {step === 2 && (
        <div className="flex flex-1 flex-col justify-between gap-5">
          <div>
            <h2 className="text-2xl font-extrabold">
              {lang === 'HI' ? 'सुरक्षा और गोपनीयता' : lang === 'MR' ? 'सुरक्षा आणि गोपनीयता' : 'Safety & Privacy Promise'}
            </h2>
            <ul className="mt-4 space-y-3 rounded-2xl border border-clinical-outlineVariant bg-white p-4 text-sm dark:border-[#223550] dark:bg-[#111E30]">
              <li className="flex gap-2.5">
                <ShieldCheck className="h-5 w-5 shrink-0 text-mint-brand" />{' '}
                <span>
                  {lang === 'HI'
                    ? 'यह ऐप बीमारी का निदान नहीं करता और दवा नहीं लिखता।'
                    : lang === 'MR'
                    ? 'हे अॅप निदान करत नाही किंवा औषध लिहून देत नाही.'
                    : 'Never diagnoses diseases or prescribes medicine.'}
                </span>
              </li>
              <li className="flex gap-2.5">
                <ShieldCheck className="h-5 w-5 shrink-0 text-mint-brand" />{' '}
                <span>
                  {lang === 'HI'
                    ? 'आपातकाल में तुरंत 112 या 108 पर कॉल करें।'
                    : lang === 'MR'
                    ? 'आणीबाणीत तात्काळ 112 किंवा 108 वर कॉल करा.'
                    : 'Always highlights emergency numbers 112 / 108.'}
                </span>
              </li>
              <li className="flex gap-2.5">
                <ShieldCheck className="h-5 w-5 shrink-0 text-mint-brand" />{' '}
                <span>
                  {lang === 'HI'
                    ? 'आप अपना डेटा कभी भी डाउनलोड या डिलीट कर सकते हैं।'
                    : lang === 'MR'
                    ? 'तुम्ही तुमचा डेटा कधीही डाउनलोड किंवा डिलीट करू शकता.'
                    : 'Export or delete all your records anytime in Settings.'}
                </span>
              </li>
            </ul>
            <label className="touch-target mt-4 flex cursor-pointer items-start gap-3 rounded-2xl border border-clinical-outlineVariant bg-white p-3.5 text-xs dark:border-[#223550] dark:bg-[#111E30]">
              <input
                type="checkbox"
                checked={consent}
                onChange={(e) => setConsent(e.target.checked)}
                className="mt-0.5 h-5 w-5 accent-brand"
              />
              <span>
                {lang === 'HI'
                  ? 'मैं समझता/समझती हूँ कि SwaDeh AI केवल स्वास्थ्य जागरूकता के लिए है।'
                  : lang === 'MR'
                  ? 'मला समजते की SwaDeh AI फक्त आरोग्य माहितीसाठी आहे.'
                  : 'I understand SwaDeh AI is for health education only, not medical diagnosis.'}
              </span>
            </label>
          </div>
          <div className="flex gap-2.5">
            <SecondaryBtn onClick={() => setStep(1)}>
              {lang === 'HI' ? 'पीछे' : lang === 'MR' ? 'मागे' : 'Back'}
            </SecondaryBtn>
            <PrimaryBtn onClick={onComplete} disabled={!consent} className="flex-1">
              {lang === 'HI' ? 'शुरू करें' : lang === 'MR' ? 'सुरू करा' : 'Start Using SwaDeh AI'}
            </PrimaryBtn>
          </div>
        </div>
      )}
    </div>
  );
};
