import { ANATOMY_BY_KEY } from 'open-anatomy-3d';
import { BodyRegionId, LocalizedList, LocalizedText } from './types';

export interface SimplePainRegion {
  id: BodyRegionId;
  focusId: string;
  organId: string;
  label: LocalizedText;
  hint: LocalizedText;
  possibleCauses: LocalizedList;
  simpleCare: LocalizedList;
  seeDoctorWhen: LocalizedList;
  redFlagKeywords?: string[];
}

export const SIMPLE_PAIN_REGIONS: SimplePainRegion[] = [
  {
    id: 'head',
    focusId: 'brain',
    organId: 'brain',
    label: { en: 'Head, Eyes & Ears', hi: 'सिर, आँख व कान', mr: 'डोके, डोळे व कान' },
    hint: { en: 'Headache, dizzy, eye strain, ear ache', hi: 'सिरदर्द, चक्कर, आँख या कान में तकलीफ़', mr: 'डोकेदुखी, चक्कर, डोळे किंवा कान दुखणे' },
    possibleCauses: {
      en: [
        'Tiredness, stress, poor sleep, or skipping water',
        'Long screen time straining the eyes',
        'Common cold, sinus congestion, or ear blockage',
        'Migraine or blood pressure changes',
      ],
      hi: [
        'थकान, तनाव, कम नींद या कम पानी पीना',
        'ज़्यादा मोबाइल/स्क्रीन देखने से आँखों पर ज़ोर',
        'सर्दी-जुकाम, साइनस या कान बंद होना',
        'माइग्रेन या ब्लड प्रेशर में बदलाव',
      ],
      mr: [
        'थकवा, ताण, अपुरी झोप किंवा कमी पाणी पिणे',
        'जास्त स्क्रीन पाहिल्याने डोळ्यांवर ताण',
        'सर्दी, सायनस किंवा कान दुखणे/बंद होणे',
        'मायग्रेन किंवा रक्तदाबातील बदल',
      ],
    },
    simpleCare: {
      en: [
        'Drink a glass of water and rest in a quiet, dim room',
        'Step away from screens for 15–20 minutes',
        'Eat light regular meals if you skipped food',
      ],
      hi: [
        'एक गिलास पानी पिएँ और शांत, कम रोशनी वाले कमरे में आराम करें',
        '15–20 मिनट मोबाइल/टीवी से दूरी रखें',
        'भोजन छोड़ा हो तो हल्का खाना खाएँ',
      ],
      mr: [
        'एक ग्लास पाणी प्या आणि शांत, कमी उजेडाच्या खोलीत विश्रांती घ्या',
        '15–20 मिनिटे स्क्रीनपासून दूर राहा',
        'जेवण राहिले असल्यास हलका आहार घ्या',
      ],
    },
    seeDoctorWhen: {
      en: [
        'Sudden, worst-ever headache or pain after a head injury',
        'Slurred speech, weak arm/leg, or one side of face drooping (call 112)',
        'Fever with stiff neck, blurred vision, or vomiting',
      ],
      hi: [
        'अचानक बहुत तेज़ सिरदर्द या सिर पर चोट के बाद दर्द',
        'बोलने में दिक्कत, हाथ-पैर में कमज़ोरी या चेहरा झुकना (112 कॉल करें)',
        'बुख़ार के साथ गर्दन अकड़ना, धुँधला दिखना या उल्टी',
      ],
      mr: [
        'अचानक असहनीय डोकेदुखी किंवा डोक्याला मार लागल्यानंतरचा त्रास',
        'बोलण्यात अडचण, हात-पाय कमकुवत होणे किंवा चेहरा वाकडा होणे (112 कॉल करा)',
        'तापासह मान ताठ होणे, धूसर दिसणे किंवा उलट्या',
      ],
    },
  },
  {
    id: 'neck',
    focusId: 'spine_cervical',
    organId: 'thyroid',
    label: { en: 'Neck & Throat', hi: 'गर्दन व गला', mr: 'मान व घसा' },
    hint: { en: 'Sore throat, stiff neck, swallowing trouble', hi: 'गले में खराश, गर्दन अकड़ना, निगलने में दर्द', mr: 'घसा खवखवणे, मान आखडणे, गिळताना त्रास' },
    possibleCauses: {
      en: [
        'Sleeping awkwardly or looking down at a phone for long',
        'Viral cold, dust, or dry throat irritation',
        'Acid rising up into the throat after meals',
        'Swollen glands or thyroid area strain',
      ],
      hi: [
        'गलत तकिए से सोना या देर तक झुककर फ़ोन देखना',
        'सर्दी-खांसी, धूल या गले में सूखापन',
        'खाने के बाद एसिडिटी गले तक आना',
        'गले की ग्रंथियों में सूजन या थायराइड क्षेत्र का तनाव',
      ],
      mr: [
        'चुकीच्या पद्धतीने झोपणे किंवा खाली वाकून मोबाईल पाहणे',
        'सर्दी, धूळ किंवा कोरड्या घशामुळे जळजळ',
        'जेवणानंतर अॅसिडिटी घशापर्यंत येणे',
        'गळ्यातील गाठी/ग्रंथींना सूज किंवा थायरॉईड भागातील ताण',
      ],
    },
    simpleCare: {
      en: [
        'Sip warm water; warm saltwater gargles can soothe a mild sore throat',
        'Keep your phone/screen at eye level and gently roll your shoulders',
        'Use a warm cloth on a stiff neck muscle',
      ],
      hi: [
        'गुनगुना पानी पिएँ; हल्के गले में गुनगुने नमक पानी के गरारे आराम दे सकते हैं',
        'स्क्रीन को आँखों के स्तर पर रखें और कंधों को धीरे घुमाएँ',
        'अकड़ी गर्दन पर हल्की गर्म सिकाई करें',
      ],
      mr: [
        'कोमट पाणी प्या; कोमट मिठाच्या पाण्याने गुळण्या केल्यास आराम मिळतो',
        'मोबाईल डोळ्यांच्या पातळीवर धरा व खांदे हलके फिरवा',
        'आखडलेल्या मानेवर कोमट कापडाने शेक द्या',
      ],
    },
    seeDoctorWhen: {
      en: [
        'Trouble breathing, swallowing saliva, or rapidly swelling throat (call 112)',
        'High fever lasting more than 2–3 days or a growing lump in the neck',
        'Neck pain spreading down an arm with numbness or weakness',
      ],
      hi: [
        'साँस लेने या थूक निगलने में दिक्कत, या गले में तेज़ सूजन (112 कॉल करें)',
        '2–3 दिन से ज़्यादा तेज़ बुख़ार या गर्दन में बढ़ती गाँठ',
        'दर्द हाथ तक जाए और सुन्नपन या कमज़ोरी हो',
      ],
      mr: [
        'श्वास घ्यायला किंवा गिळायला त्रास, गळ्याला झपाट्याने सूज (112 कॉल करा)',
        '2–3 दिवसांपेक्षा जास्त ताप किंवा मानेत वाढणारी गाठ',
        'मानदुखी हातापर्यंत जाऊन मुंग्या किंवा कमकुवतपणा येणे',
      ],
    },
  },
  {
    id: 'chest',
    focusId: 'heart',
    organId: 'heart',
    label: { en: 'Chest & Breathing', hi: 'छाती व साँस', mr: 'छाती व श्वास' },
    hint: { en: 'Tight chest, cough, fast heartbeat', hi: 'छाती में जकड़न, खांसी, तेज़ धड़कन', mr: 'छातीत जडपणा, खोकला, धडधड' },
    possibleCauses: {
      en: [
        'Acid reflux / heartburn after spicy or heavy meals',
        'Chest wall muscle strain from coughing or lifting',
        'Lung infection, cold, asthma, or dust allergy',
        'Heart-related strain — chest pressure must never be ignored',
      ],
      hi: [
        'मसालेदार या भारी खाने से एसिडिटी / सीने में जलन',
        'खांसी या भारी उठाने से छाती की मांसपेशियों में खिंचाव',
        'सर्दी, फेफड़ों का संक्रमण, अस्थमा या धूल से एलर्जी',
        'हृदय से जुड़ी समस्या — छाती के दबाव को कभी नज़रअंदाज़ न करें',
      ],
      mr: [
        'तिखट किंवा जड जेवणानंतर अॅसिडिटी / छातीत जळजळ',
        'खोकल्यामुळे किंवा वजन उचलल्याने छातीच्या स्नायूंवर ताण',
        'सर्दी, फुफ्फुसाचा संसर्ग, दमा किंवा धूळ अॅलर्जी',
        'हृदयाशी संबंधित त्रास — छातीतील दाब कधीही दुर्लक्षित करू नका',
      ],
    },
    simpleCare: {
      en: [
        'Sit upright calmly and loosen tight clothing if discomfort is mild',
        'Avoid lying flat right after eating and stay away from smoke or dust',
        'If unsure whether chest pain is gas or heart-related, get checked by a doctor',
      ],
      hi: [
        'हल्का त्रास हो तो सीधे बैठें और तंग कपड़े ढीले करें',
        'खाने के तुरंत बाद न लेटें और धुएँ-धूल से दूर रहें',
        'अगर शक हो कि दर्द गैस का है या दिल का, तो तुरंत डॉक्टर से जाँच कराएँ',
      ],
      mr: [
        'कमी त्रास असल्यास शांतपणे सरळ बसा व घट्ट कपडे सैल करा',
        'जेवल्यानंतर लगेच आडवे होऊ नका, धूर-धुळीपासून दूर राहा',
        'त्रास गॅसचा आहे की हृदयाचा याची खात्री नसल्यास डॉक्टरांकडून तपासा',
      ],
    },
    seeDoctorWhen: {
      en: [
        'Heavy pressure, squeezing pain, or pain spreading to arm, jaw, or back (call 112 / 108 now)',
        'Trouble breathing, cold sweats, fainting, or bluish lips',
        'Coughing blood or lasting fever with chest pain',
      ],
      hi: [
        'छाती पर भारी दबाव, जकड़न, या हाथ/जबड़े/पीठ तक दर्द (तुरंत 112 / 108 कॉल करें)',
        'साँस फूलना, ठंडा पसीना, चक्कर या होंठ नीले पड़ना',
        'खांसी में खून या लगातार बुख़ार के साथ छाती दर्द',
      ],
      mr: [
        'छातीत जड दाब, आवळल्यासारख्या वेदना, किंवा हात/जबडा/पाठीकडे पसरणारे दुखणे (लगेच 112 / 108 कॉल करा)',
        'श्वास घेण्यास त्रास, थंड घाम, चक्कर किंवा ओठ निळसर होणे',
        'खोकल्यातून रक्त येणे किंवा तापासह छाती दुखणे',
      ],
    },
  },
  {
    id: 'back',
    focusId: 'spine_lumbar',
    organId: 'kidneys',
    label: { en: 'Back & Spine', hi: 'पीठ व कमर', mr: 'पाठ व कंबर' },
    hint: { en: 'Lower back ache, upper back tightness', hi: 'कमर दर्द, पीठ में खिंचाव', mr: 'कंबरदुखी, पाठ आखडणे' },
    possibleCauses: {
      en: [
        'Long sitting with slouched posture or soft mattress',
        'Lifting heavy objects with a bent back',
        'Muscle tightness or mild spinal joint strain',
        'Sometimes kidney-area pain (usually one side near the waist)',
      ],
      hi: [
        'गलत मुद्रा में लंबे समय तक बैठना या बहुत नरम गद्दा',
        'झुककर भारी सामान उठाना',
        'मांसपेशियों में खिंचाव या कमर के जोड़ों पर ज़ोर',
        'कभी-कभी कमर के किनारे गुर्दे (किडनी) से जुड़ा दर्द',
      ],
      mr: [
        'चुकीच्या पद्धतीने जास्त वेळ बसणे किंवा मऊ गादी',
        'वाकून जड वस्तू उचलणे',
        'स्नायूंवरील ताण किंवा मणक्याच्या सांध्याची दुखापत',
        'कधीकधी कमरेच्या एका बाजूला किडनीशी संबंधित दुखणे',
      ],
    },
    simpleCare: {
      en: [
        'Take short walking breaks every 45–60 minutes of sitting',
        'Apply a warm pad or ice wrap (whichever feels gentler)',
        'Bend at your knees — not your waist — when lifting',
      ],
      hi: [
        'लगातार बैठने पर हर 45–60 मिनट में थोड़ा टहलें',
        'कमर पर हल्की गर्म या ठंडी सिकाई करें',
        'सामान उठाते समय कमर नहीं, घुटने मोड़ें',
      ],
      mr: [
        'जास्त वेळ बसल्यास दर 45–60 मिनिटांनी थोडे चाला',
        'पाठीवर कोमट किंवा थंड शेक घ्या',
        'वस्तू उचलताना कंबर न वाकवता गुडघे वाकवा',
      ],
    },
    seeDoctorWhen: {
      en: [
        'Loss of bladder/bowel control, or numbness in legs/groin (emergency — call 112)',
        'Fever, burning urination, or severe pain on one side of back',
        'Pain after a fall, or leg weakness making walking hard',
      ],
      hi: [
        'पेशाब/शौच पर नियंत्रण खोना या पैरों में सुन्नपन (तुरंत 112 कॉल करें)',
        'बुख़ार, पेशाब में जलन या कमर के एक तरफ़ तेज़ दर्द',
        'गिरने के बाद दर्द या पैर में कमज़ोरी',
      ],
      mr: [
        'लघवी/शौचावर नियंत्रण नसणे किंवा पायात बधिरपणा (तात्काळ 112 कॉल करा)',
        'ताप, लघवीत जळजळ किंवा पाठीच्या एका बाजूला तीव्र वेदना',
        'पडल्यानंतरचा त्रास किंवा चालताना पाय कमकुवत वाटणे',
      ],
    },
  },
  {
    id: 'abdomen',
    focusId: 'stomach',
    organId: 'stomach',
    label: { en: 'Stomach & Belly', hi: 'पेट (उदर)', mr: 'पोट (उदर)' },
    hint: { en: 'Acidity, gas, cramps, nausea', hi: 'गैस, एसिडिटी, मरोड़, जी मिचलाना', mr: 'गॅस, अॅसिडिटी, पोटदुखी, मळमळ' },
    possibleCauses: {
      en: [
        'Indigestion, gas, acidity, or oily/spicy foods',
        'Mild stomach infection or unclean water/food',
        'Constipation from low fiber or low water intake',
        'Gallbladder, liver, pancreas, or appendix irritation',
      ],
      hi: [
        'अपच, गैस, एसिडिटी या तला-मसालेदार भोजन',
        'हल्का पेट संक्रमण या दूषित पानी/खाना',
        'कम पानी व कम फाइबर से कब्ज़',
        'पित्ताशय, लिवर, पैंक्रियास या अपेंडिक्स की समस्या',
      ],
      mr: [
        'अपचन, गॅस, अॅसिडिटी किंवा तेलकट-तिखट अन्न',
        'पोटाचा संसर्ग किंवा अशुद्ध पाणी/अन्न',
        'कमी पाणी व कमी फायबरमुळे बद्धकोष्ठता',
        'पित्ताशय, यकृत, स्वादुपिंड किंवा अपेंडिक्सचा त्रास',
      ],
    },
    simpleCare: {
      en: [
        'Sip clean water or oral rehydration (ORS) in small sips',
        'Eat simple soft food (like rice, banana, khichdi, curd) until settled',
        'Avoid painkillers on an empty stomach without a doctor’s advice',
      ],
      hi: [
        'साफ़ पानी या ओआरएस (ORS) धीरे-धीरे घूँट-घूँट पिएँ',
        'पेट शांत होने तक हल्का भोजन (खिचड़ी, केला, दही) लें',
        'बिना डॉक्टर से पूछे खाली पेट दर्द की दवा न लें',
      ],
      mr: [
        'स्वच्छ पाणी किंवा ओआरएस (ORS) थोडे-थोडे प्या',
        'आराम पडेपर्यंत हलका आहार (खिचडी, केळे, दही) घ्या',
        'डॉक्टरांच्या सल्ल्याशिवाय रिकाम्या पोटी वेदनाशामक गोळी घेऊ नका',
      ],
    },
    seeDoctorWhen: {
      en: [
        'Sharp, worsening pain — especially lower right side — or hard swollen belly',
        'Vomiting blood, black/bloody stool, or high fever',
        'Yellow eyes/skin, or unable to keep fluids down',
      ],
      hi: [
        'तेज़ बढ़ता दर्द — खासकर दाएँ निचले पेट में — या पेट सख्त/फूला लगना',
        'उल्टी या शौच में खून, काला मल, या तेज़ बुख़ार',
        'आँख/त्वचा पीली पड़ना या पानी भी न टिकना',
      ],
      mr: [
        'तीव्र वाढणारी पोटदुखी (विशेषतः उजव्या खालच्या भागात) किंवा पोट कडक/फुगलेले होणे',
        'उलटी किंवा शौचातून रक्त, काळा मल किंवा जास्त ताप',
        'डोळे/त्वचा पिवळी पडणे किंवा पाणीही न पचणे',
      ],
    },
  },
  {
    id: 'pelvis',
    focusId: 'bladder',
    organId: 'bladder',
    label: { en: 'Hip, Lower Belly & Urine', hi: 'कूल्हा, निचला पेट व पेशाब', mr: 'कंबर, ओटीपोट व लघवी' },
    hint: { en: 'Burning urine, hip ache, lower belly cramps', hi: 'पेशाब में जलन, कूल्हे में दर्द, निचले पेट में मरोड़', mr: 'लघवीत जळजळ, खुब्यात दुखणे, ओटीपोटात वेदना' },
    possibleCauses: {
      en: [
        'Drinking too little water causing concentrated urine',
        'Urinary infection (burning or frequent urge to pee)',
        'Hip joint stiffness or muscle strain',
        'Period cramps or reproductive-area discomfort',
      ],
      hi: [
        'कम पानी पीने से पेशाब में जलन या गाढ़ा रंग',
        'मूत्र संक्रमण (बार-बार या जलन के साथ पेशाब)',
        'कूल्हे के जोड़ में अकड़न या मांसपेशी खिंचाव',
        'मासिक धर्म की मरोड़ या प्रजनन क्षेत्र में तकलीफ़',
      ],
      mr: [
        'कमी पाणी प्यायल्याने लघवी गडद किंवा जळजळ होणे',
        'लघवीचा संसर्ग (वारंवार किंवा जळजळीसह लघवी)',
        'खुब्याच्या सांध्यात ताण किंवा कडकपणा',
        'मासिक पाळीतील पोटदुखी किंवा ओटीपोटातील अस्वस्थता',
      ],
    },
    simpleCare: {
      en: [
        'Drink steady water throughout the day if you do not have fluid limits',
        'Do not hold urine for long hours',
        'A warm pack on the lower belly can soothe mild cramps',
      ],
      hi: [
        'यदि डॉक्टर ने मना न किया हो तो दिन भर साफ़ पानी पिएँ',
        'पेशाब को ज़्यादा देर रोककर न रखें',
        'हल्की मरोड़ में निचले पेट पर हल्की गर्म सिकाई करें',
      ],
      mr: [
        'डॉक्टरांनी पाण्यावर निर्बंध घातले नसतील तर भरपूर स्वच्छ पाणी प्या',
        'लघवी जास्त वेळ रोखून धरू नका',
        'हलक्या कळा असल्यास ओटीपोटावर कोमट शेक घ्या',
      ],
    },
    seeDoctorWhen: {
      en: [
        'Blood in urine, high fever, chills, or severe back-side pain',
        'Unable to pass urine at all (urgent care)',
        'Severe lower-belly pain during pregnancy or sudden fainting',
      ],
      hi: [
        'पेशाब में खून, तेज़ बुख़ार, कंपकंपी या कमर में तेज़ दर्द',
        'बिल्कुल पेशाब न आ पाना (तुरंत अस्पताल जाएँ)',
        'गर्भावस्था में तेज़ दर्द या अचानक चक्कर आना',
      ],
      mr: [
        'लघवीत रक्त, जास्त ताप, थंडी वाजणे किंवा पाठीत तीव्र दुखणे',
        'लघवी अजिबात न होणे (तात्काळ तपासणी)',
        'गरोदरपणात तीव्र ओटीपोटदुखी किंवा अचानक चक्कर येणे',
      ],
    },
  },
  {
    id: 'upper_limbs',
    focusId: 'hand_l',
    organId: 'heart',
    label: { en: 'Arms, Wrists & Hands', hi: 'कंधा, बाजू, कलाई व हाथ', mr: 'खांदा, हात, मनगट व बोटे' },
    hint: { en: 'Shoulder ache, wrist strain, hand/finger stiffness', hi: 'कंधे, कोहनी, कलाई या उंगलियों में दर्द', mr: 'खांदा, कोपर, मनगट किंवा बोटे दुखणे' },
    possibleCauses: {
      en: [
        'Overuse from typing, cooking, washing, or carrying heavy bags',
        'Sleeping awkwardly on one shoulder or arm',
        'Mild sprain, tendon soreness, or joint wear',
        'Rarely, left arm pain along with chest pressure signals heart strain',
      ],
      hi: [
        'लिखने, टाइपिंग, घरेलू काम या भारी थैला उठाने से ज़्यादा ज़ोर',
        'एक कंधे पर गलत ढंग से सोना',
        'हल्की मोच, टेंडन खिंचाव या जोड़ों में घिसाव',
        'छाती के दबाव के साथ बाएँ हाथ का दर्द हृदय संकेत हो सकता है',
      ],
      mr: [
        'टायपिंग, स्वयंपाक, धुणे किंवा जड पिशव्या उचलण्याचा ताण',
        'एकाच खांद्यावर चुकीच्या पद्धतीने झोपणे',
        'हलके मुरगळणे, टेंडन ताण किंवा सांधेदुखी',
        'छातीतील दाबासह डाव्या हाताचे दुखणे हृदयाचा इशारा असू शकतो',
      ],
    },
    simpleCare: {
      en: [
        'Rest the sore arm/wrist and take short stretch breaks during hand work',
        'Use a cool pack wrapped in cloth for fresh swelling or warmth for stiffness',
        'Avoid forcing painful bending or heavy lifting for a couple of days',
      ],
      hi: [
        'दर्द वाले हाथ/कलाई को आराम दें और काम के बीच छोटे ब्रेक लें',
        'नई सूजन पर कपड़े में ठंडी सिकाई व अकड़न पर हल्की गर्म सिकाई करें',
        'दो दिन तक भारी उठाने से बचें',
      ],
      mr: [
        'दुखणाऱ्या हाताला/मनगटाला आराम द्या आणि कामात लहान विश्रांती घ्या',
        'नव्या सुजेवर कापडातून थंड शेक व आखडल्यास कोमट शेक द्या',
        'काही दिवस जड उचलणे टाळा',
      ],
    },
    seeDoctorWhen: {
      en: [
        'Left arm pain together with chest pressure, sweating, or breathlessness (call 112)',
        'Arm suddenly feels weak/numb, or looks bent/deformed after a fall',
        'Hot, red, very swollen joint or inability to grip objects',
      ],
      hi: [
        'बाएँ हाथ का दर्द + छाती में दबाव, पसीना या साँस फूलना (112 कॉल करें)',
        'हाथ अचानक सुन्न/कमज़ोर होना या गिरने के बाद टेढ़ा दिखना',
        'गर्म, लाल, बहुत सूजा जोड़ या पकड़ने में असमर्थता',
      ],
      mr: [
        'डाव्या हातातील दुखणे + छातीत दाब, घाम किंवा धाप लागणे (112 कॉल करा)',
        'हात अचानक बधिर/कमकुवत होणे किंवा पडल्यानंतर वाकडा दिसणे',
        'गरम, लाल, खूप सुजलेला सांधा किंवा वस्तू न पकडता येणे',
      ],
    },
  },
  {
    id: 'lower_limbs',
    focusId: 'foot_l',
    organId: 'heart',
    label: { en: 'Legs, Knees, Ankles & Feet', hi: 'पैर, घुटने, टखने व पाँव', mr: 'पाय, गुडघे, घोटे व पावले' },
    hint: { en: 'Knee pain, calf cramps, heel/foot/toe ache', hi: 'घुटने, पिंडली, एड़ी, तलुवे या उंगलियों में दर्द', mr: 'गुडघेदुखी, पोटरी, टाच, पाऊल किंवा बोटे दुखणे' },
    possibleCauses: {
      en: [
        'Standing or walking long hours, especially in thin or tight shoes',
        'Muscle cramps from tiredness or low water/minerals',
        'Knee or ankle strain from stairs, sports, or uneven steps',
        'Heel/arch soreness, flat feet, or joint wear with age',
      ],
      hi: [
        'लंबे समय तक खड़ा रहना या चलना, खासकर सख्त/तंग जूते पहनना',
        'थकान या कम पानी से पिंडलियों में ऐंठन',
        'सीढ़ी, खेल या असमतल रास्ते से घुटने/टखने पर ज़ोर',
        'एड़ी/तलुवे का खिंचाव या उम्र के साथ जोड़ों में घिसाव',
      ],
      mr: [
        'जास्त वेळ उभे राहणे किंवा चालणे, किंवा घट्ट/कडक चपला',
        'थकवा किंवा कमी पाण्यामुळे पोटरीत गोळे येणे',
        'जिना, खेळ किंवा अडखळल्याने गुडघा/घोट्यावर ताण',
        'टाच/तळपायाचा ताण किंवा वयानुसार सांध्यांची झीज',
      ],
    },
    simpleCare: {
      en: [
        'Rest your feet raised on a pillow if mildly tired or puffy',
        'Wear soft, supportive footwear instead of hard flat soles',
        'Gently stretch your calf and apply a cool pack after a minor twist',
      ],
      hi: [
        'हल्की थकान या सूजन होने पर पैर तकिए पर ऊपर रखकर आराम करें',
        'सख्त चपलों की बजाय नरम व आरामदायक जूते पहनें',
        'हल्की मोच के बाद आराम दें व ठंडी सिकाई करें',
      ],
      mr: [
        'पाय थकल्यास किंवा हलकी सूज असल्यास उशीवर उंच ठेवून विश्रांती घ्या',
        'कडक चपलांऐवजी मऊ व आधार देणारी पादत्राणे वापरा',
        'हलका मुरगळा असल्यास आराम देऊन थंड शेक घ्या',
      ],
    },
    seeDoctorWhen: {
      en: [
        'One leg becomes suddenly swollen, warm, red, and painful (urgent check)',
        'Cannot stand or put weight on the leg/foot after a fall or twist',
        'Cold, pale, or numb foot/toes, or spreading wound swelling',
      ],
      hi: [
        'एक पैर अचानक सूजा, गर्म, लाल और दर्द वाला हो जाए (तुरंत जाँच)',
        'गिरने या मुड़ने के बाद पैर पर वजन न रख पाना',
        'पाँव/उंगलियाँ ठंडी, पीली या सुन्न पड़ना, या घाव में सूजन बढ़ना',
      ],
      mr: [
        'एकच पाय अचानक सुजलेला, गरम, लाल व दुखरा होणे (तात्काळ तपासणी)',
        'पडल्यानंतर किंवा मुरगळल्यानंतर पायावर वजन न देता येणे',
        'पाऊल/बोटे थंड, फिकट किंवा बधिर होणे, किंवा जखमेत सूज वाढणे',
      ],
    },
  },
];

