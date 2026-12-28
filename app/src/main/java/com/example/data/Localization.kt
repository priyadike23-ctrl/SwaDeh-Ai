package com.example.data

data class LocalizedText(
    val en: String,
    val hi: String,
    val mr: String
) {
    fun get(lang: AppLanguage): String = when (lang) {
        AppLanguage.EN -> en
        AppLanguage.HI -> hi
        AppLanguage.MR -> mr
    }
}

object AppStrings {
    val disclaimer = LocalizedText(
        en = "SwaDeh AI provides educational health information and is not a substitute for professional medical advice, diagnosis or treatment.",
        hi = "SwaDeh AI केवल शैक्षिक स्वास्थ्य जानकारी प्रदान करता है और यह पेशेवर चिकित्सा सलाह, निदान या उपचार का विकल्प नहीं है।",
        mr = "SwaDeh AI केवळ शैक्षणिक आरोग्य माहिती देते आणि ते व्यावसायिक वैद्यकीय सल्ला, निदान किंवा उपचाराचा पर्याय नाही."
    )

    // Primary 5-destination mobile navigation
    val navHome = LocalizedText("Home", "होम", "होम")
    val navMyBody = LocalizedText("My Body", "मेरा शरीर", "माझे शरीर")
    val navHealthTracker = LocalizedText("Tracker", "ट्रैकर", "ट्रॅकर")
    val navAiGuide = LocalizedText("AI Guide", "AI गाइड", "AI गाइड")
    val navMore = LocalizedText("More", "अधिक", "अधिक")

    // Legacy & secondary module names
    val navDashboard = navHome
    val navExploreBody = navMyBody
    val navSymptoms = LocalizedText("Symptom Check-In", "लक्षण दर्ज करें", "लक्षण नोंद")
    val navTracker = LocalizedText("Health Tracker", "हेल्थ ट्रैकर", "आरोग्य ट्रॅकर")
    val navTimeline = LocalizedText("Health Timeline", "हेल्थ टाइमलाइन", "आरोग्य टाइमलाइन")
    val navReports = LocalizedText("Medical Reports", "मेडिकल रिपोर्ट", "वैद्यकीय अहवाल")
    val navAiCompanion = navAiGuide
    val navLearning = LocalizedText("Learning Centre", "सीखने का केंद्र", "शिक्षण केंद्र")
    val navFinder = LocalizedText("Find Healthcare", "अस्पताल खोजें", "आरोग्य सेवा शोधा")
    val navDoctorReport = LocalizedText("Doctor PDF Report", "डॉक्टर PDF रिपोर्ट", "डॉक्टर PDF अहवाल")
    val navProfile = LocalizedText("My Profile", "मेरी प्रोफ़ाइल", "माझी प्रोफाइल")
    val navSettings = LocalizedText("Profile & Settings", "प्रोफ़ाइल और सेटिंग्स", "प्रोफाइल आणि सेटिंग्ज")

    val navNutrition = LocalizedText("Food Guide", "भोजन गाइड", "अन्न गाइड")
    val navFamily = LocalizedText("Family Profiles", "परिवार प्रोफ़ाइल", "कुटुंब प्रोफाइल्स")

    val everydayMode = LocalizedText("Basic", "सरल", "सोपे")
    val familyMode = LocalizedText("Family", "परिवार", "कुटुंब")
    val studentMode = LocalizedText("Detailed", "विस्तृत", "सविस्तर")

    val quickExplore = LocalizedText("Explore My Body", "मेरा शरीर देखें", "माझे शरीर पहा")
    val quickSymptom = LocalizedText("Record Symptom", "लक्षण दर्ज करें", "लक्षण नोंदवा")
    val quickLog = LocalizedText("Log Today", "आज की नोंद", "आजची नोंद")
    val quickAi = LocalizedText("Ask AI Guide", "AI से पूछें", "AI ला विचारा")
    val quickUpload = LocalizedText("Scan Report", "रिपोर्ट समझें", "अहवाल स्कॅन करा")
    val quickDoctorPdf = LocalizedText("Doctor Report", "डॉक्टर रिपोर्ट", "डॉक्टर अहवाल")

