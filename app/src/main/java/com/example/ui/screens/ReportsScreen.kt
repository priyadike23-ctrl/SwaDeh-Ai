package com.example.ui.screens

import android.graphics.ImageDecoder
import android.os.Build
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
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
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DocumentScanner
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.SafetyEngine
import com.example.data.AiResponseState
import com.example.data.AnatomyCatalog
import com.example.data.AppLanguage
import com.example.data.MedicalReport
import com.example.ui.components.ClinicalCard
import com.example.ui.components.DemoDataBadge
import com.example.ui.components.DisclaimerBanner
import com.example.ui.components.SectionHeader

@Composable
fun ReportsScreen(
    lang: AppLanguage,
    todayKey: String,
    reports: List<MedicalReport>,
    ocrLoading: Boolean,
    reportAiState: AiResponseState,
    onExtractBitmap: (android.graphics.Bitmap, (String) -> Unit) -> Unit,
    onAnalyzeAndSave: (title: String, reportDate: String, labName: String, sourceType: String, testsText: String, userVerified: Boolean) -> Unit,
    onDeleteReport: (String) -> Unit,
    onHighlightOrganIn3D: (String) -> Unit
) {
    val context = LocalContext.current
    var title by remember { mutableStateOf("") }
    var reportDate by remember { mutableStateOf(todayKey) }
    var labName by remember { mutableStateOf("") }
    var testsText by remember { mutableStateOf("") }
    var sourceType by remember { mutableStateOf("MANUAL") }
    var userVerified by remember { mutableStateOf(false) }

    val matchedMarkers = remember(testsText) { SafetyEngine.matchKnownLabMarkers(testsText) }

    // Zero-permission Android Photo Picker per Google Play policy!
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            try {
                val bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    val src = ImageDecoder.createSource(context.contentResolver, uri)
                    ImageDecoder.decodeBitmap(src) { decoder, _, _ ->
                        decoder.isMutableRequired = true
                    }
                } else {
                    @Suppress("DEPRECATION")
                    MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
                }
                sourceType = "IMAGE_OCR"
                onExtractBitmap(bitmap) { extracted ->
                    testsText = extracted
                    userVerified = false
                }
            } catch (_: Exception) {
                Toast.makeText(
                    context,
                    "Unable to read this image. Please try another photo or enter values manually.",
                    Toast.LENGTH_SHORT
                ).show()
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
                Text("Medical Report Explainer", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "Scan a report photo using the privacy-safe Photo Picker or type lab values manually. Always verify extracted digits before saving.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Upload & Verify Form
        item {
            ClinicalCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        enabled = !ocrLoading,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("scan_report_image_button")
                    ) {
                        if (ocrLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(8.dp))
                            Text("Extracting visible lab text…")
                        } else {
                            Icon(Icons.Rounded.DocumentScanner, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Scan Report Image (Photo Picker)")
                        }
                    }

                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Report title") },
                        placeholder = { Text("e.g., Complete Blood Count / Thyroid Panel") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = reportDate,
                            onValueChange = { reportDate = it },
                            label = { Text("Date") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = labName,
                            onValueChange = { labName = it },
                            label = { Text("Lab (optional)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = testsText,
                        onValueChange = { testsText = it },
                        label = { Text("Extracted test names, values, units & ref ranges") },
                        placeholder = { Text("Hemoglobin: 13.8 g/dL (Ref 13.0–17.0)\nTSH: 2.1 uIU/mL (Ref 0.4–4.0)") },
                        minLines = 3,
                        maxLines = 7,
                        modifier = Modifier.fillMaxWidth().testTag("report_values_input")
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = userVerified, onCheckedChange = { userVerified = it })
                        Text(
                            "I verified these values & units against my original report.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Button(
                        onClick = {
                            onAnalyzeAndSave(
                                title.ifBlank { "Lab Report" },
                                reportDate,
                                labName,
                                sourceType,
                                testsText,
                                userVerified
                            )
                        },
                        enabled = testsText.isNotBlank() && reportAiState !is AiResponseState.Loading,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("explain_report_button")
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Explain & Save Privately")
                    }
                }
            }
        }

        // Instant Organ System Marker Mapping
        if (matchedMarkers.isNotEmpty()) {
            item {
                SectionHeader(title = "Detected Marker-to-Organ Links")
                Spacer(Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    matchedMarkers.forEach { marker ->
                        val organ = AnatomyCatalog.findById(marker.mappedOrganId)
                        ClinicalCard(containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.4f)) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text(marker.markerName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                    OutlinedButton(
                                        onClick = { onHighlightOrganIn3D(marker.mappedOrganId) },
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Icon(Icons.Rounded.AccessibilityNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(organ.name.get(lang))
                                    }
                                }
                                Text(marker.educationalSummary, style = MaterialTheme.typography.bodySmall)
                                Text(marker.statusHint, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }

        // Streaming AI Explanation
        when (reportAiState) {
            is AiResponseState.Loading -> item {
                ClinicalCard {
                    Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp)
                        Text("Explaining markers with cautious educational context…")
                    }
                }
            }
            is AiResponseState.Streaming, is AiResponseState.Success -> {
                val txt = if (reportAiState is AiResponseState.Streaming) reportAiState.text else (reportAiState as AiResponseState.Success).text
                item {
                    ClinicalCard {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("AI Educational Explanation", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                            Text(txt, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
            is AiResponseState.Error -> item {
                ClinicalCard(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f)) {
                    Text(reportAiState.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.padding(16.dp))
                }
            }
            is AiResponseState.Idle -> Unit
        }

        // Saved Reports History
        item { SectionHeader(title = "Saved Reports (${reports.size})") }
        if (reports.isEmpty()) {
            item {
                com.example.ui.components.EmptyStateCard(
                    icon = Icons.Rounded.DocumentScanner,
                    title = "No reports saved yet",
                    body = "Scan a photo of your lab report or type test values above to get a plain-language explanation."
                )
            }
        } else {
            items(reports.size) { idx ->
                val r = reports[idx]
                ClinicalCard {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(r.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                Text("${r.reportDate} • ${r.sourceType}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (r.sampleData) DemoDataBadge(lang)
                            IconButton(onClick = { onDeleteReport(r.id) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete report")
                            }
                        }
                        Text(r.testsText, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (r.aiExplanation.isNotBlank()) {
                            Text(r.aiExplanation, style = MaterialTheme.typography.bodySmall)
                        }
                        OutlinedButton(
                            onClick = { onHighlightOrganIn3D(r.mappedOrganId) },
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.Rounded.AccessibilityNew, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Highlight ${AnatomyCatalog.findById(r.mappedOrganId).name.get(lang)} in 3D")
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
