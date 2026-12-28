import {
  AppLanguage,
  ExplanationDepth,
  MedicalKnowledgeEntry,
  MedicineGuideInfo,
  StructuredAiResponse,
} from '../data/types';
import { retrieveKnowledge } from '../data/knowledgeBase';
import { cleanReadableHealthText } from '../data/strings';
import { getSessionGeminiKey } from './storage';

const GLOSSARY_HINTS = {
  dehydration: {
    EN: { term: 'Dehydration', meaning: 'Your body does not have enough water.' },
    HI: { term: 'डिहाइड्रेशन (पानी की कमी)', meaning: 'शरीर में ज़रूरत से कम पानी होना।' },
    MR: { term: 'डिहायड्रेशन', meaning: 'शरीरात गरजेपेक्षा कमी पाणी असणे.' },
  },
  anaemia: {
    EN: { term: 'Anaemia', meaning: 'Low red blood cells or low iron, so your body gets less oxygen.' },
    HI: { term: 'एनीमिया (खून की कमी)', meaning: 'शरीर में आयरन या लाल रक्त कोशिकाओं की कमी होना।' },
    MR: { term: 'अॅनिमिया (रक्तक्षय)', meaning: 'शरीरात लोह किंवा लाल रक्तपेशी कमी असणे.' },
  },
  hba1c: {
    EN: { term: 'HbA1c', meaning: 'A blood test showing average blood sugar over the last 2–3 months.' },
    HI: { term: 'HbA1c', meaning: 'पिछले 2–3 महीने का औसत ब्लड शुगर बताने वाली जांच।' },
    MR: { term: 'HbA1c', meaning: 'मागील 2–3 महिन्यांची सरासरी रक्तातील साखर दाखवणारी तपासणी.' },
  },
  inflammation: {
    EN: { term: 'Inflammation', meaning: 'Your body swelling or heating up slightly while fighting irritation or germs.' },
    HI: { term: 'सूजन (इन्फ्लेमेशन)', meaning: 'किसी चोट या संक्रमण से लड़ते समय शरीर में हल्की सूजन या जलन।' },
    MR: { term: 'सूज (दाह)', meaning: 'जंतुसंसर्ग किंवा जखम बरी करताना शरीरात येणारी सूज किंवा जळजळ.' },
  },
};

