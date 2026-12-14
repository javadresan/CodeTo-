package com.example.features.settings

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Animation
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.core.PersianUtils.toFa
import com.example.data.local_storage.AppSettings
import com.example.ui.theme.CodeToAccentMint
import com.example.ui.theme.CodeToBackground
import com.example.ui.theme.CodeToBorder
import com.example.ui.theme.CodeToError
import com.example.ui.theme.CodeToMainText
import com.example.ui.theme.CodeToPrimaryBlue
import com.example.ui.theme.CodeToSecondaryText
import com.example.ui.theme.CodeToSurface
import com.example.ui.theme.CodeToSurfaceSecondary
import com.example.ui.theme.CodeToWarningYellow

@Composable
fun SettingsScreen(
    settings: AppSettings,
    onBack: () -> Unit,
    onUpdateFontScale: (Float) -> Unit,
    onUpdateSoundEnabled: (Boolean) -> Unit,
    onUpdateAnimationsEnabled: (Boolean) -> Unit,
    onUpdateDailyGoal: (Int) -> Unit,
    onResetProgress: () -> Unit,
) {
    BackHandler(onBack = onBack)

    var showResetConfirm by remember { mutableStateOf(false) }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            containerColor = CodeToSurface,
            title = {
                Text("بازنشانی کل پیشرفت؟", style = MaterialTheme.typography.titleLarge, color = CodeToError)
            },
            text = {
                Text(
                    text = "با تایید این عملیات، تمام امتیازات (XP)، دروس تکمیل‌شده، تمرین‌ها، آزمون‌ها و دستاوردهای شما پاک می‌شوند و قابل بازگشت نیستند.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CodeToMainText,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onResetProgress()
                        showResetConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CodeToError),
                    modifier = Modifier.testTag("confirm_reset_button"),
                ) {
                    Text("بله، بازنشانی شود", color = CodeToMainText)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text("انصراف", color = CodeToSecondaryText)
                }
            },
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CodeToBackground)
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        // Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CodeToSurface)
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("settings_back_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "بازگشت",
                    tint = CodeToMainText,
                )
            }
            Text(
                text = "تنظیمات برنامه",
                style = MaterialTheme.typography.titleLarge,
                color = CodeToMainText,
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Language Card
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = CodeToSurface,
                    border = BorderStroke(1.dp, CodeToBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(Icons.Filled.Language, contentDescription = null, tint = CodeToAccentMint)
                        Column(modifier = Modifier.weight(1f)) {
                            Text("زبان رابط و آموزش", style = MaterialTheme.typography.titleSmall, color = CodeToMainText)
                            Text("فارسی (راست‌به‌چپ کامل + اجرای آفلاین پایتون)", style = MaterialTheme.typography.bodySmall, color = CodeToSecondaryText)
                        }
                    }
                }
            }

            // Font Size Selector
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = CodeToSurface,
                    border = BorderStroke(1.dp, CodeToBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(Icons.Filled.FormatSize, contentDescription = null, tint = CodeToPrimaryBlue)
                            Text("اندازه فونت متون", style = MaterialTheme.typography.titleSmall, color = CodeToMainText)
                        }
                        val options = listOf(0.9f to "کوچک", 1.0f to "استاندارد", 1.15f to "بزرگ")
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            options.forEach { (scale, label) ->
                                val selected = kotlin.math.abs(settings.fontSizeScale - scale) < 0.03f
                                FilterChip(
                                    selected = selected,
                                    onClick = { onUpdateFontScale(scale) },
                                    label = { Text(label, style = MaterialTheme.typography.labelMedium) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        containerColor = CodeToSurfaceSecondary,
                                        labelColor = CodeToSecondaryText,
                                        selectedContainerColor = CodeToPrimaryBlue.copy(alpha = 0.25f),
                                        selectedLabelColor = CodeToAccentMint,
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("font_scale_$scale"),
                                )
                            }
                        }
                    }
                }
            }

            // Daily Goal Selector
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = CodeToSurface,
                    border = BorderStroke(1.dp, CodeToBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(Icons.Filled.TrackChanges, contentDescription = null, tint = CodeToWarningYellow)
                            Text("هدف یادگیری روزانه", style = MaterialTheme.typography.titleSmall, color = CodeToMainText)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            listOf(1, 2, 3, 5).forEach { goal ->
                                val selected = settings.dailyGoalLessons == goal
                                FilterChip(
                                    selected = selected,
                                    onClick = { onUpdateDailyGoal(goal) },
                                    label = { Text("${goal.toFa()} درس", style = MaterialTheme.typography.labelMedium) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        containerColor = CodeToSurfaceSecondary,
                                        labelColor = CodeToSecondaryText,
                                        selectedContainerColor = CodeToPrimaryBlue.copy(alpha = 0.25f),
                                        selectedLabelColor = CodeToAccentMint,
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("daily_goal_$goal"),
                                )
                            }
                        }
                    }
                }
            }

            // Sound & Animation Switches
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = CodeToSurface,
                    border = BorderStroke(1.dp, CodeToBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        SettingSwitchRow(
                            icon = Icons.Filled.VolumeUp,
                            title = "افکت‌های صوتی",
                            subtitle = "پخش صدا هنگام اجرای موفق کد یا دریافت نشان",
                            checked = settings.soundEnabled,
                            onCheckedChange = onUpdateSoundEnabled,
                            testTag = "sound_switch",
                        )
                        SettingSwitchRow(
                            icon = Icons.Filled.Animation,
                            title = "انیمیشن‌ها و افکت‌های کُدی",
                            subtitle = "حرکت نرم نمودارها و واکنش‌های ربات کُدی",
                            checked = settings.animationsEnabled,
                            onCheckedChange = onUpdateAnimationsEnabled,
                            testTag = "animations_switch",
                        )
                    }
                }
            }

            // About CodeTo
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = CodeToSurface,
                    border = BorderStroke(1.dp, CodeToBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(Icons.Filled.Info, contentDescription = null, tint = CodeToAccentMint)
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("درباره کدتو (CodeTo)", style = MaterialTheme.typography.titleSmall, color = CodeToMainText)
                            Text(
                                text = "کدنویسی رو با کدتو شروع کن! نسخه ۱.۰ — دوره جامع ۱۲ سطحی پایتون با ۱۸۰ درس و مفسر آفلاین.",
                                style = MaterialTheme.typography.bodySmall,
                                color = CodeToSecondaryText,
                            )
                        }
                    }
                }
            }

            // Reset Progress Button
            item {
                OutlinedButton(
                    onClick = { showResetConfirm = true },
                    border = BorderStroke(1.dp, CodeToError.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("reset_progress_button"),
                ) {
                    Icon(Icons.Filled.DeleteForever, contentDescription = null, tint = CodeToError)
                    Spacer(Modifier.width(8.dp))
                    Text("بازنشانی کل پیشرفت", style = MaterialTheme.typography.labelLarge, color = CodeToError)
                }
            }
        }
    }
}

@Composable
private fun SettingSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(icon, contentDescription = null, tint = CodeToAccentMint)
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = CodeToMainText)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = CodeToSecondaryText)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = CodeToBackground,
                checkedTrackColor = CodeToAccentMint,
                uncheckedThumbColor = CodeToSecondaryText,
                uncheckedTrackColor = CodeToSurfaceSecondary,
            ),
            modifier = Modifier.testTag(testTag),
        )
    }
}
