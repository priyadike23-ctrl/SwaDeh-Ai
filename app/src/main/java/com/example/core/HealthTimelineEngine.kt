package com.example.core

import com.example.data.AnatomyCatalog
import com.example.data.DailyHealthLog
import com.example.data.DoctorVisit
import com.example.data.MedicalReport
import com.example.data.SymptomLog
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

enum class TimelineWindow(val days: Int, val label: String) {
    WEEKLY(7, "7 Days"),
    MONTHLY(30, "30 Days"),
    ALL(3650, "All")
}

enum class TimelineFilter(val label: String) {
    ALL("All"),
    SYMPTOMS("Symptoms"),
    HABITS("Daily Logs"),
    NOTES("Observations"),
    REPORTS("Reports"),
    VISITS("Visits")
}

enum class PatternKind(val label: String) {
    SYMPTOM_RECURRENCE("Repeated Symptom"),
    LIFESTYLE_OVERLAP("Habit Overlap"),
    TRIGGER_REPETITION("Repeated Trigger"),
    HABIT_BASELINE("Activity Baseline"),
    HIGH_SEVERITY("High-Intensity Record")
}

data class TimelinePatternObservation(
    val id: String,
    val kind: PatternKind,
    val title: String,
    val detail: String,
    val confidenceLabel: String,
    val correlationNote: String,
    val doctorQuestion: String,
    val linkedSymptomIds: List<String> = emptyList(),
    val linkedDailyDates: List<String> = emptyList(),
    val linkedReportIds: List<String> = emptyList(),
    val linkedVisitIds: List<String> = emptyList()
)

data class SymptomCategorySummary(
    val category: String,
    val count: Int,
    val avgSeverity: Float,
    val peakSeverity: Int,
    val distinctDates: List<String>,
    val linkedSymptomIds: List<String>,
    val organIds: List<String>
)

data class SymptomDayComparison(
    val symptomDayCount: Int,
    val symptomFreeDayCount: Int,
    val avgSleepSymptomDays: Float?,
    val avgSleepClearDays: Float?,
    val avgWaterSymptomDays: Int?,
    val avgWaterClearDays: Int?,
    val avgStressSymptomDays: Float?,
    val avgStressClearDays: Float?,
    val avgActivitySymptomDays: Int?,
    val avgActivityClearDays: Int?
)

data class MoodCount(
    val mood: String,
    val count: Int
)

data class TimelineDayGroup(
    val dateKey: String,
    val displayLabel: String,
    val dailyLog: DailyHealthLog?,
    val symptoms: List<SymptomLog>,
    val reports: List<MedicalReport>,
    val visits: List<DoctorVisit> = emptyList()
) {
    val hasSymptom: Boolean get() = symptoms.isNotEmpty()
    val hasEmergency: Boolean get() = symptoms.any { it.emergencyFlag }
    val maxSeverity: Int get() = symptoms.maxOfOrNull { it.severity.toInt() } ?: 0
    val hasReport: Boolean get() = reports.isNotEmpty()
    val hasDailyLog: Boolean get() = dailyLog != null
    val hasVisit: Boolean get() = visits.isNotEmpty()
    val hasObservationNote: Boolean
        get() = !dailyLog?.notes.isNullOrBlank() ||
            !dailyLog?.mealsNote.isNullOrBlank() ||
            symptoms.any { it.observations.isNotBlank() || it.triggers.isNotBlank() }

    fun matchesQuery(rawQuery: String): Boolean {
        val q = rawQuery.trim().lowercase()
        if (q.isEmpty()) return true
        if (dateKey.lowercase().contains(q) || displayLabel.lowercase().contains(q)) return true
        dailyLog?.let { d ->
            if (d.mood.lowercase().contains(q) ||
                d.notes.lowercase().contains(q) ||
                d.mealsNote.lowercase().contains(q)
            ) return true
        }
        if (symptoms.any { s ->
                val organ = AnatomyCatalog.findById(s.organId).name.en.lowercase()
                s.category.lowercase().contains(q) ||
                    s.description.lowercase().contains(q) ||
                    s.triggers.lowercase().contains(q) ||
                    s.observations.lowercase().contains(q) ||
                    s.discomfortType.lowercase().contains(q) ||
                    organ.contains(q)
            }
        ) return true
        if (reports.any { r ->
                r.title.lowercase().contains(q) ||
                    r.labName.lowercase().contains(q) ||
                    r.testsText.lowercase().contains(q)
            }
        ) return true
        if (visits.any { v ->
                v.title.lowercase().contains(q) ||
                    v.chiefConcern.lowercase().contains(q) ||
                    v.notesSummary.lowercase().contains(q) ||
                    v.questionsText.lowercase().contains(q)
            }
        ) return true
        return false
    }
}