function buildVerifiedFallback(
  question: string,
  lang: AppLanguage,
  depth: ExplanationDepth,
  retrieved: MedicalKnowledgeEntry[]
): StructuredAiResponse {
  const q = question.toLowerCase();
  const glossary = [];
  if (/water|dehydrat|headache|पानी|पाणी|सिरदर्द|डोकेदुखी/.test(q)) glossary.push(GLOSSARY_HINTS.dehydration[lang]);
  if (/iron|blood|tired|fatigue|hb|आयरन|थकान|थकवा|लोह/.test(q)) glossary.push(GLOSSARY_HINTS.anaemia[lang]);
  if (/hba1c|sugar|diabetes|शुगर|साखर/.test(q)) glossary.push(GLOSSARY_HINTS.hba1c[lang]);
  if (glossary.length === 0) glossary.push(GLOSSARY_HINTS.inflammation[lang]);

  const relatedOrgans = Array.from(new Set(retrieved.flatMap((r) => r.organIds))).slice(0, 3);
  if (relatedOrgans.length === 0) relatedOrgans.push('brain', 'heart');

  const isHi = lang === 'HI';
  const isMr = lang === 'MR';

  return {
    plainSummary: isHi
      ? 'यह जानकारी विश्वसनीय स्वास्थ्य स्रोतों (WHO, NHS, MedlinePlus, ICMR-NIN) पर आधारित सरल सारांश है। लाइव AI उत्तर के लिए आप Settings में अपनी Gemini कुंजी जोड़ सकते हैं।'
      : isMr
      ? 'ही माहिती विश्वसनीय आरोग्य स्रोतांवर (WHO, NHS, MedlinePlus, ICMR-NIN) आधारित सोपा सारांश आहे. लाईव्ह AI उत्तरासाठी Settings मध्ये तुमची Gemini की जोडा.'
      : 'This is a verified public-health summary based on trusted guides (WHO, NHS, MedlinePlus, ICMR-NIN). Add a Gemini key in Settings (or VITE_GEMINI_API_KEY) to unlock live AI replies.',
    confirmedFacts: retrieved.map((r) => ({
      statement: r.verifiedSummary,
      sourceId: r.id,
    })),
    possibleExplanations: [
      {
        title: isHi ? 'दैनिक आदतें' : isMr ? 'दैनंदिन सवयी' : 'Daily habits',
        explanation: isHi
          ? 'कम नींद, कम पानी पीना, समय पर खाना न खाना या तनाव से कई सामान्य लक्षण हो सकते हैं।'
          : isMr
          ? 'अपुरी झोप, कमी पाणी, अनियमित जेवण किंवा ताणामुळे अनेक सामान्य लक्षणे दिसू शकतात.'
          : 'Short sleep, low water intake, skipped meals, or everyday stress can contribute to common symptoms.',
      },
      {
        title: isHi ? 'पोषण व शरीर संतुलन' : isMr ? 'पोषण आणि संतुलन' : 'Nutrition & balance',
        explanation: isHi
          ? 'दाल, चना, हरी सब्ज़ी, मौसमी फल, रागी व दही जैसे घरगुती भोजन शरीर को मज़बूत रखते हैं।'
          : isMr
          ? 'डाळ, चणे, पालेभाज्या, स्थानिक फळे, नाचणी व दही हे घरगुती अन्न शरीर मजबूत ठेवते.'
          : 'Simple home foods like dal, chana, seasonal veggies, local fruits, ragi, and curd support everyday energy.',
      },
    ],
    selfCareSteps: isHi
      ? ['दिनभर थोड़ा-थोड़ा साफ़ पानी पिएँ।', 'समय पर सादा घर का भोजन और 7–8 घंटे की नींद लें।', 'थकान होने पर आँखों व शरीर को थोड़ा आराम दें।']
      : isMr
      ? ['दिवसभर थोडे-थोडे स्वच्छ पाणी प्या.', 'वेळेवर घरचे साधे जेवण आणि 7–8 तास झोप घ्या.', 'थकवा वाटल्यास शरीराला व डोळ्यांना विश्रांती द्या.']
      : ['Sip clean water steadily throughout the day.', 'Eat regular home-cooked meals and aim for 7–8 hours of sleep.', 'Rest your body and eyes when tired, and track changes.'],
    whenToSeeDoctor: isHi
      ? 'यदि लक्षण कुछ दिनों से ज़्यादा बने रहें, बार-बार वापस आएँ या बढ़ जाएँ, तो डॉक्टर को दिखाएँ। सीने में तेज़ दर्द, सांस में दिक्कत या बेहोशी होने पर तुरंत 112 / 108 पर कॉल करें।'
      : isMr
      ? 'लक्षणे काही दिवसांपेक्षा जास्त काळ राहिल्यास किंवा वाढल्यास डॉक्टरांना भेटा. छातीत तीव्र दुखणे, श्वास घेण्यास त्रास किंवा बेशुद्धी आल्यास लगेच 112 / 108 वर कॉल करा.'
      : 'See a doctor if symptoms last more than a few days, keep returning, or worsen. Call 112 / 108 immediately for chest pain, trouble breathing, or fainting.',
    warningSigns: isHi
      ? ['तेज़ या अचानक बढ़ने वाला दर्द', 'सांस लेने में तकलीफ़ या बेहोशी', 'तेज़ बुखार या उल्टी रुकना नहीं']
      : isMr
      ? ['तीव्र किंवा अचानक वाढणाऱ्या वेदना', 'श्वास घेण्यास त्रास किंवा बेशुद्धी', 'जास्त ताप किंवा न थांबणाऱ्या उलट्या']
      : ['Severe or suddenly worsening pain', 'Trouble breathing or fainting', 'High fever or inability to keep water down'],
    glossaryTerms: glossary,
    learnMoreText:
      depth === 'BASIC'
        ? ''
        : isHi
        ? 'शरीर के सभी अंग (मस्तिष्क, हृदय, फेफड़े, पेट, गुर्दे) ऑक्सीजन, पानी और पोषक तत्वों से मिलकर काम करते हैं। नीचे "3D में देखें" पर टैप करके हर अंग का सरल कार्य व सावधानियाँ देखें।'
        : isMr
        ? 'शरीरातील सर्व अवयव (मेंदू, हृदय, फुफ्फुसे, पोट, मूत्रपिंडे) ऑक्सिजन, पाणी आणि पोषणाच्या मदतीने एकत्र काम करतात. खाली "3D मध्ये पहा" वर टॅप करून प्रत्येक अवयवाची माहिती पहा.'
        : 'Your organs work together using oxygen, water, and nutrients from daily food. Tap "Explore in 3D" below to see organ functions, precautions, and warning signs.',
    doctorQuestions: isHi
      ? ['इस लक्षण का सबसे संभावित कारण क्या हो सकता है?', 'क्या मुझे कोई सामान्य जांच या घर के उपाय करने चाहिए?']
      : isMr
      ? ['या लक्षणाचे सर्वात सामान्य कारण काय असू शकते?', 'मला कोणती साधी तपासणी किंवा घरगुती काळजी घ्यावी लागेल?']
      : ['What could be the most likely everyday reason for this?', 'Are any simple checks or home habits helpful right now?'],
    followUpSuggestions: isHi
      ? ['पानी की कमी से सिरदर्द क्यों होता है?', 'आयरन किन सस्ते भोजन से मिलता है?']
      : isMr
      ? ['पाणी कमी प्यायल्याने डोकेदुखी का होते?', 'लोह कोणत्या स्वस्त अन्नातून मिळते?']
      : ['Why does dehydration cause headaches?', 'Which affordable Indian foods give iron?'],
    relatedOrgans,
    citationIds: retrieved.map((r) => r.id),
    contextLinks: [],
    safetyBannerNote: isHi
      ? 'केवल स्वास्थ्य जानकारी के लिए • डॉक्टर के निदान का विकल्प नहीं'
      : isMr
      ? 'फक्त आरोग्य माहितीसाठी • डॉक्टरांच्या निदानाचा पर्याय नाही'
      : 'For health education only • Not a medical diagnosis',
  };
}

