import { AffordableFoodItem } from './types';

export const AGE_GROUPS = ['Child (2-12)', 'Teen (13-17)', 'Adult (18-59)', 'Senior (60+)'];
export const DIET_PREFS = ['Vegetarian', 'Eggetarian', 'Non-Vegetarian'];
export const MEAL_TYPES = ['Breakfast', 'Lunch', 'Snack', 'Dinner'];
export const RELATIONSHIPS = ['Child', 'Spouse', 'Mother', 'Father', 'Grandparent', 'Sibling', 'Other'];

export const AFFORDABLE_FOODS: AffordableFoodItem[] = [
  {
    id: 'dal',
    name: { en: 'Dal (Lentils)', hi: 'दाल', mr: 'डाळ / वरण' },
    keyNutrients: { en: 'Protein, iron, folate, fiber', hi: 'प्रोटीन, आयरन, फोलेट, फाइबर', mr: 'प्रथिने, लोह, फोलेट, फायबर' },
    whyHelpful: {
      en: 'Builds strength, repairs muscles, and keeps you full longer.',
      hi: 'शरीर की ताकत और मांसपेशियों को मज़बूत रखती है।',
      mr: 'शरीराला ताकद देते आणि पोट भरलेले ठेवते.',
    },
    simpleMealIdea: {
      en: 'Toor/moong dal with roti/rice + squeeze of lemon (helps absorb iron).',
      hi: 'रोटी/चावल के साथ दाल और थोड़ा नींबू (आयरन बेहतर पचता है)।',
      mr: 'भाकरी/भातासोबत वरण आणि थोडे लिंबू.',
    },
    bestFor: { en: 'All ages', hi: 'सभी उम्र', mr: 'सर्व वयोगट' },
    categoryTag: { en: 'Protein', hi: 'प्रोटीन', mr: 'प्रथिने' },
  },
  {
    id: 'chana',
    name: { en: 'Chana (Chickpeas)', hi: 'चना / काबुली चना', mr: 'हरभरा / चणा' },
    keyNutrients: { en: 'Protein, fiber, iron, slow energy', hi: 'प्रोटीन, फाइबर, आयरन, स्थिर ऊर्जा', mr: 'प्रथिने, फायबर, लोह' },
    whyHelpful: {
      en: 'Gives steady energy without sugar spikes and supports digestion.',
      hi: 'स्थिर ऊर्जा देता है और पाचन को सही रखता है।',
      mr: 'स्थिर ऊर्जा देते आणि पचन चांगले ठेवते.',
    },
    simpleMealIdea: {
      en: 'Roasted chana snack or boiled chana chaat with onion & tomato.',
      hi: 'भुने चने या प्याज़-टमाटर के साथ उबले चने की चाट।',
      mr: 'भाजलेले चणे किंवा कांदा-टोमॅटो घालून चण्याची उसळ.',
    },
    bestFor: { en: 'Kids, teens & adults', hi: 'बच्चे, किशोर व वयस्क', mr: 'मुले व प्रौढ' },
    categoryTag: { en: 'Energy & Fiber', hi: 'ऊर्जा व फाइबर', mr: 'ऊर्जा व फायबर' },
  },
  {
    id: 'sprouts',
    name: { en: 'Sprouts (Moong / Matki)', hi: 'अंकुरित मूंग / मटकी', mr: 'मोड आलेले मूग / मटकी' },
    keyNutrients: { en: 'Protein, vitamins B & C, fiber', hi: 'प्रोटीन, विटामिन B व C, फाइबर', mr: 'प्रथिने, जीवनसत्त्वे B व C' },
    whyHelpful: {
      en: 'Easy to digest nutrients at almost zero extra cost.',
      hi: 'कम खर्च में आसानी से पचने वाले पोषक तत्व।',
      mr: 'कमी खर्चात सहज मिळणारे पोषक घटक.',
    },
    simpleMealIdea: {
      en: 'Lightly steamed sprouts with cucumber & tomato (safer for kids & seniors).',
      hi: 'हल्के उबले अंकुरित मूंग खीरा और टमाटर के साथ।',
      mr: 'हलके वाफवलेले मोड आलेले मूग काकडी-टोमॅटोसोबत.',
    },
    bestFor: { en: 'Teens, adults & seniors', hi: 'किशोर, वयस्क व वरिष्ठ', mr: 'किशोर व ज्येष्ठ' },
    categoryTag: { en: 'Vitamins', hi: 'विटामिन', mr: 'जीवनसत्त्वे' },
  },
  {
    id: 'seasonal_veg',
    name: { en: 'Seasonal Vegetables', hi: 'मौसमी सब्ज़ियाँ (पालक, लौकी)', mr: 'हंगामी भाज्या (पालक, दुधी)' },
    keyNutrients: { en: 'Vitamins, minerals, water, fiber', hi: 'विटामिन, खनिज, पानी, फाइबर', mr: 'जीवनसत्त्वे, खनिजे, फायबर' },
    whyHelpful: {
      en: 'Supports eyes, blood health, and regular digestion daily.',
      hi: 'आँखों, खून और नियमित पाचन को सहारा देती हैं।',
      mr: 'डोळे, रक्त आणि पचनासाठी उत्तम.',
    },
    simpleMealIdea: {
      en: 'Fresh local market sabzi in season — cheaper and richer in nutrients.',
      hi: 'ताज़ी मौसमी सब्ज़ी — सस्ती भी और पौष्टिक भी।',
      mr: 'ताजी हंगामी भाजी — स्वस्त व पौष्टिक.',
    },
    bestFor: { en: 'All ages', hi: 'सभी उम्र', mr: 'सर्व वयोगट' },
    categoryTag: { en: 'Daily Shield', hi: 'दैनिक सुरक्षा', mr: 'संरक्षण' },
  },
  {
    id: 'local_fruits',
    name: { en: 'Local Fruits (Guava, Banana, Papaya)', hi: 'स्थानीय फल (अमरूद, केला, पपीता)', mr: 'स्थानिक फळे (पेरू, केळी, पपई)' },
    keyNutrients: { en: 'Vitamin C, potassium, fiber', hi: 'विटामिन C, पोटैशियम, फाइबर', mr: 'जीवनसत्त्व C, फायबर' },
    whyHelpful: {
      en: 'Whole fruits beat costly packaged juices and keep healthy fiber.',
      hi: 'पैकेट जूस के बजाय ताज़ा फल कहीं बेहतर व सस्ते हैं।',
      mr: 'पॅक ज्यूसपेक्षा ताजी फळे अधिक चांगली व स्वस्त.',
    },
    simpleMealIdea: {
      en: 'One seasonal whole fruit every day as a mid-morning snack.',
      hi: 'रोज़ सुबह एक ताज़ा मौसमी फल खाएँ।',
      mr: 'रोज सकाळी एक ताजे हंगामी फळ खा.',
    },
    bestFor: { en: 'All ages', hi: 'सभी उम्र', mr: 'सर्व वयोगट' },
    categoryTag: { en: 'Immunity', hi: 'प्रतिरोधक', mr: 'प्रतिकारशक्ती' },
  },
  {
    id: 'ragi',
    name: { en: 'Ragi (Nachni)', hi: 'रागी / मडुआ', mr: 'नाचणी (रागी)' },
    keyNutrients: { en: 'Calcium, iron, fiber', hi: 'कैल्शियम, आयरन, फाइबर', mr: 'कॅल्शियम, लोह, फायबर' },
    whyHelpful: {
      en: 'Top budget grain for strong bones and teeth.',
      hi: 'मज़बूत हड्डियों और दाँतों के लिए सबसे किफ़ायती अनाज।',
      mr: 'मजबूत हाडे व दातांसाठी उत्तम स्वस्त धान्य.',
    },
    simpleMealIdea: {
      en: 'Warm ragi malt/porridge or soft nachni bhakri/dosa.',
      hi: 'रागी दलिया/माल्ट या नाचनी रोटी/डोसा।',
      mr: 'नाचणीची पेज किंवा मऊ भाकरी/डोसा.',
    },
    bestFor: { en: 'Kids & seniors', hi: 'बच्चे व वरिष्ठ', mr: 'मुले व ज्येष्ठ' },
    categoryTag: { en: 'Calcium', hi: 'कैल्शियम', mr: 'कॅल्शियम' },
  },
  {
    id: 'milk',
    name: { en: 'Milk (Doodh)', hi: 'दूध', mr: 'दूध' },
    keyNutrients: { en: 'Calcium, protein, vitamin B12', hi: 'कैल्शियम, प्रोटीन, B12', mr: 'कॅल्शियम, प्रथिने, B12' },
    whyHelpful: {
      en: 'Supports bone strength and adds easy vegetarian protein.',
      hi: 'हड्डियों को मज़बूत करता है और शाकाहारी प्रोटीन देता है।',
      mr: 'हाडे मजबूत करते व प्रथिने देते.',
    },
    simpleMealIdea: {
      en: 'Boiled toned milk with little or no added sugar.',
      hi: 'कम या बिना चीनी का उबला टोंड दूध।',
      mr: 'कमी साखरेचे उकळलेले टोन्ड दूध.',
    },
    bestFor: { en: 'Kids & seniors', hi: 'बच्चे व वरिष्ठ', mr: 'मुले व ज्येष्ठ' },
    categoryTag: { en: 'Bones', hi: 'हड्डियाँ', mr: 'हाडे' },
  },
  {
    id: 'curd',
    name: { en: 'Curd / Buttermilk (Dahi / Chaas)', hi: 'दही / छाछ', mr: 'दही / ताक' },
    keyNutrients: { en: 'Good bacteria, calcium, protein', hi: 'अच्छे बैक्टीरिया, कैल्शियम', mr: 'चांगले जिवाणू, कॅल्शियम' },
    whyHelpful: {
      en: 'Natural probiotic that keeps the stomach cool and calm.',
      hi: 'पेट को ठंडा और शांत रखने वाला प्राकृतिक प्रोबायोटिक।',
      mr: 'पचन शांत व थंड ठेवणारे नैसर्गिक अन्न.',
    },
    simpleMealIdea: {
      en: 'Fresh homemade curd at lunch or jeera chaas after meals.',
      hi: 'दोपहर में घर का ताज़ा दही या जीरा छाछ।',
      mr: 'जेवणात ताजे दही किंवा जिरे ताक.',
    },
    bestFor: { en: 'All ages', hi: 'सभी उम्र', mr: 'सर्व वयोगट' },
    categoryTag: { en: 'Gut Health', hi: 'पाचन', mr: 'पचन' },
  },
  {
    id: 'eggs',
    name: { en: 'Eggs (optional)', hi: 'अंडे (वैकल्पिक)', mr: 'अंडी (ऐच्छिक)' },
    keyNutrients: { en: 'Complete protein, B12, D, iron', hi: 'संपूर्ण प्रोटीन, B12, D, आयरन', mr: 'पूर्ण प्रथिने, B12, D, लोह' },
    whyHelpful: {
      en: 'Low-cost complete protein for families who eat eggs.',
      hi: 'अंडे खाने वाले परिवारों के लिए कम खर्च में पूर्ण प्रोटीन।',
      mr: 'अंडी खाणाऱ्यांसाठी स्वस्त पूर्ण प्रथिने.',
    },
    simpleMealIdea: {
      en: 'Boiled egg or veggie omelette. Vegetarian swap: dal + chana + curd.',
      hi: 'उबला अंडा। शाकाहारी विकल्प: दाल + चना + दही।',
      mr: 'उकडलेले अंडे. शाकाहारी पर्याय: डाळ + चणा + दही.',
    },
    bestFor: { en: 'Eggetarian / Non-Veg', hi: 'अंडा व मांसाहारी', mr: 'अंडी व मांसाहारी' },
    categoryTag: { en: 'Budget Protein', hi: 'सस्ता प्रोटीन', mr: 'स्वस्त प्रथिने' },
  },
];
