import { ANATOMY_BY_KEY, ANATOMY_STRUCTURES, ATTRIBUTION } from 'open-anatomy-3d';
import {
  AnatomyAssetStatus,
  AnatomyLayer,
  AppLanguage,
  BodyRegionId,
  FourDAnimationId,
  LocalizedList,
  LocalizedText,
  SymptomLog,
  t,
} from './types';
import { findOrgan, ORGANS } from './anatomyData';

export const ANATOMY_ATTRIBUTION = ATTRIBUTION;

export function getStructureColor(key: string): string {
  return ANATOMY_BY_KEY[key]?.color || '#d0d8e4';
}

export const LAYER_DEFINITIONS: Array<{
  id: Exclude<AnatomyLayer, 'organs'>;
  label: LocalizedText;
  color: string;
  desc: LocalizedText;
}> = [
  {
    id: 'skin',
    label: { en: 'Skin & Body', hi: 'त्वचा व बाहरी शरीर', mr: 'त्वचा व बाह्य शरीर' },
    color: '#E9B596',
    desc: {
      en: 'Outer protective body layer',
      hi: 'बाहरी सुरक्षा आवरण',
      mr: 'बाहेरील संरक्षक थर',
    },
  },
  {
    id: 'muscular',
    label: { en: 'Muscles', hi: 'मांसपेशियाँ', mr: 'स्नायू' },
    color: '#B5463D',
    desc: {
      en: 'Movement, posture & diaphragm',
      hi: 'गति, मुद्रा व डायाफ्राम',
      mr: 'हालचाल, मुद्रा व डायाफ्राम',
    },
  },
  {
    id: 'skeletal',
    label: { en: 'Skeleton', hi: 'कंकाल (हड्डियाँ)', mr: 'सांगाडा (हाडे)' },
    color: '#EFE6D2',
    desc: {
      en: 'Bones, spine, ribs & joints',
      hi: 'हड्डियाँ, रीढ़, पसलियाँ व जोड़',
      mr: 'हाडे, मणका, बरगड्या व सांधे',
    },
  },
  {
    id: 'nervous',
    label: { en: 'Nerves', hi: 'तंत्रिका तंत्र', mr: 'मज्जासंस्था' },
    color: '#F2C14E',
    desc: {
      en: 'Brain, spinal cord & cranial nerves',
      hi: 'मस्तिष्क, रीढ़ रज्जु व नसें',
      mr: 'मेंदू, मज्जारज्जू व मज्जातंतू',
    },
  },
  {
    id: 'circulatory',
    label: { en: 'Circulation', hi: 'रक्त परिसंचरण', mr: 'रक्ताभिसरण' },
    color: '#C0392B',
    desc: {
      en: 'Heart, arteries & veins',
      hi: 'हृदय, धमनियाँ व शिराएँ',
      mr: 'हृदय, धमन्या व शिरा',
    },
  },
  {
    id: 'respiratory',
    label: { en: 'Breathing', hi: 'श्वसन तंत्र', mr: 'श्वसनसंस्था' },
    color: '#6BB0D6',
    desc: {
      en: 'Airways, lungs & voice box',
      hi: 'श्वासनली, फेफड़े व स्वरयंत्र',
      mr: 'श्वसननलिका, फुफ्फुसे व स्वरयंत्र',
    },
  },
  {
    id: 'digestive',
    label: { en: 'Digestion', hi: 'पाचन तंत्र', mr: 'पचनसंस्था' },
    color: '#D48A5A',
    desc: {
      en: 'Stomach, liver, pancreas & gut',
      hi: 'आमाशय, लिवर, पैंक्रियास व आंतें',
      mr: 'जठर, यकृत, स्वादुपिंड व आतडी',
    },
  },
  {
    id: 'urinary',
    label: { en: 'Urinary', hi: 'मूत्र तंत्र', mr: 'उत्सर्जन संस्था' },
    color: '#5B8FB9',
    desc: {
      en: 'Kidneys, ureters & bladder',
      hi: 'गुर्दे, मूत्रवाहिनी व मूत्राशय',
      mr: 'मूत्रपिंडे, मूत्रवाहिनी व मूत्राशय',
    },
  },
  {
    id: 'reproductive',
    label: { en: 'Reproductive', hi: 'प्रजनन तंत्र', mr: 'प्रजनन संस्था' },
    color: '#B57B96',
    desc: {
      en: 'Educational pelvic anatomy',
      hi: 'शैक्षिक प्रजनन शरीर रचना',
      mr: 'शैक्षणिक प्रजनन शरीररचना',
    },
  },
];

export const REGION_DEFINITIONS: Array<{
  id: BodyRegionId;
  label: LocalizedText;
  target: [number, number, number];
  distance: number;
  defaultAngle?: 'front' | 'back';
}> = [
  {
    id: 'head',
    label: { en: 'Head & Brain', hi: 'सिर व मस्तिष्क', mr: 'डोके व मेंदू' },
    target: [0, 1.59, 0.01],
    distance: 0.56,
    defaultAngle: 'front',
  },
  {
    id: 'neck',
    label: { en: 'Neck & Throat', hi: 'गर्दन व गला', mr: 'मान व घसा' },
    target: [0, 1.44, 0.01],
    distance: 0.48,
    defaultAngle: 'front',
  },
  {
    id: 'chest',
    label: { en: 'Chest & Heart', hi: 'छाती व हृदय', mr: 'छाती व हृदय' },
    target: [0, 1.24, 0.02],
    distance: 0.80,
    defaultAngle: 'front',
  },
  {
    id: 'back',
    label: { en: 'Back & Spine', hi: 'पीठ व रीढ़', mr: 'पाठ व मणका' },
    target: [0, 1.12, -0.05],
    distance: 1.15,
    defaultAngle: 'back',
  },
  {
    id: 'abdomen',
    label: { en: 'Abdomen', hi: 'पेट (उदर)', mr: 'पोट (उदर)' },
    target: [0, 1.02, 0.02],
    distance: 0.78,
    defaultAngle: 'front',
  },
  {
    id: 'pelvis',
    label: { en: 'Pelvis', hi: 'श्रोणि / ओटीपोट', mr: 'ओटीपोट' },
    target: [0, 0.86, 0.01],
    distance: 0.76,
    defaultAngle: 'front',
  },
  {
    id: 'upper_limbs',
    label: { en: 'Arms & Hands', hi: 'हाथ व भुजाएँ', mr: 'हात व बाहू' },
    target: [0.22, 1.06, 0],
    distance: 1.12,
    defaultAngle: 'front',
  },
  {
    id: 'lower_limbs',
    label: { en: 'Legs & Feet', hi: 'पैर व पाँव', mr: 'पाय व पावले' },
    target: [0, 0.46, 0],
    distance: 1.32,
    defaultAngle: 'front',
  },
];

// Extra close-up inspection views (e.g., Foot & Ankle, Knee, Hand & Wrist)
export const DETAIL_CLOSEUPS: Array<{
  id: string;
  label: LocalizedText;
  focusKeys: string[];
  target: [number, number, number];
  distance: number;
  defaultLayers?: Array<Exclude<AnatomyLayer, 'organs'>>;
}> = [
  {
    id: 'foot_ankle',
    label: { en: 'Foot & Ankle', hi: 'पाँव व टखना', mr: 'पाऊल व घोटा' },
    focusKeys: ['foot_l', 'foot_muscles_l', 'ankle_l'],
    target: [0.09, 0.07, 0.02],
    distance: 0.42,
    defaultLayers: ['skeletal', 'muscular', 'skin'],
  },
  {
    id: 'knee_closeup',
    label: { en: 'Knee Joint', hi: 'घुटने का जोड़', mr: 'गुडघ्याचा सांधा' },
    focusKeys: ['patella_l', 'knee_l', 'quadriceps_l'],
    target: [0.09, 0.49, 0.02],
    distance: 0.52,
    defaultLayers: ['skeletal', 'muscular', 'skin'],
  },
  {
    id: 'hand_wrist',
    label: { en: 'Hand & Fingers', hi: 'हाथ व उंगलियाँ', mr: 'हात व बोटे' },
    focusKeys: ['hand_l', 'hand_muscles_l', 'wrist_l'],
    target: [0.27, 0.85, 0.02],
    distance: 0.42,
    defaultLayers: ['skeletal', 'muscular', 'skin'],
  },
  {
    id: 'brain_closeup',
    label: { en: 'Brain & Eyes', hi: 'मस्तिष्क व आँखें', mr: 'मेंदू व डोळे' },
    focusKeys: ['brain', 'cerebellum', 'eye_l', 'eye_r'],
    target: [0, 1.59, 0.02],
    distance: 0.48,
    defaultLayers: ['nervous', 'skeletal', 'skin'],
  },
];

