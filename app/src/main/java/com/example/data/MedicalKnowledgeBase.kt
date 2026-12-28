package com.example.data

import com.example.core.LabMarkerExplanation

/**
 * Curated, traceable public-health knowledge entry sourced exclusively from
 * real, authoritative medical organizations. Never invent DOIs, studies, or URLs.
 */
data class MedicalKnowledgeEntry(
    val id: String,
    val title: String,
    val organization: String,
    val organIds: List<String>,
    val categoryTags: List<String>,
    val keywords: List<String>,
    val verifiedSummary: String,
    val referenceLabel: String,
    val url: String,
    val reviewedPeriod: String
)

object MedicalKnowledgeBase {
    val entries: List<MedicalKnowledgeEntry> = listOf(
        MedicalKnowledgeEntry(
            id = "SRC-WHO-CVD-01",
            title = "Heart Pumping Function & Cardiovascular Health",
            organization = "WHO",
            organIds = listOf("heart"),
            categoryTags = listOf("Pain", "Breathing discomfort", "Fatigue"),
            keywords = listOf("heart", "blood", "pump", "pulse", "chest", "cardiovascular", "cholesterol", "lipid", "blood pressure", "hypertension", "हृदय", "दिल", "रक्त", "सीने", "छाती", "रक्तदाब"),
            verifiedSummary = "The heart is a four-chambered muscular organ that continuously pumps oxygen-poor blood to the lungs and oxygen-rich blood throughout the body. Long-term cardiovascular risk is influenced by blood pressure, blood lipids, physical activity, tobacco avoidance, sleep, and diet.",
            referenceLabel = "WHO — Cardiovascular Diseases Health Topic",
            url = "https://www.who.int/health-topics/cardiovascular-diseases",
            reviewedPeriod = "Official Guidance"
        ),
        MedicalKnowledgeEntry(
            id = "SRC-MEDLINE-CHEST-01",
            title = "Chest Discomfort Warning Awareness",
            organization = "MedlinePlus",
            organIds = listOf("heart", "lungs", "stomach"),
            categoryTags = listOf("Pain", "Breathing discomfort"),
            keywords = listOf("chest", "tightness", "pressure", "heartburn", "acid", "rib", "pain", "सीने", "छातीत", "दुखणे", "दर्द"),
            verifiedSummary = "Chest discomfort can originate from several different structures including the heart, lungs, esophagus, ribs, or chest wall muscles. Sudden, crushing, or spreading chest pressure—especially with breathlessness, sweating, or nausea—requires immediate emergency care.",
            referenceLabel = "MedlinePlus — Chest Pain Overview",
            url = "https://medlineplus.gov/chestpain.html",
            reviewedPeriod = "Official Guidance"
        ),
        MedicalKnowledgeEntry(
            id = "SRC-NHS-HEADACHE-01",
            title = "Headaches & Common Contributing Factors",
            organization = "NHS",
            organIds = listOf("brain"),
            categoryTags = listOf("Headache", "Dizziness"),
            keywords = listOf("headache", "head", "migraine", "tension", "temple", "brain", "सिरदर्द", "डोकेदुखी", "डोकं", "माइग्रेन"),
            verifiedSummary = "Most everyday headaches are primary headaches such as tension headaches or migraines, and can be associated with stress, poor sleep, skipped meals, screen eye strain, or dehydration. Sudden, severe 'thunderclap' headaches or headaches with fever, stiff neck, or confusion need urgent medical assessment.",
            referenceLabel = "NHS — Headaches Patient Guide",
            url = "https://www.nhs.uk/conditions/headaches/",
            reviewedPeriod = "Official Guidance"
        ),
        MedicalKnowledgeEntry(
            id = "SRC-MEDLINE-DEHYD-01",
            title = "Dehydration & Fluid Balance",
            organization = "MedlinePlus",
            organIds = listOf("brain", "kidneys"),
            categoryTags = listOf("Headache", "Fatigue", "Dizziness"),
            keywords = listOf("dehydration", "water", "hydration", "fluid", "thirst", "dry", "urine", "headache", "dizzy", "पानी", "जल", "पाणी", "निर्जलीकरण", "चक्कर"),
            verifiedSummary = "Water helps regulate body temperature, transport nutrients, and maintain blood volume. Inadequate fluid intake can contribute to fatigue, headaches, lightheadedness, and darker urine; daily fluid needs vary with heat, activity, and health conditions.",
            referenceLabel = "MedlinePlus — Dehydration",
            url = "https://medlineplus.gov/dehydration.html",
            reviewedPeriod = "Official Guidance"
        ),
        MedicalKnowledgeEntry(
            id = "SRC-NHS-FATIGUE-01",
            title = "Tiredness & Fatigue Awareness",
            organization = "NHS",
            organIds = listOf("brain", "heart", "thyroid"),
            categoryTags = listOf("Fatigue"),
            keywords = listOf("fatigue", "tired", "tiredness", "exhausted", "weakness", "energy", "sleep", "थकान", "कमजोरी", "थकवा", "अशक्तपणा", "नींद", "झोप"),
            verifiedSummary = "Ongoing tiredness is commonly associated with sleep debt, stress, dehydration, physical inactivity, or dietary gaps, and can also relate to iron levels or thyroid function. Fatigue that persists for weeks or disrupts daily life should be evaluated by a healthcare professional.",
            referenceLabel = "NHS — Tiredness and Fatigue",
            url = "https://www.nhs.uk/conditions/tiredness-and-fatigue/",
            reviewedPeriod = "Official Guidance"
        ),
        MedicalKnowledgeEntry(
            id = "SRC-WHO-SLEEP-01",
            title = "Sleep, Rest & Mental Recovery",
            organization = "WHO",
            organIds = listOf("brain"),
            categoryTags = listOf("Fatigue", "Headache", "Dizziness"),
            keywords = listOf("sleep", "insomnia", "rest", "circadian", "stress", "mood", "anxiety", "नींद", "झोप", "तनाव", "ताण"),
            verifiedSummary = "Consistent, restorative sleep supports memory consolidation, immune regulation, emotional balance, and cardiovascular recovery. Most adults generally require around 7–9 hours of regular sleep per night, though individual needs vary.",
            referenceLabel = "WHO — Physical Activity & Well-being",
            url = "https://www.who.int/health-topics/physical-activity",
            reviewedPeriod = "Official Guidance"
        ),
        MedicalKnowledgeEntry(
            id = "SRC-MEDLINE-LUNG-01",
            title = "Respiratory System & Breathing",
            organization = "MedlinePlus",
            organIds = listOf("lungs"),
            categoryTags = listOf("Breathing discomfort"),
            keywords = listOf("lung", "lungs", "breath", "breathing", "cough", "asthma", "oxygen", "trachea", "shortness", "सांस", "फेफड़े", "खांसी", "श्वास", "फुफ्फुस", "खोकला"),
            verifiedSummary = "The lungs exchange oxygen from inhaled air into the bloodstream and remove carbon dioxide when you exhale. Mild breathlessness can occur with exertion or congestion, while sudden or severe difficulty breathing at rest is a medical emergency.",
            referenceLabel = "MedlinePlus — Lungs and Breathing",
            url = "https://medlineplus.gov/lungsandbreathing.html",
            reviewedPeriod = "Official Guidance"
        ),
        MedicalKnowledgeEntry(
            id = "SRC-NHS-DIGEST-01",
            title = "Digestive Comfort & Common Causes",
            organization = "NHS",
            organIds = listOf("stomach", "intestines", "liver", "pancreas"),
            categoryTags = listOf("Digestive discomfort", "Pain"),
            keywords = listOf("stomach", "digestion", "indigestion", "acidity", "bloating", "nausea", "gas", "constipation", "diarrhea", "bowel", "intestine", "abdomen", "belly", "पेट", "पाचन", "गैस", "एसिडिटी", "पोट", "पचन", "मळमळ"),
            verifiedSummary = "Digestive discomfort such as bloating, mild acidity, or irregular bowel habits is frequently linked to meal timing, fiber and fluid intake, stress, or food intolerances. Persistent abdominal pain, blood in stool, or unexplained weight loss warrants medical review.",
            referenceLabel = "NHS — Stomach Ache & Indigestion",
            url = "https://www.nhs.uk/conditions/indigestion/",
            reviewedPeriod = "Official Guidance"
        ),
        MedicalKnowledgeEntry(
            id = "SRC-MEDLINE-LIVER-01",
            title = "Liver Function & Enzyme Panels (ALT/AST)",
            organization = "MedlinePlus",
            organIds = listOf("liver"),
            categoryTags = listOf("Digestive discomfort", "Fatigue"),
            keywords = listOf("liver", "alt", "ast", "sgpt", "sgot", "bilirubin", "jaundice", "gallbladder", "hepatitis", "यकृत", "लिवर", "पीलिया", "यकृत"),
            verifiedSummary = "The liver processes nutrients, produces bile for fat digestion, stores energy, and filters toxins from blood. Liver enzymes such as ALT (SGPT) and AST (SGOT) are interpreted alongside medical history, medications, and the laboratory's printed reference range.",
            referenceLabel = "MedlinePlus — Liver Function Tests",
            url = "https://medlineplus.gov/lab-tests/liver-function-tests/",
            reviewedPeriod = "Official Guidance"
        ),
        MedicalKnowledgeEntry(
            id = "SRC-ICMR-DIAB-01",
            title = "Blood Glucose & HbA1c Understanding",
            organization = "ICMR",
            organIds = listOf("pancreas"),
            categoryTags = listOf("Fatigue", "Other symptoms"),
            keywords = listOf("hba1c", "glucose", "sugar", "diabetes", "insulin", "pancreas", "fasting", "मधुमेह", "शुगर", "अग्न्याशय", "साखर", "मधुमेह"),
            verifiedSummary = "HbA1c reflects average blood glucose levels over approximately the past 2–3 months, linked to insulin produced by the pancreas. Single readings should never be used to self-diagnose diabetes; a physician evaluates HbA1c together with fasting/post-meal readings and clinical context.",
            referenceLabel = "ICMR — Guidelines for Management of Type 2 Diabetes",
            url = "https://www.icmr.gov.in/",
            reviewedPeriod = "Official Guidance"
        ),
        MedicalKnowledgeEntry(
            id = "SRC-MEDLINE-KIDNEY-01",
            title = "Kidney Filtration & Creatinine Panel",
            organization = "MedlinePlus",
            organIds = listOf("kidneys", "bladder"),
            categoryTags = listOf("Pain", "Other symptoms"),
            keywords = listOf("kidney", "kidneys", "renal", "creatinine", "egfr", "urea", "urine", "bladder", "uti", "flank", "गुर्दा", "किडनी", "पेशाब", "मूत्र", "मूत्राशय"),
            verifiedSummary = "The kidneys filter waste products and excess fluid from the blood to form urine, while helping regulate blood pressure and electrolytes. Serum creatinine and eGFR are interpreted using age, sex, hydration, muscle mass, and lab reference ranges.",
            referenceLabel = "MedlinePlus — Creatinine Test",
            url = "https://medlineplus.gov/lab-tests/creatinine-test/",
            reviewedPeriod = "Official Guidance"
        ),
        MedicalKnowledgeEntry(
            id = "SRC-NHS-THYROID-01",
            title = "Thyroid Gland & TSH Blood Tests",
            organization = "NHS",
            organIds = listOf("thyroid"),
            categoryTags = listOf("Fatigue", "Other symptoms"),
            keywords = listOf("thyroid", "tsh", "t3", "t4", "metabolism", "neck", "weight", "cold", "थायराइड", "थायरॉईड", "गला", "चयापचय"),
            verifiedSummary = "The butterfly-shaped thyroid gland in the neck produces hormones that regulate energy use, heart rate, and temperature. TSH (thyroid-stimulating hormone) helps clinicians evaluate how actively the pituitary is signaling the thyroid gland.",
            referenceLabel = "NHS — Thyroid Function Tests",
            url = "https://www.nhs.uk/conditions/thyroid-function-tests/",
            reviewedPeriod = "Official Guidance"
        ),
        MedicalKnowledgeEntry(
            id = "SRC-MEDLINE-HB-01",
            title = "Hemoglobin (Hb) & Oxygen Transport",
            organization = "MedlinePlus",
            organIds = listOf("heart", "lungs"),
            categoryTags = listOf("Fatigue", "Dizziness", "Breathing discomfort"),
            keywords = listOf("hemoglobin", "hb", "anemia", "anaemia", "iron", "cbc", "blood count", "red blood", "oxygen", "हीमोग्लोबिन", "खून की कमी", "रक्तक्षय", "हिमोग्लोबिन"),
            verifiedSummary = "Hemoglobin is the iron-containing protein in red blood cells that carries oxygen from the lungs to tissues throughout the body. Reference ranges vary by age, sex, and pregnancy status, so results are best reviewed with a clinician.",
            referenceLabel = "MedlinePlus — Hemoglobin Test",
            url = "https://medlineplus.gov/lab-tests/hemoglobin-test/",
            reviewedPeriod = "Official Guidance"
        ),
        MedicalKnowledgeEntry(
            id = "SRC-NHS-DIZZY-01",
            title = "Dizziness & Lightheadedness",
            organization = "NHS",
            organIds = listOf("brain", "heart"),
            categoryTags = listOf("Dizziness"),
            keywords = listOf("dizzy", "dizziness", "vertigo", "lightheaded", "spinning", "balance", "standing", "चक्कर", "गरगरणे", "तोल"),
            verifiedSummary = "Dizziness or lightheadedness can be associated with standing up quickly, dehydration, low food intake, inner ear disturbances, fatigue, or stress. Fainting, chest pain, or sudden trouble speaking or walking requires urgent medical care.",
            referenceLabel = "NHS — Dizziness",
            url = "https://www.nhs.uk/conditions/dizziness/",
            reviewedPeriod = "Official Guidance"
        ),
        MedicalKnowledgeEntry(
            id = "SRC-WHO-ACTIVITY-01",
            title = "Daily Physical Activity & Movement",
            organization = "WHO",
            organIds = listOf("heart", "lungs"),
            categoryTags = listOf("Fatigue"),
            keywords = listOf("exercise", "walk", "walking", "activity", "fitness", "movement", "sedentary", "steps", "व्यायाम", "चलना", "चालणे", "हालचाल"),
            verifiedSummary = "WHO generally recommends that adults accumulate at least 150–300 minutes of moderate-intensity aerobic activity per week, alongside muscle-strengthening activities, adapted to personal ability and medical advice.",
            referenceLabel = "WHO — Guidelines on Physical Activity and Sedentary Behaviour",
            url = "https://www.who.int/health-topics/physical-activity",
            reviewedPeriod = "Official Guidance"
        ),
        MedicalKnowledgeEntry(
            id = "SRC-NIN-NUTRITION-01",
            title = "Balanced Nutrition & Hydration (India)",
            organization = "NIN India",
            organIds = listOf("stomach", "intestines", "liver"),
            categoryTags = listOf("Digestive discomfort", "Fatigue"),
            keywords = listOf("diet", "food", "meal", "nutrition", "protein", "fiber", "fibre", "iron", "vitamin", "salt", "आहार", "भोजन", "पोषण", "जेवण", "पाणी"),
            verifiedSummary = "Balanced meals combining seasonal vegetables, fruits, whole grains, legumes/proteins, and adequate clean drinking water support steady energy, gut regularity, and micronutrient intake.",
            referenceLabel = "ICMR-NIN — Dietary Guidelines for Indians",
            url = "https://www.nin.res.in/",
            reviewedPeriod = "Official Guidance"
        ),
        MedicalKnowledgeEntry(
            id = "SRC-MEDLINE-SKIN-01",
            title = "Skin Observations & Rashes",
            organization = "MedlinePlus",
            organIds = listOf(),
            categoryTags = listOf("Skin-related observations"),
            keywords = listOf("skin", "rash", "itch", "itching", "allergy", "hives", "redness", "dry skin", "eczema", "त्वचा", "खुजली", "खाज", "पुरळ"),
            verifiedSummary = "Common skin changes such as mild dryness, redness, or itching can be linked to soaps, weather, friction, or mild irritation. Rapidly spreading hives with lip/throat swelling or breathing difficulty is an emergency.",
            referenceLabel = "MedlinePlus — Skin Conditions",
            url = "https://medlineplus.gov/skinconditions.html",
            reviewedPeriod = "Official Guidance"
        ),
        MedicalKnowledgeEntry(
            id = "SRC-MOHFW-EMERG-01",
            title = "India Emergency & Crisis Response Services",
            organization = "MoHFW India",
            organIds = listOf(),
            categoryTags = listOf("Breathing discomfort", "Pain"),
            keywords = listOf("emergency", "ambulance", "112", "108", "urgent", "hospital", "crisis", "mental", "suicide", "helpline", "tele-manas", "14416", "आपातकाल", "एम्बुलेंस", "आणीबाणी", "रुग्णवाहिका"),
            verifiedSummary = "In India, dial 112 for the national Emergency Response Support System, 108 for emergency ambulance services, and 14416 (or 1-800-891-4416) for Tele-MANAS free 24×7 mental health support.",
            referenceLabel = "National Emergency Response (112) / Ambulance (108) / Tele-MANAS (14416)",
            url = "https://telemanas.mohfw.gov.in/",
            reviewedPeriod = "Official Guidance"
        ),
        MedicalKnowledgeEntry(
            id = "SRC-MEDLINE-DOCTOR-01",
            title = "Preparing Questions for a Doctor Visit",
            organization = "MedlinePlus",
            organIds = listOf(),
            categoryTags = listOf("Other symptoms"),
            keywords = listOf("doctor", "appointment", "visit", "question", "questions", "prepare", "consultation", "डॉक्टर", "सवाल", "प्रश्न", "भेट"),
            verifiedSummary = "Bringing a timeline of symptom start dates, frequency, triggers, current medicines, allergies, and 3–5 clear questions helps you and your clinician make the most of a consultation.",
            referenceLabel = "MedlinePlus — Talking With Your Doctor",
            url = "https://medlineplus.gov/talkingwithyourdoctor.html",
            reviewedPeriod = "Official Guidance"
        ),
        MedicalKnowledgeEntry(
            id = "SRC-WHO-MENTAL-01",
            title = "Stress Awareness & Everyday Coping",
            organization = "WHO",
            organIds = listOf("brain"),
            categoryTags = listOf("Fatigue", "Headache"),
            keywords = listOf("stress", "anxiety", "worry", "tension", "overwhelmed", "burnout", "relax", "breathing exercise", "तनाव", "चिंता", "ताण"),
            verifiedSummary = "Prolonged stress can affect sleep quality, muscle tension, digestion, focus, and perceived energy. Regular routines, social connection, slow paced breathing, and reaching out to a healthcare professional when stress feels overwhelming can be helpful.",
            referenceLabel = "WHO — Doing What Matters in Times of Stress",
            url = "https://www.who.int/health-topics/mental-health",
            reviewedPeriod = "Official Guidance"
        )
    )