export const PAIN_FEELINGS: Array<{ id: string; label: LocalizedText }> = [
  { id: 'aching', label: { en: 'Aching / Dull', hi: 'हल्का लगातार दर्द', mr: 'मंद व सतत दुखणे' } },
  { id: 'sharp', label: { en: 'Sharp', hi: 'तेज़ चुभन जैसा', mr: 'तीव्र / बोचणारे' } },
  { id: 'burning', label: { en: 'Burning', hi: 'जलन', mr: 'जळजळ' } },
  { id: 'tight', label: { en: 'Heavy / Tight', hi: 'भारीपन / जकड़न', mr: 'जडपणा / आवळल्यासारखे' } },
  { id: 'stiff', label: { en: 'Stiff', hi: 'अकड़न', mr: 'आखडणे / ताठपणा' } },
  { id: 'swollen', label: { en: 'Swollen', hi: 'सूजन', mr: 'सूज' } },
  { id: 'tingling', label: { en: 'Tingling / Numb', hi: 'झुनझुनी / सुन्नपन', mr: 'मुंग्या / बधिरपणा' } },
  { id: 'sore', label: { en: 'Sore / Tender', hi: 'छूने पर दर्द', mr: 'हात लावल्यावर दुखणे' } },
];

export const PAIN_DURATIONS: Array<{ id: string; label: LocalizedText }> = [
  { id: 'today', label: { en: 'Just started today', hi: 'आज ही शुरू हुआ', mr: 'आजच सुरू झाले' } },
  { id: '2_3_days', label: { en: '2–3 days', hi: '2–3 दिन', mr: '2–3 दिवस' } },
  { id: 'week', label: { en: 'About a week', hi: 'लगभग 1 हफ़्ता', mr: 'सुमारे 1 आठवडा' } },
  { id: 'long', label: { en: 'More than a week', hi: '1 हफ़्ते से ज़्यादा', mr: '1 आठवड्यापेक्षा जास्त' } },
  { id: 'recurring', label: { en: 'Comes and goes', hi: 'आता-जाता रहता है', mr: 'येऊन-जाऊन राहते' } },
];

