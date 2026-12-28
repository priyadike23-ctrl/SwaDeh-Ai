package com.example.data

/**
 * Complete EN / HI / MR strings for the simple-first AI Guide, Explanation Depth
 * selector (Basic / Detailed / Learning), Symptom Check-In flow, and voice UX.
 */
object AiGuideStrings {
    val depthBasic = LocalizedText("Basic", "सरल", "सोपे")
    val depthDetailed = LocalizedText("Detailed", "विस्तृत", "सविस्तर")
    val depthLearning = LocalizedText("Learning", "सीखें", "अभ्यास")

    val guideHeader = LocalizedText("Your Health Guide", "आपकी स्वास्थ्य मार्गदर्शिका", "तुमचा आरोग्य मार्गदर्शक")
    val fallbackHeader = LocalizedText("Verified Health Summary", "प्रमाणित स्वास्थ्य सारांश", "प्रमाणित आरोग्य सारांश")
    val whatWeKnow = LocalizedText("What we know", "हमें क्या पता है", "आपल्याला काय माहिती आहे")
    val possibleExplanations = LocalizedText("Possible explanations", "संभावित कारण", "शक्य कारणे")
    val notADiagnosis = LocalizedText(
        "General possibilities — not a diagnosis",
        "सामान्य संभावनाएँ — यह निदान नहीं है",
        "सामान्य शक्यता — हे निदान नाही"
    )
    val whatYouCanDo = LocalizedText("What you can do", "आप क्या कर सकते हैं", "तुम्ही काय करू शकता")
    val whenToConsultDoctor = LocalizedText("When to consult a doctor", "डॉक्टर से कब मिलें", "डॉक्टरांचा सल्ला कधी घ्यावा")
    val medicalWordsExplained = LocalizedText("Medical words made simple", "मेडिकल शब्दों का सरल अर्थ", "वैद्यकीय शब्दांचा सोपा अर्थ")
    val learnMore = LocalizedText("Learn more", "और जानें", "अधिक जाणून घ्या")
    val doctorQuestions = LocalizedText("Questions for your doctor", "डॉक्टर से पूछने लायक प्रश्न", "डॉक्टरांना विचारण्याचे प्रश्न")
    val sourcesTitle = LocalizedText("Sources", "विश्वसनीय स्रोत", "विश्वसनीय स्रोत")
    val authorizedLogs = LocalizedText("From your saved logs (patterns only)", "आपके सहेजे गए रिकॉर्ड से", "तुमच्या जतन केलेल्या नोंदींवरून")
    val followUpTitle = LocalizedText("Ask next", "आगे क्या पूछें", "पुढे काय विचारायचे?")

    // Action buttons on AI cards
    val btnExplainMore = LocalizedText("Explain More", "और विस्तार से", "अधिक समजावून सांगा")
    val btnExplainSimply = LocalizedText("Explain Simply", "सरल भाषा में", "सोप्या भाषेत")
    val btnListen = LocalizedText("Listen", "सुनें", "ऐका")
    val btnStop = LocalizedText("Stop", "रोकें", "थांबवा")
    val btnTranslate = LocalizedText("Translate", "अनुवाद करें", "भाषांतर करा")
    val btnExplore3D = LocalizedText("Explore in 3D", "3D में देखें", "3D मध्ये पहा")

