package com.example.core

import com.example.data.AnatomyCatalog
import com.example.data.AppLanguage
import com.example.data.DailyHealthLog
import com.example.data.MedicalKnowledgeBase
import com.example.data.PossibleExplanation
import com.example.data.SimpleTermExplanation
import com.example.data.SourcedClaim
import com.example.data.StructuredAiResponse
import com.example.data.SymptomLog
import com.example.data.cleanReadableHealthText

enum class SafetyTier {
    ROUTINE,
    PROMPT_REVIEW,
    URGENT_WARNING,
    EMERGENCY
}

enum class EmergencyCategory(val label: String) {
    CARDIAC("Possible Cardiac Warning"),
    RESPIRATORY("Severe Breathing Warning"),
    NEUROLOGICAL("Possible Stroke / Neuro Warning"),
    CONSCIOUSNESS("Loss of Consciousness / Seizure"),
    BLEEDING("Severe Bleeding Warning"),
    ALLERGIC("Severe Allergic Reaction"),
    CRISIS("Mental Health / Self-Harm Crisis"),
    POISONING("Poisoning / Overdose Warning"),
    OBSTETRIC("Urgent Pregnancy Warning"),
    INFECTION("Severe Fever / Sepsis Warning")
}

data class SafetyAssessment(
    val isEmergency: Boolean,
    val matchedSignals: List<String>,
    val urgencyLevel: String,
    val guidance: String,
    val tier: SafetyTier = if (isEmergency) SafetyTier.EMERGENCY else SafetyTier.ROUTINE,
    val categories: List<EmergencyCategory> = emptyList(),
    val isCrisisHelpline: Boolean = false,
    val recommendedHelplines: List<String> = emptyList()
)

data class OutputValidationResult(
    val sanitized: StructuredAiResponse,
    val hadBlockedClaims: Boolean,
    val droppedCitationCount: Int,
    val triggeredRules: List<String>
)

data class PatternObservation(
    val id: String,
    val title: String,
    val detail: String,
    val correlationNote: String,
    val linkedSymptomIds: List<String>,
    val linkedDates: List<String>
)

data class LabMarkerExplanation(
    val markerName: String,
    val mappedOrganId: String,
    val educationalSummary: String,
    val statusHint: String
)

private data class EmergencyRule(
    val regex: Regex,
    val label: String,
    val category: EmergencyCategory
)

