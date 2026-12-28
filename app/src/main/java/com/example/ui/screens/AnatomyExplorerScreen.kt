package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.SafetyAssessment
import com.example.core.SafetyEngine
import com.example.data.AnatomyCatalog
import com.example.data.AnatomyGuidanceCatalog
import com.example.data.AnatomyLayer
import com.example.data.AppLanguage
import com.example.data.AppStrings
import com.example.data.LearningMode
import com.example.data.MedicalReport
import com.example.data.OrganInfo
import com.example.data.SymptomLog
import com.example.ui.components.ClinicalCard
import com.example.ui.components.DisclaimerBanner
import com.example.ui.components.ExpandableInfoSection
import com.example.ui.theme.LocalReducedMotion
import com.example.ui.theme.swadehColors
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AnatomyExplorerScreen(
    lang: AppLanguage,
    learningMode: LearningMode,
    darkTheme: Boolean,
    selectedOrganId: String?,
    activeLayers: Set<AnatomyLayer>,
    isSpeaking: Boolean,
    onSelectOrgan: (String?) -> Unit,
    onToggleLayer: (AnatomyLayer) -> Unit,
    onSetLayers: (Set<AnatomyLayer>) -> Unit,
    onToggleMode: (LearningMode) -> Unit,
    onSpeak: (String) -> Unit,
    onStopSpeak: () -> Unit,
    onRecordSymptomForOrgan: (String) -> Unit,
    onOpenLessonForOrgan: (String) -> Unit,
    symptoms: List<SymptomLog> = emptyList(),
    reports: List<MedicalReport> = emptyList(),
    onSaveQuickSymptom: (organId: String, category: String, description: String, severity: Int) -> Unit = { _, _, _, _ -> },
    onOpenFinder: () -> Unit = {},
    onOpenDoctorReport: () -> Unit = {}
) {
    val context = LocalContext.current
    val reducedMotion = LocalReducedMotion.current
    val ext = MaterialTheme.swadehColors

    var studioDark by remember(darkTheme) { mutableStateOf(darkTheme) }
    var showLayersPanel by remember { mutableStateOf(false) }
    var detailsExpanded by remember(selectedOrganId) { mutableStateOf(false) }
    var isolateOrgan by remember { mutableStateOf(false) }
    var autoRotate by remember { mutableStateOf(false) }
    var modelOpacity by remember { mutableFloatStateOf(1.0f) }

    // Inline organ symptom check-in state (resets per organ)
    var checkInSymptomText by remember(selectedOrganId) { mutableStateOf("") }
    var checkInSeverity by remember(selectedOrganId) { mutableIntStateOf(3) }
    var checkInSelectedChips by remember(selectedOrganId) { mutableStateOf(setOf<String>()) }
    var guidanceRevealed by remember(selectedOrganId) { mutableStateOf(false) }
    var lastAssessment by remember(selectedOrganId) { mutableStateOf<SafetyAssessment?>(null) }
    var savedBannerShown by remember(selectedOrganId) { mutableStateOf(false) }

    val symptomSummaryMap = remember(symptoms) { buildSymptomSummaryMap(symptoms) }
    val flaggedOrgansCount = symptomSummaryMap.count { it.value.count > 0 }
    val selectedOrgan: OrganInfo? = selectedOrganId?.let { id ->
        AnatomyCatalog.organs.firstOrNull { it.id == id }
    }

    LaunchedEffect(reducedMotion) {
        if (reducedMotion) autoRotate = false
    }

    fun dialNumber(number: String) {
        try {
            context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$number")))
        } catch (_: Exception) {
            val msg = when (lang) {
                AppLanguage.EN -> "Please dial $number directly."
                AppLanguage.HI -> "कृपया सीधे $number डायल करें।"
                AppLanguage.MR -> "कृपया थेट $number डायल करा."
            }
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        }
    }

    @Composable
    fun LayersAndOpacityCard() {
        ClinicalCard {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    AnatomyGuidanceCatalog.quickSystemViews.get(lang),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val presets = listOf(
                        AnatomyGuidanceCatalog.presetAll.get(lang) to AnatomyLayer.entries.toSet(),
                        AnatomyGuidanceCatalog.presetOrgans.get(lang) to setOf(AnatomyLayer.SKIN, AnatomyLayer.ORGANS, AnatomyLayer.CIRCULATORY, AnatomyLayer.RESPIRATORY, AnatomyLayer.DIGESTIVE),
                        AnatomyGuidanceCatalog.presetVessels.get(lang) to setOf(AnatomyLayer.SKIN, AnatomyLayer.CIRCULATORY),
                        AnatomyGuidanceCatalog.presetNerves.get(lang) to setOf(AnatomyLayer.SKIN, AnatomyLayer.NERVOUS),
                        AnatomyGuidanceCatalog.presetSkeleton.get(lang) to setOf(AnatomyLayer.SKIN, AnatomyLayer.SKELETAL)
                    )
                    presets.forEach { (label, set) ->
                        FilterChip(
                            selected = activeLayers == set,
                            onClick = {
                                isolateOrgan = false
                                onSetLayers(set)
                            },
                            label = { Text(label) }
                        )
                    }
                }

                Text(
                    AnatomyGuidanceCatalog.individualLayers.get(lang),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AnatomyLayer.entries.forEach { layer ->
                        FilterChip(
                            selected = layer in activeLayers,
                            onClick = { onToggleLayer(layer) },
                            label = { Text(AppStrings.layerName(layer, lang)) },
                            modifier = Modifier.testTag("layer_${layer.id}")
                        )
                    }
                }

                Column {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(
                            AnatomyGuidanceCatalog.skinXrayOpacity.get(lang),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            "${(modelOpacity * 100).toInt()}%",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Slider(
                        value = modelOpacity,
                        onValueChange = { modelOpacity = it },
                        valueRange = 0.45f..1.0f,
                        modifier = Modifier.testTag("skin_opacity_slider")
                    )
                }
            }
        }
    }

    @Composable
    fun OrganPickerStrip() {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "${AnatomyGuidanceCatalog.organsHeading.get(lang)} (${AnatomyCatalog.organs.size})",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (flaggedOrgansCount > 0) {
                    val loggedNote = when (lang) {
                        AppLanguage.EN -> "$flaggedOrgansCount with symptoms"
                        AppLanguage.HI -> "$flaggedOrgansCount में लक्षण दर्ज"
                        AppLanguage.MR -> "$flaggedOrgansCount मध्ये लक्षणे नोंद"
                    }
                    Text(
                        loggedNote,
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.warning,
                        fontWeight = FontWeight.SemiBold
                    )
                } else if (selectedOrgan != null) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Rounded.AccessibilityNew, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                        Text(
                            selectedOrgan.name.get(lang),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
            val sortedOrgans = remember(symptomSummaryMap) {
                AnatomyCatalog.organs.sortedByDescending { organ ->
                    val s = symptomSummaryMap[organ.id]
                    when {
                        s?.hasEmergency == true -> 3
                        (s?.count ?: 0) > 0 -> 2
                        else -> 0
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                sortedOrgans.forEach { organ ->
                    val summary = symptomSummaryMap[organ.id]
                    val hasSym = (summary?.count ?: 0) > 0
                    val isUrgent = summary?.hasEmergency == true
                    FilterChip(
                        selected = selectedOrganId == organ.id,
                        onClick = { onSelectOrgan(organ.id) },
                        leadingIcon = if (hasSym) {
                            {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(if (isUrgent) MaterialTheme.colorScheme.error else ext.warning)
                                )
                            }
                        } else null,
                        colors = FilterChipDefaults.filterChipColors(),
                        label = { Text(organ.name.get(lang)) },
                        modifier = Modifier.testTag("organ_chip_${organ.id}")
                    )
                }
            }
        }
    }

    @Composable
    fun OrganDetailPanel(organ: OrganInfo?) {
        val content: @Composable (OrganInfo?) -> Unit = { current ->
            if (current == null) {
                ClinicalCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.TouchApp, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                AnatomyGuidanceCatalog.tapOrganTitle.get(lang),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                AnatomyGuidanceCatalog.tapOrganBody.get(lang),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                val guidance = remember(current.id) { AnatomyGuidanceCatalog.forOrgan(current.id) }
                val organSymptoms = symptoms.filter {
                    it.organId.equals(current.id, ignoreCase = true) ||
                        it.bodyPartId.equals(current.id, ignoreCase = true)
                }
                val summary = symptomSummaryMap[current.id]
                val relatedReports = remember(reports, current.id, guidance) {
                    reports.filter { r ->
                        r.mappedOrganId.equals(current.id, ignoreCase = true) ||
                            guidance.linkedLabKeywords.any { kw ->
                                r.title.contains(kw, ignoreCase = true) || r.testsText.contains(kw, ignoreCase = true)
                            }
                    }
                }

                val isSevereFlow = checkInSeverity >= 7 || lastAssessment?.isEmergency == true || summary?.hasEmergency == true
                val isModerateFlow = !isSevereFlow && (checkInSeverity in 4..6 || (summary?.maxSeverity ?: 0) in 4..6)
                val showGuidanceBlock = guidanceRevealed || organSymptoms.isNotEmpty()

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    // 1. Organ Header + Function + Actions
                    ClinicalCard {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(current.name.get(lang), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                                        Surface(
                                            shape = RoundedCornerShape(999.dp),
                                            color = when {
                                                summary?.hasEmergency == true -> MaterialTheme.colorScheme.errorContainer
                                                (summary?.count ?: 0) > 0 -> ext.warningContainer
                                                else -> ext.mintContainer
                                            }
                                        ) {
                                            Text(
                                                text = when {
                                                    summary?.hasEmergency == true -> AnatomyGuidanceCatalog.urgentFlagBadge.get(lang)
                                                    (summary?.count ?: 0) > 0 -> "${summary!!.count} ${AnatomyGuidanceCatalog.loggedSymptomBadge.get(lang)}"
                                                    else -> AnatomyGuidanceCatalog.healthyInfoBadge.get(lang)
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = when {
                                                    summary?.hasEmergency == true -> MaterialTheme.colorScheme.onErrorContainer
                                                    (summary?.count ?: 0) > 0 -> ext.onWarningContainer
                                                    else -> ext.onMintContainer
                                                },
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                    Text(current.system.get(lang), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                                }
                                IconButton(
                                    onClick = {
                                        if (isSpeaking) onStopSpeak()
                                        else {
                                            val desc = "${current.name.get(lang)}. ${if (learningMode == LearningMode.EVERYDAY) current.everydayFunction.get(lang) else current.studentFunction.get(lang)}"
                                            onSpeak(desc)
                                        }
                                    },
                                    modifier = Modifier.testTag("organ_tts_button")
                                ) {
                                    Icon(
                                        if (isSpeaking) Icons.Rounded.Stop else Icons.Rounded.VolumeUp,
                                        contentDescription = if (isSpeaking) "Stop narration" else "Read aloud",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }

                            Text(
                                text = if (learningMode == LearningMode.EVERYDAY) current.everydayFunction.get(lang)
                                else current.studentFunction.get(lang),
                                style = MaterialTheme.typography.bodyMedium
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                Button(
                                    onClick = { onRecordSymptomForOrgan(current.id) },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f).height(48.dp).testTag("anatomy_record_symptom_btn")
                                ) {
                                    Icon(Icons.Rounded.EditNote, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(AnatomyGuidanceCatalog.logSymptomBtn.get(lang), maxLines = 1)
                                }
                                OutlinedButton(
                                    onClick = { onOpenLessonForOrgan(current.id) },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f).height(48.dp).testTag("anatomy_open_lesson_btn")
                                ) {
                                    Icon(Icons.Rounded.School, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(AnatomyGuidanceCatalog.openLessonBtn.get(lang), maxLines = 1)
                                }
                            }
                        }
                    }

                    // 2. Interactive "Explain what you feel here" Organ Check-In Card
                    ClinicalCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Rounded.Psychology, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                                Text(
                                    AnatomyGuidanceCatalog.checkInTitle.get(lang),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                guidance.quickSymptoms.get(lang).forEach { chipText ->
                                    val selected = chipText in checkInSelectedChips
                                    FilterChip(
                                        selected = selected,
                                        onClick = {
                                            checkInSelectedChips = if (selected) checkInSelectedChips - chipText else checkInSelectedChips + chipText
                                            savedBannerShown = false
                                        },
                                        label = { Text(chipText, style = MaterialTheme.typography.labelMedium) }
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = checkInSymptomText,
                                onValueChange = {
                                    checkInSymptomText = it
                                    savedBannerShown = false
                                },
                                placeholder = { Text(AnatomyGuidanceCatalog.checkInHint.get(lang)) },
                                singleLine = false,
                                maxLines = 3,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().testTag("organ_checkin_input")
                            )

                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                val sevLabel = when {
                                    checkInSeverity >= 7 -> AnatomyGuidanceCatalog.severeLabel.get(lang)
                                    checkInSeverity >= 4 -> AnatomyGuidanceCatalog.moderateLabel.get(lang)
                                    else -> AnatomyGuidanceCatalog.mildLabel.get(lang)
                                }
                                val sevColor = when {
                                    checkInSeverity >= 7 -> MaterialTheme.colorScheme.error
                                    checkInSeverity >= 4 -> ext.warning
                                    else -> ext.mint
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(
                                        AnatomyGuidanceCatalog.painSeverityLabel.get(lang),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        "$checkInSeverity/10 • $sevLabel",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = sevColor
                                    )
                                }
                                Slider(
                                    value = checkInSeverity.toFloat(),
                                    onValueChange = {
                                        checkInSeverity = it.roundToInt().coerceIn(1, 10)
                                        savedBannerShown = false
                                    },
                                    valueRange = 1f..10f,
                                    steps = 8,
                                    colors = SliderDefaults.colors(thumbColor = sevColor, activeTrackColor = sevColor),
                                    modifier = Modifier.testTag("organ_pain_slider")
                                )
                            }

                            val combinedSummary = remember(checkInSelectedChips, checkInSymptomText) {
                                (checkInSelectedChips.toList() + listOf(checkInSymptomText.trim()))
                                    .filter { it.isNotBlank() }
                                    .joinToString(", ")
                            }

                            Button(
                                onClick = {
                                    val query = combinedSummary.ifBlank { current.name.en }
                                    lastAssessment = SafetyEngine.assess(query, checkInSeverity, current.name.en)
                                    guidanceRevealed = true
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("organ_understand_btn")
                            ) {
                                Text(AnatomyGuidanceCatalog.analyzeAndGuideBtn.get(lang), fontWeight = FontWeight.SemiBold)
                            }

                            if (guidanceRevealed) {
                                OutlinedButton(
                                    onClick = {
                                        val desc = combinedSummary.ifBlank {
                                            guidance.quickSymptoms.get(lang).firstOrNull() ?: current.name.get(lang)
                                        }
                                        onSaveQuickSymptom(current.id, current.name.en, desc, checkInSeverity)
                                        savedBannerShown = true
                                        val okMsg = when (lang) {
                                            AppLanguage.EN -> "Saved to Symptoms & Report"
                                            AppLanguage.HI -> "लक्षण व रिपोर्ट में सेव हो गया"
                                            AppLanguage.MR -> "लक्षण व रिपोर्टमध्ये सेव्ह झाले"
                                        }
                                        Toast.makeText(context, okMsg, Toast.LENGTH_SHORT).show()
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("organ_save_report_btn")
                                ) {
                                    Icon(Icons.Rounded.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        if (savedBannerShown) "✓ ${AnatomyGuidanceCatalog.saveToLogBtn.get(lang)}"
                                        else AnatomyGuidanceCatalog.saveToLogBtn.get(lang),
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    // 3. Severity-aware Emergency / Doctor Appointment Guidance Card
                    if (showGuidanceBlock && isSevereFlow) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.85f),
                            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.error),
                            modifier = Modifier.testTag("organ_emergency_card")
                        ) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Rounded.LocalHospital, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(22.dp))
                                    Text(
                                        AnatomyGuidanceCatalog.emergencyGuideTitle.get(lang),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onErrorContainer
                                    )
                                }
                                Text(
                                    AnatomyGuidanceCatalog.emergencyGuideBody.get(lang),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    Button(
                                        onClick = { dialNumber("112") },
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f).height(48.dp)
                                    ) {
                                        Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(AnatomyGuidanceCatalog.call112Btn.get(lang), maxLines = 1, fontWeight = FontWeight.Bold)
                                    }
                                    Button(
                                        onClick = { dialNumber("108") },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB91C1C)),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f).height(48.dp)
                                    ) {
                                        Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(AnatomyGuidanceCatalog.call108Btn.get(lang), maxLines = 1, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    OutlinedButton(
                                        onClick = onOpenFinder,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f).height(48.dp)
                                    ) {
                                        Icon(Icons.Rounded.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(AnatomyGuidanceCatalog.findDoctorBtn.get(lang), maxLines = 1)
                                    }
                                    OutlinedButton(
                                        onClick = onOpenDoctorReport,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f).height(48.dp)
                                    ) {
                                        Icon(Icons.Rounded.Description, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(AnatomyGuidanceCatalog.prepareReportBtn.get(lang), maxLines = 1)
                                    }
                                }
                            }
                        }
                    } else if (showGuidanceBlock && isModerateFlow) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = ext.warningContainer.copy(alpha = 0.7f),
                            border = BorderStroke(1.dp, ext.warning),
                            modifier = Modifier.testTag("organ_appointment_card")
                        ) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Rounded.LocalHospital, contentDescription = null, tint = ext.warning, modifier = Modifier.size(20.dp))
                                    Text(
                                        AnatomyGuidanceCatalog.appointmentGuideTitle.get(lang),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = ext.onWarningContainer
                                    )
                                }
                                Text(
                                    AnatomyGuidanceCatalog.appointmentGuideBody.get(lang),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.onWarningContainer
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    Button(
                                        onClick = onOpenFinder,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f).height(48.dp)
                                    ) {
                                        Icon(Icons.Rounded.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(AnatomyGuidanceCatalog.findDoctorBtn.get(lang), maxLines = 1)
                                    }
                                    OutlinedButton(
                                        onClick = onOpenDoctorReport,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f).height(48.dp)
                                    ) {
                                        Icon(Icons.Rounded.Description, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(AnatomyGuidanceCatalog.prepareReportBtn.get(lang), maxLines = 1)
                                    }
                                }
                            }
                        }
                    }

                    // 4. What may be happening (educational, localized EN/HI/MR)
                    ClinicalCard {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                AnatomyGuidanceCatalog.whatMayHappenTitle.get(lang),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                guidance.whatMayBeHappening.get(lang),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    // 5. Precautions & Care to Take (100% localized EN/HI/MR)
                    ClinicalCard(containerColor = ext.mintContainer.copy(alpha = 0.45f)) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Rounded.HealthAndSafety, contentDescription = null, tint = ext.mint, modifier = Modifier.size(20.dp))
                                Text(
                                    AnatomyGuidanceCatalog.precautionsTitle.get(lang),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = ext.onMintContainer
                                )
                            }
                            guidance.precautions.get(lang).forEach { tip ->
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
                                    Icon(Icons.Rounded.CheckCircleOutline, contentDescription = null, tint = ext.mint, modifier = Modifier.size(16.dp).padding(top = 2.dp))
                                    Text(tip, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                                }
                            }
                        }
                    }

                    // 6. What to Avoid (100% localized EN/HI/MR)
                    ClinicalCard(containerColor = ext.warningContainer.copy(alpha = 0.38f)) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Rounded.Block, contentDescription = null, tint = ext.warning, modifier = Modifier.size(20.dp))
                                Text(
                                    AnatomyGuidanceCatalog.avoidTitle.get(lang),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = ext.onWarningContainer
                                )
                            }
                            guidance.avoidList.get(lang).forEach { item ->
                                Text("• $item", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }

                    // 7. Warning Signs — See a Doctor If You Notice (100% localized EN/HI/MR)
                    ClinicalCard(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f)) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(20.dp))
                                Text(
                                    AnatomyGuidanceCatalog.warningSignsTitle.get(lang),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                            guidance.warningSigns.get(lang).forEach { sign ->
                                Text("• $sign", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }

                    // 8. Related Lab Reports (linked directly from user's uploaded reports!)
                    ClinicalCard {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Rounded.Description, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                    Text(
                                        AnatomyGuidanceCatalog.relatedReportsTitle.get(lang),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Text(
                                    "${relatedReports.size}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            if (relatedReports.isEmpty()) {
                                Text(
                                    AnatomyGuidanceCatalog.noRelatedReports.get(lang),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                relatedReports.take(3).forEach { rep ->
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text(rep.title.ifBlank { "Lab Report" }, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                                            if (rep.reportDate.isNotBlank()) {
                                                Text(rep.reportDate, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                            if (rep.testsText.isNotBlank()) {
                                                Text(rep.testsText.take(120), style = MaterialTheme.typography.bodySmall, maxLines = 2)
                                            }
                                        }
                                    }
                                }
                            }
                            OutlinedButton(
                                onClick = onOpenDoctorReport,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Icon(Icons.Rounded.Description, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(AnatomyGuidanceCatalog.prepareReportBtn.get(lang), maxLines = 1)
                            }
                        }
                    }

                    // 9. Recorded Symptoms History for this organ
                    if (organSymptoms.isNotEmpty()) {
                        val isUrgent = summary?.hasEmergency == true
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = if (isUrgent) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f) else ext.warningContainer.copy(alpha = 0.55f),
                            border = BorderStroke(1.dp, if (isUrgent) MaterialTheme.colorScheme.error else ext.warning)
                        ) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    "${AnatomyGuidanceCatalog.recordedSymptomsTitle.get(lang)} (${organSymptoms.size})",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isUrgent) MaterialTheme.colorScheme.onErrorContainer else ext.onWarningContainer
                                )
                                organSymptoms.take(3).forEach { s ->
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            "${s.category} • ${s.severity}/10 • ${s.startedDate}",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(s.description, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                    }

                    // 10. Common Related Conditions + Expandable Detailed Anatomy
                    ClinicalCard {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                AnatomyGuidanceCatalog.conditionsTitle.get(lang),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                guidance.conditions.get(lang).forEach { cond ->
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant
                                    ) {
                                        Text(cond, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                                    }
                                }
                            }
                            ExpandableInfoSection(
                                title = if (detailsExpanded) AppStrings.hideDetailedAnatomy.get(lang) else AppStrings.showDetailedAnatomy.get(lang),
                                expanded = detailsExpanded,
                                onToggle = { detailsExpanded = !detailsExpanded }
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                                        SegmentedButton(
                                            selected = learningMode == LearningMode.EVERYDAY,
                                            onClick = { onToggleMode(LearningMode.EVERYDAY) },
                                            shape = SegmentedButtonDefaults.itemShape(0, 3)
                                        ) { Text(AppStrings.everydayMode.get(lang), maxLines = 1) }
                                        SegmentedButton(
                                            selected = learningMode == LearningMode.FAMILY,
                                            onClick = { onToggleMode(LearningMode.FAMILY) },
                                            shape = SegmentedButtonDefaults.itemShape(1, 3)
                                        ) { Text(AppStrings.familyMode.get(lang), maxLines = 1) }
                                        SegmentedButton(
                                            selected = learningMode == LearningMode.STUDENT,
                                            onClick = { onToggleMode(LearningMode.STUDENT) },
                                            shape = SegmentedButtonDefaults.itemShape(2, 3)
                                        ) { Text(AppStrings.studentMode.get(lang), maxLines = 1) }
                                    }
                                    InfoSection(AnatomyGuidanceCatalog.locatedTitle.get(lang), current.location.get(lang))
                                    InfoSection(AnatomyGuidanceCatalog.howItWorksTitle.get(lang), current.howItWorks.get(lang))
                                    InfoSection(AnatomyGuidanceCatalog.relatedSystemsTitle.get(lang), current.relatedSystems.joinToString(" • "))
                                    Text(
                                        text = current.sources.joinToString(" | "),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (reducedMotion) {
            content(organ)
        } else {
            AnimatedContent(
                targetState = organ,
                transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) },
                label = "organ_detail_sync"
            ) { o ->
                content(o)
            }
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useSplitLayout = maxWidth >= 720.dp

        if (useSplitLayout) {
            Row(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                InteractiveBodyViewport(
                    lang = lang,
                    studioDark = studioDark,
                    selectedOrganId = selectedOrganId,
                    activeLayers = activeLayers,
                    symptomSummaryMap = symptomSummaryMap,
                    isolateOrgan = isolateOrgan,
                    autoRotate = autoRotate,
                    overlayOpacity = modelOpacity,
                    showLayersPanel = showLayersPanel,
                    onSelectOrgan = { onSelectOrgan(it) },
                    onResetSelection = { isolateOrgan = false; autoRotate = false; onSelectOrgan(null) },
                    onToggleIsolate = { isolateOrgan = !isolateOrgan },
                    onToggleAutoRotate = { autoRotate = !autoRotate },
                    onToggleStudioDark = { studioDark = !studioDark },
                    onToggleLayersPanel = { showLayersPanel = !showLayersPanel },
                    modifier = Modifier.weight(1.15f).fillMaxHeight()
                )
                Column(
                    modifier = Modifier.weight(1f).fillMaxHeight().verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (showLayersPanel) LayersAndOpacityCard()
                    OrganPickerStrip()
                    OrganDetailPanel(selectedOrgan)
                    DisclaimerBanner(lang)
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                InteractiveBodyViewport(
                    lang = lang,
                    studioDark = studioDark,
                    selectedOrganId = selectedOrganId,
                    activeLayers = activeLayers,
                    symptomSummaryMap = symptomSummaryMap,
                    isolateOrgan = isolateOrgan,
                    autoRotate = autoRotate,
                    overlayOpacity = modelOpacity,
                    showLayersPanel = showLayersPanel,
                    onSelectOrgan = { onSelectOrgan(it) },
                    onResetSelection = { isolateOrgan = false; autoRotate = false; onSelectOrgan(null) },
                    onToggleIsolate = { isolateOrgan = !isolateOrgan },
                    onToggleAutoRotate = { autoRotate = !autoRotate },
                    onToggleStudioDark = { studioDark = !studioDark },
                    onToggleLayersPanel = { showLayersPanel = !showLayersPanel },
                    modifier = Modifier.fillMaxWidth().height(520.dp)
                )
                if (reducedMotion) {
                    if (showLayersPanel) LayersAndOpacityCard()
                } else {
                    AnimatedVisibility(visible = showLayersPanel) {
                        LayersAndOpacityCard()
                    }
                }
                OrganPickerStrip()
                OrganDetailPanel(selectedOrgan)
                DisclaimerBanner(lang)
                Spacer(Modifier.height(10.dp))
            }
        }
    }
}

@Composable
private fun InfoSection(title: String, body: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
        Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
    }
}
