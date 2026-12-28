package com.example.core

import android.graphics.Bitmap
import android.util.Log
import com.example.data.AppLanguage
import com.example.data.LearningMode
import com.example.data.MedicalKnowledgeBase
import com.example.data.MedicalKnowledgeEntry
import com.example.data.PossibleExplanation
import com.example.data.SourcedClaim
import com.example.data.StructuredAiResponse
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
            You are SwaDeh AI, a safety-first, educational health awareness assistant.
            STRICT RULES:
            - NEVER diagnose a disease, prescribe medication, give dosages, or claim a user is healthy.
            - NEVER state that a highlighted 3D organ or logged observation is definitely causing a symptom.
            - ALWAYS distinguish CONFIRMED MEDICAL FACTS (only from the provided VERIFIED MEDICAL KNOWLEDGE BASE, cited by exact sourceId) from POSSIBLE EXPLANATIONS (cautious wording like "could be related to", "sometimes associated with").
            - NEVER invent source IDs, URLs, studies, or statistics. If evidence is missing from the provided knowledge base, say so transparently in uncertaintyNote.
            - Keep explanations compassionate, structured, and easy to scan.
            - Remind the user that information is educational only and to consult a qualified doctor.
            """.trimIndent()
        )
    }

    private val educationalResponseSchema = Schema.obj(
        properties = mapOf(
            "plainSummary" to Schema.string(
                description = "A calm, plain-language 1-3 sentence educational summary answering the user's question safely without diagnosing."
            ),
            "confirmedFacts" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "statement" to Schema.string(description = "An established medical fact supported strictly by the provided verified knowledge base."),
                        "sourceId" to Schema.string(description = "Exact source ID copied verbatim from the provided VERIFIED MEDICAL KNOWLEDGE BASE (e.g. SRC-WHO-CVD-01).")
                    )
                ),
                description = "List of confirmed medical facts, each strictly linked to a provided verified sourceId."
            ),
            "possibleExplanations" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "title" to Schema.string(description = "Short label for a possible factor or explanation."),
                        "explanation" to Schema.string(description = "Cautious, non-diagnostic explanation using phrases like 'could be related to' or 'sometimes associated with'."),
                        "sourceId" to Schema.string(description = "Optional exact sourceId from the provided knowledge base, or empty string if general context.", nullable = true)
                    ),
                    optionalProperties = listOf("sourceId")
                ),
                description = "Possible general explanations clearly separated from confirmed facts."
            ),
            "contextLinks" to Schema.array(
                items = Schema.string(),
                description = "Observations connecting ONLY user-authorized symptom history or daily logs using cautious non-causal phrasing. Empty array if no personal context was provided."
            ),
            "relatedOrgans" to Schema.array(
                items = Schema.string(),
                description = "Relevant organ IDs strictly from: brain, thyroid, heart, lungs, liver, stomach, pancreas, kidneys, intestines, bladder."
            ),
            "selfCareSteps" to Schema.array(
                items = Schema.string(),
                description = "Safe supportive general wellness steps. Zero medication names, prescriptions, or dosages."
            ),
            "warningSigns" to Schema.array(
                items = Schema.string(),
                description = "Red-flag warning signs requiring prompt or emergency care (include India 112 / 108 where relevant)."
            ),
            "doctorQuestions" to Schema.array(
                items = Schema.string(),
                description = "Concrete questions the user can ask a qualified healthcare professional."
            ),
            "uncertaintyNote" to Schema.string(
                description = "Transparent statement explaining any limitations in available verified evidence or why medical evaluation is needed."
            ),
            "citationIds" to Schema.array(
                items = Schema.string(),
                description = "List of exact source IDs used from the provided VERIFIED MEDICAL KNOWLEDGE BASE."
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

    private fun languageInstruction(lang: AppLanguage, mode: LearningMode): String {
        val langName = when (lang) {
            AppLanguage.EN -> "English"
            AppLanguage.HI -> "Hindi (Devanagari script, clear everyday wording; keep sourceId values in exact ASCII e.g. SRC-WHO-CVD-01 and relatedOrgans in English IDs)"
            AppLanguage.MR -> "Marathi (Devanagari script, clear everyday wording; keep sourceId values in exact ASCII e.g. SRC-WHO-CVD-01 and relatedOrgans in English IDs)"
        }
        val modeNote = when (mode) {
            LearningMode.EVERYDAY -> "Use Everyday Mode: simple, reassuring, jargon-free language with clear examples."
            LearningMode.STUDENT -> "Use Student Mode: include accurate anatomical terminology, physiological mechanisms, and structured study bullets."
        }
        return "Respond in $langName. $modeNote"
    }

    /**
     * Generates a strictly structured, grounded educational health response with split-timeout failover.
     * Always passes through SafetyEngine.validateAndSanitizeResponse() by the caller before display.
     */
    suspend fun generateStructuredEducationalResponse(
        question: String,
        retrievedKnowledge: List<MedicalKnowledgeEntry>,
        authorizedContextBlock: String,
        lang: AppLanguage,
        mode: LearningMode,
        onStatus: (String) -> Unit = {}
    ): StructuredAiGenerationResult {
        val knowledgeBlock = MedicalKnowledgeBase.buildGroundingPromptBlock(retrievedKnowledge)
        val prompt = """
            ${languageInstruction(lang, mode)}

            $knowledgeBlock

            $authorizedContextBlock

            USER QUESTION:
            $question

            INSTRUCTIONS:
            - Populate confirmedFacts ONLY with established statements directly supported by the VERIFIED MEDICAL KNOWLEDGE BASE above, copying the exact sourceId.
            - Put all non-definitive or broader considerations into possibleExplanations using cautious language ("could be related to", "sometimes associated with").
            - Populate contextLinks ONLY if user-authorized personal health observations were provided above; clearly treat them as self-reported patterns, never causes.
            - Populate relatedOrgans strictly using valid IDs: brain, thyroid, heart, lungs, liver, stomach, pancreas, kidneys, intestines, bladder.
            - Never diagnose, prescribe medications, suggest dosages, or invent references.
            - If the retrieved knowledge base does not fully cover the question, state that transparently in uncertaintyNote.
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
            citationIds = json.optStringList("citationIds")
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
        val prompt = """
            ${languageInstruction(lang, mode)}

            $knowledgeBlock

            A user logged a symptom near anatomical region "$organName" (NOTE: never assume this organ is definitely responsible).
            Category: $category
            Description: $description
            Type of discomfort: $discomfortType
            Started: $startedDate | Duration: $durationText | Frequency: $frequency | Severity: $severity/10
            Possible triggers: $triggers
            Extra observations: $observations

            Provide a calm, well-structured educational breakdown with EXACTLY these labeled sections:
            A. Confirmed medical facts (cite exact [SRC-...] IDs from above)
            B. Possible general explanations (use cautious language: "could be related to", "sometimes associated with")
            C. Relevant anatomical structures & related body systems
            D. General precautions & supportive self-care (NO medication dosages)
            E. Warning signs requiring prompt medical attention (include 112 / 108 in India for emergencies)
            F. Questions to discuss with a doctor
            G. Traceable verified sources (ONLY list exact [SRC-...] IDs and official reference titles provided above)
        """.trimIndent()

        return runWithFallback { model, _ ->
            val sb = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    sb.append(delta)
                    onChunk(sb.toString())
                }
            }
            sb.toString()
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
            ${languageInstruction(lang, mode)}

            $knowledgeBlock

            Explain this user-entered/verified medical lab report educationally (NO diagnosis, NO confirming disease from a number alone):
            Report Title: $reportTitle
            Extracted Values & Reference Ranges:
            $testsText

            Include:
            1. Confirmed plain-language facts for each recognizable test citing exact [SRC-...] IDs from above.
            2. Note which organ system each marker relates to.
            3. Highlight any values that appear outside the listed laboratory reference range using cautious wording ("worth discussing with your doctor").
            4. Remind the user that interpretation depends on clinical context and to verify OCR-extracted digits against the original paper report.
            5. Suggested questions to ask their doctor + ONLY the exact verified sources provided above.
        """.trimIndent()

        return runWithFallback { model, _ ->
            val sb = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    sb.append(delta)
                    onChunk(sb.toString())
                }
            }
            sb.toString()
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
}
