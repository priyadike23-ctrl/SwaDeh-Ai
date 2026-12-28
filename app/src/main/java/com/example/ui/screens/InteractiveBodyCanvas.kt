package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.FilterCenterFocus
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AnatomyCatalog
import com.example.data.AnatomyGuidanceCatalog
import com.example.data.AnatomyLayer
import com.example.data.AppLanguage
import com.example.data.SymptomLog
import com.example.ui.theme.LocalReducedMotion
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

internal enum class BodyAngle(val targetDeg: Float, val resId: Int) {
    FRONT(0f, R.drawable.img_body_front_1798398644932),
    RIGHT_SIDE(90f, R.drawable.img_body_side_right_1798398691765),
    BACK(180f, R.drawable.img_body_back_1798398691334),
    LEFT_SIDE(270f, R.drawable.img_body_side_left_1798398692045)
}

internal data class AngleHotspot(
    val organId: String,
    val nx: Float,
    val ny: Float,
    val primaryLayer: AnatomyLayer,
    val secondaryHighlight: Boolean = false
)

internal data class OrganFocusSpec(
    val organId: String,
    val preferredAngle: BodyAngle,
    val focusZoom: Float
)

internal data class OrganSymptomSummary(
    val organId: String,
    val count: Int,
    val maxSeverity: Int,
    val hasEmergency: Boolean,
    val latest: SymptomLog?
)

internal fun buildSymptomSummaryMap(symptoms: List<SymptomLog>): Map<String, OrganSymptomSummary> {
    return symptoms
        .groupBy { it.organId.ifBlank { it.bodyPartId }.lowercase() }
        .mapValues { (organId, list) ->
            val maxSev = list.maxOfOrNull { it.severity.toInt() } ?: 0
            val emergency = list.any { it.emergencyFlag || it.severity >= 8L }
            OrganSymptomSummary(
                organId = organId,
                count = list.size,
                maxSeverity = maxSev,
                hasEmergency = emergency,
                latest = list.firstOrNull()
            )
        }
}

private val ORGAN_FOCUS_SPECS: Map<String, OrganFocusSpec> = mapOf(
    "brain" to OrganFocusSpec("brain", BodyAngle.FRONT, 1.95f),
    "thyroid" to OrganFocusSpec("thyroid", BodyAngle.FRONT, 2.15f),
    "lungs" to OrganFocusSpec("lungs", BodyAngle.FRONT, 1.75f),
    "heart" to OrganFocusSpec("heart", BodyAngle.FRONT, 2.05f),
    "liver" to OrganFocusSpec("liver", BodyAngle.FRONT, 1.95f),
    "stomach" to OrganFocusSpec("stomach", BodyAngle.LEFT_SIDE, 1.95f),
    "pancreas" to OrganFocusSpec("pancreas", BodyAngle.FRONT, 2.10f),
    "kidneys" to OrganFocusSpec("kidneys", BodyAngle.BACK, 2.00f),
    "intestines" to OrganFocusSpec("intestines", BodyAngle.FRONT, 1.75f),
    "bladder" to OrganFocusSpec("bladder", BodyAngle.FRONT, 2.05f)
)