    // AiCompanionScreen UI labels
    val safetyActive = LocalizedText("Safety check on", "सुरक्षा जांच चालू", "सुरक्षा तपासणी चालू")
    val contextLabel = LocalizedText("Logs", "रिकॉर्ड", "नोंदी")
    val welcomeTitle = LocalizedText(
        "Friendly Health Guide",
        "आपका सरल स्वास्थ्य गाइड",
        "तुमचा सोपा आरोग्य गाइड"
    )
    val welcomeBody = LocalizedText(
        "Ask in everyday English, Hindi, or Marathi. Answers start short and simple, explain difficult medical words right away, and never diagnose diseases.",
        "आसान हिंदी, मराठी या अंग्रेजी में सवाल पूछें। जवाब पहले छोटा व सरल होगा, कठिन शब्दों का अर्थ तुरंत बताया जाएगा, और हम कभी निदान नहीं करते।",
        "सोप्या मराठी, हिंदी किंवा इंग्रजीत प्रश्न विचारा. उत्तर आधी लहान व सोपे असेल, अवघड शब्दांचा अर्थ लगेच सांगितला जाईल."
    )
    val pillNoDiagnosis = LocalizedText("No Diagnosis", "निदान नहीं", "निदान नाही")
    val pillSimpleFirst = LocalizedText("Simple First", "पहले सरल जवाब", "आधी सोपे उत्तर")
    val pillSafeSources = LocalizedText("Trusted Sources", "विश्वसनीय स्रोत", "विश्वसनीय स्रोत")
    val inputPlaceholder = LocalizedText(
        "Ask or tap mic to speak…",
        "सवाल लिखें या माइक से बोलें…",
        "प्रश्न लिहा किंवा माइकने बोला…"
    )
    val voicePrompt = LocalizedText(
        "Speak your health question",
        "अपना स्वास्थ्य सवाल बोलें",
        "तुमचा आरोग्याचा प्रश्न बोला"
    )
    val loadingStatus = LocalizedText(
        "Preparing a simple, safe answer…",
        "सरल और सुरक्षित जवाब तैयार हो रहा है…",
        "सोपे आणि सुरक्षित उत्तर तयार होत आहे…"
    )
    val fallbackErrorNote = LocalizedText(
        "Could not reach the AI guide right now. Here is a trusted health summary you can still read.",
        "अभी AI गाइड उपलब्ध नहीं है। नीचे दिया गया विश्वसनीय स्वास्थ्य सारांश पढ़ें।",
        "सध्या AI गाइड उपलब्ध नाही. खाली दिलेला विश्वसनीय आरोग्य सारांश वाचा."
    )
    val safetySoftenedNote = LocalizedText(
        "We kept this answer extra safe by removing uncertain medical claims.",
        "सुरक्षा के लिए अनिश्चित दावों को हटाकर सरल जानकारी रखी गई है।",
        "सुरक्षिततेसाठी अनिश्चित दावे काढून सोपी माहिती ठेवली आहे."
    )
    val educationalFooter = LocalizedText(
        "For health awareness only • Not a doctor's diagnosis",
        "केवल जानकारी के लिए • डॉक्टर के निदान का विकल्प नहीं",
        "फक्त माहितीसाठी • डॉक्टरांच्या निदानाचा पर्याय नाही"
    )
    val clearChatDesc = LocalizedText("Clear conversation", "चैट साफ़ करें", "संभाषण साफ करा")
    val voiceUnavailable = LocalizedText(
        "Voice input is not available on this device.",
        "इस फ़ोन में वॉइस इनपुट उपलब्ध नहीं है।",
        "या फोनवर व्हॉइस इनपुट उपलब्ध नाही."
    )
    val ttsUnavailable = LocalizedText(
        "Read-aloud voice is unavailable for this language on your device.",
        "इस भाषा के लिए पढ़कर सुनाने की सुविधा इस फ़ोन पर उपलब्ध नहीं है।",
        "या भाषेसाठी वाचून दाखवण्याचा आवाज या फोनवर उपलब्ध नाही."
    )
    val healthContextTitle = LocalizedText(
        "Choose what to share",
        "कौन सी जानकारी शामिल करें",
        "कोणती माहिती शेअर करायची"
    )
    val healthContextDesc = LocalizedText(
        "You decide which saved records the AI Guide may look at. Records are only used to show patterns, never to diagnose.",
        "आप तय करें कि AI गाइड आपके कौन से रिकॉर्ड देखे। इसका उपयोग केवल पैटर्न समझने के लिए होता है, निदान के लिए नहीं।",
        "AI गाइडने तुमच्या कोणत्या नोंदी पहाव्यात हे तुम्ही ठरवा. याचा वापर फक्त नमुने समजण्यासाठी होतो."
    )
    val officialSourceBtn = LocalizedText(
        "Open official health page",
        "आधिकारिक स्वास्थ्य पेज खोलें",
        "अधिकृत आरोग्य पेज उघडा"
    )
    val evidenceLimitPrefix = LocalizedText("Note", "ध्यान दें", "लक्षात ठेवा")
    val helplinesPrefix = LocalizedText("Helplines", "हेल्पलाइन", "हेल्पलाइन")

