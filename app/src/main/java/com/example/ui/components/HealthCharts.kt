package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.core.ChartDayPoint
import com.example.core.MoodCount
import com.example.core.SymptomCategorySummary
import com.example.core.SymptomDayComparison
import com.example.ui.theme.swadehColors

enum class ChartMetric(val label: String, val unit: String, val maxVal: Float) {
    SLEEP("Sleep", "hrs", 10f),
    HYDRATION("Water", "L", 3.5f),
    ACTIVITY("Movement", "min", 90f),
    STRESS("Stress", "/5", 5f)
}

/**
 * Connected activity + symptom overlay bar chart for 7-day and 30-day windows.
 * Supports tapping any day column in BOTH 7-day and 30-day modes.
 */
@Composable
fun ActivitySymptomOverlayChart(
    points: List<ChartDayPoint>,
    metric: ChartMetric,
    selectedDateKey: String? = null,
    onSelectDate: ((String) -> Unit)? = null,
    averageValue: Float? = null,
    chartHeight: Dp = 148.dp,
    modifier: Modifier = Modifier
) {
    val barColor = when (metric) {
        ChartMetric.SLEEP -> MaterialTheme.colorScheme.primary
        ChartMetric.HYDRATION -> MaterialTheme.colorScheme.secondary
        ChartMetric.ACTIVITY -> MaterialTheme.swadehColors.mint
        ChartMetric.STRESS -> MaterialTheme.swadehColors.warning
    }
    val trackColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
    val symptomColor = MaterialTheme.colorScheme.error
    val mildSymptomColor = MaterialTheme.swadehColors.warning
    val reportColor = MaterialTheme.colorScheme.tertiary
    val visitColor = MaterialTheme.colorScheme.primary
    val dashedColor = MaterialTheme.colorScheme.outline
    val highlightColor = barColor.copy(alpha = 0.2f)

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Legend strip + factual average badge when baseline sufficiency met
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LegendDot(barColor, "${metric.label} (${metric.unit})")
                LegendDot(mildSymptomColor, "Symptom")
                LegendDot(symptomColor, "High (7+)")
                if (points.any { it.hasReport }) {
                    LegendDot(reportColor, "Report")
                }
                if (points.any { it.hasVisit }) {
                    LegendDot(visitColor, "Visit")
                }
            }
            if (averageValue != null && averageValue > 0f) {
                val avgText = when (metric) {
                    ChartMetric.ACTIVITY -> "Avg ${averageValue.toInt()}m"
                    ChartMetric.STRESS -> "Avg ${"%.1f".format(averageValue)}/5"
                    else -> "Avg ${"%.1f".format(averageValue)}${metric.unit}"
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = barColor.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = avgText,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = barColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }

        Box(modifier = Modifier.fillMaxWidth().height(chartHeight)) {
            Canvas(
                modifier = Modifier
                    .matchParentSize()
                    .then(
                        if (onSelectDate != null && points.isNotEmpty()) {
                            Modifier.pointerInput(points) {
                                detectTapGestures { offset ->
                                    if (size.width > 0) {
                                        val idx = ((offset.x / size.width.toFloat()) * points.size)
                                            .toInt()
                                            .coerceIn(0, points.lastIndex)
                                        onSelectDate(points[idx].dateKey)
                                    }
                                }
                            }
                        } else Modifier
                    )
                    .semantics {
                        val logged = points.count { it.hasDailyLog }
                        val symDays = points.count { it.symptomCount > 0 }
                        contentDescription = "${metric.label} chart over ${points.size} days: $logged days logged, $symDays days with symptoms."
                    }
            ) {
                if (points.isEmpty()) return@Canvas
                val count = points.size
                val topReserve = 22.dp.toPx()
                val usableH = (size.height - topReserve).coerceAtLeast(24f)
                val slotW = size.width / count
                val barW = (slotW * (if (count <= 7) 0.56f else 0.72f))
                    .coerceIn(4.dp.toPx(), 30.dp.toPx())
                val radius = CornerRadius(barW / 2f, barW / 2f)

                points.forEachIndexed { idx, pt ->
                    val x = idx * slotW + (slotW - barW) / 2f
                    if (pt.dateKey == selectedDateKey) {
                        drawRoundRect(
                            color = highlightColor,
                            topLeft = Offset(idx * slotW + 1f, 0f),
                            size = Size((slotW - 2f).coerceAtLeast(2f), size.height),
                            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                        )
                    }
                    // Track bar
                    drawRoundRect(
                        color = trackColor,
                        topLeft = Offset(x, topReserve),
                        size = Size(barW, usableH),
                        cornerRadius = radius
                    )
                    // Data value bar
                    val rawVal = when (metric) {
                        ChartMetric.SLEEP -> pt.sleepHours
                        ChartMetric.HYDRATION -> pt.waterLiters
                        ChartMetric.ACTIVITY -> pt.activityMinutes
                        ChartMetric.STRESS -> pt.stressLevel
                    }
                    if (rawVal > 0f) {
                        val ratio = (rawVal / metric.maxVal).coerceIn(0.06f, 1f)
                        val h = usableH * ratio
                        drawRoundRect(
                            color = barColor,
                            topLeft = Offset(x, topReserve + usableH - h),
                            size = Size(barW, h),
                            cornerRadius = radius
                        )
                    }
                    // Overlay markers at top lane
                    val cx = idx * slotW + slotW / 2f
                    if (pt.symptomCount > 0) {
                        val dotColor = if (pt.maxSymptomSeverity >= 7) symptomColor else mildSymptomColor
                        drawCircle(
                            color = dotColor,
                            radius = (if (count <= 7) 4.5.dp else 3.dp).toPx(),
                            center = Offset(cx, 8.dp.toPx())
                        )
                    } else if (pt.hasReport) {
                        drawCircle(
                            color = reportColor,
                            radius = (if (count <= 7) 3.5.dp else 2.5.dp).toPx(),
                            center = Offset(cx, 8.dp.toPx())
                        )
                    } else if (pt.hasVisit) {
                        drawCircle(
                            color = visitColor,
                            radius = (if (count <= 7) 3.5.dp else 2.5.dp).toPx(),
                            center = Offset(cx, 8.dp.toPx())
                        )
                    }
                }

                // Average reference dashed line (only when baseline sufficiency met)
                if (averageValue != null && averageValue > 0f) {
                    val avgY = topReserve + usableH - (usableH * (averageValue / metric.maxVal).coerceIn(0.05f, 0.95f))
                    val dashW = 7.dp.toPx()
                    val gapW = 5.dp.toPx()
                    var cx = 0f
                    while (cx < size.width) {
                        drawLine(
                            color = dashedColor.copy(alpha = 0.8f),
                            start = Offset(cx, avgY),
                            end = Offset((cx + dashW).coerceAtMost(size.width), avgY),
                            strokeWidth = 1.4.dp.toPx()
                        )
                        cx += dashW + gapW
                    }
                }
            }

            // Accessible explicit touch targets row for 7-day mode
            if (points.size <= 7 && onSelectDate != null) {
                Row(modifier = Modifier.matchParentSize()) {
                    points.forEach { pt ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(chartHeight)
                                .clickable { onSelectDate(pt.dateKey) }
                                .testTag("chart_day_${pt.dateKey}")
                        )
                    }
                }
            }
        }

        // X-axis labels
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            if (points.size <= 7) {
                points.forEach { pt ->
                    Text(
                        text = pt.shortLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (pt.dateKey == selectedDateKey) FontWeight.Bold else FontWeight.Normal,
                        color = if (pt.dateKey == selectedDateKey) barColor else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                }
            } else {
                val ticks = listOf(0, 7, 14, 21, points.lastIndex).distinct().filter { it in points.indices }
                ticks.forEach { idx ->
                    Text(
                        text = points[idx].dateKey.takeLast(5),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

/**
 * 30-day visual activity, symptom, report & visit calendar matrix.
 */
@Composable
fun MonthlyCalendarMatrix(
    points: List<ChartDayPoint>,
    selectedDateKey: String? = null,
    onSelectDate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val mintColors = MaterialTheme.swadehColors
    val cols = 6
    val rows = points.chunked(cols)

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        rows.forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                rowItems.forEach { pt ->
                    val isSelected = pt.dateKey == selectedDateKey
                    Surface(
                        onClick = { onSelectDate(pt.dateKey) },
                        shape = RoundedCornerShape(10.dp),
                        color = when {
                            pt.symptomCount > 0 && pt.maxSymptomSeverity >= 7 -> MaterialTheme.colorScheme.errorContainer
                            pt.hasDailyLog -> mintColors.mintContainer.copy(alpha = 0.78f)
                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                        },
                        border = if (isSelected) {
                            BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                        } else {
                            BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                        },
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1.1f)
                            .testTag("calendar_cell_${pt.dateKey}")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = pt.shortLabel,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (pt.hasDailyLog || pt.symptomCount > 0 || pt.hasReport || pt.hasVisit) FontWeight.Bold else FontWeight.Normal,
                                color = when {
                                    pt.symptomCount > 0 && pt.maxSymptomSeverity >= 7 -> MaterialTheme.colorScheme.onErrorContainer
                                    pt.hasDailyLog -> mintColors.onMintContainer
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                            if (pt.symptomCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(4.dp)
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (pt.maxSymptomSeverity >= 7) MaterialTheme.colorScheme.error
                                            else mintColors.warning
                                        )
                                )
                            }
                            if (pt.hasReport || pt.hasVisit) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(4.dp)
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(if (pt.hasReport) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary)
                                )
                            }
                        }
                    }
                }
                repeat(cols - rowItems.size) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            LegendDot(mintColors.mintContainer, "Logged day")
            LegendDot(mintColors.warning, "Symptom")
            LegendDot(MaterialTheme.colorScheme.error, "High (7+)")
            LegendDot(MaterialTheme.colorScheme.tertiary, "Report")
            LegendDot(MaterialTheme.colorScheme.primary, "Visit")
        }
    }
}