data class ChartDayPoint(
    val dateKey: String,
    val shortLabel: String,
    val sleepHours: Float,
    val waterLiters: Float,
    val activityMinutes: Float,
    val stressLevel: Float,
    val hasDailyLog: Boolean,
    val symptomCount: Int,
    val maxSymptomSeverity: Int,
    val hasReport: Boolean,
    val hasVisit: Boolean = false
)

data class PeriodSummaryStats(
    val window: TimelineWindow,
    val totalDaysInWindow: Int,
    val daysWithDailyLog: Int,
    val symptomCount: Int,
    val highSeverityCount: Int,
    val reportCount: Int,
    val verifiedReportCount: Int,
    val visitCount: Int,
    val avgSleepHours: Float?,
    val avgWaterMl: Int?,
    val avgActivityMin: Int?,
    val avgStress: Float?,
    val sleepTrendDelta: Float?,
    val waterTrendDelta: Float?,
    val activityTrendDelta: Float?,
    val sufficiencyReadyForBaseline: Boolean,
    val sufficiencyReadyForPatterns: Boolean,
    val hasSampleData: Boolean
)

data class HealthTimelineBundle(
    val window: TimelineWindow,
    val dayGroups: List<TimelineDayGroup>,
    val chartPoints: List<ChartDayPoint>,
    val patterns: List<TimelinePatternObservation>,
    val categorySummaries: List<SymptomCategorySummary>,
    val moodCounts: List<MoodCount>,
    val symptomDayComparison: SymptomDayComparison?,
    val stats: PeriodSummaryStats,
    val readinessMessages: List<String>
)

/**
 * Deterministic, provenance-preserving personal health timeline & pattern engine.
 * Connects daily activities, symptom logs, historical notes/observations, medical reports,
 * and past doctor visits on one calendar axis.
 * Strictly refuses to invent patterns or averages when insufficient recorded entries exist.
 */
object HealthTimelineEngine {
    const val MIN_DAYS_FOR_WEEKLY_BASELINE = 4
    const val MIN_DAYS_FOR_MONTHLY_BASELINE = 10
    const val MIN_REPEATED_SYMPTOM_COUNT = 3
    const val MIN_PAIRED_FOR_LIFESTYLE_OVERLAP = 3
    const val MIN_OVERLAP_RATIO = 0.60
    const val MIN_DAYS_PER_TREND_HALF = 3
    const val MIN_DAYS_PER_COMPARISON_GROUP = 2

    private fun newKeyFmt() = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    private fun newAxisFmt() = SimpleDateFormat("d", Locale.US)
    private fun newDayLetterFmt() = SimpleDateFormat("EEEEE", Locale.US)

    private fun parseDate(dateKey: String): Calendar? = try {
        val parsed = newKeyFmt().parse(dateKey.trim()) ?: return null
        Calendar.getInstance().apply { time = parsed }
    } catch (_: Exception) {
        null
    }

    private fun visitDateKey(visit: DoctorVisit, fallbackKey: String): String {
        val ts = visit.createdAt ?: return fallbackKey
        return try {
            newKeyFmt().format(ts.toDate())
        } catch (_: Exception) {
            fallbackKey
        }
    }

