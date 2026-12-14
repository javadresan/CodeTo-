package com.example.features.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.PersianUtils
import com.example.core.PersianUtils.toFa
import com.example.core.PersianUtils.toFaPercent
import com.example.data.curriculum.AchievementsCatalog
import com.example.data.curriculum.CurriculumRepository
import com.example.data.curriculum.PracticeExercisesBank
import com.example.data.repository.AppLearningState
import com.example.shared.components.GlowingProgressBar
import com.example.shared.components.GradientPrimaryButton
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
import com.example.ui.theme.CodeToSurfaceElevated
import com.example.ui.theme.CodeToSurfaceSecondary
import com.example.ui.theme.CodeToWarningYellow
import java.util.concurrent.TimeUnit

@Composable
fun HomeScreen(
    state: AppLearningState,
    onContinueLesson: (String) -> Unit,
    onOpenDailyChallenge: (String) -> Unit,
    onOpenAchievements: () -> Unit,
    onOpenLearningPath: () -> Unit,
) {
    val user = state.userProgress
    val userLevel = PersianUtils.calculateUserLevel(user.totalXp)
    val rankTitle = PersianUtils.rankTitleForXp(user.totalXp)
    val currentLesson = CurriculumRepository.getLesson(user.lastLessonId)
        ?: CurriculumRepository.allLessons.first()
    val currentLevelInfo = CurriculumRepository.getLevel(currentLesson.levelId)

    val todayDay = System.currentTimeMillis() / TimeUnit.DAYS.toMillis(1)
    val dailyChallenge = remember(todayDay) { PracticeExercisesBank.dailyChallengeForDay(todayDay) }
    val isDailyDone = dailyChallenge.id in state.completedExerciseIds

    val lessonsToday = if (user.lastActivityEpochDay == todayDay) user.lessonsCompletedToday else 0
    val dailyGoalProgress = (lessonsToday.toFloat() / state.settings.dailyGoalLessons.coerceAtLeast(1)).coerceIn(0f, 1f)

    val quote = remember(user.completedLessonsCount) {
        val list = PersianUtils.codiMotivationalQuotes
        list[user.completedLessonsCount % list.size]
    }

    val recentUnlocked = AchievementsCatalog.allAchievements.filter {
        it.id in state.unlockedAchievements
    }.take(4)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CodeToBackground),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Greeting + Codi Hero Card
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = CodeToSurface,
                border = BorderStroke(1.dp, CodeToBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    CodeToPrimaryBlue.copy(alpha = 0.22f),
                                    CodeToSecondaryPurple.copy(alpha = 0.14f),
                                    CodeToSurface,
                                )
                            )
                        )
                        .padding(18.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = "${PersianUtils.greetingForHour()}، ${state.settings.displayName}!",
                                style = MaterialTheme.typography.headlineSmall,
                                color = CodeToMainText,
                            )
                            Text(
                                text = quote,
                                style = MaterialTheme.typography.bodySmall,
                                color = CodeToSecondaryText,
                            )
                            Spacer(Modifier.height(4.dp))
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = CodeToAccentMint.copy(alpha = 0.15f),
                            ) {
                                Text(
                                    text = "رتبه: $rankTitle (سطح ${userLevel.toFa()})",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = CodeToAccentMint,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .size(92.dp)
                                .clip(RoundedCornerShape(22.dp))
                                .background(CodeToSurfaceSecondary),
                            contentAlignment = Alignment.Center,
                        ) {
                            CodiMascot(size = 84.dp, mood = CodiMood.WAVING)
                        }
                    }
                }
            }
        }

        // Stats Row: XP, Streak, Course Level
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                HomeStatCard(
                    label = "امتیاز کل",
                    value = "${user.totalXp.toFa()} XP",
                    icon = Icons.Filled.Bolt,
                    accent = CodeToWarningYellow,
                    modifier = Modifier.weight(1f),
                )
                HomeStatCard(
                    label = "استمرار روزانه",
                    value = "${user.currentStreak.toFa()} روز",
                    icon = Icons.Filled.LocalFireDepartment,
                    accent = Color(0xFFFF7A59),
                    modifier = Modifier.weight(1f),
                )
                HomeStatCard(
                    label = "سطح فعلی",
                    value = "سطح ${currentLesson.levelId.toFa()}",
                    icon = Icons.Filled.School,
                    accent = CodeToAccentMint,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // Continue Learning Card (jumps directly to exact lastLessonId)
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = CodeToSurface,
                border = BorderStroke(1.dp, CodeToPrimaryBlue.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "درس پیشنهادی بعدی",
                            style = MaterialTheme.typography.labelLarge,
                            color = CodeToAccentMint,
                        )
                        Text(
                            text = "سطح ${currentLesson.levelId.toFa()} • ${currentLesson.estimatedMinutes.toFa()} دقیقه",
                            style = MaterialTheme.typography.labelMedium,
                            color = CodeToSecondaryText,
                        )
                    }
                    Text(
                        text = currentLesson.titleFa,
                        style = MaterialTheme.typography.titleLarge,
                        color = CodeToMainText,
                    )
                    if (currentLevelInfo != null) {
                        Text(
                            text = currentLevelInfo.titleFa,
                            style = MaterialTheme.typography.bodySmall,
                            color = CodeToSecondaryText,
                        )
                    }
                    GradientPrimaryButton(
                        text = "ادامه یادگیری",
                        icon = Icons.Filled.PlayArrow,
                        onClick = { onContinueLesson(currentLesson.id) },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "continue_learning_button",
                    )
                }
            }
        }

        // Daily Goal & Overall Course Progress
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = CodeToSurface,
                    border = BorderStroke(1.dp, CodeToBorder),
                    modifier = Modifier.weight(1f),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text("هدف روزانه", style = MaterialTheme.typography.titleSmall, color = CodeToMainText)
                        Text(
                            text = "${lessonsToday.toFa()} از ${state.settings.dailyGoalLessons.toFa()} درس امروز",
                            style = MaterialTheme.typography.bodySmall,
                            color = CodeToSecondaryText,
                        )
                        GlowingProgressBar(
                            progress = dailyGoalProgress,
                            startColor = CodeToSecondaryPurple,
                            endColor = CodeToAccentMint,
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = CodeToSurface,
                    border = BorderStroke(1.dp, CodeToBorder),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onOpenLearningPath() },
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text("پیشرفت کل", style = MaterialTheme.typography.titleSmall, color = CodeToMainText)
                            Text(
                                text = state.overallCourseProgress.toFaPercent(),
                                style = MaterialTheme.typography.labelMedium,
                                color = CodeToAccentMint,
                            )
                        }
                        Text(
                            text = "${state.completedLessonIds.size.toFa()} از ${CurriculumRepository.totalLessonsCount.toFa()} درس",
                            style = MaterialTheme.typography.bodySmall,
                            color = CodeToSecondaryText,
                        )
                        GlowingProgressBar(progress = state.overallCourseProgress)
                    }
                }
            }
        }

        // Daily Challenge Card
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = CodeToSurfaceSecondary,
                border = BorderStroke(1.dp, CodeToSecondaryPurple.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenDailyChallenge(dailyChallenge.id) }
                    .testTag("daily_challenge_card"),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(CodeToSecondaryPurple.copy(alpha = 0.22f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Terminal,
                            contentDescription = "چالش روزانه",
                            tint = CodeToAccentMint,
                        )
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("چالش کدنویسی روزانه", style = MaterialTheme.typography.labelLarge, color = CodeToWarningYellow)
                            if (isDailyDone) {
                                Text("تکمیل شد", style = MaterialTheme.typography.labelSmall, color = CodeToAccentMint)
                            }
                        }
                        Text(dailyChallenge.titleFa, style = MaterialTheme.typography.titleMedium, color = CodeToMainText)
                        Text(
                            text = "+${dailyChallenge.xpReward.toFa()} XP پاداش",
                            style = MaterialTheme.typography.bodySmall,
                            color = CodeToSecondaryText,
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "شروع چالش",
                        tint = CodeToMainText,
                    )
                }
            }
        }

        // Recent Achievements
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("دستاوردهای اخیر", style = MaterialTheme.typography.titleMedium, color = CodeToMainText)
                    Text(
                        text = "مشاهده همه",
                        style = MaterialTheme.typography.labelMedium,
                        color = CodeToAccentMint,
                        modifier = Modifier
                            .clickable { onOpenAchievements() }
                            .padding(6.dp),
                    )
                }

                if (recentUnlocked.isEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = CodeToSurface,
                        border = BorderStroke(1.dp, CodeToBorder),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = CodeToWarningYellow)
                            Text(
                                text = "اولین درست را کامل کن تا نشان «اولین قدم» را بگیری!",
                                style = MaterialTheme.typography.bodySmall,
                                color = CodeToSecondaryText,
                            )
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        recentUnlocked.forEach { ach ->
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = CodeToSurface,
                                border = BorderStroke(1.dp, CodeToWarningYellow.copy(alpha = 0.45f)),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(CodeToWarningYellow.copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            Icons.Filled.EmojiEvents,
                                            contentDescription = ach.titleFa,
                                            tint = CodeToWarningYellow,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                    Text(
                                        text = ach.titleFa,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = CodeToMainText,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeStatCard(
    label: String,
    value: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = CodeToSurface,
        border = BorderStroke(1.dp, CodeToBorder),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(22.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = CodeToMainText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = CodeToSecondaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
