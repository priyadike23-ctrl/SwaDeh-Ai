package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.AppLanguage
import com.example.data.AppStrings
import com.example.data.HealthProfile
import com.example.data.LearningMode
import com.example.data.Reminder
import com.example.ui.components.ClinicalCard
import com.example.ui.components.DisclaimerBanner
import com.example.ui.components.SectionHeader
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.launch

@SuppressLint("MissingPermission")
@Composable
fun HealthcareFinderScreen(
    lang: AppLanguage
) {
    val context = LocalContext.current
    var locationLabel by remember { mutableStateOf<String?>(null) }
    var coords by remember { mutableStateOf<Pair<Double, Double>?>(null) }

    fun fetchLastLocation() {
        try {
            val client = LocationServices.getFusedLocationProviderClient(context)
            client.lastLocation.addOnSuccessListener { loc ->
                if (loc != null) {
                    coords = loc.latitude to loc.longitude
                    locationLabel = "Current location ready (${"%.3f".format(loc.latitude)}, ${"%.3f".format(loc.longitude)})"
                } else {
                    locationLabel = "Location permission granted — opening area search in Maps."
                }
            }
        } catch (_: Exception) {
            locationLabel = "Unable to read GPS coordinates; Maps search remains available."
        }
    }

    val permLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        if (perms[Manifest.permission.ACCESS_FINE_LOCATION] == true || perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true) {
            fetchLastLocation()
        } else {
            locationLabel = "Location denied. You can still search hospitals directly in Maps."
        }
    }

    fun openMapsSearch(query: String) {
        val c = coords
        val uri = if (c != null) {
            Uri.parse("geo:${c.first},${c.second}?q=${Uri.encode(query)}")
        } else {
            Uri.parse("geo:0,0?q=${Uri.encode(query)}")
        }
        val mapIntent = Intent(Intent.ACTION_VIEW, uri)
        try {
            context.startActivity(mapIntent)
        } catch (_: Exception) {
            try {
                context.startActivity(
                    Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps/search/${Uri.encode(query)}"))
                )
            } catch (_: Exception) {
                Toast.makeText(context, "No Maps app or browser available to open listings.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Find Healthcare Support", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "Connects directly to your Maps app and official emergency numbers. SwaDeh AI never fabricates hospitals, doctors, or phone numbers.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Emergency numbers (India official 112 & 108)
        item {
            ClinicalCard(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.72f)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Emergency Numbers (India)", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onErrorContainer, fontWeight = FontWeight.Bold)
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
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("112")
                        }
                        OutlinedButton(
                            onClick = {
                                try {
                                    context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:108")))
                                } catch (_: Exception) {
                                    Toast.makeText(context, "Please dial 108 using your phone app.", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("108")
                        }
                    }
                }
            }
        }

        // Location permission card
        item {
            ClinicalCard {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(locationLabel ?: "Grant location to search closest verified care", style = MaterialTheme.typography.bodyMedium)
                    }
                    OutlinedButton(
                        onClick = {
                            val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                            if (granted) fetchLastLocation()
                            else permLauncher.launch(arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION))
                        },
                        modifier = Modifier.fillMaxWidth().testTag("enable_location_button")
                    ) {
                        Text("Use My Current Location")
                    }
                }
            }
        }

        // Legitimate Maps launch tiles
        item {
            val queries = listOf(
                Triple("Nearby Hospitals", "hospital near me", Icons.Rounded.LocalHospital),
                Triple("Emergency Departments", "emergency hospital near me", Icons.Rounded.LocalHospital),
                Triple("General Clinics", "medical clinic near me", Icons.Rounded.MedicalServices),
                Triple("Pharmacies", "pharmacy near me", Icons.Rounded.MedicalServices),
                Triple("Cardiologists", "cardiologist near me", Icons.Rounded.Map),
                Triple("Diagnostic Labs", "pathology diagnostic lab near me", Icons.Rounded.Map)
            )
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                queries.forEach { (title, query, icon) ->
                    ClinicalCard(onClick = { openMapsSearch(query) }) {
                        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Column(Modifier.weight(1f)) {
                                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                Text("Open live verified listings in Maps", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Icon(Icons.Rounded.Map, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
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
fun ProfileSettingsScreen(
    lang: AppLanguage,
    learningMode: LearningMode,
    darkTheme: Boolean,
    reducedMotion: Boolean,
    profile: HealthProfile?,
    reminders: List<Reminder>,
    onLanguageChange: (AppLanguage) -> Unit,
    onModeChange: (LearningMode) -> Unit,
    onDarkThemeChange: (Boolean) -> Unit,
    onReducedMotionChange: (Boolean) -> Unit,
    onSaveProfile: (name: String, age: String, blood: String, cond: String, allergy: String, water: Long, sleep: Double, act: Long) -> Unit,
    onAddReminder: (title: String, category: String, time: String, freq: String) -> Unit,
    onToggleReminder: (String, Boolean) -> Unit,
    onDeleteReminder: (String) -> Unit,
    onLoadDemoData: () -> Unit,
    onExportJson: suspend () -> String,
    onDeleteAllData: () -> Unit,
    onSignOut: () -> Unit,
    isLocalPreview: Boolean = false
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var displayName by remember(profile) { mutableStateOf(profile?.displayName.orEmpty()) }
    var ageGroup by remember(profile) { mutableStateOf(profile?.ageGroup ?: "18-30") }
    var bloodGroup by remember(profile) { mutableStateOf(profile?.bloodGroup.orEmpty()) }
    var conditions by remember(profile) { mutableStateOf(profile?.existingConditions.orEmpty()) }
    var allergies by remember(profile) { mutableStateOf(profile?.allergies.orEmpty()) }

    var newReminderTitle by remember { mutableStateOf("") }
    var newReminderTime by remember { mutableStateOf("09:00 AM") }
    var confirmDeleteOpen by remember { mutableStateOf(false) }

    if (confirmDeleteOpen) {
        AlertDialog(
            onDismissRequest = { confirmDeleteOpen = false },
            title = { Text(if (isLocalPreview) "Clear local preview data?" else "Delete all health data?") },
            text = {
                Text(
                    if (isLocalPreview) {
                        "This clears your temporary profile, symptom logs, daily tracker records, reports, and reminders from this local preview session."
                    } else {
                        "This permanently deletes your profile, symptom logs, daily tracker records, reports, and reminders from your private cloud store (DPDP Right to Erasure)."
                    }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmDeleteOpen = false
                        onDeleteAllData()
                    }
                ) { Text("Delete Permanently", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { confirmDeleteOpen = false }) { Text("Cancel") }
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { Text("Profile & Settings", style = MaterialTheme.typography.headlineMedium) }

        // Language, Explanation Mode, Theme & Accessibility (Reduced Motion)
        item {
            ClinicalCard {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Language (English / हिन्दी / मराठी)", style = MaterialTheme.typography.titleSmall)
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        AppLanguage.entries.forEachIndexed { idx, l ->
                            SegmentedButton(
                                selected = lang == l,
                                onClick = { onLanguageChange(l) },
                                shape = SegmentedButtonDefaults.itemShape(idx, AppLanguage.entries.size)
                            ) { Text(l.nativeLabel, maxLines = 1) }
                        }
                    }

                    Text("Explanation Mode", style = MaterialTheme.typography.titleSmall)
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        SegmentedButton(
                            selected = learningMode == LearningMode.EVERYDAY,
                            onClick = { onModeChange(LearningMode.EVERYDAY) },
                            shape = SegmentedButtonDefaults.itemShape(0, 3)
                        ) { Text(AppStrings.everydayMode.get(lang), maxLines = 1) }
                        SegmentedButton(
                            selected = learningMode == LearningMode.FAMILY,
                            onClick = { onModeChange(LearningMode.FAMILY) },
                            shape = SegmentedButtonDefaults.itemShape(1, 3)
                        ) { Text(AppStrings.familyMode.get(lang), maxLines = 1) }
                        SegmentedButton(
                            selected = learningMode == LearningMode.STUDENT,
                            onClick = { onModeChange(LearningMode.STUDENT) },
                            shape = SegmentedButtonDefaults.itemShape(2, 3)
                        ) { Text(AppStrings.studentMode.get(lang), maxLines = 1) }
                    }

                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Dark Theme", style = MaterialTheme.typography.bodyMedium)
                            Text("Easier on the eyes in low light", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = darkTheme, onCheckedChange = onDarkThemeChange)
                    }

                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(AppStrings.reducedMotionLabel.get(lang), style = MaterialTheme.typography.bodyMedium)
                            Text("Simpler instant screen changes (also follows system setting)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = reducedMotion, onCheckedChange = onReducedMotionChange)
                    }
                }
            }
        }

        // Editable Profile
        item {
            SectionHeader(title = "My Health Profile")
            Spacer(Modifier.height(8.dp))
            ClinicalCard {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = displayName, onValueChange = { displayName = it }, label = { Text("Display name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(value = ageGroup, onValueChange = { ageGroup = it }, label = { Text("Age group") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = bloodGroup, onValueChange = { bloodGroup = it }, label = { Text("Blood group") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(value = conditions, onValueChange = { conditions = it }, label = { Text("Existing conditions (user-entered)") }, maxLines = 2, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = allergies, onValueChange = { allergies = it }, label = { Text("Allergies (user-entered)") }, maxLines = 2, modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = {
                            onSaveProfile(
                                displayName, ageGroup, bloodGroup, conditions, allergies,
                                profile?.waterGoalMl ?: 2500L,
                                profile?.sleepGoalHours ?: 7.5,
                                profile?.activityGoalMin ?: 40L
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) { Text("Save Profile") }
                }
            }
        }

        // Reminders
        item {
            SectionHeader(title = "Health Reminders")
            Spacer(Modifier.height(8.dp))
            ClinicalCard {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = newReminderTitle, onValueChange = { newReminderTitle = it }, label = { Text("Reminder title") }, singleLine = true, modifier = Modifier.weight(1.4f))
                        OutlinedTextField(value = newReminderTime, onValueChange = { newReminderTime = it }, label = { Text("Time") }, singleLine = true, modifier = Modifier.weight(0.9f))
                    }
                    OutlinedButton(
                        onClick = {
                            if (newReminderTitle.isNotBlank()) {
                                onAddReminder(newReminderTitle.trim(), "Wellness", newReminderTime.trim(), "Daily")
                                newReminderTitle = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) { Text("Add Reminder") }

                    reminders.forEach { r ->
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(Modifier.weight(1f)) {
                                Text(r.title, style = MaterialTheme.typography.titleSmall)
                                Text("${r.timeLabel} • ${r.frequency}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(checked = r.enabled, onCheckedChange = { onToggleReminder(r.id, it) })
                            IconButton(onClick = { onDeleteReminder(r.id) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete reminder")
                            }
                        }
                    }
                }
            }
        }

        // Privacy, DPDP & Demo Controls
        item {
            SectionHeader(title = "Privacy, DPDP & Account")
            Spacer(Modifier.height(8.dp))
            ClinicalCard {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        if (isLocalPreview) {
                            "Local Preview Mode is active. Data stays only in this session and is not synced to any database. Sign in anytime for private cloud storage."
                        } else {
                            "Consent-based storage isolated under your account UID in Firestore (DPDP framework aware)."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedButton(onClick = onLoadDemoData, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                        Text("Load Synthetic DEMONSTRATION DATA")
                    }
                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                val json = onExportJson()
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "application/json"
                                    putExtra(Intent.EXTRA_TEXT, json)
                                    putExtra(Intent.EXTRA_SUBJECT, "SwaDeh AI Personal Data Export")
                                }
                                try {
                                    context.startActivity(Intent.createChooser(intent, "Export Personal Data (JSON)"))
                                } catch (_: Exception) {
                                    Toast.makeText(context, "No app available to share the exported file.", Toast.LENGTH_SHORT).show()
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Export My Data (JSON)")
                    }
                    OutlinedButton(
                        onClick = { confirmDeleteOpen = true },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Delete All My Health Data")
                    }
                    Button(
                        onClick = onSignOut,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant, contentColor = MaterialTheme.colorScheme.onSurface),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("sign_out_button")
                    ) {
                        Icon(Icons.Rounded.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (isLocalPreview) "Exit Preview & Sign In" else "Sign Out")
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
