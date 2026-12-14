package com.example.features.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.PersianUtils
import com.example.core.PersianUtils.toFa
import com.example.core.PersianUtils.toFaPercent
import com.example.data.curriculum.AchievementsCatalog
import com.example.data.curriculum.CurriculumRepository
import com.example.data.curriculum.PracticeExercisesBank
import com.example.data.repository.AppLearningState
import com.example.shared.components.GlowingProgressBar
import com.example.shared.mascot.CodiMascot
import com.example.shared.mascot.CodiMood
import com.example.ui.theme.CodeToAccentMint
import com.example.ui.theme.CodeToBackground
import com.example.ui.theme.CodeToBorder
import com.example.ui.theme.CodeToMainText
import com.example.ui.theme.CodeToPrimaryBlue
import com.example.ui.theme.CodeToSecondaryPurple
import com.example.ui.theme.CodeToSecondaryText
import com.example.ui.theme.CodeToSurface
import com.example.ui.theme.CodeToSurfaceSecondary
import com.example.ui.theme.CodeToWarningYellow

@Composable
fun ProfileScreen(
    state: AppLearningState,
    onUpdateDisplayName: (String) -> Unit,
    onOpenSettings: () -> Unit,
) {
    val user = state.userProgress
    val level = PersianUtils.calculateUserLevel(user.totalXp)
    val rank = PersianUtils.rankTitleForXp(user.totalXp)
    val (minXp, maxXp) = PersianUtils.xpRangeForLevel(level)
    val xpRatio = ((user.totalXp - minXp).toFloat() / (maxXp - minXp).coerceAtLeast(1)).coerceIn(0f, 1f)
    val passedQuizzesCount = state.quizProgressMap.values.count { it.passed }

    var showEditNameDialog by remember { mutableStateOf(false) }
    var nameDraft by remember(state.settings.displayName) { mutableStateOf(state.settings.displayName) }

    if (showEditNameDialog) {
        AlertDialog(
            onDismissRequest = { showEditNameDialog = false },
            containerColor = CodeToSurface,
            title = {
                Text("ویرایش نام نمایشی", style = MaterialTheme.typography.titleLarge, color = CodeToMainText)
            },
            text = {
                OutlinedTextField(
                    value = nameDraft,
                    onValueChange = { nameDraft = it },
                    singleLine = true,
                    label = { Text("نام شما") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CodeToAccentMint,
                        unfocusedBorderColor = CodeToBorder,
                        focusedTextColor = CodeToMainText,
                        unfocusedTextColor = CodeToMainText,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_name_input"),
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateDisplayName(nameDraft.trim())
                        showEditNameDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CodeToPrimaryBlue),
                    modifier = Modifier.testTag("save_profile_name_button"),
                ) {
                    Text("ذخیره", color = CodeToMainText)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditNameDialog = false }) {
                    Text("انصراف", color = CodeToSecondaryText)
                }
            },
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CodeToBackground),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Profile Header Card
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = CodeToSurface,
                border = BorderStroke(1.dp, CodeToBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    CodeToPrimaryBlue.copy(alpha = 0.2f),
                                    CodeToSurface,
                                )
                            )
                        )
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(78.dp)
                                    .clip(CircleShape)
                                    .background(CodeToSurfaceSecondary),
                                contentAlignment = Alignment.Center,
                            ) {
                                CodiMascot(size = 68.dp, mood = CodiMood.HAPPY)
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = state.settings.displayName,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = CodeToMainText,
                                    )
                                    IconButton(
                                        onClick = {
                                            nameDraft = state.settings.displayName
                                            showEditNameDialog = true
                                        },
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("edit_name_button"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Edit,
                                            contentDescription = "ویرایش نام",
                                            tint = CodeToAccentMint,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = CodeToSecondaryPurple.copy(alpha = 0.22f),
                                ) {
                                    Text(
                                        text = "$rank • سطح ${level.toFa()}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = CodeToAccentMint,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    )
                                }
                            }
                        }

                        IconButton(
                            onClick = onOpenSettings,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("open_settings_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Settings,
                                contentDescription = "تنظیمات",
                                tint = CodeToMainText,
                            )
                        }
                    }

                    GlowingProgressBar(
                        progress = xpRatio,
                        startColor = CodeToPrimaryBlue,
                        endColor = CodeToAccentMint,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "امتیاز تجربه: ${user.totalXp.toFa()} XP",
                            style = MaterialTheme.typography.labelMedium,
                            color = CodeToWarningYellow,
                        )
                        Text(
                            text = "هدف بعدی: ${maxXp.toFa()} XP",
                            style = MaterialTheme.typography.labelSmall,
                            color = CodeToSecondaryText,
                        )
                    }
                }
            }
        }

        // Statistics Grid (2 rows x 2 cols)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("آمار یادگیری شما", style = MaterialTheme.typography.titleMedium, color = CodeToMainText)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    ProfileStatTile(
                        title = "دروس تکمیل‌شده",
                        value = "${state.completedLessonIds.size.toFa()} از ${CurriculumRepository.totalLessonsCount.toFa()}",
                        icon = Icons.Filled.CheckCircle,
                        tint = CodeToAccentMint,
                        modifier = Modifier.weight(1f),
                    )
                    ProfileStatTile(
                        title = "تمرین‌های حل‌شده",
                        value = "${state.completedExerciseIds.size.toFa()} از ${PracticeExercisesBank.exercises.size.toFa()}",
                        icon = Icons.Filled.Terminal,
                        tint = CodeToPrimaryBlue,
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    ProfileStatTile(
                        title = "استمرار روزانه",
                        value = "${user.currentStreak.toFa()} روز (رکورد ${user.longestStreak.toFa()})",
                        icon = Icons.Filled.LocalFireDepartment,
                        tint = CodeToWarningYellow,
                        modifier = Modifier.weight(1f),
                    )
                    ProfileStatTile(
                        title = "آزمون‌ها و نشان‌ها",
                        value = "${passedQuizzesCount.toFa()} آزمون • ${state.unlockedAchievements.size.toFa()}/${AchievementsCatalog.allAchievements.size.toFa()} نشان",
                        icon = Icons.Filled.EmojiEvents,
                        tint = CodeToSecondaryPurple,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // Level by Level Progress Summary
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = CodeToSurface,
                border = BorderStroke(1.dp, CodeToBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("پیشرفت سطوح ۱۲گانه", style = MaterialTheme.typography.titleMedium, color = CodeToMainText)
                        Text(
                            text = state.overallCourseProgress.toFaPercent(),
                            style = MaterialTheme.typography.labelLarge,
                            color = CodeToAccentMint,
                        )
                    }

                    CurriculumRepository.levels.forEach { lvl ->
                        val lessonIds = lvl.modules.flatMap { it.lessons }.map { it.id }
                        val done = lessonIds.count { it in state.completedLessonIds }
                        val ratio = (done.toFloat() / lessonIds.size.coerceAtLeast(1)).coerceIn(0f, 1f)
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = "سطح ${lvl.id.toFa()}: ${lvl.titleFa}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CodeToMainText,
                                )
                                Text(
                                    text = "${done.toFa()}/${lessonIds.size.toFa()}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (done == lessonIds.size) CodeToAccentMint else CodeToSecondaryText,
                                )
                            }
                            GlowingProgressBar(
                                progress = ratio,
                                heightDp = 6,
                                startColor = Color(lvl.accentColorHex),
                                endColor = CodeToAccentMint,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileStatTile(
    title: String,
    value: String,
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = CodeToSurface,
        border = BorderStroke(1.dp, CodeToBorder),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(icon, contentDescription = title, tint = tint, modifier = Modifier.size(22.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = CodeToMainText,
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = CodeToSecondaryText,
            )
        }
    }
}
