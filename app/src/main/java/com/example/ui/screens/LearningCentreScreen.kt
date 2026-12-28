package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AnatomyCatalog
import com.example.data.AppLanguage
import com.example.data.LearningMode
import com.example.data.LearningProgress
import com.example.ui.components.ClinicalCard
import com.example.ui.components.DisclaimerBanner
import com.example.ui.components.SectionHeader

@Composable
fun LearningCentreScreen(
    lang: AppLanguage,
    learningMode: LearningMode,
    progressList: List<LearningProgress>,
    initialOrganId: String?,
    onCompleteQuiz: (organId: String, score: Int, total: Int) -> Unit,
    onExploreIn3D: (String) -> Unit
) {
    var activeOrganId by remember(initialOrganId) { mutableStateOf(initialOrganId ?: "heart") }
    var selectedAnswers by remember(activeOrganId) { mutableStateOf<Map<Int, Int>>(emptyMap()) }
    var quizSubmitted by remember(activeOrganId) { mutableStateOf(false) }

    val activeOrgan = AnatomyCatalog.findById(activeOrganId)
    val completedMap = remember(progressList) { progressList.associateBy { it.organId } }
    val completedCount = completedMap.values.count { it.lessonCompleted }
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_learning_atlas_1798373650840)
    } else null

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                color = MaterialTheme.colorScheme.surface
            ) {
                Column {
                    AsyncImage(
                        model = R.drawable.img_learning_atlas_1798373650840,
                        contentDescription = "Frosted glass anatomical heart and lungs illustration",
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f)
                    )
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Smart Health Learning Centre", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                        Text(
                            "$completedCount of ${AnatomyCatalog.organs.size} organ lessons completed • Mode: ${learningMode.code}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        LinearProgressIndicator(
                            progress = { completedCount.toFloat() / AnatomyCatalog.organs.size.toFloat() },
                            color = com.example.ui.theme.SoftMintAccent,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(999.dp))
                        )
                    }
                }
            }
        }

        // Active Interactive Lesson
        item {
            ClinicalCard {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(activeOrgan.name.get(lang), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text(activeOrgan.system.get(lang), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        }
                        OutlinedButton(
                            onClick = { onExploreIn3D(activeOrgan.id) },
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.Rounded.AccessibilityNew, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("3D")
                        }
                    }

                    Text("Structure & Location", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                    Text(activeOrgan.location.get(lang), style = MaterialTheme.typography.bodyMedium)

                    Text("Function", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                    Text(
                        if (learningMode == LearningMode.EVERYDAY) activeOrgan.everydayFunction.get(lang)
                        else activeOrgan.studentFunction.get(lang),
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Text("How It Works", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                    Text(activeOrgan.howItWorks.get(lang), style = MaterialTheme.typography.bodyMedium)

                    Text("Preventive Awareness", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                    Text("• " + activeOrgan.prevention.joinToString("\n• "), style = MaterialTheme.typography.bodySmall)

                    if (activeOrgan.quiz.isNotEmpty()) {
                        Spacer(Modifier.height(4.dp))
                        Text("Quick Knowledge Check", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        activeOrgan.quiz.forEachIndexed { qIdx, q ->
                            Text(q.prompt.get(lang), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                q.options.forEachIndexed { optIdx, opt ->
                                    val chosen = selectedAnswers[qIdx] == optIdx
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (quizSubmitted && optIdx == q.correctIndex) {
                                            MaterialTheme.colorScheme.tertiaryContainer
                                        } else if (chosen) {
                                            MaterialTheme.colorScheme.primaryContainer
                                        } else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                        onClick = {
                                            if (!quizSubmitted) {
                                                selectedAnswers = selectedAnswers + (qIdx to optIdx)
                                            }
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Icon(
                                                if (chosen) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                                contentDescription = null,
                                                tint = if (chosen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(opt.get(lang), style = MaterialTheme.typography.bodyMedium)
                                        }
                                    }
                                }
                            }
                            if (quizSubmitted) {
                                Text(q.explanation.get(lang), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                            }
                        }

                        val allAnswered = selectedAnswers.size == activeOrgan.quiz.size
                        if (!quizSubmitted && !allAnswered) {
                            Text(
                                "Answer all ${activeOrgan.quiz.size} questions to check your score.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Button(
                            onClick = {
                                if (quizSubmitted) {
                                    selectedAnswers = emptyMap()
                                    quizSubmitted = false
                                } else {
                                    val score = activeOrgan.quiz.indices.count { i -> selectedAnswers[i] == activeOrgan.quiz[i].correctIndex }
                                    quizSubmitted = true
                                    onCompleteQuiz(activeOrgan.id, score, activeOrgan.quiz.size)
                                }
                            },
                            enabled = quizSubmitted || allAnswered,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("submit_quiz_button")
                        ) {
                            Text(if (quizSubmitted) "Retake Quiz" else "Check Answer & Complete Lesson")
                        }
                    } else {
                        Button(
                            onClick = { onCompleteQuiz(activeOrgan.id, 1, 1) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text("Mark Lesson Completed")
                        }
                    }
                }
            }
        }

        // All Organ Modules Directory
        item { SectionHeader(title = "All Organ Modules") }
        items(AnatomyCatalog.organs.size) { idx ->
            val organ = AnatomyCatalog.organs[idx]
            val done = completedMap[organ.id]?.lessonCompleted == true
            ClinicalCard(onClick = { activeOrganId = organ.id }) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        if (done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                        contentDescription = if (done) "Completed" else "Not completed",
                        tint = if (done) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Column(Modifier.weight(1f)) {
                        Text(organ.name.get(lang), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text(organ.system.get(lang), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(
                        if (done) "Done" else "Open",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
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
