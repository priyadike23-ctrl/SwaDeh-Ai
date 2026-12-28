package com.example

import com.example.core.HealthTimelineEngine
import com.example.core.PatternKind
import com.example.core.TimelineWindow
import com.example.core.evaluatePasswordStrength
import com.example.core.isValidEmailAddress
import com.example.data.DailyHealthLog
import com.example.data.DoctorVisit
import com.example.data.MedicalReport
import com.example.data.SymptomLog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HealthTimelineEngineTest {

    private val today = "2026-12-27"

    @Test
    fun sparseData_refusesToInventPatternsOrAveragesOrComparisons() {
        val daily = listOf(
            DailyHealthLog(id = "d1", dateKey = "2026-12-27", waterMl = 1800, sleepHours = 6.0, activityMinutes = 20, mood = "Calm")
        )
        val symptoms = listOf(
            SymptomLog(id = "s1", organId = "brain", category = "Headache", startedDate = "2026-12-27", severity = 4, description = "Mild evening ache")
        )

        val bundle = HealthTimelineEngine.build(
            todayKey = today,
            window = TimelineWindow.WEEKLY,
            symptoms = symptoms,
            dailyLogs = daily,
            reports = emptyList()
        )

        assertFalse(bundle.stats.sufficiencyReadyForBaseline)
        assertNull(bundle.stats.avgSleepHours)
        assertNull(bundle.stats.avgWaterMl)
        assertNull(bundle.stats.avgActivityMin)
        assertNull(bundle.symptomDayComparison)
        assertTrue(bundle.patterns.isEmpty())
        assertTrue(bundle.readinessMessages.isNotEmpty())
        assertEquals(7, bundle.chartPoints.size)

        val brief = HealthTimelineEngine.buildDoctorBriefText(bundle, today)
        assertTrue(brief.contains("Insufficient daily logs"))
        assertTrue(brief.contains("Insufficient repeated records"))
    }

    @Test
    fun sufficientRepeatedData_detectsRecurrenceOverlapComparisonAndCategories() {
        val daily = listOf(
            DailyHealthLog(id = "d1", dateKey = "2026-12-27", waterMl = 1200, sleepHours = 5.5, activityMinutes = 10, stressLevel = 4, mood = "Tired"),
            DailyHealthLog(id = "d2", dateKey = "2026-12-25", waterMl = 1100, sleepHours = 5.0, activityMinutes = 12, stressLevel = 4, mood = "Stressed"),
            DailyHealthLog(id = "d3", dateKey = "2026-12-23", waterMl = 1300, sleepHours = 5.8, activityMinutes = 25, stressLevel = 3, mood = "Tired"),
            DailyHealthLog(id = "d4", dateKey = "2026-12-22", waterMl = 2400, sleepHours = 7.5, activityMinutes = 40, stressLevel = 2, mood = "Calm"),
            DailyHealthLog(id = "d5", dateKey = "2026-12-21", waterMl = 2600, sleepHours = 8.0, activityMinutes = 45, stressLevel = 1, mood = "Calm")
        )
        val symptoms = listOf(
            SymptomLog(id = "s1", organId = "brain", category = "Headache", startedDate = "2026-12-27", severity = 5, description = "Forehead tightness", triggers = "Screen time", observations = "Improved after rest"),
            SymptomLog(id = "s2", organId = "brain", category = "Headache", startedDate = "2026-12-25", severity = 6, description = "Temple throbbing", triggers = "screen time"),
            SymptomLog(id = "s3", organId = "brain", category = "Headache", startedDate = "2026-12-23", severity = 7, description = "Strong evening headache")
        )

        val bundle = HealthTimelineEngine.build(
            todayKey = today,
            window = TimelineWindow.WEEKLY,
            symptoms = symptoms,
            dailyLogs = daily,
            reports = emptyList()
        )

        assertTrue(bundle.stats.sufficiencyReadyForBaseline)
        assertNotNull(bundle.stats.avgSleepHours)
        assertNotNull(bundle.stats.avgWaterMl)
        assertTrue(bundle.stats.sufficiencyReadyForPatterns)

        // Category summary check
        assertEquals(1, bundle.categorySummaries.size)
        assertEquals("Headache", bundle.categorySummaries.first().category)
        assertEquals(3, bundle.categorySummaries.first().count)
        assertEquals(7, bundle.categorySummaries.first().peakSeverity)

        // Symptom vs Symptom-Free day comparison check
        val cmp = bundle.symptomDayComparison
        assertNotNull(cmp)
        assertEquals(3, cmp!!.symptomDayCount)
        assertEquals(2, cmp.symptomFreeDayCount)
        assertTrue(cmp.avgSleepSymptomDays!! < cmp.avgSleepClearDays!!)
        assertTrue(cmp.avgWaterSymptomDays!! < cmp.avgWaterClearDays!!)

        // Mood counts factual check
        assertTrue(bundle.moodCounts.any { it.mood == "Tired" && it.count == 2 })
        assertTrue(bundle.moodCounts.any { it.mood == "Calm" && it.count == 2 })

        val recurrence = bundle.patterns.firstOrNull { it.kind == PatternKind.SYMPTOM_RECURRENCE }
        assertNotNull(recurrence)
        assertEquals(setOf("s1", "s2", "s3"), recurrence!!.linkedSymptomIds.toSet())
        assertEquals(listOf("2026-12-23", "2026-12-25", "2026-12-27"), recurrence.linkedDailyDates)

        val sleepOverlap = bundle.patterns.firstOrNull {
            it.kind == PatternKind.LIFESTYLE_OVERLAP && it.title.contains("shorter sleep")
        }
        assertNotNull(sleepOverlap)
        assertTrue(sleepOverlap!!.correlationNote.contains("NOT prove causation"))

        val trig = bundle.patterns.firstOrNull { it.kind == PatternKind.TRIGGER_REPETITION }
        assertNotNull(trig)
        assertEquals(setOf("s1", "s2"), trig!!.linkedSymptomIds.toSet())

        val highSev = bundle.patterns.firstOrNull { it.kind == PatternKind.HIGH_SEVERITY }
        assertNotNull(highSev)
        assertEquals(listOf("s3"), highSev!!.linkedSymptomIds)

        val brief = HealthTimelineEngine.buildDoctorBriefText(bundle, today)
        assertTrue(brief.contains("Sleep:"))
        assertTrue(brief.contains("Headache logged 3 times"))
        assertTrue(brief.contains("Improved after rest"))
        assertTrue(brief.contains("Symptom Days (3) vs Symptom-Free Days (2)"))
        assertTrue(brief.contains("SUGGESTED QUESTIONS FOR DOCTOR"))
    }

    @Test
    fun unifiedTimeline_connectsDailyLogSymptomReportAndVisitAndSupportsSearch() {
        val daily = listOf(
            DailyHealthLog(id = "d1", dateKey = "2026-12-26", waterMl = 2200, sleepHours = 7.2, activityMinutes = 35, notes = "Afternoon walk felt great")
        )
        val symptoms = listOf(
            SymptomLog(id = "s1", organId = "stomach", category = "Digestive discomfort", startedDate = "2026-12-26", severity = 3, description = "Bloating after lunch", observations = "Eased with warm water")
        )
        val reports = listOf(
            MedicalReport(id = "r1", title = "CBC Panel", reportDate = "2026-12-26", userVerified = true)
        )
        val visits = listOf(
            DoctorVisit(id = "v1", title = "Routine Checkup", periodLabel = "30 Days", chiefConcern = "Mild acidity review")
        )

        val bundle = HealthTimelineEngine.build(
            todayKey = today,
            window = TimelineWindow.MONTHLY,
            symptoms = symptoms,
            dailyLogs = daily,
            reports = reports,
            doctorVisits = visits
        )

        assertEquals(30, bundle.chartPoints.size)
        assertEquals(1, bundle.stats.visitCount)
        assertEquals(1, bundle.stats.verifiedReportCount)

        val grp26 = bundle.dayGroups.first { it.dateKey == "2026-12-26" }
        assertTrue(grp26.hasDailyLog)
        assertTrue(grp26.hasSymptom)
        assertTrue(grp26.hasReport)
        assertTrue(grp26.hasObservationNote)
        assertTrue(grp26.matchesQuery("warm water"))
        assertTrue(grp26.matchesQuery("CBC"))
        assertFalse(grp26.matchesQuery("ankle sprain"))

        val visitGrp = bundle.dayGroups.first { it.hasVisit }
        assertTrue(visitGrp.matchesQuery("acidity"))

        assertFalse(bundle.stats.sufficiencyReadyForBaseline) // monthly baseline needs 10 logged days
        assertTrue(bundle.chartPoints.any { it.dateKey == "2026-12-26" && it.hasReport && it.symptomCount == 1 })
    }

    @Test
    fun authValidators_validateEmailAndPasswordStrengthAccurately() {
        assertTrue(isValidEmailAddress("member@swadeh.health"))
        assertTrue(isValidEmailAddress("  user.name+tag@clinic.org  "))
        assertFalse(isValidEmailAddress("not-an-email"))
        assertFalse(isValidEmailAddress("missing@domain"))
        assertFalse(isValidEmailAddress(""))

        assertEquals(0, evaluatePasswordStrength("").first)
        assertEquals(1, evaluatePasswordStrength("abc").first)
        assertEquals(1, evaluatePasswordStrength("abcdefgh").first)
        assertEquals(2, evaluatePasswordStrength("Abcdefgh").first)
        assertEquals(3, evaluatePasswordStrength("Abcdefg1").first)
        assertEquals(4, evaluatePasswordStrength("Abcdef1!").first)
    }
}
