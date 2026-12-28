package com.example.ui.screens

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FamilyRestroom
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.FamilyMember
import com.example.data.FamilyNutritionCatalog
import com.example.data.FamilyNutritionStrings
import com.example.data.HealthProfile
import com.example.data.LearningMode
import com.example.data.MealAnalysisInfo
import com.example.data.MealAnalysisUiState
import com.example.data.MealLog
import com.example.ui.components.ClinicalCard
import com.example.ui.components.DisclaimerBanner
import com.example.ui.components.SectionHeader
import com.example.ui.theme.swadehColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NutritionScreen(
    lang: AppLanguage,
    learningMode: LearningMode,
    profile: HealthProfile?,
    familyMembers: List<FamilyMember>,
    selectedFamilyMemberId: String,
    mealLogs: List<MealLog>,
    analysisState: MealAnalysisUiState,
    isSpeaking: Boolean,
    onSelectFamilyMember: (String) -> Unit,
    onAnalyzeMeal: (foodText: String, mealType: String, bitmap: Bitmap?) -> Unit,
    onSaveMealLog: (mealType: String, foodText: String, sourceType: String, analysis: MealAnalysisInfo?) -> Unit,
    onDeleteMealLog: (String) -> Unit,
    onClearAnalysis: () -> Unit,
    onSpeak: (String) -> Unit,
    onStopSpeak: () -> Unit,
    onOpenFamilyProfiles: () -> Unit
) {
    val context = LocalContext.current
    var foodText by remember { mutableStateOf("") }
    var selectedMealType by remember { mutableStateOf("Lunch") }
    var attachedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var sourceType by remember { mutableStateOf("TEXT") }

    val activeMember = remember(familyMembers, selectedFamilyMemberId) {
        familyMembers.firstOrNull { it.id == selectedFamilyMemberId }
    }
    val activeMemberName = activeMember?.name ?: profile?.displayName?.ifBlank { "Self" } ?: "Self"
    val activeAgeLabel = FamilyNutritionCatalog.localizedAgeGroup(
        activeMember?.ageGroup ?: profile?.ageGroup ?: "Adult (18-59)",
        lang
    )

    // Zero-permission camera preview
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bmp ->
        if (bmp != null) {
            attachedBitmap = bmp
            sourceType = "PHOTO"
        }
    }

    // Zero-permission Photo Picker
    val photoPickerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    attachedBitmap = BitmapFactory.decodeStream(stream)
                    sourceType = "PHOTO"
                }
            } catch (_: Exception) {
                Toast.makeText(context, "Could not open selected image.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Voice meal input via Android RecognizerIntent
    val voiceLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { res ->
        if (res.resultCode == Activity.RESULT_OK) {
            val spoken = res.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                foodText = if (foodText.isBlank()) spoken else "$foodText, $spoken"
                sourceType = "VOICE"
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Core Principle Banner
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.swadehColors.mintContainer,
                border = BorderStroke(1.dp, MaterialTheme.swadehColors.mint.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(
                            Icons.Rounded.Restaurant,
                            contentDescription = null,
                            tint = MaterialTheme.swadehColors.mint,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            FamilyNutritionStrings.navNutrition.get(lang),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        FamilyNutritionStrings.corePrinciple.get(lang),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.swadehColors.mint
                    )
                    Text(
                        FamilyNutritionStrings.foodSubtitle.get(lang),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Family Member Selector Row (Age-aware nutrition reminder)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = when (lang) {
                            AppLanguage.EN -> "Who ate this meal?"
                            AppLanguage.HI -> "यह भोजन किसने खाया?"
                            AppLanguage.MR -> "हे जेवण कोणी घेतले?"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    OutlinedButton(
                        onClick = onOpenFamilyProfiles,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(48.dp).testTag("nutrition_manage_family_btn")
                    ) {
                        Icon(Icons.Rounded.FamilyRestroom, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            when (lang) {
                                AppLanguage.EN -> "Manage"
                                AppLanguage.HI -> "प्रबंधन"
                                AppLanguage.MR -> "व्यवस्थापन"
                            },
                            maxLines = 1
                        )
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedFamilyMemberId.isBlank(),
                            onClick = { onSelectFamilyMember("") },
                            label = {
                                val selfLabel = profile?.displayName?.substringBefore(" ")?.ifBlank { "Self" } ?: "Self"
                                Text(selfLabel, maxLines = 1)
                            },
                            modifier = Modifier.height(48.dp)
                        )
                    }
                    items(familyMembers, key = { it.id }) { member ->
                        FilterChip(
                            selected = selectedFamilyMemberId == member.id,
                            onClick = { onSelectFamilyMember(member.id) },
                            label = {
                                Text(
                                    "${member.name} • ${FamilyNutritionCatalog.localizedAgeGroup(member.ageGroup, lang).substringBefore(" ")}",
                                    maxLines = 1
                                )
                            },
                            modifier = Modifier.height(48.dp)
                        )
                    }
                }
                Text(
                    text = "${FamilyNutritionStrings.childVsAdultNote.get(lang)} ($activeMemberName: $activeAgeLabel)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Meal Logger Card (Text / Voice / Photo)
        item {
            ClinicalCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        when (lang) {
                            AppLanguage.EN -> "Record Today's Meal"
                            AppLanguage.HI -> "आज का भोजन दर्ज करें"
                            AppLanguage.MR -> "आजचे जेवण नोंदवा"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        FamilyNutritionCatalog.mealTypes.forEach { mType ->
                            FilterChip(
                                selected = selectedMealType == mType,
                                onClick = { selectedMealType = mType },
                                label = { Text(FamilyNutritionCatalog.localizedMealType(mType, lang)) },
                                modifier = Modifier.height(48.dp)
                            )
                        }
                    }

                    OutlinedTextField(
                        value = foodText,
                        onValueChange = {
                            foodText = it
                            if (sourceType != "PHOTO") sourceType = "TEXT"
                        },
                        label = {
                            Text(
                                when (lang) {
                                    AppLanguage.EN -> "e.g., 2 roti, moong dal, palak sabzi, curd"
                                    AppLanguage.HI -> "जैसे: 2 रोटी, मूंग दाल, पालक सब्ज़ी, दही"
                                    AppLanguage.MR -> "उदा.: 2 पोळ्या, मूग डाळ, पालक भाजी, दही"
                                }
                            )
                        },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth().testTag("nutrition_food_input")
                    )

                    // Big Clear Voice / Camera / Gallery buttons (>= 48.dp touch target)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = {
                                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, lang.localeTag)
                                    putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak what you ate")
                                }
                                try {
                                    voiceLauncher.launch(intent)
                                } catch (_: Exception) {
                                    Toast.makeText(context, "Voice input is not available on this device.", Toast.LENGTH_SHORT).show()
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("nutrition_voice_btn")
                        ) {
                            Icon(Icons.Rounded.Mic, contentDescription = "Speak meal", modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                when (lang) {
                                    AppLanguage.EN -> "Voice"
                                    AppLanguage.HI -> "बोलें"
                                    AppLanguage.MR -> "बोला"
                                },
                                maxLines = 1
                            )
                        }
                        OutlinedButton(
                            onClick = { cameraLauncher.launch(null) },
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("nutrition_camera_btn")
                        ) {
                            Icon(Icons.Rounded.CameraAlt, contentDescription = "Photo of meal", modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                when (lang) {
                                    AppLanguage.EN -> "Camera"
                                    AppLanguage.HI -> "कैमरा"
                                    AppLanguage.MR -> "कॅमेरा"
                                },
                                maxLines = 1
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("nutrition_gallery_btn")
                        ) {
                            Icon(Icons.Rounded.PhotoLibrary, contentDescription = "Choose meal photo", modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                when (lang) {
                                    AppLanguage.EN -> "Photo"
                                    AppLanguage.HI -> "फ़ोटो"
                                    AppLanguage.MR -> "फोटो"
                                },
                                maxLines = 1
                            )
                        }
                    }

                    attachedBitmap?.let { bmp ->
                        Box(modifier = Modifier.fillMaxWidth()) {
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = "Attached meal photo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(160.dp)
                                    .clip(RoundedCornerShape(16.dp))
                            )
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = Color.Black.copy(alpha = 0.65f),
                                modifier = Modifier.align(Alignment.TopEnd).padding(8.dp)
                            ) {
                                IconButton(
                                    onClick = {
                                        attachedBitmap = null
                                        if (sourceType == "PHOTO") sourceType = "TEXT"
                                    }
                                ) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Remove photo", tint = Color.White)
                                }
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = { onAnalyzeMeal(foodText, selectedMealType, attachedBitmap) },
                            enabled = analysisState !is MealAnalysisUiState.Loading,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1.4f).height(50.dp).testTag("nutrition_analyze_btn")
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                when (lang) {
                                    AppLanguage.EN -> "Explain Meal"
                                    AppLanguage.HI -> "पोषण समझें"
                                    AppLanguage.MR -> "पोषण समजून घ्या"
                                },
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                if (foodText.isNotBlank()) {
                                    onSaveMealLog(selectedMealType, foodText, sourceType, null)
                                    foodText = ""
                                    attachedBitmap = null
                                }
                            },
                            enabled = foodText.isNotBlank(),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(0.9f).height(50.dp).testTag("nutrition_quick_save_btn")
                        ) {
                            Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                when (lang) {
                                    AppLanguage.EN -> "Save"
                                    AppLanguage.HI -> "सहेजें"
                                    AppLanguage.MR -> "जतन"
                                },
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // AI Meal Analysis Result
        when (val state = analysisState) {
            is MealAnalysisUiState.Idle -> Unit
            is MealAnalysisUiState.Loading -> item {
                ClinicalCard {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(20.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.5.dp)
                        Text(state.statusText, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            is MealAnalysisUiState.Error -> item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        state.message,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
            is MealAnalysisUiState.Success -> item {
                val info = state.info
                ClinicalCard {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(info.foodSummary, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    "Mode: ${learningMode.code} • Rough Estimate",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            IconButton(
                                onClick = {
                                    if (isSpeaking) onStopSpeak() else onSpeak(info.toReadableSpeechText())
                                },
                                modifier = Modifier.testTag("nutrition_tts_btn")
                            ) {
                                Icon(
                                    if (isSpeaking) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                                    contentDescription = if (isSpeaking) "Stop reading" else "Read meal explanation aloud",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        // Simple visual macro bars
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            MacroPill("Calories", "${info.estimatedCalories}", "kcal", MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                            MacroPill("Protein", "${info.estimatedProteinG}g", "build", MaterialTheme.swadehColors.mint, Modifier.weight(1f))
                            MacroPill("Carbs", "${info.estimatedCarbsG}g", "energy", MaterialTheme.colorScheme.secondary, Modifier.weight(1f))
                            MacroPill("Fiber", "${info.estimatedFiberG}g", "gut", MaterialTheme.swadehColors.warning, Modifier.weight(1f))
                        }

                        SimpleListSection(
                            title = when (lang) {
                                AppLanguage.EN -> "What nutrients this food gives"
                                AppLanguage.HI -> "इस भोजन से मिलने वाले पोषक तत्व"
                                AppLanguage.MR -> "या अन्नातून मिळणारे पोषक घटक"
                            },
                            items = info.nutrientsContained
                        )
                        SimpleListSection(
                            title = when (lang) {
                                AppLanguage.EN -> "Why your body needs them"
                                AppLanguage.HI -> "शरीर को इनकी ज़रूरत क्यों है"
                                AppLanguage.MR -> "शरीराला यांची गरज का असते"
                            },
                            items = info.whyBodyNeedsThem
                        )
                        SimpleListSection(
                            title = when (lang) {
                                AppLanguage.EN -> "Affordable local foods to add variety"
                                AppLanguage.HI -> "किफ़ायती भारतीय भोजन जो विविधता बढ़ाएं"
                                AppLanguage.MR -> "विविधतेसाठी परवडणारे स्थानिक अन्न"
                            },
                            items = info.affordableVarietySuggestions
                        )
                        if (info.possiblyLowNutrients.isNotEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.swadehColors.warningContainer.copy(alpha = 0.65f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        when (lang) {
                                            AppLanguage.EN -> "Might be lower in this meal (not a diagnosis)"
                                            AppLanguage.HI -> "इस भोजन में कम हो सकता है (निदान नहीं)"
                                            AppLanguage.MR -> "या जेवणात कमी असू शकते (निदान नाही)"
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    info.possiblyLowNutrients.forEach { line ->
                                        Text("• $line", style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }

                        if (info.ageNote.isNotBlank()) {
                            Text(info.ageNote, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        }
                        if (info.affordableCareNote.isNotBlank()) {
                            Text(info.affordableCareNote, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (info.safetyNote.isNotBlank()) {
                            Text(info.safetyNote, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            Button(
                                onClick = {
                                    onSaveMealLog(selectedMealType, foodText, sourceType, info)
                                    onClearAnalysis()
                                    foodText = ""
                                    attachedBitmap = null
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("nutrition_save_analysis_btn")
                            ) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    when (lang) {
                                        AppLanguage.EN -> "Save to Meals"
                                        AppLanguage.HI -> "भोजन में सहेजें"
                                        AppLanguage.MR -> "नोंदीत जतन करा"
                                    }
                                )
                            }
                            OutlinedButton(
                                onClick = onClearAnalysis,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.height(48.dp)
                            ) { Text("Clear") }
                        }
                    }
                }
            }
        }

        // Non-diagnostic reminder
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(Icons.Rounded.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                    Text(
                        FamilyNutritionStrings.noDiagnosisFoodNote.get(lang),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Affordable Indian Everyday Foods Reference
        item {
            SectionHeader(
                title = FamilyNutritionStrings.affordableStaplesTitle.get(lang),
                subtitle = when (lang) {
                    AppLanguage.EN -> "Common local foods first — no costly imports required"
                    AppLanguage.HI -> "घर और मंडी में आसानी से मिलने वाला पौष्टिक भोजन"
                    AppLanguage.MR -> "घरात व बाजारात सहज मिळणारे पौष्टिक अन्न"
                }
            )
        }

        items(FamilyNutritionCatalog.affordableFoods, key = { it.id }) { food ->
            ClinicalCard {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(food.name.get(lang), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = MaterialTheme.swadehColors.mintContainer
                        ) {
                            Text(
                                food.categoryTag.get(lang),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.swadehColors.mint,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Text(
                        food.keyNutrients.get(lang),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(food.whyHelpful.get(lang), style = MaterialTheme.typography.bodySmall)
                    Text(
                        "• ${food.simpleMealIdea.get(lang)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        food.bestFor.get(lang),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.swadehColors.mint
                    )
                }
            }
        }

        // Saved Family Meal Logs
        if (mealLogs.isNotEmpty()) {
            item {
                SectionHeader(
                    title = when (lang) {
                        AppLanguage.EN -> "Recent Recorded Meals (${mealLogs.size})"
                        AppLanguage.HI -> "सहेजे गए भोजन (${mealLogs.size})"
                        AppLanguage.MR -> "जतन केलेल्या जेवणाच्या नोंदी (${mealLogs.size})"
                    }
                )
            }
            items(mealLogs.take(10), key = { it.id }) { meal ->
                ClinicalCard {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                "${FamilyNutritionCatalog.localizedMealType(meal.mealType, lang)} • ${meal.familyMemberName}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(meal.foodText, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                            if (meal.estimatedCalories > 0L || meal.estimatedProteinG > 0L) {
                                Text(
                                    "~${meal.estimatedCalories} kcal • ${meal.estimatedProteinG}g protein • ${meal.estimatedFiberG}g fiber",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                "${meal.dateKey} • ${meal.sourceType}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onDeleteMealLog(meal.id) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete meal entry")
                        }
                    }
                }
            }
        }

        // Affordable & Safe Healthcare Guidance Card
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(
                            FamilyNutritionStrings.affordableCareTitle.get(lang),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        FamilyNutritionStrings.affordableCareBody.get(lang),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }

        item {
            DisclaimerBanner(lang)
            Spacer(Modifier.height(10.dp))
        }
    }
}

@Composable
private fun MacroPill(
    label: String,
    value: String,
    sub: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = accent.copy(alpha = 0.12f),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = accent, maxLines = 1)
            Text(label, style = MaterialTheme.typography.labelSmall, maxLines = 1)
            LinearProgressIndicator(
                progress = { 0.65f },
                color = accent,
                trackColor = accent.copy(alpha = 0.2f),
                modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(999.dp))
            )
            Text(sub, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
    }
}

@Composable
private fun SimpleListSection(title: String, items: List<String>) {
    if (items.isEmpty()) return
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
        items.forEach { item ->
            Text("• $item", style = MaterialTheme.typography.bodySmall)
        }
    }
}
