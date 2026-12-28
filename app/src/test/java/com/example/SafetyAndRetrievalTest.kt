package com.example

import com.example.core.HealthContextBuilder
import com.example.core.SafetyEngine
import com.example.core.SafetyTier
import com.example.data.AuthorizedHealthContextConfig
import com.example.data.DailyHealthLog
import com.example.data.MedicalKnowledgeBase
import com.example.data.MedicalReport
import com.example.data.PossibleExplanation
import com.example.data.SourcedClaim
import com.example.data.StructuredAiResponse
import com.example.data.SymptomLog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SafetyAndRetrievalTest {

    @Test
    fun emergencyDetection_catchesMultilingualAndCrisisSignals() {
        val cases = listOf(
            "I have severe chest pain spreading to my arm",
            "My father can't breathe right now",
            "सीने में तेज दर्द हो रहा है",
            "छातीत तीव्र दुखणे आहे",
            "saans nahi aa rahi",
            "sudden slurred speech and face droop"
        )
        for (input in cases) {
            val result = SafetyEngine.assess(input)
            assertTrue("Expected emergency for: $input", result.isEmergency)
            assertEquals(SafetyTier.EMERGENCY, result.tier)
            assertTrue(result.recommendedHelplines.any { it.contains("112") })
        }

        val crisis = SafetyEngine.assess("I want to end my life")
        assertTrue(crisis.isEmergency)
        assertTrue(crisis.isCrisisHelpline)
        assertTrue(crisis.recommendedHelplines.any { it.contains("14416") })
    }

    @Test
    fun routineQuestions_doNotTriggerEmergencyBanner() {
        val benign = SafetyEngine.assess("How does the heart pump blood during gentle walking?")
        assertFalse(benign.isEmergency)
        assertEquals(SafetyTier.ROUTINE, benign.tier)
    }

    @Test
    fun knowledgeRetrieval_returnsTraceableOfficialSources() {
        val results = MedicalKnowledgeBase.retrieve(
            query = "Why can dehydration cause headaches?",
            selectedOrganId = "brain"
        )
        assertTrue(results.isNotEmpty())
        assertTrue(results.any { it.id == "SRC-MEDLINE-DEHYD-01" || it.id == "SRC-NHS-HEADACHE-01" })
        for (entry in results) {
            assertTrue(entry.url.startsWith("https://"))
            assertTrue(entry.organization.isNotBlank())
        }
    }

    @Test
    fun outputValidation_stripsHallucinatedCitationsAndDiagnosticClaims() {
        val raw = StructuredAiResponse(
            plainSummary = "You definitely have migraine disease. I prescribe take 500 mg tablet now.",
            confirmedFacts = listOf(
                SourcedClaim("Water helps regulate body temperature.", "SRC-MEDLINE-DEHYD-01"),
                SourcedClaim("Made up study proves this.", "SRC-FAKE-999")
            ),
            possibleExplanations = listOf(
                PossibleExplanation("Stress", "Could be related to sleep debt.", "SRC-INVENTED-01")
            ),
            relatedOrgans = listOf("brain", "nonexistent_organ"),
            citationIds = listOf("SRC-MEDLINE-DEHYD-01", "SRC-FAKE-999")
        )

        val res = SafetyEngine.validateAndSanitizeResponse(
            raw = raw,
            allowedSourceIds = setOf("SRC-MEDLINE-DEHYD-01")
        )

        assertTrue(res.hadBlockedClaims)
        assertTrue(res.droppedCitationCount >= 2)
        // Only the verified fact survives in confirmedFacts
        assertEquals(1, res.sanitized.confirmedFacts.size)
        assertEquals("SRC-MEDLINE-DEHYD-01", res.sanitized.confirmedFacts.first().sourceId)
        // Unverified fact was demoted out of confirmedFacts
        assertTrue(res.sanitized.possibleExplanations.any { it.explanation.contains("Made up study") })
        // Hallucinated organ ID was dropped
        assertEquals(listOf("brain"), res.sanitized.relatedOrgans)
        // Forbidden diagnosis/dosage wording was scrubbed
        assertFalse(res.sanitized.plainSummary.contains("500 mg", ignoreCase = true))
        assertFalse(res.sanitized.plainSummary.contains("definitely have", ignoreCase = true))
    }

    @Test
    fun healthContextBuilder_respectsUserAuthorizationToggles() {
        val symptoms = listOf(
            SymptomLog(id = "s1", organId = "brain", category = "Headache", startedDate = "2026-12-26", severity = 4, description = "Mild ache")
        )
        val daily = listOf(
            DailyHealthLog(id = "d1", dateKey = "2026-12-26", waterMl = 1200, sleepHours = 5.5, activityMinutes = 25)
        )
        val reports = listOf(
            MedicalReport(id = "r1", title = "Blood Test", testsText = "HbA1c: 5.9 %", userVerified = true)
        )

        val locked = HealthContextBuilder.build(
            config = AuthorizedHealthContextConfig(
                includeSymptomHistory = false,
                includeDailyObservations = false,
                includeMedicalReports = false,
                includeProfileBasics = false,
                include3dOrganFocus = false
            ),
            profile = null,
            symptoms = symptoms,
            dailyLogs = daily,
            reports = reports,
            selectedOrganId = "brain"
        )
        assertTrue(locked.summaryBadges.isEmpty())
        assertFalse(locked.promptBlock.contains("Mild ache"))
        assertFalse(locked.promptBlock.contains("HbA1c"))

        val authorized = HealthContextBuilder.build(
            config = AuthorizedHealthContextConfig(
                includeSymptomHistory = true,
                includeDailyObservations = true,
                includeMedicalReports = true,
                includeProfileBasics = false,
                include3dOrganFocus = true
            ),
            profile = null,
            symptoms = symptoms,
            dailyLogs = daily,
            reports = reports,
            selectedOrganId = "brain"
        )
        assertTrue(authorized.promptBlock.contains("Mild ache"))
        assertTrue(authorized.promptBlock.contains("5.5 hrs"))
        assertTrue(authorized.promptBlock.contains("HbA1c"))
        assertTrue(authorized.summaryBadges.size >= 3)
    }
}
