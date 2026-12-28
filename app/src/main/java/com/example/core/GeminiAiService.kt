package com.example.core

import android.graphics.Bitmap
import android.util.Log
import com.example.data.AppLanguage
import com.example.data.ExplanationDepth
import com.example.data.LearningMode
import com.example.data.MealAnalysisInfo
import com.example.data.MedicalKnowledgeBase
import com.example.data.MedicalKnowledgeEntry
import com.example.data.MedicineGuideInfo
import com.example.data.PossibleExplanation
import com.example.data.SimpleTermExplanation
import com.example.data.SourcedClaim
import com.example.data.StructuredAiResponse
import com.example.data.cleanReadableHealthText
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject

private const val TAG = "SwaDehGemini"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_PHRASES = listOf(
    "unavailable", "overloaded", "high demand", "resource exhausted",
    "resource_exhausted", "quota", "rate limit", "too many requests", "deadline exceeded"
)

data class StructuredAiGenerationResult(
    val response: StructuredAiResponse,
    val modelUsed: String
)

class GeminiAiService {
    private val sharedSystemInstruction = content {
        text(
            """
            You are SwaDeh AI — a warm, patient, friendly health educator for ordinary Indian people, families, and older adults.
            CORE GOAL: Make every explanation understandable within a few seconds. Simple first. Detailed when requested. Safe at every level.
            STRICT RULES:
            - LANGUAGE RULE (CRITICAL): Write EVERY user-facing word, sentence, bullet, medical explanation, and disclaimer strictly in the user's selected language (English, natural everyday Hindi in Devanagari, or natural everyday Marathi in Devanagari). NEVER slip back into English sentences when Hindi or Marathi is selected! Only internal IDs (sourceId, relatedOrgans) stay in ASCII.
            - NEVER diagnose a disease, prescribe medicine, or give dosages.
            - NEVER show internal source IDs (like [SRC-NHS-FATIGUE-01]) or raw Markdown (** or ##) inside any text field.
            - Whenever a medical word is used (e.g. dehydration, anaemia, inflammation, haemoglobin), explain it IMMEDIATELY in simple everyday words (both in the sentence and in glossaryTerms).
            - Put verified facts from the provided reference material in confirmedFacts (using sourceId strictly in the separate sourceId field, NEVER in statement text).
            - Put non-definitive possibilities in possibleExplanations using gentle wording ("could be related to", "sometimes happens because of").
            - Always clearly explain when to see a doctor, and mention India emergency numbers 112 / 108 for serious warning signs.
            """.trimIndent()
        )
    }

