package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.SafetyTier
import com.example.data.AnatomyCatalog
import com.example.data.AppLanguage
import com.example.data.AuthorizedHealthContextConfig
import com.example.data.ChatMessage
import com.example.data.MedicalKnowledgeBase
import com.example.data.MedicalKnowledgeEntry
import com.example.ui.components.ExpandableInfoSection
import com.example.ui.theme.swadehColors

/**
 * Renders a verified, structured educational AI response card that visually separates
 * Confirmed Medical Facts (mint + verified source ID) from Possible Explanations
 * (cautious amber/blue wording, never diagnostic), plus traceable source chips,
 * user-authorized context badges, 3D organ jump links, and progressive disclosure.
 */
@Composable
fun StructuredAiMessageCard(
    msg: ChatMessage,
    lang: AppLanguage,
    isSpeaking: Boolean,
    onSpeak: (String) -> Unit,
    onStopSpeak: () -> Unit,
    onOpenOrgan3D: (String) -> Unit,
    onSelectSource: (MedicalKnowledgeEntry) -> Unit
) {
    val structured = msg.structured
    val mintColors = MaterialTheme.swadehColors
    var expandCare by remember(msg.id) { mutableStateOf(false) }
    var expandWarnings by remember(msg.id) { mutableStateOf(msg.safetyAssessment?.tier == SafetyTier.URGENT_WARNING) }
    var expandQuestions by remember(msg.id) { mutableStateOf(false) }
    var expandSources by remember(msg.id) { mutableStateOf(msg.isError) }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = if (msg.isError) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = when {
                msg.safetyAssessment?.tier == SafetyTier.URGENT_WARNING -> mintColors.warning
                msg.isError -> MaterialTheme.colorScheme.outline
                else -> MaterialTheme.colorScheme.outlineVariant
            }
        ),
        modifier = Modifier.fillMaxWidth().testTag("ai_structured_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top verification header row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (msg.isError) Icons.Rounded.Warning else Icons.Rounded.VerifiedUser,
                        contentDescription = null,
                        tint = if (msg.isError) mintColors.warning else mintColors.mint,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (msg.isError) "Verified Reference Fallback" else "Grounded Educational Guide",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (msg.isError) mintColors.onWarningContainer else mintColors.onMintContainer,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (msg.retrievedSources.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = mintColors.mintContainer
                    ) {
                        Text(
                            text = "${msg.retrievedSources.size} Verified Source${if (msg.retrievedSources.size == 1) "" else "s"}",
                            style = MaterialTheme.typography.labelSmall,
                            color = mintColors.onMintContainer,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            // Urgent non-emergency warning callout
            if (msg.safetyAssessment?.tier == SafetyTier.URGENT_WARNING || msg.safetyAssessment?.tier == SafetyTier.PROMPT_REVIEW) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = mintColors.warningContainer,
                    border = BorderStroke(1.dp, mintColors.warning.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            Icons.Rounded.Warning,
                            contentDescription = "Prompt review notice",
                            tint = mintColors.warning,
                            modifier = Modifier.size(18.dp).padding(top = 1.dp)
                        )
                        Text(
                            text = msg.safetyAssessment.guidance,
                            style = MaterialTheme.typography.bodySmall,
                            color = mintColors.onWarningContainer
                        )
                    }
                }
            }

            // User-authorized context chips used for this response
            if (msg.contextUsedBadges.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Context:",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    msg.contextUsedBadges.forEach { badge ->
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                        ) {
                            Text(
                                text = badge,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }

            // Main Summary
            Text(
                text = structured?.plainSummary ?: msg.text,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            // Guardrail transparency notice if post-check softened any phrasing or removed unverified IDs
            if (msg.safetySanitized) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Safety filter verified this reply: unverified citations or diagnostic phrasing were automatically removed.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            if (structured != null) {
                // SECTION 1: Confirmed Medical Facts (Mint badge + mandatory traceable source pill)
                if (structured.confirmedFacts.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = mintColors.mintContainer.copy(alpha = 0.42f),
                        border = BorderStroke(1.dp, mintColors.mint.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth().testTag("confirmed_facts_section")
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = mintColors.mint,
                                    modifier = Modifier.size(17.dp)
                                )
                                Text(
                                    text = "Confirmed Medical Facts",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = mintColors.onMintContainer,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            structured.confirmedFacts.forEach { fact ->
                                val sourceEntry = MedicalKnowledgeBase.findById(fact.sourceId)
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "• ${fact.statement}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (sourceEntry != null) {
                                        SourcePillChip(
                                            entry = sourceEntry,
                                            onClick = { onSelectSource(sourceEntry) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // SECTION 2: Possible Explanations (clearly distinct cautious styling — NOT a diagnosis)
                if (structured.possibleExplanations.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = mintColors.warningContainer.copy(alpha = 0.35f),
                        border = BorderStroke(1.dp, mintColors.warning.copy(alpha = 0.32f)),
                        modifier = Modifier.fillMaxWidth().testTag("possible_explanations_section")
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.HelpOutline,
                                    contentDescription = null,
                                    tint = mintColors.warning,
                                    modifier = Modifier.size(17.dp)
                                )
                                Column {
                                    Text(
                                        text = "Possible Explanations",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = mintColors.onWarningContainer,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Educational possibilities — not a diagnosis",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = mintColors.onWarningContainer.copy(alpha = 0.8f)
                                    )
                                }
                            }
                            structured.possibleExplanations.forEach { exp ->
                                val sourceEntry = exp.sourceId.takeIf { exp.verifiedSource && it.isNotBlank() }
                                    ?.let { MedicalKnowledgeBase.findById(it) }
                                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(
                                        text = exp.title,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = exp.explanation,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (sourceEntry != null) {
                                        SourcePillChip(
                                            entry = sourceEntry,
                                            onClick = { onSelectSource(sourceEntry) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // SECTION 3: Authorized Personal Observations Link
                if (structured.contextLinks.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Insights,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "How Your Authorized Logs Relate (Patterns Only)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            structured.contextLinks.forEach { line ->
                                Text("• $line", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }

                // Related 3D Organs quick-jump row
                if (structured.relatedOrgans.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        structured.relatedOrgans.forEach { organId ->
                            val organ = AnatomyCatalog.findById(organId)
                            Surface(
                                onClick = { onOpenOrgan3D(organId) },
                                shape = RoundedCornerShape(999.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                modifier = Modifier.testTag("ai_organ_link_$organId")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.AccessibilityNew,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = "View ${organ.name.get(lang)} in 3D",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }

                // Progressive Disclosure Sections
                if (structured.selfCareSteps.isNotEmpty()) {
                    ExpandableInfoSection(
                        title = "General Supportive Self-Care (${structured.selfCareSteps.size})",
                        expanded = expandCare,
                        onToggle = { expandCare = !expandCare }
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            structured.selfCareSteps.forEach { step ->
                                Text("• $step", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }

                if (structured.warningSigns.isNotEmpty()) {
                    ExpandableInfoSection(
                        title = "Warning Signs — When to Seek Care (${structured.warningSigns.size})",
                        expanded = expandWarnings,
                        onToggle = { expandWarnings = !expandWarnings }
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            structured.warningSigns.forEach { sign ->
                                Text(
                                    "• $sign",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }

                if (structured.doctorQuestions.isNotEmpty()) {
                    ExpandableInfoSection(
                        title = "Questions for Your Doctor (${structured.doctorQuestions.size})",
                        expanded = expandQuestions,
                        onToggle = { expandQuestions = !expandQuestions }
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            structured.doctorQuestions.forEach { q ->
                                Text("• $q", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }

                // Uncertainty / evidence transparency note
                if (structured.uncertaintyNote.isNotBlank()) {
                    Text(
                        text = "Evidence limit: ${structured.uncertaintyNote}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Traceable Verified Sources Accordion
            if (msg.retrievedSources.isNotEmpty()) {
                ExpandableInfoSection(
                    title = "Verified Sources & References (${msg.retrievedSources.size})",
                    expanded = expandSources,
                    onToggle = { expandSources = !expandSources }
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        msg.retrievedSources.forEach { src ->
                            Surface(
                                onClick = { onSelectSource(src) },
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primaryContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Rounded.MenuBook,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(17.dp)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = "${src.organization} • ${src.id}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = src.title,
                                            style = MaterialTheme.typography.labelLarge,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = src.referenceLabel,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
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

            // Footer: Educational note + TTS read aloud button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (msg.modelUsed.isNotBlank()) "Educational only • ${msg.modelUsed}" else "Educational information only",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = { if (isSpeaking) onStopSpeak() else onSpeak(msg.text) },
                    modifier = Modifier.testTag("ai_tts_button")
                ) {
                    Icon(
                        if (isSpeaking) Icons.Rounded.Stop else Icons.Rounded.VolumeUp,
                        contentDescription = if (isSpeaking) "Stop reading" else "Read reply aloud",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SourcePillChip(
    entry: MedicalKnowledgeEntry,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(999.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
        modifier = Modifier.testTag("source_chip_${entry.id}")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                Icons.Rounded.VerifiedUser,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = "${entry.organization} • ${entry.id}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

/**
 * Traceable source detail modal displaying exact excerpt, institution, ID, and verified link.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SourceDetailBottomSheet(
    entry: MedicalKnowledgeEntry,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = MaterialTheme.swadehColors.mint)
                Text("${entry.organization} • ${entry.id}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            }
            Text(entry.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(entry.verifiedSummary, style = MaterialTheme.typography.bodyMedium)
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Reference: ${entry.referenceLabel}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Status: ${entry.reviewedPeriod}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Official URL: ${entry.url}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                }
            }
            OutlinedButton(
                onClick = {
                    try {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(entry.url)))
                    } catch (e: Exception) {
                        android.util.Log.w("SwaDehSources", "Could not open source URL: ${e.message}")
                        android.widget.Toast.makeText(context, "No browser available to open link.", android.widget.Toast.LENGTH_SHORT).show()
                    }
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Icon(Icons.Outlined.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Open Official Public Health Page")
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}

/**
 * Explicit consent & authorization sheet controlling which personal health observations
 * the AI Health Guide may reference. Users remain in full control at all times.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HealthContextConsentSheet(
    config: AuthorizedHealthContextConfig,
    symptomsCount: Int,
    dailyLogsCount: Int,
    verifiedReportsCount: Int,
    selectedOrganName: String?,
    onChange: (AuthorizedHealthContextConfig) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Authorize Health Context",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Choose which personal observations SwaDeh AI may read to tailor educational explanations. Your logs are treated strictly as self-reported patterns — never diagnoses.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            ConsentToggleRow(
                title = "Symptom History",
                subtitle = "$symptomsCount saved entr${if (symptomsCount == 1) "y" else "ies"} (recent 5 used)",
                checked = config.includeSymptomHistory,
                testTag = "consent_toggle_symptoms",
                onCheckedChange = { onChange(config.copy(includeSymptomHistory = it)) }
            )
            ConsentToggleRow(
                title = "Daily Wellness Observations",
                subtitle = "$dailyLogsCount day${if (dailyLogsCount == 1) "" else "s"} logged (sleep, water, activity, stress averages)",
                checked = config.includeDailyObservations,
                testTag = "consent_toggle_daily",
                onCheckedChange = { onChange(config.copy(includeDailyObservations = it)) }
            )
            ConsentToggleRow(
                title = "User-Verified Lab Reports",
                subtitle = "$verifiedReportsCount verified report${if (verifiedReportsCount == 1) "" else "s"} (OCR unverified reports excluded)",
                checked = config.includeMedicalReports,
                testTag = "consent_toggle_reports",
                onCheckedChange = { onChange(config.copy(includeMedicalReports = it)) }
            )
            ConsentToggleRow(
                title = "Basic Profile Context",
                subtitle = "Age group, self-reported conditions & allergies",
                checked = config.includeProfileBasics,
                testTag = "consent_toggle_profile",
                onCheckedChange = { onChange(config.copy(includeProfileBasics = it)) }
            )
            ConsentToggleRow(
                title = "3D Anatomy Focus",
                subtitle = selectedOrganName?.let { "Currently selected: $it" } ?: "Include organ selected in My Body viewer",
                checked = config.include3dOrganFocus,
                testTag = "consent_toggle_organ",
                onCheckedChange = { onChange(config.copy(include3dOrganFocus = it)) }
            )
            Spacer(Modifier.height(18.dp))
        }
    }
}

@Composable
private fun ConsentToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(checked = checked, onCheckedChange = onCheckedChange)
        }
    }
}
