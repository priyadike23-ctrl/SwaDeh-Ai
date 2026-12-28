package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.MedicalInformation
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.HealthTimelineEngine
import com.example.core.PatternKind
import com.example.core.TimelineDayGroup
import com.example.core.TimelineFilter
import com.example.core.TimelinePatternObservation
import com.example.core.TimelineWindow
import com.example.data.AnatomyCatalog
import com.example.data.AppLanguage
import com.example.data.DailyHealthLog
import com.example.data.DoctorVisit
import com.example.data.MedicalReport
import com.example.data.SymptomLog
import com.example.ui.components.ActivitySymptomOverlayChart
import com.example.ui.components.ChartMetric
import com.example.ui.components.ClinicalCard
import com.example.ui.components.DemoDataBadge
import com.example.ui.components.DisclaimerBanner
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FactualStatPill
import com.example.ui.components.MoodDistributionStrip
import com.example.ui.components.MonthlyCalendarMatrix
import com.example.ui.components.SectionHeader
import com.example.ui.components.SymptomCategoryBarChart
import com.example.ui.components.SymptomVsClearDaysCard
import com.example.ui.theme.swadehColors

@Composable
fun TimelineScreen(
    lang: AppLanguage,
    todayKey: String = "",
    symptoms: List<SymptomLog>,
    dailyLogs: List<DailyHealthLog>,
    reports: List<MedicalReport> = emptyList(),
    doctorVisits: List<DoctorVisit> = emptyList(),
    onDeleteSymptom: (String) -> Unit,
    onOpenOrgan3D: (String) -> Unit,
    onEditDayInTracker: (String) -> Unit = {},
    onOpenReports: () -> Unit = {},
    onOpenDoctorReport: (TimelineWindow) -> Unit = {}
) {
    val context = LocalContext.current
    val resolvedToday = remember(todayKey) {
        todayKey.ifBlank { java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date()) }
    }

    var window by remember { mutableStateOf(TimelineWindow.WEEKLY) }
    var filter by remember { mutableStateOf(TimelineFilter.ALL) }
    var selectedMetric by remember { mutableStateOf(ChartMetric.SLEEP) }
    var selectedDateKey by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    var inspectedPattern by remember { mutableStateOf<TimelinePatternObservation?>(null) }
    var inspectedDayGroup by remember { mutableStateOf<TimelineDayGroup?>(null) }

    val bundle = remember(resolvedToday, window, symptoms, dailyLogs, reports, doctorVisits) {
        HealthTimelineEngine.build(
            todayKey = resolvedToday,
            window = window,
            symptoms = symptoms,
            dailyLogs = dailyLogs,
            reports = reports,
            doctorVisits = doctorVisits
        )
    }

    val filteredGroups = remember(bundle.dayGroups, filter, searchQuery) {
        val byFilter = when (filter) {
            TimelineFilter.ALL -> bundle.dayGroups
            TimelineFilter.SYMPTOMS -> bundle.dayGroups.filter { it.hasSymptom }
            TimelineFilter.HABITS -> bundle.dayGroups.filter { it.hasDailyLog }
            TimelineFilter.NOTES -> bundle.dayGroups.filter { it.hasObservationNote }
            TimelineFilter.REPORTS -> bundle.dayGroups.filter { it.hasReport }
            TimelineFilter.VISITS -> bundle.dayGroups.filter { it.hasVisit }
        }
        if (searchQuery.isBlank()) byFilter else byFilter.filter { it.matchesQuery(searchQuery) }
    }

    val avgForMetric = when (selectedMetric) {
        ChartMetric.SLEEP -> bundle.stats.avgSleepHours
        ChartMetric.HYDRATION -> bundle.stats.avgWaterMl?.let { it / 1000f }
        ChartMetric.ACTIVITY -> bundle.stats.avgActivityMin?.toFloat()
        ChartMetric.STRESS -> bundle.stats.avgStress
    }

    val suggestedQuestions = remember(bundle) { HealthTimelineEngine.buildSuggestedDoctorQuestions(bundle) }
    val mintColors = MaterialTheme.swadehColors

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header + Time Window Selector
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("Health Timeline", style = MaterialTheme.typography.headlineMedium)
                    Text(
                        "Daily habits, symptoms, observations, lab reports, and past visits connected for clearer doctor consultations.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    TimelineWindow.entries.forEachIndexed { idx, w ->
                        SegmentedButton(
                            selected = window == w,
                            onClick = {
                                window = w
                                selectedDateKey = null
                            },
                            shape = SegmentedButtonDefaults.itemShape(idx, TimelineWindow.entries.size),
                            modifier = Modifier.testTag("timeline_window_${w.name.lowercase()}")
                        ) {
                            Text(w.label, maxLines = 1)
                        }
                    }
                }
            }
        }

        // Honest Factual Coverage Summary Pills
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FactualStatPill(
                        label = "Daily Logs",
                        value = "${bundle.stats.daysWithDailyLog}",
                        sublabel = if (window == TimelineWindow.ALL) "recorded" else "of ${window.days} days",
                        accent = mintColors.mint,
                        modifier = Modifier.weight(1f)
                    )
                    FactualStatPill(
                        label = "Symptoms",
                        value = "${bundle.stats.symptomCount}",
                        sublabel = if (bundle.stats.highSeverityCount > 0) "${bundle.stats.highSeverityCount} rated 7+" else "in window",
                        accent = if (bundle.stats.highSeverityCount > 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                    FactualStatPill(
                        label = "Reports / Visits",
                        value = "${bundle.stats.reportCount} / ${bundle.stats.visitCount}",
                        sublabel = "${bundle.stats.verifiedReportCount} verified",
                        accent = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.weight(1f)
                    )
                }
                if (bundle.stats.sufficiencyReadyForBaseline) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FactualStatPill(
                            label = "Avg Sleep",
                            value = bundle.stats.avgSleepHours?.let { "${"%.1f".format(it)}h" } ?: "—",
                            sublabel = bundle.stats.sleepTrendDelta?.let { d ->
                                "${if (d >= 0) "+" else ""}${"%.1f".format(d)}h vs prior"
                            } ?: "${bundle.stats.daysWithDailyLog}d avg",
                            accent = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f)
                        )
                        FactualStatPill(
                            label = "Avg Water",
                            value = bundle.stats.avgWaterMl?.let { "${"%.1f".format(it / 1000f)}L" } ?: "—",
                            sublabel = bundle.stats.waterTrendDelta?.let { d ->
                                "${if (d >= 0) "+" else ""}${d.toInt()}ml vs prior"
                            } ?: "${bundle.stats.daysWithDailyLog}d avg",
                            accent = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.weight(1f)
                        )
                        FactualStatPill(
                            label = "Avg Move",
                            value = bundle.stats.avgActivityMin?.let { "${it}m" } ?: "—",
                            sublabel = bundle.stats.activityTrendDelta?.let { d ->
                                "${if (d >= 0) "+" else ""}${d.toInt()}m vs prior"
                            } ?: "${bundle.stats.daysWithDailyLog}d avg",
                            accent = mintColors.mint,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                if (bundle.moodCounts.isNotEmpty()) {
                    MoodDistributionStrip(moods = bundle.moodCounts)
                }
                if (bundle.stats.hasSampleData) {
                    DemoDataBadge(lang)
                }
            }
        }

        // Weekly & Monthly Connected Visualization Card (Now interactive in 7d AND 30d + Stress metric!)
        item {
            ClinicalCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = if (window == TimelineWindow.WEEKLY) "7-Day Habit & Symptom View" else "30-Day Habit & Symptom View",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Tap any day bar to inspect original entries",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ChartMetric.entries.forEach { m ->
                            FilterChip(
                                selected = selectedMetric == m,
                                onClick = { selectedMetric = m },
                                label = { Text(m.label) },
                                modifier = Modifier.testTag("timeline_metric_${m.name.lowercase()}")
                            )
                        }
                    }
                    ActivitySymptomOverlayChart(
                        points = bundle.chartPoints,
                        metric = selectedMetric,
                        selectedDateKey = selectedDateKey,
                        onSelectDate = { key ->
                            selectedDateKey = key
                            val existing = bundle.dayGroups.firstOrNull { it.dateKey == key }
                            if (existing != null) {
                                inspectedDayGroup = existing
                            } else {
                                onEditDayInTracker(key)
                            }
                        },
                        averageValue = avgForMetric
                    )

                    if (window != TimelineWindow.WEEKLY) {
                        Spacer(Modifier.height(4.dp))
                        Text("30-Day Check-In Calendar (tap a day to inspect or log)", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        MonthlyCalendarMatrix(
                            points = bundle.chartPoints,
                            selectedDateKey = selectedDateKey,
                            onSelectDate = { key ->
                                selectedDateKey = key
                                val existing = bundle.dayGroups.firstOrNull { it.dateKey == key }
                                if (existing != null) {
                                    inspectedDayGroup = existing
                                } else {
                                    onEditDayInTracker(key)
                                }
                            }
                        )
                    }
                }
            }
        }

        // Symptom Category Breakdown (tappable to inspect original entries!)
        if (bundle.categorySummaries.isNotEmpty()) {
            item {
                ClinicalCard {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Symptom Distribution", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            "Tap any category to inspect every original symptom record behind the count.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        SymptomCategoryBarChart(
                            summaries = bundle.categorySummaries,
                            onSelectCategory = { cat ->
                                inspectedPattern = TimelinePatternObservation(
                                    id = "cat_${cat.category.lowercase().replace(" ", "_")}",
                                    kind = PatternKind.SYMPTOM_RECURRENCE,
                                    title = "${cat.category} (${cat.count} record${if (cat.count == 1) "" else "s"})",
                                    detail = "Recorded across ${cat.distinctDates.size} date${if (cat.distinctDates.size == 1) "" else "s"}. Average intensity: ${"%.1f".format(cat.avgSeverity)}/10 (peak ${cat.peakSeverity}/10).",
                                    confidenceLabel = "Direct count of your recorded entries",
                                    correlationNote = "Tap any symptom entry below to inspect the related organ in 3D.",
                                    doctorQuestion = "I logged ${cat.category} ${cat.count} time${if (cat.count == 1) "" else "s"} in this period. Could we review the timing and possible causes?",
                                    linkedSymptomIds = cat.linkedSymptomIds,
                                    linkedDailyDates = cat.distinctDates
                                )
                            }
                        )
                    }
                }
            }
        }

        // Symptom Days vs Symptom-Free Days factual comparison (only shown when sufficient!)
        bundle.symptomDayComparison?.let { cmp ->
            item {
                SymptomVsClearDaysCard(comparison = cmp)
            }
        }

        // Sufficiency-Gated Observed Patterns (with Provenance Inspection!)
        item {
            SectionHeader(
                title = "Repeated Patterns",
                subtitle = "Shown only when sufficient logs exist • Tap to inspect originals"
            )
        }
        if (bundle.patterns.isEmpty()) {
            item {
                ClinicalCard(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text("Waiting for enough records", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        }
                        Text(
                            "To avoid misleading conclusions, SwaDeh AI never guesses patterns from sparse entries.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        bundle.readinessMessages.forEach { msg ->
                            Text("• $msg", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        } else {
            items(bundle.patterns, key = { it.id }) { p ->
                val isHighSev = p.kind == PatternKind.HIGH_SEVERITY
                Surface(
                    onClick = { inspectedPattern = p },
                    shape = RoundedCornerShape(20.dp),
                    color = if (isHighSev) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f) else mintColors.mintContainer.copy(alpha = 0.55f),
                    border = BorderStroke(
                        1.dp,
                        if (isHighSev) MaterialTheme.colorScheme.error.copy(alpha = 0.5f) else mintColors.mint.copy(alpha = 0.35f)
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("pattern_card_${p.id}")
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(
                                    if (isHighSev) Icons.Rounded.Warning else Icons.Rounded.Insights,
                                    contentDescription = null,
                                    tint = if (isHighSev) MaterialTheme.colorScheme.error else mintColors.mint,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    p.kind.label.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isHighSev) MaterialTheme.colorScheme.onErrorContainer else mintColors.onMintContainer
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
                            ) {
                                Text(
                                    p.confidenceLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Text(p.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(p.detail, style = MaterialTheme.typography.bodySmall)
                        Text(p.correlationNote, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            val totalRefs = p.linkedSymptomIds.size + p.linkedDailyDates.size + p.linkedReportIds.size + p.linkedVisitIds.size
                            Text(
                                "Inspect $totalRefs original record${if (totalRefs == 1) "" else "s"}",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isHighSev) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                            )
                            Icon(
                                Icons.Rounded.ChevronRight,
                                contentDescription = null,
                                tint = if (isHighSev) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        // Doctor Consultation Readiness & Handoff Card
        item {
            ClinicalCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Ready for a Doctor Consultation?", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        "Summary for ${window.label}: ${bundle.stats.symptomCount} symptoms (${bundle.stats.highSeverityCount} high-intensity), ${bundle.stats.verifiedReportCount} verified lab reports, and ${suggestedQuestions.size} suggested discussion question${if (suggestedQuestions.size == 1) "" else "s"}.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (suggestedQuestions.isNotEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("Top Questions to Bring:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                suggestedQuestions.take(2).forEach { q ->
                                    Text("• $q", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                val brief = HealthTimelineEngine.buildDoctorBriefText(bundle, resolvedToday)
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                clipboard?.setPrimaryClip(ClipData.newPlainText("SwaDeh Health Brief", brief))
                                Toast.makeText(context, "Consultation brief copied.", Toast.LENGTH_SHORT).show()
                            },
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp),
                            modifier = Modifier.weight(0.9f).height(48.dp).testTag("timeline_copy_brief_button")
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Copy", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = {
                                val brief = HealthTimelineEngine.buildDoctorBriefText(bundle, resolvedToday)
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, "SwaDeh AI Health Timeline (${window.label})")
                                    putExtra(Intent.EXTRA_TEXT, brief)
                                }
                                try {
                                    context.startActivity(Intent.createChooser(sendIntent, "Share timeline summary"))
                                } catch (_: Exception) {
                                    Toast.makeText(context, "No app available to share this summary.", Toast.LENGTH_SHORT).show()
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp),
                            modifier = Modifier.weight(0.9f).height(48.dp).testTag("timeline_share_brief_button")
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Share", maxLines = 1)
                        }
                        Button(
                            onClick = { onOpenDoctorReport(window) },
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp),
                            modifier = Modifier.weight(1.2f).height(48.dp).testTag("timeline_open_pdf_button")
                        ) {
                            Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Doctor PDF", maxLines = 1)
                        }
                    }
                }
            }
        }

        // Unified Chronological Timeline Feed + Search + Filter Chips
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = "Unified Timeline (${filteredGroups.size} days)",
                    subtitle = "Tap any day to inspect every original entry"
                )
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search symptoms, triggers, notes, reports…") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("timeline_search_input")
                )
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TimelineFilter.entries.forEach { f ->
                        FilterChip(
                            selected = filter == f,
                            onClick = { filter = f },
                            label = { Text(f.label) },
                            modifier = Modifier.testTag("timeline_filter_${f.name.lowercase()}")
                        )
                    }
                }
            }
        }

        if (filteredGroups.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.EditNote,
                    title = if (searchQuery.isNotBlank()) "No matching entries" else "No records in this filter",
                    body = if (searchQuery.isNotBlank()) "Try a different keyword or clear the search filter."
                    else "Log daily check-ins, record symptoms, add verified lab reports, or save consultation summaries to see them connected chronologically."
                )
            }
        } else {
            items(filteredGroups, key = { it.dateKey }) { group ->
                UnifiedDayCard(
                    group = group,
                    lang = lang,
                    onInspect = { inspectedDayGroup = group },
                    onDeleteSymptom = onDeleteSymptom
                )
            }
        }

        item {
            DisclaimerBanner(lang)
            Spacer(Modifier.height(10.dp))
        }
    }

    inspectedPattern?.let { pattern ->
        PatternProvenanceSheet(
            pattern = pattern,
            lang = lang,
            allSymptoms = symptoms,
            allDailyLogs = dailyLogs,
            allReports = reports,
            allVisits = doctorVisits,
            onOpenOrgan3D = onOpenOrgan3D,
            onEditDay = onEditDayInTracker,
            onOpenReports = onOpenReports,
            onDismiss = { inspectedPattern = null }
        )
    }

    inspectedDayGroup?.let { grp ->
        DayInspectorSheet(
            group = grp,
            lang = lang,
            onEditDay = onEditDayInTracker,
            onOpenOrgan3D = onOpenOrgan3D,
            onOpenReports = onOpenReports,
            onDeleteSymptom = { id ->
                onDeleteSymptom(id)
                inspectedDayGroup = null
            },
            onDismiss = { inspectedDayGroup = null }
        )
    }
}

