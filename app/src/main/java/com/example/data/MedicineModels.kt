package com.example.data

/**
 * Structured educational medicine guide returned by Firebase AI Logic (Gemini).
 * Always non-prescriptive and clearly reminds users to follow their doctor/pharmacist.
 */
data class MedicineGuideInfo(
    val medicineName: String,
    val activeIngredient: String,
    val category: String,
    val scannedCode: String = "",
    val confidenceNote: String = "",
    val usesAndSymptoms: List<String> = emptyList(),
    val howItWorks: String = "",
    val whenToTake: List<String> = emptyList(),
    val expectedResults: String = "",
    val sideEffects: List<String> = emptyList(),
    val precautionsAndAvoid: List<String> = emptyList(),
    val warningSigns: List<String> = emptyList(),
    val pharmacistQuestions: List<String> = emptyList(),
    val relatedOrgans: List<String> = emptyList(),
    val safetyNote: String = ""
) {
    fun toReadableText(): String = buildString {
        append(medicineName)
        if (activeIngredient.isNotBlank()) append(" ($activeIngredient)")
        appendLine()
        if (usesAndSymptoms.isNotEmpty()) {
            appendLine(usesAndSymptoms.joinToString(". "))
        }
        if (howItWorks.isNotBlank()) appendLine(howItWorks)
        if (whenToTake.isNotEmpty()) appendLine(whenToTake.joinToString(". "))
        if (expectedResults.isNotBlank()) appendLine(expectedResults)
        if (safetyNote.isNotBlank()) append(safetyNote)
    }.trim()
}

sealed interface MedicineGuideUiState {
    data object Idle : MedicineGuideUiState
    data class Loading(val statusText: String) : MedicineGuideUiState
    data class Success(
        val info: MedicineGuideInfo,
        val modelUsed: String = ""
    ) : MedicineGuideUiState
    data class Error(val message: String) : MedicineGuideUiState
}

/**
 * Complete EN / HI / MR localization for the Medicine & QR Guide tab.
 */
object MedicineStrings {
    val tabChat = LocalizedText("Health Chat", "स्वास्थ्य चैट", "आरोग्य चॅट")
    val tabMedicine = LocalizedText("Medicine & QR", "दवा और QR", "औषध व QR")

    val shortcutChip = LocalizedText(
        "Identify medicine or scan QR",
        "दवा पहचानें या QR स्कैन करें",
        "औषध ओळखा किंवा QR स्कॅन करा"
    )

    val cardTitle = LocalizedText(
        "Medicine Identifier & QR Guide",
        "दवा पहचान और QR गाइड",
        "औषध ओळख आणि QR मार्गदर्शक"
    )
    val cardSubtitle = LocalizedText(
        "Scan a medicine strip, box, or QR/barcode — or type the name to understand uses, timing, effects, symptoms, and expected results.",
        "दवा के पत्ते, डिब्बे या QR/बारकोड को स्कैन करें — या नाम लिखकर उपयोग, समय, असर, लक्षण और अपेक्षित परिणाम समझें।",
        "औषधाचे पान, बॉक्स किंवा QR/बारकोड स्कॅन करा — किंवा नाव लिहून उपयोग, वेळ, परिणाम, लक्षणे आणि अपेक्षित सुधारणा समजून घ्या."
    )

    val scanCameraBtn = LocalizedText("Scan Pack / QR", "कैमरा से स्कैन", "कॅमेऱ्याने स्कॅन")
    val pickPhotoBtn = LocalizedText("Upload QR / Photo", "फ़ोटो / QR चुनें", "फोटो / QR निवडा")
    val inputLabel = LocalizedText(
        "Medicine name, salt, or QR code",
        "दवा का नाम, सॉल्ट या QR कोड",
        "औषधाचे नाव, घटक किंवा QR कोड"
    )
    val inputPlaceholder = LocalizedText(
        "e.g., Paracetamol 500 mg, Cetirizine, ORS…",
        "जैसे: Paracetamol 500 mg, Cetirizine, ORS…",
        "उदा.: Paracetamol 500 mg, Cetirizine, ORS…"
    )
    val analyzeBtn = LocalizedText(
        "Identify & Explain Medicine",
        "दवा पहचानें और समझाएँ",
        "औषध ओळखा व समजावून सांगा"
    )
    val clearBtn = LocalizedText("Clear", "हटाएँ", "साफ करा")
    val retryBtn = LocalizedText("Try Again", "पुनः प्रयास करें", "पुन्हा प्रयत्न करा")