export const FOUR_D_ANIMATIONS: Array<{
  id: FourDAnimationId;
  label: LocalizedText;
  summary: LocalizedText;
  stepExplanation: LocalizedText;
  focusRegion: BodyRegionId;
  focusKeys: string[];
  requiredLayers: Exclude<AnatomyLayer, 'organs'>[];
}> = [
  {
    id: 'heartbeat',
    label: { en: 'Heartbeat', hi: 'दिल की धड़कन', mr: 'हृदयाचे ठोके' },
    summary: {
      en: 'Lub-dub contraction pumps fresh blood out to the body and sends used blood to the lungs.',
      hi: 'लब-डब संकुचन से साफ़ रक्त शरीर में और अशुद्ध रक्त फेफड़ों में भेजा जाता है।',
      mr: 'लब-डब आकुंचनामुळे शुद्ध रक्त शरीरात व अशुद्ध रक्त फुफ्फुसांकडे जाते.',
    },
    stepExplanation: {
      en: 'Like a steady two-step pump: upper chambers squeeze gently ("lub"), then lower ventricles push blood firmly ("dub").',
      hi: 'यह एक मज़बूत दो-चरणीय पंप है: पहले ऊपरी कक्ष सिकुड़ते हैं, फिर निचले कक्ष रक्त को बाहर धकेलते हैं।',
      mr: 'हा दोन टप्प्यांचा पंप आहे: आधी वरचे कप्पे व नंतर खालचे कप्पे रक्त बाहेर ढकलतात.',
    },
    focusRegion: 'chest',
    focusKeys: ['heart', 'aorta'],
    requiredLayers: ['circulatory'],
  },
  {
    id: 'circulation',
    label: { en: 'Blood Flow', hi: 'रक्त प्रवाह', mr: 'रक्तप्रवाह' },
    summary: {
      en: 'Red pulses show oxygen-rich blood leaving via arteries; blue pulses return via veins.',
      hi: 'लाल कण धमनियों में ऑक्सीजन युक्त रक्त व नीले कण शिराओं से लौटता रक्त दिखाते हैं।',
      mr: 'लाल बिंदू ऑक्सिजनयुक्त रक्तप्रवाह व निळे बिंदू शिरांमधील परतीचा प्रवाह दाखवतात.',
    },
    stepExplanation: {
      en: 'Red blood acts like a delivery train carrying oxygen from the heart to your head, arms, and toes; blue returns to refill.',
      hi: 'लाल रक्त डिलीवरी ट्रेन की तरह ऑक्सीजन हर अंग तक ले जाता है; नीला रक्त रिफ़िल होने लौटता है।',
      mr: 'लाल रक्त प्रत्येक अवयवापर्यंत ऑक्सिजन पोहोचवते आणि निळे रक्त पुन्हा भरण्यासाठी परत येते.',
    },
    focusRegion: 'chest',
    focusKeys: ['heart', 'aorta', 'vena_cava_inferior'],
    requiredLayers: ['circulatory'],
  },
  {
    id: 'breathing',
    label: { en: 'Breathing', hi: 'श्वास क्रिया', mr: 'श्वसन क्रिया' },
    summary: {
      en: 'Lungs expand, ribs lift slightly, and the diaphragm drops downward to draw air in.',
      hi: 'सांस लेने पर फेफड़े फूलते हैं, पसलियाँ उठती हैं और डायाफ्राम नीचे आता है।',
      mr: 'श्वास घेताना फुफ्फुसे फुगतात, बरगड्या वर येतात व डायाफ्राम खाली येतो.',
    },
    stepExplanation: {
      en: 'Just like a soft sponge pulling in water when expanded, dropping your diaphragm creates space so fresh air rushes in.',
      hi: 'जैसे स्पंज फैलने पर हवा खींचता है, वैसे ही डायाफ्राम नीचे जाते ही ताज़ी हवा अंदर आती है।',
      mr: 'स्पंज जसा पसरल्यावर हवा आत घेतो, तसेच डायाफ्राम खाली जाताच हवा आत येते.',
    },
    focusRegion: 'chest',
    focusKeys: ['lung_l', 'lung_r', 'diaphragm', 'ribs_l', 'ribs_r'],
    requiredLayers: ['respiratory', 'skeletal', 'muscular'],
  },
  {
    id: 'neural',
    label: { en: 'Nerve Signals', hi: 'तंत्रिका संकेत', mr: 'मज्जा संदेश' },
    summary: {
      en: 'Golden electrical pulses travel from brain to spinal cord and outward to arms and legs.',
      hi: 'सुनहरे संकेत मस्तिष्क से रीढ़ रज्जु और फिर हाथ-पैरों तक संदेश पहुँचाते हैं।',
      mr: 'सोनेरी संदेश मेंदूतून मज्जारज्जूमार्गे हात आणि पायांपर्यंत पोहोचतात.',
    },
    stepExplanation: {
      en: 'Like ultra-fast fiber-optic cables, nerves carry touch signals up to your brain and movement commands back down.',
      hi: 'तेज़ तारों की तरह नसें स्पर्श का संदेश मस्तिष्क तक व चलने का आदेश वापस अंगों तक भेजती हैं।',
      mr: 'वेगवान केबलप्रमाणे मज्जातंतू स्पर्शाचा संदेश मेंदूकडे व हालचालीचे आदेश स्नायूंकडे नेतात.',
    },
    focusRegion: 'back',
    focusKeys: ['brain', 'spinal_cord', 'cranial_nerves'],
    requiredLayers: ['nervous', 'skeletal'],
  },
  {
    id: 'muscle',
    label: { en: 'Muscles', hi: 'मांसपेशी गति', mr: 'स्नायू आकुंचन' },
    summary: {
      en: 'Major skeletal muscles gently shorten (contract) and lengthen (relax) to move bones.',
      hi: 'हाथ, छाती और जांघ की मांसपेशियाँ सिकुड़कर व फैलकर हड्डियों को घुमाती हैं।',
      mr: 'हात, छाती व मांड्यांचे स्नायू आकुंचन व प्रसरण पावून हाडे हलवतात.',
    },
    stepExplanation: {
      en: 'Muscles only pull — never push. When one side contracts to bend a limb, its partner muscle relaxes smoothly.',
      hi: 'मांसपेशियाँ सिर्फ़ खींच सकती हैं। एक मांसपेशी सिकुड़ती है तो सामने वाली ढीली होती है।',
      mr: 'स्नायू फक्त ओढण्याचे काम करतात; एक स्नायू ताणला की दुसरा सैल होतो.',
    },
    focusRegion: 'upper_limbs',
    focusKeys: ['upper_arm_muscles_l', 'quadriceps_l'],
    requiredLayers: ['muscular', 'skeletal'],
  },
  {
    id: 'joints',
    label: { en: 'Joint Motion', hi: 'जोड़ों की गति', mr: 'सांध्यांची हालचाल' },
    summary: {
      en: 'Highlights smooth hinge and ball-socket motion arcs at shoulders, elbows, hips, knees, and ankles.',
      hi: 'कंधे, कोहनी, कूल्हे, घुटने व टखने के जोड़ों के मुड़ने की गति दर्शाता है।',
      mr: 'खांदे, कोपर, कंबर, गुडघे व घोट्यांच्या हालचालीची दिशा दर्शवते.',
    },
    stepExplanation: {
      en: 'Elbows and knees act like cushioned door hinges; shoulders and hips move in wide circles like a joystick.',
      hi: 'कोहनी व घुटना दरवाज़े के कब्ज़े की तरह और कंधा व कूल्हा जॉयस्टिक की तरह घूमते हैं।',
      mr: 'कोपर व गुडघे दरवाजाच्या बिजागऱ्यासारखे आणि खांदे व कंबर जॉयस्टिकसारखे फिरतात.',
    },
    focusRegion: 'lower_limbs',
    focusKeys: ['knee_l', 'elbow_l', 'ankle_l', 'hip_l'],
    requiredLayers: ['skeletal'],
  },
  {
    id: 'digestion',
    label: { en: 'Digestion Wave', hi: 'पाचन गति', mr: 'पचन हालचाल' },
    summary: {
      en: 'Wave-like squeezing (peristalsis) guides food through the esophagus, stomach, and intestines.',
      hi: 'लहर जैसी गति भोजन को ग्रासनली, आमाशय और आंतों में आगे बढ़ाती है।',
      mr: 'लाटेप्रमाणे हालचाल अन्न अन्ननलिका, जठर व आतड्यांमधून पुढे नेते.',
    },
    stepExplanation: {
      en: 'Like squeezing toothpaste gently from one end to the other, smooth gut muscles push food forward step by step.',
      hi: 'जैसे टूथपेस्ट ट्यूब को हल्के दबाया जाता है, वैसे ही आंतें भोजन को धीरे-धीरे आगे बढ़ाती हैं।',
      mr: 'टूथपेस्टची ट्यूब हळूच दाबल्याप्रमाणे आतड्यांचे स्नायू अन्न पुढे ढकलतात.',
    },
    focusRegion: 'abdomen',
    focusKeys: ['esophagus', 'stomach', 'small_intestine', 'colon'],
    requiredLayers: ['digestive'],
  },
  {
    id: 'blinking',
    label: { en: 'Eye Blink', hi: 'पलक झपकाना', mr: 'पापण्यांची उघडझाप' },
    summary: {
      en: 'Eyelids sweep tears over the cornea every few seconds to keep eyes clean and moist.',
      hi: 'पलकें हर कुछ सेकंड में आँख को नम व साफ़ रखने के लिए झपकती हैं।',
      mr: 'पापण्या काही सेकंदांनी डोळे ओलसर व स्वच्छ ठेवण्यासाठी उघडझाप करतात.',
    },
    stepExplanation: {
      en: 'Just like car windshield wipers clearing dust and spreading fluid, every blink refreshes your clear vision.',
      hi: 'कार के वाइपर की तरह हर पलक झपकने से धूल साफ़ होती है और नज़र स्पष्ट रहती है।',
      mr: 'कारच्या वायपरप्रमाणे प्रत्येक उघडझाप डोळ्यांवरील धूळ स्वच्छ करते.',
    },
    focusRegion: 'head',
    focusKeys: ['eye_l', 'eye_r'],
    requiredLayers: ['nervous', 'skeletal'],
  },
];

export interface StructureRecord {
  id: string;
  meshKeys: string[];
  name: LocalizedText;
  systemLayer: Exclude<AnatomyLayer, 'organs'>;
  category: 'organ' | 'muscle' | 'bone' | 'joint' | 'vessel' | 'nerve' | 'skin';
  region: BodyRegionId;
  anatomyColor: string;
  location: LocalizedText;
  basicText: LocalizedText;
  detailedText: LocalizedText;
  learningText: LocalizedText;
  howItWorks: LocalizedText;
  facts: LocalizedList;
  realLifeExample: LocalizedText;
  relatedSystems: string[];
  relatedStructureIds: string[];
  symptoms: LocalizedList;
  conditions: LocalizedList;
  precautions: LocalizedList;
  whenToSeekCare: LocalizedList;
  linkedOrganId: string;
  keywords: string[];
  assetStatus: AnatomyAssetStatus;
  assetNote?: LocalizedText;
  sexSpecific?: 'male' | 'female';
  animationHint?: FourDAnimationId;
}

function classifyMeshLayer(key: string, gltfSystem: string): Exclude<AnatomyLayer, 'organs'> {
  if (gltfSystem === 'skin') return 'skin';
  if (gltfSystem === 'skeleton' || gltfSystem === 'joints') return 'skeletal';
  if (gltfSystem === 'muscles') return 'muscular';
  if (gltfSystem === 'nerves') return 'nervous';
  if (gltfSystem === 'vessels') return 'circulatory';
  if (['brain', 'cerebellum', 'brainstem', 'pituitary', 'eye_l', 'eye_r'].includes(key)) return 'nervous';
  if (['heart', 'thymus'].includes(key)) return 'circulatory';
  if (['lung_l', 'lung_r', 'trachea', 'bronchi', 'larynx', 'pharynx'].includes(key)) return 'respiratory';
  if (['liver', 'gallbladder', 'stomach', 'pancreas', 'spleen', 'esophagus', 'small_intestine', 'colon', 'appendix', 'tongue', 'salivary_glands'].includes(key)) return 'digestive';
  if (['kidney_l', 'kidney_r', 'adrenal_l', 'adrenal_r', 'ureter_l', 'ureter_r', 'bladder'].includes(key)) return 'urinary';
  if (['reproductive', 'prostate', 'uterus', 'ovary_l', 'ovary_r', 'fallopian_tubes', 'vagina', 'breast_l', 'breast_r'].includes(key)) return 'reproductive';
  return 'digestive';
}

function classifyCategory(gltfSystem: string): StructureRecord['category'] {
  if (gltfSystem === 'skin') return 'skin';
  if (gltfSystem === 'skeleton') return 'bone';
  if (gltfSystem === 'joints') return 'joint';
  if (gltfSystem === 'muscles') return 'muscle';
  if (gltfSystem === 'nerves') return 'nerve';
  if (gltfSystem === 'vessels') return 'vessel';
  return 'organ';
}

function classifyMeshRegion(key: string): BodyRegionId {
  if (['brain', 'cerebellum', 'brainstem', 'pituitary', 'skull', 'mandible', 'teeth', 'eye_l', 'eye_r', 'tongue', 'salivary_glands', 'cranial_nerves', 'arteries_head'].includes(key)) return 'head';
  if (['spine_cervical', 'neck_muscles_l', 'neck_muscles_r', 'pharynx', 'larynx', 'trachea', 'carotid_l', 'carotid_r'].includes(key)) return 'neck';
  if (['heart', 'lung_l', 'lung_r', 'bronchi', 'ribs_l', 'ribs_r', 'sternum', 'diaphragm', 'chest_muscles_l', 'chest_muscles_r', 'intercostals_l', 'intercostals_r', 'coronary_arteries', 'pulmonary_vessels', 'aorta', 'vena_cava_superior', 'arteries_thorax', 'veins_thorax', 'esophagus', 'thymus', 'breast_l', 'breast_r'].includes(key)) return 'chest';
  if (['liver', 'gallbladder', 'stomach', 'pancreas', 'spleen', 'small_intestine', 'colon', 'appendix', 'kidney_l', 'kidney_r', 'adrenal_l', 'adrenal_r', 'abdominal_muscles', 'arteries_abdomen', 'veins_abdomen', 'vena_cava_inferior', 'ureter_l', 'ureter_r'].includes(key)) return 'abdomen';
  if (['bladder', 'pelvis', 'pelvic_floor', 'reproductive', 'prostate', 'uterus', 'ovary_l', 'ovary_r', 'fallopian_tubes', 'vagina', 'arteries_pelvis', 'veins_pelvis', 'gluteal_l', 'gluteal_r'].includes(key)) return 'pelvis';
  if (['spine_thoracic', 'spine_lumbar', 'spinal_cord', 'back_muscles_l', 'back_muscles_r', 'trapezius_l', 'trapezius_r'].includes(key)) return 'back';
  if (/(shoulder|clavicle|scapula|deltoid|rotator|humerus|upper_arm|elbow|forearm|wrist|hand|arm_)/.test(key)) return 'upper_limbs';
  return 'lower_limbs';
}

function mapLinkedOrganId(key: string, region: BodyRegionId, layer: Exclude<AnatomyLayer, 'organs'>): string {
  if (key.includes('brain') || key.includes('eye') || key === 'skull' || key === 'pituitary' || key === 'cranial_nerves') return 'brain';
  if (key.includes('thyroid') || key === 'larynx' || key === 'pharynx' || key === 'trachea' || key.includes('carotid')) return 'thyroid';
  if (key.includes('heart') || key.includes('aorta') || key.includes('coronary') || key.includes('vena_cava') || key.includes('arter') || key.includes('vein')) return 'heart';
  if (key.includes('lung') || key.includes('bronch') || key.includes('rib') || key === 'sternum' || key === 'diaphragm') return 'lungs';
  if (key.includes('liver') || key.includes('gallbladder')) return 'liver';
  if (key.includes('stomach') || key === 'esophagus') return 'stomach';
  if (key.includes('pancreas') || key === 'spleen') return 'pancreas';
  if (key.includes('kidney') || key.includes('adrenal') || key.includes('ureter')) return 'kidneys';
  if (key.includes('intestine') || key === 'colon' || key === 'appendix') return 'intestines';
  if (key.includes('bladder') || key.includes('pelv') || layer === 'reproductive') return 'bladder';
  if (region === 'head') return 'brain';
  if (region === 'neck') return 'thyroid';
  if (region === 'chest') return 'heart';
  if (region === 'abdomen') return 'stomach';
  if (region === 'pelvis') return 'bladder';
  return 'heart';
}