export async function askHealthGuide(params: {
  question: string;
  lang: AppLanguage;
  depth: ExplanationDepth;
  contextBlock?: string;
  selectedOrganId?: string | null;
}): Promise<{ response: StructuredAiResponse; retrieved: MedicalKnowledgeEntry[]; isOfflineSummary: boolean }> {
  const retrieved = retrieveKnowledge(params.question, params.selectedOrganId, 4);
  const apiKey = getSessionGeminiKey();

  if (!apiKey) {
    return {
      response: buildVerifiedFallback(params.question, params.lang, params.depth, retrieved),
      retrieved,
      isOfflineSummary: true,
    };
  }

  const langRule =
    params.lang === 'HI'
      ? 'Write EVERY user-facing word in natural, simple everyday Hindi (Devanagari). NEVER slip into English sentences.'
      : params.lang === 'MR'
      ? 'Write EVERY user-facing word in natural, simple everyday Marathi (Devanagari). NEVER slip into English sentences.'
      : 'Write EVERY word in warm, plain, everyday English.';

  const depthRule =
    params.depth === 'BASIC'
      ? 'BASIC depth: 2–3 short friendly sentences in plainSummary, 2–3 short bullet possibilities, leave learnMoreText empty.'
      : params.depth === 'DETAILED'
      ? 'DETAILED depth: explain gently why each factor happens and include a short helpful learnMoreText.'
      : 'LEARNING depth: include clear anatomy/body-function context in learnMoreText while still explaining medical words simply.';

  const sysPrompt = `You are SwaDeh AI, a friendly health educator for ordinary Indian families and older adults.
${langRule}
${depthRule}
STRICT RULES:
- Never diagnose diseases, prescribe medicine, or give dosages.
- Never put [SRC-...] IDs or markdown (** or ##) inside any text field.
- Immediately explain any medical term used inside glossaryTerms.
- Return ONLY valid JSON matching keys: plainSummary (string), possibleExplanations (array of {title, explanation}), selfCareSteps (string[]), whenToSeeDoctor (string), warningSigns (string[]), glossaryTerms (array of {term, meaning}), learnMoreText (string), doctorQuestions (string[]), followUpSuggestions (string[]), relatedOrgans (string[] from brain,thyroid,heart,lungs,liver,stomach,pancreas,kidneys,intestines,bladder), safetyBannerNote (string).

INTERNAL REFERENCE FACTS:
${retrieved.map((r) => `- ${r.organization}: ${r.verifiedSummary}`).join('\n')}
${params.contextBlock ? `\nUSER AUTHORIZED CONTEXT:\n${params.contextBlock}` : ''}

USER QUESTION: ${params.question}`;

  try {
    const res = await fetch(
      `https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=${encodeURIComponent(apiKey)}`,
      {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          contents: [{ parts: [{ text: sysPrompt }] }],
          generationConfig: { responseMimeType: 'application/json', temperature: 0.4 },
        }),
      }
    );
    if (!res.ok) throw new Error(`HTTP ${res.status}`);
    const data = await res.json();
    const rawText: string = data?.candidates?.[0]?.content?.parts?.[0]?.text || '';
    const parsed = JSON.parse(rawText);
    const validOrgans = new Set(['brain', 'thyroid', 'heart', 'lungs', 'liver', 'stomach', 'pancreas', 'kidneys', 'intestines', 'bladder']);
    const cleanArr = (v: unknown) => (Array.isArray(v) ? v.map((x) => cleanReadableHealthText(String(x))).filter(Boolean) : []);

    return {
      response: {
        plainSummary: cleanReadableHealthText(String(parsed.plainSummary || '')),
        confirmedFacts: retrieved.map((r) => ({ statement: r.verifiedSummary, sourceId: r.id })),
        possibleExplanations: Array.isArray(parsed.possibleExplanations)
          ? parsed.possibleExplanations.map((x: { title?: string; explanation?: string }) => ({
              title: cleanReadableHealthText(String(x?.title || '')),
              explanation: cleanReadableHealthText(String(x?.explanation || '')),
            }))
          : [],
        selfCareSteps: cleanArr(parsed.selfCareSteps),
        whenToSeeDoctor: cleanReadableHealthText(String(parsed.whenToSeeDoctor || '')),
        warningSigns: cleanArr(parsed.warningSigns),
        glossaryTerms: Array.isArray(parsed.glossaryTerms)
          ? parsed.glossaryTerms.map((g: { term?: string; meaning?: string }) => ({
              term: cleanReadableHealthText(String(g?.term || '')),
              meaning: cleanReadableHealthText(String(g?.meaning || '')),
            }))
          : [],
        learnMoreText: cleanReadableHealthText(String(parsed.learnMoreText || '')),
        doctorQuestions: cleanArr(parsed.doctorQuestions),
        followUpSuggestions: cleanArr(parsed.followUpSuggestions),
        relatedOrgans: Array.isArray(parsed.relatedOrgans)
          ? parsed.relatedOrgans.map((o: string) => String(o).toLowerCase()).filter((o: string) => validOrgans.has(o)).slice(0, 3)
          : retrieved.flatMap((r) => r.organIds).slice(0, 2),
        citationIds: retrieved.map((r) => r.id),
        contextLinks: [],
        safetyBannerNote: cleanReadableHealthText(String(parsed.safetyBannerNote || 'Educational only — consult a doctor for medical advice.')),
      },
      retrieved,
      isOfflineSummary: false,
    };
  } catch {
    return {
      response: buildVerifiedFallback(params.question, params.lang, params.depth, retrieved),
      retrieved,
      isOfflineSummary: true,
    };
  }
}

