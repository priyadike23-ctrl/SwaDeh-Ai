package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FamilyRestroom
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.FamilyMember
import com.example.data.FamilyNutritionCatalog
import com.example.data.FamilyNutritionStrings
import com.example.data.HealthProfile
import com.example.ui.components.ClinicalCard
import com.example.ui.components.DisclaimerBanner
import com.example.ui.theme.swadehColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FamilyProfilesScreen(
    lang: AppLanguage,
    profile: HealthProfile?,
    familyMembers: List<FamilyMember>,
    onSaveMember: (
        id: String,
        name: String,
        relationship: String,
        ageGroup: String,
        dietPreference: String,
        notes: String,
        consentConfirmed: Boolean
    ) -> Unit,
    onDeleteMember: (String) -> Unit,
    onLogMealForMember: (memberId: String) -> Unit
) {
    var editingMember by remember { mutableStateOf<FamilyMember?>(null) }
    var showFormDialog by remember { mutableStateOf(false) }

    if (showFormDialog) {
        FamilyMemberDialog(
            lang = lang,
            initial = editingMember,
            onDismiss = {
                showFormDialog = false
                editingMember = null
            },
            onConfirm = { name, rel, age, diet, notes, consent ->
                onSaveMember(editingMember?.id.orEmpty(), name, rel, age, diet, notes, consent)
                showFormDialog = false
                editingMember = null
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Intro Card
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.FamilyRestroom, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(
                            FamilyNutritionStrings.navFamily.get(lang),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        FamilyNutritionStrings.familySubtitle.get(lang),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Button(
                        onClick = {
                            editingMember = null
                            showFormDialog = true
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("family_add_member_btn")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            when (lang) {
                                AppLanguage.EN -> "Add Family Member"
                                AppLanguage.HI -> "परिवार का सदस्य जोड़ें"
                                AppLanguage.MR -> "कुटुंब सदस्य जोडा"
                            },
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // Age-appropriate nutrition principle
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.swadehColors.mintContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
                    Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = MaterialTheme.swadehColors.mint, modifier = Modifier.size(20.dp))
                    Text(
                        FamilyNutritionStrings.childVsAdultNote.get(lang),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // Primary Self Profile Card
        item {
            ClinicalCard {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Person, contentDescription = "Primary profile", tint = MaterialTheme.colorScheme.primary)
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            profile?.displayName?.ifBlank { "Primary Account" } ?: "Primary Account",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Primary • ${profile?.ageGroup ?: "Adult"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    OutlinedButton(
                        onClick = { onLogMealForMember("") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(Icons.Rounded.Restaurant, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Meal", maxLines = 1)
                    }
                }
            }
        }

        // Added Family Members
        if (familyMembers.isEmpty()) {
            item {
                ClinicalCard {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            when (lang) {
                                AppLanguage.EN -> "No family members added yet"
                                AppLanguage.HI -> "अभी कोई परिवार सदस्य नहीं जोड़ा गया है"
                                AppLanguage.MR -> "अजून कोणताही कुटुंब सदस्य जोडलेला नाही"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            when (lang) {
                                AppLanguage.EN -> "Add children, parents, or elders to track age-appropriate Indian food ideas privately."
                                AppLanguage.HI -> "बच्चों, माता-पिता या बुज़ुर्गों की उम्र के अनुसार भोजन की समझ के लिए उन्हें जोड़ें।"
                                AppLanguage.MR -> "मुले, आई-वडील किंवा ज्येष्ठांसाठी वयानुसार आहाराची माहिती ठेवण्यासाठी त्यांना जोडा."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(familyMembers, key = { it.id }) { member ->
                ClinicalCard {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.swadehColors.mintContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    member.name.take(1).uppercase(),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.swadehColors.mint
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(member.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(
                                    "${member.relationship} • ${FamilyNutritionCatalog.localizedAgeGroup(member.ageGroup, lang)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(
                                onClick = {
                                    editingMember = member
                                    showFormDialog = true
                                }
                            ) {
                                Icon(Icons.Rounded.Edit, contentDescription = "Edit member")
                            }
                            IconButton(onClick = { onDeleteMember(member.id) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove member")
                            }
                        }

                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer
                            ) {
                                Text(
                                    FamilyNutritionCatalog.localizedDiet(member.dietPreference, lang),
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            if (member.consentConfirmed) {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = MaterialTheme.swadehColors.mintContainer
                                ) {
                                    Text(
                                        when (lang) {
                                            AppLanguage.EN -> "Consent Recorded"
                                            AppLanguage.HI -> "सहमति दर्ज"
                                            AppLanguage.MR -> "संमती नोंदवलेली"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.swadehColors.mint,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        if (member.notes.isNotBlank()) {
                            Text(
                                member.notes,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        OutlinedButton(
                            onClick = { onLogMealForMember(member.id) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Restaurant, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                when (lang) {
                                    AppLanguage.EN -> "Log Meal for ${member.name}"
                                    AppLanguage.HI -> "${member.name} का भोजन दर्ज करें"
                                    AppLanguage.MR -> "${member.name} चे जेवण नोंदवा"
                                }
                            )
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FamilyMemberDialog(
    lang: AppLanguage,
    initial: FamilyMember?,
    onDismiss: () -> Unit,
    onConfirm: (name: String, rel: String, age: String, diet: String, notes: String, consent: Boolean) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name.orEmpty()) }
    var relationship by remember { mutableStateOf(initial?.relationship ?: "Child") }
    var ageGroup by remember { mutableStateOf(initial?.ageGroup ?: "Child (2-12)") }
    var dietPreference by remember { mutableStateOf(initial?.dietPreference ?: "Vegetarian") }
    var notes by remember { mutableStateOf(initial?.notes.orEmpty()) }
    var consent by remember { mutableStateOf(initial?.consentConfirmed ?: false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (initial == null) {
                    when (lang) {
                        AppLanguage.EN -> "Add Family Member"
                        AppLanguage.HI -> "सदस्य जोड़ें"
                        AppLanguage.MR -> "सदस्य जोडा"
                    }
                } else {
                    when (lang) {
                        AppLanguage.EN -> "Edit Family Member"
                        AppLanguage.HI -> "सदस्य बदलें"
                        AppLanguage.MR -> "सदस्य बदला"
                    }
                }
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(when (lang) { AppLanguage.EN -> "Name"; AppLanguage.HI -> "नाम"; AppLanguage.MR -> "नाव" }) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("family_name_input")
                )

                Text(
                    when (lang) { AppLanguage.EN -> "Age Group"; AppLanguage.HI -> "आयु वर्ग"; AppLanguage.MR -> "वयोगट" },
                    style = MaterialTheme.typography.labelLarge
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    FamilyNutritionCatalog.ageGroups.forEach { ag ->
                        FilterChip(
                            selected = ageGroup == ag,
                            onClick = { ageGroup = ag },
                            label = { Text(FamilyNutritionCatalog.localizedAgeGroup(ag, lang), maxLines = 1) }
                        )
                    }
                }

                Text(
                    when (lang) { AppLanguage.EN -> "Relationship"; AppLanguage.HI -> "रिश्ता"; AppLanguage.MR -> "नाते" },
                    style = MaterialTheme.typography.labelLarge
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    FamilyNutritionCatalog.relationships.forEach { rel ->
                        FilterChip(
                            selected = relationship == rel,
                            onClick = { relationship = rel },
                            label = { Text(rel, maxLines = 1) }
                        )
                    }
                }

                Text(
                    when (lang) { AppLanguage.EN -> "Diet Preference"; AppLanguage.HI -> "भोजन पसंद"; AppLanguage.MR -> "आहार प्रकार" },
                    style = MaterialTheme.typography.labelLarge
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    FamilyNutritionCatalog.dietPreferences.forEach { pref ->
                        FilterChip(
                            selected = dietPreference == pref,
                            onClick = { dietPreference = pref },
                            label = { Text(FamilyNutritionCatalog.localizedDiet(pref, lang), maxLines = 1) }
                        )
                    }
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(when (lang) { AppLanguage.EN -> "Optional notes / allergies"; AppLanguage.HI -> "नोट्स / एलर्जी (वैकल्पिक)"; AppLanguage.MR -> "नोंदी / ॲलर्जी (ऐच्छिक)" }) },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Checkbox(
                        checked = consent,
                        onCheckedChange = { consent = it },
                        modifier = Modifier.testTag("family_consent_checkbox")
                    )
                    Text(
                        FamilyNutritionStrings.consentLabel.get(lang),
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(name, relationship, ageGroup, dietPreference, notes, consent) },
                enabled = name.isNotBlank() && consent,
                modifier = Modifier.testTag("family_save_dialog_btn")
            ) {
                Text(when (lang) { AppLanguage.EN -> "Save"; AppLanguage.HI -> "सहेजें"; AppLanguage.MR -> "जतन करा" })
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(when (lang) { AppLanguage.EN -> "Cancel"; AppLanguage.HI -> "रद्द करें"; AppLanguage.MR -> "रद्द करा" })
            }
        }
    )
}