const NAME_DICT: Record<string, LocalizedText> = {
  brain: { en: 'Brain (Cerebrum)', hi: 'मस्तिष्क (सेरेब्रम)', mr: 'मेंदू (सेरेब्रम)' },
  cerebellum: { en: 'Cerebellum', hi: 'सेरेबेलम (अनुमस्तिष्क)', mr: 'सेरेबेलम (लहान मेंदू)' },
  brainstem: { en: 'Brainstem', hi: 'ब्रेनस्टेम', mr: 'ब्रेनस्टेम' },
  pituitary: { en: 'Pituitary Gland', hi: 'पिट्यूटरी ग्रंथि', mr: 'पिट्यूटरी ग्रंथी' },
  skull: { en: 'Skull (Cranium)', hi: 'खोपड़ी (कपाल)', mr: 'कवटी' },
  mandible: { en: 'Jaw (Mandible)', hi: 'जबड़ा (मैंडिबल)', mr: 'जबडा' },
  teeth: { en: 'Teeth & Gums', hi: 'दाँत व मसूड़े', mr: 'दात व हिरड्या' },
  tongue: { en: 'Tongue', hi: 'जीभ', mr: 'जीभ' },
  salivary_glands: { en: 'Salivary Glands', hi: 'लार ग्रंथियाँ', mr: 'लाळ ग्रंथी' },
  eye_l: { en: 'Left Eye', hi: 'बाईं आँख', mr: 'डावा डोळा' },
  eye_r: { en: 'Right Eye', hi: 'दाईं आँख', mr: 'उजवा डोळा' },
  pharynx: { en: 'Throat (Pharynx)', hi: 'गला (ग्रसनी)', mr: 'घसा' },
  larynx: { en: 'Voice Box (Larynx)', hi: 'स्वरयंत्र', mr: 'स्वरयंत्र' },
  trachea: { en: 'Windpipe (Trachea)', hi: 'श्वासनली', mr: 'श्वासनलिका' },
  bronchi: { en: 'Bronchi (Airways)', hi: 'श्वसनिकाएँ', mr: 'श्वसनिका' },
  esophagus: { en: 'Food Pipe (Esophagus)', hi: 'ग्रासनली', mr: 'अन्ननलिका' },
  spine_cervical: { en: 'Cervical Spine (Neck)', hi: 'गर्दन की रीढ़', mr: 'मानेचा मणका' },
  spine_thoracic: { en: 'Thoracic Spine (Upper Back)', hi: 'ऊपरी पीठ की रीढ़', mr: 'वरच्या पाठीचा मणका' },
  spine_lumbar: { en: 'Lumbar Spine (Lower Back)', hi: 'निचली पीठ की रीढ़', mr: 'कंबरेचा मणका' },
  spinal_cord: { en: 'Spinal Cord', hi: 'रीढ़ रज्जु (स्पाइनल कॉर्ड)', mr: 'मज्जारज्जू' },
  cranial_nerves: { en: 'Cranial & Eye Nerves', hi: 'कपाल व आँख की नसें', mr: 'कपाल व डोळ्यांच्या नसा' },
  heart: { en: 'Heart', hi: 'हृदय (दिल)', mr: 'हृदय' },
  aorta: { en: 'Aorta', hi: 'महाधमनी (एओर्टा)', mr: 'महाधमनी' },
  coronary_arteries: { en: 'Coronary Arteries', hi: 'हृदय धमनियाँ', mr: 'हृदय धमन्या' },
  lung_l: { en: 'Left Lung', hi: 'बायाँ फेफड़ा', mr: 'डावे फुफ्फुस' },
  lung_r: { en: 'Right Lung', hi: 'दायाँ फेफड़ा', mr: 'उजवे फुफ्फुस' },
  ribs_l: { en: 'Ribs (Left)', hi: 'पसलियाँ (बाईं)', mr: 'बरगड्या (डाव्या)' },
  ribs_r: { en: 'Ribs (Right)', hi: 'पसलियाँ (दाईं)', mr: 'बरगड्या (उजव्या)' },
  sternum: { en: 'Breastbone (Sternum)', hi: 'उरोस्थि (स्टर्नम)', mr: 'उरोस्थी' },
  diaphragm: { en: 'Diaphragm', hi: 'डायाफ्राम', mr: 'डायाफ्राम' },
  liver: { en: 'Liver', hi: 'यकृत (लिवर)', mr: 'यकृत' },
  gallbladder: { en: 'Gallbladder', hi: 'पित्ताशय', mr: 'पित्ताशय' },
  stomach: { en: 'Stomach', hi: 'आमाशय (पेट)', mr: 'जठर' },
  pancreas: { en: 'Pancreas', hi: 'अग्न्याशय (पैंक्रियास)', mr: 'स्वादुपिंड' },
  spleen: { en: 'Spleen', hi: 'प्लीहा (तिल्ली)', mr: 'प्लीहा' },
  kidney_l: { en: 'Left Kidney', hi: 'बायाँ गुर्दा (किडनी)', mr: 'डावे मूत्रपिंड' },
  kidney_r: { en: 'Right Kidney', hi: 'दायाँ गुर्दा (किडनी)', mr: 'उजवे मूत्रपिंड' },
  small_intestine: { en: 'Small Intestine', hi: 'छोटी आंत', mr: 'लहान आतडे' },
  colon: { en: 'Large Intestine (Colon)', hi: 'बड़ी आंत (कोलन)', mr: 'मोठे आतडे' },
  appendix: { en: 'Appendix', hi: 'अपेंडिक्स', mr: 'अॅपेंडिक्स' },
  bladder: { en: 'Urinary Bladder', hi: 'मूत्राशय', mr: 'मूत्राशय' },
  pelvis: { en: 'Pelvis & Sacrum', hi: 'श्रोणि व त्रिकास्थि', mr: 'ओटीपोटाची हाडे' },
  pelvic_floor: { en: 'Pelvic Floor Muscles', hi: 'पेल्विक फ्लोर मांसपेशियाँ', mr: 'ओटीपोट स्नायू' },
  skin: { en: 'Skin (External Body)', hi: 'त्वचा (बाहरी शरीर)', mr: 'त्वचा' },
  foot_l: { en: 'Foot Bones (Left)', hi: 'पाँव की हड्डियाँ (बायाँ)', mr: 'पावलाची हाडे (डावे)' },
  foot_r: { en: 'Foot Bones (Right)', hi: 'पाँव की हड्डियाँ (दायाँ)', mr: 'पावलाची हाडे (उजवे)' },
  foot_muscles_l: { en: 'Foot Muscles (Left)', hi: 'पाँव की मांसपेशियाँ (बायाँ)', mr: 'पावलाचे स्नायू (डावे)' },
  foot_muscles_r: { en: 'Foot Muscles (Right)', hi: 'पाँव की मांसपेशियाँ (दायाँ)', mr: 'पावलाचे स्नायू (उजवे)' },
  hand_l: { en: 'Hand Bones (Left)', hi: 'हाथ की हड्डियाँ (बायाँ)', mr: 'हाताची हाडे (डावे)' },
  hand_r: { en: 'Hand Bones (Right)', hi: 'हाथ की हड्डियाँ (दायाँ)', mr: 'हाताची हाडे (उजवे)' },
  hand_muscles_l: { en: 'Hand Muscles (Left)', hi: 'हाथ की मांसपेशियाँ (बायाँ)', mr: 'हाताचे स्नायू (डावे)' },
  hand_muscles_r: { en: 'Hand Muscles (Right)', hi: 'हाथ की मांसपेशियाँ (दायाँ)', mr: 'हाताचे स्नायू (उजवे)' },
  patella_l: { en: 'Kneecap (Patella L)', hi: 'घुटने की कटोरी (बाईं)', mr: 'गुडघ्याची वाटी (डावी)' },
  patella_r: { en: 'Kneecap (Patella R)', hi: 'घुटने की कटोरी (दाईं)', mr: 'गुडघ्याची वाटी (उजवी)' },
  calf_l: { en: 'Calf Muscles (L)', hi: 'पिंडली मांसपेशियाँ (बाईं)', mr: 'पोटरीचे स्नायू (डावे)' },
  calf_r: { en: 'Calf Muscles (R)', hi: 'पिंडली मांसपेशियाँ (दाईं)', mr: 'पोटरीचे स्नायू (उजवे)' },
  shin_muscles_l: { en: 'Shin Muscles (L)', hi: 'पिंडली सामने की पेशियाँ (बाईं)', mr: 'नडगीचे स्नायू (डावे)' },
  shin_muscles_r: { en: 'Shin Muscles (R)', hi: 'पिंडली सामने की पेशियाँ (दाईं)', mr: 'नडगीचे स्नायू (उजवे)' },
  lower_leg_l: { en: 'Shin Bones (Tibia & Fibula L)', hi: 'टांग की हड्डियाँ (बाईं)', mr: 'पायाची हाडे (डावी)' },
  lower_leg_r: { en: 'Shin Bones (Tibia & Fibula R)', hi: 'टांग की हड्डियाँ (दाईं)', mr: 'पायाची हाडे (उजवी)' },
  quadriceps_l: { en: 'Quadriceps (Front Thigh L)', hi: 'जांघ की आगे की पेशी (बाईं)', mr: 'मांडीचे पुढील स्नायू (डावे)' },
  quadriceps_r: { en: 'Quadriceps (Front Thigh R)', hi: 'जांघ की आगे की पेशी (दाईं)', mr: 'मांडीचे पुढील स्नायू (उजवे)' },
  hamstrings_l: { en: 'Hamstrings (Back Thigh L)', hi: 'जांघ की पीछे की पेशी (बाईं)', mr: 'मांडीचे मागील स्नायू (डावे)' },
  hamstrings_r: { en: 'Hamstrings (Back Thigh R)', hi: 'जांघ की पीछे की पेशी (दाईं)', mr: 'मांडीचे मागील स्नायू (उजवे)' },
  femur_l: { en: 'Thigh Bone (Femur L)', hi: 'जांघ की हड्डी (बाईं)', mr: 'मांडीचे हाड (डावे)' },
  femur_r: { en: 'Thigh Bone (Femur R)', hi: 'जांघ की हड्डी (दाईं)', mr: 'मांडीचे हाड (उजवे)' },
  forearm_l: { en: 'Forearm Bones (Radius & Ulna L)', hi: 'अग्रबाहु हड्डियाँ (बाईं)', mr: 'हाताची खालची हाडे (डावी)' },
  forearm_r: { en: 'Forearm Bones (Radius & Ulna R)', hi: 'अग्रबाहु हड्डियाँ (दाईं)', mr: 'हाताची खालची हाडे (उजवी)' },
  upper_arm_muscles_l: { en: 'Upper Arm (Biceps & Triceps L)', hi: 'ऊपरी बांह की पेशियाँ (बाईं)', mr: 'बाहूचे स्नायू (डावे)' },
  upper_arm_muscles_r: { en: 'Upper Arm (Biceps & Triceps R)', hi: 'ऊपरी बांह की पेशियाँ (दाईं)', mr: 'बाहूचे स्नायू (उजवे)' },
  knee_l: { en: 'Knee Joint (L)', hi: 'घुटने का जोड़ (बायाँ)', mr: 'गुडघ्याचा सांधा (डावा)' },
  knee_r: { en: 'Knee Joint (R)', hi: 'घुटने का जोड़ (दायाँ)', mr: 'गुडघ्याचा सांधा (उजवा)' },
  ankle_l: { en: 'Ankle Joint (L)', hi: 'टखने का जोड़ (बायाँ)', mr: 'घोट्याचा सांधा (डावा)' },
  ankle_r: { en: 'Ankle Joint (R)', hi: 'टखने का जोड़ (दायाँ)', mr: 'घोट्याचा सांधा (उजवा)' },
  wrist_l: { en: 'Wrist Joint (L)', hi: 'कलाई का जोड़ (बायाँ)', mr: 'मनगटाचा सांधा (डावा)' },
  wrist_r: { en: 'Wrist Joint (R)', hi: 'कलाई का जोड़ (दायाँ)', mr: 'मनगटाचा सांधा (उजवा)' },
  elbow_l: { en: 'Elbow Joint (L)', hi: 'कोहनी का जोड़ (बायाँ)', mr: 'कोपराचा सांधा (डावा)' },
  elbow_r: { en: 'Elbow Joint (R)', hi: 'कोहनी का जोड़ (दायाँ)', mr: 'कोपराचा सांधा (उजवा)' },
  shoulder_l: { en: 'Shoulder Joint (L)', hi: 'कंधे का जोड़ (बायाँ)', mr: 'खांद्याचा सांधा (डावा)' },
  shoulder_r: { en: 'Shoulder Joint (R)', hi: 'कंधे का जोड़ (दायाँ)', mr: 'खांद्याचा सांधा (उजवा)' },
  hip_l: { en: 'Hip Joint (L)', hi: 'कूल्हे का जोड़ (बायाँ)', mr: 'कंबरेचा सांधा (डावा)' },
  hip_r: { en: 'Hip Joint (R)', hi: 'कूल्हे का जोड़ (दायाँ)', mr: 'कंबरेचा सांधा (उजवा)' },
  uterus: { en: 'Uterus', hi: 'गर्भाशय', mr: 'गर्भाशय' },
  ovary_l: { en: 'Left Ovary', hi: 'बायाँ अंडाशय', mr: 'डावे बीजांडकोश' },
  ovary_r: { en: 'Right Ovary', hi: 'दायाँ अंडाशय', mr: 'उजवे बीजांडकोश' },
  reproductive: { en: 'Male Reproductive Organs', hi: 'पुरुष प्रजनन अंग', mr: 'पुरुष प्रजनन अवयव' },
  prostate: { en: 'Prostate', hi: 'प्रोस्टेट ग्रंथि', mr: 'प्रोस्टेट ग्रंथी' },
  back_muscles_l: { en: 'Back Muscles (L)', hi: 'पीठ की मांसपेशियाँ (बाईं)', mr: 'पाठीचे स्नायू (डावे)' },
  back_muscles_r: { en: 'Back Muscles (R)', hi: 'पीठ की मांसपेशियाँ (दाईं)', mr: 'पाठीचे स्नायू (उजवे)' },
  scapula_l: { en: 'Shoulder Blade (L)', hi: 'कंधे की हड्डी (बाईं)', mr: 'खांद्याचे हाड (डावे)' },
  scapula_r: { en: 'Shoulder Blade (R)', hi: 'कंधे की हड्डी (दाईं)', mr: 'खांद्याचे हाड (उजवे)' },
  gluteal_l: { en: 'Gluteal Muscles (L)', hi: 'कूल्हे की मांसपेशी (बाईं)', mr: 'नितंबाचे स्नायू (डावे)' },
  gluteal_r: { en: 'Gluteal Muscles (R)', hi: 'कूल्हे की मांसपेशी (दाईं)', mr: 'नितंबाचे स्नायू (उजवे)' },
};

