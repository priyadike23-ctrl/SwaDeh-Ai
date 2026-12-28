package com.example.core

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.data.DailyHealthLog
import com.example.data.DoctorVisit
import com.example.data.HealthProfile
import com.example.data.MedicalReport
import com.example.data.SymptomLog
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DoctorPdfGenerator {
    fun generateConsultationPdf(
        context: Context,
        title: String,
        periodLabel: String,
        chiefConcern: String,
        questionsText: String,
        profile: HealthProfile?,
        symptoms: List<SymptomLog>,
        dailyLogs: List<DailyHealthLog>,
        reports: List<MedicalReport>,
        doctorVisits: List<DoctorVisit> = emptyList(),
        timelineWindow: TimelineWindow = TimelineWindow.MONTHLY,
        todayKey: String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    ): File {
        val bundle = HealthTimelineEngine.build(
            todayKey = todayKey,
            window = timelineWindow,
            symptoms = symptoms,
            dailyLogs = dailyLogs,
            reports = reports,
            doctorVisits = doctorVisits
        )

        val doc = PdfDocument()
        val pageWidth = 595 // A4 pt
        val pageHeight = 842
        var pageNum = 1
        var page = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
        var canvas = page.canvas

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(23, 92, 211)
            textSize = 20f
            isFakeBoldText = true
        }
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(67, 94, 100)
            textSize = 10.5f
        }
        val sectionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(15, 37, 41)
            textSize = 12.5f
            isFakeBoldText = true
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(34, 53, 58)
            textSize = 10f
        }
        val linePaint = Paint().apply {
            color = Color.rgb(205, 224, 227)
            strokeWidth = 1f
        }

        var y = 48f
        val left = 40f
        val right = pageWidth - 40f

        fun ensureSpace(needed: Float) {
            if (y + needed > pageHeight - 48f) {
                doc.finishPage(page)
                pageNum++
                page = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
                canvas = page.canvas
                y = 48f
            }
        }

        fun writeWrapped(text: String, paint: Paint, lineHeight: Float = 14f) {
            val maxChars = 84
            val lines = text.split("\n")
            for (rawLine in lines) {
                var remaining = rawLine
                if (remaining.isEmpty()) {
                    y += lineHeight * 0.5f
                    continue
                }
                while (remaining.isNotEmpty()) {
                    ensureSpace(lineHeight + 4f)
                    val chunk = if (remaining.length <= maxChars) remaining else {
                        val cut = remaining.lastIndexOf(' ', maxChars).takeIf { it > 20 } ?: maxChars
                        remaining.substring(0, cut)
                    }
                    canvas.drawText(chunk, left, y, paint)
                    y += lineHeight
                    remaining = remaining.drop(chunk.length).trimStart()
                }
            }
        }

        fun sectionHeader(text: String) {
            ensureSpace(28f)
            y += 10f
            canvas.drawText(text, left, y, sectionPaint)
            y += 5f
            canvas.drawLine(left, y, right, y, linePaint)
            y += 14f
        }

        val createdDate = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.ENGLISH).format(Date())
        canvas.drawText("SwaDeh AI — Doctor Consultation Summary", left, y, titlePaint)
        y += 18f
        canvas.drawText("Educational & User-Reported Summary • Not a Prescription, Diagnosis or Medical Certificate", left, y, subPaint)
        y += 14f
        canvas.drawText("Report: $title  |  Period: $periodLabel  |  Created: $createdDate", left, y, subPaint)
        if (bundle.stats.hasSampleData) {
            y += 12f
            canvas.drawText("NOTICE: Includes entries marked [DEMONSTRATION DATA].", left, y, subPaint)
        }
        y += 10f
        canvas.drawLine(left, y, right, y, linePaint)
        y += 18f

        sectionHeader("1. User-Provided Profile & Medical History")
        writeWrapped(
            "Name: ${profile?.displayName.orEmpty().ifBlank { "Not provided" }}   |   Age Group: ${profile?.ageGroup.orEmpty().ifBlank { "Not provided" }}   |   Blood Group: ${profile?.bloodGroup.orEmpty().ifBlank { "Not provided" }}\n" +
                "Existing Conditions: ${profile?.existingConditions.orEmpty().ifBlank { "None entered" }}\n" +
                "Allergies: ${profile?.allergies.orEmpty().ifBlank { "None entered" }}",
            bodyPaint
        )

        sectionHeader("2. Main Reason for Consultation")
        writeWrapped(chiefConcern.ifBlank { "General health check-in" }, bodyPaint)

        val windowSymptoms = bundle.dayGroups.flatMap { it.symptoms }
        sectionHeader("3. Recorded Symptoms in ${timelineWindow.label} (${windowSymptoms.size} entries)")
        if (windowSymptoms.isEmpty()) {
            writeWrapped("No symptom entries recorded in this window.", bodyPaint)
        } else {
            windowSymptoms.take(14).forEach { s ->
                val demoTag = if (s.sampleData) " [DEMONSTRATION DATA]" else ""
                val urgentTag = if (s.emergencyFlag) " [URGENT FLAG]" else ""
                val obsLine = if (s.observations.isNotBlank()) "\n  Observation: ${s.observations.take(160)}" else ""
                writeWrapped(
                    "• ${s.startedDate} — ${s.category} (Region: ${s.organId}, Severity: ${s.severity}/10)$urgentTag$demoTag\n" +
                        "  User note: ${s.description}\n" +
                        "  Duration/Freq: ${s.durationText.ifBlank { "N/A" }} / ${s.frequency.ifBlank { "N/A" }} | Triggers: ${s.triggers.ifBlank { "None noted" }}$obsLine",
                    bodyPaint
                )
                y += 4f
            }
        }

        val windowDaily = bundle.dayGroups.mapNotNull { it.dailyLog }
        sectionHeader("4. Daily Wellness Observations (${windowDaily.size} days)")
        if (windowDaily.isEmpty()) {
            writeWrapped("No daily activity logs entered in this window.", bodyPaint)
        } else {
            val s = bundle.stats
            if (s.sufficiencyReadyForBaseline) {
                writeWrapped(
                    "Period Averages (User-Logged, ${s.daysWithDailyLog} days): " +
                        "Sleep ${s.avgSleepHours?.let { "%.1f hrs".format(it) } ?: "N/A"} • " +
                        "Water ${s.avgWaterMl?.let { "$it ml" } ?: "N/A"} • " +
                        "Activity ${s.avgActivityMin?.let { "$it min" } ?: "N/A"} • " +
                        "Stress ${s.avgStress?.let { "%.1f/5".format(it) } ?: "N/A"}",
                    bodyPaint
                )
            } else {
                writeWrapped("Averages omitted: only ${s.daysWithDailyLog} daily check-in(s) logged in this ${timelineWindow.label.lowercase()} window.", bodyPaint)
            }
            bundle.symptomDayComparison?.let { cmp ->
                writeWrapped(
                    "Symptom days (${cmp.symptomDayCount}) vs Symptom-free days (${cmp.symptomFreeDayCount}) — correlation only: " +
                        "Sleep ${cmp.avgSleepSymptomDays?.let { "%.1f".format(it) } ?: "N/A"}h vs ${cmp.avgSleepClearDays?.let { "%.1f".format(it) } ?: "N/A"}h | " +
                        "Water ${cmp.avgWaterSymptomDays ?: "N/A"}ml vs ${cmp.avgWaterClearDays ?: "N/A"}ml",
                    bodyPaint
                )
            }
            windowDaily.take(7).forEach { d ->
                val demoTag = if (d.sampleData) " [DEMO]" else ""
                val note = if (d.notes.isNotBlank()) " | Note: ${d.notes.take(80)}" else ""
                writeWrapped("• ${d.dateKey}$demoTag: Water ${d.waterMl}ml | Sleep ${d.sleepHours}h | Activity ${d.activityMinutes}m | Stress ${d.stressLevel}/5 | Mood: ${d.mood}$note", bodyPaint)
            }
        }

        sectionHeader("5. Observed Timeline Patterns (Not Diagnoses)")
        if (bundle.patterns.isEmpty()) {
            writeWrapped("Insufficient repeated entries in this window to report patterns.", bodyPaint)
        } else {
            bundle.patterns.take(8).forEach { p ->
                writeWrapped("• ${p.title} (${p.confidenceLabel})\n  ${p.detail}\n  ${p.correlationNote}", bodyPaint)
                y += 3f
            }
        }

        val windowReports = bundle.dayGroups.flatMap { it.reports }
        sectionHeader("6. Uploaded / Verified Report Summaries (${windowReports.size})")
        if (windowReports.isEmpty()) {
            writeWrapped("No medical reports attached in this window.", bodyPaint)
        } else {
            windowReports.take(6).forEach { r ->
                val demoTag = if (r.sampleData) " [DEMO]" else ""
                writeWrapped("• ${r.reportDate} — ${r.title}$demoTag (Verified: ${if (r.userVerified) "Yes" else "Pending"})\n  ${r.testsText.take(280)}", bodyPaint)
                y += 4f
            }
        }

        val windowVisits = bundle.dayGroups.flatMap { it.visits }
        if (windowVisits.isNotEmpty()) {
            sectionHeader("7. Prior Saved Consultation Notes (${windowVisits.size})")
            windowVisits.take(5).forEach { v ->
                writeWrapped("• ${v.title} (${v.periodLabel}) — ${v.chiefConcern}", bodyPaint)
            }
        }

        sectionHeader("Questions to Discuss With Doctor")
        writeWrapped(
            questionsText.ifBlank {
                HealthTimelineEngine.buildSuggestedDoctorQuestions(bundle).mapIndexed { i, q -> "${i + 1}. $q" }.joinToString("\n")
                    .ifBlank {
                        "1. Could any of my logged patterns (sleep, hydration, stress) relate to these symptoms?\n" +
                            "2. Which lab values or warning signs should I monitor going forward?\n" +
                            "3. When should I schedule a follow-up visit?"
                    }
            },
            bodyPaint
        )

        sectionHeader("Data Source & Transparency Note")
        writeWrapped(
            "Source: User-entered entries stored privately in SwaDeh AI. Averages and patterns strictly respect minimum data sufficiency rules. " +
                "Missing Information: Physical exam findings, live vitals, and clinician evaluation are outside this report.",
            subPaint,
            13f
        )

        doc.finishPage(page)
        val outDir = File(context.cacheDir, "reports").apply { mkdirs() }
        val file = File(outDir, "SwaDeh_Doctor_Report_${System.currentTimeMillis()}.pdf")
        FileOutputStream(file).use { doc.writeTo(it) }
        doc.close()
        return file
    }

    fun sharePdf(context: Context, pdfFile: File) {
        try {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                pdfFile
            )
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "SwaDeh AI — Doctor Consultation Summary")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(shareIntent, "Share Consultation PDF"))
        } catch (_: Exception) {
            Toast.makeText(context, "Unable to open share dialog for this PDF.", Toast.LENGTH_SHORT).show()
        }
    }
}
