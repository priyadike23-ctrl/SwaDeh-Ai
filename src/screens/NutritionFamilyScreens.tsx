import React, { useMemo, useRef, useState } from 'react';
import {
  Camera,
  CheckCircle2,
  Loader2,
  Mic,
  Plus,
  ShieldCheck,
  Sparkles,
  Trash2,
  UserPlus,
  Users,
  Utensils,
} from 'lucide-react';
import { AFFORDABLE_FOODS, AGE_GROUPS, DIET_PREFS, MEAL_TYPES, RELATIONSHIPS } from '../data/nutritionData';
import { AppState, FamilyMember, MealLog, ScreenId, t } from '../data/types';
import { analyzeMealWithAi, MealAiEstimate } from '../services/aiClient';
import { startVoiceDictation } from '../services/speech';
import { Card, DisclaimerBanner, FieldLabel, inputCls, PrimaryBtn, SecondaryBtn } from '../components/Ui';

function estimateIndianMealNutrition(foodText: string) {
  const low = foodText.toLowerCase();
  let protein = 6;
  let carbs = 28;
  let fiber = 3;
  let cal = 190;
  const nutrients: string[] = [];

  if (/(dal|lentil|वरण|दाल|sambar|rajma|chole)/.test(low)) {
    protein += 9; carbs += 18; fiber += 5; cal += 140;
    nutrients.push('Protein', 'Iron', 'Folate');
  }
  if (/(chana|chickpea|चना|हरभरा|sprout|moong|matki|अंकुरित|मोड)/.test(low)) {
    protein += 8; carbs += 16; fiber += 5; cal += 120;
    nutrients.push('Protein', 'Fiber', 'B-Vitamins');
  }
  if (/(roti|chapati|bhakri|रोटी|भाकरी|rice|भात|चावल|poha|upma|idli|dosa|khichdi)/.test(low)) {
    protein += 4; carbs += 32; fiber += 3; cal += 170;
    nutrients.push('Energy', 'Carbs');
  }
  if (/(ragi|nachni|रागी|नाचणी)/.test(low)) {
    protein += 4; carbs += 26; fiber += 4; cal += 140;
    nutrients.push('Calcium', 'Iron');
  }
  if (/(palak|spinach|sabzi|veg|पालक|सब्ज़|भाजी|lauki|bhindi|gourd)/.test(low)) {
    protein += 2; carbs += 8; fiber += 4; cal += 60;
    nutrients.push('Vitamins', 'Fiber');
  }
  if (/(curd|dahi|chaas|buttermilk|दही|ताक|milk|doodh|दूध|paneer)/.test(low)) {
    protein += 6; carbs += 7; fiber += 0; cal += 95;
    nutrients.push('Calcium', 'Good bacteria');
  }
  if (/(egg|anda|अंडा|अंडी|omelette)/.test(low)) {
    protein += 7; carbs += 1; fiber += 0; cal += 80;
    nutrients.push('Complete Protein', 'B12');
  }
  if (/(fruit|banana|guava|papaya|apple|केला|अमरूद|पपीता|फळ|पेरू)/.test(low)) {
    protein += 1; carbs += 18; fiber += 3; cal += 75;
    nutrients.push('Vitamin C', 'Potassium');
  }

  const uniqueNutrients = Array.from(new Set(nutrients.length > 0 ? nutrients : ['Everyday Energy', 'Carbs']));
  const suggestions: string[] = [];
  if (protein < 14) suggestions.push('dal, roasted chana, curd, or boiled egg');
  if (fiber < 6) suggestions.push('seasonal sabzi or 1 local fruit (guava/papaya)');
  if (!uniqueNutrients.includes('Calcium')) suggestions.push('curd/buttermilk, milk, or ragi');

  return {
    estimatedProteinG: protein,
    estimatedCarbsG: carbs,
    estimatedFiberG: fiber,
    estimatedCalories: cal,
    nutrientsSummary: uniqueNutrients.join(', '),
    affordableSuggestions:
      suggestions.length > 0
        ? `To add more variety, consider pairing with ${suggestions.join(' + ')}.`
        : 'Nice everyday balance! A squeeze of lemon on dal helps absorb iron better.',
  };
}