function defaultRealLifeExample(key: string, cat: StructureRecord['category']): LocalizedText {
  if (key === 'heart') {
    return {
      en: 'Like a tireless water pump working day and night to send oxygen-rich blood to every room in your house.',
      hi: 'एक ऐसे मज़बूत वॉटर पंप की तरह जो दिन-रात शरीर के हर हिस्से तक ताज़ा रक्त पहुँचाता है।',
      mr: 'एका अखंड चालणाऱ्या पाण्याच्या पंपासारखे जे दिवसरात्र संपूर्ण शरीरात रक्त पोहोचवते.',
    };
  }
  if (key.startsWith('lung')) {
    return {
      en: 'Like soft pink sponges that gently fill with fresh air and release stale air every few seconds.',
      hi: 'मुलायम स्पंज की तरह जो हर सांस में ताज़ी हवा भरकर पुरानी हवा बाहर छोड़ते हैं।',
      mr: 'मऊ स्पंजप्रमाणे जे प्रत्येक श्वासात शुद्ध हवा घेतात व वापरलेली हवा सोडतात.',
    };
  }
  if (key === 'brain' || key === 'cerebellum' || key === 'brainstem') {
    return {
      en: 'Like your body’s smart control room sending instructions faster than a high-speed internet cable.',
      hi: 'शरीर के मुख्य कंट्रोल रूम की तरह जो पलक झपकते ही हर अंग को आदेश भेजता है।',
      mr: 'शरीराच्या मुख्य नियंत्रण कक्षासारखे जे क्षणात सर्व अवयवांना संदेश पाठवते.',
    };
  }
  if (key === 'stomach' || key === 'small_intestine' || key === 'colon') {
    return {
      en: 'Like a gentle kitchen mixer and sponge line that breaks food down and absorbs useful nutrients.',
      hi: 'एक रसोई मिक्सर की तरह जो भोजन को तोड़कर उसमें से जरूरी पोषण निकालता है।',
      mr: 'स्वयंपाकघरातील मिक्सरप्रमाणे जे अन्नाचे पचन करून पोषक तत्वे शोषून घेते.',
    };
  }
  if (key.startsWith('kidney')) {
    return {
      en: 'Like a fine water purifier keeping useful minerals inside while clearing out extra waste and salt.',
      hi: 'वॉटर प्यूरीफायर की तरह जो काम के तत्व रोककर अतिरिक्त कचरा व नमक बाहर निकालते हैं।',
      mr: 'पाण्याच्या गाळणीप्रमाणे जे उपयोगी घटक ठेवून टाकाऊ पदार्थ बाहेर काढते.',
    };
  }
  if (key.startsWith('foot') || key.startsWith('ankle')) {
    return {
      en: 'Like shock-absorbing running springs balancing your full body weight on every single step.',
      hi: 'शॉक-अब्ज़ॉर्बर स्प्रिंग की तरह जो हर कदम पर पूरे शरीर का भार संभालते हैं।',
      mr: 'धक्का शोषून घेणाऱ्या स्प्रिंगप्रमाणे जे प्रत्येक पावलावर शरीराचे वजन सांभाळतात.',
    };
  }
  if (cat === 'joint') {
    return {
      en: 'Like well-oiled door hinges or a smooth camera ball-mount letting bones glide without scraping.',
      hi: 'अच्छे तेल लगे दरवाज़े के कब्ज़े की तरह जो हड्डियों को बिना रगड़े घूमने देते हैं।',
      mr: 'दरवाजाच्या गुळगुळीत बिजागऱ्यासारखे जे हाडांना न घासता हालचाल करू देतात.',
    };
  }
  if (cat === 'bone') {
    return {
      en: 'Like strong steel-and-bamboo scaffolding inside a building that supports weight and shields soft organs.',
      hi: 'इमारत के मज़बूत ढाँचे की तरह जो शरीर को खड़ा रखता है और अंदरूनी अंगों की रक्षा करता है।',
      mr: 'इमारतीच्या मजबूत सांगाड्यासारखे जे शरीराला आधार देऊन अवयवांचे रक्षण करते.',
    };
  }
  if (cat === 'muscle') {
    return {
      en: 'Like elastic rubber bands pulling gently on bones whenever you walk, lift, smile, or breathe.',
      hi: 'लचीली रबर बैंड की तरह जो हड्डियों को खींचकर चलने, उठाने और सांस लेने में मदद करती हैं।',
      mr: 'लवचिक रबर बँडप्रमाणे जे हाडे ओढून चालण्यास, उचलण्यास व श्वास घेण्यास मदत करतात.',
    };
  }
  if (cat === 'vessel') {
    return {
      en: 'Like two-way highway lanes delivering oxygen and nutrients outward and bringing used blood back.',
      hi: 'दो-तरफ़ा सड़क मार्ग की तरह जो हर कोशिका तक भोजन व ऑक्सीजन पहुँचाते और वापस लाते हैं।',
      mr: 'दुहेरी महामार्गाप्रमाणे जे ऑक्सिजन व पोषण सर्व पेशींपर्यंत नेतात आणि परत आणतात.',
    };
  }
  if (cat === 'nerve') {
    return {
      en: 'Like super-fast electrical wires flashing messages between your senses, brain, and muscles.',
      hi: 'तेज़ बिजली के तारों की तरह जो मस्तिष्क और पूरे शरीर के बीच संदेश भेजते हैं।',
      mr: 'वेगवान विजेच्या तारांप्रमाणे ज्या मेंदू व शरीरादरम्यान तात्काळ संदेश पोहोचवतात.',
    };
  }
  return {
    en: 'Works quietly alongside nearby organs every minute to keep your daily energy and balance steady.',
    hi: 'आसपास के अंगों के साथ मिलकर आपकी रोज़ की ऊर्जा और संतुलन बनाए रखता है।',
    mr: 'जवळच्या अवयवांसोबत मिळून तुमची दैनंदिन ऊर्जा व संतुलन राखण्यास मदत करते.',
  };
}

function defaultFacts(key: string, cat: StructureRecord['category']): LocalizedList {
  if (key === 'heart') {
    return {
      en: ['Beats roughly 100,000 times every single day', 'Has four chambers working in strict rhythm'],
      hi: ['दिन में लगभग 1,00,000 बार धड़कता है', 'इसमें चार कक्ष एक निश्चित लय में काम करते हैं'],
      mr: ['दररोज सुमारे 1,00,000 वेळा धडकते', 'यात चार कप्पे अचूक लयीत काम करतात'],
    };
  }
  if (key.startsWith('foot')) {
    return {
      en: ['Each foot holds 26 bones, 33 joints, and over 100 muscles/tendons', 'Arches absorb up to 3x body weight while running'],
      hi: ['हर पाँव में 26 हड्डियाँ और 33 जोड़ होते हैं', 'दौड़ते समय पाँव का मेहराब भारी झटका सोखता है'],
      mr: ['प्रत्येक पावलात 26 हाडे व 33 सांधे असतात', 'धावताना पावलाची कमान शरीराचा भार शोषते'],
    };
  }
  if (key.startsWith('hand')) {
    return {
      en: ['Each hand contains 27 bones enabling fine writing and grip', 'Most finger-bending muscles actually sit in the forearm'],
      hi: ['हर हाथ में 27 हड्डियाँ होती हैं', 'उंगलियाँ मोड़ने वाली ज़्यादातर मांसपेशियाँ अग्रबाहु में होती हैं'],
      mr: ['प्रत्येक हातात 27 हाडे असतात', 'बोटे वाकवणारे बहुतेक स्नायू कोपराखाली असतात'],
    };
  }
  if (cat === 'bone') {
    return {
      en: ['Living tissue that constantly rebuilds and stores calcium', 'An adult skeleton contains 206 separate bones'],
      hi: ['हड्डियाँ जीवित ऊतक हैं और कैल्शियम सहेजती हैं', 'वयस्क शरीर में 206 हड्डियाँ होती हैं'],
      mr: ['हाडे जिवंत ऊती असून कॅल्शियम साठवतात', 'प्रौढ शरीरात 206 हाडे असतात'],
    };
  }
  if (cat === 'muscle') {
    return {
      en: ['Over 600 skeletal muscles make up ~40% of healthy body weight', 'Muscles repair and grow stronger during good sleep'],
      hi: ['शरीर में 600 से अधिक मांसपेशियाँ होती हैं', 'अच्छी नींद में मांसपेशियाँ मज़बूत बनती हैं'],
      mr: ['शरीरात 600 पेक्षा जास्त स्नायू असतात', 'चांगल्या झोपेत स्नायू पुन्हा मजबूत होतात'],
    };
  }
  return {
    en: ['Protected and supported by surrounding bones, muscles, and blood flow', 'Steady water, sleep, and gentle movement support daily health'],
    hi: ['आसपास की हड्डियाँ और रक्त प्रवाह इसे सुरक्षा देते हैं', 'पानी, नींद और हल्की कसरत इसे स्वस्थ रखती है'],
    mr: ['जवळची हाडे व रक्तपुरवठा याचे रक्षण करतात', 'पाणी, झोप व हलका व्यायाम आरोग्यास पूरक ठरतो'],
  };
}

