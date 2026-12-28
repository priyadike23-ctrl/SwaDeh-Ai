package com.example.core

import android.content.Context
import android.util.Log
import com.example.R
import com.example.data.DailyHealthLog
import com.example.data.DoctorVisit
import com.example.data.FamilyMember
import com.example.data.HealthProfile
import com.example.data.LearningProgress
import com.example.data.MealLog
import com.example.data.MedicalReport
import com.example.data.Reminder
import com.example.data.SymptomLog
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class SwaDehRepository(private val db: FirebaseFirestore) : SwaDehStore {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun todayDateKey(): String =
        java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date())

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in before accessing health data.")

    private fun userDoc(uid: String) = db.collection("users").document(uid)

    private fun <T> observeList(
        uid: String,
        path: String,
        query: Query,
        clazz: Class<T>
    ): Flow<List<T>> = flow {
        emitAll(
            query.snapshots()
                .map { snap -> snap.toObjects(clazz, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    // --- Profile ---
    override fun observeProfile(uid: String): Flow<HealthProfile?> = flow {
        val path = "users/$uid"
        emitAll(
            userDoc(uid).snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(HealthProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(firestoreError ?: error, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    override suspend fun ensureProfile(displayName: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            val snap = userDoc(uid).get().await()
            if (!snap.exists()) {
                val safeName = displayName.trim().ifBlank { "SwaDeh Member" }.take(80)
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "ageGroup" to "18-30",
                    "bloodGroup" to "",
                    "language" to "EN",
                    "learningMode" to "EVERYDAY",
                    "waterGoalMl" to 2500L,
                    "sleepGoalHours" to 7.5,
                    "activityGoalMin" to 40L,
                    "existingConditions" to "",
                    "allergies" to "",
                    "dpdpConsentAccepted" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                userDoc(uid).set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    override suspend fun updateProfile(updates: Map<String, Any>): Result<Unit> {
        var path = "users/unknown"
        return try {
            val uid = requireUserId()
            path = "users/$uid"
            val allowed = mutableMapOf<String, Any>("updatedAt" to FieldValue.serverTimestamp())
            val allowKeys = setOf(
                "displayName", "ageGroup", "bloodGroup", "language", "learningMode",
                "waterGoalMl", "sleepGoalHours", "activityGoalMin",
                "existingConditions", "allergies", "dpdpConsentAccepted"
            )
            updates.forEach { (k, v) ->
                if (k in allowKeys) allowed[k] = v
            }
            try {
                userDoc(uid).update(allowed).await()
            } catch (e: FirebaseFirestoreException) {
                if (e.code == FirebaseFirestoreException.Code.NOT_FOUND) {
                    val safeName = (allowed["displayName"] as? String)
                        ?: auth.currentUser?.displayName?.trim()?.ifBlank { "SwaDeh Member" }?.take(80)
                        ?: "SwaDeh Member"
                    val fullPayload = mutableMapOf<String, Any>(
                        "userId" to uid,
                        "displayName" to safeName,
                        "ageGroup" to (allowed["ageGroup"] ?: "18-30"),
                        "bloodGroup" to (allowed["bloodGroup"] ?: ""),
                        "language" to (allowed["language"] ?: "EN"),
                        "learningMode" to (allowed["learningMode"] ?: "EVERYDAY"),
                        "waterGoalMl" to (allowed["waterGoalMl"] ?: 2500L),
                        "sleepGoalHours" to (allowed["sleepGoalHours"] ?: 7.5),
                        "activityGoalMin" to (allowed["activityGoalMin"] ?: 40L),
                        "existingConditions" to (allowed["existingConditions"] ?: ""),
                        "allergies" to (allowed["allergies"] ?: ""),
                        "dpdpConsentAccepted" to (allowed["dpdpConsentAccepted"] ?: true),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    userDoc(uid).set(fullPayload).await()
                } else {
                    throw e
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Symptom Logs ---
    override fun observeSymptoms(uid: String): Flow<List<SymptomLog>> = observeList(
        uid = uid,
        path = "users/$uid/symptom_logs",
        query = userDoc(uid).collection("symptom_logs").orderBy("createdAt", Query.Direction.DESCENDING),
        clazz = SymptomLog::class.java
    )

    override suspend fun addSymptom(log: SymptomLog): Result<String> {
        var path = "users/unknown/symptom_logs"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("symptom_logs").document()
            path = ref.path
            val payload = mapOf(
                "bodyPartId" to log.bodyPartId.ifBlank { log.organId }.take(64),
                "organId" to log.organId.ifBlank { "brain" }.take(64),
                "category" to log.category.ifBlank { "Other symptoms" }.take(64),
                "description" to log.description.trim().ifBlank { "General observation" }.take(1500),
                "discomfortType" to log.discomfortType.trim().take(120),
                "startedDate" to log.startedDate.ifBlank { todayDateKey() }.take(40),
                "durationText" to log.durationText.trim().take(120),
                "frequency" to log.frequency.trim().take(120),
                "severity" to log.severity.coerceIn(1L, 10L),
                "triggers" to log.triggers.trim().take(500),
                "observations" to log.observations.trim().take(1000),
                "emergencyFlag" to log.emergencyFlag,
                "aiSummary" to log.aiSummary.take(6000),
                "sampleData" to log.sampleData,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            ref.set(payload).await()
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    override suspend fun deleteSymptom(id: String): Result<Unit> {
        var path = "users/unknown/symptom_logs/$id"
        return try {
            val uid = requireUserId()
            path = "users/$uid/symptom_logs/$id"
            userDoc(uid).collection("symptom_logs").document(id).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Daily Health Logs ---
    override fun observeDailyLogs(uid: String): Flow<List<DailyHealthLog>> = observeList(
        uid = uid,
        path = "users/$uid/daily_health_logs",
        query = userDoc(uid).collection("daily_health_logs").orderBy("dateKey", Query.Direction.DESCENDING),
        clazz = DailyHealthLog::class.java
    )

    override suspend fun upsertDailyLog(log: DailyHealthLog): Result<Unit> {
        var path = "users/unknown/daily_health_logs/${log.dateKey}"
        return try {
            val uid = requireUserId()
            val safeDate = log.dateKey.take(10)
            require(Regex("^[0-9]{4}-[0-9]{2}-[0-9]{2}$").matches(safeDate)) { "Invalid date key format" }
            val ref = userDoc(uid).collection("daily_health_logs").document(safeDate)
            path = ref.path
            val snap = ref.get().await()
            if (snap.exists()) {
                ref.update(
                    mapOf(
                        "dateKey" to safeDate,
                        "waterMl" to log.waterMl.coerceIn(0L, 15000L),
                        "sleepHours" to log.sleepHours.coerceIn(0.0, 24.0),
                        "activityMinutes" to log.activityMinutes.coerceIn(0L, 1440L),
                        "mealsNote" to log.mealsNote.trim().take(600),
                        "stressLevel" to log.stressLevel.coerceIn(1L, 5L),
                        "mood" to log.mood.ifBlank { "Balanced" }.take(40),
                        "energyLevel" to log.energyLevel.coerceIn(1L, 5L),
                        "notes" to log.notes.trim().take(1000),
                        "sampleData" to log.sampleData,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.set(
                    mapOf(
                        "dateKey" to safeDate,
                        "waterMl" to log.waterMl.coerceIn(0L, 15000L),
                        "sleepHours" to log.sleepHours.coerceIn(0.0, 24.0),
                        "activityMinutes" to log.activityMinutes.coerceIn(0L, 1440L),
                        "mealsNote" to log.mealsNote.trim().take(600),
                        "stressLevel" to log.stressLevel.coerceIn(1L, 5L),
                        "mood" to log.mood.ifBlank { "Balanced" }.take(40),
                        "energyLevel" to log.energyLevel.coerceIn(1L, 5L),
                        "notes" to log.notes.trim().take(1000),
                        "sampleData" to log.sampleData,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- Medical Reports ---
    override fun observeReports(uid: String): Flow<List<MedicalReport>> = observeList(
        uid = uid,
        path = "users/$uid/medical_reports",
        query = userDoc(uid).collection("medical_reports").orderBy("createdAt", Query.Direction.DESCENDING),
        clazz = MedicalReport::class.java
    )

    override suspend fun addMedicalReport(report: MedicalReport): Result<Unit> {
        var path = "users/unknown/medical_reports"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("medical_reports").document()
            path = ref.path
            ref.set(
                mapOf(
                    "title" to report.title.trim().ifBlank { "Medical Report" }.take(140),
                    "reportDate" to report.reportDate.ifBlank { todayDateKey() }.take(40),
                    "labName" to report.labName.trim().take(140),
                    "sourceType" to report.sourceType.ifBlank { "MANUAL" }.take(40),
                    "testsText" to report.testsText.trim().ifBlank { "No text extracted" }.take(8000),
                    "mappedOrganId" to report.mappedOrganId.take(64),
                    "aiExplanation" to report.aiExplanation.take(6000),
                    "userVerified" to report.userVerified,
                    "sampleData" to report.sampleData,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    override suspend fun deleteReport(id: String): Result<Unit> {
        var path = "users/unknown/medical_reports/$id"
        return try {
            val uid = requireUserId()
            path = "users/$uid/medical_reports/$id"
            userDoc(uid).collection("medical_reports").document(id).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Learning Progress ---
    override fun observeLearningProgress(uid: String): Flow<List<LearningProgress>> = observeList(
        uid = uid,
        path = "users/$uid/learning_progress",
        query = userDoc(uid).collection("learning_progress"),
        clazz = LearningProgress::class.java
    )

    override suspend fun saveLearningProgress(progress: LearningProgress): Result<Unit> {
        var path = "users/unknown/learning_progress/${progress.organId}"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("learning_progress").document(progress.organId)
            path = ref.path
            val snap = ref.get().await()
            if (snap.exists()) {
                ref.update(
                    mapOf(
                        "organId" to progress.organId.take(64),
                        "completedSections" to progress.completedSections.coerceIn(0L, 50L),
                        "totalSections" to progress.totalSections.coerceIn(1L, 50L),
                        "quizScore" to progress.quizScore.coerceIn(0L, 50L),
                        "quizTotal" to progress.quizTotal.coerceIn(0L, 50L),
                        "lessonCompleted" to progress.lessonCompleted,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.set(
                    mapOf(
                        "organId" to progress.organId.take(64),
                        "completedSections" to progress.completedSections.coerceIn(0L, 50L),
                        "totalSections" to progress.totalSections.coerceIn(1L, 50L),
                        "quizScore" to progress.quizScore.coerceIn(0L, 50L),
                        "quizTotal" to progress.quizTotal.coerceIn(0L, 50L),
                        "lessonCompleted" to progress.lessonCompleted,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- Reminders ---
    override fun observeReminders(uid: String): Flow<List<Reminder>> = observeList(
        uid = uid,
        path = "users/$uid/reminders",
        query = userDoc(uid).collection("reminders").orderBy("createdAt", Query.Direction.DESCENDING),
        clazz = Reminder::class.java
    )

    override suspend fun addReminder(reminder: Reminder): Result<Unit> {
        var path = "users/unknown/reminders"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("reminders").document()
            path = ref.path
            ref.set(
                mapOf(
                    "title" to reminder.title.trim().take(120),
                    "category" to reminder.category.take(40),
                    "timeLabel" to reminder.timeLabel.take(32),
                    "frequency" to reminder.frequency.take(40),
                    "enabled" to reminder.enabled,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    override suspend fun toggleReminder(id: String, enabled: Boolean): Result<Unit> {
        var path = "users/unknown/reminders/$id"
        return try {
            val uid = requireUserId()
            path = "users/$uid/reminders/$id"
            userDoc(uid).collection("reminders").document(id).update(
                mapOf("enabled" to enabled, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    override suspend fun deleteReminder(id: String): Result<Unit> {
        var path = "users/unknown/reminders/$id"
        return try {
            val uid = requireUserId()
            path = "users/$uid/reminders/$id"
            userDoc(uid).collection("reminders").document(id).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Doctor Visit Reports ---
    override fun observeDoctorVisits(uid: String): Flow<List<DoctorVisit>> = observeList(
        uid = uid,
        path = "users/$uid/doctor_visits",
        query = userDoc(uid).collection("doctor_visits").orderBy("createdAt", Query.Direction.DESCENDING),
        clazz = DoctorVisit::class.java
    )

    override suspend fun saveDoctorVisit(visit: DoctorVisit): Result<Unit> {
        var path = "users/unknown/doctor_visits"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("doctor_visits").document()
            path = ref.path
            ref.set(
                mapOf(
                    "title" to visit.title.trim().ifBlank { "Consultation Prep Report" }.take(140),
                    "periodLabel" to visit.periodLabel.take(80),
                    "chiefConcern" to visit.chiefConcern.trim().ifBlank { "General wellness review" }.take(600),
                    "questionsText" to visit.questionsText.trim().take(3000),
                    "notesSummary" to visit.notesSummary.trim().take(5000),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // --- Family Member Profiles (consent-gated) ---
    override fun observeFamilyMembers(uid: String): Flow<List<FamilyMember>> = observeList(
        uid = uid,
        path = "users/$uid/family_members",
        query = userDoc(uid).collection("family_members").orderBy("createdAt", Query.Direction.DESCENDING),
        clazz = FamilyMember::class.java
    )

    override suspend fun saveFamilyMember(member: FamilyMember): Result<Unit> {
        var path = "users/unknown/family_members"
        return try {
            val uid = requireUserId()
            require(member.consentConfirmed) { "Consent confirmation is required before saving a family profile." }
            val safeName = member.name.trim().ifBlank { "Family Member" }.take(80)
            if (member.id.isNotBlank()) {
                val ref = userDoc(uid).collection("family_members").document(member.id)
                path = ref.path
                ref.update(
                    mapOf(
                        "name" to safeName,
                        "relationship" to member.relationship.ifBlank { "Other" }.take(40),
                        "ageGroup" to member.ageGroup.ifBlank { "Adult (18-59)" }.take(40),
                        "dietPreference" to member.dietPreference.ifBlank { "Vegetarian" }.take(40),
                        "notes" to member.notes.trim().take(600),
                        "consentConfirmed" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val ref = userDoc(uid).collection("family_members").document()
                path = ref.path
                ref.set(
                    mapOf(
                        "name" to safeName,
                        "relationship" to member.relationship.ifBlank { "Other" }.take(40),
                        "ageGroup" to member.ageGroup.ifBlank { "Adult (18-59)" }.take(40),
                        "dietPreference" to member.dietPreference.ifBlank { "Vegetarian" }.take(40),
                        "notes" to member.notes.trim().take(600),
                        "consentConfirmed" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    override suspend fun deleteFamilyMember(id: String): Result<Unit> {
        var path = "users/unknown/family_members/$id"
        return try {
            val uid = requireUserId()
            path = "users/$uid/family_members/$id"
            userDoc(uid).collection("family_members").document(id).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Daily Meal Logs ---
    override fun observeMealLogs(uid: String): Flow<List<MealLog>> = observeList(
        uid = uid,
        path = "users/$uid/meal_logs",
        query = userDoc(uid).collection("meal_logs").orderBy("createdAt", Query.Direction.DESCENDING),
        clazz = MealLog::class.java
    )

    override suspend fun addMealLog(meal: MealLog): Result<Unit> {
        var path = "users/unknown/meal_logs"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("meal_logs").document()
            path = ref.path
            val safeDate = meal.dateKey.ifBlank { todayDateKey() }.take(10)
            val safeSource = when (meal.sourceType.uppercase()) {
                "VOICE" -> "VOICE"
                "PHOTO" -> "PHOTO"
                else -> "TEXT"
            }
            ref.set(
                mapOf(
                    "dateKey" to safeDate,
                    "mealType" to meal.mealType.ifBlank { "Lunch" }.take(32),
                    "familyMemberId" to meal.familyMemberId.take(128),
                    "familyMemberName" to meal.familyMemberName.ifBlank { "Self" }.take(80),
                    "foodText" to meal.foodText.trim().ifBlank { "Home meal" }.take(1000),
                    "sourceType" to safeSource,
                    "estimatedProteinG" to meal.estimatedProteinG.coerceIn(0L, 500L),
                    "estimatedCarbsG" to meal.estimatedCarbsG.coerceIn(0L, 1500L),
                    "estimatedFiberG" to meal.estimatedFiberG.coerceIn(0L, 300L),
                    "estimatedCalories" to meal.estimatedCalories.coerceIn(0L, 8000L),
                    "nutrientsSummary" to meal.nutrientsSummary.take(1000),
                    "aiExplanation" to meal.aiExplanation.take(4000),
                    "affordableSuggestions" to meal.affordableSuggestions.take(2000),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    override suspend fun deleteMealLog(id: String): Result<Unit> {
        var path = "users/unknown/meal_logs/$id"
        return try {
            val uid = requireUserId()
            path = "users/$uid/meal_logs/$id"
            userDoc(uid).collection("meal_logs").document(id).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Explicitly Labeled Synthetic Demonstration Data Loader ---
    override suspend fun loadDemonstrationData(): Result<Unit> {
        return try {
            requireUserId()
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
                    aiSummary = "Educational note (DEMO): Tension-type sensations can overlap with eye strain, shorter sleep, or dehydration. Track patterns and discuss recurring headaches with a doctor."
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
                    aiSummary = "Educational note (DEMO): Irregular or short sleep can coincide with morning headaches. Consult a clinician if frequency rises."
                )
            )
            upsertDailyLog(
                DailyHealthLog(
                    dateKey = "2026-12-27", waterMl = 1800L, sleepHours = 7.0,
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
                    testsText = "Hemoglobin: 13.6 g/dL (Ref: 13.0–17.0)\nHbA1c: 5.5 % (Ref: < 5.7)\nCreatinine: 0.9 mg/dL (Ref: 0.7–1.3)\nTSH: 2.3 uIU/mL (Ref: 0.4–4.0)\nALT (SGPT): 24 U/L (Ref: 7–56)",
                    mappedOrganId = "heart",
                    aiExplanation = "DEMONSTRATION DATA: All sample markers fall within the listed example reference ranges. Always confirm lab interpretation with your treating clinician.",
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
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("SwaDehRepo", "Demo seed failed", e)
            Result.failure(e)
        }
    }

    // --- DPDP Data Export (JSON) & Account Deletion ---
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
        return try {
            val uid = requireUserId()
            val collections = listOf(
                "symptom_logs", "daily_health_logs", "medical_reports",
                "learning_progress", "reminders", "doctor_visits",
                "family_members", "meal_logs"
            )
            for (col in collections) {
                val snap = userDoc(uid).collection(col).get().await()
                for (doc in snap.documents) {
                    doc.reference.delete().await()
                }
            }
            userDoc(uid).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "users/${auth.currentUser?.uid ?: "unknown"}")
            Result.failure(e)
        }
    }
}
