package com.example.ui.screens

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.SafetyAssessment
import com.example.data.AiGuideStrings
import com.example.data.AnatomyCatalog
import com.example.data.AppLanguage
import com.example.data.AuthorizedHealthContextConfig
import com.example.data.ChatMessage
import com.example.data.ExplanationDepth
import com.example.data.LearningMode
import com.example.data.MedicalKnowledgeEntry
import com.example.data.MedicineGuideUiState
import com.example.data.MedicineStrings
import com.example.ui.components.ClinicalCard
import com.example.ui.components.DisclaimerBanner
import com.example.ui.components.EmergencyAlertBanner
import com.example.ui.theme.swadehColors

@Composable
fun AiCompanionScreen(
    lang: AppLanguage,
    learningMode: LearningMode,
    explanationDepth: ExplanationDepth = ExplanationDepth.BASIC,
    messages: List<ChatMessage>,
    isLoading: Boolean,
    statusMessage: String = AiGuideStrings.loadingStatus.get(lang),
    emergencyAlert: SafetyAssessment?,
    isSpeaking: Boolean,
    aiContextConfig: AuthorizedHealthContextConfig = AuthorizedHealthContextConfig(),
    symptomsCount: Int = 0,
    dailyLogsCount: Int = 0,
    verifiedReportsCount: Int = 0,
    selectedOrganId: String? = null,
    onUpdateAiContextConfig: (AuthorizedHealthContextConfig) -> Unit = {},
    onOpenOrgan3D: (String) -> Unit = {},
    onClearChat: () -> Unit = {},
    onLanguageChange: (AppLanguage) -> Unit,
    onModeChange: (LearningMode) -> Unit = {},
    onDepthChange: (ExplanationDepth) -> Unit = {},
    onSendMessage: (String) -> Unit,
    onTransformMessage: (ChatMessage, ExplanationDepth, AppLanguage) -> Unit = { _, _, _ -> },
    onDismissEmergency: () -> Unit,
    onSpeak: (String, AppLanguage) -> Unit,
    onStopSpeak: () -> Unit,
    medicineState: MedicineGuideUiState = MedicineGuideUiState.Idle,
    medicineScannedCode: String = "",
    onIdentifyMedicine: (String, Bitmap?) -> Unit = { _, _ -> },
    onClearMedicine: () -> Unit = {}
) {
    val context = LocalContext.current
    var activeTab by remember { mutableStateOf(0) } // 0 = Health Chat, 1 = Medicine & QR
    var input by remember { mutableStateOf("") }
    var showConsentSheet by remember { mutableStateOf(false) }
    var inspectedSource by remember { mutableStateOf<MedicalKnowledgeEntry?>(null) }

    // Zero-permission system speech recognizer intent configured for active language
    val voiceLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val matches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val spoken = matches?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                input = spoken
            }
        }
    }

    val starterPrompts = remember(lang) { AiGuideStrings.starterPrompts(lang) }

    val selectedOrganName = remember(selectedOrganId, lang) {
        selectedOrganId?.let { AnatomyCatalog.findById(it).name.get(lang) }
    }

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 10.dp)) {
        // Header Controls: Language (EN / HI / MR) + Explanation Depth (Basic default / Detailed / Learning)
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                AppLanguage.entries.forEachIndexed { idx, l ->
                    SegmentedButton(
                        selected = lang == l,
                        onClick = { onLanguageChange(l) },
                        shape = SegmentedButtonDefaults.itemShape(idx, AppLanguage.entries.size),
                        modifier = Modifier.testTag("ai_lang_${l.code.lowercase()}")
                    ) {
                        Text(l.nativeLabel, maxLines = 1)
                    }
                }
            }
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = explanationDepth == ExplanationDepth.BASIC,
                    onClick = { onDepthChange(ExplanationDepth.BASIC) },
                    shape = SegmentedButtonDefaults.itemShape(0, 3),
                    modifier = Modifier.testTag("ai_depth_basic")
                ) { Text(AiGuideStrings.depthBasic.get(lang), maxLines = 1) }
                SegmentedButton(
                    selected = explanationDepth == ExplanationDepth.DETAILED,
                    onClick = { onDepthChange(ExplanationDepth.DETAILED) },
                    shape = SegmentedButtonDefaults.itemShape(1, 3),
                    modifier = Modifier.testTag("ai_depth_detailed")
                ) { Text(AiGuideStrings.depthDetailed.get(lang), maxLines = 1) }
                SegmentedButton(
                    selected = explanationDepth == ExplanationDepth.LEARNING,
                    onClick = { onDepthChange(ExplanationDepth.LEARNING) },
                    shape = SegmentedButtonDefaults.itemShape(2, 3),
                    modifier = Modifier.testTag("ai_depth_learning")
                ) { Text(AiGuideStrings.depthLearning.get(lang), maxLines = 1) }
            }
        }

        Spacer(Modifier.height(8.dp))

        // Primary mode switcher: Health Chat | Medicine & QR
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            SegmentedButton(
                selected = activeTab == 0,
                onClick = { activeTab = 0 },
                shape = SegmentedButtonDefaults.itemShape(0, 2),
                icon = {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                },
                modifier = Modifier.testTag("ai_tab_chat")
            ) {
                Text(MedicineStrings.tabChat.get(lang), maxLines = 1)
            }
            SegmentedButton(
                selected = activeTab == 1,
                onClick = { activeTab = 1 },
                shape = SegmentedButtonDefaults.itemShape(1, 2),
                icon = {
                    Icon(Icons.Rounded.QrCodeScanner, contentDescription = null, modifier = Modifier.size(16.dp))
                },
                modifier = Modifier.testTag("ai_tab_medicine")
            ) {
                Text(MedicineStrings.tabMedicine.get(lang), maxLines = 1)
            }
        }

        Spacer(Modifier.height(8.dp))

        if (activeTab == 1) {
            MedicineGuidePanel(
                lang = lang,
                state = medicineState,
                scannedCode = medicineScannedCode,
                isSpeaking = isSpeaking,
                onIdentifyMedicine = onIdentifyMedicine,
                onClearMedicine = onClearMedicine,
                onOpenOrgan3D = onOpenOrgan3D,
                onSpeak = { onSpeak(it, lang) },
                onStopSpeak = onStopSpeak,
                modifier = Modifier.weight(1f).fillMaxWidth()
            )
            return@Column
        }

        // Safety-First Status & Authorized Logs Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = MaterialTheme.swadehColors.mintContainer.copy(alpha = 0.7f),
                border = BorderStroke(1.dp, MaterialTheme.swadehColors.mint.copy(alpha = 0.3f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        Icons.Rounded.Shield,
                        contentDescription = null,
                        tint = MaterialTheme.swadehColors.mint,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = AiGuideStrings.safetyActive.get(lang),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.swadehColors.onMintContainer,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Surface(
                    onClick = { showConsentSheet = true },
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.heightIn(min = 48.dp).testTag("ai_context_consent_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            Icons.Rounded.PrivacyTip,
                            contentDescription = AiGuideStrings.healthContextTitle.get(lang),
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "${AiGuideStrings.contextLabel.get(lang)} (${aiContextConfig.activeCount})",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                if (messages.isNotEmpty()) {
                    IconButton(
                        onClick = onClearChat,
                        modifier = Modifier.testTag("ai_clear_chat_button")
                    ) {
                        Icon(
                            Icons.Rounded.DeleteOutline,
                            contentDescription = AiGuideStrings.clearChatDesc.get(lang),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        if (emergencyAlert?.isEmergency == true) {
            EmergencyAlertBanner(
                lang = lang,
                matchedSignals = emergencyAlert.matchedSignals,
                onDismiss = onDismissEmergency,
                isCrisisHelpline = emergencyAlert.isCrisisHelpline
            )
            Spacer(Modifier.height(8.dp))
        }

        // Messages List
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 4.dp)
        ) {
            if (messages.isEmpty()) {
                item {
                    ClinicalCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    AiGuideStrings.welcomeTitle.get(lang),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                AiGuideStrings.welcomeBody.get(lang),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf(
                                    AiGuideStrings.pillSimpleFirst.get(lang),
                                    AiGuideStrings.pillNoDiagnosis.get(lang),
                                    AiGuideStrings.pillSafeSources.get(lang)
                                ).forEach { pill ->
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                Icons.Rounded.VerifiedUser,
                                                contentDescription = null,
                                                tint = MaterialTheme.swadehColors.mint,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Text(pill, style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AssistChip(
                            onClick = { activeTab = 1 },
                            leadingIcon = {
                                Icon(Icons.Rounded.QrCodeScanner, contentDescription = null, modifier = Modifier.size(16.dp))
                            },
                            label = { Text(MedicineStrings.shortcutChip.get(lang)) },
                            modifier = Modifier.testTag("ai_medicine_shortcut_chip")
                        )
                        starterPrompts.forEach { q ->
                            AssistChip(onClick = { onSendMessage(q) }, label = { Text(q) })
                        }
                    }
                }
            }

            items(messages, key = { it.id }) { msg ->
                if (msg.isUser) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.fillMaxWidth(0.84f)
                        ) {
                            Text(
                                text = msg.text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                } else if (msg.emergencyFlag) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = msg.text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                fontWeight = FontWeight.SemiBold
                            )
                            if (msg.sources.isNotEmpty()) {
                                Text(
                                    text = "${AiGuideStrings.helplinesPrefix.get(lang)}: ${msg.sources.joinToString(" • ")}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                        }
                    }
                } else {
                    StructuredAiMessageCard(
                        msg = msg,
                        lang = lang,
                        isSpeaking = isSpeaking,
                        isBusy = isLoading,
                        onSpeak = onSpeak,
                        onStopSpeak = onStopSpeak,
                        onOpenOrgan3D = onOpenOrgan3D,
                        onSelectSource = { inspectedSource = it },
                        onSendFollowUp = { if (!isLoading) onSendMessage(it) },
                        onTransformMessage = onTransformMessage
                    )
                }
            }

            if (isLoading) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                            Text(
                                text = statusMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(6.dp))
        DisclaimerBanner(lang)
        Spacer(Modifier.height(8.dp))

        // Input bar with Language-Aware Voice Dictation & Send
        Surface(
            shape = RoundedCornerShape(999.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(
                    onClick = {
                        try {
                            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                putExtra(RecognizerIntent.EXTRA_LANGUAGE, lang.localeTag)
                                putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, lang.localeTag)
                                putExtra(RecognizerIntent.EXTRA_PROMPT, AiGuideStrings.voicePrompt.get(lang))
                            }
                            voiceLauncher.launch(intent)
                        } catch (_: Exception) {
                            Toast.makeText(context, AiGuideStrings.voiceUnavailable.get(lang), Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.testTag("chat_voice_button")
                ) {
                    Icon(Icons.Rounded.Mic, contentDescription = AiGuideStrings.voicePrompt.get(lang), tint = MaterialTheme.colorScheme.primary)
                }
                TextField(
                    value = input,
                    onValueChange = { input = it },
                    placeholder = { Text(AiGuideStrings.inputPlaceholder.get(lang)) },
                    singleLine = true,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    modifier = Modifier.weight(1f).testTag("chat_input_field")
                )
                IconButton(
                    onClick = {
                        if (input.isNotBlank()) {
                            onSendMessage(input)
                            input = ""
                        }
                    },
                    enabled = !isLoading && input.isNotBlank(),
                    modifier = Modifier.testTag("chat_send_button")
                ) {
                    Icon(
                        Icons.AutoMirrored.Rounded.Send,
                        contentDescription = AiGuideStrings.inputPlaceholder.get(lang),
                        tint = if (!isLoading && input.isNotBlank()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }

    if (showConsentSheet) {
        HealthContextConsentSheet(
            lang = lang,
            config = aiContextConfig,
            symptomsCount = symptomsCount,
            dailyLogsCount = dailyLogsCount,
            verifiedReportsCount = verifiedReportsCount,
            selectedOrganName = selectedOrganName,
            onChange = onUpdateAiContextConfig,
            onDismiss = { showConsentSheet = false }
        )
    }

    inspectedSource?.let { src ->
        SourceDetailBottomSheet(
            entry = src,
            lang = lang,
            onDismiss = { inspectedSource = null }
        )
    }
}
