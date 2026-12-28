package com.example.data

/**
 * Full EN / HI / MR localized guidance, precautions, things to avoid, warning signs,
 * and common symptom indicators for every organ in the interactive 3D body explorer.
 */
data class LocalizedList(
    val en: List<String>,
    val hi: List<String>,
    val mr: List<String>
) {
    fun get(lang: AppLanguage): List<String> = when (lang) {
        AppLanguage.EN -> en
        AppLanguage.HI -> hi
        AppLanguage.MR -> mr
    }
}

data class OrganGuidance(
    val organId: String,
    val quickSymptoms: LocalizedList,
    val whatMayBeHappening: LocalizedText,
    val precautions: LocalizedList,
    val avoidList: LocalizedList,
    val warningSigns: LocalizedList,
    val conditions: LocalizedList,
    val linkedLabKeywords: List<String>
)

object AnatomyGuidanceCatalog {

    // Localized UI chrome strings for the My Body 3D Explorer (EN / HI / MR)
    val localPreviewBanner = LocalizedText(
        "Local preview • Not synced to cloud",
        "लोकल प्रीव्यू • क्लाउड से सिंक नहीं",
        "लोकल प्रीव्यू • क्लाउडशी सिंक नाही"
    )
    val signInBtn = LocalizedText("Sign In", "साइन इन", "साइन इन")
    val frontView = LocalizedText("Front", "आगे", "पुढील")
    val rightSideView = LocalizedText("R-Side", "दाएँ", "उजवी")
    val backView = LocalizedText("Back", "पीछे", "मागील")
    val leftSideView = LocalizedText("L-Side", "बाएँ", "डावी")
    val sideView = LocalizedText("Side", "साइड", "बाजू")
    val homeHeroBadge = LocalizedText("INTERACTIVE 3D ANATOMY", "इंटरैक्टिव 3D शरीर", "इंटरअॅक्टिव्ह 3D शरीर")
    val homeHeroTitle = LocalizedText("Explore My Body", "मेरे शरीर को समझें", "माझे शरीर जाणून घ्या")
    val homeHeroSubtitle = LocalizedText(
        "View Front, Side & Back organs from head to toe. Tap any part for precautions and doctor guidance.",
        "आगे, साइड और पीछे से अंग देखें। किसी भी अंग पर टैप करके सावधानियाँ व डॉक्टर मार्गदर्शन पाएँ।",
        "पुढून, बाजूने आणि मागून अवयव पहा. कोणत्याही अवयवावर टॅप करून काळजी व डॉक्टरांचे मार्गदर्शन मिळवा."
    )
    val homeHeroMeta = LocalizedText(
        "10 organs • 4 views",
        "10 अंग • 4 कोण",
        "10 अवयव • 4 कोन"
    )
    val layersLabel = LocalizedText("Layers", "परतें", "थर")
    val dragOrbitTip = LocalizedText(
        "Drag 360° • Pinch zoom • Tap organ",
        "360° घुमाएँ • ज़ूम • अंग चुनें",
        "360° फिरवा • झूम • अवयव निवडा"
    )
    val quickSystemViews = LocalizedText("Quick System Views", "त्वरित शरीर दृश्य", "त्वरित प्रणाली दृश्य")
    val individualLayers = LocalizedText("Individual Layers", "अलग-अलग परतें", "स्वतंत्र थर")
    val skinXrayOpacity = LocalizedText("Body Shell Opacity", "शरीर आवरण पारदर्शिता", "शरीर आवरण पारदर्शकता")
    val organsHeading = LocalizedText("Organs", "अंग", "अवयव")
    val healthyInfoBadge = LocalizedText("Info", "जानकारी", "माहिती")
    val loggedSymptomBadge = LocalizedText("Symptom", "लक्षण", "लक्षण")
    val urgentFlagBadge = LocalizedText("Urgent", "आपातकाल", "तातडीचे")
    val tapOrganTitle = LocalizedText(
        "Tap any organ on the 3D body",
        "3D शरीर पर किसी भी अंग को चुनें",
        "3D शरीरावरील कोणत्याही अवयवावर टॅप करा"
    )
    val tapOrganBody = LocalizedText(
        "Drag to spin the 3D model 360° (front, back, sides). Tap an organ to explain what you're feeling and get precautions, things to avoid, and doctor guidance.",
        "3D मॉडल को 360° (आगे, पीछे, साइड) घुमाएँ। किसी अंग को चुनकर अपनी परेशानी बताएँ और सावधानियाँ व डॉक्टर मार्गदर्शन पाएँ।",
        "3D मॉडेल 360° (पुढे, मागे, बाजू) फिरवा. अवयव निवडून तुमची समस्या सांगा आणि काळजी व डॉक्टरांचे मार्गदर्शन मिळवा."
    )
    val logSymptomBtn = LocalizedText("Log Symptom", "लक्षण दर्ज करें", "लक्षण नोंदवा")
    val openLessonBtn = LocalizedText("Lesson", "पाठ", "धडा")
    val checkInTitle = LocalizedText(
        "Explain what you feel here",
        "यहाँ क्या परेशानी हो रही है बताएँ",
        "येथे काय त्रास होत आहे ते सांगा"
    )
    val checkInHint = LocalizedText(
        "e.g., dull pain since morning, tightness, burning…",
        "जैसे: सुबह से हल्का दर्द, भारीपन, जलन…",
        "उदा.: सकाळपासून दुखणे, जडपणा, जळजळ…"
    )
    val painSeverityLabel = LocalizedText("Pain / Discomfort level", "दर्द / तकलीफ का स्तर", "वेदना / त्रासाची पातळी")
    val mildLabel = LocalizedText("Mild", "हल्का", "सौम्य")
    val moderateLabel = LocalizedText("Moderate", "मध्यम", "मध्यम")
    val severeLabel = LocalizedText("Severe / Hard Pain", "तेज़ दर्द / गंभीर", "तीव्र वेदना / गंभीर")
    val analyzeAndGuideBtn = LocalizedText(
        "Understand & Get Precautions",
        "समझें और सावधानियाँ पाएँ",
        "समजून घ्या व काळजी पाहा"
    )
    val saveToLogBtn = LocalizedText(
        "Save to Symptoms & Report",
        "लक्षण व रिपोर्ट में सेव करें",
        "लक्षण व रिपोर्टमध्ये सेव्ह करा"
    )
    val whatMayHappenTitle = LocalizedText(
        "What may be happening",
        "क्या कारण हो सकता है (शैक्षिक)",
        "काय घडत असू शकते (शैक्षणिक)"
    )
    val precautionsTitle = LocalizedText(
        "Precautions & Care to Take",
        "लेने योग्य सावधानियाँ और देखभाल",
        "घ्यावयाची काळजी व खबरदारी"
    )
    val avoidTitle = LocalizedText(
        "What to Avoid",
        "किन चीज़ों से बचें",
        "काय टाळावे"
    )
    val warningSignsTitle = LocalizedText(
        "Warning Signs — See a Doctor If You Notice",
        "खतरे के संकेत — दिखें तो डॉक्टर को दिखाएँ",
        "धोक्याची चिन्हे — दिसल्यास डॉक्टरांना भेटा"
    )
    val conditionsTitle = LocalizedText(
        "Common Linked Conditions (Educational)",
        "संबंधित सामान्य स्थितियाँ (शैक्षिक)",
        "संबंधित सामान्य आजार (शैक्षणिक)"
    )
    val recordedSymptomsTitle = LocalizedText(
        "Recorded Symptoms",
        "दर्ज किए गए लक्षण",
        "नोंदवलेली लक्षणे"
    )
    val relatedReportsTitle = LocalizedText(
        "Related Lab Reports",
        "संबंधित लैब रिपोर्ट",
        "संबंधित लॅब रिपोर्ट"
    )
    val noRelatedReports = LocalizedText(
        "No matching lab report saved for this organ yet.",
        "इस अंग से जुड़ी कोई लैब रिपोर्ट अभी सेव नहीं है।",
        "या अवयवाशी संबंधित कोणताही लॅब रिपोर्ट अजून सेव्ह नाही."
    )
    val emergencyGuideTitle = LocalizedText(
        "Emergency or Severe Pain Detected",
        "आपातकाल या तेज़ दर्द का संकेत",
        "तातडीची स्थिती किंवा तीव्र वेदना"
    )
    val emergencyGuideBody = LocalizedText(
        "Please do not wait or self-medicate. Seek urgent medical care immediately or book an emergency doctor visit.",
        "कृपया प्रतीक्षा न करें और स्वयं दवा न लें। तुरंत आपातकालीन चिकित्सा सहायता लें या डॉक्टर से संपर्क करें।",
        "कृपया थांबू नका किंवा स्वतः औषध घेऊ नका. तात्काळ वैद्यकीय मदत घ्या किंवा डॉक्टरांशी संपर्क साधा."
    )
    val appointmentGuideTitle = LocalizedText(
        "Recommended: Schedule a Doctor Appointment",
        "सलाह: डॉक्टर से अपॉइंटमेंट लें",
        "सल्ला: डॉक्टरांची अपॉइंटमेंट घ्या"
    )
    val appointmentGuideBody = LocalizedText(
        "Because this discomfort is moderate or persistent, prepare a structured summary report and consult a qualified doctor.",
        "चूँकि यह तकलीफ मध्यम या लगातार है, अपनी रिपोर्ट तैयार करें और योग्य डॉक्टर से परामर्श लें।",
        "हा त्रास मध्यम किंवा सातत्याने असल्याने आपला रिपोर्ट तयार करून डॉक्टरांचा सल्ला घ्या."
    )
    val call112Btn = LocalizedText("Call 112", "112 कॉल करें", "112 कॉल करा")
    val call108Btn = LocalizedText("Ambulance 108", "एम्बुलेंस 108", "रुग्णवाहिका 108")
    val findDoctorBtn = LocalizedText("Find Nearby Doctor", "पास के डॉक्टर खोजें", "जवळचे डॉक्टर शोधा")
    val prepareReportBtn = LocalizedText("Make Doctor Report", "डॉक्टर रिपोर्ट बनाएँ", "डॉक्टर रिपोर्ट बनवा")
    val locatedTitle = LocalizedText("Where it is located", "यह कहाँ स्थित है", "हे कोठे असते")
    val howItWorksTitle = LocalizedText("How it works", "यह कैसे काम करता है", "हे कसे कार्य करते")
    val relatedSystemsTitle = LocalizedText("Related systems", "संबंधित प्रणालियाँ", "संबंधित संस्था")
    val presetAll = LocalizedText("All", "सभी", "सर्व")
    val presetOrgans = LocalizedText("Organs", "अंग", "अवयव")
    val presetSkeleton = LocalizedText("Skeleton", "कंकाल", "सांगाडा")
    val presetVessels = LocalizedText("Vessels", "नसें/रक्त", "रक्तवाहिन्या")
    val presetNerves = LocalizedText("Nerves", "तंत्रिका", "मज्जातंतू")
    val legendOrgan = LocalizedText("Organ", "अंग", "अवयव")
    val legendLogged = LocalizedText("Logged", "दर्ज", "नोंदवले")
    val legendUrgent = LocalizedText("Urgent", "गंभीर", "तातडीचे")

