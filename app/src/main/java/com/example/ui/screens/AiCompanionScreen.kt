package com.example.ui.screens

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.SafetyAssessment
import com.example.data.AnatomyCatalog
import com.example.data.AppLanguage
import com.example.data.AppStrings
import com.example.data.AuthorizedHealthContextConfig
import com.example.data.ChatMessage
import com.example.data.LearningMode
import com.example.data.MedicalKnowledgeEntry
import com.example.ui.components.ClinicalCard
import com.example.ui.components.DisclaimerBanner
import com.example.ui.components.EmergencyAlertBanner
import com.example.ui.theme.swadehColors

@Composable
fun AiCompanionScreen(
    lang: AppLanguage,
    learningMode: LearningMode,
    messages: List<ChatMessage>,
    isLoading: Boolean,
    statusMessage: String = "Screening safety & retrieving verified sources…",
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
    onModeChange: (LearningMode) -> Unit,
    onSendMessage: (String) -> Unit,
    onDismissEmergency: () -> Unit,
    onSpeak: (String) -> Unit,
    onStopSpeak: () -> Unit
) {
    var input by remember { mutableStateOf("") }
    var showConsentSheet by remember { mutableStateOf(false) }
    var inspectedSource by remember { mutableStateOf<MedicalKnowledgeEntry?>(null) }

    // Zero-permission system speech recognizer intent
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

    val starterPrompts = when (lang) {
        AppLanguage.EN -> listOf(
            "How does the heart pump blood?",
            "Why can dehydration cause headaches?",
            "What does HbA1c measure?",
            "Questions to ask my doctor about fatigue",
            "How do sleep and stress affect energy?"
        )
        AppLanguage.HI -> listOf(
            "हृदय रक्त कैसे पंप करता है?",
            "पानी की कमी से सिरदर्द क्यों हो सकता है?",
            "HbA1c टेस्ट क्या बताता है?",
            "थकान के बारे में डॉक्टर से क्या पूछें?"
        )
        AppLanguage.MR -> listOf(
            "हृदय रक्त कसे पंप करते?",
            "पाणी कमी प्यायल्याने डोकेदुखी का होऊ शकते?",
            "HbA1c तपासणी म्हणजे काय?",
            "थकव्याबद्दल डॉक्टरांना कोणते प्रश्न विचारावेत?"
        )
    }

    val selectedOrganName = remember(selectedOrganId, lang) {
        selectedOrganId?.let { AnatomyCatalog.findById(it).name.get(lang) }
    }

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 10.dp)) {
        // Header Controls: Language + Everyday/Student
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.weight(1.15f)) {
                AppLanguage.entries.forEachIndexed { idx, l ->
                    SegmentedButton(
                        selected = lang == l,
                        onClick = { onLanguageChange(l) },
                        shape = SegmentedButtonDefaults.itemShape(idx, AppLanguage.entries.size)
                    ) {
                        Text(l.code, maxLines = 1)
                    }
                }
            }
            SingleChoiceSegmentedButtonRow(modifier = Modifier.weight(1.25f)) {
                SegmentedButton(
                    selected = learningMode == LearningMode.EVERYDAY,
                    onClick = { onModeChange(LearningMode.EVERYDAY) },
                    shape = SegmentedButtonDefaults.itemShape(0, 2)
                ) { Text(AppStrings.everydayMode.get(lang), maxLines = 1) }
                SegmentedButton(
                    selected = learningMode == LearningMode.STUDENT,
                    onClick = { onModeChange(LearningMode.STUDENT) },
                    shape = SegmentedButtonDefaults.itemShape(1, 2)
                ) { Text(AppStrings.studentMode.get(lang), maxLines = 1) }
            }
        }

        Spacer(Modifier.height(8.dp))

        // Safety-First Status & Authorized Context Bar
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
                        text = "Safety Screen Active",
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
                    modifier = Modifier.testTag("ai_context_consent_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            Icons.Rounded.PrivacyTip,
                            contentDescription = "Authorize personal health context",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "Context (${aiContextConfig.activeCount})",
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
                            contentDescription = "Clear conversation",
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
                                    "SwaDeh Safety-First Health Guide",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                "Every question passes deterministic emergency screening first, retrieves traceable public-health guidance (WHO, ICMR, MedlinePlus, NHS, NIN), and separates confirmed facts from possible explanations. You control which health logs are shared via Context.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf(
                                    "No Diagnosis",
                                    "No Prescriptions",
                                    "Traceable Sources",
                                    "Consent-Gated Logs"
                                ).forEach { pill ->
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                Icons.Rounded.VerifiedUser,
                                                contentDescription = null,
                                                tint = MaterialTheme.swadehColors.mint,
                                                modifier = Modifier.size(12.dp)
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
                                    text = "Helplines: ${msg.sources.joinToString(" • ")}",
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
                        onSpeak = onSpeak,
                        onStopSpeak = onStopSpeak,
                        onOpenOrgan3D = onOpenOrgan3D,
                        onSelectSource = { inspectedSource = it }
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

        // Input bar with Voice Dictation & Send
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
                                putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak your health question")
                            }
                            voiceLauncher.launch(intent)
                        } catch (_: Exception) {
                            // Device has no speech recognizer service installed
                        }
                    },
                    modifier = Modifier.testTag("chat_voice_button")
                ) {
                    Icon(Icons.Rounded.Mic, contentDescription = "Voice input", tint = MaterialTheme.colorScheme.primary)
                }
                TextField(
                    value = input,
                    onValueChange = { input = it },
                    placeholder = { Text("Ask or tap the mic to speak…") },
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
                        contentDescription = "Send question",
                        tint = if (!isLoading && input.isNotBlank()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }

    if (showConsentSheet) {
        HealthContextConsentSheet(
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
            onDismiss = { inspectedSource = null }
        )
    }
}
