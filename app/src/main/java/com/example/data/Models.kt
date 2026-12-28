package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class AppLanguage(val code: String, val label: String, val nativeLabel: String, val localeTag: String) {
    EN("EN", "English", "English", "en-IN"),
    HI("HI", "Hindi", "हिन्दी", "hi-IN"),
    MR("MR", "Marathi", "मराठी", "mr-IN");

    companion object {
        fun fromCode(raw: String?): AppLanguage =
            entries.firstOrNull { it.code.equals(raw, ignoreCase = true) } ?: EN
    }
}

enum class LearningMode(val code: String) {
    EVERYDAY("EVERYDAY"),
    FAMILY("FAMILY"),
    STUDENT("STUDENT");

    companion object {
        fun fromCode(raw: String?): LearningMode = when (raw?.trim()?.uppercase()) {
            "BASIC", "EVERYDAY" -> EVERYDAY
            "FAMILY" -> FAMILY
            "DETAILED", "STUDENT" -> STUDENT
            else -> EVERYDAY
        }
    }
}

enum class AnatomyLayer(val id: String) {
    SKIN("skin"),
    MUSCULAR("muscular"),
    SKELETAL("skeletal"),
    NERVOUS("nervous"),
    CIRCULATORY("circulatory"),
    RESPIRATORY("respiratory"),
    DIGESTIVE("digestive"),
    ORGANS("organs")
}