    private val entries: Map<String, OrganGuidance> = listOf(
        OrganGuidance(
            organId = "brain",
            quickSymptoms = LocalizedList(
                listOf("Headache", "Dizziness", "Eye strain", "Poor sleep"),
                listOf("सिरदर्द", "चक्कर आना", "आँखों पर तनाव", "नींद की कमी"),
                listOf("डोकेदुखी", "चक्कर येणे", "डोळ्यांवर ताण", "झोप न लागणे")
            ),
            whatMayBeHappening = LocalizedText(
                "Discomfort around the head or brain region is often linked to tension headaches, dehydration, eye strain, poor sleep, or stress — and rarely to more serious vascular or nerve issues.",
                "सिर या मस्तिष्क क्षेत्र में तकलीफ अक्सर तनाव, पानी की कमी, आँखों की थकान, कम नींद या मानसिक दबाव से जुड़ी होती है।",
                "डोके किंवा मेंदूच्या भागात होणारा त्रास अनेकदा ताण, पाण्याची कमतरता, डोळ्यांचा थकवा किंवा अपुऱ्या झोपेशी संबंधित असू शकतो."
            ),
            precautions = LocalizedList(
                listOf("Sleep 7–9 hours on a regular schedule", "Drink water regularly throughout the day", "Rest eyes every 20 minutes during screen use", "Check blood pressure if headaches repeat"),
                listOf("रोज़ 7–9 घंटे नियमित नींद लें", "दिनभर पर्याप्त पानी पीते रहें", "स्क्रीन देखते समय हर 20 मिनट में आँखों को आराम दें", "बार-बार सिरदर्द होने पर ब्लड प्रेशर जाँचें"),
                listOf("दररोज 7–9 तास नियमित झोप घ्या", "दिवसभर पुरेसे पाणी प्या", "स्क्रीन वापरताना दर 20 मिनिटांनी डोळ्यांना विश्रांती द्या", "वारंवार डोके दुखत असल्यास रक्तदाब तपासा")
            ),
            avoidList = LocalizedList(
                listOf("Skipping meals or dehydration", "Excess caffeine or bright screen glare at night", "Taking unprescribed painkillers daily"),
                listOf("खाना छोड़ना या प्यास अनदेखी करना", "रात में अधिक कैफीन या तेज़ स्क्रीन लाइट", "डॉक्टर की सलाह के बिना रोज़ दर्द की दवा लेना"),
                listOf("जेवण टाळणे किंवा कमी पाणी पिणे", "रात्री जास्त कॅफीन किंवा प्रखर स्क्रीन प्रकाश", "डॉक्टरांच्या सल्ल्याशिवाय रोज वेदनाशामक गोळ्या घेणे")
            ),
            warningSigns = LocalizedList(
                listOf("Sudden face drooping or arm weakness", "Slurred speech or sudden confusion", "Worst-ever sudden headache", "Loss of consciousness or seizure"),
                listOf("अचानक चेहरा झुकना या हाथ में कमज़ोरी", "बोलने में दिक्कत या भ्रम", "अचानक असहनीय तेज़ सिरदर्द", "बेहोशी या दौरा पड़ना"),
                listOf("अचानक चेहरा वाकणे किंवा हाताला अशक्तपणा", "बोलण्यात अडथळा किंवा गोंधळ", "अचानक असह्य तीव्र डोकेदुखी", "बेशुद्धी किंवा झटके येणे")
            ),
            conditions = LocalizedList(
                listOf("Tension headache", "Migraine", "Eye strain", "Sleep disorder", "Vertigo"),
                listOf("तनाव सिरदर्द", "माइग्रेन", "आँखों की थकान", "नींद विकार", "चक्कर"),
                listOf("ताण डोकेदुखी", "मायग्रेन", "डोळ्यांचा ताण", "झोपेचा त्रास", "गरगरणे")
            ),
            linkedLabKeywords = listOf("vitamin b12", "blood pressure", "glucose", "sodium", "cbc")
        ),
        OrganGuidance(
            organId = "thyroid",
            quickSymptoms = LocalizedList(
                listOf("Neck swelling", "Fatigue", "Weight change", "Voice hoarseness"),
                listOf("गले में सूजन", "थकान", "वजन में बदलाव", "आवाज़ भारी होना"),
                listOf("गळ्याला सूज", "थकवा", "वजनात बदल", "आवाज बसणे")
            ),
            whatMayBeHappening = LocalizedText(
                "The thyroid regulates metabolism, energy, and temperature. Swelling, unusual fatigue, or rapid pulse changes can reflect thyroid hormone imbalance or local throat irritation.",
                "थायराइड ऊर्जा, मेटाबॉलिज़्म और शरीर का तापमान नियंत्रित करता है। गले में सूजन या थकान हार्मोन असंतुलन का संकेत हो सकती है।",
                "थायरॉईड ग्रंथी ऊर्जा व तापमान नियंत्रित करते. गळ्याजवळ सूज किंवा थकवा हार्मोन बदलाचे लक्षण असू शकते."
            ),
            precautions = LocalizedList(
                listOf("Eat balanced meals with iodized salt", "Get TSH/T3/T4 blood tests if advised", "Track energy, weight, and sleep changes"),
                listOf("संतुलित भोजन और आयोडीन युक्त नमक लें", "सलाह मिलने पर TSH/T3/T4 जाँच कराएँ", "ऊर्जा, वजन और नींद के बदलाव दर्ज करें"),
                listOf("संतुलित आहार व आयोडीनयुक्त मीठ वापरा", "सल्ल्यानुसार TSH/T3/T4 रक्ततपासणी करा", "ऊर्जा, वजन व झोपेतील बदल नोंदवा")
            ),
            avoidList = LocalizedList(
                listOf("Stopping thyroid medicine without asking your doctor", "Excess unregulated iodine supplements"),
                listOf("डॉक्टर से पूछे बिना थायराइड दवा बंद करना", "बिना सलाह अधिक आयोडीन सप्लीमेंट लेना"),
                listOf("डॉक्टरांना न विचारता थायरॉईड गोळी बंद करणे", "अनावश्यक आयोडीन सप्लिमेंट्स घेणे")
            ),
            warningSigns = LocalizedList(
                listOf("Difficulty swallowing or breathing", "Fast enlarging neck lump", "Severe heart palpitations or fever"),
                listOf("निगलने या सांस लेने में तकलीफ", "गले की गाँठ तेज़ी से बढ़ना", "तेज़ धड़कन या तेज़ बुखार"),
                listOf("गिळताना किंवा श्वास घेताना त्रास", "गळ्याची गाठ वेगाने वाढणे", "हृदयाचे ठोके खूप वाढणे किंवा ताप")
            ),
            conditions = LocalizedList(
                listOf("Hypothyroidism", "Hyperthyroidism", "Thyroid nodule", "Throat irritation"),
                listOf("हाइपोथायराइडिज़्म", "हाइपरथायराइडिज़्म", "थायराइड नोड्यूल", "गले की खराश"),
                listOf("हायपोथायरॉईडीझम", "हायपरथायरॉईडीझम", "थायरॉईड गाठ", "घसा खवखवणे")
            ),
            linkedLabKeywords = listOf("tsh", "t3", "t4", "thyroid")
        ),
        OrganGuidance(
            organId = "heart",
            quickSymptoms = LocalizedList(
                listOf("Chest tightness", "Fast heartbeat", "Shortness of breath", "Fatigue"),
                listOf("सीने में जकड़न", "तेज़ धड़कन", "सांस फूलना", "थकान"),
                listOf("छातीत जडपणा", "धडधड वाढणे", "धाप लागणे", "थकवा")
            ),
            whatMayBeHappening = LocalizedText(
                "Chest or heart-area sensations may come from muscle strain, acid reflux, anxiety, or high exertion — OR from urgent cardiac issues that must be ruled out promptly by a doctor.",
                "सीने में तकलीफ मांसपेशी खिंचाव, एसिडिटी, तनाव या दिल से जुड़ी किसी गंभीर स्थिति के कारण हो सकती है — इसलिए सतर्क रहें।",
                "छातीतील त्रास स्नायू ताण, अॅसिडिटी, ताण किंवा हृदयाच्या गंभीर समस्येमुळे असू शकतो — त्यामुळे त्वरित लक्ष द्या."
            ),
            precautions = LocalizedList(
                listOf("Rest calmly and sit upright if uncomfortable", "Track blood pressure, sleep, and stress regularly", "Walk daily and eat heart-friendly whole foods", "Seek prompt checkup for recurring chest discomfort"),
                listOf("तकलीफ हो तो शांत बैठें और आराम करें", "ब्लड प्रेशर, नींद और तनाव नियमित जाँचें", "रोज़ टहलें और हल्का पौष्टिक भोजन लें", "बार-बार सीने में दर्द हो तो डॉक्टर से जाँच कराएँ"),
                listOf("त्रास झाल्यास शांत बसा व विश्रांती घ्या", "रक्तदाब, झोप व ताण नियमित तपासा", "रोज चाला व हृदयपूरक संतुलित आहार घ्या", "वारंवार छातीत दुखत असल्यास डॉक्टरांना दाखवा")
            ),
            avoidList = LocalizedList(
                listOf("Ignoring chest pain or pressure", "Heavy exertion during discomfort", "Smoking, excess salt, and deep-fried foods"),
                listOf("सीने के दर्द या दबाव को अनदेखा करना", "तकलीफ के दौरान भारी मेहनत करना", "धूम्रपान, अधिक नमक और तला हुआ भोजन"),
                listOf("छातीतील वेदना किंवा दाब दुर्लक्ष करणे", "त्रास असताना जड काम करणे", "धूम्रपान, जास्त मीठ व तळलेले पदार्थ")
            ),
            warningSigns = LocalizedList(
                listOf("Squeezing chest pain lasting over 5 minutes", "Pain spreading to left arm, jaw, or back", "Cold sweat, nausea, or sudden fainting", "Severe shortness of breath at rest"),
                listOf("5 मिनट से अधिक सीने में दबाव या दर्द", "बाएँ हाथ, जबड़े या पीठ तक दर्द फैलना", "ठंडा पसीना, जी मिचलाना या चक्कर आना", "आराम में भी सांस फूलना"),
                listOf("5 मिनिटांपेक्षा जास्त छातीत दाब किंवा वेदना", "डावा हात, जबडा किंवा पाठीत वेदना पसरणे", "थंड घाम, मळमळ किंवा चक्कर", "विश्रांतीमध्येही तीव्र धाप लागणे")
            ),
            conditions = LocalizedList(
                listOf("High blood pressure", "Arrhythmia", "Acid reflux mimic", "Coronary heart risk"),
                listOf("हाई ब्लड प्रेशर", "अनियमित धड़कन", "एसिडिटी से सीने में दर्द", "हृदय रोग जोखिम"),
                listOf("उच्च रक्तदाब", "अनियमित ठोके", "अॅसिडिटीमुळे छातीत जळजळ", "हृदयविकाराचा धोका")
            ),
            linkedLabKeywords = listOf("cholesterol", "ldl", "hdl", "triglyceride", "troponin", "ecg", "bp", "hemoglobin")
        ),
        OrganGuidance(
            organId = "lungs",
            quickSymptoms = LocalizedList(
                listOf("Cough", "Shortness of breath", "Chest pain on inhale", "Wheezing"),
                listOf("खाँसी", "सांस फूलना", "सांस लेते समय दर्द", "घरघराहट"),
                listOf("खोकला", "धाप लागणे", "श्वास घेताना दुखणे", "घरघर होणे")
            ),
            whatMayBeHappening = LocalizedText(
                "Breathing discomfort or cough commonly relates to dust, pollution, seasonal viral infection, allergy, or asthma irritation in the airways.",
                "खाँसी या सांस लेने में तकलीफ अक्सर धूल, प्रदूषण, मौसम के वायरल संक्रमण, एलर्जी या अस्थमा से जुड़ी हो सकती है।",
                "खोकला किंवा श्वासाचा त्रास धूळ, प्रदूषण, व्हायरल संसर्ग, अॅलर्जी किंवा दम्याच्या त्रासाशी संबंधित असू शकतो."
            ),
            precautions = LocalizedList(
                listOf("Use mask protection in dusty or polluted air", "Stay well hydrated and try warm steam gently", "Practice slow, calm breathing exercises", "Keep rooms well ventilated"),
                listOf("धूल या प्रदूषण वाले स्थान पर मास्क लगाएँ", "पर्याप्त पानी पिएँ और हल्की भाप लें", "धीमे और शांत श्वास अभ्यास करें", "कमरे में ताज़ी हवा का प्रवाह रखें"),
                listOf("धूळ किंवा प्रदूषित ठिकाणी मास्क वापरा", "पुरेसे पाणी प्या व सौम्य वाफ घ्या", "शांत श्वसन व्यायाम करा", "घरात स्वच्छ हवा येऊ द्या")
            ),
            avoidList = LocalizedList(
                listOf("Smoking, vaping, and indoor smoke", "Heavy cold drinks or dust exposure", "Ignoring persistent cough lasting over 2 weeks"),
                listOf("धूम्रपान, वेपिंग और घर के अंदर धुआँ", "धूल और ठंडी धुंध में अधिक रहना", "2 हफ्ते से ज़्यादा खाँसी को अनदेखा करना"),
                listOf("धूम्रपान व घरातील धूर", "जास्त धूळ व प्रदूषित हवा", "2 आठवड्यांहून अधिक खोकल्याकडे दुर्लक्ष करणे")
            ),
            warningSigns = LocalizedList(
                listOf("Severe difficulty breathing or gasping", "Bluish lips or fingertips", "Coughing up blood", "Sharp chest pain with fever"),
                listOf("सांस लेने में बहुत कठिनाई", "होंठ या उँगलियाँ नीली पड़ना", "खाँसी में खून आना", "बुखार के साथ सीने में तेज़ दर्द"),
                listOf("श्वास घेण्यास तीव्र त्रास", "ओठ किंवा बोटे निळसर पडणे", "खोकल्यातून रक्त येणे", "तापासह छातीत तीक्ष्ण वेदना")
            ),
            conditions = LocalizedList(
                listOf("Asthma", "Respiratory infection", "Bronchitis", "Allergic rhinitis"),
                listOf("अस्थमा", "श्वसन संक्रमण", "ब्रोंकाइटिस", "एलर्जिक राइनाइटिस"),
                listOf("दमा", "श्वसन संसर्ग", "ब्राँकायटिस", "अॅलर्जीक सर्दी")
            ),
            linkedLabKeywords = listOf("spo2", "oxygen", "cbc", "wbc", "esr", "crp", "x-ray")
        ),
        OrganGuidance(
            organId = "liver",
            quickSymptoms = LocalizedList(
                listOf("Right-side heaviness", "Nausea", "Fatigue", "Loss of appetite"),
                listOf("दाईं ओर भारीपन", "मतली", "थकान", "भूख कम लगना"),
                listOf("उजव्या बाजूला जडपणा", "मळमळ", "थकवा", "भूक मंदावणे")
            ),
            whatMayBeHappening = LocalizedText(
                "Heaviness under the right ribcage or fatigue can be connected to digestion, fatty liver strain, viral irritation, or medication load on the liver.",
                "दाईं पसली के नीचे भारीपन या थकान पाचन, फैटी लिवर, वायरल संक्रमण या अधिक दवाओं के प्रभाव से हो सकती है।",
                "उजव्या बरगडीखाली जडपणा किंवा थकवा पचन, फॅटी लिव्हर, व्हायरल संसर्ग किंवा औषधांच्या भाराशी संबंधित असू शकतो."
            ),
            precautions = LocalizedList(
                listOf("Eat home-cooked fruits, vegetables, and whole grains", "Stay active and maintain a healthy weight", "Follow advised liver enzyme (LFT) checkups", "Drink clean, boiled, or filtered water"),
                listOf("घर का सादा और पौष्टिक भोजन खाएँ", "सक्रिय रहें और वजन संतुलित रखें", "डॉक्टर की सलाह से LFT जाँच कराएँ", "साफ व फ़िल्टर पानी पिएँ"),
                listOf("घरगुती संतुलित व हलका आहार घ्या", "सक्रिय राहा व वजन नियंत्रणात ठेवा", "डॉक्टरांच्या सल्ल्याने LFT तपासणी करा", "स्वच्छ व उकळलेले पाणी प्या")
            ),
            avoidList = LocalizedList(
                listOf("Alcohol consumption", "Excess fried, sugary, or oily food", "Unnecessary painkillers or herbal mixes"),
                listOf("शराब का सेवन", "अधिक तला, मीठा या तैलीय भोजन", "बिना सलाह अधिक दर्द की दवा या अनजाने नुस्खे"),
                listOf("दारूचे सेवन", "अति तळलेले, गोड किंवा तेलकट अन्न", "डॉक्टरांशिवाय जास्त वेदनाशामक गोळ्या")
            ),
            warningSigns = LocalizedList(
                listOf("Yellowing of eyes or skin (jaundice)", "Dark tea-colored urine", "Persistent vomiting or abdominal swelling", "Severe right-upper abdominal pain"),
                listOf("आँखों या त्वचा का पीला पड़ना (पीलिया)", "गहरा पीला या चाय जैसा पेशाब", "लगातार उल्टी या पेट में सूजन", "पेट के दाएँ हिस्से में तेज़ दर्द"),
                listOf("डोळे किंवा त्वचा पिवळसर होणे (कावीळ)", "गडद पिवळी लघवी", "सतत उलट्या किंवा पोट फुगणे", "उजव्या वरच्या पोटात तीव्र वेदना")
            ),
            conditions = LocalizedList(
                listOf("Fatty liver", "Hepatitis", "Liver strain", "Gallbladder overlap"),
                listOf("फैटी लिवर", "हेपेटाइटिस", "लिवर तनाव", "पित्ताशय की परेशानी"),
                listOf("फॅटी लिव्हर", "हेपॅटायटिस", "लिव्हरवर ताण", "पित्ताशयाचा त्रास")
            ),
            linkedLabKeywords = listOf("alt", "sgpt", "ast", "sgot", "bilirubin", "lft", "liver")
        ),
        OrganGuidance(
            organId = "stomach",
            quickSymptoms = LocalizedList(
                listOf("Acidity / burning", "Bloating", "Upper pain", "Nausea"),
                listOf("एसिडिटी / जलन", "गैस / भारीपन", "ऊपरी पेट दर्द", "मतली"),
                listOf("अॅसिडिटी / जळजळ", "गॅस / पोटफुगी", "वरच्या पोटात दुखणे", "मळमळ")
            ),
            whatMayBeHappening = LocalizedText(
                "Upper abdominal discomfort or burning is frequently caused by acid reflux, gastritis, irregular meal gaps, spicy food, or stress affecting digestion.",
                "ऊपरी पेट में दर्द या जलन अक्सर एसिडिटी, गैस्ट्राइटिस, असमय भोजन, मसालेदार खाने या तनाव के कारण होती है।",
                "वरच्या पोटात दुखणे किंवा जळजळ बहुतेक वेळा अॅसिडिटी, गॅस्ट्रायटिस, अनियमित जेवण किंवा ताणामुळे होते."
            ),
            precautions = LocalizedList(
                listOf("Eat smaller meals on regular timings", "Drink enough water between meals", "Sit upright 2–3 hours after dinner", "Include soft fiber and probiotics like curd"),
                listOf("छोटे-छोटे भोजन नियमित समय पर करें", "दिनभर पर्याप्त पानी पिएँ", "रात के खाने के बाद तुरंत न सोएँ", "दही और हल्का फाइबर युक्त आहार लें"),
                listOf("वेळेवर हलके व थोडे-थोडे जेवण करा", "दिवसभर पुरेसे पाणी प्या", "रात्री जेवणानंतर 2–3 तास ताठ बसा/चाला", "दही व हलके फायबरयुक्त अन्न घ्या")
            ),
            avoidList = LocalizedList(
                listOf("Very spicy, oily, or sour late-night food", "Long empty-stomach gaps & excess tea/coffee", "Taking NSAID painkillers on an empty stomach"),
                listOf("अधिक तीखा, तला या देर रात का भोजन", "लंबे समय तक खाली पेट रहना व अधिक चाय/कॉफी", "खाली पेट दर्द की दवा लेना"),
                listOf("अति तिखट, तेलकट व रात्री उशिराचे जेवण", "जास्त वेळ उपाशी राहणे व अति चहा/कॉफी", "उपाशीपोटी वेदनाशामक गोळी घेणे")
            ),
            warningSigns = LocalizedList(
                listOf("Vomiting blood or black tarry stools", "Severe sharp or worsening abdominal pain", "Unable to keep fluids down", "Unexplained weight loss"),
                listOf("उल्टी में खून या काला मल", "लगातार बढ़ने वाला तेज़ पेट दर्द", "पानी भी न टिक पाना", "बिना कारण वजन घटना"),
                listOf("उलटीत रक्त किंवा काळी शौच", "सतत वाढणारी तीव्र पोटदुखी", "पाणीसुद्धा न टिकणे", "अकारण वजन कमी होणे")
            ),
            conditions = LocalizedList(
                listOf("Acid reflux / GERD", "Gastritis", "Indigestion", "Stomach ulcer risk"),
                listOf("एसिड रिफ्लक्स / GERD", "गैस्ट्राइटिस", "अपच", "अल्सर का जोखिम"),
                listOf("अॅसिड रिफ्लक्स", "गॅस्ट्रायटिस", "अपचन", "अल्सरचा धोका")
            ),
            linkedLabKeywords = listOf("h. pylori", "hemoglobin", "cbc", "amylase")
        ),
        OrganGuidance(
            organId = "pancreas",
            quickSymptoms = LocalizedList(
                listOf("Deep upper pain", "Excess thirst", "Fatigue", "Nausea"),
                listOf("गहरा ऊपरी दर्द", "अधिक प्यास", "थकान", "मतली"),
                listOf("खोल वरच्या पोटात दुखणे", "जास्त तहान", "थकवा", "मळमळ")
            ),
            whatMayBeHappening = LocalizedText(
                "The pancreas supports digestion and blood sugar balance. Pain radiating to the back, nausea, or unusual thirst and fatigue deserve prompt medical review.",
                "अग्न्याशय पाचन और ब्लड शुगर नियंत्रण में मदद करता है। पीठ तक फैलने वाला दर्द या अत्यधिक प्यास डॉक्टर से दिखानी चाहिए।",
                "स्वादुपिंड पचन व रक्तातील साखर नियंत्रित करते. पाठीत जाणारी वेदना किंवा जास्त तहान असल्यास डॉक्टरांचा सल्ला घ्या."
            ),
            precautions = LocalizedList(
                listOf("Choose low-sugar, whole-grain balanced meals", "Check fasting glucose / HbA1c periodically", "Stay physically active and hydrated"),
                listOf("कम चीनी और साबुत अनाज वाला भोजन लें", "समय-समय पर ब्लड शुगर / HbA1c जाँचें", "नियमित व्यायाम और पर्याप्त पानी लें"),
                listOf("कमी साखरेचा व संतुलित आहार घ्या", "वेळोवेळी ब्लड शुगर / HbA1c तपासा", "नियमित व्यायाम व पुरेसे पाणी घ्या")
            ),
            avoidList = LocalizedList(
                listOf("Alcohol and very heavy high-fat meals", "Sugary drinks and processed snacks", "Ignoring pain radiating straight to your back"),
                listOf("शराब और बहुत अधिक वसायुक्त भोजन", "मीठे पेय और पैकेट वाले स्नैक्स", "पीठ तक फैलते पेट दर्द को अनदेखा करना"),
                listOf("दारू व खूप तेलकट अन्न", "गोड पेये व प्रक्रिया केलेले पदार्थ", "पाठीपर्यंत जाणारी पोटदुखी दुर्लक्ष करणे")
            ),
            warningSigns = LocalizedList(
                listOf("Severe upper belly pain radiating to back", "Persistent vomiting and fever", "Extreme thirst with dizziness or rapid breathing"),
                listOf("पीठ तक फैलने वाला असहनीय पेट दर्द", "लगातार उल्टी और बुखार", "चक्कर या तेज़ सांस के साथ अत्यधिक प्यास"),
                listOf("पाठीत जाणारी तीव्र पोटदुखी", "सतत उलट्या आणि ताप", "चक्कर किंवा जलद श्वासासह अति तहान")
            ),
            conditions = LocalizedList(
                listOf("Blood sugar imbalance", "Diabetes awareness", "Pancreatitis risk"),
                listOf("ब्लड शुगर असंतुलन", "डायबिटीज़ जागरूकता", "अग्न्याशय सूजन जोखिम"),
                listOf("रक्तशर्करा असंतुलन", "मधुमेह जागरूकता", "स्वादुपिंड सूज धोका")
            ),
            linkedLabKeywords = listOf("hba1c", "glucose", "sugar", "amylase", "lipase")
        ),
        OrganGuidance(
            organId = "kidneys",
            quickSymptoms = LocalizedList(
                listOf("Lower back ache", "Burning urine", "Swelling in feet", "Dark urine"),
                listOf("कमर के निचले हिस्से में दर्द", "पेशाब में जलन", "पैरों में सूजन", "गहरा पेशाब"),
                listOf("कंबरेच्या बाजूला दुखणे", "लघवीत जळजळ", "पायाला सूज", "गडद लघवी")
            ),
            whatMayBeHappening = LocalizedText(
                "Lower back or flank discomfort and urine changes may relate to dehydration, urinary tract irritation, kidney stones, or muscle strain.",
                "कमर के पास दर्द या पेशाब में बदलाव पानी की कमी, यूरिन इन्फेक्शन, पथरी या मांसपेशी खिंचाव से जुड़ा हो सकता है।",
                "कंबरेजवळील वेदना किंवा लघवीतील बदल पाण्याची कमतरता, मूत्रसंसर्ग किंवा मूतखड्याशी संबंधित असू शकतात."
            ),
            precautions = LocalizedList(
                listOf("Sip adequate clean water throughout the day", "Do not hold urine for long hours", "Monitor blood pressure and kidney lab markers"),
                listOf("दिनभर पर्याप्त साफ पानी पिएँ", "पेशाब को लंबे समय तक न रोकें", "ब्लड प्रेशर और किडनी जाँच (Creatinine) ध्यान रखें"),
                listOf("दिवसभर पुरेसे स्वच्छ पाणी प्या", "लघवी जास्त वेळ रोखून ठेवू नका", "रक्तदाब व क्रिएटिनिन रिपोर्ट तपासा")
            ),
            avoidList = LocalizedList(
                listOf("Very high salt intake and excess packaged foods", "Frequent unprescribed painkillers", "Low water intake in hot weather"),
                listOf("बहुत अधिक नमक व पैकेट वाला खाना", "बिना सलाह बार-बार दर्द की दवा लेना", "गर्मी में कम पानी पीना"),
                listOf("जास्त मीठ व प्रक्रिया केलेले पदार्थ", "वारंवार डॉक्टरांशिवाय वेदनाशामक गोळ्या", "उन्हाळ्यात कमी पाणी पिणे")
            ),
            warningSigns = LocalizedList(
                listOf("Severe sharp flank pain in waves", "Blood in urine or very little urine", "Fever with chills while urinating", "Sudden ankle or face swelling"),
                listOf("कमर से पेट की ओर तेज़ लहरदार दर्द", "पेशाब में खून या बहुत कम पेशाब आना", "ठंड व बुखार के साथ पेशाब में तकलीफ", "चेहरे या टखनों में अचानक सूजन"),
                listOf("कंबरेतून तीव्र लहरदार वेदना", "लघवीत रक्त किंवा खूप कमी लघवी", "थंडी-तापासह लघवीत त्रास", "चेहरा किंवा घोट्यांना अचानक सूज")
            ),
            conditions = LocalizedList(
                listOf("Urinary infection (UTI)", "Kidney stone risk", "Dehydration strain", "BP-linked kidney care"),
                listOf("यूरिन इन्फेक्शन (UTI)", "किडनी स्टोन जोखिम", "डिहाइड्रेशन", "ब्लड प्रेशर देखभाल"),
                listOf("मूत्रसंसर्ग (UTI)", "मूतखड्याचा धोका", "पाण्याची कमतरता", "रक्तदाब काळजी")
            ),
            linkedLabKeywords = listOf("creatinine", "urea", "egfr", "uric", "urine", "kidney")
        ),
        OrganGuidance(
            organId = "intestines",
            quickSymptoms = LocalizedList(
                listOf("Cramping", "Bloating / gas", "Loose motions", "Constipation"),
                listOf("मरोड़", "गैस / सूजन", "दस्त", "कब्ज़"),
                listOf("पोटात गोळे", "गॅस / पोटफुगी", "जुलाब", "बद्धकोष्ठता")
            ),
            whatMayBeHappening = LocalizedText(
                "Lower abdominal cramps, gas, constipation, or loose stools often stem from hydration gaps, low fiber, food sensitivity, or mild digestive infections.",
                "निचले पेट में मरोड़, गैस, कब्ज़ या दस्त अक्सर पानी व फाइबर की कमी, असंतुलित खाने या पेट के हल्के संक्रमण से होते हैं।",
                "खालच्या पोटात गोळे, गॅस, बद्धकोष्ठता किंवा जुलाब कमी पाणी, फायबरची कमतरता किंवा पचनाच्या संसर्गामुळे होऊ शकतात."
            ),
            precautions = LocalizedList(
                listOf("Eat fiber-rich vegetables, fruits, and oats", "Hydrate with ORS or clean water during loose stools", "Wash hands well before meals"),
                listOf("सब्ज़ियाँ, फल और फाइबर युक्त भोजन खाएँ", "दस्त में ORS या साफ पानी लेते रहें", "भोजन से पहले हाथ अच्छी तरह धोएँ"),
                listOf("भाज्या, फळे व फायबरयुक्त अन्न खा", "जुलाब असल्यास ORS व स्वच्छ पाणी घ्या", "जेवणापूर्वी हात स्वच्छ धुवा")
            ),
            avoidList = LocalizedList(
                listOf("Street/uncovered food during upset stomach", "Dehydration and skipping fluids", "Excess junk food and carbonated drinks"),
                listOf("पेट खराब होने पर बाहर का खुला खाना", "पानी कम पीना", "अधिक जंक फूड और कोल्ड ड्रिंक्स"),
                listOf("पोट बिघडल्यास उघड्यावरील अन्न", "पाण्याची कमतरता", "जास्त जंक फूड व कोल्ड ड्रिंक्स")
            ),
            warningSigns = LocalizedList(
                listOf("Severe lower-right abdominal pain", "Blood in stool or black stool", "High fever with persistent vomiting", "Dizziness or severe dehydration"),
                listOf("निचले दाएँ पेट में तेज़ दर्द", "मल में खून या काला मल", "तेज़ बुखार और लगातार उल्टी", "चक्कर आना या अधिक डिहाइड्रेशन"),
                listOf("उजव्या खालच्या पोटात तीव्र दुखणे", "शौचातून रक्त किंवा काळी शौच", "उच्च ताप व सतत उलट्या", "चक्कर किंवा तीव्र निर्जलीकरण")
            ),
            conditions = LocalizedList(
                listOf("Constipation", "IBS / gut sensitivity", "Gastroenteritis", "Food intolerance"),
                listOf("कब्ज़", "पाचन संवेदनशीलता", "पेट का संक्रमण", "फूड एलर्जी"),
                listOf("बद्धकोष्ठता", "पोटाची संवेदनशीलता", "पोटाचा संसर्ग", "अन्न अॅलर्जी")
            ),
            linkedLabKeywords = listOf("stool", "cbc", "wbc", "hemoglobin", "crp")
        ),
        OrganGuidance(
            organId = "bladder",
            quickSymptoms = LocalizedList(
                listOf("Frequent urination", "Burning", "Lower pressure", "Incomplete feel"),
                listOf("बार-बार पेशाब", "जलन", "निचले हिस्से में दबाव", "अधूरा महसूस होना"),
                listOf("वारंवार लघवी", "जळजळ", "खालच्या पोटात दाब", "अपूर्ण वाटणे")
            ),
            whatMayBeHappening = LocalizedText(
                "Pelvic pressure or burning when passing urine commonly reflects concentrated urine from low water intake or a urinary tract infection needing clinician assessment.",
                "पेशाब में जलन या दबाव अक्सर कम पानी पीने से या यूरिन इन्फेक्शन (UTI) के कारण हो सकता है।",
                "लघवी करताना जळजळ किंवा दाब कमी पाणी प्यायल्यामुळे किंवा मूत्रसंसर्गामुळे (UTI) होऊ शकतो."
            ),
            precautions = LocalizedList(
                listOf("Drink plenty of clean water every day", "Empty the bladder regularly when needed", "Maintain gentle personal hygiene"),
                listOf("रोज़ पर्याप्त साफ पानी पिएँ", "जरूरत पड़ने पर पेशाब समय से करें", "साफ-सफाई का नियमित ध्यान रखें"),
                listOf("दररोज पुरेसे स्वच्छ पाणी प्या", "गरज वाटल्यास वेळेवर लघवी करा", "स्वच्छतेची योग्य काळजी घ्या")
            ),
            avoidList = LocalizedList(
                listOf("Holding urine for long periods", "Excessive caffeinated or sugary fizzy drinks", "Self-starting antibiotics without a test"),
                listOf("लंबे समय तक पेशाब रोकना", "अधिक कैफीन और मीठे सोडा पेय", "बिना जाँच खुद एंटीबायोटिक लेना"),
                listOf("लघवी जास्त वेळ रोखून धरणे", "अति कॅफीन व गोड सोडा पेये", "तपासणीशिवाय स्वतः अँटिबायोटिक घेणे")
            ),
            warningSigns = LocalizedList(
                listOf("Blood visible in urine", "Fever, chills, or nausea", "Unable to pass urine (emergency)", "Pain spreading up to lower back"),
                listOf("पेशाब में खून दिखना", "बुखार, ठंड या मतली", "पेशाब बिल्कुल रुक जाना (आपातकाल)", "दर्द का कमर तक फैलना"),
                listOf("लघवीत रक्त दिसणे", "ताप, थंडी किंवा मळमळ", "लघवी पूर्णपणे थांबणे (तातडीचे)", "वेदना कंबरेकडे पसरणे")
            ),
            conditions = LocalizedList(
                listOf("Bladder irritation", "UTI", "Dehydration", "Pelvic pressure"),
                listOf("मूत्राशय जलन", "UTI", "डिहाइड्रेशन", "निचला दबाव"),
                listOf("मूत्राशयाची जळजळ", "मूत्रसंसर्ग", "पाण्याची कमतरता", "खालचा दाब")
            ),
            linkedLabKeywords = listOf("urine", "pus", "nitrite", "wbc", "creatinine")
        )
    ).associateBy { it.organId }

    fun forOrgan(organId: String): OrganGuidance =
        entries[organId.lowercase()] ?: entries.getValue("heart")
}