function getRelatedIds(key: string): string[] {
  if (key === 'heart') return ['aorta', 'coronary_arteries', 'lung_l', 'lung_r'];
  if (key === 'lung_l' || key === 'lung_r') return ['trachea', 'bronchi', 'diaphragm', 'heart'];
  if (key === 'brain') return ['cerebellum', 'brainstem', 'spinal_cord', 'skull'];
  if (key === 'stomach') return ['esophagus', 'liver', 'pancreas', 'small_intestine'];
  if (key === 'liver') return ['gallbladder', 'stomach', 'pancreas'];
  if (key === 'kidney_l' || key === 'kidney_r') return ['bladder', 'ureter_l', 'adrenal_l'];
  if (key.startsWith('foot')) return ['ankle_l', 'heel_bone', 'foot_arches', 'calf_l', 'toe_bones'];
  if (key.startsWith('patella') || key.startsWith('knee')) return ['femur_l', 'lower_leg_l', 'quadriceps_l', 'hamstrings_l', 'knee_tendons'];
  if (key.startsWith('hand')) return ['wrist_l', 'forearm_l', 'finger_bones', 'hand_muscles_l'];
  if (key.includes('spine') || key === 'spinal_cord') return ['spine_cervical', 'spine_thoracic', 'spine_lumbar', 'back_muscles_l'];
  return [];
}

function buildStructureFromMesh(s: (typeof ANATOMY_STRUCTURES)[number]): StructureRecord {
  const layer = classifyMeshLayer(s.key, s.system);
  const category = classifyCategory(s.system);
  const region = classifyMeshRegion(s.key);
  const linkedOrganId = mapLinkedOrganId(s.key, region, layer);
  const baseOrgan = findOrgan(linkedOrganId);
  const isJoint = s.system === 'joints';
  const name = NAME_DICT[s.key] || { en: s.label, hi: s.label, mr: s.label };
  const layerMeta = LAYER_DEFINITIONS.find((l) => l.id === layer)!;
  const regionMeta = REGION_DEFINITIONS.find((r) => r.id === region)!;

  let basicText: LocalizedText = {
    en: `${s.label} belongs to the ${layerMeta.label.en.toLowerCase()} system in your ${regionMeta.label.en.toLowerCase()}. ${baseOrgan.everydayFunction.en}`,
    hi: `${name.hi}, ${regionMeta.label.hi} क्षेत्र में ${layerMeta.label.hi} का हिस्सा है। ${baseOrgan.everydayFunction.hi}`,
    mr: `${name.mr}, ${regionMeta.label.mr} भागात ${layerMeta.label.mr} चा भाग आहे. ${baseOrgan.everydayFunction.mr}`,
  };
  let detailedText: LocalizedText = {
    en: `${baseOrgan.howItWorks.en} Coordinates closely with adjacent ${regionMeta.label.en.toLowerCase()} structures.`,
    hi: `${baseOrgan.howItWorks.hi} यह ${regionMeta.label.hi} के आसपास के अंगों के साथ मिलकर काम करता है।`,
    mr: `${baseOrgan.howItWorks.mr} हे ${regionMeta.label.mr} च्या इतर अवयवांसोबत समन्वयाने काम करते.`,
  };
  const learningText: LocalizedText = {
    en: `${baseOrgan.studentFunction.en} • Mesh: ${s.key} • System: ${layerMeta.label.en} • Region: ${regionMeta.label.en}.`,
    hi: `${baseOrgan.studentFunction.hi} • प्रणाली: ${layerMeta.label.hi} • क्षेत्र: ${regionMeta.label.hi}.`,
    mr: `${baseOrgan.studentFunction.mr} • संस्था: ${layerMeta.label.mr} • भाग: ${regionMeta.label.mr}.`,
  };

  let animationHint: FourDAnimationId | undefined;
  if (['heart', 'aorta', 'coronary_arteries'].includes(s.key)) animationHint = 'heartbeat';
  else if (['lung_l', 'lung_r', 'diaphragm', 'ribs_l', 'ribs_r', 'trachea', 'bronchi'].includes(s.key)) animationHint = 'breathing';
  else if (s.system === 'vessels') animationHint = 'circulation';
  else if (s.system === 'nerves' || s.key === 'brain' || s.key === 'brainstem') animationHint = 'neural';
  else if (s.system === 'muscles') animationHint = 'muscle';
  else if (isJoint) animationHint = 'joints';
  else if (['esophagus', 'stomach', 'small_intestine', 'colon'].includes(s.key)) animationHint = 'digestion';
  else if (['eye_l', 'eye_r'].includes(s.key)) animationHint = 'blinking';

  // Specific plain-language descriptions
  if (s.key === 'heart') {
    basicText = {
      en: 'The heart is a muscular pump. It continuously pushes blood around your body to deliver oxygen and nutrients.',
      hi: 'हृदय एक मज़बूत पंप है। यह लगातार शरीर में ऑक्सीजन व पोषक तत्व पहुँचाने के लिए रक्त भेजता है।',
      mr: 'हृदय हा स्नायूंचा पंप आहे. तो संपूर्ण शरीरात ऑक्सिजन आणि पोषण पोहोचवण्यासाठी रक्त पाठवतो.',
    };
  } else if (s.key === 'foot_l' || s.key === 'foot_r') {
    basicText = {
      en: 'The foot framework supports your full body weight, absorbs shock while walking, and keeps balance.',
      hi: 'पाँव की हड्डियाँ पूरे शरीर का भार संभालती हैं और चलने में संतुलन रखती हैं।',
      mr: 'पावलाची हाडे संपूर्ण शरीराचे वजन सांभाळतात आणि चालताना संतुलन राखतात.',
    };
  } else if (s.key === 'patella_l' || s.key === 'patella_r') {
    basicText = {
      en: 'The kneecap shields the front of the knee joint and helps thigh muscles straighten your leg easily.',
      hi: 'घुटने की कटोरी जोड़ की रक्षा करती है और पैर सीधा करने में मदद करती है।',
      mr: 'गुडघ्याची वाटी सांध्याचे रक्षण करते आणि पाय सरळ करण्यास मदत करते.',
    };
  } else if (s.key === 'spinal_cord') {
    basicText = {
      en: 'Your body’s main message highway running inside the spine between the brain, organs, arms, and legs.',
      hi: 'मस्तिष्क, अंगों और हाथ-पैरों के बीच संदेश ले जाने वाली मुख्य नस।',
      mr: 'मेंदू, अवयव आणि हात-पायांमधील संदेश वाहून नेणारा मुख्य मज्जारज्जू.',
    };
  } else if (isJoint) {
    basicText = {
      en: `${name.en} links adjoining bones for smooth bending, lifting, and weight-bearing movement.`,
      hi: `${name.hi} हड्डियों को जोड़कर सहज मुड़ने और गति में मदद करता है।`,
      mr: `${name.mr} हाडे जोडून सहज वाकण्यास व हालचालीस मदत करतो.`,
    };
  }

  return {
    id: s.key,
    meshKeys: [s.key],
    name,
    systemLayer: layer,
    category,
    region,
    anatomyColor: s.color || '#d0d8e4',
    location: {
      en: `${regionMeta.label.en} • ${layerMeta.label.en}`,
      hi: `${regionMeta.label.hi} • ${layerMeta.label.hi}`,
      mr: `${regionMeta.label.mr} • ${layerMeta.label.mr}`,
    },
    basicText,
    detailedText,
    learningText,
    howItWorks: baseOrgan.howItWorks,
    facts: defaultFacts(s.key, category),
    realLifeExample: defaultRealLifeExample(s.key, category),
    relatedSystems: baseOrgan.relatedSystems,
    relatedStructureIds: getRelatedIds(s.key),
    symptoms: baseOrgan.guidance.quickSymptoms,
    conditions: baseOrgan.guidance.conditions,
    precautions: baseOrgan.guidance.precautions,
    whenToSeekCare: baseOrgan.guidance.warningSigns,
    linkedOrganId,
    keywords: [
      s.key.replace(/_/g, ' '),
      s.label.toLowerCase(),
      name.en.toLowerCase(),
      name.hi,
      name.mr,
      layer,
      category,
      region.replace(/_/g, ' '),
      layerMeta.label.en.toLowerCase(),
      regionMeta.label.en.toLowerCase(),
    ],
    assetStatus: isJoint ? 'glb_joint' : 'glb_mesh',
    sexSpecific: ['uterus', 'ovary_l', 'ovary_r', 'fallopian_tubes', 'vagina', 'breast_l', 'breast_r'].includes(s.key)
      ? 'female'
      : ['reproductive', 'prostate'].includes(s.key)
      ? 'male'
      : undefined,
    animationHint,
  };
}

