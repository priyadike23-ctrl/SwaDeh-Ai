import { AppLanguage, LocalizedText, t } from './types';

export const LANG_META: Record<AppLanguage, { label: string; nativeLabel: string; localeTag: string }> = {
  EN: { label: 'English', nativeLabel: 'English', localeTag: 'en-IN' },
  HI: { label: 'Hindi', nativeLabel: 'हिन्दी', localeTag: 'hi-IN' },
  MR: { label: 'Marathi', nativeLabel: 'मराठी', localeTag: 'mr-IN' },
};

export function cleanReadableHealthText(raw: string): string {
  return raw
    .replace(/\[SRC-[A-Za-z0-9_-]+]/g, '')
    .replace(/SRC-[A-Za-z0-9_-]+/g, '')
    .replace(/\*\*/g, '')
    .replace(/__/g, '')
    .replace(/^#{1,4}\s*/gm, '')
    .replace(/[ \t]{2,}/g, ' ')
    .replace(/\n{3,}/g, '\n\n')
    .trim();
}

export const AppStrings = {
  appName: { en: 'SwaDeh AI', hi: 'SwaDeh AI', mr: 'SwaDeh AI' } as LocalizedText,
  tagline: {
    en: 'Understand your body simply. Stay safe every day.',
    hi: 'अपने शरीर को सरल भाषा में समझें। रोज़ सुरक्षित रहें।',
    mr: 'आपले शरीर सोप्या भाषेत समजून घ्या. रोज सुरक्षित राहा.',
  } as LocalizedText,
  disclaimer: {
    en: 'Health education only — not a medical diagnosis or prescription. For emergencies in India call 112 or 108.',
    hi: 'केवल स्वास्थ्य जानकारी — यह निदान या दवा का पर्चा नहीं है। आपातकाल में 112 या 108 पर कॉल करें।',
    mr: 'फक्त आरोग्य माहिती — हे निदान किंवा औषधांची चिठ्ठी नाही. आपत्कालीन स्थितीत 112 किंवा 108 वर कॉल करा.',
  } as LocalizedText,
  navHome: { en: 'Home', hi: 'होम', mr: 'होम' } as LocalizedText,
  navBody: { en: 'My Body', hi: 'मेरा शरीर', mr: 'माझे शरीर' } as LocalizedText,
  navTracker: { en: 'Tracker', hi: 'ट्रैकर', mr: 'ट्रॅकर' } as LocalizedText,
  navAi: { en: 'AI Guide', hi: 'AI गाइड', mr: 'AI गाइड' } as LocalizedText,
  navMore: { en: 'More', hi: 'अधिक', mr: 'अधिक' } as LocalizedText,
  modeBasic: { en: 'Basic', hi: 'सरल', mr: 'सोपे' } as LocalizedText,
  modeFamily: { en: 'Family', hi: 'परिवार', mr: 'कुटुंब' } as LocalizedText,
  modeDetailed: { en: 'Detailed', hi: 'विस्तृत', mr: 'सविस्तर' } as LocalizedText,
  edit: { en: 'Edit', hi: 'बदलें', mr: 'बदला' } as LocalizedText,
  delete: { en: 'Delete', hi: 'हटाएँ', mr: 'काढा' } as LocalizedText,
  save: { en: 'Save', hi: 'सहेजें', mr: 'जतन करा' } as LocalizedText,
  cancel: { en: 'Cancel', hi: 'रद्द करें', mr: 'रद्द करा' } as LocalizedText,
  back: { en: 'Back', hi: 'पीछे', mr: 'मागे' } as LocalizedText,
  symptomCategories: [
    'Pain',
    'Headache',
    'Fatigue',
    'Breathing discomfort',
    'Digestive discomfort',
    'Skin-related observations',
    'Dizziness',
    'Other symptoms',
  ],
};

export const AiGuideStrings = {
  depthBasic: { en: 'Basic', hi: 'सरल', mr: 'सोपे' } as LocalizedText,
  depthDetailed: { en: 'Detailed', hi: 'विस्तृत', mr: 'सविस्तर' } as LocalizedText,
  depthLearning: { en: 'Learning', hi: 'सीखें', mr: 'अभ्यास' } as LocalizedText,
  guideHeader: { en: 'Your Health Guide', hi: 'आपकी स्वास्थ्य मार्गदर्शिका', mr: 'तुमचा आरोग्य मार्गदर्शक' } as LocalizedText,
  fallbackHeader: { en: 'Verified Health Summary', hi: 'प्रमाणित स्वास्थ्य सारांश', mr: 'प्रमाणित आरोग्य सारांश' } as LocalizedText,
  whatWeKnow: { en: 'What we know', hi: 'हमें क्या पता है', mr: 'आपल्याला काय माहिती आहे' } as LocalizedText,
  possibleExplanations: { en: 'Possible explanations', hi: 'संभावित कारण', mr: 'शक्य कारणे' } as LocalizedText,
  notADiagnosis: {
    en: 'General possibilities — not a diagnosis',
    hi: 'सामान्य संभावनाएँ — यह निदान नहीं है',
    mr: 'सामान्य शक्यता — हे निदान नाही',
  } as LocalizedText,
  whatYouCanDo: { en: 'What you can do', hi: 'आप क्या कर सकते हैं', mr: 'तुम्ही काय करू शकता' } as LocalizedText,
  whenToConsultDoctor: { en: 'When to consult a doctor', hi: 'डॉक्टर से कब मिलें', mr: 'डॉक्टरांचा सल्ला कधी घ्यावा' } as LocalizedText,
  medicalWordsExplained: { en: 'Medical words made simple', hi: 'मेडिकल शब्दों का सरल अर्थ', mr: 'वैद्यकीय शब्दांचा सोपा अर्थ' } as LocalizedText,
  learnMore: { en: 'Learn more', hi: 'और जानें', mr: 'अधिक जाणून घ्या' } as LocalizedText,
  doctorQuestions: { en: 'Questions for your doctor', hi: 'डॉक्टर से पूछने लायक प्रश्न', mr: 'डॉक्टरांना विचारण्याचे प्रश्न' } as LocalizedText,
  sourcesTitle: { en: 'Sources', hi: 'विश्वसनीय स्रोत', mr: 'विश्वसनीय स्रोत' } as LocalizedText,
  followUpTitle: { en: 'Ask next', hi: 'आगे क्या पूछें', mr: 'पुढे काय विचारायचे?' } as LocalizedText,
  btnExplainMore: { en: 'Explain More', hi: 'और विस्तार से', mr: 'अधिक समजावून सांगा' } as LocalizedText,
  btnExplainSimply: { en: 'Explain Simply', hi: 'सरल भाषा में', mr: 'सोप्या भाषेत' } as LocalizedText,
  btnListen: { en: 'Listen', hi: 'सुनें', mr: 'ऐका' } as LocalizedText,
  btnStop: { en: 'Stop', hi: 'रोकें', mr: 'थांबवा' } as LocalizedText,
  btnTranslate: { en: 'Translate', hi: 'अनुवाद', mr: 'भाषांतर' } as LocalizedText,
  btnExplore3D: { en: 'Explore in 3D', hi: '3D में देखें', mr: '3D मध्ये पहा' } as LocalizedText,
  safetyActive: { en: 'Safety check on', hi: 'सुरक्षा जांच चालू', mr: 'सुरक्षा तपासणी चालू' } as LocalizedText,
  contextLabel: { en: 'Logs', hi: 'रिकॉर्ड', mr: 'नोंदी' } as LocalizedText,
  welcomeTitle: { en: 'Friendly Health Guide', hi: 'आपका सरल स्वास्थ्य गाइड', mr: 'तुमचा सोपा आरोग्य गाइड' } as LocalizedText,
  welcomeBody: {
    en: 'Ask in everyday English, Hindi, or Marathi. Answers start short and simple, explain medical words right away, and never diagnose diseases.',
    hi: 'आसान हिंदी, मराठी या अंग्रेजी में सवाल पूछें। जवाब पहले छोटा व सरल होगा, कठिन शब्दों का अर्थ तुरंत बताया जाएगा, और हम कभी निदान नहीं करते।',
    mr: 'सोप्या मराठी, हिंदी किंवा इंग्रजीत प्रश्न विचारा. उत्तर आधी लहान व सोपे असेल, अवघड शब्दांचा अर्थ लगेच सांगितला जाईल.',
  } as LocalizedText,
  inputPlaceholder: { en: 'Ask or tap mic to speak…', hi: 'सवाल लिखें या माइक से बोलें…', mr: 'प्रश्न लिहा किंवा माइकने बोला…' } as LocalizedText,
  tabChat: { en: 'Health Chat', hi: 'स्वास्थ्य चैट', mr: 'आरोग्य चॅट' } as LocalizedText,
  tabMedicine: { en: 'Medicine & QR', hi: 'दवा और QR', mr: 'औषध व QR' } as LocalizedText,
  symStep0Title: { en: 'How are you feeling?', hi: 'आपको कैसा महसूस हो रहा है?', mr: 'तुम्हाला कसे वाटत आहे?' } as LocalizedText,
  symStep1Title: { en: 'A few quick questions', hi: 'कुछ आसान सवाल', mr: 'काही सोपे प्रश्न' } as LocalizedText,
  symStep2Title: { en: 'Your safe summary', hi: 'आपका सुरक्षित सारांश', mr: 'तुमचा सुरक्षित सारांश' } as LocalizedText,
  symQWhenStarted: { en: 'When did it start?', hi: 'यह कब शुरू हुआ?', mr: 'हे कधी सुरू झाले?' } as LocalizedText,
  symQHowOften: { en: 'How often does it happen?', hi: 'यह कितनी बार होता है?', mr: 'हे किती वेळा होते?' } as LocalizedText,
  symQTrend: { en: 'Is it getting better or worse?', hi: 'यह बेहतर हो रहा है या बढ़ रहा है?', mr: 'हे बरे होत आहे की वाढत आहे?' } as LocalizedText,
  symQSeverity: { en: 'How strong does it feel?', hi: 'यह कितना तेज़ है?', mr: 'हे किती तीव्र वाटते?' } as LocalizedText,
  symSaveCheck: { en: 'Check Safety & Save', hi: 'सुरक्षा जांचें और सहेजें', mr: 'सुरक्षा तपासा आणि जतन करा' } as LocalizedText,
  symSummaryReported: { en: 'What you reported', hi: 'आपने जो बताया', mr: 'तुम्ही जे सांगितले' } as LocalizedText,
  symAskAiBtn: { en: 'Ask AI Guide', hi: 'AI गाइड से पूछें', mr: 'AI गाइडला विचारा' } as LocalizedText,
  symLogAnother: { en: 'Log Another', hi: 'नया लक्षण दर्ज करें', mr: 'नवीन लक्षण नोंदवा' } as LocalizedText,

  symptomCategoryLabel(cat: string, lang: AppLanguage): string {
    switch (cat) {
      case 'Pain': return t({ en: 'Pain', hi: 'दर्द', mr: 'वेदना' }, lang);
      case 'Headache': return t({ en: 'Headache', hi: 'सिरदर्द', mr: 'डोकेदुखी' }, lang);
      case 'Fatigue': return t({ en: 'Tiredness', hi: 'थकान', mr: 'थकवा' }, lang);
      case 'Breathing discomfort': return t({ en: 'Breathing', hi: 'सांस की तकलीफ़', mr: 'श्वास त्रास' }, lang);
      case 'Digestive discomfort': return t({ en: 'Stomach', hi: 'पेट की परेशानी', mr: 'पोटाचा त्रास' }, lang);
      case 'Skin-related observations': return t({ en: 'Skin', hi: 'त्वचा', mr: 'त्वचा' }, lang);
      case 'Dizziness': return t({ en: 'Dizziness', hi: 'चक्कर', mr: 'चक्कर' }, lang);
      default: return t({ en: 'Other', hi: 'अन्य', mr: 'इतर' }, lang);
    }
  },
  starterPrompts(lang: AppLanguage): string[] {
    if (lang === 'HI') {
      return [
        'मुझे बार-बार थकान और सिरदर्द रहता है',
        'पानी की कमी से सिरदर्द क्यों होता है?',
        'आयरन शरीर और खून के लिए क्यों ज़रूरी है?',
        'HbA1c टेस्ट का मतलब क्या होता है?',
      ];
    }
    if (lang === 'MR') {
      return [
        'मला वारंवार थकवा आणि डोकेदुखी होते',
        'पाणी कमी प्यायल्याने डोकेदुखी का होते?',
        'लोह (आयरन) रक्तासाठी का महत्त्वाचे आहे?',
        'HbA1c तपासणी म्हणजे काय?',
      ];
    }
    return [
      'I frequently feel tired and have headaches',
      'Why does dehydration cause headaches?',
      'How does iron help blood and energy?',
      'What does HbA1c test mean?',
    ];
  },
  startOptions(lang: AppLanguage): string[] {
    if (lang === 'HI') return ['आज', '1–3 दिन पहले', 'इस हफ़्ते', 'एक हफ़्ते से ज़्यादा'];
    if (lang === 'MR') return ['आज', '1–3 दिवसांपूर्वी', 'या आठवड्यात', 'एका आठवड्यापेक्षा जास्त'];
    return ['Today', '1–3 days ago', 'This week', 'Over a week'];
  },
  freqOptions(lang: AppLanguage): string[] {
    if (lang === 'HI') return ['पहली बार', 'कभी-कभी', 'रोज़', 'दिन में कई बार'];
    if (lang === 'MR') return ['पहिल्यांदाच', 'कधीकधी', 'दररोज', 'दिवसातून अनेकदा'];
    return ['First time', 'Sometimes', 'Every day', 'Many times a day'];
  },
  trendOptions(lang: AppLanguage): string[] {
    if (lang === 'HI') return ['बेहतर हो रहा है', 'वैसा ही है', 'बढ़ रहा है'];
    if (lang === 'MR') return ['बरे होत आहे', 'तसेच आहे', 'वाढत आहे'];
    return ['Getting better', 'Staying the same', 'Getting worse'];
  },
};

export const AnatomyStrings = {
  front: { en: 'Front', hi: 'आगे', mr: 'पुढील' } as LocalizedText,
  rightSide: { en: 'R-Side', hi: 'दाएँ', mr: 'उजवी' } as LocalizedText,
  back: { en: 'Back', hi: 'पीछे', mr: 'मागील' } as LocalizedText,
  leftSide: { en: 'L-Side', hi: 'बाएँ', mr: 'डावी' } as LocalizedText,
  homeHeroBadge: { en: 'INTERACTIVE 3D ANATOMY', hi: 'इंटरैक्टिव 3D शरीर', mr: 'इंटरअॅक्टिव्ह 3D शरीर' } as LocalizedText,
  homeHeroTitle: { en: 'Explore My Body', hi: 'मेरे शरीर को समझें', mr: 'माझे शरीर जाणून घ्या' } as LocalizedText,
  homeHeroSubtitle: {
    en: 'View Front, Side & Back organs from head to toe. Tap any part for precautions and doctor guidance.',
    hi: 'आगे, साइड और पीछे से अंग देखें। किसी भी अंग पर टैप करके सावधानियाँ व डॉक्टर मार्गदर्शन पाएँ।',
    mr: 'पुढून, बाजूने आणि मागून अवयव पहा. कोणत्याही अवयवावर टॅप करून काळजी व डॉक्टरांचे मार्गदर्शन मिळवा.',
  } as LocalizedText,
  precautionsTitle: { en: 'Precautions & Care to Take', hi: 'लेने योग्य सावधानियाँ', mr: 'घ्यावयाची काळजी' } as LocalizedText,
  avoidTitle: { en: 'What to Avoid', hi: 'किन चीज़ों से बचें', mr: 'काय टाळावे' } as LocalizedText,
  warningSignsTitle: { en: 'Warning Signs — See a Doctor', hi: 'खतरे के संकेत — डॉक्टर को दिखाएँ', mr: 'धोक्याची चिन्हे — डॉक्टरांना भेटा' } as LocalizedText,
  whatMayHappen: { en: 'What may be happening', hi: 'क्या कारण हो सकता है', mr: 'काय घडत असू शकते' } as LocalizedText,
  emergencyTitle: { en: 'Emergency or Severe Pain', hi: 'आपातकाल या तेज़ दर्द', mr: 'तातडीची स्थिती किंवा तीव्र वेदना' } as LocalizedText,
  appointmentTitle: { en: 'Schedule a Doctor Visit', hi: 'डॉक्टर से अपॉइंटमेंट लें', mr: 'डॉक्टरांची अपॉइंटमेंट घ्या' } as LocalizedText,
};