/**
 * Factual horizontal symptom category breakdown — tap any row to inspect original entries.
 */
@Composable
fun SymptomCategoryBarChart(
    summaries: List<SymptomCategorySummary>,
    onSelectCategory: (SymptomCategorySummary) -> Unit,
    modifier: Modifier = Modifier
) {
    val maxCount = (summaries.maxOfOrNull { it.count } ?: 1).coerceAtLeast(1)
    val mintColors = MaterialTheme.swadehColors

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        summaries.take(6).forEach { cat ->
            val barColor = if (cat.peakSeverity >= 7) MaterialTheme.colorScheme.error else mintColors.warning
            Surface(
                onClick = { onSelectCategory(cat) },
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                modifier = Modifier.fillMaxWidth().testTag("category_bar_${cat.category.lowercase().replace(" ", "_")}")
            ) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(cat.category, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                        Text(
                            "${cat.count}x • Avg ${"%.1f".format(cat.avgSeverity)}/10 • Peak ${cat.peakSeverity}/10",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    LinearProgressIndicator(
                        progress = { (cat.count.toFloat() / maxCount.toFloat()).coerceIn(0.08f, 1f) },
                        color = barColor,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(999.dp))
                    )
                }
            }
        }
    }
}

/**
 * Side-by-side factual comparison of daily metrics on symptom days vs symptom-free days.
 */
