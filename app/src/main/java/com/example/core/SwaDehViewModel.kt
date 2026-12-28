package com.example.core

import android.content.Context
import android.graphics.Bitmap
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AiResponseState
import com.example.data.AnatomyCatalog
import com.example.data.AnatomyLayer
import com.example.data.AppLanguage
import com.example.data.AuthorizedHealthContextConfig
import com.example.data.ChatMessage
import com.example.data.DailyHealthLog
import com.example.data.DoctorVisit
import com.example.data.HealthProfile
import com.example.data.LearningMode
import com.example.data.MedicalKnowledgeBase
import com.example.data.LearningProgress
import com.example.data.MedicalReport
import com.example.data.Reminder
import com.example.data.SymptomLog
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class SwaDehViewModel(
    private val uid: String,
    private val displayName: String,
    private val repository: SwaDehStore,
    private val aiService: GeminiAiService = GeminiAiService(),
    initialDarkTheme: Boolean = false,
    initialReducedMotion: Boolean = false,
    private val onDarkThemePersisted: (Boolean) -> Unit = {},
    private val onReducedMotionPersisted: (Boolean) -> Unit = {}
) : ViewModel() {

    private var tts: TextToSpeech? = null
    private var ttsReady = false

    val todayKey: String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    // --- Snackbar / Banner Feedback ---
    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    fun clearToast() { _toastMessage.value = null }
    fun showToast(msg: String) { _toastMessage.value = msg }

    // --- Language & Learning Mode (synced to Firestore profile) ---
    private val _language = MutableStateFlow(AppLanguage.EN)
    val language: StateFlow<AppLanguage> = _language.asStateFlow()

    private val _learningMode = MutableStateFlow(LearningMode.EVERYDAY)
    val learningMode: StateFlow<LearningMode> = _learningMode.asStateFlow()

    // --- Dark Theme & Accessibility Reduced Motion (persisted per UID) ---
    private val _darkTheme = MutableStateFlow(initialDarkTheme)
    val darkTheme: StateFlow<Boolean> = _darkTheme.asStateFlow()
    fun setDarkTheme(enabled: Boolean) {
        _darkTheme.value = enabled
        onDarkThemePersisted(enabled)
    }

    private val _reducedMotion = MutableStateFlow(initialReducedMotion)
    val reducedMotion: StateFlow<Boolean> = _reducedMotion.asStateFlow()
    fun setReducedMotion(enabled: Boolean) {
        _reducedMotion.value = enabled
        onReducedMotionPersisted(enabled)
    }

    // --- Initial Loading Indicator (prevents false empty-state flash on login) ---
    private val _isInitialLoading = MutableStateFlow(true)
    val isInitialLoading: StateFlow<Boolean> = _isInitialLoading.asStateFlow()

    // --- 3D Anatomy State ---
    private val _selectedOrganId = MutableStateFlow<String?>(null)
    val selectedOrganId: StateFlow<String?> = _selectedOrganId.asStateFlow()

    private val _activeLayers = MutableStateFlow(
        setOf(
            AnatomyLayer.SKIN,
            AnatomyLayer.SKELETAL,
            AnatomyLayer.CIRCULATORY,
            AnatomyLayer.RESPIRATORY,
            AnatomyLayer.DIGESTIVE,
            AnatomyLayer.NERVOUS,
            AnatomyLayer.ORGANS
        )
    )
    val activeLayers: StateFlow<Set<AnatomyLayer>> = _activeLayers.asStateFlow()

    fun selectOrgan(organId: String?) { _selectedOrganId.value = organId }
    fun toggleLayer(layer: AnatomyLayer) {
        val current = _activeLayers.value.toMutableSet()
        if (layer in current) current.remove(layer) else current.add(layer)
        _activeLayers.value = current
    }

    fun setLayers(layers: Set<AnatomyLayer>) {
        _activeLayers.value = layers
    }

    // --- Real-time Firestore Streams with Two-Tier Cancellation Unwrapping ---
    private fun <T> safeListStream(
        flow: kotlinx.coroutines.flow.Flow<List<T>>,
        errorLabel: String
    ): StateFlow<List<T>> = flow
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            Log.e("SwaDehVM", "$errorLabel: ${(firestoreError ?: error).message}")
            _toastMessage.value = "$errorLabel. Check connection or permissions."
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val profile: StateFlow<HealthProfile?> = repository.observeProfile(uid)
        .map { p ->
            if (p != null) {
                _language.value = AppLanguage.fromCode(p.language)
                _learningMode.value = LearningMode.fromCode(p.learningMode)
                _isInitialLoading.value = false
            }
            p
        }
        .catch { error ->
            val fe = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
            if (fe == null && error is CancellationException) throw error
            _isInitialLoading.value = false
            emit(null)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val symptoms: StateFlow<List<SymptomLog>> = safeListStream(repository.observeSymptoms(uid), "Failed to load symptoms")
    val dailyLogs: StateFlow<List<DailyHealthLog>> = safeListStream(repository.observeDailyLogs(uid), "Failed to load daily logs")
    val reports: StateFlow<List<MedicalReport>> = safeListStream(repository.observeReports(uid), "Failed to load medical reports")
    val learningProgress: StateFlow<List<LearningProgress>> = safeListStream(repository.observeLearningProgress(uid), "Failed to load learning progress")
    val reminders: StateFlow<List<Reminder>> = safeListStream(repository.observeReminders(uid), "Failed to load reminders")
    val doctorVisits: StateFlow<List<DoctorVisit>> = safeListStream(repository.observeDoctorVisits(uid), "Failed to load doctor reports")

    // --- Safety & AI States ---
    private val _symptomAiState = MutableStateFlow<AiResponseState>(AiResponseState.Idle)
    val symptomAiState: StateFlow<AiResponseState> = _symptomAiState.asStateFlow()

    private val _symptomSafety = MutableStateFlow<SafetyAssessment?>(null)
    val symptomSafety: StateFlow<SafetyAssessment?> = _symptomSafety.asStateFlow()

    private val _reportAiState = MutableStateFlow<AiResponseState>(AiResponseState.Idle)
    val reportAiState: StateFlow<AiResponseState> = _reportAiState.asStateFlow()

    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _chatLoading = MutableStateFlow(false)
    val chatLoading: StateFlow<Boolean> = _chatLoading.asStateFlow()

    private val _chatStatusMessage = MutableStateFlow("Screening safety & retrieving verified sources…")
    val chatStatusMessage: StateFlow<String> = _chatStatusMessage.asStateFlow()

    private val _chatEmergency = MutableStateFlow<SafetyAssessment?>(null)
    val chatEmergency: StateFlow<SafetyAssessment?> = _chatEmergency.asStateFlow()

    private val _aiContextConfig = MutableStateFlow(AuthorizedHealthContextConfig())
    val aiContextConfig: StateFlow<AuthorizedHealthContextConfig> = _aiContextConfig.asStateFlow()

    fun updateAiContextConfig(config: AuthorizedHealthContextConfig) {
        _aiContextConfig.value = config
    }

    fun clearChatHistory() {
        _chatMessages.value = emptyList()
        _chatEmergency.value = null
    }

    private val _ocrLoading = MutableStateFlow(false)
    val ocrLoading: StateFlow<Boolean> = _ocrLoading.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                repository.ensureProfile(displayName)
            } finally {
                _isInitialLoading.value = false
            }
        }
    }

    // --- Text-To-Speech (Read Aloud) ---
    private fun attachTtsListener(engine: TextToSpeech) {
        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                _isSpeaking.value = true
            }

            override fun onDone(utteranceId: String?) {
                _isSpeaking.value = false
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                _isSpeaking.value = false
            }

            override fun onError(utteranceId: String?, errorCode: Int) {
                _isSpeaking.value = false
            }

            override fun onStop(utteranceId: String?, interrupted: Boolean) {
                _isSpeaking.value = false
            }
        })
    }

    fun speak(context: Context, text: String) {
        val clean = text.replace("**", "").replace("#", "").take(2500)
        if (clean.isBlank()) return
        if (tts == null) {
            tts = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    ttsReady = true
                    tts?.let { engine ->
                        attachTtsListener(engine)
                        engine.language = Locale.forLanguageTag(_language.value.localeTag)
                        val res = engine.speak(clean, TextToSpeech.QUEUE_FLUSH, null, "swadeh_tts")
                        _isSpeaking.value = res == TextToSpeech.SUCCESS
                    }
                } else {
                    _isSpeaking.value = false
                    _toastMessage.value = "Read-aloud voice is unavailable on this device."
                }
            }
        } else if (ttsReady) {
            tts?.let { engine ->
                engine.language = Locale.forLanguageTag(_language.value.localeTag)
                val res = engine.speak(clean, TextToSpeech.QUEUE_FLUSH, null, "swadeh_tts")
                _isSpeaking.value = res == TextToSpeech.SUCCESS
            }
        }
    }

    fun stopSpeaking() {
        tts?.stop()
        _isSpeaking.value = false
    }

    override fun onCleared() {
        tts?.stop()
        tts?.shutdown()
        super.onCleared()
    }

    // --- Preferences ---
    fun setLanguage(lang: AppLanguage) {
        _language.value = lang
        viewModelScope.launch {
            val res = repository.updateProfile(mapOf("language" to lang.code))
            if (res.isFailure) {
                _toastMessage.value = "Could not sync language preference."
            }
        }
    }

    fun setLearningMode(mode: LearningMode) {
        _learningMode.value = mode
        viewModelScope.launch {
            val res = repository.updateProfile(mapOf("learningMode" to mode.code))
            if (res.isFailure) {
                _toastMessage.value = "Could not sync learning mode."
            }
        }
    }

    fun updateProfileFields(
        name: String,
        ageGroup: String,
        bloodGroup: String,
        conditions: String,
        allergies: String,
        waterGoalMl: Long,
        sleepGoalHours: Double,
        activityGoalMin: Long
    ) {
        viewModelScope.launch {
            val res = repository.updateProfile(
                mapOf(
                    "displayName" to name.trim().ifBlank { "SwaDeh Member" }.take(80),
                    "ageGroup" to ageGroup.take(32),
                    "bloodGroup" to bloodGroup.take(16),
                    "existingConditions" to conditions.take(1000),
                    "allergies" to allergies.take(600),
                    "waterGoalMl" to waterGoalMl.coerceIn(500L, 10000L),
                    "sleepGoalHours" to sleepGoalHours.coerceIn(3.0, 14.0),
                    "activityGoalMin" to activityGoalMin.coerceIn(5L, 300L)
                )
            )
            _toastMessage.value = if (res.isSuccess) "Profile saved securely." else "Could not update profile."
        }
    }

    // --- Symptom Workflow (Safety Gate BEFORE AI) ---
    fun resetSymptomAi() {
        _symptomAiState.value = AiResponseState.Idle
        _symptomSafety.value = null
    }

    fun submitSymptomAndExplain(
        organId: String,
        category: String,
        description: String,
        discomfortType: String,
        startedDate: String,
        durationText: String,
        frequency: String,
        severity: Int,
        triggers: String,
        observations: String
    ) {
        val safety = SafetyEngine.assess(
            text = "$category $description $discomfortType $observations",
            severity = severity,
            category = category
        )
        _symptomSafety.value = safety

        // ALWAYS log the record safely first
        viewModelScope.launch {
            val saveRes = repository.addSymptom(
                SymptomLog(
                    bodyPartId = organId,
                    organId = organId,
                    category = category,
                    description = description,
                    discomfortType = discomfortType,
                    startedDate = startedDate.ifBlank { todayKey },
                    durationText = durationText,
                    frequency = frequency,
                    severity = severity.toLong(),
                    triggers = triggers,
                    observations = observations,
                    emergencyFlag = safety.isEmergency,
                    aiSummary = if (safety.isEmergency) safety.guidance else ""
                )
            )
            _toastMessage.value = if (saveRes.isSuccess) {
                "Symptom logged securely."
            } else {
                "Could not save symptom record."
            }
        }

        // CRITICAL SAFETY RULE: Never run casual AI explanations during detected medical emergencies
        if (safety.isEmergency) {
            _symptomAiState.value = AiResponseState.Idle
            return
        }

        val organ = AnatomyCatalog.findById(organId)
        viewModelScope.launch {
            _symptomAiState.value = AiResponseState.Loading
            try {
                val fullText = aiService.analyzeSymptomStructured(
                    organName = organ.name.en,
                    category = category,
                    description = description,
                    discomfortType = discomfortType,
                    startedDate = startedDate.ifBlank { todayKey },
                    durationText = durationText,
                    frequency = frequency,
                    severity = severity,
                    triggers = triggers,
                    observations = observations,
                    lang = _language.value,
                    mode = _learningMode.value,
                    onChunk = { _symptomAiState.value = AiResponseState.Streaming(it) }
                )
                if (fullText.isNotBlank()) {
                    _symptomAiState.value = AiResponseState.Success(fullText)
                } else {
                    _symptomAiState.value = AiResponseState.Error("The AI guide returned an empty response.")
                }
            } catch (e: TimeoutCancellationException) {
                _symptomAiState.value = AiResponseState.Error("AI response timed out. Please retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("SwaDehVM", "Symptom AI failed", e)
                _symptomAiState.value = AiResponseState.Error(e.localizedMessage ?: "AI explanation unavailable.")
            }
        }
    }

    fun deleteSymptom(id: String) {
        viewModelScope.launch {
            val res = repository.deleteSymptom(id)
            if (res.isFailure) {
                _toastMessage.value = "Could not remove symptom record."
            }
        }
    }

    fun restoreSymptom(symptom: SymptomLog) {
        viewModelScope.launch {
            val res = repository.addSymptom(symptom)
            _toastMessage.value = if (res.isSuccess) "Symptom entry restored." else "Could not restore symptom entry."
        }
    }

    // --- Daily Tracker ---
    fun saveDailyLog(
        dateKey: String,
        waterMl: Long,
        sleepHours: Double,
        activityMinutes: Long,
        mealsNote: String,
        stressLevel: Long,
        mood: String,
        energyLevel: Long,
        notes: String
    ) {
        viewModelScope.launch {
            val res = repository.upsertDailyLog(
                DailyHealthLog(
                    dateKey = dateKey,
                    waterMl = waterMl,
                    sleepHours = sleepHours,
                    activityMinutes = activityMinutes,
                    mealsNote = mealsNote,
                    stressLevel = stressLevel,
                    mood = mood,
                    energyLevel = energyLevel,
                    notes = notes,
                    sampleData = false
                )
            )
            _toastMessage.value = if (res.isSuccess) "Daily activity saved for $dateKey." else "Failed to save daily log."
        }
    }

    // --- Medical Reports ---
    fun extractTextFromReportBitmap(bitmap: Bitmap, onExtracted: (String) -> Unit) {
        viewModelScope.launch {
            _ocrLoading.value = true
            try {
                val extracted = aiService.extractReportFromImage(bitmap)
                onExtracted(extracted)
                if (extracted.isBlank()) {
                    _toastMessage.value = "No readable lab text detected. Please enter values manually."
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("SwaDehVM", "OCR extraction failed", e)
                _toastMessage.value = e.localizedMessage ?: "Could not scan report image."
            } finally {
                _ocrLoading.value = false
            }
        }
    }

    fun analyzeAndSaveReport(
        title: String,
        reportDate: String,
        labName: String,
        sourceType: String,
        testsText: String,
        userVerified: Boolean
    ) {
        val matchedMarkers = SafetyEngine.matchKnownLabMarkers(testsText)
        val organId = matchedMarkers.firstOrNull()?.mappedOrganId ?: "heart"

        viewModelScope.launch {
            _reportAiState.value = AiResponseState.Loading
            var explanation = ""
            try {
                explanation = aiService.explainMedicalReportText(
                    reportTitle = title,
                    testsText = testsText,
                    lang = _language.value,
                    mode = _learningMode.value,
                    onChunk = { _reportAiState.value = AiResponseState.Streaming(it) }
                )
                if (explanation.isNotBlank()) {
                    _reportAiState.value = AiResponseState.Success(explanation)
                } else {
                    _reportAiState.value = AiResponseState.Error("Empty AI explanation received.")
                }
            } catch (e: TimeoutCancellationException) {
                _reportAiState.value = AiResponseState.Error("Report explanation timed out. You can still review saved values.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("SwaDehVM", "Report AI failed", e)
                _reportAiState.value = AiResponseState.Error(e.localizedMessage ?: "Report explanation failed.")
            }

            val saveRes = repository.addMedicalReport(
                MedicalReport(
                    title = title,
                    reportDate = reportDate.ifBlank { todayKey },
                    labName = labName,
                    sourceType = sourceType,
                    testsText = testsText,
                    mappedOrganId = organId,
                    aiExplanation = explanation.take(6000),
                    userVerified = userVerified,
                    sampleData = false
                )
            )
            _toastMessage.value = if (saveRes.isSuccess) {
                "Medical report saved privately."
            } else {
                "Could not save medical report."
            }
        }
    }

    fun deleteReport(id: String) {
        viewModelScope.launch {
            val res = repository.deleteReport(id)
            _toastMessage.value = if (res.isSuccess) "Report deleted." else "Could not delete report."
        }
    }

    // --- Conversational AI Health Guide (Safety-First Pipeline) ---
    fun dismissChatEmergency() { _chatEmergency.value = null }

    fun sendChatMessage(question: String) {
        val trimmed = question.trim()
        if (trimmed.isEmpty()) return

        // Stage 1: Deterministic emergency & crisis safety screen BEFORE any AI call
        val safety = SafetyEngine.assess(trimmed)
        val userMsg = ChatMessage(UUID.randomUUID().toString(), isUser = true, text = trimmed)
        _chatMessages.value = _chatMessages.value + userMsg

        if (safety.isEmergency) {
            _chatEmergency.value = safety
            val emergencySource = MedicalKnowledgeBase.findById("SRC-MOHFW-EMERG-01")
            val emergencyMsg = ChatMessage(
                id = UUID.randomUUID().toString(),
                isUser = false,
                text = "${safety.urgencyLevel}\n\n${safety.guidance}",
                emergencyFlag = true,
                sources = safety.recommendedHelplines,
                retrievedSources = listOfNotNull(emergencySource),
                safetyAssessment = safety
            )
            _chatMessages.value = _chatMessages.value + emergencyMsg
            return
        }

        // Stage 2: Build context strictly from user-authorized personal health observations
        val contextSnapshot = HealthContextBuilder.build(
            config = _aiContextConfig.value,
            profile = profile.value,
            symptoms = symptoms.value,
            dailyLogs = dailyLogs.value,
            reports = reports.value,
            selectedOrganId = _selectedOrganId.value
        )

        // Stage 3: Retrieve traceable verified public-health knowledge entries
        val retrieved = MedicalKnowledgeBase.retrieve(
            query = trimmed,
            selectedOrganId = if (_aiContextConfig.value.include3dOrganFocus) _selectedOrganId.value else null,
            symptomCategories = contextSnapshot.symptomCategories,
            labMarkers = contextSnapshot.labMarkers,
            maxResults = 5
        )
        val allowedSourceIds = retrieved.map { it.id.uppercase() }.toSet()

        val replyId = UUID.randomUUID().toString()
        _chatLoading.value = true
        _chatStatusMessage.value = "Retrieving verified medical guidance…"

        viewModelScope.launch {
            try {
                // Stage 4: Structured Firebase AI Logic generation (strict JSON schema + failover)
                val genResult = aiService.generateStructuredEducationalResponse(
                    question = trimmed,
                    retrievedKnowledge = retrieved,
                    authorizedContextBlock = contextSnapshot.promptBlock,
                    lang = _language.value,
                    mode = _learningMode.value,
                    onStatus = { status -> _chatStatusMessage.value = status }
                )

                // Stage 5: Deterministic post-generation citation & anti-diagnosis validation
                _chatStatusMessage.value = "Verifying citations & safety rules…"
                val validated = SafetyEngine.validateAndSanitizeResponse(
                    raw = genResult.response,
                    allowedSourceIds = allowedSourceIds
                )
                val usedSources = validated.sanitized.citationIds
                    .mapNotNull { MedicalKnowledgeBase.findById(it) }
                    .ifEmpty { retrieved }

                // Stage 6: Emit grounded, transparent educational card
                _chatMessages.value = _chatMessages.value + ChatMessage(
                    id = replyId,
                    isUser = false,
                    text = validated.sanitized.toPlainReadableText(),
                    emergencyFlag = false,
                    sources = usedSources.map { "${it.organization}: ${it.referenceLabel}" },
                    structured = validated.sanitized,
                    retrievedSources = usedSources,
                    safetyAssessment = safety,
                    contextUsedBadges = contextSnapshot.summaryBadges,
                    safetySanitized = validated.hadBlockedClaims,
                    modelUsed = genResult.modelUsed
                )
            } catch (e: TimeoutCancellationException) {
                Log.e("SwaDehVM", "Structured chat timed out", e)
                _chatMessages.value = _chatMessages.value + ChatMessage(
                    id = replyId,
                    isUser = false,
                    text = "AI response timed out. Below are the verified public-health reference summaries retrieved for your question.",
                    retrievedSources = retrieved,
                    safetyAssessment = safety,
                    contextUsedBadges = contextSnapshot.summaryBadges,
                    isError = true
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("SwaDehVM", "Structured chat failed", e)
                _chatMessages.value = _chatMessages.value + ChatMessage(
                    id = replyId,
                    isUser = false,
                    text = "AI service unavailable (${e.localizedMessage ?: "connection error"}). Below are the verified public-health reference summaries retrieved for your question.",
                    retrievedSources = retrieved,
                    safetyAssessment = safety,
                    contextUsedBadges = contextSnapshot.summaryBadges,
                    isError = true
                )
            } finally {
                _chatLoading.value = false
            }
        }
    }

    // --- Learning Centre ---
    fun completeQuiz(organId: String, score: Int, total: Int) {
        viewModelScope.launch {
            val res = repository.saveLearningProgress(
                LearningProgress(
                    organId = organId,
                    completedSections = 4L,
                    totalSections = 4L,
                    quizScore = score.toLong(),
                    quizTotal = total.toLong(),
                    lessonCompleted = true
                )
            )
            _toastMessage.value = if (res.isSuccess) "Progress saved!" else "Could not save quiz progress."
        }
    }

    // --- Reminders ---
    fun addReminder(title: String, category: String, timeLabel: String, frequency: String) {
        viewModelScope.launch {
            val res = repository.addReminder(Reminder(title = title, category = category, timeLabel = timeLabel, frequency = frequency))
            _toastMessage.value = if (res.isSuccess) "Reminder saved." else "Could not save reminder."
        }
    }

    fun toggleReminder(id: String, enabled: Boolean) {
        viewModelScope.launch {
            val res = repository.toggleReminder(id, enabled)
            if (res.isFailure) {
                _toastMessage.value = "Could not update reminder."
            }
        }
    }

    fun deleteReminder(id: String) {
        viewModelScope.launch {
            val res = repository.deleteReminder(id)
            _toastMessage.value = if (res.isSuccess) "Reminder removed." else "Could not delete reminder."
        }
    }

    // --- Doctor Visit Report Save ---
    fun saveDoctorVisit(title: String, periodLabel: String, chiefConcern: String, questionsText: String) {
        viewModelScope.launch {
            val res = repository.saveDoctorVisit(
                DoctorVisit(
                    title = title,
                    periodLabel = periodLabel,
                    chiefConcern = chiefConcern,
                    questionsText = questionsText,
                    notesSummary = "${symptoms.value.size} symptom logs, ${dailyLogs.value.size} daily entries, ${reports.value.size} reports included."
                )
            )
            _toastMessage.value = if (res.isSuccess) "Doctor report saved to history." else "Failed to save report."
        }
    }

    // --- Demo Data & DPDP Controls ---
    fun loadDemoData() {
        viewModelScope.launch {
            val res = repository.loadDemonstrationData()
            _toastMessage.value = if (res.isSuccess) "Sample DEMONSTRATION DATA added." else "Could not load sample data."
        }
    }

    suspend fun buildExportJson(): String = repository.exportUserDataJson(
        profile = profile.value,
        symptoms = symptoms.value,
        dailyLogs = dailyLogs.value,
        reports = reports.value,
        visits = doctorVisits.value
    )

    fun deleteAllData(onComplete: () -> Unit) {
        viewModelScope.launch {
            val res = repository.deleteAllUserData()
            if (res.isSuccess) {
                _toastMessage.value = "All personal data deleted."
                onComplete()
            } else {
                _toastMessage.value = "Could not delete account data."
            }
        }
    }
}
