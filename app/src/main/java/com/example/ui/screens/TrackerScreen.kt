package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.DailyHealthLog
import com.example.ui.components.ClinicalCard
import com.example.ui.components.DayCheckInItem
import com.example.ui.components.DemoDataBadge
import com.example.ui.components.DisclaimerBanner
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ExpandableInfoSection
import com.example.ui.components.RoundedWellnessBarChart
import com.example.ui.components.SectionHeader
import com.example.ui.components.WeeklyCheckInStrip
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun TrackerScreen(
    lang: AppLanguage,
    todayKey: String,
    dailyLogs: List<DailyHealthLog>,
    initialDateKey: String? = null,
    onOpenTimeline: () -> Unit = {},
    onSaveDailyLog: (
        dateKey: String,
        waterMl: Long,
        sleepHours: Double,
        activityMinutes: Long,
        mealsNote: String,
        stressLevel: Long,
        mood: String,
        energyLevel: Long,
        notes: String
    ) -> Unit
) {
    var dateKey by remember(initialDateKey, todayKey) { mutableStateOf(initialDateKey?.ifBlank { todayKey } ?: todayKey) }
    val existingForDate = remember(dailyLogs, dateKey) { dailyLogs.firstOrNull { it.dateKey == dateKey } }

    var waterMl by remember(dateKey, existingForDate) { mutableIntStateOf((existingForDate?.waterMl ?: 1500L).toInt()) }
    var sleepHours by remember(dateKey, existingForDate) { mutableFloatStateOf((existingForDate?.sleepHours ?: 7.0).toFloat()) }
    var activityMin by remember(dateKey, existingForDate) { mutableIntStateOf((existingForDate?.activityMinutes ?: 30L).toInt()) }
    var stressLevel by remember(dateKey, existingForDate) { mutableFloatStateOf((existingForDate?.stressLevel ?: 2L).toFloat()) }
    var energyLevel by remember(dateKey, existingForDate) { mutableFloatStateOf((existingForDate?.energyLevel ?: 3L).toFloat()) }
    var mood by remember(dateKey, existingForDate) { mutableStateOf(existingForDate?.mood ?: "Calm") }
    var mealsNote by remember(dateKey, existingForDate) { mutableStateOf(existingForDate?.mealsNote.orEmpty()) }
    var notes by remember(dateKey, existingForDate) { mutableStateOf(existingForDate?.notes.orEmpty()) }
    var showNotesSection by remember { mutableStateOf(false) }

    var chartWindow by remember { mutableIntStateOf(0) } // 0 = 7 Days, 1 = 30 Days
    val chartLogs = remember(dailyLogs, chartWindow) {
        dailyLogs.take(if (chartWindow == 0) 7 else 30).reversed()
    }

    val weekItems = remember(dailyLogs, todayKey) {
        val logDates = dailyLogs.map { it.dateKey }.toSet()
        val sdfKey = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val sdfDay = SimpleDateFormat("EEEEE", Locale.US)
        val sdfNum = SimpleDateFormat("d", Locale.US)
        val cal = Calendar.getInstance()
        (6 downTo 0).map { offset ->
            val c = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -offset) }
            val key = sdfKey.format(c.time)
            DayCheckInItem(
                dayLetter = sdfDay.format(c.time),
                dateLabel = sdfNum.format(c.time),
                hasActivity = key in logDates,
                isToday = key == todayKey
            )
        }
    }

    val avgSleep = remember(chartLogs) {
        if (chartLogs.isEmpty()) 0f else chartLogs.map { it.sleepHours }.average().toFloat()
    }
    val avgWaterL = remember(chartLogs) {
        if (chartLogs.isEmpty()) 0f else chartLogs.map { it.waterMl / 1000f }.average().toFloat()
    }

    val moods = listOf("Calm", "Energetic", "Balanced", "Tired", "Stressed", "Unwell")

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header + Weekly Check-In Strip (Alma)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("Daily Health Tracker", style = MaterialTheme.typography.headlineMedium)
                    Text(
                        "Simple daily habits — editable anytime.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                ClinicalCard {
                    WeeklyCheckInStrip(
                        items = weekItems,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp)
                    )
                }
            }
        }

        // Fast Daily Logging Form
        item {
            ClinicalCard {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Log for $dateKey", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        if (dateKey != todayKey) {
                            OutlinedButton(
                                onClick = { dateKey = todayKey },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.height(48.dp)
                            ) { Text("Today") }
                        }
                    }

                    // Water intake quick buttons
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Water Drunk", style = MaterialTheme.typography.titleSmall)
                            Text("$waterMl ml", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(-250, 250, 500).forEach { delta ->
                                OutlinedButton(
                                    onClick = { waterMl = (waterMl + delta).coerceIn(0, 10000) },
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                    modifier = Modifier.weight(1f).height(48.dp)
                                ) {
                                    Text(if (delta > 0) "+${delta}ml" else "${delta}ml")
                                }
                            }
                        }
                    }

                    // Sleep duration slider
                    Column {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Sleep", style = MaterialTheme.typography.titleSmall)
                            Text("${"%.1f".format(sleepHours)} hrs", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        }
                        Slider(value = sleepHours, onValueChange = { sleepHours = it }, valueRange = 0f..14f, steps = 27)
                    }

                    // Physical activity slider
                    Column {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Movement / Walking", style = MaterialTheme.typography.titleSmall)
                            Text("$activityMin min", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                        }
                        Slider(value = activityMin.toFloat(), onValueChange = { activityMin = it.roundToInt() }, valueRange = 0f..180f)
                    }

                    // Mood chips
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("How is your mood?", style = MaterialTheme.typography.titleSmall)
                        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            moods.forEach { m ->
                                FilterChip(selected = mood == m, onClick = { mood = m }, label = { Text(m) })
                            }
                        }
                    }

                    // Progressive Disclosure for Stress, Energy, Meals & Notes
                    ExpandableInfoSection(
                        title = "More details (stress, energy, meals, notes)",
                        expanded = showNotesSection,
                        onToggle = { showNotesSection = !showNotesSection }
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedTextField(
                                value = dateKey,
                                onValueChange = { dateKey = it },
                                label = { Text("Date (YYYY-MM-DD)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Stress: ${stressLevel.roundToInt()}/5", style = MaterialTheme.typography.labelLarge)
                                    Slider(value = stressLevel, onValueChange = { stressLevel = it }, valueRange = 1f..5f, steps = 3)
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Energy: ${energyLevel.roundToInt()}/5", style = MaterialTheme.typography.labelLarge)
                                    Slider(value = energyLevel, onValueChange = { energyLevel = it }, valueRange = 1f..5f, steps = 3)
                                }
                            }
                            OutlinedTextField(
                                value = mealsNote,
                                onValueChange = { mealsNote = it },
                                label = { Text("Meals note (optional)") },
                                maxLines = 2,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = notes,
                                onValueChange = { notes = it },
                                label = { Text("Personal note (optional)") },
                                maxLines = 2,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    Button(
                        onClick = {
                            onSaveDailyLog(
                                dateKey.trim(),
                                waterMl.toLong(),
                                (sleepHours * 10).roundToInt() / 10.0,
                                activityMin.toLong(),
                                mealsNote,
                                stressLevel.roundToInt().toLong(),
                                mood,
                                energyLevel.roundToInt().toLong(),
                                notes
                            )
                        },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().height(54.dp).testTag("save_daily_log_button")
                    ) {
                        Text("Save Daily Check-In")
                    }
                }
            }
        }

        // Wellness+-inspired Rounded Bar Charts (7-Day & 30-Day) + Unified Timeline Link
        item {
            SectionHeader(
                title = "Your Trends",
                actionLabel = "Full Timeline",
                onAction = onOpenTimeline
            )
            Spacer(Modifier.height(8.dp))
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(selected = chartWindow == 0, onClick = { chartWindow = 0 }, shape = SegmentedButtonDefaults.itemShape(0, 2)) { Text("7 Days") }
                SegmentedButton(selected = chartWindow == 1, onClick = { chartWindow = 1 }, shape = SegmentedButtonDefaults.itemShape(1, 2)) { Text("30 Days") }
            }
            Spacer(Modifier.height(10.dp))
            if (chartLogs.isEmpty()) {
                EmptyStateCard(
                    icon = Icons.Rounded.TrackChanges,
                    title = "No trends yet",
                    body = "Save your first daily check-in above to see sleep, hydration, and movement charts."
                )
            } else {
                val avgActivity = remember(chartLogs) {
                    if (chartLogs.isEmpty()) 0f else chartLogs.map { it.activityMinutes }.average().toFloat()
                }
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    ClinicalCard {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Sleep Duration (Hours)", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                            RoundedWellnessBarChart(
                                values = chartLogs.map { it.sleepHours.toFloat() },
                                labels = if (chartLogs.size <= 7) chartLogs.map { it.dateKey.takeLast(5) } else listOf(chartLogs.first().dateKey.takeLast(5), chartLogs[chartLogs.size / 2].dateKey.takeLast(5), chartLogs.last().dateKey.takeLast(5)),
                                maxVal = 10f,
                                barColor = MaterialTheme.colorScheme.primary,
                                badgeText = "Avg ${"%.1f".format(avgSleep)} hrs",
                                averageValue = avgSleep
                            )
                        }
                    }
                    ClinicalCard {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Hydration (Liters)", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.secondary)
                            RoundedWellnessBarChart(
                                values = chartLogs.map { it.waterMl / 1000f },
                                labels = if (chartLogs.size <= 7) chartLogs.map { it.dateKey.takeLast(5) } else listOf(chartLogs.first().dateKey.takeLast(5), chartLogs[chartLogs.size / 2].dateKey.takeLast(5), chartLogs.last().dateKey.takeLast(5)),
                                maxVal = 3.5f,
                                barColor = MaterialTheme.colorScheme.secondary,
                                badgeText = "Avg ${"%.1f".format(avgWaterL)} L",
                                averageValue = avgWaterL
                            )
                        }
                    }
                    ClinicalCard {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Movement / Walking (Minutes)", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.tertiary)
                            RoundedWellnessBarChart(
                                values = chartLogs.map { it.activityMinutes.toFloat() },
                                labels = if (chartLogs.size <= 7) chartLogs.map { it.dateKey.takeLast(5) } else listOf(chartLogs.first().dateKey.takeLast(5), chartLogs[chartLogs.size / 2].dateKey.takeLast(5), chartLogs.last().dateKey.takeLast(5)),
                                maxVal = 90f,
                                barColor = MaterialTheme.colorScheme.tertiary,
                                badgeText = "Avg ${avgActivity.toInt()} min",
                                averageValue = avgActivity
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = onOpenTimeline,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("tracker_open_timeline_button")
                    ) {
                        Icon(Icons.Rounded.Timeline, contentDescription = null)
                        Spacer(Modifier.padding(horizontal = 4.dp))
                        Text("Open Unified Timeline & Patterns")
                    }
                }
            }
        }

        // Logged History (tap any row to edit!)
        if (dailyLogs.isNotEmpty()) {
            item { SectionHeader(title = "Past Days", subtitle = "Tap any day to edit it") }
            items(dailyLogs.size) { idx ->
                val d = dailyLogs[idx]
                ClinicalCard(onClick = {
                    dateKey = d.dateKey
                    waterMl = d.waterMl.toInt()
                    sleepHours = d.sleepHours.toFloat()
                    activityMin = d.activityMinutes.toInt()
                    stressLevel = d.stressLevel.toFloat()
                    energyLevel = d.energyLevel.toFloat()
                    mood = d.mood
                    mealsNote = d.mealsNote
                    notes = d.notes
                }) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(d.dateKey, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                if (d.sampleData) DemoDataBadge(lang)
                                Text(d.mood, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                        Text(
                            "Water ${d.waterMl}ml • Sleep ${"%.1f".format(d.sleepHours)}h • Activity ${d.activityMinutes}m",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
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
