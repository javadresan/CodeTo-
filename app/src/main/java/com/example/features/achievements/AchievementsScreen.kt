package com.example.features.achievements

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Loop
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.PersianUtils
import com.example.core.PersianUtils.toFa
import com.example.data.curriculum.AchievementsCatalog
import com.example.data.models.Achievement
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
import com.example.ui.theme.CodeToSurfaceElevated
import com.example.ui.theme.CodeToSurfaceSecondary
import com.example.ui.theme.CodeToWarningYellow

@Composable
fun AchievementsScreen(
    state: AppLearningState,
) {
    val user = state.userProgress
    val level = PersianUtils.calculateUserLevel(user.totalXp)
    val rank = PersianUtils.rankTitleForXp(user.totalXp)
    val (minXp, maxXp) = PersianUtils.xpRangeForLevel(level)
    val levelProgress = ((user.totalXp - minXp).toFloat() / (maxXp - minXp).coerceAtLeast(1)).coerceIn(0f, 1f)

    var selectedFilter by remember { mutableStateOf("همه") }
    val filters = listOf("همه", "باز شده", "قفل")

    val filteredAchievements = remember(selectedFilter, state.unlockedAchievements) {
        AchievementsCatalog.allAchievements.filter { ach ->
            val unlocked = ach.id in state.unlockedAchievements
            when (selectedFilter) {
                "باز شده" -> unlocked
                "قفل" -> !unlocked
                else -> true
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CodeToBackground),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Header Rank & Level Card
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
                            Brush.linearGradient(
                                listOf(
                                    CodeToSecondaryPurple.copy(alpha = 0.22f),
                                    CodeToPrimaryBlue.copy(alpha = 0.14f),
                                    CodeToSurface,
                                )
                            )
                        )
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        CodiMascot(
                            size = 76.dp,
                            mood = if (state.unlockedAchievements.isNotEmpty()) CodiMood.CELEBRATING else CodiMood.HAPPY,
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = "نشان‌ها و افتخارات",
                                style = MaterialTheme.typography.headlineSmall,
                                color = CodeToMainText,
                            )
                            Text(
                                text = "رتبه فعلی: $rank (سطح ${level.toFa()})",
                                style = MaterialTheme.typography.titleSmall,
                                color = CodeToAccentMint,
                            )
                            Text(
                                text = "${state.unlockedAchievements.size.toFa()} از ${AchievementsCatalog.allAchievements.size.toFa()} نشان باز شده",
                                style = MaterialTheme.typography.bodySmall,
                                color = CodeToSecondaryText,
                            )
                        }
                    }

                    GlowingProgressBar(
                        progress = levelProgress,
                        startColor = CodeToSecondaryPurple,
                        endColor = CodeToAccentMint,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "${user.totalXp.toFa()} XP کل",
                            style = MaterialTheme.typography.labelMedium,
                            color = CodeToWarningYellow,
                        )
                        Text(
                            text = "تا سطح بعدی: ${(maxXp - user.totalXp).coerceAtLeast(0).toFa()} XP",
                            style = MaterialTheme.typography.labelSmall,
                            color = CodeToSecondaryText,
                        )
                    }
                }
            }
        }

        // Streak & Daily Missions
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LocalFireDepartment,
                                contentDescription = "استمرار",
                                tint = CodeToWarningYellow,
                            )
                            Text(
                                text = "ماموریت‌های امروز",
                                style = MaterialTheme.typography.titleMedium,
                                color = CodeToMainText,
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = CodeToSurfaceSecondary,
                        ) {
                            Text(
                                text = "رکورد: ${user.longestStreak.toFa()} روز",
                                style = MaterialTheme.typography.labelSmall,
                                color = CodeToAccentMint,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }

                    state.dailyMissions.forEach { mission ->
                        val ratio = (mission.currentCount.toFloat() / mission.targetCount.coerceAtLeast(1)).coerceIn(0f, 1f)
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = CodeToSurfaceSecondary,
                            border = BorderStroke(
                                1.dp,
                                if (mission.isCompleted) CodeToAccentMint.copy(alpha = 0.5f) else CodeToBorder,
                            ),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Icon(
                                            imageVector = if (mission.isCompleted) Icons.Filled.CheckCircle else Icons.Filled.Bolt,
                                            contentDescription = null,
                                            tint = if (mission.isCompleted) CodeToAccentMint else CodeToWarningYellow,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Text(
                                            text = mission.titleFa,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = CodeToMainText,
                                        )
                                    }
                                    Text(
                                        text = "${mission.currentCount.coerceAtMost(mission.targetCount).toFa()}/${mission.targetCount.toFa()}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (mission.isCompleted) CodeToAccentMint else CodeToSecondaryText,
                                    )
                                }
                                GlowingProgressBar(
                                    progress = ratio,
                                    heightDp = 7,
                                    startColor = CodeToPrimaryBlue,
                                    endColor = CodeToAccentMint,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Filter Chips
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                filters.forEach { filter ->
                    val selected = selectedFilter == filter
                    FilterChip(
                        selected = selected,
                        onClick = { selectedFilter = filter },
                        label = { Text(filter, style = MaterialTheme.typography.labelMedium) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = CodeToSurface,
                            labelColor = CodeToSecondaryText,
                            selectedContainerColor = CodeToPrimaryBlue.copy(alpha = 0.25f),
                            selectedLabelColor = CodeToAccentMint,
                        ),
                        modifier = Modifier.testTag("achievement_filter_$filter"),
                    )
                }
            }
        }

        // Achievements List
        items(filteredAchievements, key = { it.id }) { achievement ->
            val entity = state.unlockedAchievements[achievement.id]
            val unlocked = entity != null
            AchievementRowCard(
                achievement = achievement,
                isUnlocked = unlocked,
                unlockedDateMillis = entity?.unlockedDate ?: 0L,
            )
        }
    }
}