    val showDetailedAnatomy = LocalizedText("Show detailed anatomy", "विस्तृत शरीर रचना देखें", "सविस्तर शरीर रचना पहा")
    val hideDetailedAnatomy = LocalizedText("Hide detailed anatomy", "विस्तृत जानकारी छुपाएं", "सविस्तर माहिती लपवा")
    val whereToGetHelp = LocalizedText("Where can I get help?", "मदद कहाँ मिलेगी?", "मदत कुठे मिळेल?")
    val reducedMotionLabel = LocalizedText("Reduce animations", "एनीमेशन कम करें", "ॲनिमेशन कमी करा")
    val undoLabel = LocalizedText("Undo", "पूर्ववत करें", "पूर्ववत करा")
    val editLabel = LocalizedText("Edit", "बदलें", "बदला")

    val emergencyTitle = LocalizedText(
        en = "Immediate Medical Emergency Alert",
        hi = "तत्काल चिकित्सा आपातकाल चेतावनी",
        mr = "तातडीची वैद्यकीय आणीबाणी सूचना"
    )
    val emergencyBody = LocalizedText(
        en = "The symptoms you described can be signs of a serious medical emergency. Please stop using this app and seek urgent medical care immediately.",
        hi = "आपके द्वारा बताए गए लक्षण एक गंभीर चिकित्सा आपातकाल के संकेत हो सकते हैं। कृपया इस ऐप का उपयोग बंद करें और तुरंत आपातकालीन चिकित्सा सहायता लें।",
        mr = "तुम्ही सांगितलेली लक्षणे गंभीर वैद्यकीय आणीबाणीची चिन्हे असू शकतात. कृपया त्वरित वैद्यकीय मदत घ्या."
    )
    val emergencyCall112 = LocalizedText("Call 112 (Emergency)", "112 पर कॉल करें (आपातकाल)", "112 वर कॉल करा (आणीबाणी)")
    val emergencyCall108 = LocalizedText("Call 108 (Ambulance)", "108 पर कॉल करें (एम्बुलेंस)", "108 वर कॉल करा (रुग्णवाहिका)")

    val sampleBadge = LocalizedText("DEMONSTRATION DATA", "डेमो डेटा", "प्रात्यक्षिक डेटा")

    fun layerName(layer: AnatomyLayer, lang: AppLanguage): String = when (layer) {
        AnatomyLayer.SKIN -> LocalizedText("Skin", "त्वचा", "त्वचा").get(lang)
        AnatomyLayer.MUSCULAR -> LocalizedText("Muscular", "मांसपेशियां", "स्नायू").get(lang)
        AnatomyLayer.SKELETAL -> LocalizedText("Skeletal", "कंकाल", "सांगाडा").get(lang)
        AnatomyLayer.NERVOUS -> LocalizedText("Nervous", "तंत्रिका तंत्र", "मज्जासंस्था").get(lang)
        AnatomyLayer.CIRCULATORY -> LocalizedText("Circulatory", "रक्त परिसंचरण", "रक्ताभिसरण").get(lang)
        AnatomyLayer.RESPIRATORY -> LocalizedText("Respiratory", "श्वसन तंत्र", "श्वसनसंस्था").get(lang)
        AnatomyLayer.DIGESTIVE -> LocalizedText("Digestive", "पाचन तंत्र", "पचनसंस्था").get(lang)
        AnatomyLayer.ORGANS -> LocalizedText("Organs", "प्रमुख अंग", "मुख्य अवयव").get(lang)
    }

    val symptomCategories = listOf(
        "Pain",
        "Headache",
        "Fatigue",
        "Breathing discomfort",
        "Digestive discomfort",
        "Skin-related observations",
        "Dizziness",
        "Other symptoms"
    )
}
