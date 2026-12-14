package com.example.features.learning_path

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.PersianUtils.toFa
import com.example.data.curriculum.CurriculumRepository
import com.example.data.models.CurriculumLevel
import com.example.data.repository.AppLearningState
import com.example.shared.components.GlowingProgressBar
import com.example.ui.theme.CodeToAccentMint
import com.example.ui.theme.CodeToBackground
import com.example.ui.theme.CodeToBorder
import com.example.ui.theme.CodeToMainText
import com.example.ui.theme.CodeToPrimaryBlue
import com.example.ui.theme.CodeToSecondaryPurple
import com.example.ui.theme.CodeToSecondaryText
import com.example.ui.theme.CodeToSurface
import com.example.ui.theme.CodeToSurfaceElevated
import com.example.ui.theme.CodeToSurfaceSecondary
import com.example.ui.theme.CodeToWarningYellow

@Composable
fun LearningPathScreen(
    state: AppLearningState,
    onOpenLesson: (String) -> Unit,
    onOpenQuiz: (String) -> Unit,
) {
    var expandedLevelId by remember { mutableStateOf(state.userProgress.currentLevel) }
    var searchQuery by remember { mutableStateOf("") }

    val filteredLevels = remember(searchQuery) {
        if (searchQuery.isBlank()) {
            CurriculumRepository.levels
        } else {
            val q = searchQuery.trim().lowercase()
            CurriculumRepository.levels.filter { lvl ->
                lvl.titleFa.lowercase().contains(q) ||
                    lvl.subtitleFa.lowercase().contains(q) ||
                    lvl.modules.any { m ->
                        m.titleFa.lowercase().contains(q) ||
                            m.lessons.any { l -> l.titleFa.lowercase().contains(q) }
                    }
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CodeToBackground),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "مسیر یادگیری پایتون",
                    style = MaterialTheme.typography.headlineMedium,
                    color = CodeToMainText,
                )
                Text(
                    text = "${CurriculumRepository.levels.size.toFa()} سطح • ${CurriculumRepository.allModules.size.toFa()} ماژول • ${CurriculumRepository.totalLessonsCount.toFa()} درس کامل",
                    style = MaterialTheme.typography.bodySmall,
                    color = CodeToAccentMint,
                )
                Spacer(Modifier.height(4.dp))
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("جستجوی درس، ماژول یا موضوع...", color = CodeToSecondaryText) },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = CodeToSecondaryText) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CodeToAccentMint,
                        unfocusedBorderColor = CodeToBorder,
                        focusedContainerColor = CodeToSurface,
                        unfocusedContainerColor = CodeToSurface,
                        focusedTextColor = CodeToMainText,
                        unfocusedTextColor = CodeToMainText,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("curriculum_search_input"),
                )
            }
        }

        items(filteredLevels, key = { it.id }) { level ->
            LevelAccordionCard(
                level = level,
                state = state,
                isExpanded = expandedLevelId == level.id || searchQuery.isNotBlank(),
                onToggleExpand = {
                    expandedLevelId = if (expandedLevelId == level.id) -1 else level.id
                },
                onOpenLesson = onOpenLesson,
                onOpenQuiz = onOpenQuiz,
            )
        }
    }
}