export const ASSOCIATED_SYMPTOMS: Array<{ id: string; label: LocalizedText; redFlagText?: string }> = [
  { id: 'none', label: { en: 'None of these', hi: 'इनमें से कोई नहीं', mr: 'यापैकी काही नाही' } },
  { id: 'fever', label: { en: 'Fever', hi: 'बुख़ार', mr: 'ताप' } },
  { id: 'breath', label: { en: 'Short of breath', hi: 'साँस फूलना', mr: 'धाप लागणे' }, redFlagText: 'cannot breathe' },
  { id: 'dizzy', label: { en: 'Dizziness', hi: 'चक्कर आना', mr: 'चक्कर येणे' } },
  { id: 'nausea', label: { en: 'Nausea / Vomiting', hi: 'जी मिचलाना / उल्टी', mr: 'मळमळ / उलटी' } },
  { id: 'move', label: { en: 'Hard to move', hi: 'हिलने में दिक्कत', mr: 'हालचालीस त्रास' } },
  { id: 'bleed', label: { en: 'Bleeding', hi: 'खून आना', mr: 'रक्तस्राव' }, redFlagText: 'severe bleeding' },
  { id: 'pressure', label: { en: 'Spreading pressure', hi: 'दबाव फैलना', mr: 'दाब पसरणे' }, redFlagText: 'chest pressure' },
];

const EXTRA_MEDICAL_NAMES: Record<string, string> = {
  thyroid: 'Glandula thyroidea (Thyroid)',
  ear_region: 'Auris externa, media et interna',
  nose_region: 'Cavum nasi (Nasal cavity)',
  heel_bone: 'Calcaneus',
  foot_arches: 'Arcus pedis / Plantar fascia',
  toe_bones: 'Phalanges pedis',
  finger_bones: 'Phalanges & Metacarpalia',
  knee_tendons: 'Ligamenta & Tendines genus',
};

export function getMedicalLabel(structureId: string, fallbackNameEn: string): string {
  if (EXTRA_MEDICAL_NAMES[structureId]) return EXTRA_MEDICAL_NAMES[structureId];
  return ANATOMY_BY_KEY[structureId]?.label || fallbackNameEn;
}