    val qrDetectedLabel = LocalizedText("QR / Barcode detected", "QR / बारकोड मिला", "QR / बारकोड सापडला")
    val scanningStatus = LocalizedText(
        "Scanning QR/barcode & analyzing medicine…",
        "QR/बारकोड स्कैन और दवा विश्लेषण हो रहा है…",
        "QR/बारकोड स्कॅन आणि औषध विश्लेषण सुरू आहे…"
    )
    val photoAttachedLabel = LocalizedText("Medicine image ready", "दवा की फ़ोटो तैयार", "औषधाचा फोटो तयार")

    val usesTitle = LocalizedText(
        "Uses & Symptoms It Helps With",
        "उपयोग और संबंधित लक्षण",
        "उपयोग व संबंधित लक्षणे"
    )
    val howItWorksTitle = LocalizedText(
        "How It Works & Effect on Body",
        "यह कैसे काम करती है और शरीर पर असर",
        "हे कसे कार्य करते आणि शरीरावर परिणाम"
    )
    val whenToTakeTitle = LocalizedText(
        "When & How It Is Typically Taken",
        "कब और कैसे ली जाती है (सामान्य जानकारी)",
        "केव्हा आणि कसे घेतले जाते (सामान्य माहिती)"
    )
    val resultsTitle = LocalizedText(
        "Expected Results & Relief Timeline",
        "अपेक्षित परिणाम और असर का समय",
        "अपेक्षित परिणाम व आराम मिळण्याचा कालावधी"
    )
    val sideEffectsTitle = LocalizedText(
        "Possible Side Effects",
        "संभावित दुष्प्रभाव (साइड इफेक्ट)",
        "संभाव्य दुष्परिणाम"
    )
    val precautionsTitle = LocalizedText(
        "Precautions & What to Avoid",
        "सावधानियाँ और क्या न करें",
        "काळजी व काय टाळावे"
    )
    val warningSignsTitle = LocalizedText(
        "Warning Signs — Get Urgent Care",
        "खतरे के संकेत — तुरंत मदद लें",
        "धोक्याची चिन्हे — तात्काळ मदत घ्या"
    )
    val askPharmacistTitle = LocalizedText(
        "Questions to Ask Doctor / Pharmacist",
        "डॉक्टर / फार्मासिस्ट से पूछने योग्य प्रश्न",
        "डॉक्टर / फार्मासिस्टना विचारण्याचे प्रश्न"
    )
    val relatedOrgansTitle = LocalizedText(
        "View Related Organ in 3D",
        "संबंधित अंग 3D में देखें",
        "संबंधित अवयव 3D मध्ये पहा"
    )
    val call112 = LocalizedText("Call 112", "112 कॉल करें", "112 कॉल करा")
    val call108 = LocalizedText("108 Ambulance", "108 एम्बुलेंस", "108 रुग्णवाहिका")
    val disclaimer = LocalizedText(
        "Educational awareness only. Never start, stop, or change doses without checking with a qualified doctor or pharmacist.",
        "केवल शैक्षिक जानकारी। किसी योग्य डॉक्टर या फार्मासिस्ट से पूछे बिना दवा शुरू, बंद या खुराक न बदलें।",
        "केवळ शैक्षणिक माहिती. डॉक्टर किंवा फार्मासिस्टचा सल्ला घेतल्याशिवाय औषध सुरू, बंद किंवा डोस बदलू नका."
    )
    val emptyError = LocalizedText(
        "Please enter a medicine name or scan/upload a photo or QR code first.",
        "कृपया पहले दवा का नाम लिखें या फ़ोटो/QR कोड चुनें।",
        "कृपया आधी औषधाचे नाव लिहा किंवा फोटो/QR कोड निवडा."
    )

    val quickExamples: List<String> = listOf("Paracetamol 500 mg", "Cetirizine", "Omeprazole", "ORS")
}