@Composable
private fun AchievementRowCard(
    achievement: Achievement,
    isUnlocked: Boolean,
    unlockedDateMillis: Long,
) {
    val accent = if (isUnlocked) CodeToWarningYellow else CodeToSecondaryText
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (isUnlocked) CodeToSurface else CodeToSurface.copy(alpha = 0.72f),
        border = BorderStroke(
            1.dp,
            if (isUnlocked) CodeToWarningYellow.copy(alpha = 0.55f) else CodeToBorder,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("achievement_${achievement.id}"),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(
                        if (isUnlocked) CodeToWarningYellow.copy(alpha = 0.16f)
                        else CodeToSurfaceElevated
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (isUnlocked) iconForKey(achievement.iconKey) else Icons.Filled.Lock,
                    contentDescription = achievement.titleFa,
                    tint = accent,
                    modifier = Modifier.size(28.dp),
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = achievement.titleFa,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (isUnlocked) CodeToMainText else CodeToSecondaryText,
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isUnlocked) CodeToAccentMint.copy(alpha = 0.15f) else CodeToSurfaceSecondary,
                    ) {
                        Text(
                            text = "+${achievement.xpReward.toFa()} XP",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isUnlocked) CodeToAccentMint else CodeToSecondaryText,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                }
                Text(
                    text = achievement.descriptionFa,
                    style = MaterialTheme.typography.bodySmall,
                    color = CodeToSecondaryText,
                )
                Spacer(Modifier.height(2.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = achievement.categoryFa,
                        style = MaterialTheme.typography.labelSmall,
                        color = CodeToPrimaryBlue,
                    )
                    Text(
                        text = if (isUnlocked) {
                            "باز شده در ${PersianUtils.formatPersianTimestamp(unlockedDateMillis)}"
                        } else {
                            "هنوز قفل است"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isUnlocked) CodeToWarningYellow else CodeToSecondaryText,
                    )
                }
            }
        }
    }
}

private fun iconForKey(key: String): ImageVector = when (key) {
    "footprints" -> Icons.Filled.AutoAwesome
    "terminal" -> Icons.Filled.Terminal
    "memory" -> Icons.Filled.Memory
    "loop" -> Icons.Filled.Loop
    "bug" -> Icons.Filled.BugReport
    "functions" -> Icons.Filled.Functions
    "architecture" -> Icons.Filled.School
    "flame", "streak" -> Icons.Filled.LocalFireDepartment
    "quiz" -> Icons.Filled.Quiz
    "star" -> Icons.Filled.Star
    "trophy" -> Icons.Filled.WorkspacePremium
    else -> Icons.Filled.EmojiEvents
}
