package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class FamilyMember(
    @DocumentId val id: String = "",
    val name: String = "",
    val relationship: String = "Self",
    val ageGroup: String = "Adult (18-59)",
    val dietPreference: String = "Vegetarian",
    val notes: String = "",
    val consentConfirmed: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MealLog(
    @DocumentId val id: String = "",
    val dateKey: String = "",
    val mealType: String = "Lunch",
    val familyMemberId: String = "",
    val familyMemberName: String = "Self",
    val foodText: String = "",
    val sourceType: String = "TEXT",
    val estimatedProteinG: Long = 0L,
    val estimatedCarbsG: Long = 0L,
    val estimatedFiberG: Long = 0L,
    val estimatedCalories: Long = 0L,
    val nutrientsSummary: String = "",
    val aiExplanation: String = "",
    val affordableSuggestions: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class MealAnalysisInfo(
    val foodSummary: String,
    val estimatedCalories: Int,
    val estimatedProteinG: Int,
    val estimatedCarbsG: Int,
    val estimatedFiberG: Int,
    val nutrientsContained: List<String>,
    val whyBodyNeedsThem: List<String>,
    val affordableVarietySuggestions: List<String>,
    val possiblyLowNutrients: List<String>,
    val ageNote: String,
    val affordableCareNote: String,
    val safetyNote: String
) {
    fun toReadableSpeechText(): String = buildString {
        appendLine(foodSummary)
        appendLine("Estimated nutrition: about $estimatedCalories calories, $estimatedProteinG grams protein, $estimatedCarbsG grams carbs, and $estimatedFiberG grams fiber.")
        if (nutrientsContained.isNotEmpty()) {
            appendLine("Nutrients found: ${nutrientsContained.joinToString(", ")}.")
        }
        if (affordableVarietySuggestions.isNotEmpty()) {
            appendLine("Affordable local additions: ${affordableVarietySuggestions.joinToString(". ")}.")
        }
        if (possiblyLowNutrients.isNotEmpty()) {
            appendLine("Might be lower in this meal (not a diagnosis): ${possiblyLowNutrients.joinToString(", ")}.")
        }
        if (safetyNote.isNotBlank()) appendLine(safetyNote)
    }
}

sealed interface MealAnalysisUiState {
    data object Idle : MealAnalysisUiState
    data class Loading(val statusText: String) : MealAnalysisUiState
    data class Success(val info: MealAnalysisInfo, val modelUsed: String) : MealAnalysisUiState
    data class Error(val message: String) : MealAnalysisUiState
}

data class AffordableFoodItem(
    val id: String,
    val name: LocalizedText,
    val keyNutrients: LocalizedText,
    val whyHelpful: LocalizedText,
    val simpleMealIdea: LocalizedText,
    val bestFor: LocalizedText,
    val categoryTag: LocalizedText
)

object FamilyNutritionCatalog {
    val ageGroups = listOf(
        "Child (2-12)",
        "Teen (13-17)",
        "Adult (18-59)",
        "Senior (60+)"
    )

    val dietPreferences = listOf(
        "Vegetarian",
        "Eggetarian",
        "Non-Vegetarian"
    )

    val mealTypes = listOf(
        "Breakfast",
        "Lunch",
        "Snack",
        "Dinner"
    )

    val relationships = listOf(
        "Child",
        "Spouse",
        "Mother",
        "Father",
        "Grandparent",
        "Sibling",
        "Other"
    )

    fun localizedAgeGroup(raw: String, lang: AppLanguage): String = when (raw) {
        "Child (2-12)" -> LocalizedText("Child (2–12 yrs)", "बच्चे (2–12 वर्ष)", "मुले (2–12 वर्षे)").get(lang)
        "Teen (13-17)" -> LocalizedText("Teen (13–17 yrs)", "किशोर (13–17 वर्ष)", "किशोरवयीन (13–17 वर्षे)").get(lang)
        "Adult (18-59)" -> LocalizedText("Adult (18–59 yrs)", "वयस्क (18–59 वर्ष)", "प्रौढ (18–59 वर्षे)").get(lang)
        "Senior (60+)" -> LocalizedText("Senior (60+ yrs)", "वरिष्ठ (60+ वर्ष)", "ज्येष्ठ (60+ वर्षे)").get(lang)
        else -> raw
    }

    fun localizedDiet(raw: String, lang: AppLanguage): String = when (raw) {
        "Vegetarian" -> LocalizedText("Vegetarian", "शाकाहारी", "शाकाहारी").get(lang)
        "Eggetarian" -> LocalizedText("Eggetarian", "अंडा-शाकाहारी", "अंडी खाणारे").get(lang)
        "Non-Vegetarian" -> LocalizedText("Non-Veg", "मांसाहारी", "मांसाहारी").get(lang)
        else -> raw
    }

    fun localizedMealType(raw: String, lang: AppLanguage): String = when (raw) {
        "Breakfast" -> LocalizedText("Breakfast", "नाश्ता", "नाश्ता").get(lang)
        "Lunch" -> LocalizedText("Lunch", "दोपहर का भोजन", "दुपारचे जेवण").get(lang)
        "Snack" -> LocalizedText("Snack", "शाम का नाश्ता", "संध्याकाळचा खाऊ").get(lang)
        "Dinner" -> LocalizedText("Dinner", "रात का भोजन", "रात्रीचे जेवण").get(lang)
        else -> raw
    }

    /**
     * Practical, commonly available affordable Indian foods.
     * Deliberately avoids expensive imported foods or supplements as defaults.
     */
    val affordableFoods: List<AffordableFoodItem> = listOf(
        AffordableFoodItem(
            id = "dal",
            name = LocalizedText("Dal (Lentils)", "दाल", "डाळ / वरण"),
            keyNutrients = LocalizedText("Protein, iron, folate, fiber", "प्रोटीन, आयरन, फोलेट, फाइबर", "प्रथिने, लोह, फोलेट, फायबर"),
            whyHelpful = LocalizedText(
                "Helps build strength, repair muscles, and keeps you full longer — like gentle fuel for the body.",
                "शरीर की ताकत और मांसपेशियों को मजबूत रखने में मदद करती है और लंबे समय तक पेट भरा रखती है।",
                "शरीराला ताकद देते, स्नायू मजबूत ठेवते आणि दीर्घकाळ पोट भरलेले ठेवते."
            ),
            simpleMealIdea = LocalizedText(
                "Toor/moong dal with roti or rice and a squeeze of lemon (vitamin C helps absorb iron).",
                "रोटी या चावल के साथ दाल और थोड़ा नींबू (नींबू से आयरन बेहतर अवशोषित होता है)।",
                "भाकरी किंवा भातासोबत वरण आणि थोडे लिंबू (लिंबामुळे लोह चांगले शोषले जाते)."
            ),
            bestFor = LocalizedText("All ages", "सभी उम्र", "सर्व वयोगट"),
            categoryTag = LocalizedText("Protein", "प्रोटीन", "प्रथिने")
        ),
        AffordableFoodItem(
            id = "chana",
            name = LocalizedText("Chana (Chickpeas)", "चना / काबुली चना", "हरभरा / चणा"),
            keyNutrients = LocalizedText("Protein, fiber, iron, slow energy", "प्रोटीन, फाइबर, आयरन, स्थिर ऊर्जा", "प्रथिने, फायबर, लोह, स्थिर ऊर्जा"),
            whyHelpful = LocalizedText(
                "Gives steady energy without sudden sugar spikes and supports healthy digestion.",
                "धीरे-धीरे स्थिर ऊर्जा देता है और पाचन को स्वस्थ रखने में सहायक है।",
                "हळूहळू स्थिर ऊर्जा देते आणि पचन चांगले राहण्यास मदत करते."
            ),
            simpleMealIdea = LocalizedText(
                "Roasted chana as a tea-time snack, or boiled chana chaat with onion & tomato.",
                "चाय के समय भुने चने, या प्याज़-टमाटर के साथ उबले चने की चाट।",
                "चहासोबत भाजलेले चणे किंवा कांदा-टोमॅटो घालून उकडलेल्या चण्याची उसळ/चाट."
            ),
            bestFor = LocalizedText("Kids, teens & adults", "बच्चे, किशोर व वयस्क", "मुले, किशोर व प्रौढ"),
            categoryTag = LocalizedText("Energy & Fiber", "ऊर्जा व फाइबर", "ऊर्जा व फायबर")
        ),
        AffordableFoodItem(
            id = "sprouts",
            name = LocalizedText("Sprouts (Moong / Matki)", "अंकुरित मूंग / मटकी", "मोड आलेले मूग / मटकी"),
            keyNutrients = LocalizedText("Protein, vitamins B & C, fiber", "प्रोटीन, विटामिन B व C, फाइबर", "प्रथिने, जीवनसत्त्वे B व C, फायबर"),
            whyHelpful = LocalizedText(
                "Sprouting makes nutrients easier for the stomach to absorb at almost zero extra cost.",
                "अंकुरित करने से बिना ज़्यादा खर्च के पोषक तत्व शरीर में आसानी से पचते हैं।",
                "मोड आल्यामुळे कमी खर्चातच अन्नातील पोषक घटक शरीराला सहज मिळतात."
            ),
            simpleMealIdea = LocalizedText(
                "Lightly steamed sprouts with cucumber, tomato, and pinch of salt (safer for kids & seniors).",
                "बच्चों व बुज़ुर्गों के लिए हल्के उबले अंकुरित मूंग खीरा और टमाटर के साथ।",
                "मुले व ज्येष्ठांसाठी हलके वाफवलेले मोड आलेले मूग काकडी-टोमॅटोसोबत."
            ),
            bestFor = LocalizedText("Teens, adults & seniors", "किशोर, वयस्क व वरिष्ठ", "किशोर, प्रौढ व ज्येष्ठ"),
            categoryTag = LocalizedText("Vitamins", "विटामिन", "जीवनसत्त्वे")
        ),
        AffordableFoodItem(
            id = "seasonal_veg",
            name = LocalizedText("Seasonal Vegetables", "मौसमी सब्ज़ियाँ (पालक, लौकी, भिंडी)", "हंगामी भाज्या (पालक, दुधी, भेंडी)"),
            keyNutrients = LocalizedText("Vitamins, minerals, water, fiber", "विटामिन, खनिज, पानी, फाइबर", "जीवनसत्त्वे, खनिजे, पाणी, फायबर"),
            whyHelpful = LocalizedText(
                "Green leafy and local veggies support eyes, blood health, and regular digestion every day.",
                "हरी और मौसमी सब्ज़ियाँ आँखों, खून और नियमित पाचन को सहारा देती हैं।",
                "हिरव्या व हंगामी भाज्या डोळे, रक्त आणि नियमित पचनास मदत करतात."
            ),
            simpleMealIdea = LocalizedText(
                "Buy fresh local market sabzi in season — cheaper, tastier, and higher in natural nutrients.",
                "स्थानीय मंडी की ताज़ी मौसमी सब्ज़ी लें — यह सस्ती भी है और पौष्टिक भी।",
                "बाजारातील ताजी हंगामी भाजी घ्या — ती स्वस्त आणि अधिक पौष्टिक असते."
            ),
            bestFor = LocalizedText("All ages", "सभी उम्र", "सर्व वयोगट"),
            categoryTag = LocalizedText("Daily Shield", "दैनिक सुरक्षा", "दैनंदिन संरक्षण")
        ),
        AffordableFoodItem(
            id = "local_fruits",
            name = LocalizedText("Local Fruits (Banana, Guava, Papaya)", "स्थानीय फल (केला, अमरूद, पपीता)", "स्थानिक फळे (केळी, पेरू, पपई)"),
            keyNutrients = LocalizedText("Vitamin C, potassium, natural fiber", "विटामिन C, पोटैशियम, फाइबर", "जीवनसत्त्व C, पोटॅशियम, फायबर"),
            whyHelpful = LocalizedText(
                "Guava has more vitamin C than many costly fruits; banana gives quick, clean energy.",
                "अमरूद में कई महँगे फलों से ज़्यादा विटामिन C होता है; केला तुरंत ऊर्जा देता है।",
                "पेरूमध्ये अनेक महागड्या फळांपेक्षा जास्त जीवनसत्त्व C असते; केळी त्वरित ऊर्जा देते."
            ),
            simpleMealIdea = LocalizedText(
                "One seasonal fruit a day beats packaged juices because whole fruit keeps healthy fiber.",
                "पैकेट वाले जूस के बजाय रोज़ एक ताज़ा मौसमी फल खाएं ताकि फाइबर बना रहे।",
                "पॅकबंद ज्यूसऐवजी रोज एक ताजे फळ खा, त्यामुळे फायबरही मिळते."
            ),
            bestFor = LocalizedText("All ages", "सभी उम्र", "सर्व वयोगट"),
            categoryTag = LocalizedText("Immunity", "रोग प्रतिरोधक", "रोगप्रतिकारक")
        ),
        AffordableFoodItem(
            id = "ragi",
            name = LocalizedText("Ragi (Nachni / Finger Millet)", "रागी (मडुआ / नाचनी)", "नाचणी (रागी)"),
            keyNutrients = LocalizedText("Calcium, iron, fiber", "कैल्शियम, आयरन, फाइबर", "कॅल्शियम, लोह, फायबर"),
            whyHelpful = LocalizedText(
                "One of the richest affordable grains for strong bones, teeth, and lasting fullness.",
                "मज़बूत हड्डियों, दाँतों और लंबे समय की ऊर्जा के लिए सबसे किफ़ायती अनाज।",
                "मजबूत हाडे, दात आणि दीर्घकाळ ऊर्जेसाठी अत्यंत स्वस्त आणि उत्तम धान्य."
            ),
            simpleMealIdea = LocalizedText(
                "Soft ragi porridge/malt for kids or seniors, or warm nachni bhakri/dosa for adults.",
                "बच्चों व बुज़ुर्गों के लिए रागी दलिया/माल्ट, या वयस्कों के लिए नाचणी रोटी/डोसा।",
                "मुले व ज्येष्ठांसाठी नाचणीची पेज/सत्त्व किंवा प्रौढांसाठी नाचणीची भाकरी/डोसा."
            ),
            bestFor = LocalizedText("Growing kids & seniors", "बढ़ते बच्चे व वरिष्ठ", "वाढती मुले व ज्येष्ठ"),
            categoryTag = LocalizedText("Calcium", "कैल्शियम", "कॅल्शियम")
        ),
        AffordableFoodItem(
            id = "milk",
            name = LocalizedText("Milk (Doodh)", "दूध", "दूध"),
            keyNutrients = LocalizedText("Calcium, protein, vitamin B12", "कैल्शियम, प्रोटीन, विटामिन B12", "कॅल्शियम, प्रथिने, जीवनसत्त्व B12"),
            whyHelpful = LocalizedText(
                "Supports bone strength in children and seniors and adds easy protein for vegetarian homes.",
                "बच्चों और बुज़ुर्गों की हड्डियों के लिए अच्छा है और शाकाहारी परिवारों को प्रोटीन देता है।",
                "मुले व ज्येष्ठांच्या हाडांसाठी उपयुक्त आणि शाकाहारी कुटुंबांसाठी सहज प्रथिन स्रोत."
            ),
            simpleMealIdea = LocalizedText(
                "Plain boiled milk with little or no added sugar; toned milk works well for most adults.",
                "कम या बिना चीनी का उबला दूध; ज़्यादातर वयस्कों के लिए टोंड दूध अच्छा रहता है।",
                "कमी किंवा बिनसाखरेचे उकळलेले दूध; बहुतांश प्रौढांसाठी टोन्ड दूध योग्य राहते."
            ),
            bestFor = LocalizedText("Kids, teens & seniors", "बच्चे, किशोर व वरिष्ठ", "मुले, किशोर व ज्येष्ठ"),
            categoryTag = LocalizedText("Bones", "हड्डियाँ", "हाडे")
        ),
        AffordableFoodItem(
            id = "curd",
            name = LocalizedText("Curd / Buttermilk (Dahi / Chaas)", "दही / छाछ", "दही / ताक"),
            keyNutrients = LocalizedText("Good gut bacteria, calcium, protein", "अच्छे बैक्टीरिया, कैल्शियम, प्रोटीन", "चांगले जिवाणू, कॅल्शियम, प्रथिने"),
            whyHelpful = LocalizedText(
                "Natural probiotic food — helps keep the stomach calm and cool, especially in Indian summers.",
                "प्राकृतिक प्रोबायोटिक है — पेट को शांत और ठंडा रखने में मदद करता है।",
                "नैसर्गिक प्रोबायोटिक आहे — पचन शांत ठेवते आणि उन्हाळ्यात गारवा देते."
            ),
            simpleMealIdea = LocalizedText(
                "Fresh homemade curd at lunch or lightly spiced jeera chaas after meals.",
                "दोपहर के खाने में घर का ताज़ा दही या खाने के बाद जीरा छाछ।",
                "दुपारच्या जेवणात घरचे ताजे दही किंवा जेवणानंतर जिरे टाकलेले ताक."
            ),
            bestFor = LocalizedText("All ages", "सभी उम्र", "सर्व वयोगट"),
            categoryTag = LocalizedText("Gut Health", "पाचन", "पचन")
        ),
        AffordableFoodItem(
            id = "eggs",
            name = LocalizedText("Eggs (Anda — optional)", "अंडे (वैकल्पिक)", "अंडी (ऐच्छिक)"),
            keyNutrients = LocalizedText("Complete protein, vitamin B12, D & iron", "संपूर्ण प्रोटीन, विटामिन B12, D व आयरन", "पूर्ण प्रथिने, जीवनसत्त्व B12, D व लोह"),
            whyHelpful = LocalizedText(
                "For families who eat eggs, one boiled egg gives high-quality nutrition at a very low cost.",
                "जो परिवार अंडे खाते हैं, उनके लिए एक उबला अंडा कम खर्च में बेहतरीन पोषण है।",
                "अंडी खाणाऱ्या कुटुंबांसाठी एक उकडलेले अंडे अतिशय कमी खर्चात उत्तम पोषण देते."
            ),
            simpleMealIdea = LocalizedText(
                "Boiled egg or vegetable omelette. Vegetarian homes can match protein with dal + chana + curd.",
                "उबला अंडा या सब्ज़ी ऑमलेट। शाकाहारी घरों में दाल + चना + दही से अच्छा विकल्प मिलता है।",
                "उकडलेले अंडे किंवा भाजी ऑम्लेट. शाकाहारींसाठी डाळ + चणा + दही हा उत्तम पर्याय आहे."
            ),
            bestFor = LocalizedText("Eggetarian & Non-Veg", "अंडा खाने वाले व मांसाहारी", "अंडी व मांसाहारी"),
            categoryTag = LocalizedText("Budget Protein", "सस्ता प्रोटीन", "स्वस्त प्रथिने")
        )
    )
}

object FamilyNutritionStrings {
    val corePrinciple = LocalizedText(
        en = "Good health understanding should not be complicated or expensive.",
        hi = "अच्छे स्वास्थ्य की समझ न तो जटिल होनी चाहिए, न ही महँगी।",
        mr = "चांगल्या आरोग्याची समज गुंतागुंतीची किंवा महागडी असू नये."
    )

    val navNutrition = LocalizedText("Food & Meal Guide", "भोजन और पोषण गाइड", "अन्न आणि पोषण मार्गदर्शक")
    val navFamily = LocalizedText("Family Profiles", "परिवार प्रोफ़ाइल", "कुटुंब प्रोफाइल्स")

    val modeBasicTitle = LocalizedText("Basic Mode", "सरल मोड", "सोपे मोड")
    val modeBasicDesc = LocalizedText(
        "Simple everyday words, immediate examples, and only the essential information.",
        "रोज़मर्रा की आसान भाषा, तुरंत उदाहरण और केवल ज़रूरी जानकारी।",
        "रोजच्या सोप्या भाषेत, लगेच समजणारी उदाहरणे आणि फक्त गरजेची माहिती."
    )
    val modeFamilyTitle = LocalizedText("Family Mode", "परिवार मोड", "कुटुंब मोड")
    val modeFamilyDesc = LocalizedText(
        "Affordable Indian foods, daily healthy habits, and tips for kids, adults & elders.",
        "किफ़ायती भारतीय भोजन, रोज़ की अच्छी आदतें और बच्चों से बुज़ुर्गों तक की सलाह।",
        "स्वस्त व घरगुती भारतीय अन्न, रोजच्या चांगल्या सवयी आणि संपूर्ण कुटुंबासाठी माहिती."
    )
    val modeDetailedTitle = LocalizedText("Detailed Mode", "विस्तृत मोड", "सविस्तर मोड")
    val modeDetailedDesc = LocalizedText(
        "Deeper anatomy, nutrient breakdown, and medical terminology for curious learners & students.",
        "छात्रों और गहरी जानकारी चाहने वालों के लिए विस्तृत शरीर रचना और पोषण विवरण।",
        "अधिक जाणून घेण्यासाठी सविस्तर शरीर रचना, पोषण तपशील आणि वैद्यकीय संज्ञा."
    )

    val foodSubtitle = LocalizedText(
        "Type, speak, or snap a photo of today's meal to learn what it gives your body — no expensive foods or supplements needed.",
        "आज के भोजन को लिखें, बोलें या फ़ोटो लें ताकि समझ सकें कि इसमें कौन से पोषक तत्व हैं — महँगे सप्लीमेंट की ज़रूरत नहीं।",
        "आजच्या जेवणाची नोंद लिहा, बोला किंवा फोटो काढा आणि शरीराला कोणते पोषक घटक मिळतात ते सोप्या भाषेत समजून घ्या."
    )
    val affordableStaplesTitle = LocalizedText(
        "Affordable Indian Everyday Foods",
        "किफ़ायती भारतीय रोज़मर्रा के भोजन",
        "परवडणारे घरगुती भारतीय अन्नपदार्थ"
    )
    val affordableCareTitle = LocalizedText(
        "Affordable & Safe Healthcare Guidance",
        "किफ़ायती और सुरक्षित स्वास्थ्य सलाह",
        "परवडणारे आणि सुरक्षित आरोग्य मार्गदर्शन"
    )
    val affordableCareBody = LocalizedText(
        "We never push expensive tests, imported foods, or unnecessary supplements. At the same time, never delay urgent or doctor-recommended care because of cost — government PHCs, district hospitals, and Ayushman Bharat / Jan Aushadhi Kendras can help lower expenses.",
        "हम कभी महँगे टेस्ट, विदेशी भोजन या अनावश्यक सप्लीमेंट की सलाह नहीं देते। पर ज़रूरी या डॉक्टर द्वारा बताई जांच को खर्च के डर से न टालें — सरकारी अस्पताल, प्राथमिक स्वास्थ्य केंद्र और जन औषधि केंद्र खर्च कम करने में मदद कर सकते हैं।",
        "आम्ही कधीही महागड्या चाचण्या, परदेशी अन्न किंवा अनावश्यक सप्लिमेंट्स सुचवत नाही. मात्र आवश्यक वैद्यकीय उपचार खर्चामुळे टाळू नका — सरकारी रुग्णालये, प्राथमिक आरोग्य केंद्रे आणि जन औषधी केंद्रे खर्च कमी करण्यास मदत करू शकतात."
    )
    val noDiagnosisFoodNote = LocalizedText(
        "Food logs & photos only give rough educational estimates — they can never diagnose a vitamin or iron deficiency. Talk to a doctor if you feel constant weakness or tiredness.",
        "भोजन फ़ोटो या नोट्स से केवल अनुमानित जानकारी मिलती है — इनसे किसी कमी का निदान नहीं होता। लगातार कमज़ोरी लगे तो डॉक्टर से सलाह लें।",
        "जेवणाचे फोटो किंवा नोंदी फक्त अंदाजित माहिती देतात — त्यावरून कोणत्याही कमतरतेचे निदान होत नाही. सतत थकवा किंवा अशक्तपणा वाटल्यास डॉक्टरांना भेटा."
    )
    val childVsAdultNote = LocalizedText(
        "Note: Children, teenagers, adults, and seniors do NOT have identical nutrition needs. Pick a family member above for age-aware guidance.",
        "ध्यान दें: बच्चों, किशोरों, वयस्कों और बुज़ुर्गों की पोषण ज़रूरतें एक जैसी नहीं होतीं। उम्र के अनुसार सही सलाह के लिए ऊपर सदस्य चुनें।",
        "लक्षात ठेवा: मुले, किशोर, प्रौढ आणि ज्येष्ठ यांच्या पोषणाच्या गरजा सारख्या नसतात. वयानुसार माहितीसाठी वरून कुटुंब सदस्य निवडा."
    )
    val familySubtitle = LocalizedText(
        "Keep separate, private profiles for family members with consent — tailored by age group and diet preference.",
        "सहमति के साथ परिवार के सदस्यों की अलग व सुरक्षित प्रोफ़ाइल रखें — उम्र और भोजन की पसंद के अनुसार।",
        "संमतीने कुटुंबातील सदस्यांच्या स्वतंत्र आणि सुरक्षित प्रोफाइल्स ठेवा — वयोगट व आहाराच्या आवडीनुसार."
    )
    val consentLabel = LocalizedText(
        "I confirm I have consent (or parental authority) to save this family member's profile.",
        "मैं पुष्टि करता/करती हूँ कि इस सदस्य की प्रोफ़ाइल सहेजने के लिए मेरे पास सहमति या अभिभावक अधिकार है।",
        "या सदस्याची प्रोफाइल जतन करण्यासाठी माझ्याकडे संमती किंवा पालक अधिकार असल्याचे मी पुष्टी करतो/करते."
    )
}