export const NutritionScreen: React.FC<{
  state: AppState;
  today: string;
  onSelectFamilyMember: (id: string) => void;
  onSaveMeal: (meal: Omit<MealLog, 'id' | 'createdAt'>) => void;
  onDeleteMeal: (id: string) => void;
  onNavigate: (s: ScreenId) => void;
  onToast: (msg: string) => void;
}> = ({ state, today, onSelectFamilyMember, onSaveMeal, onDeleteMeal, onNavigate, onToast }) => {
  const { language: lang, familyMembers, selectedFamilyMemberId, mealLogs } = state;
  const [mealType, setMealType] = useState(MEAL_TYPES[1]);
  const [foodText, setFoodText] = useState('');
  const [sourceType, setSourceType] = useState<'TEXT' | 'VOICE' | 'PHOTO'>('TEXT');
  const [photoPreview, setPhotoPreview] = useState<string | null>(null);
  const [savedNotice, setSavedNotice] = useState(false);
  const [aiLoading, setAiLoading] = useState(false);
  const [aiMeal, setAiMeal] = useState<MealAiEstimate | null>(null);
  const fileRef = useRef<HTMLInputElement | null>(null);

  const activeMember = useMemo(
    () => familyMembers.find((m) => m.id === selectedFamilyMemberId) || null,
    [familyMembers, selectedFamilyMemberId]
  );

  const activeMemberName = useMemo(() => {
    if (!activeMember) return lang === 'HI' ? 'स्वयं' : lang === 'MR' ? 'स्वतः' : 'Self';
    return activeMember.name;
  }, [activeMember, lang]);

  const liveEstimate = useMemo(
    () => (foodText.trim().length > 2 ? estimateIndianMealNutrition(foodText) : null),
    [foodText]
  );

  const handlePhoto = (file: File) => {
    const reader = new FileReader();
    reader.onload = () => {
      setPhotoPreview(String(reader.result));
      setSourceType('PHOTO');
    };
    reader.readAsDataURL(file);
  };

  const handleVoice = () => {
    startVoiceDictation(
      lang,
      (txt) => {
        setFoodText((prev) => (prev ? `${prev}, ${txt}` : txt));
        setSourceType('VOICE');
      },
      (err) => onToast(err)
    );
  };

  const handleAnalyzeAi = async () => {
    if (!foodText.trim() && !photoPreview) {
      onToast(
        lang === 'HI' ? 'पहले भोजन लिखें या फ़ोटो जोड़ें।' : lang === 'MR' ? 'आधी जेवण लिहा किंवा फोटो जोडा.' : 'Enter what you ate or attach a meal photo first.'
      );
      return;
    }
    setAiLoading(true);
    const res = await analyzeMealWithAi({
      foodText,
      mealType,
      ageGroup: activeMember?.ageGroup || state.profile.ageGroup,
      dietPreference: activeMember?.dietPreference || 'Vegetarian',
      lang,
      imageDataUrl: photoPreview,
    });
    if (res.error || !res.data) {
      onToast(res.error || 'Unable to analyze meal right now.');
    } else {
      setAiMeal(res.data);
    }
    setAiLoading(false);
  };

  const handleSave = () => {
    if (!foodText.trim() && !photoPreview) {
      onToast(
        lang === 'HI' ? 'पहले भोजन का नाम लिखें या फ़ोटो चुनें।' : lang === 'MR' ? 'आधी जेवणाचे नाव लिहा किंवा फोटो निवडा.' : 'Enter what you ate or attach a meal photo first.'
      );
      return;
    }
    const text = foodText.trim() || aiMeal?.foodSummary || 'Home-cooked meal (photo attached)';
    const est = aiMeal
      ? {
          estimatedCalories: aiMeal.estimatedCalories,
          estimatedProteinG: aiMeal.estimatedProteinG,
          estimatedCarbsG: aiMeal.estimatedCarbsG,
          estimatedFiberG: aiMeal.estimatedFiberG,
          nutrientsSummary: aiMeal.nutrientsContained.join(', '),
          affordableSuggestions: aiMeal.affordableVarietySuggestions.join(' • '),
        }
      : estimateIndianMealNutrition(text);
    onSaveMeal({
      dateKey: today,
      mealType,
      familyMemberId: selectedFamilyMemberId,
      familyMemberName: activeMemberName,
      foodText: text,
      sourceType,
      ...est,
      aiExplanation:
        aiMeal?.safetyNote ||
        (lang === 'HI'
          ? 'यह एक अनुमानित जानकारी है। भोजन के लॉग से किसी बीमारी या कमी का निदान नहीं किया जाता।'
          : lang === 'MR'
          ? 'ही अंदाजित माहिती आहे. जेवणाच्या नोंदीवरून आजार किंवा कमतरतेचे निदान केले जात नाही.'
          : 'Rough estimate only — meal logs never diagnose deficiencies.'),
    });
    setFoodText('');
    setPhotoPreview(null);
    setAiMeal(null);
    setSourceType('TEXT');
    setSavedNotice(true);
    onToast(lang === 'HI' ? 'भोजन दर्ज हो गया।' : lang === 'MR' ? 'जेवण जतन झाले.' : 'Meal logged!');
  };

  return (
    <div className="screen-transition space-y-4 p-4 pb-6">
      <div className="flex items-center justify-between gap-2">
        <div>
          <h2 className="text-xl font-extrabold">
            {lang === 'HI' ? 'किफ़ायती भोजन और पोषण' : lang === 'MR' ? 'परवडणारे अन्न आणि पोषण' : 'Affordable Food Guide'}
          </h2>
          <p className="text-xs text-clinical-secondary dark:text-[#A8BDD8]">
            {lang === 'HI'
              ? 'दाल, चना, रागी, दही जैसे रोज़ के भारतीय भोजन की सरल जानकारी।'
              : lang === 'MR'
              ? 'डाळ, हरभरा, नाचणी, दही यांसारख्या घरच्या अन्नाची सोपी माहिती.'
              : 'Practical nutrition using everyday Indian kitchen staples.'}
          </p>
        </div>
        <button
          type="button"
          onClick={() => onNavigate('family')}
          className="touch-target shrink-0 rounded-full bg-brand-container px-3 text-xs font-bold text-brand-onContainer inline-flex items-center gap-1"
        >
          <Users className="h-3.5 w-3.5" /> {familyMembers.length + 1}
        </button>
      </div>

      {/* Member selector */}
      <div className="flex gap-2 overflow-x-auto no-scrollbar">
        <button
          type="button"
          onClick={() => onSelectFamilyMember('')}
          className={`min-h-[40px] shrink-0 rounded-full border px-3.5 text-xs font-bold ${
            !selectedFamilyMemberId ? 'border-brand bg-brand text-white' : 'border-clinical-outlineVariant bg-white dark:border-[#223550] dark:bg-[#111E30]'
          }`}
        >
          {lang === 'HI' ? 'स्वयं' : lang === 'MR' ? 'स्वतः' : 'Self'}
        </button>
        {familyMembers.map((m) => (
          <button
            key={m.id}
            type="button"
            onClick={() => onSelectFamilyMember(m.id)}
            className={`min-h-[40px] shrink-0 rounded-full border px-3.5 text-xs font-bold ${
              selectedFamilyMemberId === m.id ? 'border-brand bg-brand text-white' : 'border-clinical-outlineVariant bg-white dark:border-[#223550] dark:bg-[#111E30]'
            }`}
          >
            {m.name}
          </button>
        ))}
      </div>

      {/* Meal Logger */}
      <Card className="space-y-3">
        <div className="flex items-center gap-2 font-bold text-sm">
          <Utensils className="h-4 w-4 text-amber-brand" />
          {lang === 'HI' ? `${activeMemberName} का भोजन लिखें` : lang === 'MR' ? `${activeMemberName} चे जेवण नोंदवा` : `Log meal for ${activeMemberName}`}
        </div>
        <div className="flex gap-1.5 overflow-x-auto no-scrollbar">
          {MEAL_TYPES.map((mt) => (
            <button
              key={mt}
              type="button"
              onClick={() => setMealType(mt)}
              className={`min-h-[36px] shrink-0 rounded-full border px-3 text-xs font-semibold ${
                mealType === mt ? 'border-brand bg-brand-container text-brand-onContainer' : 'border-clinical-outlineVariant bg-clinical-variant/50 dark:border-[#223550] dark:bg-[#1A2A42]'
              }`}
            >
              {mt}
            </button>
          ))}
        </div>

        <input
          ref={fileRef}
          type="file"
          accept="image/*"
          capture="environment"
          className="hidden"
          onChange={(e) => {
            const f = e.target.files?.[0];
            if (f) handlePhoto(f);
          }}
        />
        <textarea
          rows={2}
          value={foodText}
          onChange={(e) => {
            setFoodText(e.target.value);
            setSavedNotice(false);
          }}
          placeholder={
            lang === 'HI'
              ? 'जैसे: 2 रोटी, मूंग दाल, पालक सब्ज़ी, दही'
              : lang === 'MR'
              ? 'उदा.: 2 पोळी, वरण, पालक भाजी, दही'
              : 'e.g., 2 roti, moong dal, palak sabzi, fresh curd'
          }
          className={inputCls}
        />
        <div className="grid grid-cols-2 gap-2">
          <SecondaryBtn type="button" onClick={handleVoice}>
            <Mic className="h-4 w-4 text-brand" /> {lang === 'HI' ? 'बोलकर लिखें' : lang === 'MR' ? 'बोलून लिहा' : 'Speak Meal'}
          </SecondaryBtn>
          <SecondaryBtn type="button" onClick={() => fileRef.current?.click()}>
            <Camera className="h-4 w-4 text-brand" /> {lang === 'HI' ? 'फ़ोटो जोड़ें' : lang === 'MR' ? 'फोटो जोडा' : 'Meal Photo'}
          </SecondaryBtn>
        </div>

        {photoPreview && (
          <div className="flex items-center gap-3 rounded-xl bg-clinical-variant/60 p-2 dark:bg-[#1A2A42]">
            <img src={photoPreview} alt="Meal preview" className="h-14 w-14 rounded-lg object-cover" />
            <span className="text-xs font-semibold">{lang === 'HI' ? 'भोजन की फ़ोटो जुड़ी' : lang === 'MR' ? 'जेवणाचा फोटो जोडला' : 'Photo attached'}</span>
          </div>
        )}

        {liveEstimate && (
          <div className="rounded-xl bg-mint-container/55 p-3 text-xs space-y-1 dark:bg-[#0E4530]/50">
            <div className="font-bold flex items-center gap-1.5">
              <Sparkles className="h-3.5 w-3.5 text-mint-brand" />
              {lang === 'HI' ? 'अनुमानित पोषण (निदान नहीं)' : lang === 'MR' ? 'अंदाजित पोषण (निदान नाही)' : 'Rough Estimate (not a diagnosis)'}
            </div>
            <div className="font-semibold">
              ~{liveEstimate.estimatedCalories} kcal • {liveEstimate.estimatedProteinG}g protein • {liveEstimate.estimatedFiberG}g fiber
            </div>
            <p>{liveEstimate.nutrientsSummary}</p>
            <p className="opacity-85">{liveEstimate.affordableSuggestions}</p>
          </div>
        )}

        {aiMeal && (
          <div className="rounded-xl bg-brand-container/55 p-3 text-xs space-y-1.5 dark:bg-[#143568]/50">
            <div className="font-bold flex items-center gap-1.5 text-brand dark:text-[#8AB4FF]">
              <Sparkles className="h-3.5 w-3.5" /> {aiMeal.foodSummary}
            </div>
            <div className="font-semibold">
              ~{aiMeal.estimatedCalories} kcal • {aiMeal.estimatedProteinG}g protein • {aiMeal.estimatedCarbsG}g carbs • {aiMeal.estimatedFiberG}g fiber
            </div>
            {aiMeal.nutrientsContained.length > 0 && <p>{aiMeal.nutrientsContained.join(', ')}</p>}
            {aiMeal.affordableVarietySuggestions.length > 0 && (
              <ul className="space-y-0.5 opacity-90">
                {aiMeal.affordableVarietySuggestions.map((s) => <li key={s}>• {s}</li>)}
              </ul>
            )}
            {aiMeal.ageNote && <p className="opacity-85 italic">{aiMeal.ageNote}</p>}
          </div>
        )}

        <div className="grid grid-cols-2 gap-2">
          <SecondaryBtn type="button" onClick={handleAnalyzeAi} disabled={aiLoading}>
            {aiLoading ? <Loader2 className="h-4 w-4 animate-spin text-brand" /> : <Sparkles className="h-4 w-4 text-brand" />}
            {lang === 'HI' ? 'AI विश्लेषण' : lang === 'MR' ? 'AI विश्लेषण' : 'Analyze with AI'}
          </SecondaryBtn>
          <PrimaryBtn type="button" onClick={handleSave}>
            {savedNotice ? <CheckCircle2 className="h-4 w-4" /> : <Plus className="h-4 w-4" />}
            {lang === 'HI' ? 'भोजन सहेजें' : lang === 'MR' ? 'जेवण जतन करा' : 'Save Meal'}
          </PrimaryBtn>
        </div>
      </Card>

      {/* Affordable Care Banner */}
      <Card tone="blue">
        <div className="flex items-start gap-2.5 text-xs leading-relaxed">
          <ShieldCheck className="h-4 w-4 shrink-0 text-brand mt-0.5" />
          <div>
            <strong>{lang === 'HI' ? 'किफ़ायती देखभाल टिप:' : lang === 'MR' ? 'परवडणारी काळजी टीप:' : 'Budget-Friendly Care Tip:'}</strong>{' '}
            {lang === 'HI'
              ? 'महंगे सप्लीमेंट की जगह रोज़ के घर के भोजन को प्राथमिकता दें। ज़रूरत पड़ने पर नज़दीकी PHC या जन औषधि केंद्र से सलाह लें।'
              : lang === 'MR'
              ? 'महागड्या सप्लीमेंट्सपेक्षा घरचे ताजे अन्न वापरा. गरज भासल्यास जवळचे PHC किंवा जन औषधी केंद्र पहा.'
              : 'Whole home foods usually beat costly imported supplements. For affordable tests or generic medicines, check your nearby PHC or Jan Aushadhi Kendra.'}
          </div>
        </div>
      </Card>

      {/* 9 Everyday Indian Staples */}
      <div className="space-y-2.5">
        <h3 className="text-base font-extrabold">
          {lang === 'HI' ? '9 सस्ते और पौष्टिक भारतीय खाद्य पदार्थ' : lang === 'MR' ? '9 स्वस्त आणि पौष्टिक भारतीय पदार्थ' : '9 Affordable Everyday Indian Foods'}
        </h3>
        {AFFORDABLE_FOODS.map((food) => (
          <Card key={food.id} className="space-y-1.5">
            <div className="flex items-center justify-between gap-2">
              <h4 className="text-sm font-extrabold">{t(food.name, lang)}</h4>
              <span className="rounded-full bg-mint-container px-2.5 py-0.5 text-[10px] font-bold text-mint-onContainer">
                {t(food.categoryTag, lang)}
              </span>
            </div>
            <p className="text-xs font-semibold text-brand dark:text-[#8AB4FF]">{t(food.keyNutrients, lang)}</p>
            <p className="text-xs text-clinical-secondary dark:text-[#A8BDD8]">{t(food.whyHelpful, lang)}</p>
            <div className="rounded-xl bg-clinical-variant/60 px-3 py-2 text-xs dark:bg-[#1A2A42]">
              <strong>{lang === 'HI' ? 'आसान तरीक़ा:' : lang === 'MR' ? 'सोपा उपाय:' : 'Easy idea:'}</strong> {t(food.simpleMealIdea, lang)}
            </div>
          </Card>
        ))}
      </div>

      {/* Saved meal logs */}
      {mealLogs.length > 0 && (
        <div className="space-y-2">
          <h3 className="text-sm font-extrabold">
            {lang === 'HI' ? 'सहेजे गए भोजन रिकॉर्ड' : lang === 'MR' ? 'जतन केलेल्या जेवणाच्या नोंदी' : 'Saved Meal Logs'} ({mealLogs.length})
          </h3>
          {mealLogs.map((ml) => (
            <Card key={ml.id} className="flex items-start justify-between gap-2">
              <div className="text-xs space-y-0.5">
                <div className="font-bold">{ml.mealType} • {ml.familyMemberName} • {ml.dateKey}</div>
                <div className="text-sm font-semibold">{ml.foodText}</div>
                <div className="text-clinical-secondary dark:text-[#A8BDD8]">~{ml.estimatedCalories} kcal • {ml.estimatedProteinG}g protein • {ml.nutrientsSummary}</div>
              </div>
              <button
                type="button"
                onClick={() => onDeleteMeal(ml.id)}
                aria-label="Delete meal log"
                className="touch-target flex items-center justify-center rounded-lg text-emergency-brand"
              >
                <Trash2 className="h-4 w-4" />
              </button>
            </Card>
          ))}
        </div>
      )}

      <DisclaimerBanner lang={lang} />
    </div>
  );
};