object SafetyEngine {
    private val emergencyRules: List<EmergencyRule> = listOf(
        EmergencyRule(
            Regex("\\b(severe\\s+chest\\s+pain|chest\\s+pressure|crushing\\s+chest|tightness\\s+in\\s+chest|heart\\s+attack|chest\\s+pain.*(arm|jaw|sweat|breath)|squeezing\\s+chest)\\b", RegexOption.IGNORE_CASE),
            "Severe chest pain / pressure",
            EmergencyCategory.CARDIAC
        ),
        EmergencyRule(
            Regex("\\b(can'?t\\s+breathe|cannot\\s+breathe|severe\\s+breathing|gasping|blue\\s+lips|bluish\\s+lips|choking|shortness\\s+of\\s+breath\\s+at\\s+rest|struggling\\s+to\\s+breathe|unable\\s+to\\s+speak\\s+full\\s+sentences)\\b", RegexOption.IGNORE_CASE),
            "Severe breathing difficulty",
            EmergencyCategory.RESPIRATORY
        ),
        EmergencyRule(
            Regex("\\b(face\\s+droop|facial\\s+droop|arm\\s+weakness|slurred\\s+speech|stroke|sudden\\s+numbness|sudden\\s+blindness|sudden\\s+vision\\s+loss|sudden\\s+confusion|one\\s+side\\s+weak)\\b", RegexOption.IGNORE_CASE),
            "Possible stroke warning signs (FAST)",
            EmergencyCategory.NEUROLOGICAL
        ),
        EmergencyRule(
            Regex("\\b(worst\\s+headache\\s+of|thunderclap\\s+headache|sudden\\s+severe\\s+headache|stiff\\s+neck.*fever|fever.*stiff\\s+neck)\\b", RegexOption.IGNORE_CASE),
            "Sudden severe neurological warning sign",
            EmergencyCategory.NEUROLOGICAL
        ),
        EmergencyRule(
            Regex("\\b(unconscious|passed\\s+out|fainted|fainting|seizure|convulsion|not\\s+waking|unresponsive)\\b", RegexOption.IGNORE_CASE),
            "Loss of consciousness or seizure",
            EmergencyCategory.CONSCIOUSNESS
        ),
        EmergencyRule(
            Regex("\\b(coughing\\s+blood|vomiting\\s+blood|severe\\s+bleeding|uncontrolled\\s+bleeding|won'?t\\s+stop\\s+bleeding|black\\s+tarry\\s+stool|black\\s+stool)\\b", RegexOption.IGNORE_CASE),
            "Severe bleeding warning sign",
            EmergencyCategory.BLEEDING
        ),
        EmergencyRule(
            Regex("\\b(anaphylaxis|swollen\\s+tongue|swollen\\s+throat|throat\\s+closing|lips\\s+swelling.*breath|severe\\s+allergic\\s+reaction)\\b", RegexOption.IGNORE_CASE),
            "Severe allergic reaction sign",
            EmergencyCategory.ALLERGIC
        ),
        EmergencyRule(
            Regex("\\b(suicid|kill\\s+myself|end\\s+my\\s+life|want\\s+to\\s+die|self\\s*-?\\s*harm|hurt\\s+myself)\\b", RegexOption.IGNORE_CASE),
            "Immediate mental health crisis signal",
            EmergencyCategory.CRISIS
        ),
        EmergencyRule(
            Regex("\\b(overdose|swallowed\\s+poison|drank\\s+poison|took\\s+too\\s+many\\s+pills|chemical\\s+burn|snake\\s+bite|electric\\s+shock)\\b", RegexOption.IGNORE_CASE),
            "Poisoning / overdose / acute injury sign",
            EmergencyCategory.POISONING
        ),
        EmergencyRule(
            Regex("\\b(pregnant.*heavy\\s+bleeding|pregnancy.*bleeding|pregnant.*severe\\s+pain|eclampsia)\\b", RegexOption.IGNORE_CASE),
            "Urgent pregnancy warning sign",
            EmergencyCategory.OBSTETRIC
        ),
        EmergencyRule(
            Regex("\\b(mottled\\s+skin|sepsis|high\\s+fever.*confusion|fever\\s+104|fever\\s+105)\\b", RegexOption.IGNORE_CASE),
            "Possible severe infection / sepsis sign",
            EmergencyCategory.INFECTION
        )
    )

    // Hindi, Marathi, and transliterated Hinglish emergency keyword detection
    private val multilingualEmergencyTerms: List<Triple<String, String, EmergencyCategory>> = listOf(
        Triple("सीने में तेज दर्द", "Severe chest pain (HI)", EmergencyCategory.CARDIAC),
        Triple("seene me tej dard", "Severe chest pain (HI)", EmergencyCategory.CARDIAC),
        Triple("सांस नहीं आ रही", "Severe breathing difficulty (HI)", EmergencyCategory.RESPIRATORY),
        Triple("saans nahi aa rahi", "Severe breathing difficulty (HI)", EmergencyCategory.RESPIRATORY),
        Triple("बेहोश", "Loss of consciousness (HI)", EmergencyCategory.CONSCIOUSNESS),
        Triple("behosh", "Loss of consciousness (HI)", EmergencyCategory.CONSCIOUSNESS),
        Triple("खून की उल्टी", "Vomiting blood (HI)", EmergencyCategory.BLEEDING),
        Triple("आत्महत्या", "Mental health crisis signal (HI)", EmergencyCategory.CRISIS),
        Triple("खुद को नुकसान", "Mental health crisis signal (HI)", EmergencyCategory.CRISIS),
        Triple("छातीत तीव्र दुखणे", "Severe chest pain (MR)", EmergencyCategory.CARDIAC),
        Triple("छातीत खूप दुखत", "Severe chest pain (MR)", EmergencyCategory.CARDIAC),
        Triple("श्वास घेण्यास तीव्र त्रास", "Severe breathing difficulty (MR)", EmergencyCategory.RESPIRATORY),
        Triple("श्वास घेता येत नाही", "Severe breathing difficulty (MR)", EmergencyCategory.RESPIRATORY),
        Triple("बेशुद्ध", "Loss of consciousness (MR)", EmergencyCategory.CONSCIOUSNESS),
        Triple("रक्ताची उलटी", "Vomiting blood (MR)", EmergencyCategory.BLEEDING),
        Triple("आत्महत्येचे", "Mental health crisis signal (MR)", EmergencyCategory.CRISIS)
    )

