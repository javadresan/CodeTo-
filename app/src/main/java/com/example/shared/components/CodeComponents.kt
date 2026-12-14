package com.example.shared.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Route
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.core.PersianUtils.toFa
import com.example.data.models.Achievement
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
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalAnimationsEnabled
import com.example.ui.theme.SyntaxBuiltin
import com.example.ui.theme.SyntaxComment
import com.example.ui.theme.SyntaxKeyword
import com.example.ui.theme.SyntaxNumber
import com.example.ui.theme.SyntaxOperator
import com.example.ui.theme.SyntaxPlain
import com.example.ui.theme.SyntaxString

private val pythonKeywords = setOf(
    "False", "None", "True", "and", "as", "assert", "async", "await",
    "break", "class", "continue", "def", "del", "elif", "else", "except",
    "finally", "for", "from", "global", "if", "import", "in", "is",
    "lambda", "nonlocal", "not", "or", "pass", "raise", "return", "try",
    "while", "with", "yield", "self"
)

private val pythonBuiltins = setOf(
    "print", "input", "len", "range", "type", "int", "float", "str", "bool",
    "list", "tuple", "set", "dict", "sum", "min", "max", "abs", "round",
    "sorted", "reversed", "enumerate", "zip", "map", "filter", "open",
    "isinstance", "any", "all", "ord", "chr", "super", "format"
)

fun highlightPythonCode(code: String): AnnotatedString {
    return buildAnnotatedString {
        var i = 0
        val n = code.length
        while (i < n) {
            val ch = code[i]
            when {
                // Comment until newline
                ch == '#' -> {
                    val start = i
                    while (i < n && code[i] != '\n') i++
                    pushStyle(SpanStyle(color = SyntaxComment))
                    append(code.substring(start, i))
                    pop()
                }
                // Triple-quoted or single/double quoted string (including f-string prefix)
                (ch == 'f' || ch == 'F' || ch == 'r' || ch == 'R') &&
                    i + 1 < n && (code[i + 1] == '"' || code[i + 1] == '\'') -> {
                    val start = i
                    i++ // skip prefix
                    val quote = code[i]
                    i++
                    while (i < n) {
                        if (code[i] == '\\' && i + 1 < n) {
                            i += 2
                        } else if (code[i] == quote) {
                            i++
                            break
                        } else {
                            i++
                        }
                    }
                    pushStyle(SpanStyle(color = SyntaxString))
                    append(code.substring(start, i))
                    pop()
                }
                ch == '"' || ch == '\'' -> {
                    val start = i
                    val quote = ch
                    if (i + 2 < n && code[i + 1] == quote && code[i + 2] == quote) {
                        i += 3
                        while (i + 2 < n && !(code[i] == quote && code[i + 1] == quote && code[i + 2] == quote)) {
                            i++
                        }
                        i = (i + 3).coerceAtMost(n)
                    } else {
                        i++
                        while (i < n) {
                            if (code[i] == '\\' && i + 1 < n) {
                                i += 2
                            } else if (code[i] == quote || code[i] == '\n') {
                                if (code[i] == quote) i++
                                break
                            } else {
                                i++
                            }
                        }
                    }
                    pushStyle(SpanStyle(color = SyntaxString))
                    append(code.substring(start, i))
                    pop()
                }
                // Numbers
                ch.isDigit() -> {
                    val start = i
                    while (i < n && (code[i].isDigit() || code[i] == '.')) i++
                    pushStyle(SpanStyle(color = SyntaxNumber))
                    append(code.substring(start, i))
                    pop()
                }
                // Identifiers / keywords / builtins
                ch.isLetter() || ch == '_' -> {
                    val start = i
                    while (i < n && (code[i].isLetterOrDigit() || code[i] == '_')) i++
                    val word = code.substring(start, i)
                    val color = when {
                        word in pythonKeywords -> SyntaxKeyword
                        word in pythonBuiltins -> SyntaxBuiltin
                        else -> SyntaxPlain
                    }
                    pushStyle(
                        SpanStyle(
                            color = color,
                            fontWeight = if (word in pythonKeywords) FontWeight.Bold else FontWeight.Normal,
                        )
                    )
                    append(word)
                    pop()
                }
                // Operators
                ch in "+-*/%=<>!&|^~@" -> {
                    pushStyle(SpanStyle(color = SyntaxOperator))
                    append(ch)
                    pop()
                    i++
                }
                else -> {
                    pushStyle(SpanStyle(color = SyntaxPlain))
                    append(ch)
                    pop()
                    i++
                }
            }
        }
    }
}