export async function analyzeMedicine(
  query: string,
  scannedCode: string,
  lang: AppLanguage
): Promise<MedicineGuideInfo> {
  const apiKey = getSessionGeminiKey();
  const displayName = query.trim() || scannedCode.trim() || 'Medicine';

  if (apiKey) {
    try {
      const langName = lang === 'HI' ? 'Hindi (Devanagari)' : lang === 'MR' ? 'Marathi (Devanagari)' : 'English';
      const prompt = `Explain the medicine "${displayName}" (QR/barcode: "${scannedCode || 'none'}") in simple everyday ${langName} for an ordinary Indian family. NEVER prescribe dosages. Return ONLY JSON with keys: medicineName, activeIngredient, category, usesAndSymptoms (string[]), howItWorks (string), whenToTake (string[]), expectedResults (string), sideEffects (string[]), precautionsAndAvoid (string[]), warningSigns (string[]), pharmacistQuestions (string[]), relatedOrgans (string[]), safetyNote (string).`;
      const res = await fetch(
        `https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=${encodeURIComponent(apiKey)}`,
        {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify({
            contents: [{ parts: [{ text: prompt }] }],
            generationConfig: { responseMimeType: 'application/json', temperature: 0.3 },
          }),
        }
      );
      if (res.ok) {
        const data = await res.json();
        const parsed = JSON.parse(data?.candidates?.[0]?.content?.parts?.[0]?.text || '{}');
        return {
          medicineName: String(parsed.medicineName || displayName),
          activeIngredient: String(parsed.activeIngredient || ''),
          category: String(parsed.category || ''),
          scannedCode,
          usesAndSymptoms: Array.isArray(parsed.usesAndSymptoms) ? parsed.usesAndSymptoms.map(String) : [],
          howItWorks: String(parsed.howItWorks || ''),
          whenToTake: Array.isArray(parsed.whenToTake) ? parsed.whenToTake.map(String) : [],
          expectedResults: String(parsed.expectedResults || ''),
          sideEffects: Array.isArray(parsed.sideEffects) ? parsed.sideEffects.map(String) : [],
          precautionsAndAvoid: Array.isArray(parsed.precautionsAndAvoid) ? parsed.precautionsAndAvoid.map(String) : [],
          warningSigns: Array.isArray(parsed.warningSigns) ? parsed.warningSigns.map(String) : [],
          pharmacistQuestions: Array.isArray(parsed.pharmacistQuestions) ? parsed.pharmacistQuestions.map(String) : [],
          relatedOrgans: Array.isArray(parsed.relatedOrgans) ? parsed.relatedOrgans.map(String).slice(0, 2) : ['stomach', 'liver'],
          safetyNote: String(parsed.safetyNote || ''),
          isLiveAi: true,
        };
      }
    } catch {
      // Fall through cleanly to pharmacist safety card
    }
  }

  return {
    medicineName: displayName,
    activeIngredient: '',
    category: lang === 'HI' ? 'फ़ार्मासिस्ट से पुष्टि करें' : lang === 'MR' ? 'फार्मासिस्टकडून खात्री करा' : 'Confirm with Pharmacist',
    scannedCode,
    usesAndSymptoms: [
      lang === 'HI'
        ? 'लाइव दवा पहचान के लिए Settings में Gemini कुंजी जोड़ें या अपने डॉक्टर/फार्मासिस्ट से पूछें।'
        : lang === 'MR'
        ? 'लाईव्ह औषध ओळखीसाठी Settings मध्ये Gemini की जोडा किंवा डॉक्टर/फार्मासिस्टना विचारा.'
        : 'Add a Gemini key in Settings for live medicine explanation, or confirm directly with your pharmacist.',
    ],
    howItWorks:
      lang === 'HI'
        ? 'हम सुरक्षित कारणों से बिना सटीक जानकारी के किसी दवा का असर या खुराक नहीं सुझाते।'
        : lang === 'MR'
        ? 'सुरक्षिततेसाठी आम्ही खात्रीशीर माहितीशिवाय कोणत्याही औषधाचा डोस सुचवत नाही.'
        : 'For your safety, we never guess doses or effects without live verification.',
    whenToTake: [
      lang === 'HI'
        ? 'केवल डॉक्टर के पर्चे या पत्ते पर लिखे निर्देशों का पालन करें।'
        : lang === 'MR'
        ? 'फक्त डॉक्टरांच्या चिठ्ठीवरील किंवा पॅकवरील सूचना पाळा.'
        : 'Follow only the timing printed on your prescription or advised by your pharmacist.',
    ],
    expectedResults:
      lang === 'HI'
        ? 'असर हर व्यक्ति व बीमारी के अनुसार अलग होता है।'
        : lang === 'MR'
        ? 'औषधाचा परिणाम व्यक्ती व आजारानुसार बदलतो.'
        : 'Timing and relief vary by person and condition.',
    sideEffects: [],
    precautionsAndAvoid: [
      lang === 'HI'
        ? 'दवा लेने से पहले समाप्ति तिथि (Expiry date) और एलर्जी जाँचें।'
        : lang === 'MR'
        ? 'औषध घेण्यापूर्वी मुदत (Expiry date) आणि ॲलर्जी तपासा.'
        : 'Always check the expiry date and your allergies before taking any medicine.',
    ],
    warningSigns: [
      lang === 'HI'
        ? 'रैश, चेहरे पर सूजन या सांस लेने में तकलीफ़ होने पर तुरंत 112 / 108 कॉल करें।'
        : lang === 'MR'
        ? 'पुरळ, चेहऱ्यावर सूज किंवा श्वासात त्रास झाल्यास लगेच 112 / 108 कॉल करा.'
        : 'Call 112 / 108 immediately for rash, face/throat swelling, or trouble breathing.',
    ],
    pharmacistQuestions: [
      lang === 'HI'
        ? 'क्या यह दवा खाने से पहले लेनी है या बाद में?'
        : lang === 'MR'
        ? 'हे औषध जेवणाआधी घ्यायचे की नंतर?'
        : 'Should this be taken before or after food?',
      lang === 'HI'
        ? 'क्या इसके साथ कोई चीज़ नहीं खानी चाहिए?'
        : lang === 'MR'
        ? 'या औषधासोबत काय टाळावे?'
        : 'Are there any foods or medicines to avoid with it?',
    ],
    relatedOrgans: ['stomach', 'liver'],
    safetyNote:
      lang === 'HI'
        ? 'केवल जानकारी के लिए • कभी भी बिना डॉक्टर/फार्मासिस्ट से पूछे दवा शुरू या बंद न करें।'
        : lang === 'MR'
        ? 'फक्त माहितीसाठी • डॉक्टर/फार्मासिस्टला विचारल्याशिवाय औषध सुरू किंवा बंद करू नका.'
        : 'Educational only • Never start, stop, or change doses without a doctor or pharmacist.',
    isLiveAi: false,
  };
}