// Exact normalized coordinates verified against each 3:4 photorealistic studio render
private val ANGLE_HOTSPOTS: Map<BodyAngle, List<AngleHotspot>> = mapOf(
    BodyAngle.FRONT to listOf(
        AngleHotspot("brain", 0.50f, 0.095f, AnatomyLayer.NERVOUS),
        AngleHotspot("thyroid", 0.50f, 0.240f, AnatomyLayer.ORGANS),
        AngleHotspot("lungs", 0.425f, 0.355f, AnatomyLayer.RESPIRATORY),
        AngleHotspot("heart", 0.520f, 0.365f, AnatomyLayer.CIRCULATORY),
        AngleHotspot("liver", 0.455f, 0.455f, AnatomyLayer.DIGESTIVE),
        AngleHotspot("stomach", 0.545f, 0.482f, AnatomyLayer.DIGESTIVE),
        AngleHotspot("pancreas", 0.495f, 0.518f, AnatomyLayer.DIGESTIVE),
        AngleHotspot("intestines", 0.495f, 0.588f, AnatomyLayer.DIGESTIVE),
        AngleHotspot("bladder", 0.500f, 0.692f, AnatomyLayer.ORGANS),
        AngleHotspot("kidneys", 0.415f, 0.500f, AnatomyLayer.ORGANS, secondaryHighlight = true)
    ),
    BodyAngle.RIGHT_SIDE to listOf(
        AngleHotspot("brain", 0.495f, 0.095f, AnatomyLayer.NERVOUS),
        AngleHotspot("thyroid", 0.540f, 0.242f, AnatomyLayer.ORGANS),
        AngleHotspot("lungs", 0.478f, 0.360f, AnatomyLayer.RESPIRATORY),
        AngleHotspot("heart", 0.540f, 0.395f, AnatomyLayer.CIRCULATORY, secondaryHighlight = true),
        AngleHotspot("liver", 0.505f, 0.462f, AnatomyLayer.DIGESTIVE),
        AngleHotspot("stomach", 0.562f, 0.490f, AnatomyLayer.DIGESTIVE, secondaryHighlight = true),
        AngleHotspot("pancreas", 0.530f, 0.522f, AnatomyLayer.DIGESTIVE, secondaryHighlight = true),
        AngleHotspot("kidneys", 0.455f, 0.528f, AnatomyLayer.ORGANS),
        AngleHotspot("intestines", 0.545f, 0.588f, AnatomyLayer.DIGESTIVE),
        AngleHotspot("bladder", 0.545f, 0.690f, AnatomyLayer.ORGANS)
    ),
    BodyAngle.BACK to listOf(
        AngleHotspot("brain", 0.500f, 0.095f, AnatomyLayer.NERVOUS),
        AngleHotspot("lungs", 0.435f, 0.362f, AnatomyLayer.RESPIRATORY),
        AngleHotspot("liver", 0.538f, 0.460f, AnatomyLayer.DIGESTIVE, secondaryHighlight = true),
        AngleHotspot("stomach", 0.462f, 0.475f, AnatomyLayer.DIGESTIVE, secondaryHighlight = true),
        AngleHotspot("kidneys", 0.500f, 0.522f, AnatomyLayer.ORGANS),
        AngleHotspot("intestines", 0.500f, 0.592f, AnatomyLayer.DIGESTIVE),
        AngleHotspot("bladder", 0.500f, 0.692f, AnatomyLayer.ORGANS, secondaryHighlight = true)
    ),
    BodyAngle.LEFT_SIDE to listOf(
        AngleHotspot("brain", 0.485f, 0.095f, AnatomyLayer.NERVOUS),
        AngleHotspot("thyroid", 0.488f, 0.242f, AnatomyLayer.ORGANS),
        AngleHotspot("lungs", 0.530f, 0.355f, AnatomyLayer.RESPIRATORY),
        AngleHotspot("heart", 0.475f, 0.382f, AnatomyLayer.CIRCULATORY),
        AngleHotspot("liver", 0.440f, 0.455f, AnatomyLayer.DIGESTIVE, secondaryHighlight = true),
        AngleHotspot("stomach", 0.495f, 0.480f, AnatomyLayer.DIGESTIVE),
        AngleHotspot("pancreas", 0.458f, 0.518f, AnatomyLayer.DIGESTIVE, secondaryHighlight = true),
        AngleHotspot("kidneys", 0.555f, 0.498f, AnatomyLayer.ORGANS),
        AngleHotspot("intestines", 0.485f, 0.588f, AnatomyLayer.DIGESTIVE),
        AngleHotspot("bladder", 0.495f, 0.690f, AnatomyLayer.ORGANS)
    )
)

private const val IMAGE_ASPECT = 3f / 4f

private fun normalizeDeg(angle: Float): Float {
    var d = angle % 360f
    if (d < 0f) d += 360f
    return d
}

private fun shortestDeltaDeg(fromDeg: Float, toDeg: Float): Float {
    var delta = (toDeg - fromDeg) % 360f
    if (delta > 180f) delta -= 360f
    if (delta < -180f) delta += 360f
    return delta
}

private fun angleWeight(currentDeg: Float, anchorDeg: Float): Float {
    val diff = abs(shortestDeltaDeg(currentDeg, anchorDeg))
    return (1f - diff / 90f).coerceIn(0f, 1f)
}

