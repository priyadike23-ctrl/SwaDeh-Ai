package com.example.core

import com.example.data.DailyHealthLog
import com.example.data.DoctorVisit
import com.example.data.FamilyMember
import com.example.data.HealthProfile
import com.example.data.LearningProgress
import com.example.data.MealLog
import com.example.data.MedicalReport
import com.example.data.Reminder
import com.example.data.SymptomLog
import com.google.firebase.Timestamp
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

/**
 * Shared contract implemented by both the authenticated Firestore repository
 * and the strictly local in-memory preview store (used when exploring the app
 * without connecting a cloud account).
 */
interface SwaDehStore {
    fun observeProfile(uid: String): Flow<HealthProfile?>
    suspend fun ensureProfile(displayName: String): Result<Unit>
    suspend fun updateProfile(updates: Map<String, Any>): Result<Unit>

    fun observeSymptoms(uid: String): Flow<List<SymptomLog>>
    suspend fun addSymptom(log: SymptomLog): Result<String>
    suspend fun deleteSymptom(id: String): Result<Unit>

    fun observeDailyLogs(uid: String): Flow<List<DailyHealthLog>>
    suspend fun upsertDailyLog(log: DailyHealthLog): Result<Unit>

    fun observeReports(uid: String): Flow<List<MedicalReport>>
    suspend fun addMedicalReport(report: MedicalReport): Result<Unit>
    suspend fun deleteReport(id: String): Result<Unit>

    fun observeLearningProgress(uid: String): Flow<List<LearningProgress>>
    suspend fun saveLearningProgress(progress: LearningProgress): Result<Unit>

    fun observeReminders(uid: String): Flow<List<Reminder>>
    suspend fun addReminder(reminder: Reminder): Result<Unit>
    suspend fun toggleReminder(id: String, enabled: Boolean): Result<Unit>
    suspend fun deleteReminder(id: String): Result<Unit>

    fun observeDoctorVisits(uid: String): Flow<List<DoctorVisit>>
    suspend fun saveDoctorVisit(visit: DoctorVisit): Result<Unit>

    fun observeFamilyMembers(uid: String): Flow<List<FamilyMember>>
    suspend fun saveFamilyMember(member: FamilyMember): Result<Unit>
    suspend fun deleteFamilyMember(id: String): Result<Unit>

    fun observeMealLogs(uid: String): Flow<List<MealLog>>
    suspend fun addMealLog(meal: MealLog): Result<Unit>
    suspend fun deleteMealLog(id: String): Result<Unit>

    suspend fun loadDemonstrationData(): Result<Unit>

    suspend fun exportUserDataJson(
        profile: HealthProfile?,
        symptoms: List<SymptomLog>,
        dailyLogs: List<DailyHealthLog>,
        reports: List<MedicalReport>,
        visits: List<DoctorVisit>,
        familyMembers: List<FamilyMember> = emptyList(),
        mealLogs: List<MealLog> = emptyList()
    ): String

    suspend fun deleteAllUserData(): Result<Unit>
}

