package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AppLanguage
import com.example.data.LearningMode
import com.example.ui.components.ClinicalCard
import com.example.ui.components.StepProgressIndicator
import com.example.ui.theme.LocalReducedMotion
import com.example.ui.theme.swadehColors

/**
 * 5-step welcoming first-time onboarding flow shown after registration:
 * 1. Welcome to SwaDeh AI
 * 2. Choose preferred language (English / Hindi / Marathi)
 * 3. Choose experience (Everyday Citizen / Student Detailed Mode)
 * 4. Overview of key SwaDeh AI features
 * 5. Optional health profile (always skippable)
 */
@Composable
fun OnboardingScreen(
    displayName: String,
    initialLanguage: AppLanguage,
    initialMode: LearningMode,
    onComplete: (
        lang: AppLanguage,
        mode: LearningMode,
        ageGroup: String,
        bloodGroup: String,
        conditions: String,
        allergies: String
    ) -> Unit
) {
    var step by remember { mutableIntStateOf(0) }
    var selectedLang by remember { mutableStateOf(initialLanguage) }
    var selectedMode by remember { mutableStateOf(initialMode) }
    var ageGroup by remember { mutableStateOf("18-30") }
    var bloodGroup by remember { mutableStateOf("") }
    var conditions by remember { mutableStateOf("") }
    var allergies by remember { mutableStateOf("") }

    val reducedMotion = LocalReducedMotion.current
    val firstName = displayName.substringBefore(" ").takeIf { it.isNotBlank() } ?: "there"
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_welcome_wellness_1798373652685)
    } else null

    val stepLabels = listOf("Welcome", "Language", "Mode", "Features", "Health Profile")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.HealthAndSafety, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(20.dp))
                    }
                    Text("SwaDeh AI", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                TextButton(
                    onClick = { onComplete(selectedLang, selectedMode, ageGroup, bloodGroup, conditions, allergies) },
                    modifier = Modifier.testTag("onboarding_skip_all_button")
                ) {
                    Text("Skip setup")
                }
            }

            StepProgressIndicator(
                currentStep = step,
                totalSteps = 5,
                stepLabels = stepLabels
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                val body: @Composable (Int) -> Unit = { s ->
                    when (s) {
                        0 -> Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            AsyncImage(
                                model = R.drawable.img_welcome_wellness_1798373652685,
                                contentDescription = "Welcome to SwaDeh AI",
                                placeholder = previewPainter,
                                error = previewPainter,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(210.dp)
                                    .clip(RoundedCornerShape(22.dp))
                            )
                            Text("Welcome to SwaDeh AI, $firstName!", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                            Text(
                                "Let's personalize your health awareness experience in under a minute. Everything you enter stays private to your account and can be edited anytime.",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            ClinicalCard(containerColor = MaterialTheme.swadehColors.mintContainer.copy(alpha = 0.5f)) {
                                Text(
                                    "Safety Promise: SwaDeh AI is purely educational. It never diagnoses, prescribes, or replaces your doctor.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.swadehColors.onMintContainer,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        }

                        1 -> Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("Choose Your Language", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                            Text(
                                "SwaDeh AI adapts anatomy lessons, symptom prompts, and AI explanations to the language you feel most comfortable with.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            AppLanguage.entries.forEach { l ->
                                val selected = selectedLang == l
                                Surface(
                                    onClick = { selectedLang = l },
                                    shape = RoundedCornerShape(18.dp),
                                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier.fillMaxWidth().testTag("onboarding_lang_${l.code}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(18.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(l.nativeLabel, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                            Text(l.label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        if (selected) {
                                            Icon(Icons.Rounded.CheckCircle, contentDescription = "Selected", tint = MaterialTheme.colorScheme.primary)
                                        }
                                    }
                                }
                            }
                        }

                        2 -> Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("Choose Your Experience", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                            Text(
                                com.example.data.FamilyNutritionStrings.corePrinciple.get(selectedLang),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            ModeOptionCard(
                                selected = selectedMode == LearningMode.EVERYDAY,
                                title = com.example.data.FamilyNutritionStrings.modeBasicTitle.get(selectedLang),
                                description = com.example.data.FamilyNutritionStrings.modeBasicDesc.get(selectedLang),
                                testTag = "onboarding_mode_everyday",
                                onClick = { selectedMode = LearningMode.EVERYDAY }
                            )
                            ModeOptionCard(
                                selected = selectedMode == LearningMode.FAMILY,
                                title = com.example.data.FamilyNutritionStrings.modeFamilyTitle.get(selectedLang),
                                description = com.example.data.FamilyNutritionStrings.modeFamilyDesc.get(selectedLang),
                                testTag = "onboarding_mode_family",
                                onClick = { selectedMode = LearningMode.FAMILY }
                            )
                            ModeOptionCard(
                                selected = selectedMode == LearningMode.STUDENT,
                                title = com.example.data.FamilyNutritionStrings.modeDetailedTitle.get(selectedLang),
                                description = com.example.data.FamilyNutritionStrings.modeDetailedDesc.get(selectedLang),
                                testTag = "onboarding_mode_student",
                                onClick = { selectedMode = LearningMode.STUDENT }
                            )
                        }

                        3 -> Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("Everything Connected", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                            FeaturePreviewRow(Icons.Rounded.AccessibilityNew, "Explore 3D Anatomy", "Rotate, zoom, peel 8 layers, and tap individual organs.")
                            FeaturePreviewRow(Icons.Rounded.HealthAndSafety, "Understand Symptoms", "Guided check-in with emergency screening before AI guidance.")
                            FeaturePreviewRow(Icons.Rounded.Insights, "Track Daily Activities", "Log water, sleep, movement, and see factual weekly & monthly trends.")
                            FeaturePreviewRow(Icons.Rounded.School, "Learn About Health", "Short organ lessons, quizzes, and verified public-health sources.")
                            FeaturePreviewRow(Icons.Rounded.PictureAsPdf, "Prepare Doctor Reports", "Generate clean timeline briefs & PDF summaries for consultations.")
                        }

                        else -> Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("Optional Health Profile", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                            Text(
                                "All fields below are completely optional. You can skip this step and add or update details later in Settings.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedTextField(
                                    value = ageGroup,
                                    onValueChange = { ageGroup = it },
                                    label = { Text("Age group (optional)") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = bloodGroup,
                                    onValueChange = { bloodGroup = it },
                                    label = { Text("Blood group (optional)") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            OutlinedTextField(
                                value = conditions,
                                onValueChange = { conditions = it },
                                label = { Text("Existing conditions (optional)") },
                                maxLines = 2,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = allergies,
                                onValueChange = { allergies = it },
                                label = { Text("Allergies (optional)") },
                                maxLines = 2,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                if (reducedMotion) {
                    body(step)
                } else {
                    AnimatedContent(
                        targetState = step,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "onboarding_step"
                    ) { s -> body(s) }
                }
            }

            // Bottom Navigation Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (step > 0) {
                    OutlinedButton(
                        onClick = { step-- },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(0.8f).height(52.dp)
                    ) {
                        Text("Back")
                    }
                }
                if (step == 4) {
                    OutlinedButton(
                        onClick = { onComplete(selectedLang, selectedMode, "18-30", "", "", "") },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(0.9f).height(52.dp).testTag("onboarding_skip_profile_button")
                    ) {
                        Text("Skip")
                    }
                }
                Button(
                    onClick = {
                        if (step < 4) step++
                        else onComplete(selectedLang, selectedMode, ageGroup, bloodGroup, conditions, allergies)
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1.2f).height(52.dp).testTag("onboarding_next_button")
                ) {
                    Text(if (step < 4) "Continue" else "Start Exploring", fontWeight = FontWeight.SemiBold)
                }
            }
            Spacer(Modifier.height(4.dp))
        }
    }
}

@Composable
private fun ModeOptionCard(
    selected: Boolean,
    title: String,
    description: String,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth().testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (selected) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = "Selected", tint = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
private fun FeaturePreviewRow(icon: ImageVector, title: String, subtitle: String) {
    ClinicalCard {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(21.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