// Transparent region-mapped educational entries for smaller requested parts merged in GLB v0.1.0
const REGION_MAPPED_EXTRAS: StructureRecord[] = [
  {
    id: 'thyroid',
    meshKeys: ['trachea', 'larynx'],
    name: { en: 'Thyroid Gland', hi: 'थायराइड ग्रंथि', mr: 'थायरॉईड ग्रंथी' },
    systemLayer: 'respiratory',
    category: 'organ',
    region: 'neck',
    anatomyColor: '#d98c8c',
    location: { en: 'Front base of neck around windpipe', hi: 'गर्दन के आगे निचले हिस्से में', mr: 'गळ्याच्या पुढील खालच्या भागात' },
    basicText: ORGANS.find((o) => o.id === 'thyroid')!.everydayFunction,
    detailedText: ORGANS.find((o) => o.id === 'thyroid')!.howItWorks,
    learningText: ORGANS.find((o) => o.id === 'thyroid')!.studentFunction,
    howItWorks: ORGANS.find((o) => o.id === 'thyroid')!.howItWorks,
    facts: { en: ['Shaped like a small butterfly', 'Helps control energy, warmth, and heart pace'], hi: ['तितली के आकार की ग्रंथि', 'ऊर्जा और शरीर का तापमान संतुलित करती है'], mr: ['फुलपाखराच्या आकाराची ग्रंथी', 'ऊर्जा व तापमान नियंत्रित करते'] },
    realLifeExample: { en: 'Like your home thermostat setting how fast your body uses fuel.', hi: 'घर के थर्मोस्टेट की तरह जो ऊर्जा की गति तय करता है।', mr: 'घरातील थर्मोस्टॅटप्रमाणे जे ऊर्जेचा वेग नियंत्रित करते.' },
    relatedSystems: ['Endocrine', 'Circulatory', 'Nervous'],
    relatedStructureIds: ['trachea', 'larynx', 'carotid_l'],
    symptoms: ORGANS.find((o) => o.id === 'thyroid')!.guidance.quickSymptoms,
    conditions: ORGANS.find((o) => o.id === 'thyroid')!.guidance.conditions,
    precautions: ORGANS.find((o) => o.id === 'thyroid')!.guidance.precautions,
    whenToSeekCare: ORGANS.find((o) => o.id === 'thyroid')!.guidance.warningSigns,
    linkedOrganId: 'thyroid',
    keywords: ['thyroid', 'gland', 'neck', 'tsh', 'hormone', 'throat', 'थायराइड', 'थायरॉईड'],
    assetStatus: 'region_mapped',
    assetNote: {
      en: 'Region-highlighted on trachea/larynx (not yet a separate GLB mesh in open-anatomy-3d v0.1.0).',
      hi: 'श्वासनली क्षेत्र पर दिखाया गया (अलग GLB मेश अभी उपलब्ध नहीं)।',
      mr: 'श्वासनलिका भागावर दाखवले आहे (स्वतंत्र GLB मेश अद्याप नाही).',
    },
  },
  {
    id: 'ear_region',
    meshKeys: ['skull'],
    name: { en: 'Ears & Inner-Ear Balance', hi: 'कान व संतुलन क्षेत्र', mr: 'कान व संतुलन भाग' },
    systemLayer: 'nervous',
    category: 'organ',
    region: 'head',
    anatomyColor: '#e2c1a0',
    location: { en: 'Sides of the skull (temporal bone)', hi: 'सिर के दोनों किनारों पर', mr: 'डोक्याच्या दोन्ही बाजूंना' },
    basicText: { en: 'Turns sound waves into hearing and contains fluid loops that help you keep balance.', hi: 'सुनने में मदद करता है और शरीर का संतुलन बनाए रखता है।', mr: 'ऐकण्यास आणि शरीराचा तोल सांभाळण्यास मदत करतो.' },
    detailedText: { en: 'Vibrations pass through the eardrum and tiny bones to the cochlea; fluid canals report head tilt.', hi: 'कान का पर्दा व सूक्ष्म हड्डियाँ ध्वनि को कोक्लिया तक पहुँचाती हैं।', mr: 'कानाचा पडदा व सूक्ष्म हाडे ध्वनी आतील भागात नेतात.' },
    learningText: { en: 'Pinna, tympanic membrane, ossicles, cochlea, and semicircular canals (CN VIII).', hi: 'कोक्लिया व वेस्टिबुलर नलिकाएँ सुनने व संतुलन का कार्य करती हैं।', mr: 'कोक्लिया व वेस्टिब्युलर नलिका ऐकणे व संतुलन साधतात.' },
    howItWorks: { en: 'Sound vibrations convert into nerve signals sent to the brain.', hi: 'कंपन नसों द्वारा मस्तिष्क तक पहुँचते हैं।', mr: 'कंपने मज्जासंकेत बनून मेंदूकडे जातात.' },
    facts: { en: ['Holds the smallest bone in the human body (stapes)', 'Fluid motion explains why spinning makes you dizzy'], hi: ['शरीर की सबसे छोटी हड्डी कान में होती है', 'अंदरूनी द्रव संतुलन का अहसास कराता है'], mr: ['शरीरातील सर्वात लहान हाड कानात असते', 'आतील द्रवामुळे तोल समजतो'] },
    realLifeExample: { en: 'Like a microphone for sound combined with a smartphone spirit-level.', hi: 'माइक्रोफ़ोन और फ़ोन के बैलेंस सेंसर जैसा काम करता है।', mr: 'मायक्रोफोन आणि फोनमधील लेव्हल सेन्सरसारखे काम करते.' },
    relatedSystems: ['Nervous', 'Skeletal'],
    relatedStructureIds: ['skull', 'brain', 'cerebellum'],
    symptoms: { en: ['Ear ache', 'Ringing', 'Dizziness', 'Blocked feel'], hi: ['कान दर्द', 'गूंज', 'चक्कर', 'बंद लगना'], mr: ['कानदुखी', 'कानात आवाज', 'चक्कर', 'कान बंद'] },
    conditions: { en: ['Wax buildup', 'Ear infection', 'Vertigo'], hi: ['मैल जमा होना', 'कान संक्रमण', 'चक्कर'], mr: ['मळ साठणे', 'कान संसर्ग', 'गरगरणे'] },
    precautions: { en: ['Avoid deep cotton buds', 'Keep volume moderate'], hi: ['नुकीली चीज़ न डालें', 'तेज़ आवाज़ से बचें'], mr: ['टोकदार वस्तू घालू नका', 'मोठा आवाज टाळा'] },
    whenToSeekCare: { en: ['Sudden hearing loss', 'Severe pain + fever', 'Fluid/blood discharge'], hi: ['अचानक सुनना कम होना', 'बुखार के साथ दर्द'], mr: ['अचानक ऐकू न येणे', 'तापासह तीव्र वेदना'] },
    linkedOrganId: 'brain',
    keywords: ['ear', 'ears', 'hearing', 'balance', 'vertigo', 'tinnitus', 'कान'],
    assetStatus: 'region_mapped',
    assetNote: { en: 'Region-highlighted on skull (separate inner-ear GLB mesh not included yet).', hi: 'खोपड़ी के साइड क्षेत्र पर दिखाया गया।', mr: 'कवटीच्या बाजूवर दाखवले आहे.' },
  },
  {
    id: 'nose_region',
    meshKeys: ['skull', 'pharynx'],
    name: { en: 'Nose & Nasal Airway', hi: 'नाक व नासिका मार्ग', mr: 'नाक व नासिकामार्ग' },
    systemLayer: 'respiratory',
    category: 'organ',
    region: 'head',
    anatomyColor: '#d99a8c',
    location: { en: 'Center of the face opening to throat', hi: 'चेहरे के मध्य में गले से जुड़ा', mr: 'चेहऱ्याच्या मधोमध घशाशी जोडलेले' },
    basicText: { en: 'Filters, warms, and moistens air you breathe in, and senses smells.', hi: 'सांस की हवा को छानकर साफ़ व नम करता है और गंध पहचानता है।', mr: 'श्वासाची हवा गाळून ओलसर करते व वास ओळखते.' },
    detailedText: { en: 'Tiny hairs and mucus catch dust before air flows into the pharynx and lungs.', hi: 'नाक के बाल व बलगम धूल रोकते हैं।', mr: 'केस व श्लेष्मा धूळ आणि जंतू अडवतात.' },
    learningText: { en: 'Nasal conchae warm inspired air; olfactory epithelium connects to CN I.', hi: 'ऑलफैक्ट्री कोशिकाएँ गंध संदेश भेजती हैं।', mr: 'ऑलफॅक्टरी पेशी वास संदेश पाठवतात.' },
    howItWorks: { en: 'Conditioned air travels straight down into the windpipe and lungs.', hi: 'साफ़ हवा श्वासनली से फेफड़ों में जाती है।', mr: 'शुद्ध हवा श्वासनलिकेतून फुफ्फुसांत जाते.' },
    facts: { en: ['Warms cold air almost to body temperature within a split second', 'Over 1 trillion distinct scents can be sensed'], hi: ['ठंडी हवा को तुरंत गर्म करती है', 'अनेक गंध पहचान सकती है'], mr: ['थंड हवा त्वरित उबदार करते', 'अनेक वास ओळखते'] },
    realLifeExample: { en: 'Like a built-in air purifier and smell detector before your lungs.', hi: 'फेफड़ों से पहले लगा प्राकृतिक एयर प्यूरीफायर।', mr: 'फुफ्फुसांपूर्वीचा नैसर्गिक एअर प्युरिफायर.' },
    relatedSystems: ['Respiratory', 'Nervous'],
    relatedStructureIds: ['pharynx', 'trachea', 'lung_l'],
    symptoms: { en: ['Blocked nose', 'Sneezing', 'Runny nose'], hi: ['नाक बंद', 'छींक', 'जुकाम'], mr: ['नाक बंद', 'शिंका', 'सर्दी'] },
    conditions: { en: ['Common cold', 'Allergy', 'Sinusitis'], hi: ['जुकाम', 'एलर्जी', 'साइनस'], mr: ['सर्दी', 'अॅलर्जी', 'सायनस'] },
    precautions: { en: ['Wear mask in dust', 'Gentle steam for dryness'], hi: ['धूल में मास्क पहनें', 'भाप लें'], mr: ['धुळीत मास्क वापरा', 'वाफ घ्या'] },
    whenToSeekCare: { en: ['Heavy unstoppable nosebleed', 'High fever + face swelling'], hi: ['न रुकने वाली नकसीर', 'चेहरे पर सूजन व तेज़ बुखार'], mr: ['न थांबणारा रक्तस्राव', 'चेहऱ्यावर सूज व ताप'] },
    linkedOrganId: 'lungs',
    keywords: ['nose', 'nasal', 'sinus', 'smell', 'नाक'],
    assetStatus: 'region_mapped',
    assetNote: { en: 'Region-highlighted on upper airway (separate nasal cartilage mesh not yet included).', hi: 'ऊपरी श्वसन क्षेत्र पर दिखाया गया।', mr: 'वरच्या श्वसनभागावर दाखवले आहे.' },
  },
  {
    id: 'heel_bone',
    meshKeys: ['foot_l', 'foot_r'],
    name: { en: 'Heel Bone (Calcaneus)', hi: 'एड़ी की हड्डी (कैल्केनियस)', mr: 'टाचेचे हाड' },
    systemLayer: 'skeletal',
    category: 'bone',
    region: 'lower_limbs',
    anatomyColor: '#efe6d2',
    location: { en: 'Back base of the foot', hi: 'पाँव के पिछले निचले भाग में', mr: 'पावलाच्या मागील खालच्या भागात' },
    basicText: { en: 'Largest bone in your foot. Absorbs landing impact every time your heel strikes the floor.', hi: 'पाँव की सबसे बड़ी हड्डी जो हर कदम का झटका सहती है।', mr: 'पावलातील सर्वात मोठे हाड जे चालताना धक्का शोषते.' },
    detailedText: { en: 'Anchors both the Achilles tendon at the back and plantar fascia along the sole.', hi: 'इसके पीछे एचिलीज़ टेंडन व नीचे प्लांटर फेशिया जुड़ते हैं।', mr: 'याला मागे अचिलीस टेंडन आणि खाली प्लँटर फेशिया जोडला जातो.' },
    learningText: { en: 'Calcaneus articulates with talus (subtalar joint) and cuboid; transmits axial load.', hi: 'कैल्केनियस टैलस और क्यूबॉइड हड्डियों से जुड़कर भार बाँटती है।', mr: 'हे हाड टॅलसशी जोडून शरीराचे वजन वाटते.' },
    howItWorks: { en: 'Acts as a sturdy lever pulled upward by calf muscles when you push off to walk.', hi: 'पिंडली की मांसपेशियाँ इसे खींचकर कदम आगे बढ़ाती हैं।', mr: 'पोटरीचे स्नायू ते ओढून पाऊल पुढे टाकण्यास मदत करतात.' },
    facts: { en: ['First bone to hit the ground during normal walking', 'Padded beneath by a natural protective fat cushion'], hi: ['चलते समय सबसे पहले ज़मीन छूती है', 'इसके नीचे प्राकृतिक गद्दी होती है'], mr: ['चालताना प्रथम जमिनीला टेकते', 'त्याखाली नैसर्गिक चरबीची गादी असते'] },
    realLifeExample: { en: 'Like the cushioned rubber heel pad built into a good walking shoe.', hi: 'अच्छे जूते की गद्देदार एड़ी की तरह काम करती है।', mr: 'चांगल्या बुटातील मऊ टाचेच्या गादीप्रमाणे काम करते.' },
    relatedSystems: ['Skeletal', 'Muscular'],
    relatedStructureIds: ['foot_l', 'calf_l', 'ankle_l', 'foot_arches'],
    symptoms: { en: ['Heel pain', 'Morning stiffness', 'Tenderness'], hi: ['एड़ी दर्द', 'सुबह अकड़न', 'चुभन'], mr: ['टाचदुखी', 'सकाळी कडकपणा', 'वेदना'] },
    conditions: { en: ['Plantar fasciitis', 'Heel spur', 'Overuse soreness'], hi: ['प्लांटर फेशियाइटिस', 'थकान व सूजन'], mr: ['प्लँटर फॅसायटिस', 'थकवा'] },
    precautions: { en: ['Wear supportive cushioned footwear', 'Stretch calf muscles gently'], hi: ['आरामदायक गद्देदार चप्पल/जूते पहनें', 'पिंडली की स्ट्रेचिंग करें'], mr: ['आरामदायक पादत्राणे वापरा', 'पोटरीचे स्ट्रेचिंग करा'] },
    whenToSeekCare: { en: ['Cannot bear weight', 'Sudden severe swelling after a fall'], hi: ['पैर न रख पाना', 'चोट के बाद तेज़ सूजन'], mr: ['पाय टेकता न येणे', 'दुखापतीनंतर तीव्र सूज'] },
    linkedOrganId: 'heart',
    keywords: ['heel', 'calcaneus', 'foot', 'sole', 'plantar', 'एड़ी', 'टाच'],
    assetStatus: 'region_mapped',
    assetNote: { en: 'Highlighted within merged Foot bone mesh (individual calcaneus split planned).', hi: 'पाँव के संयुक्त हड्डी मेश में दर्शाया गया।', mr: 'पावलाच्या एकत्रित हाड मेशमध्ये दाखवले आहे.' },
  },
  {
    id: 'foot_arches',
    meshKeys: ['foot_muscles_l', 'foot_l'],
    name: { en: 'Foot Arches & Plantar Fascia', hi: 'पाँव का मेहराब व तलुआ', mr: 'पावलाची कमान व तळपाय' },
    systemLayer: 'muscular',
    category: 'muscle',
    region: 'lower_limbs',
    anatomyColor: '#b5463d',
    location: { en: 'Underside curve of each foot', hi: 'तलुवे के निचले घुमावदार भाग में', mr: 'तळपायाच्या आतील वळणात' },
    basicText: { en: 'Curved support bridge and thick band along the sole acting like a spring when you stand or run.', hi: 'तलुवे का मेहराब जो खड़े रहने व दौड़ने में स्प्रिंग की तरह काम करता है।', mr: 'तळपायाची कमान जी उभे राहताना व चालताना स्प्रिंगसारखी काम करते.' },
    detailedText: { en: 'Connects heel bone to the base of the toes, spreading body weight evenly.', hi: 'एड़ी को उंगलियों के जोड़ से जोड़कर भार बराबर बाँटती है।', mr: 'टाचेला बोटांशी जोडून वजन समान वाटते.' },
    learningText: { en: 'Medial/lateral longitudinal & transverse arches stabilized by plantar aponeurosis.', hi: 'प्लांटर एपोनेरोसिस मेहराब को स्थिर रखता है।', mr: 'प्लांटर अ‍ॅपोन्यूरोसिस कमानीला आधार देते.' },
    howItWorks: { en: 'Flattens slightly on landing to absorb shock, then rebounds to push you forward.', hi: 'कदम रखते ही झटका सोखकर आगे बढ़ने में मदद करता है।', mr: 'पाऊल ठेवताच धक्का शोषून पुढे जाण्यास मदत करते.' },
    facts: { en: ['Helps prevent knee and lower-back impact strain', 'Barefoot walking on safe soft ground gently strengthens it'], hi: ['घुटनों व कमर पर झटका कम करता है'], mr: ['गुडघे व कंबरेवरील ताण कमी करते'] },
    realLifeExample: { en: 'Like an arched stone bridge built to handle heavy loads without breaking.', hi: 'पुल के मज़बूत मेहराब की तरह पूरा भार संभालता है।', mr: 'पुलाच्या मजबूत कमानीप्रमाणे वजन पेलते.' },
    relatedSystems: ['Muscular', 'Skeletal'],
    relatedStructureIds: ['heel_bone', 'foot_l', 'toe_bones'],
    symptoms: { en: ['Arch pain', 'Flat-foot fatigue', 'Sole burning'], hi: ['तलुवे में दर्द', 'थकान', 'जलन'], mr: ['तळपाय दुखणे', 'थकवा', 'जळजळ'] },
    conditions: { en: ['Plantar fasciitis', 'Flat feet strain', 'Tendon overuse'], hi: ['प्लांटर फेशियाइटिस', 'सपाट पैर तनाव'], mr: ['प्लँटर फॅसायटिस', 'सपाट पाय ताण'] },
    precautions: { en: ['Avoid standing barefoot on hard floors long', 'Use arch-friendly footwear'], hi: ['कठोर फर्श पर लंबे समय तक नंगे पैर न रहें'], mr: ['कठीण जमिनीवर जास्त वेळ अनवाणी चालू नका'] },
    whenToSeekCare: { en: ['Severe swelling/redness', 'Persistent numbness in sole'], hi: ['तेज़ सूजन/लालिमा', 'तलुवे में लगातार सुन्नपन'], mr: ['तीव्र सूज/लालसरपणा', 'तळपाय बधिर होणे'] },
    linkedOrganId: 'heart',
    keywords: ['arch', 'plantar', 'fascia', 'sole', 'foot pain', 'तलुआ', 'तळपाय'],
    assetStatus: 'region_mapped',
    assetNote: { en: 'Highlighted inside merged Foot Muscle & Bone meshes.', hi: 'पाँव के संयुक्त मेश में दिखाया गया।', mr: 'पावलाच्या एकत्रित मेशमध्ये दाखवले आहे.' },
  },
  {
    id: 'toe_bones',
    meshKeys: ['foot_l', 'foot_r'],
    name: { en: 'Toe Bones (Phalanges)', hi: 'पैर की उंगलियाँ', mr: 'पायाची बोटे' },
    systemLayer: 'skeletal',
    category: 'bone',
    region: 'lower_limbs',
    anatomyColor: '#efe6d2',
    location: { en: 'Front tips of both feet', hi: 'पाँव के अगले हिस्से में', mr: 'पावलांच्या पुढील भागात' },
    basicText: { en: 'Help grip the ground, steady your balance, and give the final push on every step.', hi: 'ज़मीन पर पकड़ बनाकर संतुलन और आगे बढ़ने की शक्ति देती हैं।', mr: 'जमिनीवर पकड ठेवून संतुलन राखण्यास मदत करतात.' },
    detailedText: { en: '14 phalangeal bones per foot (2 in big toe, 3 in each smaller toe).', hi: 'हर पाँव में 14 छोटी हड्डियाँ होती हैं।', mr: 'प्रत्येक पावलात 14 लहान हाडे असतात.' },
    learningText: { en: 'Big toe (hallux) bears substantial push-off force across the 1st MTP joint.', hi: 'बड़ा अंगूठा कदम बढ़ाने में सर्वाधिक बल लगाता है।', mr: 'मोठे बोट चालताना सर्वाधिक जोर देते.' },
    howItWorks: { en: 'Tiny tendons flex and extend toes to keep you upright on uneven ground.', hi: 'छोटे टेंडन असमान ज़मीन पर भी संतुलन बनाते हैं।', mr: 'लहान टेंडन असमान जमिनीवरही तोल सांभाळतात.' },
    facts: { en: ['Losing the big toe affects balance far more than other toes', 'Proper toe room in shoes prevents pressure pain'], hi: ['अंगूठा संतुलन में सबसे ज़रूरी भूमिका निभाता है'], mr: ['अंगठा संतुलनासाठी अत्यंत महत्त्वाचा असतो'] },
    realLifeExample: { en: 'Like tiny kickstand fingers gripping the floor as you step forward.', hi: 'चलते समय छोटे सहारे की तरह ज़मीन पकड़ती हैं।', mr: 'चालताना जमिनीवर पकड घेणाऱ्या छोट्या आधाराप्रमाणे.' },
    relatedSystems: ['Skeletal', 'Muscular'],
    relatedStructureIds: ['foot_l', 'foot_arches', 'heel_bone'],
    symptoms: { en: ['Toe pain', 'Stiffness', 'Tingling'], hi: ['उंगली दर्द', 'अकड़न', 'झुनझुनी'], mr: ['बोटदुखी', 'कडकपणा', 'मुंग्या'] },
    conditions: { en: ['Sprain', 'Joint irritation', 'Tight-shoe pressure'], hi: ['मोच', 'तंग जूते का दबाव'], mr: ['मुरगळणे', 'घट्ट बुटांचा दाब'] },
    precautions: { en: ['Wear wide-toe comfortable shoes', 'Keep feet dry and clean'], hi: ['आगे से खुले आरामदायक जूते पहनें'], mr: ['पुढून मोकळी पादत्राणे वापरा'] },
    whenToSeekCare: { en: ['Bent deformity after stubbing', 'Dark color or lost feeling'], hi: ['चोट के बाद टेढ़ा होना', 'सुन्नपन या नीला पड़ना'], mr: ['दुखापतीनंतर वाकडे होणे', 'बधिर होणे किंवा निळसरपणा'] },
    linkedOrganId: 'heart',
    keywords: ['toe', 'toes', 'phalanges', 'hallux', 'foot', 'बोटे'],
    assetStatus: 'region_mapped',
    assetNote: { en: 'Highlighted inside merged Foot bone mesh (individual toe meshes not separated yet).', hi: 'पाँव के संयुक्त हड्डी मेश में दर्शाया गया।', mr: 'पावलाच्या एकत्रित हाड मेशमध्ये दाखवले आहे.' },
  },
  {
    id: 'finger_bones',
    meshKeys: ['hand_l', 'hand_r'],
    name: { en: 'Palm & Finger Bones', hi: 'हथेली व उंगलियों की हड्डियाँ', mr: 'तळहात व बोटांची हाडे' },
    systemLayer: 'skeletal',
    category: 'bone',
    region: 'upper_limbs',
    anatomyColor: '#efe6d2',
    location: { en: 'Hands (wrist to fingertips)', hi: 'हाथ के अगले हिस्से में', mr: 'मनगटापासून बोटांच्या टोकांपर्यंत' },
    basicText: { en: 'Give your hands strength to hold heavy items and precision to write, type, or cook.', hi: 'हाथों को पकड़ने, लिखने और बारीक काम करने की क्षमता देती हैं।', mr: 'हातांना धरण्याची, लिहिण्याची व सूक्ष्म कामाची क्षमता देतात.' },
    detailedText: { en: '5 metacarpals shape the palm; 14 phalanges form the thumb and four fingers.', hi: 'हथेली में 5 मेटाकार्पल व उंगलियों में 14 फ़ैलेंज हड्डियाँ हैं।', mr: 'तळहातात 5 आणि बोटांत 14 हाडे असतात.' },
    learningText: { en: 'Opposable thumb (CMC joint) enables precision pinch grip unique to human dexterity.', hi: 'अंगूठे का विपरीत जोड़ बारीक पकड़ संभव बनाता है।', mr: 'अंगठ्याच्या जोडामुळे सूक्ष्म पकड शक्य होते.' },
    howItWorks: { en: 'Long cord-like tendons connect forearm muscles to every fingertip.', hi: 'अग्रबाहु की मांसपेशियाँ टेंडन के ज़रिए उंगलियाँ चलाती हैं।', mr: 'कोपराखालील स्नायू टेंडनद्वारे बोटे हलवतात.' },
    facts: { en: ['Fingers have no muscles inside them — tendons pull them like strings', '27 bones in each hand work together seamlessly'], hi: ['उंगलियों के भीतर मांसपेशी नहीं, टेंडन होते हैं'], mr: ['बोटांमध्ये स्नायू नसतात, ती टेंडनने चालतात'] },
    realLifeExample: { en: 'Like a marionette puppet controlled smoothly by strings from your forearm.', hi: 'कठपुतली की डोरियों की तरह अग्रबाहु से जुड़ी होती हैं।', mr: 'कळसूत्री बाहुलीच्या दोऱ्यांप्रमाणे हातातील टेंडन काम करतात.' },
    relatedSystems: ['Skeletal', 'Muscular', 'Nervous'],
    relatedStructureIds: ['hand_l', 'wrist_l', 'forearm_l'],
    symptoms: { en: ['Finger stiffness', 'Grip ache', 'Tingling'], hi: ['उंगलियों में अकड़न', 'पकड़ने में दर्द', 'झुनझुनी'], mr: ['बोटे कडक', 'पकडताना दुखणे', 'मुंग्या'] },
    conditions: { en: ['Typing strain', 'Joint wear', 'Sprain'], hi: ['टाइपिंग तनाव', 'मोच', 'जोड़ दर्द'], mr: ['टायपिंग ताण', 'मुरगळणे'] },
    precautions: { en: ['Take hand-stretch breaks from typing', 'Avoid cracking sore joints'], hi: ['काम के बीच हाथ स्ट्रेच करें'], mr: ['कामात मध्येच बोटे ताणा'] },
    whenToSeekCare: { en: ['Visible crooked finger after injury', 'Unable to move thumb/fingers'], hi: ['चोट के बाद उंगली टेढ़ी होना', 'हिल न पाना'], mr: ['दुखापतीनंतर वाकडे होणे', 'हालचाल न होणे'] },
    linkedOrganId: 'heart',
    keywords: ['finger', 'fingers', 'palm', 'thumb', 'hand', 'उंगली', 'बोटे'],
    assetStatus: 'region_mapped',
    assetNote: { en: 'Highlighted inside merged Hand bone mesh (individual phalanx meshes not separated yet).', hi: 'हाथ के संयुक्त हड्डी मेश में दर्शाया गया।', mr: 'हाताच्या एकत्रित हाड मेशमध्ये दाखवले आहे.' },
  },
  {
    id: 'knee_tendons',
    meshKeys: ['patella_l', 'quadriceps_l'],
    name: { en: 'Knee Tendons & Ligaments', hi: 'घुटने के टेंडन व लिगामेंट', mr: 'गुडघ्याचे टेंडन व लिगामेंट' },
    systemLayer: 'muscular',
    category: 'muscle',
    region: 'lower_limbs',
    anatomyColor: '#e5d4b8',
    location: { en: 'Around kneecap connecting thigh to shin', hi: 'घुटने की कटोरी के चारों ओर', mr: 'गुडघ्याच्या वाटीभोवती' },
    basicText: { en: 'Strong cord-like bands stabilizing your knee while walking, climbing stairs, or squatting.', hi: 'सीढ़ी चढ़ने व चलने में घुटने को स्थिर रखने वाली मज़बूत डोरियाँ।', mr: 'जिना चढताना व चालताना गुडघा स्थिर ठेवणारे मजबूत बंध.' },
    detailedText: { en: 'Quadriceps tendon, patellar tendon, ACL/PCL and collateral ligaments prevent sideways wobbling.', hi: 'एसीएल/पीसीएल और पैटेलर टेंडन घुटने को सही दिशा में रखते हैं।', mr: 'एसीएल व पॅटेलर टेंडन गुडघ्याचे संरक्षण करतात.' },
    learningText: { en: 'Dense regular collagenous connective tissue with high tensile strength.', hi: 'मज़बूत कोलेजन रेशे घुटने पर भारी खिंचाव सहते हैं।', mr: 'मजबूत कोलेजन तंतू ताण सहन करतात.' },
    howItWorks: { en: 'Ligaments hold bone-to-bone steady; tendons pull bone when thigh muscles tighten.', hi: 'लिगामेंट हड्डी को हड्डी से व टेंडन मांसपेशी को हड्डी से जोड़ते हैं।', mr: 'लिगामेंट हाडे जोडतात व टेंडन स्नायूंना हाडाशी जोडतात.' },
    facts: { en: ['Climbing stairs places 3–4× your body weight across the knee', 'Gentle thigh strengthening protects knee tendons'], hi: ['सीढ़ी चढ़ते समय घुटनों पर शरीर से 3 गुना ज़्यादा भार पड़ता है'], mr: ['जिना चढताना गुडघ्यांवर शरीराच्या 3 पट भार येतो'] },
    realLifeExample: { en: 'Like heavy seatbelts keeping a moving car passenger firmly centered.', hi: 'मज़बूत सीटबेल्ट की तरह घुटने को अपनी जगह स्थिर रखते हैं।', mr: 'मजबूत सीटबेल्टप्रमाणे गुडघ्याला जागेवर स्थिर ठेवतात.' },
    relatedSystems: ['Muscular', 'Skeletal'],
    relatedStructureIds: ['patella_l', 'knee_l', 'quadriceps_l', 'hamstrings_l'],
    symptoms: { en: ['Knee pain', 'Clicking/pop', 'Unsteady feel'], hi: ['घुटने में दर्द', 'आवाज़ आना', 'लचकना'], mr: ['गुडघेदुखी', 'आवाज येणे', 'अस्थिर वाटणे'] },
    conditions: { en: ['Tendon strain', 'Ligament sprain', 'Runner’s knee'], hi: ['टेंडन खिंचाव', 'मोच'], mr: ['टेंडन ताण', 'मुरगळणे'] },
    precautions: { en: ['Warm up before exercise', 'Avoid sudden twisting loads'], hi: ['कसरत से पहले वार्म-अप करें'], mr: ['व्यायामापूर्वी वॉर्म-अप करा'] },
    whenToSeekCare: { en: ['Loud pop + rapid swelling', 'Knee gives way or locks'], hi: ['तेज़ आवाज़ के साथ सूजन', 'घुटना लॉक होना'], mr: ['मोठ्या आवाजासह सूज', 'गुडघा लॉक होणे'] },
    linkedOrganId: 'heart',
    keywords: ['knee', 'tendon', 'ligament', 'acl', 'patellar', 'घुटना', 'गुडघा'],
    assetStatus: 'region_mapped',
    assetNote: { en: 'Highlighted on Kneecap & Quadriceps meshes (individual ACL/tendon fibers not split yet).', hi: 'घुटने व जांघ मेश पर दर्शाया गया।', mr: 'गुडघा व मांडीच्या मेशवर दाखवले आहे.' },
  },
];