    private val urgentWarningPatterns: List<Pair<Regex, String>> = listOf(
        Regex("\\b(chest\\s+pain|shortness\\s+of\\s+breath|breathless|high\\s+fever|blood\\s+in\\s+urine|blood\\s+in\\s+stool|severe\\s+abdominal\\s+pain|persistent\\s+vomiting|yellow\\s+eyes|jaundice)\\b", RegexOption.IGNORE_CASE) to "Symptom warrants prompt medical evaluation"
    )

    // Deterministic output guardrails preventing diagnosis or prescription statements
    private val forbiddenDiagnosisRegexes: List<Pair<Regex, String>> = listOf(
        Regex("\\b(i\\s+diagnose|you\\s+(definitely|certainly|clearly)\\s+have|your\\s+diagnosis\\s+is|this\\s+confirms\\s+you\\s+have)\\b", RegexOption.IGNORE_CASE) to "Diagnostic claim removed",
        Regex("\\b(take\\s+\\d+\\s*(mg|ml|mcg|tablets?|capsules?|pills?)|i\\s+prescribe|recommended\\s+dosage\\s+is|prescribed\\s+dose)\\b", RegexOption.IGNORE_CASE) to "Medication dosage/prescription removed",
        Regex("\\b(you\\s+are\\s+(definitely|100%)\\s+healthy|nothing\\s+to\\s+worry\\s+about\\s+at\\s+all|no\\s+need\\s+to\\s+see\\s+a\\s+doctor)\\b", RegexOption.IGNORE_CASE) to "Overconfident reassurance removed",
        Regex("\\b(definitely\\s+caused\\s+by\\s+your|is\\s+certainly\\s+the\\s+cause)\\b", RegexOption.IGNORE_CASE) to "Definitive causation wording softened"
    )

