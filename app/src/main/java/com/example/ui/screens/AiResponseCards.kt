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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.UnfoldLess
import androidx.compose.material.icons.rounded.UnfoldMore
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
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
import com.example.data.AiGuideStrings
import com.example.data.AnatomyCatalog
import com.example.data.AppLanguage
import com.example.data.AuthorizedHealthContextConfig
import com.example.data.ChatMessage
import com.example.data.ExplanationDepth
import com.example.data.LocalizedText
import com.example.data.MedicalKnowledgeBase
import com.example.data.MedicalKnowledgeEntry
import com.example.data.cleanReadableHealthText
import com.example.ui.components.ExpandableInfoSection
import com.example.ui.theme.swadehColors

/**
 * Simple-first, warm, readable AI Health Guide response card designed so ordinary
 * Indian families and older adults can understand every answer within a few seconds.
 * Shows clean localized EN / HI / MR headings, zero internal source IDs in prose or
 * chips, immediate definitions of medical words, and one-tap Explain More,
 * Explain Simply, Listen, Translate, and Explore in 3D actions.
 */
@Composable
fun StructuredAiMessageCard(
    msg: ChatMessage,
    lang: AppLanguage,
    isSpeaking: Boolean,
    isBusy: Boolean = false,
    onSpeak: (String, AppLanguage) -> Unit,
    onStopSpeak: () -> Unit,
    onOpenOrgan3D: (String) -> Unit,
    onSelectSource: (MedicalKnowledgeEntry) -> Unit,
    onSendFollowUp: (String) -> Unit = {},
    onTransformMessage: (ChatMessage, ExplanationDepth, AppLanguage) -> Unit = { _, _, _ -> }
) {
    val structured = msg.structured
    val cardLang = AppLanguage.fromCode(msg.languageCode.ifBlank { lang.code })
    val mintColors = MaterialTheme.swadehColors

    var expandFacts by remember(msg.id) { mutableStateOf(msg.explanationDepth != ExplanationDepth.BASIC) }
    var expandLearnMore by remember(msg.id) { mutableStateOf(msg.explanationDepth == ExplanationDepth.LEARNING) }
    var expandQuestions by remember(msg.id) { mutableStateOf(false) }
    var expandSources by remember(msg.id) { mutableStateOf(msg.isError) }

    val depthLabel = when (msg.explanationDepth) {
        ExplanationDepth.BASIC -> AiGuideStrings.depthBasic.get(cardLang)
        ExplanationDepth.DETAILED -> AiGuideStrings.depthDetailed.get(cardLang)
        ExplanationDepth.LEARNING -> AiGuideStrings.depthLearning.get(cardLang)
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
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
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header: Warm "Your Health Guide" + Depth Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(if (msg.isError) mintColors.warningContainer else mintColors.mintContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (msg.isError) Icons.Rounded.Warning else Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = if (msg.isError) mintColors.warning else mintColors.mint,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Text(
                        text = if (msg.isError) AiGuideStrings.fallbackHeader.get(cardLang) else AiGuideStrings.guideHeader.get(cardLang),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                ) {
                    Text(
                        text = depthLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            // Urgent non-emergency notice banner
            if (msg.safetyAssessment?.tier == SafetyTier.URGENT_WARNING || msg.safetyAssessment?.tier == SafetyTier.PROMPT_REVIEW) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = mintColors.warningContainer,
                    border = BorderStroke(1.dp, mintColors.warning.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            Icons.Rounded.Warning,
                            contentDescription = AiGuideStrings.whenToConsultDoctor.get(cardLang),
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

            // Authorized logs indicator (compact)
            if (msg.contextUsedBadges.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${AiGuideStrings.contextLabel.get(cardLang)}:",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    msg.contextUsedBadges.forEach { badge ->
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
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

            // 1. MAIN ANSWER (2-3 simple, friendly sentences)
            Text(
                text = cleanReadableHealthText(structured?.plainSummary ?: msg.text),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = MaterialTheme.typography.bodyLarge.lineHeight
            )

            // Medical words explained immediately
            if (structured != null && structured.glossaryTerms.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f),
                    modifier = Modifier.fillMaxWidth().testTag("glossary_terms_section")
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                Icons.Rounded.Lightbulb,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = AiGuideStrings.medicalWordsExplained.get(cardLang),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        structured.glossaryTerms.forEach { item ->
                            Text(
                                text = "• ${cleanReadableHealthText(item.term)}: ${cleanReadableHealthText(item.meaning)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            if (structured != null) {
                // 2. POSSIBLE EXPLANATIONS (short, everyday, cautious bullets)
                if (structured.possibleExplanations.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = mintColors.warningContainer.copy(alpha = 0.34f),
                        border = BorderStroke(1.dp, mintColors.warning.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth().testTag("possible_explanations_section")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.HelpOutline,
                                    contentDescription = null,
                                    tint = mintColors.warning,
                                    modifier = Modifier.size(18.dp)
                                )
                                Column {
                                    Text(
                                        text = AiGuideStrings.possibleExplanations.get(cardLang),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = mintColors.onWarningContainer,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = AiGuideStrings.notADiagnosis.get(cardLang),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = mintColors.onWarningContainer.copy(alpha = 0.85f)
                                    )
                                }
                            }
                            structured.possibleExplanations.forEach { exp ->
                                val titleClean = cleanReadableHealthText(exp.title)
                                val detailClean = cleanReadableHealthText(exp.explanation)
                                Text(
                                    text = if (titleClean.isNotBlank() && titleClean != "Possible factor") {
                                        "• $titleClean — $detailClean"
                                    } else {
                                        "• $detailClean"
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                // 3. WHAT YOU CAN DO (practical everyday steps — always visible!)
                if (structured.selfCareSteps.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = mintColors.mintContainer.copy(alpha = 0.42f),
                        border = BorderStroke(1.dp, mintColors.mint.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth().testTag("self_care_section")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.FavoriteBorder,
                                    contentDescription = null,
                                    tint = mintColors.mint,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = AiGuideStrings.whatYouCanDo.get(cardLang),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = mintColors.onMintContainer,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            structured.selfCareSteps.forEach { step ->
                                Text(
                                    text = "• ${cleanReadableHealthText(step)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                // 4. WHEN TO CONSULT A DOCTOR (warning signs clearly highlighted)
                if (structured.whenToSeeDoctor.isNotBlank() || structured.warningSigns.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.28f)),
                        modifier = Modifier.fillMaxWidth().testTag("when_to_see_doctor_section")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.LocalHospital,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = AiGuideStrings.whenToConsultDoctor.get(cardLang),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            if (structured.whenToSeeDoctor.isNotBlank()) {
                                Text(
                                    text = cleanReadableHealthText(structured.whenToSeeDoctor),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                            structured.warningSigns.forEach { sign ->
                                Text(
                                    text = "• ${cleanReadableHealthText(sign)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                        }
                    }
                }

                // Authorized Personal Observations Link
                if (structured.contextLinks.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.32f),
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
                                    text = AiGuideStrings.authorizedLogs.get(cardLang),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            structured.contextLinks.forEach { line ->
                                Text("• ${cleanReadableHealthText(line)}", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }

                // 3D Organ quick links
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
                                modifier = Modifier.heightIn(min = 48.dp).testTag("ai_organ_link_$organId")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.AccessibilityNew,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "${AiGuideStrings.btnExplore3D.get(cardLang)} • ${organ.name.get(cardLang)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }

                // Expandable: What we know (clean facts with organization pill only — NO raw SRC IDs!)
                if (structured.confirmedFacts.isNotEmpty()) {
                    ExpandableInfoSection(
                        title = "${AiGuideStrings.whatWeKnow.get(cardLang)} (${structured.confirmedFacts.size})",
                        expanded = expandFacts,
                        onToggle = { expandFacts = !expandFacts }
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            structured.confirmedFacts.forEach { fact ->
                                val sourceEntry = MedicalKnowledgeBase.findById(fact.sourceId)
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Icon(
                                            Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = mintColors.mint,
                                            modifier = Modifier.size(15.dp).padding(top = 2.dp)
                                        )
                                        Text(
                                            text = cleanReadableHealthText(fact.statement),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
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

                // Expandable: Learn more
                if (structured.learnMoreText.isNotBlank()) {
                    ExpandableInfoSection(
                        title = AiGuideStrings.learnMore.get(cardLang),
                        expanded = expandLearnMore,
                        onToggle = { expandLearnMore = !expandLearnMore }
                    ) {
                        Text(
                            text = cleanReadableHealthText(structured.learnMoreText),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                // Expandable: Questions for your doctor
                if (structured.doctorQuestions.isNotEmpty()) {
                    ExpandableInfoSection(
                        title = "${AiGuideStrings.doctorQuestions.get(cardLang)} (${structured.doctorQuestions.size})",
                        expanded = expandQuestions,
                        onToggle = { expandQuestions = !expandQuestions }
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            structured.doctorQuestions.forEach { q ->
                                Text("• ${cleanReadableHealthText(q)}", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }

            // Separate clean Sources section (NO raw [SRC-...] IDs shown!)
            if (msg.retrievedSources.isNotEmpty()) {
                ExpandableInfoSection(
                    title = "${AiGuideStrings.sourcesTitle.get(cardLang)} (${msg.retrievedSources.size})",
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
                                            text = src.organization,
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

            // Friendly safety filter notice if unverified text was softened
            if (msg.safetySanitized) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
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
                            text = AiGuideStrings.safetySoftenedNote.get(cardLang),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            // One-tap Action Bar: Explain More | Explain Simply | Listen | Translate
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Listen / Stop
                Surface(
                    onClick = {
                        if (isSpeaking) onStopSpeak()
                        else onSpeak(structured?.toPlainReadableText(cardLang) ?: msg.text, cardLang)
                    },
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f),
                    modifier = Modifier.heightIn(min = 48.dp).testTag("ai_tts_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            if (isSpeaking) Icons.Rounded.Stop else Icons.Rounded.VolumeUp,
                            contentDescription = if (isSpeaking) AiGuideStrings.btnStop.get(cardLang) else AiGuideStrings.btnListen.get(cardLang),
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(17.dp)
                        )
                        Text(
                            text = if (isSpeaking) AiGuideStrings.btnStop.get(cardLang) else AiGuideStrings.btnListen.get(cardLang),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // Explain More / Explain Simply
                if (!msg.isError && msg.originalQuestion.isNotBlank()) {
                    if (msg.explanationDepth != ExplanationDepth.LEARNING) {
                        val nextDepth = msg.explanationDepth.nextDeeper()
                        Surface(
                            onClick = { if (!isBusy) onTransformMessage(msg, nextDepth, cardLang) },
                            shape = RoundedCornerShape(999.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.heightIn(min = 48.dp).testTag("ai_explain_more_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Rounded.UnfoldMore, contentDescription = null, modifier = Modifier.size(17.dp))
                                Text(
                                    text = AiGuideStrings.btnExplainMore.get(cardLang),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                    if (msg.explanationDepth != ExplanationDepth.BASIC) {
                        Surface(
                            onClick = { if (!isBusy) onTransformMessage(msg, ExplanationDepth.BASIC, cardLang) },
                            shape = RoundedCornerShape(999.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.heightIn(min = 48.dp).testTag("ai_explain_simply_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Rounded.UnfoldLess, contentDescription = null, modifier = Modifier.size(17.dp))
                                Text(
                                    text = AiGuideStrings.btnExplainSimply.get(cardLang),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    // Translate reply EN -> HI -> MR -> EN
                    val nextLang = when (cardLang) {
                        AppLanguage.EN -> AppLanguage.HI
                        AppLanguage.HI -> AppLanguage.MR
                        AppLanguage.MR -> AppLanguage.EN
                    }
                    Surface(
                        onClick = { if (!isBusy) onTransformMessage(msg, msg.explanationDepth, nextLang) },
                        shape = RoundedCornerShape(999.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.heightIn(min = 48.dp).testTag("ai_translate_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.Translate, contentDescription = null, modifier = Modifier.size(16.dp))
                            Text(
                                text = "${AiGuideStrings.btnTranslate.get(cardLang)} (${nextLang.nativeLabel})",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // Follow-up suggestion chips
            if (structured != null && structured.followUpSuggestions.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = AiGuideStrings.followUpTitle.get(cardLang),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        structured.followUpSuggestions.forEach { q ->
                            AssistChip(
                                onClick = { if (!isBusy) onSendFollowUp(q) },
                                label = { Text(cleanReadableHealthText(q), maxLines = 1, overflow = TextOverflow.Ellipsis) }
                            )
                        }
                    }
                }
            }

            // Short safety disclaimer at bottom
            Text(
                text = structured?.safetyBannerNote?.takeIf { it.isNotBlank() }?.let { cleanReadableHealthText(it) }
                    ?: AiGuideStrings.educationalFooter.get(cardLang),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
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
        modifier = Modifier.heightIn(min = 48.dp).testTag("source_chip_${entry.id}")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                Icons.Rounded.VerifiedUser,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = entry.organization,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

/**
 * Clean source detail sheet showing organization, title, summary, and official link.
 * Omits raw internal IDs to stay friendly for everyday readers.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SourceDetailBottomSheet(
    entry: MedicalKnowledgeEntry,
    lang: AppLanguage = AppLanguage.EN,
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
                Text(entry.organization, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            }
            Text(entry.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(entry.verifiedSummary, style = MaterialTheme.typography.bodyMedium)
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(entry.referenceLabel, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text(entry.reviewedPeriod, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            OutlinedButton(
                onClick = {
                    try {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(entry.url)))
                    } catch (e: Exception) {
                        android.util.Log.w("SwaDehSources", "Could not open source URL: ${e.message}")
                        android.widget.Toast.makeText(
                            context,
                            LocalizedText(
                                "No browser available to open link.",
                                "लिंक खोलने के लिए ब्राउज़र उपलब्ध नहीं है।",
                                "लिंक उघडण्यासाठी ब्राउझर उपलब्ध नाही."
                            ).get(lang),
                            android.widget.Toast.LENGTH_SHORT
                        ).show()
                    }
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Icon(Icons.Outlined.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(AiGuideStrings.officialSourceBtn.get(lang))
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}

/**
 * Explicit consent sheet controlling which personal health observations
 * the AI Health Guide may reference. Fully localized in EN / HI / MR.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HealthContextConsentSheet(
    lang: AppLanguage = AppLanguage.EN,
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
                text = AiGuideStrings.healthContextTitle.get(lang),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = AiGuideStrings.healthContextDesc.get(lang),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            ConsentToggleRow(
                title = LocalizedText("Symptom history", "लक्षण इतिहास", "लक्षणांचा इतिहास").get(lang),
                subtitle = when (lang) {
                    AppLanguage.EN -> "$symptomsCount saved entries (recent 5 used)"
                    AppLanguage.HI -> "$symptomsCount सहेजे गए रिकॉर्ड (हाल के 5 उपयोग होते हैं)"
                    AppLanguage.MR -> "$symptomsCount जतन नोंदी (शेवटच्या 5 वापरल्या जातात)"
                },
                checked = config.includeSymptomHistory,
                testTag = "consent_toggle_symptoms",
                onCheckedChange = { onChange(config.copy(includeSymptomHistory = it)) }
            )
            ConsentToggleRow(
                title = LocalizedText("Daily habits", "दैनिक आदतें", "दैनिक सवयी").get(lang),
                subtitle = when (lang) {
                    AppLanguage.EN -> "$dailyLogsCount days logged (water, sleep, activity)"
                    AppLanguage.HI -> "$dailyLogsCount दिन के रिकॉर्ड (पानी, नींद, गतिविधि)"
                    AppLanguage.MR -> "$dailyLogsCount दिवसांच्या नोंदी (पाणी, झोप, हालचाल)"
                },
                checked = config.includeDailyObservations,
                testTag = "consent_toggle_daily",
                onCheckedChange = { onChange(config.copy(includeDailyObservations = it)) }
            )
            ConsentToggleRow(
                title = LocalizedText("Verified lab reports", "सत्यापित जांच रिपोर्ट", "तपासलेले रिपोर्ट").get(lang),
                subtitle = when (lang) {
                    AppLanguage.EN -> "$verifiedReportsCount verified reports"
                    AppLanguage.HI -> "$verifiedReportsCount सत्यापित रिपोर्ट"
                    AppLanguage.MR -> "$verifiedReportsCount तपासलेले रिपोर्ट"
                },
                checked = config.includeMedicalReports,
                testTag = "consent_toggle_reports",
                onCheckedChange = { onChange(config.copy(includeMedicalReports = it)) }
            )
            ConsentToggleRow(
                title = LocalizedText("Basic profile", "बुनियादी प्रोफ़ाइल", "मूळ प्रोफाईल").get(lang),
                subtitle = LocalizedText(
                    "Age group, saved conditions & allergies",
                    "आयु वर्ग, पुरानी समस्याएं व एलर्जी",
                    "वयोगट, आधीचे आजार आणि ॲलर्जी"
                ).get(lang),
                checked = config.includeProfileBasics,
                testTag = "consent_toggle_profile",
                onCheckedChange = { onChange(config.copy(includeProfileBasics = it)) }
            )
            ConsentToggleRow(
                title = LocalizedText("Selected 3D body part", "चुना गया 3D शरीर का हिस्सा", "निवडलेला 3D अवयव").get(lang),
                subtitle = selectedOrganName ?: LocalizedText(
                    "Use organ selected in My Body viewer",
                    "मेरा शरीर स्क्रीन में चुना गया अंग",
                    "माझे शरीर स्क्रीनमध्ये निवडलेला अवयव"
                ).get(lang),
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
