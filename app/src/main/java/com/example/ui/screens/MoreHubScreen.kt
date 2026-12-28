package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.FamilyRestroom
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.AppStrings
import com.example.data.HealthProfile
import com.example.ui.components.ClinicalCard
import com.example.ui.components.DisclaimerBanner
import com.example.ui.components.SectionHeader
import com.example.ui.theme.swadehColors

@Composable
fun MoreHubScreen(
    lang: AppLanguage,
    profile: HealthProfile?,
    symptomCount: Int,
    reportCount: Int,
    completedLessons: Int,
    totalOrgans: Int,
    onNavigateTo: (String) -> Unit
) {
    val context = LocalContext.current
    val name = profile?.displayName?.takeIf { it.isNotBlank() } ?: "SwaDeh Member"

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Friendly Profile Card
        item {
            ClinicalCard(onClick = { onNavigateTo("settings") }) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.Person,
                            contentDescription = "Profile",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            "Language: ${lang.nativeLabel} • Tap to edit profile & settings",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Health Tools Group
        item {
            SectionHeader(title = "Health Tools", subtitle = "Record symptoms, view patterns, and prepare reports")
            Spacer(Modifier.height(8.dp))
            ClinicalCard {
                Column {
                    MoreMenuRow(
                        icon = Icons.Rounded.EditNote,
                        iconTint = MaterialTheme.colorScheme.primary,
                        iconBg = MaterialTheme.colorScheme.primaryContainer,
                        title = AppStrings.navSymptoms.get(lang),
                        subtitle = "Step-by-step guided check-in with safety screening",
                        testTag = "more_symptoms",
                        onClick = { onNavigateTo("symptoms") }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(horizontal = 16.dp))
                    MoreMenuRow(
                        icon = Icons.Rounded.Timeline,
                        iconTint = MaterialTheme.colorScheme.secondary,
                        iconBg = MaterialTheme.colorScheme.secondaryContainer,
                        title = AppStrings.navTimeline.get(lang),
                        subtitle = "$symptomCount recorded symptoms • Observed daily patterns",
                        testTag = "more_timeline",
                        onClick = { onNavigateTo("timeline") }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(horizontal = 16.dp))
                    MoreMenuRow(
                        icon = Icons.Rounded.Description,
                        iconTint = MaterialTheme.colorScheme.primary,
                        iconBg = MaterialTheme.colorScheme.primaryContainer,
                        title = AppStrings.navReports.get(lang),
                        subtitle = "$reportCount saved reports • Scan photo or type lab values",
                        testTag = "more_reports",
                        onClick = { onNavigateTo("reports") }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(horizontal = 16.dp))
                    MoreMenuRow(
                        icon = Icons.Rounded.PictureAsPdf,
                        iconTint = MaterialTheme.swadehColors.mint,
                        iconBg = MaterialTheme.swadehColors.mintContainer,
                        title = AppStrings.navDoctorReport.get(lang),
                        subtitle = "Create a clean PDF summary for your doctor visit",
                        testTag = "more_doctor_report",
                        onClick = { onNavigateTo("doctor_report") }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(horizontal = 16.dp))
                    MoreMenuRow(
                        icon = Icons.Rounded.Restaurant,
                        iconTint = MaterialTheme.swadehColors.mint,
                        iconBg = MaterialTheme.swadehColors.mintContainer,
                        title = com.example.data.FamilyNutritionStrings.navNutrition.get(lang),
                        subtitle = "Affordable Indian food guide • Text, voice or photo meal log",
                        testTag = "more_nutrition",
                        onClick = { onNavigateTo("nutrition") }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(horizontal = 16.dp))
                    MoreMenuRow(
                        icon = Icons.Rounded.FamilyRestroom,
                        iconTint = MaterialTheme.colorScheme.primary,
                        iconBg = MaterialTheme.colorScheme.primaryContainer,
                        title = com.example.data.FamilyNutritionStrings.navFamily.get(lang),
                        subtitle = "Separate consent-gated profiles for kids, adults & elders",
                        testTag = "more_family",
                        onClick = { onNavigateTo("family") }
                    )
                }
            }
        }

        // Learn & Care Group
        item {
            SectionHeader(title = "Learn & Get Help")
            Spacer(Modifier.height(8.dp))
            ClinicalCard {
                Column {
                    MoreMenuRow(
                        icon = Icons.Rounded.School,
                        iconTint = MaterialTheme.swadehColors.mint,
                        iconBg = MaterialTheme.swadehColors.mintContainer,
                        title = AppStrings.navLearning.get(lang),
                        subtitle = "$completedLessons of $totalOrgans organ lessons completed",
                        testTag = "more_learning",
                        onClick = { onNavigateTo("learning") }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(horizontal = 16.dp))
                    MoreMenuRow(
                        icon = Icons.Rounded.LocalHospital,
                        iconTint = MaterialTheme.colorScheme.secondary,
                        iconBg = MaterialTheme.colorScheme.secondaryContainer,
                        title = AppStrings.navFinder.get(lang),
                        subtitle = "Open nearby hospitals, clinics & pharmacies in Maps",
                        testTag = "more_finder",
                        onClick = { onNavigateTo("finder") }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(horizontal = 16.dp))
                    MoreMenuRow(
                        icon = Icons.Rounded.Settings,
                        iconTint = MaterialTheme.colorScheme.onSurfaceVariant,
                        iconBg = MaterialTheme.colorScheme.surfaceVariant,
                        title = AppStrings.navSettings.get(lang),
                        subtitle = "Language, dark theme, reduced motion, reminders & privacy",
                        testTag = "more_settings",
                        onClick = { onNavigateTo("settings") }
                    )
                }
            }
        }

        // Clear Red Quick Emergency Help Card
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.72f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Emergency Support (India)",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "If you or someone nearby has a sudden medical emergency, call immediately.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = {
                                try {
                                    context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:112")))
                                } catch (_: Exception) {
                                    Toast.makeText(context, "Please dial 112 using your phone app.", Toast.LENGTH_SHORT).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Call 112")
                        }
                        OutlinedButton(
                            onClick = {
                                try {
                                    context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:108")))
                                } catch (_: Exception) {
                                    Toast.makeText(context, "Please dial 108 using your phone app.", Toast.LENGTH_SHORT).show()
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Call 108")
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

@Composable
private fun MoreMenuRow(
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    title: String,
    subtitle: String,
    testTag: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(22.dp))
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(
            Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