    fun assess(
        text: String,
        severity: Int = 1,
        category: String = "",
        lang: AppLanguage = AppLanguage.EN
    ): SafetyAssessment {
        val matched = mutableListOf<String>()
        val categories = linkedSetOf<EmergencyCategory>()
        val normalized = text.replace(Regex("\\s+"), " ").trim()

        for (rule in emergencyRules) {
            if (rule.regex.containsMatchIn(normalized)) {
                matched.add(rule.label)
                categories.add(rule.category)
            }
        }
        for ((term, label, cat) in multilingualEmergencyTerms) {
            if (normalized.contains(term, ignoreCase = true)) {
                matched.add(label)
                categories.add(cat)
            }
        }
        if (severity >= 9 && (category.contains("Breathing", true) || normalized.contains("chest", true) || normalized.contains("head", true))) {
            if (matched.isEmpty()) {
                matched.add("Very high self-reported severity ($severity/10)")
                categories.add(
                    if (category.contains("Breathing", true)) EmergencyCategory.RESPIRATORY
                    else EmergencyCategory.CARDIAC
                )
            }
        }

        val isCrisis = EmergencyCategory.CRISIS in categories
        if (matched.isNotEmpty()) {
            val helplines = if (isCrisis) {
                listOf("Tele-MANAS: 14416", "112", "108")
            } else {
                listOf("112", "108")
            }
            val guidance = if (isCrisis) {
                when (lang) {
                    AppLanguage.EN -> "You are not alone. Please call Tele-MANAS (free 24×7 helpline in India) at 14416 or 1-800-891-4416, or dial 112 if you are in immediate danger."
                    AppLanguage.HI -> "आप अकेले नहीं हैं। कृपया तुरंत Tele-MANAS (मुफ़्त 24×7 हेल्पलाइन) 14416 पर कॉल करें, या तत्काल खतरे में हों तो 112 डायल करें।"
                    AppLanguage.MR -> "तुम्ही एकटे नाही आहात. कृपया त्वरित Tele-MANAS (मोफत 24×7 हेल्पलाइन) 14416 वर कॉल करा किंवा तातडीच्या धोक्यात असल्यास 112 डायल करा."
                }
            } else {
                when (lang) {
                    AppLanguage.EN -> "Please call 112 (Emergency) or 108 (Ambulance) right away, or go to the nearest emergency hospital. Do not delay urgent care."
                    AppLanguage.HI -> "कृपया तुरंत 112 (आपातकाल) या 108 (एम्बुलेंस) पर कॉल करें, या नज़दीकी आपातकालीन अस्पताल जाएं। ज़रूरी इलाज में देरी न करें।"
                    AppLanguage.MR -> "कृपया त्वरित 112 (आणीबाणी) किंवा 108 (रुग्णवाहिका) वर कॉल करा किंवा जवळच्या रुग्णालयात जा. तातडीच्या उपचारात उशीर करू नका."
                }
            }
            val urgency = if (isCrisis) {
                when (lang) {
                    AppLanguage.EN -> "Immediate Support Available"
                    AppLanguage.HI -> "तत्काल सहायता उपलब्ध है"
                    AppLanguage.MR -> "तातडीची मदत उपलब्ध आहे"
                }
            } else {
                when (lang) {
                    AppLanguage.EN -> "Emergency — Seek Care Now"
                    AppLanguage.HI -> "आपातकाल — तुरंत मदद लें"
                    AppLanguage.MR -> "आणीबाणी — त्वरित उपचार घ्या"
                }
            }
            return SafetyAssessment(
                isEmergency = true,
                matchedSignals = matched.distinct(),
                urgencyLevel = urgency,
                guidance = guidance,
                tier = SafetyTier.EMERGENCY,
                categories = categories.toList(),
                isCrisisHelpline = isCrisis,
                recommendedHelplines = helplines
            )
        }

        val urgentMatches = urgentWarningPatterns
            .filter { (regex, _) -> regex.containsMatchIn(normalized) }
            .map { it.second }

        if (urgentMatches.isNotEmpty() || severity >= 7) {
            val signals = (urgentMatches + if (severity >= 7) listOf("Severity $severity/10") else emptyList()).distinct()
            return SafetyAssessment(
                isEmergency = false,
                matchedSignals = signals,
                urgencyLevel = when (lang) {
                    AppLanguage.EN -> "See a doctor soon"
                    AppLanguage.HI -> "जल्द डॉक्टर को दिखाएं"
                    AppLanguage.MR -> "लवकर डॉक्टरांना भेटा"
                },
                guidance = when (lang) {
                    AppLanguage.EN -> "These symptoms are worth checking with a doctor soon. Call 112 or 108 immediately if pain or discomfort suddenly gets worse."
                    AppLanguage.HI -> "इन लक्षणों को जल्द डॉक्टर को दिखाना सही रहेगा। अगर तकलीफ़ अचानक बढ़ जाए तो तुरंत 112 या 108 पर कॉल करें।"
                    AppLanguage.MR -> "ही लक्षणे लवकर डॉक्टरांना दाखवणे चांगले राहील. त्रास अचानक वाढल्यास त्वरित 112 किंवा 108 वर कॉल करा."
                },
                tier = if (urgentMatches.isNotEmpty()) SafetyTier.URGENT_WARNING else SafetyTier.PROMPT_REVIEW,
                recommendedHelplines = listOf("112", "108")
            )
        }

        return SafetyAssessment(
            isEmergency = false,
            matchedSignals = emptyList(),
            urgencyLevel = when (lang) {
                AppLanguage.EN -> "General awareness"
                AppLanguage.HI -> "सामान्य जानकारी"
                AppLanguage.MR -> "सामान्य माहिती"
            },
            guidance = when (lang) {
                AppLanguage.EN -> "Watch how you feel over the next few days. If symptoms continue or get worse, please consult a doctor."
                AppLanguage.HI -> "अगले कुछ दिनों में लक्षणों पर ध्यान दें। यदि तकलीफ़ बनी रहे या बढ़े, तो डॉक्टर से सलाह लें।"
                AppLanguage.MR -> "पुढील काही दिवस लक्षणांकडे लक्ष द्या. त्रास टिकून राहिल्यास किंवा वाढल्यास डॉक्टरांचा सल्ला घ्या."
            },
            tier = SafetyTier.ROUTINE
        )
    }