    private val entriesById: Map<String, MedicalKnowledgeEntry> = entries.associateBy { it.id }

    fun findById(id: String): MedicalKnowledgeEntry? = entriesById[id.trim().uppercase()]

    fun isValidId(id: String): Boolean = entriesById.containsKey(id.trim().uppercase())

    /**
     * Deterministic retrieval scoring across query text, active 3D organ, symptom categories,
     * and matched lab markers. Guarantees traceable grounding with zero fabricated references.
     */
    fun retrieve(
        query: String,
        selectedOrganId: String? = null,
        symptomCategories: List<String> = emptyList(),
        labMarkers: List<LabMarkerExplanation> = emptyList(),
        maxResults: Int = 5
    ): List<MedicalKnowledgeEntry> {
        val lower = query.lowercase()
        val queryTokens = lower.split(Regex("[^\\p{L}\\p{N}]+")).filter { it.length >= 2 }.toSet()

        val scored = entries.map { entry ->
            var score = 0
            for (kw in entry.keywords) {
                val kwLower = kw.lowercase()
                if (kwLower.contains(' ')) {
                    if (lower.contains(kwLower)) score += 6
                } else {
                    if (kwLower in queryTokens) score += 4
                    else if (kwLower.length >= 4 && lower.contains(kwLower)) score += 2
                }
            }
            if (selectedOrganId != null && selectedOrganId in entry.organIds) {
                score += 3
            }
            for (cat in symptomCategories) {
                if (entry.categoryTags.any { it.equals(cat, ignoreCase = true) }) {
                    score += 2
                }
            }
            for (marker in labMarkers) {
                if (marker.mappedOrganId in entry.organIds) {
                    score += 2
                }
            }
            entry to score
        }

        val matched = scored
            .filter { it.second > 0 }
            .sortedByDescending { it.second }
            .map { it.first }
            .take(maxResults)

        return if (matched.isNotEmpty()) {
            matched
        } else {
            // Always provide authentic foundational references rather than zero sources
            listOfNotNull(
                entriesById["SRC-MEDLINE-DOCTOR-01"],
                entriesById["SRC-WHO-ACTIVITY-01"],
                entriesById["SRC-MOHFW-EMERG-01"]
            )
        }
    }

    /**
     * Compact grounding block injected into the Gemini prompt so the model cites ONLY real IDs.
     */
    fun buildGroundingPromptBlock(retrieved: List<MedicalKnowledgeEntry>): String =
        buildString {
            appendLine("VERIFIED MEDICAL KNOWLEDGE BASE (ONLY cite IDs from this exact list):")
            retrieved.forEach { e ->
                appendLine("- [${e.id}] (${e.organization}) ${e.title}: ${e.verifiedSummary} | Ref: ${e.referenceLabel}")
            }
            appendLine("RULE: If a claim is not directly supported by an entry above, put it in possibleExplanations with cautious phrasing or note the limitation in uncertaintyNote. NEVER invent source IDs, URLs, statistics, or journal names.")
        }
}
