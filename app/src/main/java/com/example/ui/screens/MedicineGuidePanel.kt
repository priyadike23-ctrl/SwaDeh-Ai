package com.example.ui.screens

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AnatomyCatalog
import com.example.data.AppLanguage
import com.example.data.MedicineGuideInfo
import com.example.data.MedicineGuideUiState
import com.example.data.MedicineStrings
import com.example.ui.components.ClinicalCard
import com.example.ui.theme.swadehColors
import kotlin.math.max

private fun downscaleBitmapIfNeeded(src: Bitmap, maxDim: Int = 1280): Bitmap {
    val largest = max(src.width, src.height)
    if (largest <= maxDim) return src
    val scale = maxDim.toFloat() / largest.toFloat()
    val w = (src.width * scale).toInt().coerceAtLeast(1)
    val h = (src.height * scale).toInt().coerceAtLeast(1)
    return Bitmap.createScaledBitmap(src, w, h, true)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun MedicineGuidePanel(
    lang: AppLanguage,
    state: MedicineGuideUiState,
    scannedCode: String,
    isSpeaking: Boolean,
    onIdentifyMedicine: (query: String, bitmap: Bitmap?) -> Unit,
    onClearMedicine: () -> Unit,
    onOpenOrgan3D: (String) -> Unit,
    onSpeak: (String) -> Unit,
    onStopSpeak: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val ext = MaterialTheme.swadehColors

    var queryText by remember { mutableStateOf("") }
    var attachedBitmap by remember { mutableStateOf<Bitmap?>(null) }

    // Zero-permission Android Photo Picker for QR/barcode/pack images
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            try {
                val decoded = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    val src = ImageDecoder.createSource(context.contentResolver, uri)
                    ImageDecoder.decodeBitmap(src) { decoder, _, _ ->
                        decoder.isMutableRequired = true
                    }
                } else {
                    @Suppress("DEPRECATION")
                    MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
                }
                val scaled = downscaleBitmapIfNeeded(decoded)
                attachedBitmap = scaled
                onIdentifyMedicine(queryText, scaled)
            } catch (_: Exception) {
                Toast.makeText(
                    context,
                    "Unable to read this photo. Please try another image or type the medicine name.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    // Zero-permission system camera intent for snapping medicine pack or QR code directly
    val cameraPreviewLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bmp ->
        if (bmp != null) {
            val scaled = downscaleBitmapIfNeeded(bmp)
            attachedBitmap = scaled
            onIdentifyMedicine(queryText, scaled)
        }
    }

    fun dial(number: String) {
        try {
            context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$number")))
        } catch (_: Exception) {
            Toast.makeText(context, "Please dial $number directly.", Toast.LENGTH_SHORT).show()
        }
    }

    val isLoading = state is MedicineGuideUiState.Loading

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(vertical = 4.dp)
    ) {
        // 1. Scanner & Input Card
        item {
            ClinicalCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f)) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Rounded.QrCodeScanner,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                MedicineStrings.cardTitle.get(lang),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                MedicineStrings.cardSubtitle.get(lang),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Dual Scan Actions (Camera + Photo Picker — zero broad storage permissions!)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                try {
                                    cameraPreviewLauncher.launch(null)
                                } catch (_: Exception) {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                }
                            },
                            enabled = !isLoading,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("medicine_scan_camera_btn")
                        ) {
                            Icon(Icons.Rounded.QrCodeScanner, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(MedicineStrings.scanCameraBtn.get(lang), maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            enabled = !isLoading,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("medicine_pick_photo_btn")
                        ) {
                            Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(MedicineStrings.pickPhotoBtn.get(lang), maxLines = 1)
                        }
                    }

                    // Preview thumbnail when a photo or QR image is attached
                    attachedBitmap?.let { bmp ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Image(
                                    bitmap = bmp.asImageBitmap(),
                                    contentDescription = MedicineStrings.photoAttachedLabel.get(lang),
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.size(56.dp).clip(RoundedCornerShape(10.dp))
                                )
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        MedicineStrings.photoAttachedLabel.get(lang),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    if (scannedCode.isNotBlank()) {
                                        Text(
                                            "${MedicineStrings.qrDetectedLabel.get(lang)}: $scannedCode",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            maxLines = 2
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = {
                                        attachedBitmap = null
                                        onClearMedicine()
                                    },
                                    modifier = Modifier.testTag("medicine_remove_photo_btn")
                                ) {
                                    Icon(Icons.Rounded.Close, contentDescription = MedicineStrings.clearBtn.get(lang))
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = queryText,
                        onValueChange = { queryText = it },
                        label = { Text(MedicineStrings.inputLabel.get(lang)) },
                        placeholder = { Text(MedicineStrings.inputPlaceholder.get(lang)) },
                        leadingIcon = {
                            Icon(Icons.Rounded.Medication, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("medicine_name_input")
                    )

                    // Quick starter chips (calling real Gemini AI, never hardcoded responses!)
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MedicineStrings.quickExamples.forEach { example ->
                            AssistChip(
                                onClick = {
                                    queryText = example
                                    attachedBitmap = null
                                    onIdentifyMedicine(example, null)
                                },
                                label = { Text(example) }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onIdentifyMedicine(queryText, attachedBitmap) },
                            enabled = !isLoading && (queryText.isNotBlank() || attachedBitmap != null),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("medicine_analyze_btn")
                        ) {
                            Text(MedicineStrings.analyzeBtn.get(lang), fontWeight = FontWeight.SemiBold, maxLines = 1)
                        }
                        if (state !is MedicineGuideUiState.Idle || queryText.isNotBlank() || attachedBitmap != null) {
                            OutlinedButton(
                                onClick = {
                                    queryText = ""
                                    attachedBitmap = null
                                    onClearMedicine()
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.height(48.dp).testTag("medicine_clear_btn")
                            ) {
                                Text(MedicineStrings.clearBtn.get(lang))
                            }
                        }
                    }
                }
            }
        }

        // 2. Loading / Error / Structured Result
        when (state) {
            is MedicineGuideUiState.Idle -> Unit

            is MedicineGuideUiState.Loading -> {
                item {
                    ClinicalCard {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
                            Text(
                                text = state.statusText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            is MedicineGuideUiState.Error -> {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                        modifier = Modifier.fillMaxWidth().testTag("medicine_error_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                                Text(
                                    text = state.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            OutlinedButton(
                                onClick = { onIdentifyMedicine(queryText, attachedBitmap) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text(MedicineStrings.retryBtn.get(lang))
                            }
                        }
                    }
                }
            }

            is MedicineGuideUiState.Success -> {
                val info = state.info
                item {
                    MedicineResultCard(
                        info = info,
                        lang = lang,
                        isSpeaking = isSpeaking,
                        onSpeak = onSpeak,
                        onStopSpeak = onStopSpeak,
                        onOpenOrgan3D = onOpenOrgan3D,
                        onCall = ::dial,
                        mintContainer = ext.mintContainer,
                        onMintContainer = ext.onMintContainer,
                        mintTint = ext.mint,
                        warningContainer = ext.warningContainer,
                        onWarningContainer = ext.onWarningContainer,
                        warningTint = ext.warning
                    )
                }
            }
        }

        // 3. Always-visible educational disclaimer
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = MedicineStrings.disclaimer.get(lang),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(12.dp)
                )
            }
            Spacer(Modifier.height(6.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MedicineResultCard(
    info: MedicineGuideInfo,
    lang: AppLanguage,
    isSpeaking: Boolean,
    onSpeak: (String) -> Unit,
    onStopSpeak: () -> Unit,
    onOpenOrgan3D: (String) -> Unit,
    onCall: (String) -> Unit,
    mintContainer: Color,
    onMintContainer: Color,
    mintTint: Color,
    warningContainer: Color,
    onWarningContainer: Color,
    warningTint: Color
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Header + Active Salt + QR Badge + TTS + Related Organs
        ClinicalCard {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            info.medicineName,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        if (info.activeIngredient.isNotBlank()) {
                            Text(
                                info.activeIngredient,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        if (info.category.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = mintContainer
                            ) {
                                Text(
                                    info.category,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = onMintContainer,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                    IconButton(
                        onClick = {
                            if (isSpeaking) onStopSpeak() else onSpeak(info.toReadableText())
                        },
                        modifier = Modifier.testTag("medicine_tts_btn")
                    ) {
                        Icon(
                            if (isSpeaking) Icons.Rounded.Stop else Icons.Rounded.VolumeUp,
                            contentDescription = if (isSpeaking) "Stop narration" else "Read aloud",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                if (info.scannedCode.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.QrCodeScanner, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.secondary)
                            Text(
                                "${MedicineStrings.qrDetectedLabel.get(lang)}: ${info.scannedCode}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                maxLines = 2
                            )
                        }
                    }
                }

                if (info.confidenceNote.isNotBlank()) {
                    Text(
                        info.confidenceNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (info.relatedOrgans.isNotEmpty()) {
                    Text(
                        MedicineStrings.relatedOrgansTitle.get(lang),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        info.relatedOrgans.forEach { organId ->
                            val organ = AnatomyCatalog.findById(organId)
                            AssistChip(
                                onClick = { onOpenOrgan3D(organId) },
                                leadingIcon = {
                                    Icon(Icons.Rounded.AccessibilityNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                },
                                label = { Text(organ.name.get(lang)) }
                            )
                        }
                    }
                }
            }
        }

        // Uses & Symptoms
        if (info.usesAndSymptoms.isNotEmpty()) {
            MedicineBulletCard(
                title = MedicineStrings.usesTitle.get(lang),
                icon = Icons.Rounded.CheckCircleOutline,
                tint = mintTint,
                containerColor = mintContainer.copy(alpha = 0.35f),
                titleColor = onMintContainer,
                items = info.usesAndSymptoms
            )
        }

        // How It Works & Effect on Body
        if (info.howItWorks.isNotBlank()) {
            ClinicalCard {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Science, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                        Text(
                            MedicineStrings.howItWorksTitle.get(lang),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Text(info.howItWorks, style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        // When & How to Take (General label guidance)
        if (info.whenToTake.isNotEmpty()) {
            MedicineBulletCard(
                title = MedicineStrings.whenToTakeTitle.get(lang),
                icon = Icons.Rounded.Schedule,
                tint = MaterialTheme.colorScheme.primary,
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f),
                titleColor = MaterialTheme.colorScheme.onPrimaryContainer,
                items = info.whenToTake
            )
        }

        // Expected Results & Relief Timeline
        if (info.expectedResults.isNotBlank()) {
            ClinicalCard(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.32f)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.TrendingUp, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(20.dp))
                        Text(
                            MedicineStrings.resultsTitle.get(lang),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                    Text(info.expectedResults, style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        // Possible Side Effects & Precautions
        if (info.sideEffects.isNotEmpty()) {
            MedicineBulletCard(
                title = MedicineStrings.sideEffectsTitle.get(lang),
                icon = Icons.Rounded.WarningAmber,
                tint = warningTint,
                containerColor = warningContainer.copy(alpha = 0.32f),
                titleColor = onWarningContainer,
                items = info.sideEffects
            )
        }
        if (info.precautionsAndAvoid.isNotEmpty()) {
            MedicineBulletCard(
                title = MedicineStrings.precautionsTitle.get(lang),
                icon = Icons.Rounded.Block,
                tint = warningTint,
                containerColor = warningContainer.copy(alpha = 0.45f),
                titleColor = onWarningContainer,
                items = info.precautionsAndAvoid
            )
        }

        // Urgent Warning Signs + 112 / 108 call actions
        if (info.warningSigns.isNotEmpty()) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error)
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(20.dp))
                        Text(
                            MedicineStrings.warningSignsTitle.get(lang),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                    info.warningSigns.forEach { sign ->
                        Text("• $sign", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onErrorContainer)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = { onCall("112") },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(MedicineStrings.call112.get(lang), maxLines = 1, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = { onCall("108") },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(MedicineStrings.call108.get(lang), maxLines = 1)
                        }
                    }
                }
            }
        }

        // Questions to ask doctor / pharmacist
        if (info.pharmacistQuestions.isNotEmpty()) {
            MedicineBulletCard(
                title = MedicineStrings.askPharmacistTitle.get(lang),
                icon = Icons.Rounded.HelpOutline,
                tint = MaterialTheme.colorScheme.primary,
                containerColor = MaterialTheme.colorScheme.surface,
                titleColor = MaterialTheme.colorScheme.primary,
                items = info.pharmacistQuestions
            )
        }
    }
}

@Composable
private fun MedicineBulletCard(
    title: String,
    icon: ImageVector,
    tint: Color,
    containerColor: Color,
    titleColor: Color,
    items: List<String>
) {
    ClinicalCard(containerColor = containerColor) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier.size(26.dp).clip(CircleShape).background(tint.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
                }
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = titleColor)
            }
            items.forEach { bullet ->
                Text("• $bullet", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}