    // Starter prompt chips
    fun starterPrompts(lang: AppLanguage): List<String> = when (lang) {
        AppLanguage.EN -> listOf(
            "I frequently feel tired and have headaches",
            "Why does dehydration cause headaches?",
            "How does iron help blood and energy?",
            "How does calcium help bones?",
            "What does HbA1c test mean?"
        )
        AppLanguage.HI -> listOf(
            "मुझे बार-बार थकान और सिरदर्द रहता है",
            "पानी की कमी से सिरदर्द क्यों होता है?",
            "आयरन शरीर और खून के लिए क्यों ज़रूरी है?",
            "कैल्शियम हड्डियों की मदद कैसे करता है?",
            "HbA1c टेस्ट का मतलब क्या होता है?"
        )
        AppLanguage.MR -> listOf(
            "मला वारंवार थकवा आणि डोकेदुखी होते",
            "पाणी कमी प्यायल्याने डोकेदुखी का होते?",
            "लोह (आयरन) रक्तासाठी का महत्त्वाचे आहे?",
            "कॅल्शियम हाडांना कशी मदत करते?",
            "HbA1c तपासणी म्हणजे काय?"
        )
    }

    // --- Symptom Check-In localization ---
    fun symptomCategoryLabel(cat: String, lang: AppLanguage): String = when (cat) {
        "Pain" -> LocalizedText("Pain", "दर्द", "वेदना").get(lang)
        "Headache" -> LocalizedText("Headache", "सिरदर्द", "डोकेदुखी").get(lang)
        "Fatigue" -> LocalizedText("Tiredness", "थकान", "थकवा").get(lang)
        "Breathing discomfort" -> LocalizedText("Breathing", "सांस की तकलीफ़", "श्वास त्रास").get(lang)
        "Digestive discomfort" -> LocalizedText("Stomach", "पेट की परेशानी", "पोटाचा त्रास").get(lang)
        "Skin-related observations" -> LocalizedText("Skin", "त्वचा", "त्वचा").get(lang)
        "Dizziness" -> LocalizedText("Dizziness", "चक्कर", "चक्कर").get(lang)
        else -> LocalizedText("Other", "अन्य", "इतर").get(lang)
    }

    val symStep0Title = LocalizedText("How are you feeling?", "आपको कैसा महसूस हो रहा है?", "तुम्हाला कसे वाटत आहे?")
    val symStep1Title = LocalizedText("A few quick questions", "कुछ आसान सवाल", "काही सोपे प्रश्न")
    val symStep2Title = LocalizedText("Your safe summary", "आपका सुरक्षित सारांश", "तुमचा सुरक्षित सारांश")

    val symTab0 = LocalizedText("Symptom", "लक्षण", "लक्षण")
    val symTab1 = LocalizedText("Details", "जानकारी", "तपशील")
    val symTab2 = LocalizedText("Summary", "सारांश", "सारांश")

    val symWherePrompt = LocalizedText("Which body area?", "शरीर के किस हिस्से में?", "शरीराच्या कोणत्या भागात?")
    val symSelectedPrefix = LocalizedText("Selected", "चुना गया", "निवडलेले")
    val symContinue = LocalizedText("Continue", "आगे बढ़ें", "पुढे चला")
    val symBack = LocalizedText("Back", "पीछे", "मागे")
    val symChange = LocalizedText("Change", "बदलें", "बदला")
    val symSaveCheck = LocalizedText("Check Safety & Save", "सुरक्षा जांचें और सहेजें", "सुरक्षा तपासा आणि जतन करा")

    // The 4 focused follow-up questions
    val symQWhenStarted = LocalizedText("When did it start?", "यह कब शुरू हुआ?", "हे कधी सुरू झाले?")
    val symQHowOften = LocalizedText("How often does it happen?", "यह कितनी बार होता है?", "हे किती वेळा होते?")
    val symQTrend = LocalizedText("Is it getting better or worse?", "यह बेहतर हो रहा है या बढ़ रहा है?", "हे बरे होत आहे की वाढत आहे?")
    val symQSeverity = LocalizedText("How strong does it feel?", "यह कितना तेज़ है?", "हे किती तीव्र वाटते?")

    fun startOptions(lang: AppLanguage): List<String> = when (lang) {
        AppLanguage.EN -> listOf("Today", "1–3 days ago", "This week", "Over a week")
        AppLanguage.HI -> listOf("आज", "1–3 दिन पहले", "इस हफ़्ते", "एक हफ़्ते से ज़्यादा")
        AppLanguage.MR -> listOf("आज", "1–3 दिवसांपूर्वी", "या आठवड्यात", "एका आठवड्यापेक्षा जास्त")
    }