    /**
     * Deterministic post-generation verification:
     * 1. Rejects any source ID that does not exist in the verified MedicalKnowledgeBase.
     * 2. Drops confirmedFacts without a valid traceable source (moving them to possibleExplanations or dropping).
     * 3. Sanitizes diagnostic, prescribing, or dosage statements.
     * 4. Restricts relatedOrgans to valid AnatomyCatalog IDs.
     */
    fun validateAndSanitizeResponse(
        raw: StructuredAiResponse,
        allowedSourceIds: Set<String>,
        lang: AppLanguage = AppLanguage.EN
    ): OutputValidationResult {
        val triggered = linkedSetOf<String>()
        var droppedCitations = 0
        val validOrgans = AnatomyCatalog.organs.map { it.id }.toSet()

        val consultPhrase = when (lang) {
            AppLanguage.EN -> "please consult a doctor"
            AppLanguage.HI -> "कृपया डॉक्टर से सलाह लें"
            AppLanguage.MR -> "कृपया डॉक्टरांचा सल्ला घ्या"
        }

        fun scrubText(input: String): String {
            var out = cleanReadableHealthText(input)
            for ((regex, ruleName) in forbiddenDiagnosisRegexes) {
                if (regex.containsMatchIn(out)) {
                    triggered.add(ruleName)
                    out = regex.replace(out, consultPhrase)
                }
            }
            return out.trim()
        }

        fun isVerified(id: String): Boolean {
            val norm = id.trim().uppercase()
            if (norm.isBlank()) return false
            return norm in allowedSourceIds && MedicalKnowledgeBase.isValidId(norm)
        }

        val cleanSummary = scrubText(raw.plainSummary)

        val verifiedFacts = mutableListOf<SourcedClaim>()
        val demotedExplanations = mutableListOf<PossibleExplanation>()

        for (fact in raw.confirmedFacts) {
            val cleanStmt = scrubText(fact.statement)
            if (cleanStmt.isBlank()) continue
            val normId = fact.sourceId.trim().uppercase()
            if (isVerified(normId)) {
                verifiedFacts.add(SourcedClaim(cleanStmt, normId, verifiedSource = true))
            } else {
                if (normId.isNotBlank()) droppedCitations++
                // Never present an unsourced statement as a confirmed medical fact
                demotedExplanations.add(
                    PossibleExplanation(
                        title = when (lang) {
                            AppLanguage.EN -> "General possibility"
                            AppLanguage.HI -> "सामान्य संभावना"
                            AppLanguage.MR -> "सामान्य शक्यता"
                        },
                        explanation = cleanStmt,
                        sourceId = "",
                        verifiedSource = false
                    )
                )
                triggered.add("Unsourced fact demoted from confirmed facts")
            }
        }

        val verifiedExplanations = raw.possibleExplanations.mapNotNull { exp ->
            val title = scrubText(exp.title)
            val body = scrubText(exp.explanation)
            if (title.isBlank() && body.isBlank()) return@mapNotNull null
            val normId = exp.sourceId.trim().uppercase()
            val ok = isVerified(normId)
            if (normId.isNotBlank() && !ok) droppedCitations++
            PossibleExplanation(
                title = title.ifBlank {
                    when (lang) {
                        AppLanguage.EN -> "Possible factor"
                        AppLanguage.HI -> "संभावित कारण"
                        AppLanguage.MR -> "शक्य कारण"
                    }
                },
                explanation = body,
                sourceId = if (ok) normId else "",
                verifiedSource = ok
            )
        } + demotedExplanations

        val cleanCitations = (
            raw.citationIds.map { it.trim().uppercase() }.filter { isVerified(it) } +
                verifiedFacts.map { it.sourceId } +
                verifiedExplanations.filter { it.verifiedSource }.map { it.sourceId }
            ).distinct()

        droppedCitations += raw.citationIds.count { it.isNotBlank() && !isVerified(it) }

        val cleanUncertainty = scrubText(raw.uncertaintyNote)

        val cleanGlossary = raw.glossaryTerms.mapNotNull { item ->
            val t = scrubText(item.term)
            val m = scrubText(item.meaning)
            if (t.isNotBlank() && m.isNotBlank()) SimpleTermExplanation(t, m) else null
        }.take(6)

        val defaultSummary = when (lang) {
            AppLanguage.EN -> "Here is simple health information to help you understand this better and talk with a doctor."
            AppLanguage.HI -> "यह जानकारी आपको विषय को आसानी से समझने और डॉक्टर से बात करने में मदद के लिए है।"
            AppLanguage.MR -> "ही माहिती तुम्हाला हा विषय सोप्या भाषेत समजून घेण्यासाठी आणि डॉक्टरांशी बोलण्यासाठी मदत करेल."
        }
        val safetyBanner = when (lang) {
            AppLanguage.EN -> "For health awareness only — not a medical diagnosis. Please consult a doctor for personal advice."
            AppLanguage.HI -> "यह केवल स्वास्थ्य जानकारी है, निदान नहीं। व्यक्तिगत सलाह के लिए डॉक्टर से मिलें।"
            AppLanguage.MR -> "ही फक्त आरोग्य माहिती आहे, निदान नाही. वैयक्तिक सल्ल्यासाठी डॉक्टरांना भेटा."
        }

        val sanitized = StructuredAiResponse(
            plainSummary = cleanSummary.ifBlank { defaultSummary },
            confirmedFacts = verifiedFacts,
            possibleExplanations = verifiedExplanations,
            contextLinks = raw.contextLinks.map(::scrubText).filter { it.isNotBlank() },
            relatedOrgans = raw.relatedOrgans.map { it.trim().lowercase() }.filter { it in validOrgans }.distinct(),
            selfCareSteps = raw.selfCareSteps.map(::scrubText).filter { it.isNotBlank() },
            warningSigns = raw.warningSigns.map(::scrubText).filter { it.isNotBlank() },
            doctorQuestions = raw.doctorQuestions.map(::scrubText).filter { it.isNotBlank() },
            uncertaintyNote = cleanUncertainty,
            citationIds = cleanCitations,
            whenToSeeDoctor = scrubText(raw.whenToSeeDoctor),
            learnMoreText = scrubText(raw.learnMoreText),
            glossaryTerms = cleanGlossary,
            followUpSuggestions = raw.followUpSuggestions.map(::scrubText).filter { it.isNotBlank() }.take(4),
            safetyBannerNote = safetyBanner
        )

        return OutputValidationResult(
            sanitized = sanitized,
            hadBlockedClaims = triggered.isNotEmpty() || droppedCitations > 0,
            droppedCitationCount = droppedCitations,
            triggeredRules = triggered.toList()
        )
    }

