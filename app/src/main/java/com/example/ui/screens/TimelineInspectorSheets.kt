package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.MedicalInformation
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.TimelineDayGroup
import com.example.core.TimelinePatternObservation
import com.example.data.AnatomyCatalog
import com.example.data.AppLanguage
import com.example.data.DailyHealthLog
import com.example.data.DoctorVisit
import com.example.data.MedicalReport
import com.example.data.SymptomLog
import com.example.ui.components.DemoDataBadge
import com.example.ui.theme.swadehColors

/**
 * Shows the exact original SymptomLogs, DailyHealthLogs, MedicalReports, and DoctorVisits behind
 * any detected pattern or symptom category so every observation is 100% auditable and traceable.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PatternProvenanceSheet(
    pattern: TimelinePatternObservation,
    lang: AppLanguage,
    allSymptoms: List<SymptomLog>,
    allDailyLogs: List<DailyHealthLog>,
    allReports: List<MedicalReport>,
    allVisits: List<DoctorVisit> = emptyList(),
    onOpenOrgan3D: (String) -> Unit,
    onEditDay: (String) -> Unit,
    onOpenReports: () -> Unit = {},
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val linkedSymptoms = allSymptoms.filter { it.id in pattern.linkedSymptomIds }.sortedByDescending { it.startedDate }
    val linkedDaily = allDailyLogs.filter { it.dateKey in pattern.linkedDailyDates }.sortedByDescending { it.dateKey }
    val linkedReports = allReports.filter { it.id in pattern.linkedReportIds }.sortedByDescending { it.reportDate }
    val linkedVisits = allVisits.filter { it.id in pattern.linkedVisitIds }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.Insights, contentDescription = null, tint = MaterialTheme.swadehColors.mint)
                Text(pattern.kind.label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            }
            Text(pattern.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(pattern.detail, style = MaterialTheme.typography.bodyMedium)

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.swadehColors.warningContainer.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(pattern.confidenceLabel, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    Text(pattern.correlationNote, style = MaterialTheme.typography.bodySmall)
                }
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("Suggested Doctor Question", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    Text("\"${pattern.doctorQuestion}\"", style = MaterialTheme.typography.bodySmall)
                }
            }

            if (linkedSymptoms.isNotEmpty()) {
                Text("Original Symptom Entries (${linkedSymptoms.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                linkedSymptoms.forEach { s ->
                    val organ = AnatomyCatalog.findById(s.organId)
                    Surface(
                        onClick = {
                            onDismiss()
                            onOpenOrgan3D(s.organId)
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("${s.startedDate} • ${s.category}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    if (s.sampleData) DemoDataBadge(lang)
                                    Text("${s.severity}/10", style = MaterialTheme.typography.labelMedium, color = if (s.emergencyFlag || s.severity >= 7) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)
                                }
                            }
                            Text(s.description, style = MaterialTheme.typography.bodySmall)
                            val meta = buildList {
                                add("Area: ${organ.name.get(lang)}")
                                if (s.discomfortType.isNotBlank()) add(s.discomfortType)
                                if (s.durationText.isNotBlank()) add("Duration: ${s.durationText}")
                                if (s.frequency.isNotBlank()) add("Freq: ${s.frequency}")
                                if (s.triggers.isNotBlank()) add("Trigger: ${s.triggers}")
                            }.joinToString(" • ")
                            Text(meta, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            if (s.observations.isNotBlank()) {
                                Text("Observation: ${s.observations}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                }
            }

            if (linkedDaily.isNotEmpty()) {
                Text("Original Daily Activity Logs (${linkedDaily.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                linkedDaily.forEach { d ->
                    Surface(
                        onClick = {
                            onDismiss()
                            onEditDay(d.dateKey)
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.swadehColors.mintContainer.copy(alpha = 0.35f),
                        border = BorderStroke(1.dp, MaterialTheme.swadehColors.mint.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text(d.dateKey, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                    if (d.sampleData) DemoDataBadge(lang)
                                }
                                Text(
                                    "Sleep ${"%.1f".format(d.sleepHours)}h • Water ${d.waterMl}ml • Move ${d.activityMinutes}m • Stress ${d.stressLevel}/5 • ${d.mood}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                if (d.notes.isNotBlank()) {
                                    Text("Note: ${d.notes}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Icon(Icons.Rounded.Edit, contentDescription = "Edit day log", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            if (linkedReports.isNotEmpty()) {
                Text("Linked Medical Reports (${linkedReports.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                linkedReports.forEach { r ->
                    Surface(
                        onClick = {
                            onDismiss()
                            onOpenReports()
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("${r.reportDate} • ${r.title}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                Text(if (r.userVerified) "Verified" else "Pending", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            }
                            if (r.labName.isNotBlank()) Text("Lab: ${r.labName}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(r.testsText.take(200), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            if (linkedVisits.isNotEmpty()) {
                Text("Past Doctor Visits (${linkedVisits.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                linkedVisits.forEach { v ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(v.title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                            Text("${v.periodLabel} • ${v.chiefConcern}", style = MaterialTheme.typography.bodySmall)
                            if (v.notesSummary.isNotBlank()) {
                                Text(v.notesSummary, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

/**
 * Inspects all connected records (daily check-in, symptoms, medical reports, doctor visits)
 * for one calendar date.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DayInspectorSheet(
    group: TimelineDayGroup,
    lang: AppLanguage,
    onEditDay: (String) -> Unit,
    onOpenOrgan3D: (String) -> Unit,
    onOpenReports: () -> Unit = {},
    onDeleteSymptom: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(group.displayLabel, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

            // Daily check-in
            group.dailyLog?.let { d ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.swadehColors.mintContainer.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, MaterialTheme.swadehColors.mint.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Rounded.WaterDrop, contentDescription = null, tint = MaterialTheme.swadehColors.mint, modifier = Modifier.size(18.dp))
                                Text("Daily Activity Check-In", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            }
                            if (d.sampleData) DemoDataBadge(lang)
                        }
                        Text(
                            "Sleep: ${"%.1f".format(d.sleepHours)} hrs • Hydration: ${d.waterMl} ml • Movement: ${d.activityMinutes} min",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            "Mood: ${d.mood} • Stress: ${d.stressLevel}/5 • Energy: ${d.energyLevel}/5",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (d.mealsNote.isNotBlank()) Text("Meals: ${d.mealsNote}", style = MaterialTheme.typography.bodySmall)
                        if (d.notes.isNotBlank()) Text("Observation / Note: ${d.notes}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            // Symptoms recorded on this day (all original fields shown!)
            if (group.symptoms.isNotEmpty()) {
                Text("Symptom Records (${group.symptoms.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                group.symptoms.forEach { s ->
                    val organ = AnatomyCatalog.findById(s.organId)
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (s.emergencyFlag) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text("${s.category} • ${s.severity}/10", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    if (s.sampleData) DemoDataBadge(lang)
                                }
                                IconButton(onClick = { onDeleteSymptom(s.id) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete symptom", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                            Text(s.description, style = MaterialTheme.typography.bodyMedium)
                            val meta = buildList {
                                if (s.discomfortType.isNotBlank()) add("Type: ${s.discomfortType}")
                                if (s.durationText.isNotBlank()) add("Duration: ${s.durationText}")
                                if (s.frequency.isNotBlank()) add("Frequency: ${s.frequency}")
                            }.joinToString(" • ")
                            if (meta.isNotBlank()) {
                                Text(meta, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (s.triggers.isNotBlank()) {
                                Text("Possible triggers: ${s.triggers}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (s.observations.isNotBlank()) {
                                Text("Personal observation: ${s.observations}", style = MaterialTheme.typography.bodySmall)
                            }
                            if (s.aiSummary.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text("Educational AI note (not a diagnosis)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                        Text(s.aiSummary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                            OutlinedButton(
                                onClick = {
                                    onDismiss()
                                    onOpenOrgan3D(s.organId)
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Icon(Icons.Rounded.AccessibilityNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Inspect ${organ.name.get(lang)} in 3D")
                            }
                        }
                    }
                }
            }

            // Reports on this day
            if (group.reports.isNotEmpty()) {
                Text("Medical Reports (${group.reports.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                group.reports.forEach { r ->
                    Surface(
                        onClick = {
                            onDismiss()
                            onOpenReports()
                        },
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
                                    Icon(Icons.Rounded.Assignment, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                    Text(r.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                }
                                Text(if (r.userVerified) "Verified" else "Pending", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            }
                            if (r.labName.isNotBlank()) Text("Lab: ${r.labName}", style = MaterialTheme.typography.labelSmall)
                            Text(r.testsText, style = MaterialTheme.typography.bodySmall)
                            if (r.aiExplanation.isNotBlank()) {
                                Text("Educational explanation: ${r.aiExplanation.take(220)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            // Past Doctor Visits on this day
            if (group.visits.isNotEmpty()) {
                Text("Consultation Summaries (${group.visits.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                group.visits.forEach { v ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Rounded.MedicalInformation, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
                                Text(v.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            }
                            Text("Period: ${v.periodLabel} • ${v.chiefConcern}", style = MaterialTheme.typography.bodySmall)
                            if (v.questionsText.isNotBlank()) {
                                Text("Prepared Questions: ${v.questionsText}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (v.notesSummary.isNotBlank()) {
                                Text(v.notesSummary, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            Button(
                onClick = {
                    onDismiss()
                    onEditDay(group.dateKey)
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(if (group.dailyLog != null) "Edit Daily Log for ${group.dateKey}" else "Add Daily Log for ${group.dateKey}")
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