@Composable
private fun UnifiedDayCard(
    group: TimelineDayGroup,
    lang: AppLanguage,
    onInspect: () -> Unit,
    onDeleteSymptom: (String) -> Unit
) {
    val mintColors = MaterialTheme.swadehColors
    ClinicalCard(
        onClick = onInspect,
        borderColor = if (group.hasEmergency) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outlineVariant,
        modifier = Modifier.testTag("timeline_day_card_${group.dateKey}")
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    group.hasEmergency -> MaterialTheme.colorScheme.error
                                    group.hasSymptom -> mintColors.warning
                                    group.hasReport -> MaterialTheme.colorScheme.tertiary
                                    group.hasVisit -> MaterialTheme.colorScheme.primary
                                    else -> mintColors.mint
                                }
                            )
                    )
                    Text(group.displayLabel, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                }
                Icon(Icons.Rounded.ChevronRight, contentDescription = "Inspect day details", tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            // Connected Daily Check-In Summary Strip
            group.dailyLog?.let { d ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = mintColors.mintContainer.copy(alpha = 0.4f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(horizontal = 10.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.WaterDrop, contentDescription = null, tint = mintColors.mint, modifier = Modifier.size(16.dp))
                            Text(
                                "Sleep ${"%.1f".format(d.sleepHours)}h • Water ${d.waterMl}ml • Move ${d.activityMinutes}m • Stress ${d.stressLevel}/5 • ${d.mood}",
                                style = MaterialTheme.typography.bodySmall,
                                color = mintColors.onMintContainer,
                                modifier = Modifier.weight(1f)
                            )
                            if (d.sampleData) DemoDataBadge(lang)
                        }
                        if (d.notes.isNotBlank()) {
                            Text("Note: ${d.notes}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                        } else if (d.mealsNote.isNotBlank()) {
                            Text("Meals: ${d.mealsNote}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                        }
                    }
                }
            }

            // Connected Symptoms on this date
            group.symptoms.forEach { s ->
                val organ = AnatomyCatalog.findById(s.organId)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("${s.category} • ${organ.name.get(lang)}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = if (s.emergencyFlag || s.severity >= 7) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    "${s.severity}/10",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (s.emergencyFlag || s.severity >= 7) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(s.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                        if (s.triggers.isNotBlank() || s.observations.isNotBlank()) {
                            val hint = listOfNotNull(
                                s.triggers.takeIf { it.isNotBlank() }?.let { "Trigger: $it" },
                                s.observations.takeIf { it.isNotBlank() }?.let { "Obs: $it" }
                            ).joinToString(" • ")
                            Text(hint, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, maxLines = 1)
                        }
                    }
                    IconButton(onClick = { onDeleteSymptom(s.id) }) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete symptom record", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                    }
                }
            }

            // Connected Lab Reports on this date
            group.reports.forEach { r ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Assignment, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(16.dp))
                    Text(
                        "Report: ${r.title}" + if (r.userVerified) " (Verified)" else "",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                }
            }

            // Connected Past Doctor Visits on this date
            group.visits.forEach { v ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.MedicalInformation, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                    Text(
                        "Consultation: ${v.title} — ${v.chiefConcern}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