export const FULL_ANATOMY_CATALOG: StructureRecord[] = [
  ...ANATOMY_STRUCTURES.map(buildStructureFromMesh),
  ...REGION_MAPPED_EXTRAS,
];

export const CATALOG_BY_ID: Record<string, StructureRecord> = {};
FULL_ANATOMY_CATALOG.forEach((item) => {
  CATALOG_BY_ID[item.id] = item;
});

export const LEGACY_ORGAN_TO_MESHES: Record<string, string[]> = {
  brain: ['brain', 'cerebellum', 'brainstem'],
  thyroid: ['trachea', 'larynx'],
  heart: ['heart'],
  lungs: ['lung_l', 'lung_r'],
  liver: ['liver'],
  stomach: ['stomach'],
  pancreas: ['pancreas'],
  kidneys: ['kidney_l', 'kidney_r'],
  intestines: ['small_intestine', 'colon'],
  bladder: ['bladder'],
};

const SYMPTOM_KEYWORD_GROUPS: Array<{ words: string[]; meshes: string[]; relatedIds: string[] }> = [
  { words: ['knee', 'kneecap', 'patella', 'घुटना', 'घुटने', 'गुडघा', 'गुडघे'], meshes: ['patella_l', 'patella_r', 'knee_l', 'knee_r', 'quadriceps_l', 'hamstrings_l'], relatedIds: ['patella_l', 'knee_l', 'knee_tendons', 'quadriceps_l'] },
  { words: ['foot', 'feet', 'heel', 'ankle', 'sole', 'arch', 'toe', 'पाँव', 'एड़ी', 'टखना', 'पाऊल', 'टाच', 'घोटा'], meshes: ['foot_l', 'foot_r', 'ankle_l', 'ankle_r', 'foot_muscles_l', 'calf_l'], relatedIds: ['foot_l', 'heel_bone', 'foot_arches', 'ankle_l', 'toe_bones'] },
  { words: ['hand', 'finger', 'wrist', 'palm', 'thumb', 'हाथ', 'उंगली', 'कलाई', 'हात', 'बोट', 'मनगट'], meshes: ['hand_l', 'hand_r', 'wrist_l', 'wrist_r', 'hand_muscles_l'], relatedIds: ['hand_l', 'finger_bones', 'wrist_l', 'forearm_l'] },
  { words: ['shoulder', 'elbow', 'arm', 'bicep', 'tricep', 'कंधा', 'कोहनी', 'खांदा', 'कोपर'], meshes: ['shoulder_l', 'shoulder_r', 'elbow_l', 'elbow_r', 'upper_arm_muscles_l', 'deltoid_l'], relatedIds: ['shoulder_l', 'elbow_l', 'upper_arm_muscles_l', 'forearm_l'] },
  { words: ['back', 'spine', 'lumbar', 'पीठ', 'कमर', 'पाठ', 'कंबर'], meshes: ['spine_lumbar', 'spine_thoracic', 'spinal_cord', 'back_muscles_l', 'back_muscles_r'], relatedIds: ['spine_lumbar', 'spinal_cord', 'back_muscles_l', 'pelvis'] },
  { words: ['neck', 'throat', 'thyroid', 'गर्दन', 'गला', 'मान', 'घसा'], meshes: ['spine_cervical', 'trachea', 'larynx', 'pharynx'], relatedIds: ['thyroid', 'spine_cervical', 'larynx', 'pharynx'] },
  { words: ['head', 'headache', 'migraine', 'dizzy', 'eye', 'ear', 'सिर', 'आँख', 'कान', 'डोके', 'डोळा'], meshes: ['brain', 'skull', 'eye_l', 'eye_r'], relatedIds: ['brain', 'cerebellum', 'eye_l', 'ear_region'] },
  { words: ['chest', 'heart', 'palpitation', 'छाती', 'सीने', 'हृदय', 'दिल'], meshes: ['heart', 'aorta', 'ribs_l', 'ribs_r', 'sternum'], relatedIds: ['heart', 'coronary_arteries', 'lung_l', 'sternum'] },
  { words: ['cough', 'breath', 'wheez', 'asthma', 'खांसी', 'सांस', 'खोकला', 'दम'], meshes: ['lung_l', 'lung_r', 'trachea', 'bronchi', 'diaphragm'], relatedIds: ['lung_l', 'bronchi', 'diaphragm', 'nose_region'] },
  { words: ['stomach', 'acidity', 'gas', 'bloat', 'vomit', 'nausea', 'पेट', 'एसिडिटी', 'गॅस', 'जठर'], meshes: ['stomach', 'esophagus', 'small_intestine', 'colon'], relatedIds: ['stomach', 'liver', 'pancreas', 'small_intestine'] },
  { words: ['liver', 'jaundice', 'लिवर', 'यकृत', 'कावीळ'], meshes: ['liver', 'gallbladder'], relatedIds: ['liver', 'gallbladder', 'stomach'] },
  { words: ['kidney', 'urine', 'burning', 'bladder', 'गुर्दा', 'किडनी', 'पेशाब', 'मूत्र', 'लघवी'], meshes: ['kidney_l', 'kidney_r', 'bladder'], relatedIds: ['kidney_l', 'bladder', 'ureter_l'] },
];

