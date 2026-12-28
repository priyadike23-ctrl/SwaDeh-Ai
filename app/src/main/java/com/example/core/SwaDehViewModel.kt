package com.example.core

import android.content.Context
import android.graphics.Bitmap
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AiGuideStrings
import com.example.data.AiResponseState
import com.example.data.AnatomyCatalog
import com.example.data.AnatomyLayer
import com.example.data.AppLanguage
import com.example.data.AuthorizedHealthContextConfig
import com.example.data.ChatMessage
import com.example.data.DailyHealthLog
import com.example.data.DoctorVisit
import com.example.data.ExplanationDepth
import com.example.data.FamilyMember
import com.example.data.HealthProfile
import com.example.data.LearningMode
import com.example.data.MealAnalysisInfo
import com.example.data.MealAnalysisUiState
import com.example.data.MealLog
import com.example.data.MedicalKnowledgeBase
import com.example.data.LearningProgress
import com.example.data.MedicalReport
import com.example.data.MedicineGuideUiState
import com.example.data.MedicineStrings
import com.example.data.Reminder
import com.example.data.SymptomLog
import com.example.data.cleanReadableHealthText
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
    initialLanguage: AppLanguage = AppLanguage.EN,
    initialDarkTheme: Boolean = false,
    initialReducedMotion: Boolean = false,
    private val onLanguagePersisted: (AppLanguage) -> Unit = {},
    private val onDarkThemePersisted: (Boolean) -> Unit = {},
    private val onReducedMotionPersisted: (Boolean) -> Unit = {}
) : ViewModel() {

    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var syncedInitialLanguage = false

    val todayKey: String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    // --- Snackbar / Banner Feedback ---
    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    fun clearToast() { _toastMessage.value = null }
    fun showToast(msg: String) { _toastMessage.value = msg }

    // --- Language, Learning Mode & AI Explanation Depth ---
    private val _language = MutableStateFlow(initialLanguage)
    val language: StateFlow<AppLanguage> = _language.asStateFlow()

    private val _learningMode = MutableStateFlow(LearningMode.EVERYDAY)
    val learningMode: StateFlow<LearningMode> = _learningMode.asStateFlow()

    private val _explanationDepth = MutableStateFlow(ExplanationDepth.BASIC)
    val explanationDepth: StateFlow<ExplanationDepth> = _explanationDepth.asStateFlow()
    fun setExplanationDepth(depth: ExplanationDepth) {
        _explanationDepth.value = depth
    }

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
                if (!syncedInitialLanguage) {
                    syncedInitialLanguage = true
                    if (initialLanguage != AppLanguage.EN && p.language.equals("EN", ignoreCase = true)) {
                        // Keep the locally persisted HI/MR choice on first load
                        onLanguagePersisted(initialLanguage)
                    } else if (initialLanguage == AppLanguage.EN && !p.language.equals("EN", ignoreCase = true)) {
                        val cloudLang = AppLanguage.fromCode(p.language)
                        _language.value = cloudLang
                        onLanguagePersisted(cloudLang)
                    }
                }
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
    val familyMembers: StateFlow<List<FamilyMember>> = safeListStream(repository.observeFamilyMembers(uid), "Failed to load family profiles")
    val mealLogs: StateFlow<List<MealLog>> = safeListStream(repository.observeMealLogs(uid), "Failed to load meal logs")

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

    private val _chatStatusMessage = MutableStateFlow(AiGuideStrings.loadingStatus.get(initialLanguage))
    val chatStatusMessage: StateFlow<String> = _chatStatusMessage.asStateFlow()

    private val _medicineState = MutableStateFlow<MedicineGuideUiState>(MedicineGuideUiState.Idle)
    val medicineState: StateFlow<MedicineGuideUiState> = _medicineState.asStateFlow()

    private val _medicineScannedCode = MutableStateFlow("")
    val medicineScannedCode: StateFlow<String> = _medicineScannedCode.asStateFlow()

    private val _selectedFamilyMemberId = MutableStateFlow("")
    val selectedFamilyMemberId: StateFlow<String> = _selectedFamilyMemberId.asStateFlow()

    private val _mealAnalysisState = MutableStateFlow<MealAnalysisUiState>(MealAnalysisUiState.Idle)
    val mealAnalysisState: StateFlow<MealAnalysisUiState> = _mealAnalysisState.asStateFlow()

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

    private fun applyTtsLanguage(engine: TextToSpeech, lang: AppLanguage): Boolean {
        val exact = Locale.forLanguageTag(lang.localeTag)
        var status = engine.setLanguage(exact)
        if (status == TextToSpeech.LANG_MISSING_DATA || status == TextToSpeech.LANG_NOT_SUPPORTED) {
            val base = Locale.forLanguageTag(lang.code.lowercase(Locale.ROOT))
            status = engine.setLanguage(base)
        }
        engine.setSpeechRate(0.95f)
        engine.setPitch(1.0f)
        return status != TextToSpeech.LANG_MISSING_DATA && status != TextToSpeech.LANG_NOT_SUPPORTED
    }

    fun speak(context: Context, text: String, speakLang: AppLanguage = _language.value) {
        val clean = cleanReadableHealthText(text)
            .replace("•", ". ")
            .replace("#", "")
            .take(2800)
        if (clean.isBlank()) return
        if (tts == null) {
            tts = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    ttsReady = true
                    tts?.let { engine ->
                        attachTtsListener(engine)
                        val langSupported = applyTtsLanguage(engine, speakLang)
                        if (!langSupported) {
                            _toastMessage.value = AiGuideStrings.ttsUnavailable.get(speakLang)
                        }
                        val res = engine.speak(clean, TextToSpeech.QUEUE_FLUSH, null, "swadeh_tts")
                        _isSpeaking.value = res == TextToSpeech.SUCCESS
                    }
                } else {
                    _isSpeaking.value = false
                    _toastMessage.value = AiGuideStrings.ttsUnavailable.get(speakLang)
                }
            }
        } else if (ttsReady) {
            tts?.let { engine ->
                val langSupported = applyTtsLanguage(engine, speakLang)
                if (!langSupported) {
                    _toastMessage.value = AiGuideStrings.ttsUnavailable.get(speakLang)
                }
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
        onLanguagePersisted(lang)
        _chatStatusMessage.value = AiGuideStrings.loadingStatus.get(lang)
        viewModelScope.launch {
            val res = repository.updateProfile(mapOf("language" to lang.code))
            if (res.isFailure) {
                _toastMessage.value = when (lang) {
                    AppLanguage.EN -> "Language saved on this device."
                    AppLanguage.HI -> "भाषा इस फ़ोन पर सहेजी गई है।"
                    AppLanguage.MR -> "भाषा या फोनवर जतन केली आहे."
                }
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
        val currentLang = _language.value
        val safety = SafetyEngine.assess(
            text = "$category $description $discomfortType $observations",
            severity = severity,
            category = category,
            lang = currentLang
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
                when (currentLang) {
                    AppLanguage.EN -> "Symptom logged securely."
                    AppLanguage.HI -> "लक्षण सुरक्षित रूप से दर्ज हो गया।"
                    AppLanguage.MR -> "लक्षण सुरक्षितपणे नोंदवले गेले."
                }
            } else {
                when (currentLang) {
                    AppLanguage.EN -> "Could not save symptom record."
                    AppLanguage.HI -> "लक्षण सहेजा नहीं जा सका।"
                    AppLanguage.MR -> "लक्षण जतन करता आले नाही."
                }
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
                    organName = organ.name.get(currentLang),
                    category = category,
                    description = description,
                    discomfortType = discomfortType,
                    startedDate = startedDate.ifBlank { todayKey },
                    durationText = durationText,
                    frequency = frequency,
                    severity = severity,
                    triggers = triggers,
                    observations = observations,
                    lang = currentLang,
                    mode = _learningMode.value,
                    onChunk = { _symptomAiState.value = AiResponseState.Streaming(cleanReadableHealthText(it)) }
                )
                val clean = cleanReadableHealthText(fullText)
                if (clean.isNotBlank()) {
                    _symptomAiState.value = AiResponseState.Success(clean)
                } else {
                    _symptomAiState.value = AiResponseState.Error(AiGuideStrings.symSummaryError.get(currentLang))
                }
            } catch (e: TimeoutCancellationException) {
                _symptomAiState.value = AiResponseState.Error(AiGuideStrings.symSummaryError.get(currentLang))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("SwaDehVM", "Symptom AI failed", e)
                _symptomAiState.value = AiResponseState.Error(AiGuideStrings.symSummaryError.get(currentLang))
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

    fun sendChatMessage(
        question: String,
        overrideDepth: ExplanationDepth? = null,
        overrideLang: AppLanguage? = null
    ) {
        val trimmed = question.trim()
        if (trimmed.isEmpty()) return

        val targetLang = overrideLang ?: _language.value
        val targetDepth = overrideDepth ?: _explanationDepth.value

        // Stage 1: Deterministic emergency & crisis safety screen BEFORE any AI call
        val safety = SafetyEngine.assess(trimmed, lang = targetLang)
        val userMsg = ChatMessage(
            id = UUID.randomUUID().toString(),
            isUser = true,
            text = trimmed,
            originalQuestion = trimmed,
            languageCode = targetLang.code,
            explanationDepth = targetDepth
        )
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
                safetyAssessment = safety,
                originalQuestion = trimmed,
                languageCode = targetLang.code,
                explanationDepth = targetDepth
            )
            _chatMessages.value = _chatMessages.value + emergencyMsg
            return
        }

        generateAndEmitReply(
            replyId = UUID.randomUUID().toString(),
            question = trimmed,
            safety = safety,
            targetLang = targetLang,
            targetDepth = targetDepth,
            replaceExisting = false
        )
    }

    /**
     * Re-generates an existing AI response in place when the user taps
     * "Explain More", "Explain Simply", or "Translate".
     */
    fun transformMessage(
        msg: ChatMessage,
        newDepth: ExplanationDepth,
        newLang: AppLanguage
    ) {
        val question = msg.originalQuestion.ifBlank {
            val idx = _chatMessages.value.indexOfFirst { it.id == msg.id }
            if (idx > 0) _chatMessages.value[idx - 1].text else ""
        }.trim()
        if (question.isBlank() || _chatLoading.value) return

        val safety = msg.safetyAssessment ?: SafetyEngine.assess(question, lang = newLang)
        generateAndEmitReply(
            replyId = msg.id,
            question = question,
            safety = safety,
            targetLang = newLang,
            targetDepth = newDepth,
            replaceExisting = true
        )
    }

    private fun generateAndEmitReply(
        replyId: String,
        question: String,
        safety: SafetyAssessment,
        targetLang: AppLanguage,
        targetDepth: ExplanationDepth,
        replaceExisting: Boolean
    ) {
        val contextSnapshot = HealthContextBuilder.build(
            config = _aiContextConfig.value,
            profile = profile.value,
            symptoms = symptoms.value,
            dailyLogs = dailyLogs.value,
            reports = reports.value,
            selectedOrganId = _selectedOrganId.value
        )

        val retrieved = MedicalKnowledgeBase.retrieve(
            query = question,
            selectedOrganId = if (_aiContextConfig.value.include3dOrganFocus) _selectedOrganId.value else null,
            symptomCategories = contextSnapshot.symptomCategories,
            labMarkers = contextSnapshot.labMarkers,
            maxResults = 5
        )
        val allowedSourceIds = retrieved.map { it.id.uppercase() }.toSet()

        _chatLoading.value = true
        _chatStatusMessage.value = AiGuideStrings.loadingStatus.get(targetLang)

        fun commitMessage(newMsg: ChatMessage) {
            _chatMessages.value = if (replaceExisting && _chatMessages.value.any { it.id == replyId }) {
                _chatMessages.value.map { if (it.id == replyId) newMsg else it }
            } else {
                _chatMessages.value + newMsg
            }
        }

        viewModelScope.launch {
            try {
                val genResult = aiService.generateStructuredEducationalResponse(
                    question = question,
                    retrievedKnowledge = retrieved,
                    authorizedContextBlock = contextSnapshot.promptBlock,
                    lang = targetLang,
                    mode = _learningMode.value,
                    depth = targetDepth,
                    onStatus = { _chatStatusMessage.value = AiGuideStrings.loadingStatus.get(targetLang) }
                )

                val validated = SafetyEngine.validateAndSanitizeResponse(
                    raw = genResult.response,
                    allowedSourceIds = allowedSourceIds,
                    lang = targetLang
                )
                val usedSources = validated.sanitized.citationIds
                    .mapNotNull { MedicalKnowledgeBase.findById(it) }
                    .ifEmpty { retrieved }

                commitMessage(
                    ChatMessage(
                        id = replyId,
                        isUser = false,
                        text = validated.sanitized.toPlainReadableText(targetLang),
                        emergencyFlag = false,
                        sources = usedSources.map { "${it.organization}: ${it.referenceLabel}" },
                        structured = validated.sanitized,
                        retrievedSources = usedSources,
                        safetyAssessment = safety,
                        contextUsedBadges = contextSnapshot.summaryBadges,
                        safetySanitized = validated.hadBlockedClaims,
                        modelUsed = genResult.modelUsed,
                        originalQuestion = question,
                        languageCode = targetLang.code,
                        explanationDepth = targetDepth
                    )
                )
            } catch (e: TimeoutCancellationException) {
                Log.e("SwaDehVM", "Structured chat timed out", e)
                commitMessage(
                    ChatMessage(
                        id = replyId,
                        isUser = false,
                        text = AiGuideStrings.fallbackErrorNote.get(targetLang),
                        retrievedSources = retrieved,
                        safetyAssessment = safety,
                        contextUsedBadges = contextSnapshot.summaryBadges,
                        isError = true,
                        originalQuestion = question,
                        languageCode = targetLang.code,
                        explanationDepth = targetDepth
                    )
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("SwaDehVM", "Structured chat failed", e)
                commitMessage(
                    ChatMessage(
                        id = replyId,
                        isUser = false,
                        text = AiGuideStrings.fallbackErrorNote.get(targetLang),
                        retrievedSources = retrieved,
                        safetyAssessment = safety,
                        contextUsedBadges = contextSnapshot.summaryBadges,
                        isError = true,
                        originalQuestion = question,
                        languageCode = targetLang.code,
                        explanationDepth = targetDepth
                    )
                )
            } finally {
                _chatLoading.value = false
            }
        }
    }

    // --- Medicine Identifier & QR/Barcode Scanner ---
    fun clearMedicineGuide() {
        _medicineState.value = MedicineGuideUiState.Idle
        _medicineScannedCode.value = ""
    }

    fun identifyMedicine(queryText: String, bitmap: Bitmap?) {
        val cleanQuery = queryText.trim()
        if (cleanQuery.isBlank() && bitmap == null) {
            _medicineState.value = MedicineGuideUiState.Error(MedicineStrings.emptyError.get(_language.value))
            return
        }
        viewModelScope.launch {
            _medicineState.value = MedicineGuideUiState.Loading(MedicineStrings.scanningStatus.get(_language.value))
            try {
                // Step 1: Deterministic offline QR / barcode scan on the attached image (if any)
                val decoded = if (bitmap != null) {
                    MedicineBarcodeHelper.decodeBarcodeOrQr(bitmap)
                } else null
                _medicineScannedCode.value = decoded.orEmpty()

                val statusText = when (_language.value) {
                    AppLanguage.EN -> if (!decoded.isNullOrBlank()) "QR/barcode found — explaining medicine…" else "Identifying medicine & gathering safety guide…"
                    AppLanguage.HI -> if (!decoded.isNullOrBlank()) "QR/बारकोड मिला — दवा की जानकारी तैयार हो रही है…" else "दवा पहचान और सुरक्षा जानकारी तैयार हो रही है…"
                    AppLanguage.MR -> if (!decoded.isNullOrBlank()) "QR/बारकोड सापडला — औषधाची माहिती तयार होत आहे…" else "औषध ओळख आणि सुरक्षितता माहिती तयार होत आहे…"
                }
                _medicineState.value = MedicineGuideUiState.Loading(statusText)

                // Step 2: Multimodal Gemini structured identification & explanation (no hardcoded mock data!)
                val (info, modelUsed) = aiService.identifyMedicineStructured(
                    queryText = cleanQuery,
                    scannedCode = decoded,
                    bitmap = bitmap,
                    lang = _language.value,
                    mode = _learningMode.value
                )
                _medicineState.value = MedicineGuideUiState.Success(info = info, modelUsed = modelUsed)
            } catch (e: TimeoutCancellationException) {
                Log.e("SwaDehVM", "Medicine identification timed out", e)
                _medicineState.value = MedicineGuideUiState.Error(
                    when (_language.value) {
                        AppLanguage.EN -> "Request timed out. Please try again with a clearer photo or typed name."
                        AppLanguage.HI -> "समय समाप्त हो गया। कृपया स्पष्ट फ़ोटो या नाम के साथ पुनः प्रयास करें।"
                        AppLanguage.MR -> "वेळ संपली. कृपया स्पष्ट फोटो किंवा नावासह पुन्हा प्रयत्न करा."
                    }
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("SwaDehVM", "Medicine identification failed", e)
                _medicineState.value = MedicineGuideUiState.Error(
                    e.localizedMessage ?: "Unable to analyze this medicine right now. Please try again."
                )
            }
        }
    }

    // --- Family Member Profiles ---
    fun selectFamilyMember(memberId: String) {
        _selectedFamilyMemberId.value = memberId
    }

    fun saveFamilyMember(
        id: String,
        name: String,
        relationship: String,
        ageGroup: String,
        dietPreference: String,
        notes: String,
        consentConfirmed: Boolean
    ) {
        if (name.isBlank()) {
            _toastMessage.value = "Please enter a name for the family member."
            return
        }
        if (!consentConfirmed) {
            _toastMessage.value = "Please confirm consent before saving this profile."
            return
        }
        viewModelScope.launch {
            val res = repository.saveFamilyMember(
                FamilyMember(
                    id = id,
                    name = name.trim(),
                    relationship = relationship,
                    ageGroup = ageGroup,
                    dietPreference = dietPreference,
                    notes = notes.trim(),
                    consentConfirmed = true
                )
            )
            _toastMessage.value = if (res.isSuccess) {
                if (id.isBlank()) "Family profile added." else "Family profile updated."
            } else {
                "Could not save family profile."
            }
        }
    }

    fun deleteFamilyMember(id: String) {
        viewModelScope.launch {
            val res = repository.deleteFamilyMember(id)
            if (res.isSuccess && _selectedFamilyMemberId.value == id) {
                _selectedFamilyMemberId.value = ""
            }
            _toastMessage.value = if (res.isSuccess) "Family profile removed." else "Could not remove family profile."
        }
    }

    // --- Affordable Food & Meal Analysis ---
    fun clearMealAnalysis() {
        _mealAnalysisState.value = MealAnalysisUiState.Idle
    }

    fun analyzeMeal(
        foodText: String,
        mealType: String,
        bitmap: Bitmap?
    ) {
        val cleanText = foodText.trim()
        if (cleanText.isBlank() && bitmap == null) {
            _mealAnalysisState.value = MealAnalysisUiState.Error(
                when (_language.value) {
                    AppLanguage.EN -> "Please type, speak, or attach a photo of your meal first."
                    AppLanguage.HI -> "कृपया पहले भोजन का नाम लिखें, बोलें या फ़ोटो जोड़ें।"
                    AppLanguage.MR -> "कृपया आधी जेवणाचे नाव लिहा, बोला किंवा फोटो जोडा."
                }
            )
            return
        }
        val activeMember = familyMembers.value.firstOrNull { it.id == _selectedFamilyMemberId.value }
        val ageGroup = activeMember?.ageGroup ?: profile.value?.ageGroup ?: "Adult (18-59)"
        val dietPref = activeMember?.dietPreference ?: "Vegetarian"

        viewModelScope.launch {
            _mealAnalysisState.value = MealAnalysisUiState.Loading(
                when (_language.value) {
                    AppLanguage.EN -> "Understanding your meal in simple words…"
                    AppLanguage.HI -> "आपके भोजन की सरल जानकारी तैयार हो रही है…"
                    AppLanguage.MR -> "तुमच्या जेवणाची सोपी माहिती तयार होत आहे…"
                }
            )
            try {
                val (info, modelUsed) = aiService.analyzeMealStructured(
                    foodText = cleanText,
                    mealType = mealType,
                    ageGroup = ageGroup,
                    dietPreference = dietPref,
                    bitmap = bitmap,
                    lang = _language.value,
                    mode = _learningMode.value
                )
                _mealAnalysisState.value = MealAnalysisUiState.Success(info = info, modelUsed = modelUsed)
            } catch (e: TimeoutCancellationException) {
                Log.e("SwaDehVM", "Meal analysis timed out", e)
                _mealAnalysisState.value = MealAnalysisUiState.Error(
                    when (_language.value) {
                        AppLanguage.EN -> "Request timed out. Please try again with a shorter note or clearer photo."
                        AppLanguage.HI -> "समय समाप्त हो गया। कृपया फिर से प्रयास करें।"
                        AppLanguage.MR -> "वेळ संपली. कृपया पुन्हा प्रयत्न करा."
                    }
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("SwaDehVM", "Meal analysis failed", e)
                _mealAnalysisState.value = MealAnalysisUiState.Error(
                    e.localizedMessage ?: "Unable to analyze meal right now."
                )
            }
        }
    }

    fun saveMealLog(
        mealType: String,
        foodText: String,
        sourceType: String,
        analysis: MealAnalysisInfo?
    ) {
        val activeMember = familyMembers.value.firstOrNull { it.id == _selectedFamilyMemberId.value }
        val memberId = activeMember?.id.orEmpty()
        val memberName = activeMember?.name ?: profile.value?.displayName?.ifBlank { "Self" } ?: "Self"
        val finalFoodText = foodText.trim().ifBlank { analysis?.foodSummary ?: "Home meal" }

        viewModelScope.launch {
            val res = repository.addMealLog(
                MealLog(
                    dateKey = todayKey,
                    mealType = mealType,
                    familyMemberId = memberId,
                    familyMemberName = memberName,
                    foodText = finalFoodText,
                    sourceType = sourceType,
                    estimatedProteinG = (analysis?.estimatedProteinG ?: 0).toLong(),
                    estimatedCarbsG = (analysis?.estimatedCarbsG ?: 0).toLong(),
                    estimatedFiberG = (analysis?.estimatedFiberG ?: 0).toLong(),
                    estimatedCalories = (analysis?.estimatedCalories ?: 0).toLong(),
                    nutrientsSummary = analysis?.nutrientsContained?.joinToString(", ").orEmpty(),
                    aiExplanation = analysis?.foodSummary.orEmpty(),
                    affordableSuggestions = analysis?.affordableVarietySuggestions?.joinToString(" • ").orEmpty()
                )
            )
            _toastMessage.value = if (res.isSuccess) {
                when (_language.value) {
                    AppLanguage.EN -> "Meal saved to your family log."
                    AppLanguage.HI -> "भोजन रिकॉर्ड सहेज लिया गया।"
                    AppLanguage.MR -> "जेवणाची नोंद जतन झाली."
                }
            } else {
                "Could not save meal log."
            }
        }
    }

    fun deleteMealLog(id: String) {
        viewModelScope.launch {
            val res = repository.deleteMealLog(id)
            _toastMessage.value = if (res.isSuccess) "Meal entry removed." else "Could not remove meal."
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
        visits = doctorVisits.value,
        familyMembers = familyMembers.value,
        mealLogs = mealLogs.value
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