    private val educationalResponseSchema = Schema.obj(
        properties = mapOf(
            "plainSummary" to Schema.string(
                description = "Main answer in 2 to 3 short, easy, friendly sentences in the user's selected language. No jargon, no [SRC-...] IDs."
            ),
            "confirmedFacts" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "statement" to Schema.string(description = "A clear, simple established health fact supported by the provided knowledge base. Do NOT put [SRC-...] inside statement text."),
                        "sourceId" to Schema.string(description = "Exact ASCII source ID copied from the provided knowledge base (internal metadata only).")
                    )
                ),
                description = "Established facts in simple language, each linked via the separate sourceId field."
            ),
            "possibleExplanations" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "title" to Schema.string(description = "Short everyday label (2-4 words) for a possible reason."),
                        "explanation" to Schema.string(description = "1 short sentence explaining cautiously why this might happen, in the user's selected language."),
                        "sourceId" to Schema.string(description = "Optional exact ASCII sourceId, or empty string.", nullable = true)
                    ),
                    optionalProperties = listOf("sourceId")
                ),
                description = "Short bulleted possible reasons — never framed as a confirmed diagnosis."
            ),
            "selfCareSteps" to Schema.array(
                items = Schema.string(),
                description = "3 to 5 short, practical everyday steps the user can take (water, sleep, rest, simple home foods). No medicine names or dosages."
            ),
            "whenToSeeDoctor" to Schema.string(
                description = "1 to 2 clear sentences explaining when to consult a doctor and when urgent emergency care (112 / 108 in India) is needed."
            ),
            "warningSigns" to Schema.array(
                items = Schema.string(),
                description = "Short urgent red-flag warning signs to watch for (mention 112 / 108 where relevant)."
            ),
            "glossaryTerms" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "term" to Schema.string(description = "Medical word mentioned in the response."),
                        "meaning" to Schema.string(description = "1 short everyday explanation anyone can understand immediately.")
                    )
                ),
                description = "Simple definitions for any medical terms used (e.g., Dehydration: your body does not have enough water)."
            ),
            "learnMoreText" to Schema.string(
                description = "Optional deeper explanation (body function, anatomy, or science detail based on requested depth). Keep empty or brief for BASIC mode."
            ),
            "followUpSuggestions" to Schema.array(
                items = Schema.string(),
                description = "2 to 3 short natural next questions in the user's selected language that the user might tap next."
            ),
            "contextLinks" to Schema.array(
                items = Schema.string(),
                description = "Observations connecting ONLY user-authorized saved logs using cautious non-causal phrasing. Empty array if none provided."
            ),
            "relatedOrgans" to Schema.array(
                items = Schema.string(),
                description = "1 to 3 relevant organ IDs strictly from: brain, thyroid, heart, lungs, liver, stomach, pancreas, kidneys, intestines, bladder."
            ),
            "doctorQuestions" to Schema.array(
                items = Schema.string(),
                description = "2 to 4 short helpful questions the user can ask a doctor."
            ),
            "uncertaintyNote" to Schema.string(
                description = "1 short friendly sentence noting limits of online information (in the user's selected language)."
            ),
            "citationIds" to Schema.array(
                items = Schema.string(),
                description = "List of exact ASCII source IDs used."
            )
        )
    )

    private fun buildTextModel(modelName: String, level: ThinkingLevel, maxTokens: Int = 2048): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = sharedSystemInstruction,
            generationConfig = generationConfig {
                maxOutputTokens = maxTokens
                thinkingConfig = thinkingConfig { thinkingLevel = level }
            }
        )

    private fun buildStructuredModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = sharedSystemInstruction,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = educationalResponseSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig { thinkingLevel = level }
            }
        )

    private val primaryModel by lazy { buildTextModel("gemini-4-hydrogen", ThinkingLevel.LOW, 2048) }
    private val fallbackModel by lazy { buildTextModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, 2048) }

    private val primaryStructuredModel by lazy { buildStructuredModel("gemini-4-hydrogen", ThinkingLevel.LOW) }
    private val fallbackStructuredModel by lazy { buildStructuredModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL) }

    private val medicineResponseSchema = Schema.obj(
        properties = mapOf(
            "medicineName" to Schema.string(description = "Identified brand or generic medicine name. If unclear from photo/QR, say 'Unable to verify exact brand'."),
            "activeIngredient" to Schema.string(description = "Active pharmaceutical salt/ingredient(s) if identifiable, else empty string."),
            "category" to Schema.string(description = "Drug class or category in plain language (e.g., Pain reliever & fever reducer, Antihistamine, Antacid)."),
            "confidenceNote" to Schema.string(description = "Short honest note on identification certainty and reminder to double-check printed label with a pharmacist."),
            "usesAndSymptoms" to Schema.array(
                items = Schema.string(),
                description = "Common conditions and symptoms this medicine is generally used to help manage."
            ),
            "howItWorks" to Schema.string(description = "Simple explanation of how the medicine works in the body and its main effect."),
            "whenToTake" to Schema.array(
                items = Schema.string(),
                description = "General label guidance on typical timing (e.g., with/after food, spacing between doses, morning vs evening) WITHOUT giving a personal prescribed dosage."
            ),
            "expectedResults" to Schema.string(description = "Typical timeframe to feel effects, what improvement looks like, and when to check back with a doctor if symptoms persist."),
            "sideEffects" to Schema.array(
                items = Schema.string(),
                description = "Common mild side effects users should know about."
            ),
            "precautionsAndAvoid" to Schema.array(
                items = Schema.string(),
                description = "Important precautions, interactions, or things to avoid (e.g., alcohol, driving, duplicate salts, allergies, liver/kidney cautions, pregnancy check)."
            ),
            "warningSigns" to Schema.array(
                items = Schema.string(),
                description = "Urgent warning signs such as severe allergic reaction, swelling, trouble breathing, or persistent worsening symptoms (mention India 112 / 108)."
            ),
            "pharmacistQuestions" to Schema.array(
                items = Schema.string(),
                description = "Helpful questions to ask a doctor or pharmacist before using this medicine."
            ),
            "relatedOrgans" to Schema.array(
                items = Schema.string(),
                description = "1 to 3 related organ IDs strictly from: brain, thyroid, heart, lungs, liver, stomach, pancreas, kidneys, intestines, bladder."
            ),
            "safetyNote" to Schema.string(description = "Short educational reminder not to self-prescribe or alter doctor-prescribed doses.")
        )
    )

    private val medicineSystemInstruction = content {
        text(
            """
            You are SwaDeh AI's educational Medicine & QR Awareness Assistant.
            STRICT SAFETY RULES:
            - You ONLY provide general, educational medicine information so users understand packaging, QR codes, active salts, timing, effects, symptoms, and expected results.
            - NEVER write a personal prescription, NEVER dictate a patient-specific mg dosage schedule (always tell the user to follow their doctor's prescription or pharmacist's printed label), and NEVER tell a user to stop or replace prescribed treatment.
            - If a photo is blurry, cropped, or a QR/barcode contains only a numeric SKU/URL that cannot confirm the exact brand, be completely transparent in confidenceNote and ask the user to type the printed salt/name or confirm with a pharmacist.
            - Always clearly warn about common duplicate-ingredient risks, allergies, alcohol/driving cautions where applicable, and emergency warning signs (112 / 108 in India).
            """.trimIndent()
        )
    }

    private fun buildMedicineModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = medicineSystemInstruction,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = medicineResponseSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig { thinkingLevel = level }
            }
        )

    private val primaryMedicineModel by lazy { buildMedicineModel("gemini-4-hydrogen", ThinkingLevel.LOW) }
    private val fallbackMedicineModel by lazy { buildMedicineModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL) }

    private val mealResponseSchema = Schema.obj(
        properties = mapOf(
            "foodSummary" to Schema.string(description = "Short friendly summary of the foods identified or described in everyday language."),
            "estimatedCalories" to Schema.integer(description = "Rough estimated total calories for a typical Indian serving (0 if unclear)."),
            "estimatedProteinG" to Schema.integer(description = "Rough estimated protein in grams."),
            "estimatedCarbsG" to Schema.integer(description = "Rough estimated carbohydrates in grams."),
            "estimatedFiberG" to Schema.integer(description = "Rough estimated fiber in grams."),
            "nutrientsContained" to Schema.array(
                items = Schema.string(),
                description = "Main nutrients present in simple words (e.g., Protein, Iron, Calcium, Vitamin C, Fiber)."
            ),
            "whyBodyNeedsThem" to Schema.array(
                items = Schema.string(),
                description = "Plain-language explanation with simple everyday examples of why the body needs each nutrient."
            ),
            "affordableVarietySuggestions" to Schema.array(
                items = Schema.string(),
                description = "Practical, affordable local Indian food ideas to add variety ONLY (prioritize dal, chana, sprouts, seasonal vegetables, local fruits like guava/banana/papaya, ragi, milk, curd/chaas, eggs if allowed by diet preference). NEVER suggest expensive imported foods or supplements."
            ),
            "possiblyLowNutrients" to Schema.array(
                items = Schema.string(),
                description = "Nutrients that might be lower in this SINGLE recorded meal using cautious non-diagnostic phrasing (e.g., 'This meal looks light on Vitamin C — a squeeze of lemon or guava can help'). Never diagnose a deficiency."
            ),
            "ageNote" to Schema.string(description = "Short age-aware tip emphasizing that children, teens, adults, and seniors have different nutrition needs."),
            "affordableCareNote" to Schema.string(description = "Calm practical note reminding that affordable everyday home foods cover most needs, while never discouraging necessary doctor visits for persistent tiredness or health worries."),
            "safetyNote" to Schema.string(description = "Clear disclaimer that food photos/logs give rough estimates only and cannot diagnose any nutritional deficiency or disease.")
        )
    )

    private val mealSystemInstruction = content {
        text(
            """
            You are SwaDeh AI's practical, affordable Indian Family Food & Nutrition Educator.
            CORE PRINCIPLE: "Good Health Understanding Should Not Be Complicated or Expensive."
            STRICT RULES:
            - Write in warm, everyday language. Whenever a medical or nutrition term is necessary (e.g., protein, iron, probiotic, fiber, glycemic), immediately explain it with a simple everyday example.
            - Prioritize commonly available, affordable Indian foods: dal, chana, sprouts, seasonal vegetables, local fruits (banana, guava, papaya), ragi (nachni), milk, curd/buttermilk (chaas), and eggs (ONLY if user diet preference allows eggs/non-veg).
            - NEVER recommend expensive imported foods, superfoods, protein powders, or supplements as defaults.
            - NEVER diagnose a nutritional deficiency (like anemia or vitamin D deficiency) or disease from food photographs or dietary logs. Use cautious wording ("looks light on", "may benefit from variety").
            - Respect age group differences: clearly remember that children, teens, adults, and seniors do NOT have identical nutritional requirements.
            - Never recommend unnecessary medical tests, yet never discourage necessary medical care because of cost.
            """.trimIndent()
        )
    }

    private fun buildMealModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = mealSystemInstruction,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = mealResponseSchema
                maxOutputTokens = 3072
                thinkingConfig = thinkingConfig { thinkingLevel = level }
            }
        )

    private val primaryMealModel by lazy { buildMealModel("gemini-4-hydrogen", ThinkingLevel.LOW) }
    private val fallbackMealModel by lazy { buildMealModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL) }

    private fun isTransientFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_REGEX.containsMatchIn(msg)) return false
            return TRANSIENT_HTTP_REGEX.containsMatchIn(msg) || TRANSIENT_PHRASES.any { it in msg }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel = primaryModel,
        fallback: GenerativeModel = fallbackModel,
        block: suspend (GenerativeModel, String) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary, "gemini-4-hydrogen") }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; failing over to gemini-3.5-flash-lite", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientFailure(e)) throw e
            Log.w(TAG, "Primary model transient failure; failing over to gemini-3.5-flash-lite", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback, "gemini-3.5-flash-lite") }
    }

    private fun languageInstruction(lang: AppLanguage, mode: LearningMode, depth: ExplanationDepth = ExplanationDepth.BASIC): String {
        val langRule = when (lang) {
            AppLanguage.EN -> "OUTPUT LANGUAGE: Natural, friendly everyday English (India). Every single user-facing word and sentence MUST be in English."
            AppLanguage.HI -> "OUTPUT LANGUAGE (MANDATORY): Write EVERY single user-facing explanation, bullet, precaution, warning sign, glossary meaning, follow-up question, and safety note in natural, everyday Hindi (Devanagari script) — NOT difficult textbook Hindi and NOT English sentences. Even though the reference notes below are in English, you MUST translate all explanations completely into natural Hindi. Keep only ASCII IDs (sourceId, relatedOrgans) in English."
            AppLanguage.MR -> "OUTPUT LANGUAGE (MANDATORY): Write EVERY single user-facing explanation, bullet, precaution, warning sign, glossary meaning, follow-up question, and safety note in natural, everyday Marathi (Devanagari script) — NOT difficult textbook Marathi and NOT English sentences. Even though the reference notes below are in English, you MUST translate all explanations completely into natural Marathi. Keep only ASCII IDs (sourceId, relatedOrgans) in English."
        }
        val depthRule = when (depth) {
            ExplanationDepth.BASIC -> "EXPLANATION DEPTH = BASIC (DEFAULT): Explain like a kind family doctor talking to an ordinary person. Use very short sentences, everyday words, 2–3 sentences for plainSummary, and immediate simple examples for any medical term. Avoid long paragraphs."
            ExplanationDepth.DETAILED -> "EXPLANATION DEPTH = DETAILED: Keep plainSummary short and simple, then put clear extra explanation about body functions, symptoms, and plain meanings of medical terms inside learnMoreText."
            ExplanationDepth.LEARNING -> "EXPLANATION DEPTH = LEARNING (STUDENT): Keep plainSummary easy to read first, then fill learnMoreText with deeper human anatomy, physiology, and scientific context suitable for learners."
        }
        val modeNote = when (mode) {
            LearningMode.EVERYDAY -> "Tone: warm, calm, everyday language."
            LearningMode.FAMILY -> "Tone: family-friendly; when nutrition is relevant, prioritize affordable Indian home foods (dal, chana, sprouts, seasonal vegetables, local fruits, ragi, milk, curd, eggs if preferred)."
            LearningMode.STUDENT -> "Tone: clear educational science tone paired with plain meanings."
        }
        return "$langRule\n$depthRule\n$modeNote"
    }

    /**
     * Generates a strictly structured, simple-first educational health response with split-timeout failover.
     */
    suspend fun generateStructuredEducationalResponse(
        question: String,
        retrievedKnowledge: List<MedicalKnowledgeEntry>,
        authorizedContextBlock: String,
        lang: AppLanguage,
        mode: LearningMode,
        depth: ExplanationDepth = ExplanationDepth.BASIC,
        onStatus: (String) -> Unit = {}
    ): StructuredAiGenerationResult {
        val knowledgeBlock = MedicalKnowledgeBase.buildGroundingPromptBlock(retrievedKnowledge)
        val prompt = """
            ${languageInstruction(lang, mode, depth)}

            INTERNAL REFERENCE MATERIAL (Translate meanings fully into the user's language — NEVER print [SRC-...] codes in user-facing sentences):
            $knowledgeBlock

            $authorizedContextBlock

            USER QUESTION:
            $question

            INSTRUCTIONS:
            1. plainSummary: Give the main answer in 2 to 3 easy sentences.
            2. possibleExplanations: Short bullet items (no diagnosis).
            3. selfCareSteps: Short, practical everyday tips (water, sleep, rest, home foods). Zero medicine dosages.
            4. whenToSeeDoctor + warningSigns: Clearly explain when a doctor is needed and urgent red flags (include 112 / 108 in India).
            5. glossaryTerms: Explain any medical terms used (e.g., Dehydration: your body does not have enough water).
            6. followUpSuggestions: 2–3 short natural next questions in the user's selected language.
            7. relatedOrgans: Pick 1–3 relevant IDs strictly from: brain, thyroid, heart, lungs, liver, stomach, pancreas, kidneys, intestines, bladder. (For calcium/bones use kidneys or thyroid only if relevant; for iron/blood/fatigue use heart or lungs; for headache use brain.)
            8. Do NOT write raw Markdown (** or ##) or [SRC-...] codes inside ANY text field.
            9. Put internal ASCII source IDs ONLY inside the separate sourceId and citationIds JSON fields.
        """.trimIndent()

        return runWithFallback(
            primary = primaryStructuredModel,
            fallback = fallbackStructuredModel
        ) { model, modelName ->
            onStatus("Synthesizing grounded guidance…")
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            val rawJson = buffer.toString().trim()
            if (rawJson.isBlank()) {
                throw IllegalStateException("Model returned empty structured JSON.")
            }
            StructuredAiGenerationResult(
                response = parseStructuredResponse(rawJson),
                modelUsed = modelName
            )
        }
    }

    private fun parseStructuredResponse(jsonString: String): StructuredAiResponse {
        val json = JSONObject(jsonString)

        fun JSONObject.optStringList(key: String): List<String> {
            val arr: JSONArray = optJSONArray(key) ?: return emptyList()
            return (0 until arr.length()).mapNotNull { idx ->
                arr.optString(idx).takeIf { it.isNotBlank() }
            }
        }

        val facts = mutableListOf<SourcedClaim>()
        val factsArr = json.optJSONArray("confirmedFacts")
        if (factsArr != null) {
            for (i in 0 until factsArr.length()) {
                val obj = factsArr.optJSONObject(i) ?: continue
                val stmt = obj.optString("statement").trim()
                val src = obj.optString("sourceId").trim()
                if (stmt.isNotBlank()) {
                    facts.add(SourcedClaim(statement = stmt, sourceId = src, verifiedSource = false))
                }
            }
        }

        val explanations = mutableListOf<PossibleExplanation>()
        val expArr = json.optJSONArray("possibleExplanations")
        if (expArr != null) {
            for (i in 0 until expArr.length()) {
                val obj = expArr.optJSONObject(i) ?: continue
                val title = obj.optString("title").trim()
                val body = obj.optString("explanation").trim()
                val src = if (obj.isNull("sourceId")) "" else obj.optString("sourceId").trim()
                if (title.isNotBlank() || body.isNotBlank()) {
                    explanations.add(
                        PossibleExplanation(
                            title = title,
                            explanation = body,
                            sourceId = src,
                            verifiedSource = false
                        )
                    )
                }
            }
        }

        val glossary = mutableListOf<SimpleTermExplanation>()
        val gArr = json.optJSONArray("glossaryTerms")
        if (gArr != null) {
            for (i in 0 until gArr.length()) {
                val obj = gArr.optJSONObject(i) ?: continue
                val t = obj.optString("term").trim()
                val m = obj.optString("meaning").trim()
                if (t.isNotBlank() && m.isNotBlank()) {
                    glossary.add(SimpleTermExplanation(t, m))
                }
            }
        }

        return StructuredAiResponse(
            plainSummary = json.optString("plainSummary").trim(),
            confirmedFacts = facts,
            possibleExplanations = explanations,
            contextLinks = json.optStringList("contextLinks"),
            relatedOrgans = json.optStringList("relatedOrgans"),
            selfCareSteps = json.optStringList("selfCareSteps"),
            warningSigns = json.optStringList("warningSigns"),
            doctorQuestions = json.optStringList("doctorQuestions"),
            uncertaintyNote = json.optString("uncertaintyNote").trim(),
            citationIds = json.optStringList("citationIds"),
            whenToSeeDoctor = json.optString("whenToSeeDoctor").trim(),
            learnMoreText = json.optString("learnMoreText").trim(),
            glossaryTerms = glossary,
            followUpSuggestions = json.optStringList("followUpSuggestions")
        )
    }

    suspend fun streamEducationalResponse(
        prompt: String,
        lang: AppLanguage,
        mode: LearningMode,
        onChunk: (String) -> Unit
    ): String {
        val fullPrompt = "${languageInstruction(lang, mode)}\n\n$prompt"
        return runWithFallback { model, _ ->
            val sb = StringBuilder()
            model.generateContentStream(fullPrompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    sb.append(delta)
                    onChunk(sb.toString())
                }
            }
            sb.toString()
        }
    }

    suspend fun analyzeSymptomStructured(
        organName: String,
        category: String,
        description: String,
        discomfortType: String,
        startedDate: String,
        durationText: String,
        frequency: String,
        severity: Int,
        triggers: String,
        observations: String,
        lang: AppLanguage,
        mode: LearningMode,
        onChunk: (String) -> Unit
    ): String {
        val retrieved = MedicalKnowledgeBase.retrieve(
            query = "$category $description $discomfortType $triggers",
            selectedOrganId = organName.lowercase(),
            symptomCategories = listOf(category),
            maxResults = 4
        )
        val knowledgeBlock = MedicalKnowledgeBase.buildGroundingPromptBlock(retrieved)
        val headings = when (lang) {
            AppLanguage.EN -> listOf(
                "Main Answer",
                "Possible Explanations",
                "What You Can Do",
                "When to See a Doctor",
                "Safety Note"
            )
            AppLanguage.HI -> listOf(
                "मुख्य बात",
                "संभावित कारण",
                "आप क्या कर सकते हैं",
                "डॉक्टर से कब मिलें",
                "सुरक्षा सूचना"
            )
            AppLanguage.MR -> listOf(
                "मुख्य माहिती",
                "शक्य कारणे",
                "तुम्ही काय करू शकता",
                "डॉक्टरांचा सल्ला कधी घ्यावा",
                "सुरक्षा सूचना"
            )
        }
        val prompt = """
            ${languageInstruction(lang, mode, ExplanationDepth.BASIC)}

            INTERNAL REFERENCE MATERIAL (Translate meanings fully into the user's language — NEVER print [SRC-...] codes, raw Markdown **, or ##):
            $knowledgeBlock

            A user logged a symptom near "$organName" (NOTE: never say this organ is definitely causing it).
            Category: $category
            Description: $description
            Type of discomfort: $discomfortType
            Started: $startedDate | Trend/Duration: $durationText | How often: $frequency | Severity: $severity/10
            Possible triggers: $triggers
            Extra notes: $observations

            Write a warm, very easy-to-read response STRICTLY in the user's selected language using EXACTLY these friendly headings (NO A./B./C. letters, NO ** bold markers, NO ##, NO [SRC-...] reference codes!):
            ${headings[0]}: (2–3 simple sentences summarizing calmly without diagnosing)
            ${headings[1]}: (3–4 short bullet points using "• ")
            ${headings[2]}: (3–4 short practical everyday suggestions using "• ", zero medication dosages)
            ${headings[3]}: (When to see a doctor + urgent warning signs; mention 112 / 108 in India)
            ${headings[4]}: (1 short reminder that this is educational info only, not a diagnosis)
        """.trimIndent()

        return runWithFallback { model, _ ->
            val sb = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    sb.append(delta)
                    onChunk(cleanReadableHealthText(sb.toString()))
                }
            }
            cleanReadableHealthText(sb.toString())
        }
    }

    suspend fun explainMedicalReportText(
        reportTitle: String,
        testsText: String,
        lang: AppLanguage,
        mode: LearningMode,
        onChunk: (String) -> Unit
    ): String {
        val matchedMarkers = SafetyEngine.matchKnownLabMarkers(testsText)
        val retrieved = MedicalKnowledgeBase.retrieve(
            query = "$reportTitle $testsText",
            labMarkers = matchedMarkers,
            maxResults = 5
        )
        val knowledgeBlock = MedicalKnowledgeBase.buildGroundingPromptBlock(retrieved)
        val prompt = """
            ${languageInstruction(lang, mode, ExplanationDepth.BASIC)}

            INTERNAL REFERENCE MATERIAL (Translate meanings fully into the user's language — NEVER print [SRC-...] IDs, **, or ##):
            $knowledgeBlock

            Explain this lab report in simple, everyday words STRICTLY in the user's selected language (NO diagnosis, NO [SRC-...] codes, NO raw Markdown):
            Report Title: $reportTitle
            Values:
            $testsText

            Include:
            1. What each recognizable test checks in plain everyday language (with a simple example if helpful).
            2. Note gently if any value looks outside the printed lab range ("worth discussing with your doctor").
            3. Remind the user to check paper report numbers carefully and share the report with a doctor.
            4. 2–3 short questions they can ask their doctor.
        """.trimIndent()

        return runWithFallback { model, _ ->
            val sb = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    sb.append(delta)
                    onChunk(cleanReadableHealthText(sb.toString()))
                }
            }
            cleanReadableHealthText(sb.toString())
        }
    }

    suspend fun extractReportFromImage(bitmap: Bitmap): String {
        val prompt = content {
            image(bitmap)
            text(
                """
                Extract only visible laboratory test names, numerical values, units, and printed reference ranges from this medical report image.
                Format each test clearly on its own line: "Test Name: Value Unit (Ref: Range)".
                If any digit or text is blurry or uncertain, append "[VERIFY]".
                Do NOT invent values. Do NOT diagnose.
                """.trimIndent()
            )
        }
        val response = runWithFallback { model, _ -> model.generateContent(prompt) }
        return response.text.orEmpty()
    }

    /**
     * Identifies a medicine from any combination of:
     * - typed medicine name / salt / QR text
     * - decoded ML Kit QR/barcode value
     * - attached photo of a medicine strip, bottle, box, or QR label
     * Returns structured EN/HI/MR educational guidance covering uses, effects, timing,
     * expected results, side effects, precautions, warning signs, and pharmacist questions.
     */
    suspend fun identifyMedicineStructured(
        queryText: String,
        scannedCode: String?,
        bitmap: Bitmap?,
        lang: AppLanguage,
        mode: LearningMode
    ): Pair<MedicineGuideInfo, String> {
        val textPrompt = buildString {
            appendLine(languageInstruction(lang, mode))
            appendLine("Identify this medicine (if recognizable) and fill every field of the JSON schema clearly and accurately.")
            appendLine("Keep relatedOrgans strictly from: brain, thyroid, heart, lungs, liver, stomach, pancreas, kidneys, intestines, bladder.")
            if (queryText.isNotBlank()) {
                appendLine("USER ENTERED TEXT: $queryText")
            }
            if (!scannedCode.isNullOrBlank()) {
                appendLine("DECODED QR / BARCODE VALUE: $scannedCode")
            }
            if (bitmap != null) {
                appendLine("An image of the medicine packaging, strip, label, or QR code is attached. Read any visible brand name, generic salt, strength, timing note, and warnings carefully. If unclear, state that transparently in confidenceNote.")
            }
        }

        val promptContent = content {
            if (bitmap != null) image(bitmap)
            text(textPrompt)
        }

        return runWithFallback(
            primary = primaryMedicineModel,
            fallback = fallbackMedicineModel
        ) { model, modelName ->
            val buffer = StringBuilder()
            model.generateContentStream(promptContent).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) buffer.append(delta)
            }
            val rawJson = buffer.toString().trim()
            if (rawJson.isBlank()) {
                throw IllegalStateException("Model returned empty medicine guide JSON.")
            }
            parseMedicineGuideJson(rawJson, scannedCode.orEmpty()) to modelName
        }
    }

    private fun parseMedicineGuideJson(jsonString: String, scannedCode: String): MedicineGuideInfo {
        val json = JSONObject(jsonString)
        fun JSONObject.optStrings(key: String): List<String> {
            val arr = optJSONArray(key) ?: return emptyList()
            return (0 until arr.length()).mapNotNull { idx ->
                arr.optString(idx).trim().takeIf { it.isNotBlank() }
            }
        }
        val validOrgans = setOf("brain", "thyroid", "heart", "lungs", "liver", "stomach", "pancreas", "kidneys", "intestines", "bladder")
        return MedicineGuideInfo(
            medicineName = json.optString("medicineName").trim().ifBlank { "Medicine Information" },
            activeIngredient = json.optString("activeIngredient").trim(),
            category = json.optString("category").trim(),
            scannedCode = scannedCode,
            confidenceNote = json.optString("confidenceNote").trim(),
            usesAndSymptoms = json.optStrings("usesAndSymptoms"),
            howItWorks = json.optString("howItWorks").trim(),
            whenToTake = json.optStrings("whenToTake"),
            expectedResults = json.optString("expectedResults").trim(),
            sideEffects = json.optStrings("sideEffects"),
            precautionsAndAvoid = json.optStrings("precautionsAndAvoid"),
            warningSigns = json.optStrings("warningSigns"),
            pharmacistQuestions = json.optStrings("pharmacistQuestions"),
            relatedOrgans = json.optStrings("relatedOrgans").map { it.lowercase() }.filter { it in validOrgans }.distinct().take(3),
            safetyNote = json.optString("safetyNote").trim()
        )
    }

    /**
     * Analyzes a meal recorded via text, voice transcript, and/or photo using Firebase AI Logic.
     * Strictly non-diagnostic and prioritizes affordable, commonly available Indian foods.
     */
    suspend fun analyzeMealStructured(
        foodText: String,
        mealType: String,
        ageGroup: String,
        dietPreference: String,
        bitmap: Bitmap?,
        lang: AppLanguage,
        mode: LearningMode
    ): Pair<MealAnalysisInfo, String> {
        val promptText = buildString {
            appendLine(languageInstruction(lang, mode))
            appendLine("Analyze this recorded meal for educational nutrition understanding and fill every JSON field.")
            appendLine("Meal Type: $mealType")
            appendLine("Family Member Age Group: $ageGroup (remember children, teens, adults, and seniors have different nutrition needs)")
            appendLine("Diet Preference: $dietPreference (NEVER recommend eggs/meat to Vegetarian users)")
            if (foodText.isNotBlank()) {
                appendLine("USER DESCRIBED FOOD: $foodText")
            }
            if (bitmap != null) {
                appendLine("A meal photograph is attached. Estimate roughly what common Indian dishes/foods are visible and state clearly that photo estimates are approximate.")
            }
        }
        val promptContent = content {
            if (bitmap != null) image(bitmap)
            text(promptText)
        }
        return runWithFallback(
            primary = primaryMealModel,
            fallback = fallbackMealModel
        ) { model, modelName ->
            val buffer = StringBuilder()
            model.generateContentStream(promptContent).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) buffer.append(delta)
            }
            val rawJson = buffer.toString().trim()
            if (rawJson.isBlank()) {
                throw IllegalStateException("Model returned empty meal analysis JSON.")
            }
            parseMealAnalysisJson(rawJson) to modelName
        }
    }

    private fun parseMealAnalysisJson(jsonString: String): MealAnalysisInfo {
        val json = JSONObject(jsonString)
        fun JSONObject.optStrings(key: String): List<String> {
            val arr = optJSONArray(key) ?: return emptyList()
            return (0 until arr.length()).mapNotNull { idx ->
                arr.optString(idx).trim().takeIf { it.isNotBlank() }
            }
        }
        return MealAnalysisInfo(
            foodSummary = json.optString("foodSummary").trim().ifBlank { "Home Meal Estimate" },
            estimatedCalories = json.optInt("estimatedCalories", 0).coerceIn(0, 8000),
            estimatedProteinG = json.optInt("estimatedProteinG", 0).coerceIn(0, 500),
            estimatedCarbsG = json.optInt("estimatedCarbsG", 0).coerceIn(0, 1500),
            estimatedFiberG = json.optInt("estimatedFiberG", 0).coerceIn(0, 300),
            nutrientsContained = json.optStrings("nutrientsContained"),
            whyBodyNeedsThem = json.optStrings("whyBodyNeedsThem"),
            affordableVarietySuggestions = json.optStrings("affordableVarietySuggestions"),
            possiblyLowNutrients = json.optStrings("possiblyLowNutrients"),
            ageNote = json.optString("ageNote").trim(),
            affordableCareNote = json.optString("affordableCareNote").trim(),
            safetyNote = json.optString("safetyNote").trim()
        )
    }
}