export function matchSymptomHighlights(symptoms: SymptomLog[]): {
  highlightMeshKeys: string[];
  linkedStructureIds: string[];
} {
  const meshes = new Set<string>();
  const structs = new Set<string>();
  symptoms.forEach((s) => {
    const text = `${s.organId} ${s.category} ${s.description}`.toLowerCase();
    let matched = false;
    SYMPTOM_KEYWORD_GROUPS.forEach((g) => {
      if (g.words.some((w) => text.includes(w))) {
        g.meshes.forEach((m) => meshes.add(m));
        g.relatedIds.forEach((id) => structs.add(id));
        matched = true;
      }
    });
    if (!matched) {
      const legacy = LEGACY_ORGAN_TO_MESHES[s.organId.toLowerCase()];
      if (legacy) legacy.forEach((m) => meshes.add(m));
      structs.add(resolveStructure(s.organId).id);
    }
  });
  return { highlightMeshKeys: Array.from(meshes), linkedStructureIds: Array.from(structs) };
}

export function resolveStructure(id: string | null | undefined): StructureRecord {
  if (!id) return CATALOG_BY_ID['heart'] || FULL_ANATOMY_CATALOG[0];
  if (CATALOG_BY_ID[id]) return CATALOG_BY_ID[id];
  if (id === 'lungs') return CATALOG_BY_ID['lung_l'] || FULL_ANATOMY_CATALOG[0];
  if (id === 'kidneys') return CATALOG_BY_ID['kidney_l'] || FULL_ANATOMY_CATALOG[0];
  if (id === 'intestines') return CATALOG_BY_ID['small_intestine'] || FULL_ANATOMY_CATALOG[0];
  return CATALOG_BY_ID['heart'] || FULL_ANATOMY_CATALOG[0];
}

export function searchAnatomyCatalog(query: string, lang: AppLanguage): StructureRecord[] {
  const q = query.trim().toLowerCase();
  if (!q) return FULL_ANATOMY_CATALOG;
  return FULL_ANATOMY_CATALOG.filter((item) => {
    const label = t(item.name, lang).toLowerCase();
    return (
      label.includes(q) ||
      item.keywords.some((kw) => kw.toLowerCase().includes(q)) ||
      t(item.basicText, lang).toLowerCase().includes(q) ||
      t(item.realLifeExample, lang).toLowerCase().includes(q)
    );
  });
}

export const UNMODELED_COVERAGE_NOTES: LocalizedList = {
  en: [
    'Individual brain lobes (frontal, parietal, temporal, occipital) share the merged Brain mesh.',
    'Thyroid gland, outer ear/inner-ear ossicles, nasal cartilage, heel bone (calcaneus), plantar arch, finger/toe phalanges, and knee tendons are clearly marked Region-Mapped educational entries linked to their closest real GLB mesh.',
    'Peripheral limb nerve trunks beyond spinal cord & cranial nerves are not separate meshes in v0.1.0.',
    'GLB geometry ships without baked textures — SwaDeh AI applies catalog hex colors and procedural PBR fiber/bone/brain textures at runtime.',
  ],
  hi: [
    'मस्तिष्क के अलग लोब अभी एक संयुक्त ब्रेन मेश में शामिल हैं।',
    'थायराइड, कान/नाक, एड़ी की हड्डी, तलुवे का मेहराब, अलग उंगली/पैर की हड्डियाँ व घुटने के टेंडन स्पष्ट रूप से Region-Mapped रूप में जुड़े हैं।',
    'हाथ-पैरों की बारीक परिधीय नसें अभी v0.1.0 में अलग मेश नहीं हैं।',
    'हर संरचना को वास्तविक कैटलॉग रंग व प्रक्रियात्मक मसल/हड्डी/ब्रेन PBR टेक्सचर दिए गए हैं।',
  ],
  mr: [
    'मेंदूचे स्वतंत्र लोब सध्या एकत्रित मेंदू मेशमध्ये आहेत.',
    'थायरॉईड, कान/नाक, टाच, तळपायाची कमान, स्वतंत्र बोटे व गुडघ्याचे टेंडन स्पष्टपणे Region-Mapped म्हणून दाखवले आहेत.',
    'हात-पायांच्या सूक्ष्म मज्जातंतू अद्याप स्वतंत्र मेश म्हणून नाहीत.',
    'प्रत्येक अवयवाला अचूक नैसर्गिक रंग व स्नायू/हाडे/मेंदूचे PBR टेक्सचर लावले आहेत.',
  ],
};

export const MESH_KEY_TO_LAYER: Record<string, Exclude<AnatomyLayer, 'organs'>> = {};
ANATOMY_STRUCTURES.forEach((s) => {
  MESH_KEY_TO_LAYER[s.key] = classifyMeshLayer(s.key, s.system);
});
