package com.example.core

import com.example.data.AnatomyCatalog
import com.example.data.AuthorizedHealthContextConfig
import com.example.data.DailyHealthLog
import com.example.data.HealthContextSnapshot
import com.example.data.HealthProfile
import com.example.data.MedicalReport
import com.example.data.SymptomLog

/**
 * Strictly constructs AI context ONLY from observations explicitly authorized by the user.
 * Keeps user-reported logs distinct from verified medical facts.
 */
object HealthContextBuilder {

    fun build(
        config: AuthorizedHealthContextConfig,
        profile: HealthProfile?,
        symptoms: List<SymptomLog>,
        dailyLogs: List<DailyHealthLog>,
        reports: List<MedicalReport>,
        selectedOrganId: String?
    ): HealthContextSnapshot {
        val badges = mutableListOf<String>()
        val categories = mutableListOf<String>()
        val labMarkers = mutableListOf<LabMarkerExplanation>()
        val lines = mutableListOf<String>()

        if (config.include3dOrganFocus && !selectedOrganId.isNullOrBlank()) {
            val organ = AnatomyCatalog.findById(selectedOrganId)
            badges.add("3D Focus: ${organ.name.en}")
            lines.add("User currently highlighted region in 3D anatomy viewer: ${organ.name.en} (context only — never assume it causes symptoms).")
        }

        val recentSymptoms = if (config.includeSymptomHistory) {
            symptoms.filterNot { it.sampleData }.take(5)
        } else emptyList()

        if (recentSymptoms.isNotEmpty()) {
            badges.add("${recentSymptoms.size} Symptom log${if (recentSymptoms.size == 1) "" else "s"}")
            lines.add("USER-AUTHORIZED RECENT SYMPTOM HISTORY (self-reported, NOT diagnoses):")
            recentSymptoms.forEach { s ->
                categories.add(s.category)
                val organName = AnatomyCatalog.findById(s.organId).name.en
                lines.add(
                    "- ${s.startedDate}: ${s.category} near $organName, severity ${s.severity}/10" +
                        (if (s.durationText.isNotBlank()) ", duration: ${s.durationText}" else "") +
                        (if (s.triggers.isNotBlank()) ", noted trigger: ${s.triggers.take(80)}" else "") +
                        (if (s.description.isNotBlank()) ", note: \"${s.description.take(100)}\"" else "")
                )
            }
        }

        val recentDaily = if (config.includeDailyObservations) {
            dailyLogs.filterNot { it.sampleData }.take(7)
        } else emptyList()

        if (recentDaily.isNotEmpty()) {
            val avgSleep = recentDaily.map { it.sleepHours }.filter { it > 0.0 }.takeIf { it.isNotEmpty() }?.average()
            val avgWater = recentDaily.map { it.waterMl }.filter { it > 0L }.takeIf { it.isNotEmpty() }?.average()
            val avgAct = recentDaily.map { it.activityMinutes }.filter { it > 0L }.takeIf { it.isNotEmpty() }?.average()
            val avgStress = recentDaily.map { it.stressLevel }.filter { it > 0L }.takeIf { it.isNotEmpty() }?.average()

            badges.add("${recentDaily.size}d Daily logs")
            lines.add("USER-AUTHORIZED DAILY OBSERVATIONS (${recentDaily.size} most recent days, self-reported):")
            avgSleep?.let { lines.add("- Average logged sleep: ${"%.1f".format(it)} hrs/night") }
            avgWater?.let { lines.add("- Average logged hydration: ${it.toInt()} ml/day") }
            avgAct?.let { lines.add("- Average logged activity: ${it.toInt()} min/day") }
            avgStress?.let { lines.add("- Average logged stress: ${"%.1f".format(it)}/5") }
        }

        val verifiedReports = if (config.includeMedicalReports) {
            reports.filterNot { it.sampleData }.filter { it.userVerified }.take(3)
        } else emptyList()

        if (verifiedReports.isNotEmpty()) {
            badges.add("${verifiedReports.size} Verified report${if (verifiedReports.size == 1) "" else "s"}")
            lines.add("USER-AUTHORIZED VERIFIED LAB REPORTS (educational awareness only):")
            verifiedReports.forEach { r ->
                val matched = SafetyEngine.matchKnownLabMarkers(r.testsText)
                labMarkers.addAll(matched)
                lines.add("- ${r.reportDate} ${r.title}: ${r.testsText.replace("\n", "; ").take(240)}")
            }
        }

        if (config.includeProfileBasics && profile != null) {
            val parts = mutableListOf<String>()
            if (profile.ageGroup.isNotBlank()) parts.add("Age group: ${profile.ageGroup}")
            if (profile.existingConditions.isNotBlank()) parts.add("Self-reported conditions: ${profile.existingConditions.take(120)}")
            if (profile.allergies.isNotBlank()) parts.add("Self-reported allergies: ${profile.allergies.take(80)}")
            if (parts.isNotEmpty()) {
                badges.add("Profile context")
                lines.add("USER-AUTHORIZED PROFILE CONTEXT: ${parts.joinToString(" | ")}")
            }
        }

        val patterns = if (config.includeSymptomHistory && config.includeDailyObservations) {
            SafetyEngine.analyzePatterns(recentSymptoms, recentDaily)
        } else emptyList()

        if (patterns.isNotEmpty()) {
            lines.add("OBSERVED LOG OVERLAPS (correlation only, NOT proven causation):")
            patterns.take(3).forEach { p -> lines.add("- ${p.title}: ${p.detail}") }
        }

        val promptBlock = if (lines.isEmpty()) {
            "No personal health observations were authorized for this question. Provide general educational health guidance only."
        } else {
            lines.joinToString("\n")
        }

        return HealthContextSnapshot(
            summaryBadges = badges,
            promptBlock = promptBlock,
            symptomCategories = categories.distinct(),
            labMarkers = labMarkers.distinctBy { it.markerName },
            patterns = patterns
        )
    }
}
