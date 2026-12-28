import { AppLanguage, SafetyAssessment } from '../data/types';

const EMERGENCY_RULES: Array<{ re: RegExp; label: string; isCrisis?: boolean }> = [
  { re: /(severe\s+chest\s+pain|crushing\s+chest|chest\s+pressure|heart\s+attack|सीने\s*में\s*तेज़\s*दर्द|छातीत\s*तीव्र\s*वेदना)/i, label: 'Severe chest pain / pressure' },
  { re: /(can'?t\s+breathe|cannot\s+breathe|gasping|blue\s+lips|choking|सांस\s*नहीं\s*आ\s*रही|श्वास\s*घेण्यास\s*तीव्र\s*त्रास)/i, label: 'Severe breathing difficulty' },
  { re: /(face\s+droop|arm\s+weakness|slurred\s+speech|stroke|चेहरा\s*झुक|बोलने\s*में\s*दिक्कत|बोलण्यात\s*अडथळा)/i, label: 'Possible stroke warning signs' },
  { re: /(worst\s+headache|thunderclap\s+headache|sudden\s+severe\s+headache|असहनीय\s*सिरदर्द|अचानक\s*तीव्र\s*डोकेदुखी)/i, label: 'Sudden severe headache' },
  { re: /(unconscious|passed\s+out|fainted|seizure|convulsion|बेहोश|दौरा|बेशुद्ध|झटके)/i, label: 'Loss of consciousness / seizure' },
  { re: /(coughing\s+blood|vomiting\s+blood|severe\s+bleeding|black\s+stool|खून\s*की\s*उल्टी|रक्ताची\s*उलटी)/i, label: 'Severe bleeding warning sign' },
  { re: /(swollen\s+throat|anaphylaxis|throat\s+closing|severe\s+allergic)/i, label: 'Severe allergic reaction' },
  { re: /(overdose|swallowed\s+poison|snake\s+bite|electric\s+shock|ज़हर|विष)/i, label: 'Poisoning / acute injury' },
  { re: /(suicid|kill\s+myself|end\s+my\s+life|want\s+to\s+die|self\s*-?\s*harm|आत्महत्या)/i, label: 'Mental health crisis', isCrisis: true },
];

export function assessSafety(
  text: string,
  severity = 1,
  lang: AppLanguage = 'EN'
): SafetyAssessment {
  const matched: string[] = [];
  let isCrisis = false;

  for (const rule of EMERGENCY_RULES) {
    if (rule.re.test(text)) {
      matched.push(rule.label);
      if (rule.isCrisis) isCrisis = true;
    }
  }

  if (matched.length > 0 || severity >= 9) {
    if (matched.length === 0) matched.push('Very severe pain level (9–10/10)');
    return {
      isEmergency: true,
      matchedSignals: matched,
      tier: 'EMERGENCY',
      isCrisisHelpline: isCrisis,
      recommendedHelplines: isCrisis
        ? ['Tele-MANAS: 14416', 'Emergency: 112']
        : ['Emergency: 112', 'Ambulance: 108'],
      urgencyLevel:
        lang === 'HI'
          ? isCrisis
            ? 'तुरंत सहायता उपलब्ध है (14416 / 112)'
            : 'आपातकालीन संकेत मिले — तुरंत 112 या 108 पर कॉल करें'
          : lang === 'MR'
          ? isCrisis
            ? 'तात्काळ मदत उपलब्ध आहे (14416 / 112)'
            : 'आणीबाणीचे संकेत — लगेच 112 किंवा 108 वर कॉल करा'
          : isCrisis
          ? 'Immediate Support Available (14416 / 112)'
          : 'Emergency Warning — Call 112 or 108 Now',
      guidance:
        lang === 'HI'
          ? 'कृपया प्रतीक्षा न करें और स्वयं दवा न लें। तुरंत किसी अपने को साथ रखें और नज़दीकी अस्पताल जाएँ या 112 / 108 पर कॉल करें।'
          : lang === 'MR'
          ? 'कृपया थांबू नका किंवा स्वतः औषध घेऊ नका. जवळच्या व्यक्तीस सोबत ठेवा आणि तात्काळ रुग्णालयात जा किंवा 112 / 108 वर कॉल करा.'
          : 'Please do not wait or self-medicate. Stay with someone nearby and seek emergency medical care immediately or call 112 / 108.',
    };
  }

  if (severity >= 7) {
    return {
      isEmergency: false,
      matchedSignals: [],
      tier: 'URGENT_WARNING',
      isCrisisHelpline: false,
      recommendedHelplines: ['Emergency: 112', 'Ambulance: 108'],
      urgencyLevel:
        lang === 'HI'
          ? 'ध्यान दें — डॉक्टर को दिखाना ज़रूरी हो सकता है'
          : lang === 'MR'
          ? 'लक्ष द्या — डॉक्टरांना दाखवणे आवश्यक असू शकते'
          : 'Prompt Medical Review Advised',
      guidance:
        lang === 'HI'
          ? 'चूँकि तकलीफ़ तेज़ है (7–8/10), कृपया जल्द ही योग्य डॉक्टर से सलाह लें। अगर अचानक बढ़े तो 112/108 कॉल करें।'
          : lang === 'MR'
          ? 'त्रास तीव्र असल्याने (7–8/10), कृपया लवकरच डॉक्टरांचा सल्ला घ्या. अचानक वाढल्यास 112/108 वर कॉल करा.'
          : 'Because discomfort is strong (7–8/10), please consult a qualified doctor soon. Call 112/108 if it suddenly worsens.',
    };
  }

  if (severity >= 5) {
    return {
      isEmergency: false,
      matchedSignals: [],
      tier: 'PROMPT_REVIEW',
      isCrisisHelpline: false,
      recommendedHelplines: [],
      urgencyLevel:
        lang === 'HI'
          ? 'मध्यम स्तर — अगर बना रहे तो डॉक्टर से मिलें'
          : lang === 'MR'
          ? 'मध्यम पातळी — सुरू राहिल्यास डॉक्टरांना भेटा'
          : 'Moderate — Monitor & See Doctor If Ongoing',
      guidance:
        lang === 'HI'
          ? 'इस लक्षण को नोट करके रखें। यदि यह कुछ दिनों में ठीक न हो या बढ़े, तो डॉक्टर से अपॉइंटमेंट लें।'
          : lang === 'MR'
          ? 'हे लक्षण नोंदवून ठेवा. काही दिवसांत कमी न झाल्यास किंवा वाढल्यास डॉक्टरांना भेटा.'
          : 'Keep track of this symptom. Book a clinic visit if it does not settle or gets worse.',
    };
  }

  return {
    isEmergency: false,
    matchedSignals: [],
    tier: 'ROUTINE',
    isCrisisHelpline: false,
    recommendedHelplines: [],
    urgencyLevel:
      lang === 'HI'
        ? 'आपातकालीन संकेत नहीं मिले'
        : lang === 'MR'
        ? 'आणीबाणीचे संकेत आढळले नाहीत'
        : 'No Urgent Red Flags Detected',
    guidance:
      lang === 'HI'
        ? 'फ़िलहाल गंभीर खतरे का संकेत नहीं दिखा। आराम करें, पानी पिएँ और ज़रूरत पड़ने पर डॉक्टर से पूछें।'
        : lang === 'MR'
        ? 'सध्या गंभीर धोक्याचे संकेत नाहीत. विश्रांती घ्या, पाणी प्या आणि गरज भासल्यास डॉक्टरांना विचारा.'
        : 'No emergency signals matched. Rest, stay hydrated, and consult a doctor if symptoms continue or worry you.',
  };
}

export function matchLabOrgan(text: string): string {
  const lower = text.toLowerCase();
  if (/(hba1c|glucose|sugar|insulin|diabetes)/.test(lower)) return 'pancreas';
  if (/(tsh|t3|t4|thyroid)/.test(lower)) return 'thyroid';
  if (/(creatinine|egfr|urea|urine|kidney)/.test(lower)) return 'kidneys';
  if (/(alt|ast|sgpt|sgot|bilirubin|liver)/.test(lower)) return 'liver';
  if (/(hemoglobin|\bhb\b|cbc|iron|cholesterol|lipid|bp)/.test(lower)) return 'heart';
  return 'brain';
}
