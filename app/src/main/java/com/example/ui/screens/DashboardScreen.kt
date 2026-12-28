package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.AddTask
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.FamilyRestroom
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AnatomyCatalog
import com.example.data.AnatomyGuidanceCatalog
import com.example.data.AppLanguage
import com.example.data.AppStrings
import com.example.data.DailyHealthLog
import com.example.data.HealthProfile
import com.example.data.LearningProgress
import com.example.data.MedicalReport
import com.example.data.Reminder
import com.example.data.SymptomLog
import com.example.ui.components.ActivityRingMetric
import com.example.ui.components.ClinicalCard
import com.example.ui.components.ConcentricActivityRings
import com.example.ui.components.DayCheckInItem
import com.example.ui.components.DemoDataBadge
import com.example.ui.components.DisclaimerBanner
import com.example.ui.components.QuickActionTile
import com.example.ui.components.RoundedWellnessBarChart
import com.example.ui.components.SectionHeader
import com.example.ui.components.WeeklyCheckInStrip
import com.example.ui.theme.swadehColors
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun DashboardScreen(
    lang: AppLanguage,
    todayKey: String,
    profile: HealthProfile?,
    symptoms: List<SymptomLog>,
    dailyLogs: List<DailyHealthLog>,
    reports: List<MedicalReport>,
    learningProgress: List<LearningProgress>,
    reminders: List<Reminder>,
    onNavigateTo: (String) -> Unit,
    onLoadDemoData: () -> Unit
) {
    val context = LocalContext.current
    val todayLog = dailyLogs.firstOrNull { it.dateKey == todayKey }
    val waterGoal = (profile?.waterGoalMl ?: 2500L).coerceAtLeast(500L)
    val sleepGoal = (profile?.sleepGoalHours ?: 7.5).coerceAtLeast(3.0)
    val activityGoal = (profile?.activityGoalMin ?: 40L).coerceAtLeast(5L)

    val waterProgress = ((todayLog?.waterMl ?: 0L).toFloat() / waterGoal.toFloat()).coerceIn(0f, 1f)
    val sleepProgress = ((todayLog?.sleepHours ?: 0.0) / sleepGoal).toFloat().coerceIn(0f, 1f)
    val activityProgress = ((todayLog?.activityMinutes ?: 0L).toFloat() / activityGoal.toFloat()).coerceIn(0f, 1f)

    val completedLessons = learningProgress.count { it.lessonCompleted }
    val totalOrgans = AnatomyCatalog.organs.size
    val firstName = profile?.displayName?.substringBefore(" ")?.takeIf { it.isNotBlank() } ?: "there"
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_home_anatomy_hero_1798398692404)
    } else null

    // Build 7-day weekly check-in strip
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

    val recentLogs = remember(dailyLogs) { dailyLogs.take(7).reversed() }
    val avgSleep = remember(recentLogs) {
        if (recentLogs.isEmpty()) 0f else (recentLogs.map { it.sleepHours }.average()).toFloat()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // 1. Friendly Greeting + Wellness+-style Search/Ask Pill
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Good day, $firstName",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = com.example.data.FamilyNutritionStrings.corePrinciple.get(lang),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_search_ai_pill")
                        .clickable { onNavigateTo("ai_companion") }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Ask AI Guide about your body or reports…",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Rounded.Mic,
                                contentDescription = "Voice health question",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        // 2. Rich Studio Anatomy Hero Card ("Explore My Body")
        item {
            val flaggedCount = symptoms.map { it.organId.ifBlank { it.bodyPartId }.lowercase() }.filter { it.isNotBlank() }.toSet().size
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigateTo("anatomy") },
                shape = RoundedCornerShape(26.dp),
                color = Color(0xFF0B1628),
                border = BorderStroke(1.dp, Color(0xFF38BDF8).copy(alpha = 0.25f))
            ) {
                Box(modifier = Modifier.fillMaxWidth().height(216.dp)) {
                    AsyncImage(
                        model = R.drawable.img_home_anatomy_hero_1798398692404,
                        contentDescription = "Interactive 3D human anatomy preview",
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    // Subtle left-side scrim for crisp white copy while leaving the full glowing anatomy vibrant on the right
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    0f to Color(0xFF091322).copy(alpha = 0.90f),
                                    0.52f to Color(0xFF0B182C).copy(alpha = 0.65f),
                                    0.80f to Color.Transparent
                                )
                            )
                    )
                    Column(
                        modifier = Modifier.fillMaxSize().padding(18.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(0.64f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = Color(0xFF10B981).copy(alpha = 0.22f),
                                border = BorderStroke(1.dp, Color(0xFF34D399).copy(alpha = 0.50f))
                            ) {
                                Text(
                                    text = AnatomyGuidanceCatalog.homeHeroBadge.get(lang),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF6EE7B7),
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                )
                            }
                            Text(
                                text = AnatomyGuidanceCatalog.homeHeroTitle.get(lang),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = AnatomyGuidanceCatalog.homeHeroSubtitle.get(lang),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFCBD5E1),
                                maxLines = 3
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { onNavigateTo("anatomy") },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF1D72F3),
                                    contentColor = Color.White
                                ),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                                modifier = Modifier.height(48.dp).testTag("hero_explore_3d_button")
                            ) {
                                Icon(Icons.Rounded.AccessibilityNew, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(7.dp))
                                Text(AppStrings.quickExplore.get(lang), fontWeight = FontWeight.SemiBold, maxLines = 1)
                            }
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = Color.White.copy(alpha = 0.12f)
                            ) {
                                Text(
                                    text = if (flaggedCount > 0) "$flaggedCount logged" else AnatomyGuidanceCatalog.homeHeroMeta.get(lang),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (flaggedCount > 0) Color(0xFFFCD34D) else Color(0xFFBAE6FD),
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Optional Onboarding Card when user has no records yet
        if (symptoms.isEmpty() && dailyLogs.isEmpty() && reports.isEmpty()) {
            item {
                ClinicalCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.48f)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Want to preview with sample data?",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "You can load clearly labeled synthetic DEMONSTRATION DATA to explore weekly charts, insights, and the Doctor PDF — or simply start logging your own day.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        OutlinedButton(
                            onClick = onLoadDemoData,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.height(48.dp).testTag("load_demo_data_button")
                        ) {
                            Text("Load Demonstration Data")
                        }
                    }
                }
            }
        }

        // 3. What can I do today? — Clear 2×2 Quick Actions
        item {
            SectionHeader(title = "Quick Actions", subtitle = "Tap any card to begin")
            Spacer(Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    QuickActionTile(
                        title = AppStrings.quickSymptom.get(lang),
                        subtitle = "Guided check-in",
                        icon = Icons.Rounded.EditNote,
                        tint = MaterialTheme.colorScheme.primary,
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        onClick = { onNavigateTo("symptoms") },
                        testTag = "qa_record_symptom",
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionTile(
                        title = AppStrings.quickLog.get(lang),
                        subtitle = "Water, sleep, steps",
                        icon = Icons.Rounded.AddTask,
                        tint = MaterialTheme.swadehColors.mint,
                        containerColor = MaterialTheme.swadehColors.mintContainer,
                        onClick = { onNavigateTo("tracker") },
                        testTag = "qa_log_activity",
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    QuickActionTile(
                        title = AppStrings.quickUpload.get(lang),
                        subtitle = "Explain lab report",
                        icon = Icons.Rounded.Description,
                        tint = MaterialTheme.colorScheme.secondary,
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        onClick = { onNavigateTo("reports") },
                        testTag = "qa_upload_report",
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionTile(
                        title = AppStrings.quickDoctorPdf.get(lang),
                        subtitle = "Prepare visit PDF",
                        icon = Icons.Rounded.PictureAsPdf,
                        tint = MaterialTheme.swadehColors.warning,
                        containerColor = MaterialTheme.swadehColors.warningContainer,
                        onClick = { onNavigateTo("doctor_report") },
                        testTag = "qa_doctor_report",
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    QuickActionTile(
                        title = AppStrings.navNutrition.get(lang),
                        subtitle = "Dal, chana, meal log",
                        icon = Icons.Rounded.Restaurant,
                        tint = MaterialTheme.swadehColors.mint,
                        containerColor = MaterialTheme.swadehColors.mintContainer,
                        onClick = { onNavigateTo("nutrition") },
                        testTag = "qa_nutrition",
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionTile(
                        title = AppStrings.navFamily.get(lang),
                        subtitle = "Kids, adults & elders",
                        icon = Icons.Rounded.FamilyRestroom,
                        tint = MaterialTheme.colorScheme.primary,
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        onClick = { onNavigateTo("family") },
                        testTag = "qa_family",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 4. Today's Activity — HealthSync Concentric Rings (NO fake health score!)
        item {
            SectionHeader(
                title = "Today's Activity",
                subtitle = "Progress toward your personal daily goals",
                actionLabel = "Log today",
                onAction = { onNavigateTo("tracker") }
            )
            Spacer(Modifier.height(10.dp))
            ClinicalCard {
                ConcentricActivityRings(
                    metrics = listOf(
                        ActivityRingMetric(
                            label = "Water",
                            valueText = "${todayLog?.waterMl ?: 0} ml",
                            goalText = "/ ${waterGoal}ml",
                            progress = waterProgress,
                            color = MaterialTheme.colorScheme.primary
                        ),
                        ActivityRingMetric(
                            label = "Sleep",
                            valueText = "${"%.1f".format(todayLog?.sleepHours ?: 0.0)} h",
                            goalText = "/ ${"%.1f".format(sleepGoal)}h",
                            progress = sleepProgress,
                            color = MaterialTheme.colorScheme.secondary
                        ),
                        ActivityRingMetric(
                            label = "Move",
                            valueText = "${todayLog?.activityMinutes ?: 0} m",
                            goalText = "/ ${activityGoal}m",
                            progress = activityProgress,
                            color = MaterialTheme.swadehColors.warning
                        )
                    ),
                    centerTitle = if (todayLog != null) "Logged" else "Start",
                    centerSubtitle = "Daily Goals",
                    modifier = Modifier.padding(18.dp)
                )
            }
        }

        // 5. Weekly Check-In Strip (Alma) + Small Meaningful Sleep Chart (Wellness+)
        item {
            SectionHeader(
                title = "This Week",
                actionLabel = "Open Tracker",
                onAction = { onNavigateTo("tracker") }
            )
            Spacer(Modifier.height(8.dp))
            ClinicalCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    WeeklyCheckInStrip(
                        items = weekItems,
                        onDayClick = { onNavigateTo("tracker") }
                    )
                    if (recentLogs.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                "Sleep Trend (hours)",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            RoundedWellnessBarChart(
                                values = recentLogs.map { it.sleepHours.toFloat() },
                                labels = recentLogs.map { it.dateKey.takeLast(2) },
                                maxVal = 10f,
                                barColor = MaterialTheme.colorScheme.primary,
                                badgeText = "Avg ${"%.1f".format(avgSleep)} hrs",
                                averageValue = avgSleep,
                                chartHeight = 112.dp
                            )
                        }
                    }
                }
            }
        }

        // 6. What have I recorded? — Recent Symptoms + Reminders + Reports
        item {
            SectionHeader(
                title = "Recent Symptoms",
                actionLabel = "Timeline",
                onAction = { onNavigateTo("timeline") }
            )
            Spacer(Modifier.height(8.dp))
            if (symptoms.isEmpty()) {
                ClinicalCard(onClick = { onNavigateTo("symptoms") }) {
                    Text(
                        "No symptom notes yet. Tap here anytime you want to record how you feel.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    symptoms.take(2).forEach { s ->
                        ClinicalCard(onClick = { onNavigateTo("timeline") }) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "${s.category} • ${AnatomyCatalog.findById(s.organId).name.get(lang)}",
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = if (s.emergencyFlag) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primaryContainer
                                    ) {
                                        Text(
                                            "${s.severity}/10",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (s.emergencyFlag) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                                Text(s.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text(s.startedDate, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    if (s.sampleData) DemoDataBadge(lang)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Reports & Active Reminders compact row
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                ClinicalCard(onClick = { onNavigateTo("reports") }, modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Rounded.Description, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(22.dp))
                        Text("${reports.size} Reports", style = MaterialTheme.typography.titleMedium)
                        Text(
                            reports.firstOrNull()?.title?.take(24) ?: "Add lab report",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }
                ClinicalCard(onClick = { onNavigateTo("settings") }, modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = MaterialTheme.swadehColors.mint, modifier = Modifier.size(22.dp))
                        Text("${reminders.count { it.enabled }} Reminders", style = MaterialTheme.typography.titleMedium)
                        Text(
                            reminders.firstOrNull { it.enabled }?.timeLabel ?: "Set daily cue",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // 7. What can I learn?
        item {
            ClinicalCard(onClick = { onNavigateTo("learning") }) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.swadehColors.mintContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.School, contentDescription = null, tint = MaterialTheme.swadehColors.mint)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("What can I learn?", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "$completedLessons of $totalOrgans simple organ lessons done",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "${(completedLessons * 100 / totalOrgans)}%",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    LinearProgressIndicator(
                        progress = { completedLessons.toFloat() / totalOrgans.toFloat() },
                        color = MaterialTheme.swadehColors.mint,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(999.dp))
                    )
                }
            }
        }

        // 8. Where can I get help?
        item {
            ClinicalCard(
                containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        AppStrings.whereToGetHelp.get(lang),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Text(
                        "Find real hospitals, clinics, and pharmacies in Maps — or dial emergency care directly.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { onNavigateTo("finder") },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Rounded.LocalHospital, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Find Care")
                        }
                        Button(
                            onClick = {
                                try {
                                    context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:112")))
                                } catch (_: Exception) {
                                    Toast.makeText(context, "Please dial 112 using your phone app.", Toast.LENGTH_SHORT).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("112")
                        }
                    }
                }
            }
        }

        item {
            DisclaimerBanner(lang = lang)
            Spacer(Modifier.height(10.dp))
        }
    }
}