export const FamilyProfilesScreen: React.FC<{
  state: AppState;
  onSelectFamilyMember: (id: string) => void;
  onAddFamilyMember: (m: Omit<FamilyMember, 'id' | 'createdAt'>) => void;
  onDeleteFamilyMember: (id: string) => void;
  onToast: (msg: string) => void;
}> = ({ state, onSelectFamilyMember, onAddFamilyMember, onDeleteFamilyMember, onToast }) => {
  const { language: lang, familyMembers, selectedFamilyMemberId } = state;
  const [name, setName] = useState('');
  const [relationship, setRelationship] = useState(RELATIONSHIPS[2]);
  const [ageGroup, setAgeGroup] = useState(AGE_GROUPS[2]);
  const [dietPreference, setDietPreference] = useState(DIET_PREFS[0]);
  const [notes, setNotes] = useState('');
  const [consent, setConsent] = useState(false);

  const handleAdd = (e: React.FormEvent) => {
    e.preventDefault();
    if (!name.trim()) {
      onToast(lang === 'HI' ? 'सदस्य का नाम लिखें।' : lang === 'MR' ? 'सदस्याचे नाव लिहा.' : 'Please enter a name.');
      return;
    }
    if (!consent) {
      onToast(
        lang === 'HI' ? 'कृपया अनुमति बॉक्स पर टिक करें।' : lang === 'MR' ? 'कृपया संमती बॉक्सवर टिक करा.' : 'Please confirm consent to store this profile.'
      );
      return;
    }
    onAddFamilyMember({
      name: name.trim(),
      relationship,
      ageGroup,
      dietPreference,
      notes: notes.trim(),
      consentConfirmed: true,
    });
    setName('');
    setNotes('');
    setConsent(false);
    onToast(lang === 'HI' ? 'परिवार सदस्य जोड़ा गया।' : lang === 'MR' ? 'सदस्य जोडला गेला.' : 'Family profile added!');
  };

  return (
    <div className="screen-transition space-y-4 p-4 pb-6">
      <div>
        <h2 className="text-xl font-extrabold">
          {lang === 'HI' ? 'परिवार प्रोफ़ाइल' : lang === 'MR' ? 'कुटुंब प्रोफाईल' : 'Family Profiles'}
        </h2>
        <p className="text-xs text-clinical-secondary dark:text-[#A8BDD8]">
          {lang === 'HI'
            ? 'माता-पिता, बच्चों और बुजुर्गों के भोजन और आदतों को अलग-अलग ट्रैक करें।'
            : lang === 'MR'
            ? 'आई-वडील, मुले आणि ज्येष्ठांचे जेवण व सवयी वेगवेगळ्या जतन करा.'
            : 'Track meals and wellness habits separately for each family member.'}
        </p>
      </div>

      {/* Saved Profiles */}
      <div className="space-y-2">
        <button
          type="button"
          onClick={() => onSelectFamilyMember('')}
          className={`touch-target flex w-full items-center justify-between rounded-2xl border p-3.5 text-left ${
            !selectedFamilyMemberId ? 'border-brand bg-brand-container/60' : 'border-clinical-outlineVariant bg-white dark:border-[#223550] dark:bg-[#111E30]'
          }`}
        >
          <div>
            <div className="text-sm font-bold">{state.profile.displayName} ({lang === 'HI' ? 'मुख्य' : lang === 'MR' ? 'मुख्य' : 'Self'})</div>
            <div className="text-xs text-clinical-secondary dark:text-[#A8BDD8]">{state.profile.ageGroup}</div>
          </div>
          {!selectedFamilyMemberId && <CheckCircle2 className="h-5 w-5 text-brand" />}
        </button>
        {familyMembers.map((m) => (
          <Card
            key={m.id}
            className={`flex items-center justify-between gap-2 ${selectedFamilyMemberId === m.id ? 'border-brand ring-1 ring-brand' : ''}`}
          >
            <button type="button" onClick={() => onSelectFamilyMember(m.id)} className="flex-1 text-left">
              <div className="text-sm font-bold">{m.name}</div>
              <div className="text-xs text-clinical-secondary dark:text-[#A8BDD8]">
                {m.relationship} • {m.ageGroup} • {m.dietPreference}
              </div>
              {m.notes && <div className="mt-0.5 text-[11px] opacity-80">{m.notes}</div>}
            </button>
            <button
              type="button"
              onClick={() => onDeleteFamilyMember(m.id)}
              aria-label={`Delete ${m.name}`}
              className="touch-target flex items-center justify-center rounded-lg text-emergency-brand"
            >
              <Trash2 className="h-4 w-4" />
            </button>
          </Card>
        ))}
      </div>

      {/* Add Form */}
      <form onSubmit={handleAdd} className="space-y-3 rounded-2xl border border-clinical-outlineVariant bg-clinical-surface p-4 shadow-sm dark:border-[#223550] dark:bg-[#111E30]">
        <div className="flex items-center gap-2 font-bold text-sm">
          <UserPlus className="h-4 w-4 text-brand" /> {lang === 'HI' ? 'नया सदस्य जोड़ें' : lang === 'MR' ? 'नवीन सदस्य जोडा' : 'Add Family Member'}
        </div>
        <div>
          <FieldLabel>{lang === 'HI' ? 'नाम' : lang === 'MR' ? 'नाव' : 'Name'}</FieldLabel>
          <input type="text" value={name} onChange={(e) => setName(e.target.value)} placeholder="e.g., Aai, Papa, Aarav" className={inputCls} />
        </div>
        <div className="grid grid-cols-2 gap-2.5">
          <div>
            <FieldLabel>{lang === 'HI' ? 'रिश्ता' : lang === 'MR' ? 'नाते' : 'Relationship'}</FieldLabel>
            <select value={relationship} onChange={(e) => setRelationship(e.target.value)} className={inputCls}>
              {RELATIONSHIPS.map((r) => <option key={r} value={r}>{r}</option>)}
            </select>
          </div>
          <div>
            <FieldLabel>{lang === 'HI' ? 'आयु वर्ग' : lang === 'MR' ? 'वयोगट' : 'Age Group'}</FieldLabel>
            <select value={ageGroup} onChange={(e) => setAgeGroup(e.target.value)} className={inputCls}>
              {AGE_GROUPS.map((a) => <option key={a} value={a}>{a}</option>)}
            </select>
          </div>
        </div>
        <div>
          <FieldLabel>{lang === 'HI' ? 'खान-पान' : lang === 'MR' ? 'आहार पद्धत' : 'Diet Preference'}</FieldLabel>
          <div className="flex flex-wrap gap-2">
            {DIET_PREFS.map((dp) => (
              <button
                key={dp}
                type="button"
                onClick={() => setDietPreference(dp)}
                className={`min-h-[38px] rounded-full border px-3 text-xs font-semibold ${
                  dietPreference === dp ? 'border-brand bg-brand text-white' : 'border-clinical-outlineVariant bg-clinical-variant/50 dark:border-[#223550] dark:bg-[#1A2A42]'
                }`}
              >
                {dp}
              </button>
            ))}
          </div>
        </div>
        <div>
          <FieldLabel>{lang === 'HI' ? 'नोट (वैकल्पिक)' : lang === 'MR' ? 'नोंद (ऐच्छिक)' : 'Food / care notes (optional)'}</FieldLabel>
          <input type="text" value={notes} onChange={(e) => setNotes(e.target.value)} placeholder="e.g., Prefers soft dal & ragi" className={inputCls} />
        </div>
        <label className="touch-target flex cursor-pointer items-start gap-2.5 text-xs">
          <input type="checkbox" checked={consent} onChange={(e) => setConsent(e.target.checked)} className="mt-0.5 h-5 w-5 accent-brand" />
          <span>
            {lang === 'HI'
              ? 'मैं इस परिवार सदस्य की जानकारी इस डिवाइस में सहेजने की अनुमति देता/देती हूँ।'
              : lang === 'MR'
              ? 'या सदस्याची माहिती या डिव्हाइसवर जतन करण्यास माझी संमती आहे.'
              : 'I have permission to store this family member profile locally on this device.'}
          </span>
        </label>
        <PrimaryBtn type="submit" className="w-full">
          <UserPlus className="h-4 w-4" /> {lang === 'HI' ? 'प्रोफ़ाइल सहेजें' : lang === 'MR' ? 'प्रोफाईल जतन करा' : 'Save Member Profile'}
        </PrimaryBtn>
      </form>
    </div>
  );
};