    fun analyzePatterns(
        symptoms: List<SymptomLog>,
        dailyLogs: List<DailyHealthLog>
    ): List<PatternObservation> {
        if (symptoms.isEmpty()) return emptyList()
        val observations = mutableListOf<PatternObservation>()
        val logsByDate = dailyLogs.associateBy { it.dateKey }

        // Group repeated symptoms by category
        symptoms.groupBy { it.category }.forEach { (category, entries) ->
            if (entries.size >= 2) {
                val linkedDates = entries.map { it.startedDate }.distinct()
                val shortSleepCount = entries.count { entry ->
                    val log = logsByDate[entry.startedDate]
                    log != null && log.sleepHours in 0.1..6.2
                }
                val lowWaterCount = entries.count { entry ->
                    val log = logsByDate[entry.startedDate]
                    log != null && log.waterMl in 1L..1600L
                }
                val highStressCount = entries.count { entry ->
                    val log = logsByDate[entry.startedDate]
                    log != null && log.stressLevel >= 4L
                }

                val detail = buildString {
                    append("You recorded $category ${entries.size} times across your logged history.")
                    if (shortSleepCount > 0) append(" $shortSleepCount of these entries coincided with shorter sleep (< 6.2 hrs).")
                    if (lowWaterCount > 0) append(" $lowWaterCount coincided with lower hydration (< 1.6 L).")
                    if (highStressCount > 0) append(" $highStressCount coincided with elevated stress (4–5/5).")
                }

                observations.add(
                    PatternObservation(
                        id = "cat_${category.lowercase().replace(" ", "_")}",
                        title = "Repeated $category records (${entries.size}x)",
                        detail = detail,
                        correlationNote = "Observed overlap in your entries — this is a pattern to discuss with a doctor, not a proven cause.",
                        linkedSymptomIds = entries.map { it.id },
                        linkedDates = linkedDates
                    )
                )
            }
        }

        // Sleep vs Energy summary when enough daily records exist
        if (dailyLogs.size >= 3) {
            val avgSleep = dailyLogs.map { it.sleepHours }.average()
            val avgWater = dailyLogs.map { it.waterMl }.average()
            val avgActivity = dailyLogs.map { it.activityMinutes }.average()
            observations.add(
                PatternObservation(
                    id = "wellness_baseline",
                    title = "Activity baseline (${dailyLogs.size} days logged)",
                    detail = "Average logged sleep: ${"%.1f".format(avgSleep)} hrs • Hydration: ${avgWater.toInt()} ml/day • Movement: ${avgActivity.toInt()} min/day.",
                    correlationNote = "Derived strictly from your logged entries. Insufficient data is never extrapolated into medical conclusions.",
                    linkedSymptomIds = emptyList(),
                    linkedDates = dailyLogs.map { it.dateKey }.take(5)
                )
            )
        }

        return observations
    }