internal fun buildSwaDehExportJson(
    profile: HealthProfile?,
    symptoms: List<SymptomLog>,
    dailyLogs: List<DailyHealthLog>,
    reports: List<MedicalReport>,
    visits: List<DoctorVisit>,
    familyMembers: List<FamilyMember> = emptyList(),
    mealLogs: List<MealLog> = emptyList()
): String {
    val root = JSONObject().apply {
        put("app", "SwaDeh AI")
        put("notice", "Personal health-awareness export (DPDP compliant user copy)")
        put("profile", JSONObject().apply {
            put("displayName", profile?.displayName ?: "")
            put("ageGroup", profile?.ageGroup ?: "")
            put("bloodGroup", profile?.bloodGroup ?: "")
            put("language", profile?.language ?: "EN")
            put("learningMode", profile?.learningMode ?: "EVERYDAY")
            put("waterGoalMl", profile?.waterGoalMl ?: 2500L)
            put("sleepGoalHours", profile?.sleepGoalHours ?: 7.5)
            put("activityGoalMin", profile?.activityGoalMin ?: 40L)
            put("existingConditions", profile?.existingConditions ?: "")
            put("allergies", profile?.allergies ?: "")
            put("dpdpConsentAccepted", profile?.dpdpConsentAccepted ?: false)
        })
        put("symptomLogs", JSONArray(symptoms.map { s ->
            JSONObject().apply {
                put("organId", s.organId)
                put("category", s.category)
                put("description", s.description)
                put("discomfortType", s.discomfortType)
                put("startedDate", s.startedDate)
                put("durationText", s.durationText)
                put("frequency", s.frequency)
                put("severity", s.severity)
                put("triggers", s.triggers)
                put("observations", s.observations)
                put("emergencyFlag", s.emergencyFlag)
                put("sampleData", s.sampleData)
            }
        }))
        put("dailyLogs", JSONArray(dailyLogs.map { d ->
            JSONObject().apply {
                put("dateKey", d.dateKey)
                put("waterMl", d.waterMl)
                put("sleepHours", d.sleepHours)
                put("activityMinutes", d.activityMinutes)
                put("mealsNote", d.mealsNote)
                put("stressLevel", d.stressLevel)
                put("mood", d.mood)
                put("energyLevel", d.energyLevel)
                put("notes", d.notes)
                put("sampleData", d.sampleData)
            }
        }))
        put("medicalReports", JSONArray(reports.map { r ->
            JSONObject().apply {
                put("title", r.title)
                put("reportDate", r.reportDate)
                put("labName", r.labName)
                put("sourceType", r.sourceType)
                put("testsText", r.testsText)
                put("userVerified", r.userVerified)
                put("sampleData", r.sampleData)
            }
        }))
        put("doctorVisits", JSONArray(visits.map { v ->
            JSONObject().apply {
                put("title", v.title)
                put("periodLabel", v.periodLabel)
                put("chiefConcern", v.chiefConcern)
                put("questionsText", v.questionsText)
                put("notesSummary", v.notesSummary)
            }
        }))
        put("familyMembers", JSONArray(familyMembers.map { m ->
            JSONObject().apply {
                put("name", m.name)
                put("relationship", m.relationship)
                put("ageGroup", m.ageGroup)
                put("dietPreference", m.dietPreference)
                put("notes", m.notes)
                put("consentConfirmed", m.consentConfirmed)
            }
        }))
        put("mealLogs", JSONArray(mealLogs.map { meal ->
            JSONObject().apply {
                put("dateKey", meal.dateKey)
                put("mealType", meal.mealType)
                put("familyMemberName", meal.familyMemberName)
                put("foodText", meal.foodText)
                put("sourceType", meal.sourceType)
                put("estimatedCalories", meal.estimatedCalories)
                put("estimatedProteinG", meal.estimatedProteinG)
                put("estimatedCarbsG", meal.estimatedCarbsG)
                put("estimatedFiberG", meal.estimatedFiberG)
                put("nutrientsSummary", meal.nutrientsSummary)
            }
        }))
    }
    return root.toString(2)
}

/**
 * Purely in-memory session store for direct local preview mode.
 * Never calls Firestore, never creates anonymous accounts, and keeps data
 * strictly inside the current app session until the user signs in.
 */
