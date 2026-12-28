package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatteryAlert
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Healing
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.SentimentDissatisfied
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.SafetyAssessment
import com.example.data.AiGuideStrings
import com.example.data.AiResponseState
import com.example.data.AnatomyCatalog
import com.example.data.AppLanguage
import com.example.data.AppStrings
import com.example.data.cleanReadableHealthText
import com.example.ui.components.ClinicalCard
import com.example.ui.components.DisclaimerBanner
import com.example.ui.components.EmergencyAlertBanner
import com.example.ui.components.ExpandableInfoSection
import com.example.ui.components.StepProgressIndicator
import com.example.ui.theme.LocalReducedMotion
import com.example.ui.theme.swadehColors
import kotlin.math.roundToInt

private fun categoryIcon(cat: String): ImageVector = when (cat) {
    "Pain" -> Icons.Rounded.Healing
    "Headache" -> Icons.Rounded.Psychology
    "Fatigue" -> Icons.Rounded.BatteryAlert
    "Breathing discomfort" -> Icons.Rounded.Air
    "Digestive discomfort" -> Icons.Rounded.Restaurant
    "Skin-related observations" -> Icons.Rounded.WaterDrop
    "Dizziness" -> Icons.Rounded.SentimentDissatisfied
    else -> Icons.Rounded.MoreHoriz
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SymptomScreen(
    lang: AppLanguage,
    todayKey: String,
    initialOrganId: String?,
    aiState: AiResponseState,
    safetyAssessment: SafetyAssessment?,
    isSpeaking: Boolean,
    onSelectOrganIn3D: (String) -> Unit,
    onAskAiGuide: (String) -> Unit = {},
    onSubmit: (
        organId: String,
        category: String,
        description: String,
        discomfortType: String,
        startedDate: String,
        durationText: String,
        frequency: String,
        severity: Int,
        triggers: String,
        observations: String
    ) -> Unit,
    onSpeak: (String) -> Unit,
    onStopSpeak: () -> Unit,
    onReset: () -> Unit
) {
    var step by remember { mutableIntStateOf(0) } // 0 = What & Where, 1 = 4 Quick Questions, 2 = Safe Summary
    var showExtraFields by remember { mutableStateOf(false) }

    val startOptions = remember(lang) { AiGuideStrings.startOptions(lang) }
    val freqOptions = remember(lang) { AiGuideStrings.frequencyOptions(lang) }
    val trendOptions = remember(lang) { AiGuideStrings.trendOptions(lang) }

    var selectedOrganId by remember(initialOrganId) { mutableStateOf(initialOrganId ?: "brain") }
    var category by remember { mutableStateOf(AppStrings.symptomCategories.first()) }
    var startChoiceIdx by remember { mutableIntStateOf(0) }
    var freqChoiceIdx by remember { mutableIntStateOf(0) }
    var trendChoiceIdx by remember { mutableIntStateOf(1) }
    var severityFloat by remember { mutableFloatStateOf(4f) }
    var description by remember { mutableStateOf("") }
    var triggers by remember { mutableStateOf("") }
    var observations by remember { mutableStateOf("") }

    val selectedOrgan = AnatomyCatalog.findById(selectedOrganId)
    val categoryLabel = AiGuideStrings.symptomCategoryLabel(category, lang)
    val chosenStart = startOptions.getOrElse(startChoiceIdx) { startOptions.first() }
    val chosenFreq = freqOptions.getOrElse(freqChoiceIdx) { freqOptions.first() }
    val chosenTrend = trendOptions.getOrElse(trendChoiceIdx) { trendOptions.first() }
    val reducedMotion = LocalReducedMotion.current

    val stepContent: @Composable (Int) -> Unit = { current ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = when (current) {
                            0 -> AiGuideStrings.symStep0Title.get(lang)
                            1 -> AiGuideStrings.symStep1Title.get(lang)
                            else -> AiGuideStrings.symStep2Title.get(lang)
                        },
                        style = MaterialTheme.typography.headlineMedium
                    )
                    StepProgressIndicator(
                        currentStep = current,
                        totalSteps = 3,
                        stepLabels = listOf(
                            AiGuideStrings.symTab0.get(lang),
                            AiGuideStrings.symTab1.get(lang),
                            AiGuideStrings.symTab2.get(lang)
                        )
                    )
                }
            }

            when (current) {
                // STEP 1: Simple 2x4 icon grid + Body area picker
                0 -> {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            AppStrings.symptomCategories.chunked(2).forEach { pair ->
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    pair.forEach { cat ->
                                        val selected = category == cat
                                        val label = AiGuideStrings.symptomCategoryLabel(cat, lang)
                                        Surface(
                                            shape = RoundedCornerShape(20.dp),
                                            color = if (selected) MaterialTheme.colorScheme.primaryContainer
                                            else MaterialTheme.colorScheme.surface,
                                            border = BorderStroke(
                                                width = if (selected) 1.5.dp else 1.dp,
                                                color = if (selected) MaterialTheme.colorScheme.primary
                                                else MaterialTheme.colorScheme.outlineVariant
                                            ),
                                            modifier = Modifier
                                                .weight(1f)
                                                .clickable { category = cat }
                                                .testTag("sym_cat_${cat.lowercase().replace(' ', '_')}")
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(vertical = 18.dp, horizontal = 10.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(44.dp)
                                                        .clip(CircleShape)
                                                        .background(
                                                            if (selected) MaterialTheme.colorScheme.primary
                                                            else MaterialTheme.colorScheme.surfaceVariant
                                                        ),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = categoryIcon(cat),
                                                        contentDescription = null,
                                                        tint = if (selected) MaterialTheme.colorScheme.onPrimary
                                                        else MaterialTheme.colorScheme.primary,
                                                        modifier = Modifier.size(22.dp)
                                                    )
                                                }
                                                Text(
                                                    text = label,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                                                    else MaterialTheme.colorScheme.onSurface,
                                                    textAlign = TextAlign.Center,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        ClinicalCard {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(AiGuideStrings.symWherePrompt.get(lang), style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            "${AiGuideStrings.symSelectedPrefix.get(lang)}: ${selectedOrgan.name.get(lang)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = { onSelectOrganIn3D(selectedOrganId) },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Icon(Icons.Rounded.AccessibilityNew, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("3D")
                                    }
                                }
                                Row(
                                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    AnatomyCatalog.organs.forEach { organ ->
                                        FilterChip(
                                            selected = selectedOrganId == organ.id,
                                            onClick = { selectedOrganId = organ.id },
                                            label = { Text(organ.name.get(lang)) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Button(
                            onClick = { step = 1 },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth().height(54.dp).testTag("symptom_next_step_btn")
                        ) {
                            Text(AiGuideStrings.symContinue.get(lang))
                            Spacer(Modifier.width(8.dp))
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                    }
                }

                // STEP 2: 4 clear, focused follow-up questions with big quick-tap chips
                1 -> {
                    item {
                        ClinicalCard {
                            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "$categoryLabel • ${selectedOrgan.name.get(lang)}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Surface(
                                        onClick = { step = 0 },
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                AiGuideStrings.symChange.get(lang),
                                                style = MaterialTheme.typography.labelLarge,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                        }
                                    }
                                }

                                // Q1: When did it start?
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(AiGuideStrings.symQWhenStarted.get(lang), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        startOptions.forEachIndexed { idx, opt ->
                                            FilterChip(
                                                selected = startChoiceIdx == idx,
                                                onClick = { startChoiceIdx = idx },
                                                label = { Text(opt) }
                                            )
                                        }
                                    }
                                }

                                // Q2: How often does it happen?
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(AiGuideStrings.symQHowOften.get(lang), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        freqOptions.forEachIndexed { idx, opt ->
                                            FilterChip(
                                                selected = freqChoiceIdx == idx,
                                                onClick = { freqChoiceIdx = idx },
                                                label = { Text(opt) }
                                            )
                                        }
                                    }
                                }

                                // Q3: Is it getting better or worse?
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(AiGuideStrings.symQTrend.get(lang), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        trendOptions.forEachIndexed { idx, opt ->
                                            FilterChip(
                                                selected = trendChoiceIdx == idx,
                                                onClick = { trendChoiceIdx = idx },
                                                label = { Text(opt) }
                                            )
                                        }
                                    }
                                }

                                // Q4: How strong does it feel?
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(AiGuideStrings.symQSeverity.get(lang), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Surface(
                                            shape = RoundedCornerShape(999.dp),
                                            color = if (severityFloat >= 7f) MaterialTheme.colorScheme.errorContainer
                                            else MaterialTheme.colorScheme.primaryContainer
                                        ) {
                                            Text(
                                                "${severityFloat.roundToInt()} / 10",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = if (severityFloat >= 7f) MaterialTheme.colorScheme.error
                                                else MaterialTheme.colorScheme.onPrimaryContainer,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                    Slider(
                                        value = severityFloat,
                                        onValueChange = { severityFloat = it },
                                        valueRange = 1f..10f,
                                        steps = 8,
                                        modifier = Modifier.testTag("symptom_severity_slider")
                                    )
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(AiGuideStrings.symSeverityMild.get(lang), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(AiGuideStrings.symSeverityMod.get(lang), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(AiGuideStrings.symSeveritySevere.get(lang), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }

                                OutlinedTextField(
                                    value = description,
                                    onValueChange = { description = it },
                                    label = { Text(AiGuideStrings.symNoteLabel.get(lang)) },
                                    placeholder = { Text(AiGuideStrings.symNoteHint.get(lang)) },
                                    minLines = 2,
                                    maxLines = 4,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth().testTag("symptom_description_input")
                                )

                                ExpandableInfoSection(
                                    title = AiGuideStrings.symExtraToggle.get(lang),
                                    expanded = showExtraFields,
                                    onToggle = { showExtraFields = !showExtraFields }
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        OutlinedTextField(
                                            value = triggers,
                                            onValueChange = { triggers = it },
                                            label = { Text(AiGuideStrings.symTriggersLabel.get(lang)) },
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        OutlinedTextField(
                                            value = observations,
                                            onValueChange = { observations = it },
                                            label = { Text(AiGuideStrings.symObservationsLabel.get(lang)) },
                                            maxLines = 3,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = { step = 0 },
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.height(54.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = AiGuideStrings.symBack.get(lang), modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(AiGuideStrings.symBack.get(lang))
                            }
                            Button(
                                onClick = {
                                    step = 2
                                    onSubmit(
                                        selectedOrganId,
                                        category,
                                        description.ifBlank { "$categoryLabel (${selectedOrgan.name.get(lang)})" },
                                        chosenTrend,
                                        todayKey,
                                        chosenStart,
                                        chosenFreq,
                                        severityFloat.roundToInt(),
                                        triggers,
                                        observations
                                    )
                                },
                                enabled = aiState !is AiResponseState.Loading,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.weight(1f).height(54.dp).testTag("symptom_submit_button")
                            ) {
                                Icon(Icons.Rounded.HealthAndSafety, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(AiGuideStrings.symSaveCheck.get(lang), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }

                // STEP 3: Clear separation — (1) Safety Check, (2) What you reported, (3) Simple explanation + actions
                else -> {
                    if (safetyAssessment?.isEmergency == true) {
                        item {
                            EmergencyAlertBanner(
                                lang = lang,
                                matchedSignals = safetyAssessment.matchedSignals,
                                onDismiss = {
                                    onReset()
                                    step = 0
                                }
                            )
                        }
                    } else if (safetyAssessment != null) {
                        item {
                            ClinicalCard(containerColor = MaterialTheme.swadehColors.mintContainer.copy(alpha = 0.65f)) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = safetyAssessment.urgencyLevel,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.swadehColors.onMintContainer,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = safetyAssessment.guidance,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.swadehColors.onMintContainer
                                    )
                                }
                            }
                        }
                    }

                    // What you reported summary card
                    item {
                        ClinicalCard {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = AiGuideStrings.symSummaryReportedTitle.get(lang),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "$categoryLabel • ${selectedOrgan.name.get(lang)} • ${severityFloat.roundToInt()}/10",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    listOf(chosenStart, chosenFreq, chosenTrend).forEach { chip ->
                                        Surface(
                                            shape = RoundedCornerShape(999.dp),
                                            color = MaterialTheme.colorScheme.surfaceVariant
                                        ) {
                                            Text(
                                                text = chip,
                                                style = MaterialTheme.typography.labelSmall,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                            )
                                        }
                                    }
                                }
                                if (description.isNotBlank()) {
                                    Text(
                                        text = description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    when (aiState) {
                        is AiResponseState.Idle -> Unit
                        is AiResponseState.Loading -> item {
                            ClinicalCard {
                                Row(
                                    modifier = Modifier.padding(18.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
                                    Text(AiGuideStrings.symSummaryLoading.get(lang), style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                        is AiResponseState.Streaming, is AiResponseState.Success -> {
                            val rawText = if (aiState is AiResponseState.Streaming) aiState.text else (aiState as AiResponseState.Success).text
                            val text = cleanReadableHealthText(rawText)
                            item {
                                ClinicalCard {
                                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                                                Text(AiGuideStrings.symSummaryGuideTitle.get(lang), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                            }
                                            IconButton(onClick = { if (isSpeaking) onStopSpeak() else onSpeak(text) }) {
                                                Icon(
                                                    if (isSpeaking) Icons.Rounded.Stop else Icons.Rounded.VolumeUp,
                                                    contentDescription = if (isSpeaking) AiGuideStrings.btnStop.get(lang) else AiGuideStrings.btnListen.get(lang),
                                                    tint = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        }
                                        Text(text, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)

                                        // Quick links to 3D body & AI Guide
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                            OutlinedButton(
                                                onClick = { onSelectOrganIn3D(selectedOrganId) },
                                                shape = RoundedCornerShape(14.dp),
                                                modifier = Modifier.weight(1f).height(48.dp)
                                            ) {
                                                Icon(Icons.Rounded.AccessibilityNew, contentDescription = null, modifier = Modifier.size(17.dp))
                                                Spacer(Modifier.width(5.dp))
                                                Text(AiGuideStrings.btnExplore3D.get(lang), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            }
                                            Button(
                                                onClick = {
                                                    val q = when (lang) {
                                                        AppLanguage.EN -> "I have $categoryLabel near my ${selectedOrgan.name.en} (started $chosenStart, $chosenFreq, $chosenTrend, ${severityFloat.roundToInt()}/10). $description"
                                                        AppLanguage.HI -> "मुझे ${selectedOrgan.name.hi} के पास $categoryLabel है ($chosenStart से, $chosenFreq, $chosenTrend, ${severityFloat.roundToInt()}/10)। $description"
                                                        AppLanguage.MR -> "मला ${selectedOrgan.name.mr} जवळ $categoryLabel आहे ($chosenStart पासून, $chosenFreq, $chosenTrend, ${severityFloat.roundToInt()}/10). $description"
                                                    }.trim()
                                                    onAskAiGuide(q)
                                                },
                                                shape = RoundedCornerShape(14.dp),
                                                modifier = Modifier.weight(1f).height(48.dp).testTag("symptom_ask_ai_button")
                                            ) {
                                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(17.dp))
                                                Spacer(Modifier.width(5.dp))
                                                Text(AiGuideStrings.symAskAiBtn.get(lang), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        is AiResponseState.Error -> item {
                            ClinicalCard(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f)) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        AiGuideStrings.symSummaryError.get(lang),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onErrorContainer
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = { step = 1 },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(AppStrings.editLabel.get(lang))
                            }
                            Button(
                                onClick = {
                                    onReset()
                                    description = ""
                                    triggers = ""
                                    observations = ""
                                    step = 0
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Text(AiGuideStrings.symLogAnother.get(lang), maxLines = 1, overflow = TextOverflow.Ellipsis)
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

    if (reducedMotion) {
        stepContent(step)
    } else {
        AnimatedContent(
            targetState = step,
            transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
            label = "symptom_step_transition"
        ) { s ->
            stepContent(s)
        }
    }
}