@Composable
fun SymptomVsClearDaysCard(
    comparison: SymptomDayComparison,
    modifier: Modifier = Modifier
) {
    val mintColors = MaterialTheme.swadehColors
    ClinicalCard(modifier = modifier) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Symptom Days vs Symptom-Free Days", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(
                "Compares ${comparison.symptomDayCount} logged symptom day${if (comparison.symptomDayCount == 1) "" else "s"} against ${comparison.symptomFreeDayCount} symptom-free day${if (comparison.symptomFreeDayCount == 1) "" else "s"}. Association only — does NOT prove causation.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (comparison.avgSleepSymptomDays != null && comparison.avgSleepClearDays != null) {
                ComparisonRow("Avg Sleep", "${"%.1f".format(comparison.avgSleepSymptomDays)} hrs", "${"%.1f".format(comparison.avgSleepClearDays)} hrs", mintColors.warning, mintColors.mint)
            }
            if (comparison.avgWaterSymptomDays != null && comparison.avgWaterClearDays != null) {
                ComparisonRow("Avg Water", "${comparison.avgWaterSymptomDays} ml", "${comparison.avgWaterClearDays} ml", mintColors.warning, mintColors.mint)
            }
            if (comparison.avgStressSymptomDays != null && comparison.avgStressClearDays != null) {
                ComparisonRow("Avg Stress", "${"%.1f".format(comparison.avgStressSymptomDays)}/5", "${"%.1f".format(comparison.avgStressClearDays)}/5", mintColors.warning, mintColors.mint)
            }
            if (comparison.avgActivitySymptomDays != null && comparison.avgActivityClearDays != null) {
                ComparisonRow("Avg Movement", "${comparison.avgActivitySymptomDays} min", "${comparison.avgActivityClearDays} min", mintColors.warning, mintColors.mint)
            }
        }
    }
}

@Composable
private fun ComparisonRow(
    metric: String,
    symptomText: String,
    clearText: String,
    symptomAccent: Color,
    clearAccent: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(metric, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
        Surface(shape = RoundedCornerShape(8.dp), color = symptomAccent.copy(alpha = 0.14f)) {
            Text(
                "Sym: $symptomText",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = symptomAccent,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
        Spacer(Modifier.size(6.dp))
        Surface(shape = RoundedCornerShape(8.dp), color = clearAccent.copy(alpha = 0.14f)) {
            Text(
                "Clear: $clearText",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = clearAccent,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
fun MoodDistributionStrip(
    moods: List<MoodCount>,
    modifier: Modifier = Modifier
) {
    if (moods.isEmpty()) return
    Row(
        modifier = modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        moods.forEach { m ->
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f)
            ) {
                Text(
                    text = "${m.mood} (${m.count})",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
fun FactualStatPill(
    label: String,
    value: String,
    sublabel: String? = null,
    accent: Color = MaterialTheme.colorScheme.primary,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = accent, maxLines = 1)
            if (!sublabel.isNullOrBlank()) {
                Text(sublabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
        Text(text, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
