import { AppLanguage } from '../data/types';
import { cleanReadableHealthText, LANG_META } from '../data/strings';

export function speakText(
  text: string,
  lang: AppLanguage,
  onStart?: () => void,
  onEnd?: () => void,
  onError?: (msg: string) => void
): void {
  if (typeof window === 'undefined' || !('speechSynthesis' in window)) {
    onError?.(
      lang === 'HI'
        ? 'इस ब्राउज़र में पढ़कर सुनाने की सुविधा उपलब्ध नहीं है।'
        : lang === 'MR'
        ? 'या ब्राउझरमध्ये वाचून दाखवण्याची सुविधा उपलब्ध नाही.'
        : 'Read-aloud voice is not available in this browser.'
    );
    return;
  }

  window.speechSynthesis.cancel();
  const clean = cleanReadableHealthText(text).replace(/•/g, '. ').slice(0, 2600);
  if (!clean) return;

  const utter = new SpeechSynthesisUtterance(clean);
  const tag = LANG_META[lang].localeTag;
  const voices = window.speechSynthesis.getVoices();
  const match =
    voices.find((v) => v.lang.toLowerCase() === tag.toLowerCase()) ||
    voices.find((v) => v.lang.toLowerCase().startsWith(lang.toLowerCase()));

  utter.lang = match ? match.lang : tag;
  if (match) utter.voice = match;
  utter.rate = 0.94;
  utter.pitch = 1.0;
  utter.onstart = () => onStart?.();
  utter.onend = () => onEnd?.();
  utter.onerror = () => {
    onEnd?.();
    onError?.(
      lang === 'HI'
        ? 'इस भाषा के लिए आवाज़ उपलब्ध नहीं है।'
        : lang === 'MR'
        ? 'या भाषेसाठी आवाज उपलब्ध नाही.'
        : 'Voice unavailable for this language on your device.'
    );
  };
  window.speechSynthesis.speak(utter);
}

export function stopSpeaking(): void {
  if (typeof window !== 'undefined' && 'speechSynthesis' in window) {
    window.speechSynthesis.cancel();
  }
}

export function startVoiceDictation(
  lang: AppLanguage,
  onResult: (transcript: string) => void,
  onError: (msg: string) => void
): (() => void) | null {
  const win = window as unknown as Record<string, unknown>;
  const SpeechRec = (win.SpeechRecognition || win.webkitSpeechRecognition) as
    | (new () => {
        lang: string;
        interimResults: boolean;
        maxAlternatives: number;
        onresult: (ev: { results: ArrayLike<ArrayLike<{ transcript: string }>> }) => void;
        onerror: () => void;
        start: () => void;
        stop: () => void;
      })
    | undefined;

  if (!SpeechRec) {
    onError(
      lang === 'HI'
        ? 'इस ब्राउज़र में वॉइस टाइपिंग उपलब्ध नहीं है।'
        : lang === 'MR'
        ? 'या ब्राउझरमध्ये व्हॉइस टायपिंग उपलब्ध नाही.'
        : 'Voice input is not supported in this browser.'
    );
    return null;
  }

  const rec = new SpeechRec();
  rec.lang = LANG_META[lang].localeTag;
  rec.interimResults = false;
  rec.maxAlternatives = 1;
  rec.onresult = (ev) => {
    const text = ev.results?.[0]?.[0]?.transcript || '';
    if (text.trim()) onResult(text.trim());
  };
  rec.onerror = () => {
    onError(
      lang === 'HI'
        ? 'आवाज़ समझ नहीं आई। कृपया फिर से बोलें या टाइप करें।'
        : lang === 'MR'
        ? 'आवाज ऐकू आला नाही. कृपया पुन्हा बोला किंवा लिहा.'
        : 'Could not hear clearly. Please try again or type.'
    );
  };
  rec.start();
  return () => rec.stop();
}