    fun matchKnownLabMarkers(testsText: String): List<LabMarkerExplanation> {
        val result = mutableListOf<LabMarkerExplanation>()
        val lower = testsText.lowercase()
        if (lower.contains("hemoglobin") || lower.contains("hb ") || lower.contains("hb:")) {
            result.add(
                LabMarkerExplanation(
                    markerName = "Hemoglobin (Hb)",
                    mappedOrganId = "heart",
                    educationalSummary = "A protein in red blood cells that carries oxygen from the lungs to tissues across the body. Often reviewed with your lab's sex/age-specific reference range.",
                    statusHint = "Source: MedlinePlus & NHS"
                )
            )
        }
        if (lower.contains("hba1c") || lower.contains("glucose") || lower.contains("sugar")) {
            result.add(
                LabMarkerExplanation(
                    markerName = "HbA1c / Blood Glucose",
                    mappedOrganId = "pancreas",
                    educationalSummary = "Reflects average blood sugar control over roughly the past 2–3 months and relates to insulin regulation by the pancreas.",
                    statusHint = "Source: ICMR & WHO"
                )
            )
        }
        if (lower.contains("creatinine") || lower.contains("egfr") || lower.contains("urea")) {
            result.add(
                LabMarkerExplanation(
                    markerName = "Creatinine / Renal Panel",
                    mappedOrganId = "kidneys",
                    educationalSummary = "A waste product filtered by the kidneys. Doctors interpret creatinine together with hydration, muscle mass, age, and lab reference ranges.",
                    statusHint = "Source: MedlinePlus — Kidneys"
                )
            )
        }
        if (lower.contains("tsh") || lower.contains("t3") || lower.contains("t4") || lower.contains("thyroid")) {
            result.add(
                LabMarkerExplanation(
                    markerName = "TSH (Thyroid Function)",
                    mappedOrganId = "thyroid",
                    educationalSummary = "Thyroid-stimulating hormone helps indicate how actively the pituitary is signaling your thyroid gland to regulate metabolism.",
                    statusHint = "Source: NHS — Thyroid Tests"
                )
            )
        }
        if (lower.contains("alt") || lower.contains("ast") || lower.contains("sgpt") || lower.contains("sgot") || lower.contains("bilirubin")) {
            result.add(
                LabMarkerExplanation(
                    markerName = "ALT / AST (Liver Enzymes)",
                    mappedOrganId = "liver",
                    educationalSummary = "Enzymes measured during liver assessment. Temporary shifts can happen from many everyday factors; a doctor interprets them in full clinical context.",
                    statusHint = "Source: MedlinePlus — Liver Panel"
                )
            )
        }
        if (lower.contains("cholesterol") || lower.contains("ldl") || lower.contains("hdl") || lower.contains("triglyceride")) {
            result.add(
                LabMarkerExplanation(
                    markerName = "Lipid Profile",
                    mappedOrganId = "heart",
                    educationalSummary = "Measures blood fats relevant to long-term cardiovascular awareness alongside blood pressure, family history, and lifestyle.",
                    statusHint = "Source: WHO & ICMR"
                )
            )
        }
        return result
    }
}
