import { MedicalKnowledgeEntry } from './types';

export const KNOWLEDGE_BASE: MedicalKnowledgeEntry[] = [
  {
    id: 'SRC-WHO-CVD-01',
    title: 'Heart Pumping Function & Cardiovascular Health',
    organization: 'WHO',
    organIds: ['heart'],
    categoryTags: ['Pain', 'Breathing discomfort', 'Fatigue'],
    keywords: ['heart', 'blood', 'pump', 'pulse', 'chest', 'pressure', 'cholesterol', 'bp', 'हृदय', 'दिल', 'रक्त', 'सीने', 'छाती'],
    verifiedSummary: 'The heart pumps oxygen-poor blood to the lungs and oxygen-rich blood throughout the body. Regular walking, balanced low-salt food, sleep, and blood pressure checks protect heart health.',
    referenceLabel: 'WHO — Cardiovascular Diseases',
    url: 'https://www.who.int/health-topics/cardiovascular-diseases',
    reviewedPeriod: 'Official Guidance',
  },
  {
    id: 'SRC-NHS-HEADACHE-01',
    title: 'Headaches & Common Contributing Factors',
    organization: 'NHS',
    organIds: ['brain'],
    categoryTags: ['Headache', 'Dizziness'],
    keywords: ['headache', 'head', 'migraine', 'tension', 'brain', 'सिरदर्द', 'डोकेदुखी', 'माइग्रेन'],
    verifiedSummary: 'Most everyday headaches are linked to stress, poor sleep, skipped meals, screen strain, or low water intake. Sudden severe headaches or headaches with fever, stiff neck, or confusion need urgent medical care.',
    referenceLabel: 'NHS — Headaches Patient Guide',
    url: 'https://www.nhs.uk/conditions/headaches/',
    reviewedPeriod: 'Official Guidance',
  },
  {
    id: 'SRC-MEDLINE-DEHYD-01',
    title: 'Dehydration & Fluid Balance',
    organization: 'MedlinePlus',
    organIds: ['brain', 'kidneys'],
    categoryTags: ['Headache', 'Fatigue', 'Dizziness'],
    keywords: ['dehydration', 'water', 'fluid', 'thirst', 'urine', 'पानी', 'पाणी', 'निर्जलीकरण'],
    verifiedSummary: 'Dehydration happens when your body loses more water than you drink. It can cause tiredness, headaches, dizziness, and dark urine. Sipping clean water regularly through the day helps prevent it.',
    referenceLabel: 'MedlinePlus — Dehydration',
    url: 'https://medlineplus.gov/dehydration.html',
    reviewedPeriod: 'Official Guidance',
  },
  {
    id: 'SRC-NHS-FATIGUE-01',
    title: 'Tiredness & Fatigue Awareness',
    organization: 'NHS',
    organIds: ['brain', 'heart', 'thyroid'],
    categoryTags: ['Fatigue'],
    keywords: ['fatigue', 'tired', 'tiredness', 'weakness', 'energy', 'sleep', 'थकान', 'कमजोरी', 'थकवा', 'अशक्तपणा'],
    verifiedSummary: 'Ongoing tiredness is often connected to short sleep, stress, low water, or diet gaps — and sometimes low iron or thyroid changes. Fatigue lasting weeks should be checked by a doctor.',
    referenceLabel: 'NHS — Tiredness and Fatigue',
    url: 'https://www.nhs.uk/conditions/tiredness-and-fatigue/',
    reviewedPeriod: 'Official Guidance',
  },
  {
    id: 'SRC-MEDLINE-HB-01',
    title: 'Hemoglobin & Iron in Blood',
    organization: 'MedlinePlus',
    organIds: ['heart', 'lungs'],
    categoryTags: ['Fatigue', 'Dizziness'],
    keywords: ['iron', 'hemoglobin', 'hb', 'anemia', 'anaemia', 'blood', 'cbc', 'आयरन', 'खून', 'लोह', 'हिमोग्लोबिन'],
    verifiedSummary: 'Iron helps make hemoglobin — the protein inside red blood cells that carries oxygen across the body. Dal, chana, spinach, sprouts, ragi, and lemon (vitamin C) support everyday iron intake.',
    referenceLabel: 'MedlinePlus — Hemoglobin Test',
    url: 'https://medlineplus.gov/lab-tests/hemoglobin-test/',
    reviewedPeriod: 'Official Guidance',
  },
  {
    id: 'SRC-ICMR-DIAB-01',
    title: 'Blood Glucose & HbA1c Understanding',
    organization: 'ICMR',
    organIds: ['pancreas'],
    categoryTags: ['Fatigue', 'Other symptoms'],
    keywords: ['hba1c', 'glucose', 'sugar', 'diabetes', 'insulin', 'pancreas', 'मधुमेह', 'शुगर', 'साखर'],
    verifiedSummary: 'HbA1c shows your average blood sugar level over the last 2–3 months. One reading alone never diagnoses diabetes; always review lab results with a doctor.',
    referenceLabel: 'ICMR — Diabetes Guidance',
    url: 'https://www.icmr.gov.in/',
    reviewedPeriod: 'Official Guidance',
  },
  {
    id: 'SRC-MEDLINE-LUNG-01',
    title: 'Respiratory System & Breathing',
    organization: 'MedlinePlus',
    organIds: ['lungs'],
    categoryTags: ['Breathing discomfort'],
    keywords: ['lung', 'breath', 'breathing', 'cough', 'asthma', 'सांस', 'फेफड़े', 'खांसी', 'श्वास', 'फुफ्फुस'],
    verifiedSummary: 'Lungs move oxygen into the blood and remove carbon dioxide. Sudden or severe breathing difficulty at rest is a medical emergency — call 112 or 108.',
    referenceLabel: 'MedlinePlus — Lungs and Breathing',
    url: 'https://medlineplus.gov/lungsandbreathing.html',
    reviewedPeriod: 'Official Guidance',
  },
  {
    id: 'SRC-NHS-DIGEST-01',
    title: 'Digestive Comfort & Common Causes',
    organization: 'NHS',
    organIds: ['stomach', 'intestines', 'liver'],
    categoryTags: ['Digestive discomfort', 'Pain'],
    keywords: ['stomach', 'digestion', 'acidity', 'gas', 'bloating', 'constipation', 'पेट', 'पाचन', 'गैस', 'पोट'],
    verifiedSummary: 'Everyday acidity, gas, or mild indigestion often follows irregular meal timings, oily foods, stress, or low fiber. Persistent belly pain, blood in stool, or ongoing vomiting needs a doctor check.',
    referenceLabel: 'NHS — Indigestion & Stomach Ache',
    url: 'https://www.nhs.uk/conditions/indigestion/',
    reviewedPeriod: 'Official Guidance',
  },
  {
    id: 'SRC-NIN-NUTRITION-01',
    title: 'Balanced Indian Nutrition & Calcium',
    organization: 'NIN India',
    organIds: ['stomach', 'intestines'],
    categoryTags: ['Fatigue', 'Digestive discomfort'],
    keywords: ['food', 'diet', 'calcium', 'bone', 'protein', 'ragi', 'dal', 'curd', 'milk', 'nutrition', 'कैल्शियम', 'हड्डी', 'आहार', 'पोषण', 'आहार'],
    verifiedSummary: 'Affordable daily Indian foods — dal, chana, sprouts, seasonal vegetables, local fruits, ragi, milk, curd, and optional eggs — provide strong everyday protein, iron, calcium, and fiber.',
    referenceLabel: 'ICMR-NIN — Dietary Guidelines for Indians',
    url: 'https://www.nin.res.in/',
    reviewedPeriod: 'Official Guidance',
  },
  {
    id: 'SRC-MEDLINE-KIDNEY-01',
    title: 'Kidney Filtration & Creatinine',
    organization: 'MedlinePlus',
    organIds: ['kidneys', 'bladder'],
    categoryTags: ['Pain', 'Other symptoms'],
    keywords: ['kidney', 'creatinine', 'egfr', 'urine', 'bladder', 'uti', 'किडनी', 'पेशाब', 'मूत्र'],
    verifiedSummary: 'Kidneys filter waste and extra fluid from blood into urine. Drinking clean water regularly and checking blood pressure and sugar help protect kidney health.',
    referenceLabel: 'MedlinePlus — Creatinine Test',
    url: 'https://medlineplus.gov/lab-tests/creatinine-test/',
    reviewedPeriod: 'Official Guidance',
  },
  {
    id: 'SRC-NHS-THYROID-01',
    title: 'Thyroid Gland & TSH Tests',
    organization: 'NHS',
    organIds: ['thyroid'],
    categoryTags: ['Fatigue', 'Other symptoms'],
    keywords: ['thyroid', 'tsh', 't3', 't4', 'neck', 'metabolism', 'थायराइड', 'थायरॉईड'],
    verifiedSummary: 'The thyroid controls how quickly your body uses energy. TSH blood tests help doctors check whether the thyroid is working too slowly or too quickly.',
    referenceLabel: 'NHS — Thyroid Function Tests',
    url: 'https://www.nhs.uk/conditions/thyroid-function-tests/',
    reviewedPeriod: 'Official Guidance',
  },
];

export function retrieveKnowledge(query: string, organId?: string | null, limit = 4): MedicalKnowledgeEntry[] {
  const q = query.toLowerCase();
  const scored = KNOWLEDGE_BASE.map((entry) => {
    let score = 0;
    for (const kw of entry.keywords) {
      if (q.includes(kw.toLowerCase())) score += 3;
    }
    if (organId && entry.organIds.includes(organId)) score += 2;
    return { entry, score };
  })
    .filter((item) => item.score > 0)
    .sort((a, b) => b.score - a.score)
    .slice(0, limit)
    .map((x) => x.entry);

  return scored.length > 0 ? scored : [KNOWLEDGE_BASE[3], KNOWLEDGE_BASE[2], KNOWLEDGE_BASE[8]].slice(0, limit);
}

export function findKnowledgeById(id: string): MedicalKnowledgeEntry | undefined {
  return KNOWLEDGE_BASE.find((e) => e.id === id);
}