@Composable
private fun LevelAccordionCard(
    level: CurriculumLevel,
    state: AppLearningState,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onOpenLesson: (String) -> Unit,
    onOpenQuiz: (String) -> Unit,
) {
    val allLevelLessons = level.modules.flatMap { it.lessons }
    val completedInLevel = allLevelLessons.count { it.id in state.completedLessonIds }
    val progress = (completedInLevel.toFloat() / allLevelLessons.size.coerceAtLeast(1)).coerceIn(0f, 1f)
    val isLevelDone = completedInLevel == allLevelLessons.size && allLevelLessons.isNotEmpty()
    val accent = Color(level.accentColorHex)
    val examDone = state.quizProgressMap["LEVEL_${level.id}"]?.passed == true

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = CodeToSurface,
        border = BorderStroke(1.dp, if (isExpanded) accent.copy(alpha = 0.6f) else CodeToBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("level_card_${level.id}"),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleExpand() }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(accent.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = level.id.toFa(),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = accent,
                    )
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = level.titleFa,
                            style = MaterialTheme.typography.titleMedium,
                            color = CodeToMainText,
                        )
                        if (isLevelDone) {
                            Icon(
                                imageVector = Icons.Filled.WorkspacePremium,
                                contentDescription = level.badgeTitleFa,
                                tint = CodeToWarningYellow,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                    Text(
                        text = level.subtitleFa,
                        style = MaterialTheme.typography.bodySmall,
                        color = CodeToSecondaryText,
                    )
                    Spacer(Modifier.height(2.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        GlowingProgressBar(
                            progress = progress,
                            heightDp = 7,
                            startColor = accent,
                            endColor = CodeToAccentMint,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = "${completedInLevel.toFa()}/${allLevelLessons.size.toFa()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = CodeToSecondaryText,
                        )
                    }
                }

                Icon(
                    imageVector = if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = "باز و بسته کردن سطح",
                    tint = CodeToSecondaryText,
                )
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CodeToSurfaceSecondary.copy(alpha = 0.55f))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = level.introductionFa,
                        style = MaterialTheme.typography.bodySmall,
                        color = CodeToSecondaryText,
                    )

                    level.modules.forEach { module ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = CodeToSurface,
                            border = BorderStroke(1.dp, CodeToBorder),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "ماژول ${module.order.toFa()}: ${module.titleFa}",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = CodeToMainText,
                                        )
                                        Text(
                                            text = module.descriptionFa,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CodeToSecondaryText,
                                        )
                                    }
                                    val modQuizPassed = state.quizProgressMap["MOD_${module.id}"]?.passed == true
                                    TextButton(onClick = { onOpenQuiz("MOD_${module.id}") }) {
                                        Icon(
                                            imageVector = Icons.Filled.Quiz,
                                            contentDescription = "آزمون ماژول",
                                            tint = if (modQuizPassed) CodeToAccentMint else CodeToWarningYellow,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = if (modQuizPassed) "قبول شد" else "آزمون",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (modQuizPassed) CodeToAccentMint else CodeToWarningYellow,
                                        )
                                    }
                                }

                                module.lessons.forEach { lesson ->
                                    val isDone = lesson.id in state.completedLessonIds
                                    val isUnlocked = CurriculumRepository.isLessonUnlocked(lesson.id, state.completedLessonIds)
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (isDone) CodeToAccentMint.copy(alpha = 0.08f) else CodeToSurfaceElevated.copy(alpha = 0.5f),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable(enabled = isUnlocked) { onOpenLesson(lesson.id) }
                                            .testTag("lesson_item_${lesson.id}"),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(30.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        when {
                                                            isDone -> CodeToAccentMint.copy(alpha = 0.2f)
                                                            isUnlocked -> CodeToPrimaryBlue.copy(alpha = 0.22f)
                                                            else -> CodeToSurfaceSecondary
                                                        }
                                                    ),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Icon(
                                                    imageVector = when {
                                                        isDone -> Icons.Filled.CheckCircle
                                                        isUnlocked -> Icons.Filled.PlayArrow
                                                        else -> Icons.Filled.Lock
                                                    },
                                                    contentDescription = null,
                                                    tint = when {
                                                        isDone -> CodeToAccentMint
                                                        isUnlocked -> CodeToMainText
                                                        else -> CodeToSecondaryText
                                                    },
                                                    modifier = Modifier.size(16.dp),
                                                )
                                            }
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = lesson.titleFa,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = if (isUnlocked) CodeToMainText else CodeToSecondaryText,
                                                )
                                                Text(
                                                    text = "${lesson.estimatedMinutes.toFa()} دقیقه • +${lesson.xpReward.toFa()} XP",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = CodeToSecondaryText,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Level Final Exam CTA
                    OutlinedButton(
                        onClick = { onOpenQuiz("LEVEL_${level.id}") },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, if (examDone) CodeToAccentMint else CodeToSecondaryPurple),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("level_exam_button_${level.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.WorkspacePremium,
                            contentDescription = null,
                            tint = if (examDone) CodeToAccentMint else CodeToWarningYellow,
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (examDone) "آزمون جامع سطح ${level.id.toFa()} (پاس شد)" else "آزمون جامع سطح ${level.id.toFa()} و نشان «${level.badgeTitleFa}»",
                            color = CodeToMainText,
                        )
                    }
                }
            }
        }
    }
}
