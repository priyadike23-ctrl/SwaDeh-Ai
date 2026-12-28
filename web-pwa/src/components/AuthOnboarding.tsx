import React, { useState } from 'react';
import { ArrowRight, CheckCircle2, Eye, EyeOff, ShieldCheck, Sparkles, UserCheck } from 'lucide-react';
import { AppLanguage, AuthUser, LearningMode } from '../data/types';
import { LANG_META } from '../data/strings';
import { inputCls, PrimaryBtn, SecondaryBtn } from './Ui';

export const AuthScreen: React.FC<{
  lang: AppLanguage;
  onLanguageChange: (l: AppLanguage) => void;
  onAuthSuccess: (user: AuthUser) => void;
}> = ({ lang, onLanguageChange, onAuthSuccess }) => {
  const [isSignUp, setIsSignUp] = useState(false);
  const [name, setName] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [showPw, setShowPw] = useState(false);
  const [error, setError] = useState('');

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    if (!email.trim() || !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email.trim())) {
      setError(
        lang === 'HI' ? 'कृपया सही ईमेल लिखें।' : lang === 'MR' ? 'कृपया योग्य ईमेल लिहा.' : 'Please enter a valid email address.'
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

  return (
    <div className="screen-transition flex min-h-[100dvh] flex-col bg-gradient-to-b from-[#EAF2FF] via-clinical-bg to-clinical-surface px-5 py-6 safe-pt safe-pb dark:from-[#0E1E36] dark:via-[#0A1320] dark:to-[#0A1320]">
      {/* Language Pills */}
      <div className="flex justify-end gap-1.5">
        {(['EN', 'HI', 'MR'] as AppLanguage[]).map((l) => (
          <button
            key={l}
            type="button"
            onClick={() => onLanguageChange(l)}
            className={`min-h-[38px] rounded-full px-3 text-xs font-semibold transition ${
              lang === l
                ? 'bg-brand text-white shadow-sm'
                : 'bg-white/80 text-clinical-secondary border border-clinical-outlineVariant dark:bg-[#1A2A42] dark:text-[#A8BDD8] dark:border-[#223550]'
            }`}
          >
            {LANG_META[l].nativeLabel}
          </button>
        ))}
      </div>

      {/* Hero Header */}
      <div className="mt-4 flex flex-col items-center text-center">
        <img
          src="/icons/app-icon.jpg"
          alt="SwaDeh AI"
          className="h-20 w-20 rounded-3xl object-cover shadow-md border-2 border-white dark:border-[#2D4363]"
        />
        <h1 className="mt-3 text-2xl font-extrabold tracking-tight text-clinical-ink dark:text-white">
          SwaDeh AI
        </h1>
        <p className="mt-1 max-w-[290px] text-sm text-clinical-secondary dark:text-[#A8BDD8]">
          {lang === 'HI'
            ? 'आपके परिवार के लिए सरल, सुरक्षित और किफ़ायती स्वास्थ्य साथी।'
            : lang === 'MR'
            ? 'तुमच्या कुटुंबासाठी सोपा, सुरक्षित आणि परवडणारा आरोग्य साथी.'
            : 'Simple, safe, and affordable health education for every family.'}
        </p>
      </div>

      {/* Auth Form Card */}
      <form
        onSubmit={handleSubmit}
        className="mt-6 space-y-3.5 rounded-3xl border border-clinical-outlineVariant bg-white p-5 shadow-lg dark:border-[#223550] dark:bg-[#111E30]"
      >
        <div className="flex rounded-xl bg-clinical-variant p-1 dark:bg-[#1A2A42]">
          <button
            type="button"
            onClick={() => setIsSignUp(false)}
            className={`touch-target flex-1 rounded-lg text-sm font-semibold transition ${
              !isSignUp ? 'bg-white text-brand shadow-sm dark:bg-[#111E30] dark:text-[#8AB4FF]' : 'text-clinical-secondary dark:text-[#A8BDD8]'
            }`}
          >
            {lang === 'HI' ? 'लॉग इन' : lang === 'MR' ? 'लॉग इन' : 'Sign In'}
          </button>
          <button
            type="button"
            onClick={() => setIsSignUp(true)}
            className={`touch-target flex-1 rounded-lg text-sm font-semibold transition ${
              isSignUp ? 'bg-white text-brand shadow-sm dark:bg-[#111E30] dark:text-[#8AB4FF]' : 'text-clinical-secondary dark:text-[#A8BDD8]'
            }`}
          >
            {lang === 'HI' ? 'नया खाता' : lang === 'MR' ? 'नवीन खाते' : 'Sign Up'}
          </button>
        </div>

        {isSignUp && (
          <input
            type="text"
            value={name}
            onChange={(e) => setName(e.target.value)}
            placeholder={lang === 'HI' ? 'आपका नाम' : lang === 'MR' ? 'तुमचे नाव' : 'Your full name'}
            className={inputCls}
            autoComplete="name"
          />
        )}

        <input
          type="email"
          value={email}
          onChange={(e) => setEmail(e.target.value)}
          placeholder={lang === 'HI' ? 'ईमेल पता' : lang === 'MR' ? 'ईमेल पत्ता' : 'Email address'}
          className={inputCls}
          autoComplete="email"
        />

        <div className="relative">
          <input
            type={showPw ? 'text' : 'password'}
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            placeholder={lang === 'HI' ? 'पासवर्ड' : lang === 'MR' ? 'पासवर्ड' : 'Password'}
            className={`${inputCls} pr-12`}
            autoComplete={isSignUp ? 'new-password' : 'current-password'}
          />
          <button
            type="button"
            onClick={() => setShowPw((s) => !s)}
            aria-label={showPw ? 'Hide password' : 'Show password'}
            className="touch-target absolute right-1 top-0 flex items-center justify-center text-clinical-muted"
          >
            {showPw ? <EyeOff className="h-4 w-4" /> : <Eye className="h-4 w-4" />}
          </button>
        </div>

        {error && <p className="text-xs font-medium text-emergency-brand">{error}</p>}

        <PrimaryBtn type="submit" className="w-full">
          {isSignUp
            ? lang === 'HI' ? 'खाता बनाएँ' : lang === 'MR' ? 'खाते तयार करा' : 'Create Account'
            : lang === 'HI' ? 'आगे बढ़ें' : lang === 'MR' ? 'लॉग इन करा' : 'Log In'}
          <ArrowRight className="h-4 w-4" />
        </PrimaryBtn>

        <div className="relative flex items-center py-1">
          <div className="flex-grow border-t border-clinical-outlineVariant dark:border-[#223550]" />
          <span className="mx-3 text-[11px] font-medium uppercase text-clinical-muted">
            {lang === 'HI' ? 'या सीधे देखें' : lang === 'MR' ? 'किंवा थेट पहा' : 'or quick access'}
          </span>
          <div className="flex-grow border-t border-clinical-outlineVariant dark:border-[#223550]" />
        </div>

        <SecondaryBtn
          type="button"
          className="w-full border-brand/30 text-brand dark:text-[#8AB4FF]"
          onClick={() =>
            onAuthSuccess({
              uid: 'preview_user',
              name: lang === 'HI' ? 'स्वादेह सदस्य' : lang === 'MR' ? 'स्वादेह सदस्य' : 'SwaDeh Guest',
              email: 'local-preview@swadeh.app',
              isLocalPreview: true,
            })
          }
        >
          <UserCheck className="h-4 w-4" />
          {lang === 'HI'
            ? 'सीधे अंदर जाएँ (लोकल प्रीव्यू)'
            : lang === 'MR'
            ? 'थेट आत जा (लोकल प्रीव्यू)'
            : 'Enter Directly (Local Preview)'}
        </SecondaryBtn>
      </form>

      <div className="mt-5 flex items-center justify-center gap-2 text-center text-xs text-clinical-secondary dark:text-[#A8BDD8]">
        <ShieldCheck className="h-4 w-4 shrink-0 text-mint-brand" />
        <span>
          {lang === 'HI'
            ? 'आपका डेटा आपके ब्राउज़र में निजी रूप से सुरक्षित रहता है।'
            : lang === 'MR'
            ? 'तुमची माहिती तुमच्या फोन/ब्राउझरमध्ये सुरक्षित राहते.'
            : 'Your data stays private inside your device browser storage.'}
        </span>
      </div>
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
          <div key={i} className={`h-1.5 flex-1 rounded-full ${i <= step ? 'bg-brand' : 'bg-clinical-outlineVariant dark:bg-[#223550]'}`} />
        ))}
      </div>

      {step === 0 && (
        <div className="flex flex-1 flex-col justify-between gap-5">
          <div>
            <img src="/images/welcome_hero.jpg" alt="Family wellness" className="h-52 w-full rounded-3xl object-cover shadow-sm" />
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
                  <span>{LANG_META[l].nativeLabel} ({LANG_META[l].label})</span>
                  {lang === l && <CheckCircle2 className="h-5 w-5 text-brand" />}
                </button>
              ))}
            </div>
          </div>
          <PrimaryBtn onClick={() => setStep(1)} className="w-full">
            {lang === 'HI' ? 'आगे बढ़ें' : lang === 'MR' ? 'पुढे चला' : 'Continue'} <ArrowRight className="h-4 w-4" />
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
              {([
                {
                  id: 'EVERYDAY' as LearningMode,
                  title: lang === 'HI' ? 'सरल मोड (डिफ़ॉल्ट)' : lang === 'MR' ? 'सोपे मोड (डिफॉल्ट)' : 'Basic Mode (Recommended)',
                  desc: lang === 'HI' ? 'आसान शब्द और सिर्फ़ ज़रूरी बात।' : lang === 'MR' ? 'सोप्या शब्दांत गरजेची माहिती.' : 'Short, everyday language and essential tips.',
                },
                {
                  id: 'FAMILY' as LearningMode,
                  title: lang === 'HI' ? 'परिवार मोड' : lang === 'MR' ? 'कुटुंब मोड' : 'Family Mode',
                  desc: lang === 'HI' ? 'किफ़ायती भारतीय भोजन व परिवार की आदतें।' : lang === 'MR' ? 'स्वस्त भारतीय अन्न आणि कुटुंबाची काळजी.' : 'Affordable Indian nutrition & family habits.',
                },
                {
                  id: 'STUDENT' as LearningMode,
                  title: lang === 'HI' ? 'विस्तृत मोड' : lang === 'MR' ? 'सविस्तर मोड' : 'Detailed Mode',
                  desc: lang === 'HI' ? 'गहरी शरीर रचना और मेडिकल शब्दावली।' : lang === 'MR' ? 'सविस्तर शरीररचना आणि वैद्यकीय संज्ञा.' : 'Deeper anatomy, nutrients, and science terms.',
                },
              ]).map((item) => (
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
            <SecondaryBtn onClick={() => setStep(0)}>{lang === 'HI' ? 'पीछे' : lang === 'MR' ? 'मागे' : 'Back'}</SecondaryBtn>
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
              <li className="flex gap-2.5"><ShieldCheck className="h-5 w-5 shrink-0 text-mint-brand" /> <span>{lang === 'HI' ? 'यह ऐप बीमारी का निदान नहीं करता और दवा नहीं लिखता।' : lang === 'MR' ? 'हे अॅप निदान करत नाही किंवा औषध लिहून देत नाही.' : 'Never diagnoses diseases or prescribes medicine.'}</span></li>
              <li className="flex gap-2.5"><ShieldCheck className="h-5 w-5 shrink-0 text-mint-brand" /> <span>{lang === 'HI' ? 'आपातकाल में तुरंत 112 या 108 पर कॉल करें।' : lang === 'MR' ? 'आणीबाणीत तात्काळ 112 किंवा 108 वर कॉल करा.' : 'Always highlights emergency numbers 112 / 108.'}</span></li>
              <li className="flex gap-2.5"><ShieldCheck className="h-5 w-5 shrink-0 text-mint-brand" /> <span>{lang === 'HI' ? 'आप अपना डेटा कभी भी डाउनलोड या डिलीट कर सकते हैं।' : lang === 'MR' ? 'तुम्ही तुमचा डेटा कधीही डाउनलोड किंवा डिलीट करू शकता.' : 'Export or delete all your records anytime in Settings.'}</span></li>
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
            <SecondaryBtn onClick={() => setStep(1)}>{lang === 'HI' ? 'पीछे' : lang === 'MR' ? 'मागे' : 'Back'}</SecondaryBtn>
            <PrimaryBtn onClick={onComplete} disabled={!consent} className="flex-1">
              {lang === 'HI' ? 'शुरू करें' : lang === 'MR' ? 'सुरू करा' : 'Start Using SwaDeh AI'}
            </PrimaryBtn>
          </div>
        </div>
      )}
    </div>
  );
};