@Keep
@IgnoreExtraProperties
data class HealthProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val ageGroup: String = "18-30",
    val bloodGroup: String = "",
    val language: String = "EN",
    val learningMode: String = "EVERYDAY",
    val waterGoalMl: Long = 2500L,
    val sleepGoalHours: Double = 7.5,
    val activityGoalMin: Long = 40L,
    val existingConditions: String = "",
    val allergies: String = "",
    val dpdpConsentAccepted: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SymptomLog(
    @DocumentId val id: String = "",
    val bodyPartId: String = "",
    val organId: String = "brain",
    val category: String = "Other",
    val description: String = "",
    val discomfortType: String = "",
    val startedDate: String = "",
    val durationText: String = "",
    val frequency: String = "",
    val severity: Long = 3L,
    val triggers: String = "",
    val observations: String = "",
    val emergencyFlag: Boolean = false,
    val aiSummary: String = "",
    val sampleData: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DailyHealthLog(
    @DocumentId val id: String = "",
    val dateKey: String = "",
    val waterMl: Long = 0L,
    val sleepHours: Double = 0.0,
    val activityMinutes: Long = 0L,
    val mealsNote: String = "",
    val stressLevel: Long = 2L,
    val mood: String = "Balanced",
    val energyLevel: Long = 3L,
    val notes: String = "",
    val sampleData: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MedicalReport(
    @DocumentId val id: String = "",
    val title: String = "",
    val reportDate: String = "",
    val labName: String = "",
    val sourceType: String = "MANUAL",
    val testsText: String = "",
    val mappedOrganId: String = "heart",
    val aiExplanation: String = "",
    val userVerified: Boolean = false,
    val sampleData: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LearningProgress(
    @DocumentId val id: String = "",
    val organId: String = "",
    val completedSections: Long = 0L,
    val totalSections: Long = 4L,
    val quizScore: Long = 0L,
    val quizTotal: Long = 0L,
    val lessonCompleted: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Reminder(
    @DocumentId val id: String = "",
    val title: String = "",
    val category: String = "Hydration",
    val timeLabel: String = "09:00 AM",
    val frequency: String = "Daily",
    val enabled: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DoctorVisit(
    @DocumentId val id: String = "",
    val title: String = "",
    val periodLabel: String = "Last 30 Days",
    val chiefConcern: String = "",
    val questionsText: String = "",
    val notesSummary: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

sealed interface AsyncUiState<out T> {
    data object Loading : AsyncUiState<Nothing>
    data class Success<T>(val data: T) : AsyncUiState<T>
    data class Error(val message: String) : AsyncUiState<Nothing>
}

sealed interface AiResponseState {
    data object Idle : AiResponseState
    data object Loading : AiResponseState
    data class Streaming(val text: String) : AiResponseState
    data class Success(val text: String) : AiResponseState
    data class Error(val message: String) : AiResponseState
}

enum class ExplanationDepth(val code: String) {
    BASIC("BASIC"),
    DETAILED("DETAILED"),
    LEARNING("LEARNING");

    fun nextDeeper(): ExplanationDepth = when (this) {
        BASIC -> DETAILED
        DETAILED -> LEARNING
        LEARNING -> LEARNING
    }
}

data class SimpleTermExplanation(
    val term: String,
    val meaning: String
)

data class SourcedClaim(
    val statement: String,
    val sourceId: String,
    val verifiedSource: Boolean = false
)

data class PossibleExplanation(
    val title: String,
    val explanation: String,
    val sourceId: String = "",
    val verifiedSource: Boolean = false
)

data class StructuredAiResponse(
    val plainSummary: String,
    val confirmedFacts: List<SourcedClaim> = emptyList(),
    val possibleExplanations: List<PossibleExplanation> = emptyList(),
    val contextLinks: List<String> = emptyList(),
    val relatedOrgans: List<String> = emptyList(),
    val selfCareSteps: List<String> = emptyList(),
    val warningSigns: List<String> = emptyList(),
    val doctorQuestions: List<String> = emptyList(),
    val uncertaintyNote: String = "",
    val citationIds: List<String> = emptyList(),
    val whenToSeeDoctor: String = "",
    val learnMoreText: String = "",
    val glossaryTerms: List<SimpleTermExplanation> = emptyList(),
    val followUpSuggestions: List<String> = emptyList(),
    val safetyBannerNote: String = "Educational information only — consult a qualified doctor for medical advice."
) {
    fun toPlainReadableText(lang: AppLanguage = AppLanguage.EN): String = buildString {
        appendLine(plainSummary)
        if (possibleExplanations.isNotEmpty()) {
            val h = when (lang) {
                AppLanguage.EN -> "Possible explanations:"
                AppLanguage.HI -> "संभावित कारण:"
                AppLanguage.MR -> "शक्य कारणे:"
            }
            appendLine("\n$h")
            possibleExplanations.forEach { exp ->
                val line = if (exp.title.isNotBlank() && exp.explanation.isNotBlank() && exp.title != "Possible factor") {
                    "${exp.title}: ${exp.explanation}"
                } else {
                    exp.explanation.ifBlank { exp.title }
                }
                appendLine("• $line")
            }
        }
        if (selfCareSteps.isNotEmpty()) {
            val h = when (lang) {
                AppLanguage.EN -> "What you can do:"
                AppLanguage.HI -> "आप क्या कर सकते हैं:"
                AppLanguage.MR -> "तुम्ही काय करू शकता:"
            }
            appendLine("\n$h")
            selfCareSteps.forEach { appendLine("• $it") }
        }
        if (whenToSeeDoctor.isNotBlank() || warningSigns.isNotEmpty()) {
            val h = when (lang) {
                AppLanguage.EN -> "When to consult a doctor:"
                AppLanguage.HI -> "डॉक्टर से कब मिलें:"
                AppLanguage.MR -> "डॉक्टरांचा सल्ला कधी घ्यावा:"
            }
            appendLine("\n$h")
            if (whenToSeeDoctor.isNotBlank()) appendLine(whenToSeeDoctor)
            warningSigns.forEach { appendLine("• $it") }
        }
        if (confirmedFacts.isNotEmpty()) {
            val h = when (lang) {
                AppLanguage.EN -> "What we know:"
                AppLanguage.HI -> "हमें क्या पता है:"
                AppLanguage.MR -> "आपल्याला काय माहिती आहे:"
            }
            appendLine("\n$h")
            confirmedFacts.forEach { appendLine("• ${it.statement}") }
        }
        append("\n$safetyBannerNote")
    }.trim()
}

data class AuthorizedHealthContextConfig(
    val includeSymptomHistory: Boolean = false,
    val includeDailyObservations: Boolean = false,
    val includeMedicalReports: Boolean = false,
    val includeProfileBasics: Boolean = false,
    val include3dOrganFocus: Boolean = true
) {
    val activeCount: Int
        get() = listOf(
            includeSymptomHistory,
            includeDailyObservations,
            includeMedicalReports,
            includeProfileBasics,
            include3dOrganFocus
        ).count { it }
}

data class HealthContextSnapshot(
    val summaryBadges: List<String>,
    val promptBlock: String,
    val symptomCategories: List<String>,
    val labMarkers: List<com.example.core.LabMarkerExplanation>,
    val patterns: List<com.example.core.PatternObservation>
)

data class ChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val emergencyFlag: Boolean = false,
    val sources: List<String> = emptyList(),
    val structured: StructuredAiResponse? = null,
    val retrievedSources: List<MedicalKnowledgeEntry> = emptyList(),
    val safetyAssessment: com.example.core.SafetyAssessment? = null,
    val contextUsedBadges: List<String> = emptyList(),
    val safetySanitized: Boolean = false,
    val isError: Boolean = false,
    val modelUsed: String = "",
    val originalQuestion: String = "",
    val languageCode: String = "EN",
    val explanationDepth: ExplanationDepth = ExplanationDepth.BASIC
)
