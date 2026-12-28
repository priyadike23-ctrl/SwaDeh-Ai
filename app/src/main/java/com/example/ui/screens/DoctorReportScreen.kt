package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.DoctorPdfGenerator
import com.example.core.HealthTimelineEngine
import com.example.core.TimelineWindow
import com.example.data.AppLanguage
import com.example.data.DailyHealthLog
import com.example.data.DoctorVisit
import com.example.data.HealthProfile
import com.example.data.MedicalReport
import com.example.data.SymptomLog
import com.example.ui.components.ClinicalCard
import com.example.ui.components.DisclaimerBanner
import com.example.ui.components.SectionHeader
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DoctorReportScreen(
    lang: AppLanguage,
    todayKey: String = "",
    initialWindow: TimelineWindow = TimelineWindow.MONTHLY,
    profile: HealthProfile?,
    symptoms: List<SymptomLog>,
    dailyLogs: List<DailyHealthLog>,
    reports: List<MedicalReport>,
    visits: List<DoctorVisit>,
    onSaveVisit: (title: String, periodLabel: String, chiefConcern: String, questionsText: String) -> Unit,
    onToast: (String) -> Unit
) {
    val context = LocalContext.current
    val resolvedToday = remember(todayKey) {
        todayKey.ifBlank { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }
    }

    var selectedWindow by remember(initialWindow) { mutableStateOf(initialWindow) }
    val bundle = remember(resolvedToday, selectedWindow, symptoms, dailyLogs, reports, visits) {
        HealthTimelineEngine.build(
            todayKey = resolvedToday,
            window = selectedWindow,
            symptoms = symptoms,
            dailyLogs = dailyLogs,
            reports = reports,
            doctorVisits = visits
        )
    }
    val suggestedQuestions = remember(bundle) { HealthTimelineEngine.buildSuggestedDoctorQuestions(bundle) }

    var title by remember { mutableStateOf("Consultation Prep Summary") }
    var chiefConcern by remember { mutableStateOf("") }
    var questionsText by remember(initialWindow) {
        mutableStateOf(
            if (suggestedQuestions.isNotEmpty()) {
                suggestedQuestions.mapIndexed { idx, q -> "${idx + 1}. $q" }.joinToString("\n")
            } else {
                "1. Could any of my logged sleep or hydration patterns relate to these symptoms?\n" +
                    "2. Are any follow-up lab checks recommended?\n" +
                    "3. Which warning signs should prompt an earlier review?"
            }
        )
    }
    var generatedFile by remember { mutableStateOf<File?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Doctor-Ready Health Report", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "Synced with your unified timeline. Preview, edit, save, copy, or share a structured PDF summary before your medical visit.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    TimelineWindow.entries.forEachIndexed { idx, w ->
                        SegmentedButton(
                            selected = selectedWindow == w,
                            onClick = { selectedWindow = w },
                            shape = SegmentedButtonDefaults.itemShape(idx, TimelineWindow.entries.size),
                            modifier = Modifier.testTag("doctor_report_window_${w.name.lowercase()}")
                        ) {
                            Text(w.label, maxLines = 1)
                        }
                    }
                }
            }
        }

        // Editable Inputs
        item {
            ClinicalCard {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Report title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = chiefConcern,
                        onValueChange = { chiefConcern = it },
                        label = { Text("Main reason for consultation") },
                        placeholder = { Text("e.g., Recurring afternoon headaches for 2 weeks") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = questionsText,
                        onValueChange = { questionsText = it },
                        label = { Text("Questions for your doctor") },
                        minLines = 3,
                        maxLines = 7,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (suggestedQuestions.isNotEmpty()) {
                        OutlinedButton(
                            onClick = {
                                questionsText = suggestedQuestions
                                    .mapIndexed { idx, q -> "${idx + 1}. $q" }
                                    .joinToString("\n")
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("use_timeline_questions_button")
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Fill ${suggestedQuestions.size} Timeline-Suggested Questions")
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = {
                                val file = DoctorPdfGenerator.generateConsultationPdf(
                                    context = context,
                                    title = title,
                                    periodLabel = selectedWindow.label,
                                    chiefConcern = chiefConcern.ifBlank { "General wellness consultation" },
                                    questionsText = questionsText,
                                    profile = profile,
                                    symptoms = symptoms,
                                    dailyLogs = dailyLogs,
                                    reports = reports,
                                    doctorVisits = visits,
                                    timelineWindow = selectedWindow,
                                    todayKey = resolvedToday
                                )
                                generatedFile = file
                                onSaveVisit(title, selectedWindow.label, chiefConcern.ifBlank { "General wellness consultation" }, questionsText)
                                onToast("PDF generated and ready to share.")
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(50.dp).testTag("generate_pdf_button")
                        ) {
                            Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Generate PDF")
                        }
                        OutlinedButton(
                            onClick = {
                                val brief = HealthTimelineEngine.buildDoctorBriefText(bundle, resolvedToday)
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                clipboard?.setPrimaryClip(ClipData.newPlainText("SwaDeh Consultation Brief", brief))
                                Toast.makeText(context, "Text brief copied to clipboard.", Toast.LENGTH_SHORT).show()
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(50.dp).testTag("copy_doctor_brief_button")
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy text brief", modifier = Modifier.size(18.dp))
                        }
                        if (generatedFile != null) {
                            OutlinedButton(
                                onClick = {
                                    DoctorPdfGenerator.sharePdf(context, generatedFile!!)
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.height(50.dp).testTag("share_pdf_button")
                            ) {
                                Icon(Icons.Rounded.Share, contentDescription = "Share PDF", modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Share")
                            }
                        }
                    }
                }
            }
        }

        // Live Consultation Preview synced with Timeline Engine
        item {
            SectionHeader(title = "Live Consultation Preview (${selectedWindow.label})")
            Spacer(Modifier.height(8.dp))
            ClinicalCard(containerColor = MaterialTheme.colorScheme.surface) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(title, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    Text("NOT A PRESCRIPTION, DIAGNOSIS, OR MEDICAL CERTIFICATE", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Patient-Entered Profile: ${profile?.displayName.orEmpty().ifBlank { "Not entered" }} • Age: ${profile?.ageGroup.orEmpty().ifBlank { "N/A" }} • Blood Group: ${profile?.bloodGroup.orEmpty().ifBlank { "N/A" }}", style = MaterialTheme.typography.bodySmall)
                    Text("Reason: ${chiefConcern.ifBlank { "General wellness review" }}", style = MaterialTheme.typography.bodyMedium)
                    Text(
                        "Included (${selectedWindow.label}): ${bundle.stats.symptomCount} symptoms (${bundle.stats.highSeverityCount} rated 7+) • ${bundle.stats.daysWithDailyLog} daily logs • ${bundle.stats.reportCount} reports (${bundle.stats.verifiedReportCount} verified) • ${bundle.stats.visitCount} prior visits",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (bundle.patterns.isNotEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("Observed Patterns Included in PDF (${bundle.patterns.size})", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                bundle.patterns.take(4).forEach { p ->
                                    Text("• ${p.title} (${p.confidenceLabel})", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    } else {
                        Text(
                            "Averages and patterns will be omitted honestly until enough records are logged in this window.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text("Missing Info: Physical examination findings, live vital signs, clinician assessment.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        // Saved History
        if (visits.isNotEmpty()) {
            item { SectionHeader(title = "Saved Consultation Summaries (${visits.size})") }
            items(visits.size) { idx ->
                val v = visits[idx]
                ClinicalCard {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(v.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text("${v.periodLabel} • ${v.chiefConcern}", style = MaterialTheme.typography.bodySmall)
                        if (v.notesSummary.isNotBlank()) {
                            Text(v.notesSummary, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        item {
            DisclaimerBanner(lang)
            Spacer(Modifier.height(10.dp))
        }
    }
}
