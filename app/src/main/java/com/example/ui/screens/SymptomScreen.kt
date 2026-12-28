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
import com.example.data.AiResponseState
import com.example.data.AnatomyCatalog
import com.example.data.AppLanguage
import com.example.data.AppStrings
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

private fun shortCategoryLabel(cat: String): String = when (cat) {
    "Breathing discomfort" -> "Breathing"
    "Digestive discomfort" -> "Digestive"
    "Skin-related observations" -> "Skin"
    "Other symptoms" -> "Other"
    else -> cat
}

@Composable
fun SymptomScreen(
    lang: AppLanguage,
    todayKey: String,
    initialOrganId: String?,
    aiState: AiResponseState,
    safetyAssessment: SafetyAssessment?,
    isSpeaking: Boolean,
    onSelectOrganIn3D: (String) -> Unit,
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
    var step by remember { mutableIntStateOf(0) } // 0 = What & Where, 1 = Details, 2 = Safety & Guidance
    var showExtraFields by remember { mutableStateOf(false) }

    var selectedOrganId by remember(initialOrganId) { mutableStateOf(initialOrganId ?: "brain") }
    var category by remember { mutableStateOf(AppStrings.symptomCategories.first()) }
    var description by remember { mutableStateOf("") }
    var discomfortType by remember { mutableStateOf("Dull ache") }
    var startedDate by remember { mutableStateOf(todayKey) }
    var durationText by remember { mutableStateOf("A few hours") }
    var frequency by remember { mutableStateOf("First time") }
    var severityFloat by remember { mutableFloatStateOf(4f) }
    var triggers by remember { mutableStateOf("") }
    var observations by remember { mutableStateOf("") }

    val selectedOrgan = AnatomyCatalog.findById(selectedOrganId)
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
                            0 -> "How are you feeling?"
                            1 -> "Add a few quick details"
                            else -> "Your safety & guidance"
                        },
                        style = MaterialTheme.typography.headlineMedium
                    )
                    StepProgressIndicator(
                        currentStep = current,
                        totalSteps = 3,
                        stepLabels = listOf("Choose symptom", "Intensity & notes", "Guidance")
                    )
                }
            }

            when (current) {
                // STEP 1: Alma-inspired 2×4 Icon Category Grid + Body Region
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
                                                .testTag("sym_cat_${shortCategoryLabel(cat).lowercase()}")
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
                                                    text = shortCategoryLabel(cat),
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
                                        Text("Where do you feel it?", style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            "Selected area: ${selectedOrgan.name.get(lang)}",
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
                            Text("Continue")
                            Spacer(Modifier.width(8.dp))
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                    }
                }

                // STEP 2: Alma-inspired Intensity Slider & Simple Notes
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
                                        "$category • ${selectedOrgan.name.get(lang)}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        "Change",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable { step = 0 }
                                            .padding(horizontal = 10.dp, vertical = 8.dp)
                                    )
                                }

                                // Intensity 1-10 slider
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("How strong is it?", style = MaterialTheme.typography.titleMedium)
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
                                        Text("Mild (1)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("Moderate (5)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("Severe (10)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }

                                OutlinedTextField(
                                    value = description,
                                    onValueChange = { description = it },
                                    label = { Text("Short note (in your own words)") },
                                    placeholder = { Text("e.g., Mild pressure behind eyes after work") },
                                    minLines = 2,
                                    maxLines = 4,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth().testTag("symptom_description_input")
                                )

                                // Progressive Disclosure for extra fields
                                ExpandableInfoSection(
                                    title = "Add optional details (date, triggers, duration)",
                                    expanded = showExtraFields,
                                    onToggle = { showExtraFields = !showExtraFields }
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                            OutlinedTextField(
                                                value = startedDate,
                                                onValueChange = { startedDate = it },
                                                label = { Text("Start date") },
                                                singleLine = true,
                                                modifier = Modifier.weight(1f)
                                            )
                                            OutlinedTextField(
                                                value = durationText,
                                                onValueChange = { durationText = it },
                                                label = { Text("Duration") },
                                                singleLine = true,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                            OutlinedTextField(
                                                value = discomfortType,
                                                onValueChange = { discomfortType = it },
                                                label = { Text("Type") },
                                                singleLine = true,
                                                modifier = Modifier.weight(1f)
                                            )
                                            OutlinedTextField(
                                                value = frequency,
                                                onValueChange = { frequency = it },
                                                label = { Text("How often") },
                                                singleLine = true,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        OutlinedTextField(
                                            value = triggers,
                                            onValueChange = { triggers = it },
                                            label = { Text("Possible triggers (optional)") },
                                            placeholder = { Text("e.g., short sleep, missed meal") },
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        OutlinedTextField(
                                            value = observations,
                                            onValueChange = { observations = it },
                                            label = { Text("Other observations") },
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
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Back")
                            }
                            Button(
                                onClick = {
                                    step = 2
                                    onSubmit(
                                        selectedOrganId,
                                        category,
                                        description.ifBlank { "$category observation near ${selectedOrgan.name.en}" },
                                        discomfortType,
                                        startedDate,
                                        durationText,
                                        frequency,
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
                                Text("Save & Check Safety")
                            }
                        }
                    }
                }

                // STEP 3: Clear Emergency Gate OR Calm Streaming Guidance + Edit/Undo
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
                                        "Saved • Safety Check: ${safetyAssessment.urgencyLevel}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.swadehColors.onMintContainer,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        safetyAssessment.guidance,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.swadehColors.onMintContainer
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
                                    Text("Preparing simple educational guidance…", style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                        is AiResponseState.Streaming, is AiResponseState.Success -> {
                            val text = if (aiState is AiResponseState.Streaming) aiState.text else (aiState as AiResponseState.Success).text
                            item {
                                ClinicalCard {
                                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                                                Text("Educational Guidance", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                            }
                                            IconButton(onClick = { if (isSpeaking) onStopSpeak() else onSpeak(text) }) {
                                                Icon(
                                                    if (isSpeaking) Icons.Rounded.Stop else Icons.Rounded.VolumeUp,
                                                    contentDescription = "Read aloud",
                                                    tint = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        }
                                        Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                                    }
                                }
                            }
                        }
                        is AiResponseState.Error -> item {
                            ClinicalCard(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f)) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("AI Guidance Unavailable", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.error)
                                    Text(aiState.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onErrorContainer)
                                    Text("Your symptom entry has still been saved privately.", style = MaterialTheme.typography.bodySmall)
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
                                Text("Log Another")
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