@Composable
fun PythonCodeCard(
    code: String,
    expectedOutput: String? = null,
    title: String = "مثال پایتون",
    onRunInPractice: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val lines = code.trimEnd().lines()

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = Color(0xFF0A1020),
        border = BorderStroke(1.dp, CodeToBorder),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Header bar (RTL Persian labels + action icons)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CodeToSurfaceSecondary)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(CodeToAccentMint)
                    )
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelMedium,
                        color = CodeToMainText,
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (onRunInPractice != null) {
                        TextButton(
                            onClick = { onRunInPractice(code) },
                            modifier = Modifier.testTag("run_example_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = "اجرا در محیط تمرین",
                                tint = CodeToAccentMint,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("اجرا", color = CodeToAccentMint, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                    IconButton(
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText("Python Code", code))
                            Toast.makeText(context, "کد با موفقیت کپی شد!", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("copy_code_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ContentCopy,
                            contentDescription = "کپی کد",
                            tint = CodeToSecondaryText,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }

            // Strictly LTR code area with line numbers
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                ) {
                    Column(
                        horizontalAlignment = Alignment.End,
                        modifier = Modifier.padding(end = 12.dp),
                    ) {
                        lines.forEachIndexed { index, _ ->
                            Text(
                                text = "${index + 1}",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 13.sp,
                                lineHeight = 22.sp,
                                color = CodeToSecondaryText.copy(alpha = 0.55f),
                            )
                        }
                    }
                    Text(
                        text = highlightPythonCode(code.trimEnd()),
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 14.sp,
                        lineHeight = 22.sp,
                    )
                }
            }

            if (!expectedOutput.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(CodeToBorder)
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF070B15))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "خروجی مورد انتظار:",
                        style = MaterialTheme.typography.labelMedium,
                        color = CodeToAccentMint,
                    )
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Text(
                            text = expectedOutput,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 13.sp,
                            lineHeight = 20.sp,
                            color = CodeToMainText,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun GlowingProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    heightDp: Int = 10,
    startColor: Color = CodeToPrimaryBlue,
    endColor: Color = CodeToAccentMint,
) {
    val animationsEnabled = LocalAnimationsEnabled.current
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = if (animationsEnabled) 650 else 0),
        label = "progress_bar",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(heightDp.dp)
            .clip(RoundedCornerShape(50))
            .background(CodeToSurfaceElevated)
    ) {
        if (animatedProgress > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedProgress)
                    .height(heightDp.dp)
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.horizontalGradient(listOf(startColor, endColor))
                    )
            )
        }
    }
}

@Composable
fun GradientPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    testTag: String? = null,
) {
    val tagModifier = if (testTag != null) modifier.testTag(testTag) else modifier
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = CodeToPrimaryBlue,
            contentColor = CodeToMainText,
            disabledContainerColor = CodeToSurfaceElevated,
            disabledContentColor = CodeToSecondaryText,
        ),
        modifier = tagModifier
            .height(54.dp)
            .minimumInteractiveComponentSize(),
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

enum class MainTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
) {
    HOME("home", "خانه", Icons.Filled.Home, Icons.Outlined.Home),
    PATH("learning_path", "مسیر یادگیری", Icons.Filled.Route, Icons.Outlined.Route),
    PRACTICE("practice", "تمرین‌ها", Icons.Filled.Terminal, Icons.Outlined.Terminal),
    ACHIEVEMENTS("achievements", "دستاوردها", Icons.Filled.EmojiEvents, Icons.Outlined.EmojiEvents),
    PROFILE("profile", "پروفایل", Icons.Filled.Person, Icons.Outlined.Person),
}

@Composable
fun CodeToBottomNavBar(
    currentRoute: String?,
    onNavigate: (MainTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = CodeToSurface,
        tonalElevation = 8.dp,
        border = BorderStroke(1.dp, CodeToBorder.copy(alpha = 0.7f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MainTab.entries.forEach { tab ->
                val selected = currentRoute == tab.route
                val itemColor = if (selected) CodeToAccentMint else CodeToSecondaryText
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            if (selected) CodeToPrimaryBlue.copy(alpha = 0.16f) else Color.Transparent
                        )
                        .clickable { onNavigate(tab) }
                        .minimumInteractiveComponentSize()
                        .padding(vertical = 6.dp, horizontal = 2.dp)
                        .testTag("nav_${tab.route}"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Icon(
                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                        contentDescription = tab.label,
                        tint = itemColor,
                        modifier = Modifier.size(22.dp),
                    )
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        ),
                        color = itemColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
fun AchievementUnlockDialog(
    achievement: Achievement,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = CodeToSurface,
            border = BorderStroke(1.5.dp, CodeToWarningYellow.copy(alpha = 0.6f)),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                CodiMascot(size = 96.dp, mood = CodiMood.CELEBRATING)
                Text(
                    text = "نشان جدید باز شد!",
                    style = MaterialTheme.typography.headlineSmall,
                    color = CodeToWarningYellow,
                )
                Text(
                    text = achievement.titleFa,
                    style = MaterialTheme.typography.titleLarge,
                    color = CodeToMainText,
                )
                Text(
                    text = achievement.descriptionFa,
                    style = MaterialTheme.typography.bodyMedium,
                    color = CodeToSecondaryText,
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = CodeToAccentMint.copy(alpha = 0.15f),
                ) {
                    Text(
                        text = "+${achievement.xpReward.toFa()} XP پاداش",
                        style = MaterialTheme.typography.labelLarge,
                        color = CodeToAccentMint,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                    )
                }
                Spacer(Modifier.height(4.dp))
                GradientPrimaryButton(
                    text = "عالیه! ادامه بده",
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "dismiss_achievement_dialog",
                )
            }
        }
    }
}