private fun nearestAngle(deg: Float): BodyAngle {
    val n = normalizeDeg(deg)
    return when {
        n < 45f || n >= 315f -> BodyAngle.FRONT
        n < 135f -> BodyAngle.RIGHT_SIDE
        n < 225f -> BodyAngle.BACK
        else -> BodyAngle.LEFT_SIDE
    }
}

/**
 * Museum-grade Multi-Angle 360° Human Anatomy Explorer Stage.
 * Renders 4 matched photorealistic studio renders (Front, Right Side, Back, Left Side)
 * with smooth turntable rotation, 3D perspective parallax, pinch-zoom, automatic
 * angle focusing when selecting organs (e.g., Back view for Kidneys, Left Side for Stomach),
 * glowing symptom alert beacons, and clean uncrowded top/bottom controls.
 */
@Composable
internal fun InteractiveBodyViewport(
    lang: AppLanguage,
    studioDark: Boolean,
    selectedOrganId: String?,
    activeLayers: Set<AnatomyLayer>,
    symptomSummaryMap: Map<String, OrganSymptomSummary>,
    isolateOrgan: Boolean,
    autoRotate: Boolean,
    overlayOpacity: Float,
    showLayersPanel: Boolean,
    onSelectOrgan: (String) -> Unit,
    onResetSelection: () -> Unit,
    onToggleIsolate: () -> Unit,
    onToggleAutoRotate: () -> Unit,
    onToggleStudioDark: () -> Unit,
    onToggleLayersPanel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reducedMotion = LocalReducedMotion.current
    val density = LocalDensity.current
    val isInspection = LocalInspectionMode.current

    var targetOrbitDeg by remember { mutableFloatStateOf(0f) }
    var targetZoom by remember { mutableFloatStateOf(1f) }
    var targetPanX by remember { mutableFloatStateOf(0f) }
    var targetPanY by remember { mutableFloatStateOf(0f) }
    var pulseClock by remember { mutableFloatStateOf(0f) }

    // Automatically spin to the clearest anatomical angle & gently zoom on selected organ
    LaunchedEffect(selectedOrganId, isolateOrgan) {
        if (selectedOrganId == null) {
            targetZoom = 1f
            targetPanX = 0f
            targetPanY = 0f
        } else {
            val spec = ORGAN_FOCUS_SPECS[selectedOrganId]
            val bestAngle = spec?.preferredAngle ?: BodyAngle.FRONT
            targetOrbitDeg += shortestDeltaDeg(targetOrbitDeg, bestAngle.targetDeg)
            val spot = ANGLE_HOTSPOTS[bestAngle]?.firstOrNull { it.organId == selectedOrganId }
            val z = if (isolateOrgan) {
                ((spec?.focusZoom ?: 1.9f) + 0.25f).coerceAtMost(2.6f)
            } else {
                spec?.focusZoom ?: 1.85f
            }
            targetZoom = z
            if (spot != null) {
                targetPanX = (0.5f - spot.nx)
                targetPanY = (0.5f - spot.ny)
            }
        }
    }

    // Subtle organic pulse + optional 360° turntable auto-spin
    LaunchedEffect(reducedMotion, autoRotate) {
        if (reducedMotion) {
            pulseClock = 0f
            return@LaunchedEffect
        }
        var lastNanos = 0L
        while (true) {
            withFrameNanos { now ->
                if (lastNanos == 0L) {
                    lastNanos = now
                } else {
                    val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                    lastNanos = now
                    pulseClock += dt
                    if (autoRotate) {
                        targetOrbitDeg += dt * 32f
                    }
                }
            }
        }
    }

    val animOrbitDeg by animateFloatAsState(
        targetValue = targetOrbitDeg,
        animationSpec = if (reducedMotion || autoRotate) tween(0) else spring(stiffness = 180f, dampingRatio = 0.86f),
        label = "turntable_deg"
    )
    val animZoom by animateFloatAsState(
        targetValue = targetZoom,
        animationSpec = if (reducedMotion) tween(0) else spring(stiffness = 220f, dampingRatio = 0.86f),
        label = "turntable_zoom"
    )
    val animPanX by animateFloatAsState(
        targetValue = targetPanX,
        animationSpec = if (reducedMotion) tween(0) else spring(stiffness = 220f, dampingRatio = 0.86f),
        label = "turntable_pan_x"
    )
    val animPanY by animateFloatAsState(
        targetValue = targetPanY,
        animationSpec = if (reducedMotion) tween(0) else spring(stiffness = 220f, dampingRatio = 0.86f),
        label = "turntable_pan_y"
    )

    val pulse = if (reducedMotion) 0.55f else 0.5f + 0.5f * sin(pulseClock * 3.6f)
    val dominantAngle = nearestAngle(animOrbitDeg)
    val displayDeg = normalizeDeg(animOrbitDeg).roundToInt() % 360

    // Gentle 3D tilt illusion strictly between anchor angles
    val tiltDelta = shortestDeltaDeg(dominantAngle.targetDeg, animOrbitDeg)
    val subtleRotY = (tiltDelta * 0.22f).coerceIn(-12f, 12f)

    // Seamlessly blend with the studio image backdrop (#0E1B2E) so there are zero harsh rectangles
    val studioBg = if (studioDark) {
        Brush.verticalGradient(listOf(Color(0xFF0A1424), Color(0xFF0E1B2E), Color(0xFF08111E)))
    } else {
        Brush.verticalGradient(listOf(Color(0xFF10213A), Color(0xFF0E1B2E), Color(0xFF0B1728)))
    }
    val glassBg = Color(0xFF0A1526).copy(alpha = 0.86f)
    val glassBorder = Color(0xFF60A5FA).copy(alpha = 0.24f)

    Surface(
        modifier = modifier.semantics {
            contentDescription = AnatomyGuidanceCatalog.tapOrganTitle.get(lang)
        },
        shape = RoundedCornerShape(26.dp),
        border = BorderStroke(1.dp, glassBorder),
        color = Color(0xFF0E1B2E)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(studioBg)
        ) {
            // 1. Clean Top Angle Switcher Bar (completely outside the figure — NEVER overlaps head/brain!)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF081220).copy(alpha = 0.72f))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val angleTabs = listOf(
                    BodyAngle.FRONT to AnatomyGuidanceCatalog.frontView.get(lang),
                    BodyAngle.RIGHT_SIDE to AnatomyGuidanceCatalog.rightSideView.get(lang),
                    BodyAngle.BACK to AnatomyGuidanceCatalog.backView.get(lang),
                    BodyAngle.LEFT_SIDE to AnatomyGuidanceCatalog.leftSideView.get(lang)
                )
                angleTabs.forEach { (angle, label) ->
                    val isActive = dominantAngle == angle
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (isActive) Color(0xFF1D72F3) else Color.White.copy(alpha = 0.08f),
                        border = BorderStroke(
                            1.dp,
                            if (isActive) Color(0xFF60A5FA).copy(alpha = 0.7f) else Color.White.copy(alpha = 0.12f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 44.dp)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(999.dp))
                            .clickable {
                                targetOrbitDeg += shortestDeltaDeg(targetOrbitDeg, angle.targetDeg)
                            }
                            .testTag("anatomy_preset_${angle.name.lowercase()}")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isActive) Color.White else Color(0xFFCBD5E1),
                                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1
                            )
                        }
                    }
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color.White.copy(alpha = 0.08f)
                ) {
                    Text(
                        text = "${displayDeg}°",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF7DD3FC),
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                    )
                }
            }

            // 2. Main Seamless Anatomy Turntable Stage
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(0.dp))
                    .pointerInput(Unit) {
                        detectTransformGestures { _, pan, gestureZoom, _ ->
                            val nextZoom = (targetZoom * gestureZoom).coerceIn(1f, 2.8f)
                            if (nextZoom > 1.12f) {
                                val w = size.width.coerceAtLeast(1).toFloat()
                                val h = size.height.coerceAtLeast(1).toFloat()
                                val maxPan = (nextZoom - 1f) / (2f * nextZoom)
                                targetPanX = (targetPanX + pan.x / (w * nextZoom)).coerceIn(-maxPan - 0.14f, maxPan + 0.14f)
                                targetPanY = (targetPanY + pan.y / (h * nextZoom)).coerceIn(-maxPan - 0.14f, maxPan + 0.14f)
                            } else {
                                // Smooth horizontal drag spins the 360° photorealistic anatomy turntable
                                targetOrbitDeg -= pan.x * 0.42f
                                targetPanX = 0f
                                targetPanY = 0f
                            }
                            targetZoom = nextZoom
                        }
                    }
            ) {
                val boxW = constraints.maxWidth.toFloat().coerceAtLeast(1f)
                val boxH = constraints.maxHeight.toFloat().coerceAtLeast(1f)

                val fitScale = min(boxW / IMAGE_ASPECT, boxH)
                val imgW = fitScale * IMAGE_ASPECT
                val imgH = fitScale
                val imgLeft = (boxW - imgW) * 0.5f
                val imgTop = (boxH - imgH) * 0.5f

                // Turntable container holding all 4 matched photorealistic studio angles
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            cameraDistance = 16f * density.density
                            scaleX = animZoom
                            scaleY = animZoom
                            rotationY = subtleRotY
                            translationX = animPanX * imgW * animZoom
                            translationY = animPanY * imgH * animZoom
                        }
                ) {
                    val normDeg = normalizeDeg(animOrbitDeg)
                    BodyAngle.entries.forEach { angle ->
                        val w = angleWeight(normDeg, angle.targetDeg)
                        if (w > 0.01f) {
                            val fallback = if (isInspection) painterResource(angle.resId) else null
                            AsyncImage(
                                model = angle.resId,
                                contentDescription = if (angle == dominantAngle) "Human anatomy ${angle.name.lowercase()} view" else null,
                                placeholder = fallback,
                                error = fallback,
                                contentScale = ContentScale.Fit,
                                alpha = (w * overlayOpacity.coerceIn(0.45f, 1f)).coerceIn(0f, 1f),
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }

                    // Soft radial studio spotlight & subtle layer highlight tint (no messy stick lines!)
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val activeSpots = ANGLE_HOTSPOTS[dominantAngle].orEmpty()
                        val selectedSpot = activeSpots.firstOrNull { it.organId == selectedOrganId }

                        // Subtle layer ambiance pulse when user filters to a specific system
                        val isFiltered = activeLayers.size < AnatomyLayer.entries.size
                        if (isFiltered) {
                            val tintColor = when {
                                AnatomyLayer.CIRCULATORY in activeLayers -> Color(0xFFEF4444)
                                AnatomyLayer.NERVOUS in activeLayers -> Color(0xFFFACC15)
                                AnatomyLayer.SKELETAL in activeLayers -> Color(0xFFBAE6FD)
                                AnatomyLayer.RESPIRATORY in activeLayers -> Color(0xFFF472B6)
                                AnatomyLayer.DIGESTIVE in activeLayers -> Color(0xFFFB923C)
                                else -> Color(0xFF38BDF8)
                            }
                            drawRect(
                                brush = Brush.radialGradient(
                                    colors = listOf(tintColor.copy(alpha = 0.14f + 0.06f * pulse), Color.Transparent),
                                    center = Offset(size.width * 0.5f, size.height * 0.45f),
                                    radius = size.minDimension * 0.58f
                                )
                            )
                        }

                        // Soft glowing anatomical beacon over selected or symptom-logged organ
                        if (selectedSpot != null) {
                            val cx = imgLeft + selectedSpot.nx * imgW
                            val cy = imgTop + selectedSpot.ny * imgH
                            val summary = symptomSummaryMap[selectedSpot.organId]
                            val glowColor = when {
                                summary?.hasEmergency == true -> Color(0xFFEF4444)
                                (summary?.count ?: 0) > 0 -> Color(0xFFF59E0B)
                                else -> Color(0xFF10B981)
                            }
                            if (isolateOrgan) {
                                drawRect(
                                    brush = Brush.radialGradient(
                                        colors = listOf(Color.Transparent, Color(0xFF040912).copy(alpha = 0.68f)),
                                        center = Offset(cx, cy),
                                        radius = imgW * 0.24f
                                    )
                                )
                            }
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(glowColor.copy(alpha = 0.42f + 0.18f * pulse), Color.Transparent),
                                    center = Offset(cx, cy),
                                    radius = imgW * 0.11f
                                ),
                                radius = imgW * 0.11f,
                                center = Offset(cx, cy)
                            )
                        }
                    }
                }

                // Subtle interactive hotspot pins synced exactly to the dominant angle
                val currentSpots = ANGLE_HOTSPOTS[dominantAngle].orEmpty()
                if (AnatomyLayer.ORGANS in activeLayers || selectedOrganId != null) {
                    currentSpots.forEach { spot ->
                        val organ = AnatomyCatalog.findById(spot.organId)
                        val summary = symptomSummaryMap[spot.organId]
                        val isSelected = selectedOrganId == spot.organId
                        val hasSymptom = (summary?.count ?: 0) > 0
                        val isUrgent = summary?.hasEmergency == true

                        // Keep view calm: hide secondary backside pins unless selected or symptom-logged
                        if (spot.secondaryHighlight && !isSelected && !hasSymptom) return@forEach

                        val isVisible = isSelected || hasSymptom ||
                            spot.primaryLayer in activeLayers ||
                            AnatomyLayer.ORGANS in activeLayers
                        if (!isVisible) return@forEach

                        val baseX = imgLeft + spot.nx * imgW
                        val baseY = imgTop + spot.ny * imgH
                        val centerX = boxW * 0.5f
                        val centerY = boxH * 0.5f
                        val cosT = kotlin.math.cos(subtleRotY * Math.PI.toFloat() / 180f)
                        val sx = centerX + (baseX - centerX) * animZoom * cosT + animPanX * imgW * animZoom
                        val sy = centerY + (baseY - centerY) * animZoom + animPanY * imgH * animZoom

                        if (sx < 18f || sx > boxW - 18f || sy < 18f || sy > boxH - 18f) return@forEach

                        val pinColor = when {
                            isUrgent -> Color(0xFFEF4444)
                            hasSymptom -> Color(0xFFF59E0B)
                            isSelected -> Color(0xFF10B981)
                            else -> Color(0xFF38BDF8)
                        }

                        val halfTouchPx = with(density) { 24.dp.toPx() }
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .offset { IntOffset((sx - halfTouchPx).roundToInt(), (sy - halfTouchPx).roundToInt()) }
                                .minimumInteractiveComponentSize()
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable { onSelectOrgan(spot.organId) }
                                .semantics {
                                    contentDescription = if (hasSymptom) {
                                        "${organ.name.get(lang)}, ${summary!!.count} symptom logged"
                                    } else {
                                        organ.name.get(lang)
                                    }
                                }
                                .testTag("body_hotspot_${spot.organId}")
                        ) {
                            if (isSelected || hasSymptom) {
                                val haloSize = if (isSelected) 30.dp + (9f * pulse).dp else 26.dp + (6f * pulse).dp
                                Box(
                                    modifier = Modifier
                                        .size(haloSize)
                                        .clip(CircleShape)
                                        .background(pinColor.copy(alpha = 0.25f + 0.16f * pulse))
                                        .border(
                                            width = if (isSelected) 2.dp else 1.5.dp,
                                            color = pinColor.copy(alpha = 0.90f),
                                            shape = CircleShape
                                        )
                                )
                            }
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(if (hasSymptom || isSelected) 18.dp else 11.dp)
                                    .clip(CircleShape)
                                    .background(pinColor)
                                    .border(1.8.dp, Color.White, CircleShape)
                            ) {
                                if (hasSymptom) {
                                    Text(
                                        text = summary!!.count.coerceAtMost(9).toString(),
                                        fontSize = 10.sp,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        // Crisp floating callout pill ONLY for the active selected organ
                        if (isSelected) {
                            val labelText = buildString {
                                append(organ.name.get(lang))
                                if (hasSymptom) {
                                    append(" • ${summary!!.maxSeverity}/10")
                                }
                            }
                            val pillOffsetY = if (sy > 72f) sy - with(density) { 46.dp.toPx() } else sy + with(density) { 26.dp.toPx() }
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = when {
                                    isUrgent -> Color(0xFFDC2626)
                                    hasSymptom -> Color(0xFFD97706)
                                    else -> Color(0xFF0A192F).copy(alpha = 0.94f)
                                },
                                border = BorderStroke(1.dp, pinColor.copy(alpha = 0.85f)),
                                modifier = Modifier.offset {
                                    val xPx = (sx - with(density) { 58.dp.toPx() }).coerceIn(10f, boxW - with(density) { 148.dp.toPx() })
                                    IntOffset(xPx.roundToInt(), pillOffsetY.roundToInt())
                                }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Box(Modifier.size(7.dp).clip(CircleShape).background(pinColor))
                                    Text(
                                        text = labelText,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }

                // Slim Right-Edge Glass Rail (Zoom, Isolate, 360° Auto-Spin, Reset)
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = glassBg,
                    border = BorderStroke(1.dp, glassBorder),
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 8.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        IconButton(
                            onClick = { targetZoom = (targetZoom + 0.38f).coerceIn(1f, 2.8f) },
                            modifier = Modifier.testTag("anatomy_zoom_in")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "Zoom in", tint = Color(0xFFF1F5F9), modifier = Modifier.size(20.dp))
                        }
                        HorizontalDivider(color = Color.White.copy(alpha = 0.14f), modifier = Modifier.width(22.dp))
                        IconButton(
                            onClick = {
                                val next = (targetZoom - 0.38f).coerceIn(1f, 2.8f)
                                targetZoom = next
                                if (next <= 1.12f) { targetPanX = 0f; targetPanY = 0f }
                            },
                            modifier = Modifier.testTag("anatomy_zoom_out")
                        ) {
                            Icon(Icons.Rounded.Remove, contentDescription = "Zoom out", tint = Color(0xFFF1F5F9), modifier = Modifier.size(20.dp))
                        }
                        HorizontalDivider(color = Color.White.copy(alpha = 0.14f), modifier = Modifier.width(22.dp))
                        IconButton(
                            enabled = selectedOrganId != null,
                            onClick = onToggleIsolate,
                            modifier = Modifier.testTag("anatomy_isolate_toggle")
                        ) {
                            Icon(
                                Icons.Rounded.FilterCenterFocus,
                                contentDescription = if (isolateOrgan) "Show full body" else "Focus organ",
                                tint = if (isolateOrgan) Color(0xFF34D399) else Color(0xFFF1F5F9).copy(alpha = if (selectedOrganId != null) 1f else 0.35f),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        HorizontalDivider(color = Color.White.copy(alpha = 0.14f), modifier = Modifier.width(22.dp))
                        IconButton(
                            enabled = !reducedMotion,
                            onClick = onToggleAutoRotate,
                            modifier = Modifier.testTag("anatomy_autorotate_toggle")
                        ) {
                            Icon(
                                if (autoRotate) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (autoRotate) "Pause 360 rotation" else "Auto rotate 360",
                                tint = if (autoRotate) Color(0xFF34D399) else Color(0xFFF1F5F9).copy(alpha = if (reducedMotion) 0.35f else 1f),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        HorizontalDivider(color = Color.White.copy(alpha = 0.14f), modifier = Modifier.width(22.dp))
                        IconButton(
                            onClick = {
                                targetOrbitDeg += shortestDeltaDeg(targetOrbitDeg, 0f)
                                targetZoom = 1f; targetPanX = 0f; targetPanY = 0f
                                onResetSelection()
                            },
                            modifier = Modifier.testTag("anatomy_reset")
                        ) {
                            Icon(Icons.Rounded.CenterFocusStrong, contentDescription = "Reset view", tint = Color(0xFFF1F5F9), modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }

            // 3. Clean Bottom Studio Bar (Layers toggle + drag hint + legend — NEVER overlaps legs/body!)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF081220).copy(alpha = 0.78f))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (showLayersPanel) Color(0xFF1D72F3) else Color.White.copy(alpha = 0.10f),
                    border = BorderStroke(1.dp, if (showLayersPanel) Color(0xFF60A5FA) else Color.White.copy(alpha = 0.14f)),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 40.dp)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(999.dp))
                        .clickable(onClick = onToggleLayersPanel)
                        .testTag("anatomy_layers_toggle")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(Icons.Rounded.Layers, contentDescription = AnatomyGuidanceCatalog.layersLabel.get(lang), tint = Color.White, modifier = Modifier.size(15.dp))
                        Text(
                            "${AnatomyGuidanceCatalog.layersLabel.get(lang)} (${activeLayers.size})",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LegendDot(Color(0xFF38BDF8), AnatomyGuidanceCatalog.legendOrgan.get(lang))
                    LegendDot(Color(0xFFF59E0B), AnatomyGuidanceCatalog.legendLogged.get(lang))
                    LegendDot(Color(0xFFEF4444), AnatomyGuidanceCatalog.legendUrgent.get(lang))
                }
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(Modifier.size(7.dp).clip(CircleShape).background(color))
        Text(label, style = MaterialTheme.typography.labelSmall, color = Color(0xFFE2E8F0), maxLines = 1)
    }
}