class LocalPreviewRepository(
    private val previewUid: String = "local_preview",
    initialName: String = "Guest Explorer"
) : SwaDehStore {

    private fun todayKey(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private val _profile = MutableStateFlow<HealthProfile?>(
        HealthProfile(
            id = previewUid,
            userId = previewUid,
            displayName = initialName,
            ageGroup = "18-30",
            language = "EN",
            learningMode = "EVERYDAY",
            waterGoalMl = 2500L,
            sleepGoalHours = 7.5,
            activityGoalMin = 40L,
            dpdpConsentAccepted = true,
            createdAt = Timestamp.now(),
            updatedAt = Timestamp.now()
        )
    )
    private val _symptoms = MutableStateFlow<List<SymptomLog>>(emptyList())
    private val _dailyLogs = MutableStateFlow<List<DailyHealthLog>>(emptyList())
    private val _reports = MutableStateFlow<List<MedicalReport>>(emptyList())
    private val _learning = MutableStateFlow<List<LearningProgress>>(emptyList())
    private val _reminders = MutableStateFlow<List<Reminder>>(emptyList())
    private val _visits = MutableStateFlow<List<DoctorVisit>>(emptyList())
    private val _familyMembers = MutableStateFlow<List<FamilyMember>>(emptyList())
    private val _mealLogs = MutableStateFlow<List<MealLog>>(emptyList())

    override fun observeProfile(uid: String): Flow<HealthProfile?> = _profile.asStateFlow()

    override suspend fun ensureProfile(displayName: String): Result<Unit> {
        if (_profile.value == null) {
            _profile.value = HealthProfile(
                id = previewUid,
                userId = previewUid,
                displayName = displayName.ifBlank { "Guest Explorer" },
                dpdpConsentAccepted = true,
                createdAt = Timestamp.now(),
                updatedAt = Timestamp.now()
            )
        }
        return Result.success(Unit)
    }

    override suspend fun updateProfile(updates: Map<String, Any>): Result<Unit> {
        val current = _profile.value ?: HealthProfile(id = previewUid, userId = previewUid)
        _profile.value = current.copy(
            displayName = (updates["displayName"] as? String) ?: current.displayName,
            ageGroup = (updates["ageGroup"] as? String) ?: current.ageGroup,
            bloodGroup = (updates["bloodGroup"] as? String) ?: current.bloodGroup,
            language = (updates["language"] as? String) ?: current.language,
            learningMode = (updates["learningMode"] as? String) ?: current.learningMode,
            waterGoalMl = (updates["waterGoalMl"] as? Long) ?: current.waterGoalMl,
            sleepGoalHours = (updates["sleepGoalHours"] as? Double) ?: current.sleepGoalHours,
            activityGoalMin = (updates["activityGoalMin"] as? Long) ?: current.activityGoalMin,
            existingConditions = (updates["existingConditions"] as? String) ?: current.existingConditions,
            allergies = (updates["allergies"] as? String) ?: current.allergies,
            dpdpConsentAccepted = (updates["dpdpConsentAccepted"] as? Boolean) ?: current.dpdpConsentAccepted,
            updatedAt = Timestamp.now()
        )
        return Result.success(Unit)
    }

    override fun observeSymptoms(uid: String): Flow<List<SymptomLog>> = _symptoms.asStateFlow()

    override suspend fun addSymptom(log: SymptomLog): Result<String> {
        val id = log.id.ifBlank { "local_sym_${UUID.randomUUID()}" }
        val saved = log.copy(
            id = id,
            bodyPartId = log.bodyPartId.ifBlank { log.organId },
            startedDate = log.startedDate.ifBlank { todayKey() },
            createdAt = Timestamp.now(),
            updatedAt = Timestamp.now()
        )
        _symptoms.value = listOf(saved) + _symptoms.value.filterNot { it.id == id }
        return Result.success(id)
    }

    override suspend fun deleteSymptom(id: String): Result<Unit> {
        _symptoms.value = _symptoms.value.filterNot { it.id == id }
        return Result.success(Unit)
    }

    override fun observeDailyLogs(uid: String): Flow<List<DailyHealthLog>> = _dailyLogs.asStateFlow()

    override suspend fun upsertDailyLog(log: DailyHealthLog): Result<Unit> {
        val key = log.dateKey.ifBlank { todayKey() }
        val saved = log.copy(
            id = key,
            dateKey = key,
            createdAt = Timestamp.now(),
            updatedAt = Timestamp.now()
        )
        _dailyLogs.value = (listOf(saved) + _dailyLogs.value.filterNot { it.dateKey == key })
            .sortedByDescending { it.dateKey }
        return Result.success(Unit)
    }

    override fun observeReports(uid: String): Flow<List<MedicalReport>> = _reports.asStateFlow()

    override suspend fun addMedicalReport(report: MedicalReport): Result<Unit> {
        val id = report.id.ifBlank { "local_rep_${UUID.randomUUID()}" }
        val saved = report.copy(
            id = id,
            reportDate = report.reportDate.ifBlank { todayKey() },
            createdAt = Timestamp.now(),
            updatedAt = Timestamp.now()
        )
        _reports.value = listOf(saved) + _reports.value.filterNot { it.id == id }
        return Result.success(Unit)
    }

    override suspend fun deleteReport(id: String): Result<Unit> {
        _reports.value = _reports.value.filterNot { it.id == id }
        return Result.success(Unit)
    }

    override fun observeLearningProgress(uid: String): Flow<List<LearningProgress>> = _learning.asStateFlow()

    override suspend fun saveLearningProgress(progress: LearningProgress): Result<Unit> {
        val saved = progress.copy(
            id = progress.organId,
            createdAt = Timestamp.now(),
            updatedAt = Timestamp.now()
        )
        _learning.value = listOf(saved) + _learning.value.filterNot { it.organId == progress.organId }
        return Result.success(Unit)
    }

    override fun observeReminders(uid: String): Flow<List<Reminder>> = _reminders.asStateFlow()

    override suspend fun addReminder(reminder: Reminder): Result<Unit> {
        val id = reminder.id.ifBlank { "local_rem_${UUID.randomUUID()}" }
        val saved = reminder.copy(
            id = id,
            createdAt = Timestamp.now(),
            updatedAt = Timestamp.now()
        )
        _reminders.value = listOf(saved) + _reminders.value.filterNot { it.id == id }
        return Result.success(Unit)
    }

    override suspend fun toggleReminder(id: String, enabled: Boolean): Result<Unit> {
        _reminders.value = _reminders.value.map {
            if (it.id == id) it.copy(enabled = enabled, updatedAt = Timestamp.now()) else it
        }
        return Result.success(Unit)
    }

    override suspend fun deleteReminder(id: String): Result<Unit> {
        _reminders.value = _reminders.value.filterNot { it.id == id }
        return Result.success(Unit)
    }

    override fun observeDoctorVisits(uid: String): Flow<List<DoctorVisit>> = _visits.asStateFlow()

    override suspend fun saveDoctorVisit(visit: DoctorVisit): Result<Unit> {
        val id = visit.id.ifBlank { "local_vis_${UUID.randomUUID()}" }
        val saved = visit.copy(
            id = id,
            createdAt = Timestamp.now(),
            updatedAt = Timestamp.now()
        )
        _visits.value = listOf(saved) + _visits.value.filterNot { it.id == id }
        return Result.success(Unit)
    }

    override fun observeFamilyMembers(uid: String): Flow<List<FamilyMember>> = _familyMembers.asStateFlow()

    override suspend fun saveFamilyMember(member: FamilyMember): Result<Unit> {
        val id = member.id.ifBlank { "local_fam_${UUID.randomUUID()}" }
        val saved = member.copy(
            id = id,
            name = member.name.trim().take(80),
            createdAt = Timestamp.now(),
            updatedAt = Timestamp.now()
        )
        _familyMembers.value = listOf(saved) + _familyMembers.value.filterNot { it.id == id }
        return Result.success(Unit)
    }

    override suspend fun deleteFamilyMember(id: String): Result<Unit> {
        _familyMembers.value = _familyMembers.value.filterNot { it.id == id }
        return Result.success(Unit)
    }

    override fun observeMealLogs(uid: String): Flow<List<MealLog>> = _mealLogs.asStateFlow()

    override suspend fun addMealLog(meal: MealLog): Result<Unit> {
        val id = meal.id.ifBlank { "local_meal_${UUID.randomUUID()}" }
        val saved = meal.copy(
            id = id,
            dateKey = meal.dateKey.ifBlank { todayKey() },
            createdAt = Timestamp.now(),
            updatedAt = Timestamp.now()
        )
        _mealLogs.value = listOf(saved) + _mealLogs.value.filterNot { it.id == id }
        return Result.success(Unit)
    }

    override suspend fun deleteMealLog(id: String): Result<Unit> {
        _mealLogs.value = _mealLogs.value.filterNot { it.id == id }
        return Result.success(Unit)
    }

    override suspend fun loadDemonstrationData(): Result<Unit> {
        addSymptom(
            SymptomLog(
                bodyPartId = "head",
                organId = "brain",
                category = "Headache",
                description = "Mild dull band across forehead late afternoon after extended laptop work.",
                discomfortType = "Dull / tight",
                startedDate = "2026-12-26",
                durationText = "2 hours",
                frequency = "Occasional",
                severity = 4L,
                triggers = "Screen time, missed water break",
                observations = "Improved after rest and hydration.",
                sampleData = true,
                aiSummary = "Educational note (DEMO): Tension-type sensations can overlap with eye strain, shorter sleep, or dehydration."
            )
        )
        addSymptom(
            SymptomLog(
                bodyPartId = "head",
                organId = "brain",
                category = "Headache",
                description = "Light morning headache after sleeping under 6 hours.",
                discomfortType = "Mild throbbing",
                startedDate = "2026-12-24",
                durationText = "90 mins",
                frequency = "Occasional",
                severity = 3L,
                triggers = "Short sleep",
                sampleData = true,
                aiSummary = "Educational note (DEMO): Irregular or short sleep can coincide with morning headaches."
            )
        )
        upsertDailyLog(
            DailyHealthLog(
                dateKey = todayKey(), waterMl = 1800L, sleepHours = 7.0,
                activityMinutes = 32L, mealsNote = "Home-cooked dal, roti, vegetables",
                stressLevel = 2L, mood = "Calm", energyLevel = 4L, sampleData = true
            )
        )
        upsertDailyLog(
            DailyHealthLog(
                dateKey = "2026-12-26", waterMl = 1400L, sleepHours = 5.5,
                activityMinutes = 20L, mealsNote = "Skipped afternoon snack, late dinner",
                stressLevel = 4L, mood = "Tired", energyLevel = 2L, sampleData = true
            )
        )
        upsertDailyLog(
            DailyHealthLog(
                dateKey = "2026-12-25", waterMl = 2400L, sleepHours = 8.0,
                activityMinutes = 45L, mealsNote = "Balanced breakfast and evening walk",
                stressLevel = 1L, mood = "Energetic", energyLevel = 5L, sampleData = true
            )
        )
        upsertDailyLog(
            DailyHealthLog(
                dateKey = "2026-12-24", waterMl = 1500L, sleepHours = 5.8,
                activityMinutes = 25L, mealsNote = "High caffeine morning",
                stressLevel = 4L, mood = "Busy", energyLevel = 3L, sampleData = true
            )
        )
        addMedicalReport(
            MedicalReport(
                title = "Annual Wellness Blood Panel (DEMO)",
                reportDate = "2026-12-18",
                labName = "Sample Diagnostic Lab",
                sourceType = "DEMO_SAMPLE",
                testsText = "Hemoglobin: 13.6 g/dL (Ref: 13.0–17.0)\nHbA1c: 5.5 % (Ref: < 5.7)\nCreatinine: 0.9 mg/dL (Ref: 0.7–1.3)\nTSH: 2.3 uIU/mL (Ref: 0.4–4.0)",
                mappedOrganId = "heart",
                aiExplanation = "DEMONSTRATION DATA: All sample markers fall within the listed example reference ranges.",
                userVerified = true,
                sampleData = true
            )
        )
        addReminder(
            Reminder(
                title = "Afternoon Water Break",
                category = "Hydration",
                timeLabel = "03:30 PM",
                frequency = "Daily",
                enabled = true
            )
        )
        return Result.success(Unit)
    }

    override suspend fun exportUserDataJson(
        profile: HealthProfile?,
        symptoms: List<SymptomLog>,
        dailyLogs: List<DailyHealthLog>,
        reports: List<MedicalReport>,
        visits: List<DoctorVisit>,
        familyMembers: List<FamilyMember>,
        mealLogs: List<MealLog>
    ): String = buildSwaDehExportJson(profile, symptoms, dailyLogs, reports, visits, familyMembers, mealLogs)

    override suspend fun deleteAllUserData(): Result<Unit> {
        _symptoms.value = emptyList()
        _dailyLogs.value = emptyList()
        _reports.value = emptyList()
        _learning.value = emptyList()
        _reminders.value = emptyList()
        _visits.value = emptyList()
        _familyMembers.value = emptyList()
        _mealLogs.value = emptyList()
        return Result.success(Unit)
    }
}