    private fun formatDisplayDate(dateKey: String, todayKey: String): String {
        if (dateKey == todayKey) return "Today • $dateKey"
        val c = parseDate(dateKey) ?: return dateKey
        val todayCal = parseDate(todayKey)
        if (todayCal != null) {
            val yest = (todayCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -1) }
            if (newKeyFmt().format(yest.time) == dateKey) return "Yesterday • $dateKey"
        }
        return SimpleDateFormat("EEE, MMM d", Locale.US).format(c.time)
    }

    private fun offsetDateKey(baseKey: String, daysAgo: Int): String {
        val cal = parseDate(baseKey) ?: Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -daysAgo)
        return newKeyFmt().format(cal.time)
    }

    private fun previousDayKey(dateKey: String): String = offsetDateKey(dateKey, 1)

    fun build(
        todayKey: String,
        window: TimelineWindow,
        symptoms: List<SymptomLog>,
        dailyLogs: List<DailyHealthLog>,
        reports: List<MedicalReport>,
        doctorVisits: List<DoctorVisit> = emptyList()
    ): HealthTimelineBundle {
        val cutoffKey = if (window == TimelineWindow.ALL) {
            "0000-00-00"
        } else {
            offsetDateKey(todayKey, window.days - 1)
        }

        val wSymptoms = symptoms.filter { it.startedDate.isNotBlank() && it.startedDate >= cutoffKey }
        val wDaily = dailyLogs.filter { it.dateKey.isNotBlank() && it.dateKey >= cutoffKey }
        val wReports = reports.filter { it.reportDate.isNotBlank() && it.reportDate >= cutoffKey }
        val visitsWithDate = doctorVisits.map { it to visitDateKey(it, todayKey) }
        val wVisits = visitsWithDate.filter { (_, date) -> date >= cutoffKey }

        val dailyByDate = wDaily.associateBy { it.dateKey }
        val allDailyByDate = dailyLogs.associateBy { it.dateKey }
        val symptomsByDate = wSymptoms.groupBy { it.startedDate }
        val reportsByDate = wReports.groupBy { it.reportDate }
        val visitsByDate = wVisits.groupBy(keySelector = { it.second }, valueTransform = { it.first })
        val allVisitDates = visitsWithDate.map { it.second }.toSet()

        // Build unified chronological groups (newest first)
        val allDates = (dailyByDate.keys + symptomsByDate.keys + reportsByDate.keys + visitsByDate.keys)
            .sortedDescending()

        val dayGroups = allDates.map { key ->
            TimelineDayGroup(
                dateKey = key,
                displayLabel = formatDisplayDate(key, todayKey),
                dailyLog = dailyByDate[key],
                symptoms = symptomsByDate[key].orEmpty().sortedByDescending { it.severity },
                reports = reportsByDate[key].orEmpty(),
                visits = visitsByDate[key].orEmpty()
            )
        }

        // Build dense chart points for WEEKLY (7) or MONTHLY (30) visualizations
        val chartDays = when (window) {
            TimelineWindow.WEEKLY -> 7
            TimelineWindow.MONTHLY -> 30
            TimelineWindow.ALL -> 30
        }
        val keyFmt = newKeyFmt()
        val dayLetterFmt = newDayLetterFmt()
        val axisFmt = newAxisFmt()
        val baseCal = parseDate(todayKey) ?: Calendar.getInstance()

        val chartPoints = (chartDays - 1 downTo 0).map { daysAgo ->
            val c = (baseCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -daysAgo) }
            val key = keyFmt.format(c.time)
            val d = allDailyByDate[key]
            val daySyms = symptoms.filter { it.startedDate == key }
            val dayReps = reports.filter { it.reportDate == key }
            ChartDayPoint(
                dateKey = key,
                shortLabel = if (chartDays <= 7) dayLetterFmt.format(c.time) else axisFmt.format(c.time),
                sleepHours = (d?.sleepHours ?: 0.0).toFloat(),
                waterLiters = (d?.waterMl ?: 0L) / 1000f,
                activityMinutes = (d?.activityMinutes ?: 0L).toFloat(),
                stressLevel = (d?.stressLevel ?: 0L).toFloat(),
                hasDailyLog = d != null,
                symptomCount = daySyms.size,
                maxSymptomSeverity = daySyms.maxOfOrNull { it.severity.toInt() } ?: 0,
                hasReport = dayReps.isNotEmpty(),
                hasVisit = key in allVisitDates
            )
        }

        // Compute honest period statistics (never extrapolate from sparse data!)
        val minBaselineDays = when (window) {
            TimelineWindow.WEEKLY -> MIN_DAYS_FOR_WEEKLY_BASELINE
            TimelineWindow.MONTHLY -> MIN_DAYS_FOR_MONTHLY_BASELINE
            TimelineWindow.ALL -> MIN_DAYS_FOR_WEEKLY_BASELINE
        }
        val baselineReady = wDaily.size >= minBaselineDays

        val sleepVals = wDaily.map { it.sleepHours }.filter { it > 0.0 }
        val waterVals = wDaily.map { it.waterMl }.filter { it > 0L }
        val actVals = wDaily.map { it.activityMinutes }.filter { it > 0L }
        val stressVals = wDaily.map { it.stressLevel }.filter { it > 0L }

        val sleepTrend = computeTrendDelta(todayKey, window, dailyLogs) { if (it.sleepHours > 0.0) it.sleepHours.toFloat() else null }
        val waterTrend = computeTrendDelta(todayKey, window, dailyLogs) { if (it.waterMl > 0L) it.waterMl.toFloat() else null }
        val activityTrend = computeTrendDelta(todayKey, window, dailyLogs) { if (it.activityMinutes > 0L) it.activityMinutes.toFloat() else null }

        // Factual mood distribution
        val moodCounts = wDaily
            .map { it.mood.trim() }
            .filter { it.isNotEmpty() }
            .groupingBy { it }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .map { MoodCount(it.key, it.value) }

        // Factual Symptom Day vs Symptom-Free Day comparison (strictly gated)
        val symptomDatesSet = wSymptoms.map { it.startedDate }.toSet()
        val logsOnSymDays = wDaily.filter { it.dateKey in symptomDatesSet }
        val logsOnClearDays = wDaily.filter { it.dateKey !in symptomDatesSet }
        val comparison = if (logsOnSymDays.size >= MIN_DAYS_PER_COMPARISON_GROUP &&
            logsOnClearDays.size >= MIN_DAYS_PER_COMPARISON_GROUP
        ) {
            SymptomDayComparison(
                symptomDayCount = logsOnSymDays.size,
                symptomFreeDayCount = logsOnClearDays.size,
                avgSleepSymptomDays = logsOnSymDays.map { it.sleepHours }.filter { it > 0.0 }.takeIf { it.isNotEmpty() }?.average()?.toFloat(),
                avgSleepClearDays = logsOnClearDays.map { it.sleepHours }.filter { it > 0.0 }.takeIf { it.isNotEmpty() }?.average()?.toFloat(),
                avgWaterSymptomDays = logsOnSymDays.map { it.waterMl }.filter { it > 0L }.takeIf { it.isNotEmpty() }?.average()?.toInt(),
                avgWaterClearDays = logsOnClearDays.map { it.waterMl }.filter { it > 0L }.takeIf { it.isNotEmpty() }?.average()?.toInt(),
                avgStressSymptomDays = logsOnSymDays.map { it.stressLevel }.filter { it > 0L }.takeIf { it.isNotEmpty() }?.average()?.toFloat(),
                avgStressClearDays = logsOnClearDays.map { it.stressLevel }.filter { it > 0L }.takeIf { it.isNotEmpty() }?.average()?.toFloat(),
                avgActivitySymptomDays = logsOnSymDays.map { it.activityMinutes }.filter { it >= 0L }.takeIf { it.isNotEmpty() }?.average()?.toInt(),
                avgActivityClearDays = logsOnClearDays.map { it.activityMinutes }.filter { it >= 0L }.takeIf { it.isNotEmpty() }?.average()?.toInt()
            )
        } else null

        // Symptom category distribution summaries
        val groupedSymptoms = wSymptoms.groupBy { it.category }
        val categorySummaries = groupedSymptoms.map { (cat, entries) ->
            SymptomCategorySummary(
                category = cat,
                count = entries.size,
                avgSeverity = entries.map { it.severity }.average().toFloat(),
                peakSeverity = entries.maxOf { it.severity }.toInt(),
                distinctDates = entries.map { it.startedDate }.distinct().sorted(),
                linkedSymptomIds = entries.map { it.id },
                organIds = entries.map { it.organId }.distinct()
            )
        }.sortedWith(compareByDescending<SymptomCategorySummary> { it.count }.thenByDescending { it.peakSeverity })

        // Detect repeated patterns strictly when sufficient evidence exists
        val patterns = mutableListOf<TimelinePatternObservation>()
        val readinessMessages = mutableListOf<String>()

        if (!baselineReady) {
            val needed = (minBaselineDays - wDaily.size).coerceAtLeast(1)
            readinessMessages.add("Log $needed more daily check-in${if (needed == 1) "" else "s"} to unlock reliable ${window.label.lowercase()} averages.")
        }

        var hasRepeatedPattern = false

        groupedSymptoms.forEach { (category, entries) ->
            val distinctDates = entries.map { it.startedDate }.distinct().sorted()
            if (entries.size >= MIN_REPEATED_SYMPTOM_COUNT || (entries.size >= 2 && distinctDates.size >= 2 && entries.any { dailyByDate.containsKey(it.startedDate) })) {
                val maxSev = entries.maxOf { it.severity }
                val avgSev = entries.map { it.severity }.average()
                val organNames = entries.map { AnatomyCatalog.findById(it.organId).name.en }.distinct()

                if (entries.size >= MIN_REPEATED_SYMPTOM_COUNT) {
                    hasRepeatedPattern = true
                    patterns.add(
                        TimelinePatternObservation(
                            id = "rep_${category.lowercase().replace(" ", "_")}",
                            kind = PatternKind.SYMPTOM_RECURRENCE,
                            title = "$category logged ${entries.size} times",
                            detail = "Recorded across ${distinctDates.size} date${if (distinctDates.size == 1) "" else "s"} (near ${organNames.joinToString(", ")}). Average intensity: ${"%.1f".format(avgSev)}/10 (peak $maxSev/10).",
                            confidenceLabel = "Based on ${entries.size} logged entries",
                            correlationNote = "Factual recurrence in your records — share with a doctor for clinical evaluation.",
                            doctorQuestion = "I have recorded $category ${entries.size} times (${distinctDates.first()} to ${distinctDates.last()}). What could we check to understand why it keeps happening?",
                            linkedSymptomIds = entries.map { it.id },
                            linkedDailyDates = distinctDates
                        )
                    )
                }

                // Lifestyle overlap analysis (same day OR previous day daily log) — strict threshold!
                val pairedEntries = entries.mapNotNull { sym ->
                    val log = dailyByDate[sym.startedDate] ?: allDailyByDate[previousDayKey(sym.startedDate)]
                    if (log != null) sym to log else null
                }

                if (pairedEntries.size >= MIN_PAIRED_FOR_LIFESTYLE_OVERLAP) {
                    val shortSleep = pairedEntries.filter { (_, d) -> d.sleepHours in 0.1..6.4 }
                    val lowWater = pairedEntries.filter { (_, d) -> d.waterMl in 1L..1500L }
                    val highStress = pairedEntries.filter { (_, d) -> d.stressLevel >= 4L }
                    val lowActivity = pairedEntries.filter { (_, d) -> d.activityMinutes in 0L..14L }

                    fun checkOverlap(label: String, matches: List<Pair<SymptomLog, DailyHealthLog>>, suffix: String) {
                        val ratio = matches.size.toDouble() / pairedEntries.size
                        if (matches.size >= 2 && ratio >= MIN_OVERLAP_RATIO) {
                            hasRepeatedPattern = true
                            val pct = (ratio * 100).toInt()
                            patterns.add(
                                TimelinePatternObservation(
                                    id = "ov_${category}_${label}".lowercase().replace(Regex("[^a-z0-9]+"), "_"),
                                    kind = PatternKind.LIFESTYLE_OVERLAP,
                                    title = "$category often overlapped with $label",
                                    detail = "${matches.size} of ${pairedEntries.size} paired $category records ($pct%) coincided with $suffix (same day or prior day).",
                                    confidenceLabel = "${matches.size}/${pairedEntries.size} paired records",
                                    correlationNote = "Overlap does NOT prove causation. Many other factors can be involved.",
                                    doctorQuestion = "Could $label be contributing to my $category episodes, or should we look at other causes?",
                                    linkedSymptomIds = matches.map { it.first.id },
                                    linkedDailyDates = matches.map { it.second.dateKey }.distinct().sorted()
                                )
                            )
                        }
                    }

                    checkOverlap("shorter sleep", shortSleep, "sleep under 6.5 hrs")
                    checkOverlap("lower hydration", lowWater, "water intake under 1.5 L")
                    checkOverlap("elevated stress", highStress, "stress rated 4–5/5")
                    checkOverlap("low movement", lowActivity, "under 15 min of activity")
                }
            }
        }

        // Trigger repetition across distinct dates
        val triggerBuckets = mutableMapOf<String, MutableList<SymptomLog>>()
        wSymptoms.forEach { sym ->
            val tokens = sym.triggers
                .split(",", ";", "/")
                .map { it.trim().lowercase() }
                .filter { it.length >= 3 }
                .distinct()
            tokens.forEach { tok ->
                triggerBuckets.getOrPut(tok) { mutableListOf() }.add(sym)
            }
        }
        triggerBuckets.forEach { (trigger, entries) ->
            val distinctDates = entries.map { it.startedDate }.distinct().sorted()
            if (entries.size >= 2 && distinctDates.size >= 2) {
                hasRepeatedPattern = true
                patterns.add(
                    TimelinePatternObservation(
                        id = "trig_${trigger.replace(Regex("[^a-z0-9]+"), "_")}",
                        kind = PatternKind.TRIGGER_REPETITION,
                        title = "Noted trigger \"$trigger\" repeated (${entries.size}x)",
                        detail = "You mentioned \"$trigger\" as a possible trigger across ${distinctDates.size} separate dates.",
                        confidenceLabel = "Based on ${entries.size} self-reported notes",
                        correlationNote = "Self-noted trigger — helpful context to review with your clinician.",
                        doctorQuestion = "I noticed \"$trigger\" before several symptoms. Is it worth tracking or testing around this?",
                        linkedSymptomIds = entries.map { it.id },
                        linkedDailyDates = distinctDates
                    )
                )
            }
        }

        // High-intensity or emergency-flagged entries highlighted for doctor consultation
        val highSeverity = wSymptoms.filter { it.emergencyFlag || it.severity >= 7L }
        if (highSeverity.isNotEmpty()) {
            patterns.add(
                TimelinePatternObservation(
                    id = "high_sev_flag",
                    kind = PatternKind.HIGH_SEVERITY,
                    title = "${highSeverity.size} high-intensity / urgent record${if (highSeverity.size == 1) "" else "s"}",
                    detail = "Entries rated 7+/10 or flagged during safety screening should be prioritized when speaking with your doctor.",
                    confidenceLabel = "Direct from your symptom severity logs",
                    correlationNote = "Always seek prompt care if severe symptoms return or worsen (India: 112 / 108).",
                    doctorQuestion = "Can we review the ${highSeverity.size} higher-intensity episode${if (highSeverity.size == 1) "" else "s"} in this period first?",
                    linkedSymptomIds = highSeverity.map { it.id },
                    linkedDailyDates = highSeverity.map { it.startedDate }.distinct().sorted()
                )
            )
        }

        // Baseline summary only when sufficient daily check-ins exist
        if (baselineReady) {
            val avgS = sleepVals.takeIf { it.isNotEmpty() }?.average()
            val avgW = waterVals.takeIf { it.isNotEmpty() }?.average()
            val avgA = actVals.takeIf { it.isNotEmpty() }?.average()
            val summary = buildString {
                append("Calculated across ${wDaily.size} logged day${if (wDaily.size == 1) "" else "s"}: ")
                val parts = mutableListOf<String>()
                avgS?.let { parts.add("Sleep ${"%.1f".format(it)}h") }
                avgW?.let { parts.add("Water ${it.toInt()}ml") }
                avgA?.let { parts.add("Movement ${it.toInt()}min") }
                append(parts.joinToString(" • "))
                append(".")
            }
            patterns.add(
                TimelinePatternObservation(
                    id = "baseline_${window.name.lowercase()}",
                    kind = PatternKind.HABIT_BASELINE,
                    title = "${window.label} activity baseline (${wDaily.size} days)",
                    detail = summary,
                    confidenceLabel = "Coverage: ${wDaily.size} logged days",
                    correlationNote = "Derived strictly from recorded entries with no missing-day guessing.",
                    doctorQuestion = "Are my current sleep, hydration, and movement averages appropriate for my health goals?",
                    linkedDailyDates = wDaily.map { it.dateKey }.sortedDescending(),
                    linkedReportIds = wReports.map { it.id },
                    linkedVisitIds = wVisits.map { it.first.id }
                )
            )
        }

        if (!hasRepeatedPattern) {
            val maxCatCount = groupedSymptoms.values.maxOfOrNull { it.size } ?: 0
            if (maxCatCount < MIN_REPEATED_SYMPTOM_COUNT) {
                val needed = MIN_REPEATED_SYMPTOM_COUNT - maxCatCount
                readinessMessages.add("Log $needed more entry of the same symptom type to detect reliable repeated patterns (minimum $MIN_REPEATED_SYMPTOM_COUNT).")
            }
        }
        if (comparison == null && wSymptoms.isNotEmpty()) {
            readinessMessages.add("Record daily check-ins on at least $MIN_DAYS_PER_COMPARISON_GROUP symptom days and $MIN_DAYS_PER_COMPARISON_GROUP symptom-free days to unlock day-type comparison.")
        }

        val stats = PeriodSummaryStats(
            window = window,
            totalDaysInWindow = if (window == TimelineWindow.ALL) maxOf(allDates.size, 1) else window.days,
            daysWithDailyLog = wDaily.size,
            symptomCount = wSymptoms.size,
            highSeverityCount = highSeverity.size,
            reportCount = wReports.size,
            verifiedReportCount = wReports.count { it.userVerified },
            visitCount = wVisits.size,
            avgSleepHours = if (baselineReady && sleepVals.isNotEmpty()) sleepVals.average().toFloat() else null,
            avgWaterMl = if (baselineReady && waterVals.isNotEmpty()) waterVals.average().toInt() else null,
            avgActivityMin = if (baselineReady && actVals.isNotEmpty()) actVals.average().toInt() else null,
            avgStress = if (baselineReady && stressVals.isNotEmpty()) stressVals.average().toFloat() else null,
            sleepTrendDelta = sleepTrend,
            waterTrendDelta = waterTrend,
            activityTrendDelta = activityTrend,
            sufficiencyReadyForBaseline = baselineReady,
            sufficiencyReadyForPatterns = hasRepeatedPattern,
            hasSampleData = wSymptoms.any { it.sampleData } || wDaily.any { it.sampleData } || wReports.any { it.sampleData }
        )

        return HealthTimelineBundle(
            window = window,
            dayGroups = dayGroups,
            chartPoints = chartPoints,
            patterns = patterns,
            categorySummaries = categorySummaries,
            moodCounts = moodCounts,
            symptomDayComparison = comparison,
            stats = stats,
            readinessMessages = readinessMessages
        )
    }

    private fun computeTrendDelta(
        todayKey: String,
        window: TimelineWindow,
        dailyLogs: List<DailyHealthLog>,
        extractor: (DailyHealthLog) -> Float?
    ): Float? {
        if (window == TimelineWindow.ALL) return null
        val curStart = offsetDateKey(todayKey, window.days - 1)
        val prevEnd = offsetDateKey(todayKey, window.days)
        val prevStart = offsetDateKey(todayKey, window.days * 2 - 1)

        val currentVals = dailyLogs.filter { it.dateKey in curStart..todayKey }.mapNotNull(extractor)
        val prevVals = dailyLogs.filter { it.dateKey in prevStart..prevEnd }.mapNotNull(extractor)
        if (currentVals.size < MIN_DAYS_PER_TREND_HALF || prevVals.size < MIN_DAYS_PER_TREND_HALF) return null
        return currentVals.average().toFloat() - prevVals.average().toFloat()
    }

    fun buildSuggestedDoctorQuestions(bundle: HealthTimelineBundle): List<String> =
        bundle.patterns.map { it.doctorQuestion }.distinct().take(6)

    /**
     * Generates a clean, factual plain-text consultation brief suitable for sharing
     * with a doctor, copying to clipboard, or bringing into an appointment.
     */
    fun buildDoctorBriefText(bundle: HealthTimelineBundle, todayKey: String): String = buildString {
        val s = bundle.stats
        appendLine("SWADEH AI — PERSONAL HEALTH TIMELINE SUMMARY")
        appendLine("Generated: $todayKey | Window: ${s.window.label}")
        appendLine("Coverage: ${s.daysWithDailyLog} daily check-ins • ${s.symptomCount} symptom logs • ${s.reportCount} medical reports (${s.verifiedReportCount} verified) • ${s.visitCount} past visits")
        if (s.hasSampleData) {
            appendLine("NOTE: Includes entries marked DEMONSTRATION DATA.")
        }
        appendLine()
        appendLine("1. DAILY HABIT AVERAGES")
        if (s.sufficiencyReadyForBaseline) {
            appendLine("- Sleep: ${s.avgSleepHours?.let { "%.1f hrs/night".format(it) } ?: "Not recorded"}")
            appendLine("- Hydration: ${s.avgWaterMl?.let { "$it ml/day" } ?: "Not recorded"}")
            appendLine("- Movement: ${s.avgActivityMin?.let { "$it min/day" } ?: "Not recorded"}")
            appendLine("- Stress: ${s.avgStress?.let { "%.1f/5".format(it) } ?: "Not recorded"}")
        } else {
            appendLine("- Insufficient daily logs (${s.daysWithDailyLog}) to report reliable averages.")
        }
        bundle.symptomDayComparison?.let { cmp ->
            appendLine()
            appendLine("Symptom Days (${cmp.symptomDayCount}) vs Symptom-Free Days (${cmp.symptomFreeDayCount}) — correlation only:")
            if (cmp.avgSleepSymptomDays != null && cmp.avgSleepClearDays != null) {
                appendLine("- Avg Sleep: ${"%.1f".format(cmp.avgSleepSymptomDays)}h vs ${"%.1f".format(cmp.avgSleepClearDays)}h")
            }
            if (cmp.avgWaterSymptomDays != null && cmp.avgWaterClearDays != null) {
                appendLine("- Avg Water: ${cmp.avgWaterSymptomDays}ml vs ${cmp.avgWaterClearDays}ml")
            }
            if (cmp.avgStressSymptomDays != null && cmp.avgStressClearDays != null) {
                appendLine("- Avg Stress: ${"%.1f".format(cmp.avgStressSymptomDays)}/5 vs ${"%.1f".format(cmp.avgStressClearDays)}/5")
            }
        }
        appendLine()
        appendLine("2. OBSERVED PATTERNS (NOT DIAGNOSES)")
        if (bundle.patterns.isEmpty()) {
            appendLine("- Insufficient repeated records to report patterns.")
        } else {
            bundle.patterns.forEach { p ->
                appendLine("- ${p.title}: ${p.detail}")
            }
        }
        appendLine()
        val recentSymptoms = bundle.dayGroups.flatMap { it.symptoms }.take(12)
        appendLine("3. RECENT SYMPTOM RECORDS (${recentSymptoms.size})")
        if (recentSymptoms.isEmpty()) {
            appendLine("- None recorded in this window.")
        } else {
            recentSymptoms.forEach { sym ->
                val flag = if (sym.emergencyFlag) " [URGENT FLAG]" else ""
                val extra = buildList {
                    if (sym.durationText.isNotBlank()) add("duration ${sym.durationText}")
                    if (sym.frequency.isNotBlank()) add(sym.frequency)
                    if (sym.triggers.isNotBlank()) add("trigger: ${sym.triggers}")
                    if (sym.observations.isNotBlank()) add("obs: ${sym.observations.take(80)}")
                }.joinToString(" | ")
                val suffix = if (extra.isNotBlank()) " ($extra)" else ""
                appendLine("- ${sym.startedDate}: ${sym.category} (${sym.severity}/10)$flag — ${sym.description.take(120)}$suffix")
            }
        }
        val reports = bundle.dayGroups.flatMap { it.reports }.take(6)
        if (reports.isNotEmpty()) {
            appendLine()
            appendLine("4. MEDICAL REPORTS IN WINDOW (${reports.size})")
            reports.forEach { r ->
                appendLine("- ${r.reportDate}: ${r.title}${if (r.userVerified) " [User-Verified]" else " [Pending Verification]"}")
            }
        }
        val visits = bundle.dayGroups.flatMap { it.visits }.take(5)
        if (visits.isNotEmpty()) {
            appendLine()
            appendLine("5. PAST CONSULTATION NOTES (${visits.size})")
            visits.forEach { v ->
                appendLine("- ${v.title} (${v.periodLabel}): ${v.chiefConcern}")
            }
        }
        val questions = buildSuggestedDoctorQuestions(bundle)
        if (questions.isNotEmpty()) {
            appendLine()
            appendLine("6. SUGGESTED QUESTIONS FOR DOCTOR")
            questions.forEachIndexed { idx, q -> appendLine("${idx + 1}. $q") }
        }
        appendLine()
        appendLine("Disclaimer: Self-reported observations for consultation preparation only. Not a medical diagnosis.")
    }.trim()
}