    fun frequencyOptions(lang: AppLanguage): List<String> = when (lang) {
        AppLanguage.EN -> listOf("First time", "Sometimes", "Every day", "Many times a day")
        AppLanguage.HI -> listOf("पहली बार", "कभी-कभी", "रोज़", "दिन में कई बार")
        AppLanguage.MR -> listOf("पहिल्यांदाच", "कधीकधी", "दररोज", "दिवसातून अनेकदा")
    }

    fun trendOptions(lang: AppLanguage): List<String> = when (lang) {
        AppLanguage.EN -> listOf("Getting better", "Staying the same", "Getting worse")
        AppLanguage.HI -> listOf("बेहतर हो रहा है", "वैसा ही है", "बढ़ रहा है")
        AppLanguage.MR -> listOf("बरे होत आहे", "तसेच आहे", "वाढत आहे")
    }

    val symSeverityMild = LocalizedText("Mild (1)", "हल्का (1)", "सौम्य (1)")
    val symSeverityMod = LocalizedText("Medium (5)", "मध्यम (5)", "मध्यम (5)")
    val symSeveritySevere = LocalizedText("Severe (10)", "तेज़ (10)", "तीव्र (10)")
    val symNoteLabel = LocalizedText("Tell us in your own words (optional)", "अपने शब्दों में बताएं (वैकल्पिक)", "तुमच्या शब्दांत सांगा (ऐच्छिक)")
    val symNoteHint = LocalizedText("e.g., Tired since morning with mild head ache", "जैसे: सुबह से थकान और हल्का सिरदर्द", "उदा.: सकाळपासून थकवा आणि हलकी डोकेदुखी")
    val symExtraToggle = LocalizedText("Add triggers or extra notes (optional)", "कारण या अन्य नोट्स जोड़ें (वैकल्पिक)", "कारणे किंवा इतर नोंदी जोडा (ऐच्छिक)")
    val symTriggersLabel = LocalizedText("What may have started it?", "क्या इसकी वजह हो सकती है?", "कशामुळे सुरू झाले असावे?")
    val symObservationsLabel = LocalizedText("Anything else to note?", "कोई और बात?", "इतर काही नोंदवायचे का?")

    val symSummaryReportedTitle = LocalizedText("What you reported", "आपने जो बताया", "तुम्ही जे सांगितले")
    val symSummaryLoading = LocalizedText(
        "Preparing a simple, safe explanation…",
        "सरल और सुरक्षित जानकारी तैयार हो रही है…",
        "सोपी आणि सुरक्षित माहिती तयार होत आहे…"
    )
    val symSummaryGuideTitle = LocalizedText("Simple Health Explanation", "सरल स्वास्थ्य जानकारी", "सोपी आरोग्य माहिती")
    val symSummaryError = LocalizedText(
        "Could not load the explanation right now. Your symptom record is safely saved.",
        "अभी जानकारी लोड नहीं हो सकी। आपका लक्षण सुरक्षित रूप से सहेजा गया है।",
        "सध्या माहिती लोड झाली नाही. तुमची लक्षणाची नोंद सुरक्षित जतन झाली आहे."
    )
    val symLogAnother = LocalizedText("Log Another", "नया लक्षण दर्ज करें", "नवीन लक्षण नोंदवा")
    val symAskAiBtn = LocalizedText("Ask AI Guide", "AI गाइड से पूछें", "AI गाइडला विचारा")
}

/**
 * Strips raw Markdown symbols and any internal bracketed reference codes such as [SRC-NHS-FATIGUE-01]
 * so ordinary users only ever read clean, human-friendly text.
 */
fun cleanReadableHealthText(raw: String): String = raw
    .replace(Regex("\\[SRC-[A-Za-z0-9_-]+]"), "")
    .replace(Regex("SRC-[A-Za-z0-9_-]+"), "")
    .replace("**", "")
    .replace("__", "")
    .replace(Regex("(?m)^#{1,4}\\s*"), "")
    .replace(Regex("[ \t]{2,}"), " ")
    .replace(Regex("\n{3,}"), "\n\n")
    .trim()
