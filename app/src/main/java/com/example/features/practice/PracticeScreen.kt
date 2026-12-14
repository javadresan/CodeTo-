package com.example.features.practice

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.PersianUtils.toFa
import com.example.data.curriculum.PracticeExercisesBank
import com.example.data.repository.AppLearningState
import com.example.python.ExecutionResult
import com.example.shared.components.PythonCodeCard
import com.example.shared.mascot.CodiMood
import com.example.shared.mascot.CodiTipBanner
import com.example.ui.theme.CodeToAccentMint
import com.example.ui.theme.CodeToBackground
import com.example.ui.theme.CodeToBorder
import com.example.ui.theme.CodeToError
import com.example.ui.theme.CodeToMainText
import com.example.ui.theme.CodeToPrimaryBlue
import com.example.ui.theme.CodeToSecondaryPurple
import com.example.ui.theme.CodeToSecondaryText
import com.example.ui.theme.CodeToSurface
import com.example.ui.theme.CodeToSurfaceElevated
import com.example.ui.theme.CodeToSurfaceSecondary
import com.example.ui.theme.CodeToWarningYellow
import com.example.ui.theme.JetBrainsMonoFontFamily
import kotlinx.coroutines.launch

@Composable
fun PracticeScreen(
    state: AppLearningState,
    initialExerciseId: String? = null,
    initialCustomCode: String? = null,
    onConsumeCustomCode: () -> Unit = {},
    onExecutePython: suspend (String, String) -> ExecutionResult,
    onExercisePassed: (String, String, Int) -> Unit,
) {
    val categories = remember {
        listOf("همه", "محیط آزاد") + PracticeExercisesBank.exercises.map { it.categoryFa }.distinct()
    }
    var selectedCategory by remember { mutableStateOf("همه") }
    var isSandboxMode by remember { mutableStateOf(initialCustomCode != null) }

    var selectedExercise by remember {
        mutableStateOf(
            PracticeExercisesBank.exercises.find { it.id == initialExerciseId }
                ?: PracticeExercisesBank.exercises.first()
        )
    }

    var editorCode by remember {
        mutableStateOf(initialCustomCode ?: selectedExercise.starterCode)
    }
    var stdinInput by remember { mutableStateOf("") }
    var executionResult by remember { mutableStateOf<ExecutionResult?>(null) }
    var showHint by remember { mutableStateOf(false) }
    var showSolution by remember { mutableStateOf(false) }
    var exerciseMatchedExpected by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(initialCustomCode) {
        if (initialCustomCode != null) {
            isSandboxMode = true
            selectedCategory = "محیط آزاد"
            editorCode = initialCustomCode
            executionResult = null
            exerciseMatchedExpected = false
            onConsumeCustomCode()
        }
    }

    LaunchedEffect(initialExerciseId) {
        if (initialExerciseId != null) {
            val found = PracticeExercisesBank.exercises.find { it.id == initialExerciseId }
            if (found != null) {
                isSandboxMode = false
                selectedExercise = found
                editorCode = state.exerciseProgressMap[found.id]?.savedCode?.takeIf { it.isNotBlank() } ?: found.starterCode
                executionResult = null
                showHint = false
                showSolution = false
                exerciseMatchedExpected = false
            }
        }
    }

    val filteredExercises = remember(selectedCategory) {
        if (selectedCategory == "همه" || selectedCategory == "محیط آزاد") {
            PracticeExercisesBank.exercises
        } else {
            PracticeExercisesBank.exercises.filter { it.categoryFa == selectedCategory }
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
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("آزمایشگاه کدنویسی پایتون", style = MaterialTheme.typography.headlineMedium, color = CodeToMainText)
                Text(
                    text = "کد پایتون واقعی بنویس و خروجی لحظه‌ای را اجرا و بررسی کن.",
                    style = MaterialTheme.typography.bodySmall,
                    color = CodeToSecondaryText,
                )
            }
        }

        // Category Filter Row
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                categories.forEach { cat ->
                    val active = selectedCategory == cat
                    FilterChip(
                        selected = active,
                        onClick = {
                            selectedCategory = cat
                            if (cat == "محیط آزاد") {
                                isSandboxMode = true
                                editorCode = "# محیط آزاد کدنویسی پایتون\nfor i in range(1, 4):\n    print(\"CodeTo Step\", i)"
                                executionResult = null
                                exerciseMatchedExpected = false
                            } else {
                                isSandboxMode = false
                            }
                        },
                        label = { Text(cat) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CodeToPrimaryBlue,
                            selectedLabelColor = CodeToMainText,
                            containerColor = CodeToSurface,
                            labelColor = CodeToSecondaryText,
                        ),
                    )
                }
            }
        }

        // Horizontal Exercise Picker (unless Sandbox)
        if (!isSandboxMode) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    filteredExercises.forEach { ex ->
                        val isSelected = selectedExercise.id == ex.id
                        val isSolved = ex.id in state.completedExerciseIds
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSelected) CodeToSurfaceElevated else CodeToSurface,
                            border = BorderStroke(
                                1.dp,
                                when {
                                    isSelected -> CodeToAccentMint
                                    isSolved -> CodeToAccentMint.copy(alpha = 0.4f)
                                    else -> CodeToBorder
                                },
                            ),
                            modifier = Modifier
                                .width(190.dp)
                                .clickable {
                                    selectedExercise = ex
                                    editorCode = state.exerciseProgressMap[ex.id]?.savedCode?.takeIf { it.isNotBlank() }
                                        ?: ex.starterCode
                                    executionResult = null
                                    showHint = false
                                    showSolution = false
                                    exerciseMatchedExpected = false
                                }
                                .testTag("practice_ex_${ex.id}"),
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
                                    Text(ex.categoryFa, style = MaterialTheme.typography.labelSmall, color = CodeToAccentMint)
                                    if (isSolved) {
                                        Icon(
                                            Icons.Filled.CheckCircle,
                                            contentDescription = "حل شده",
                                            tint = CodeToAccentMint,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    }
                                }
                                Text(ex.titleFa, style = MaterialTheme.typography.titleSmall, color = CodeToMainText, maxLines = 1)
                                Text(
                                    text = "${ex.difficultyFa} • +${ex.xpReward.toFa()} XP",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CodeToWarningYellow,
                                )
                            }
                        }
                    }
                }
            }

            // Exercise Instructions & Expected Result
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = CodeToSurface,
                    border = BorderStroke(1.dp, CodeToBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(selectedExercise.titleFa, style = MaterialTheme.typography.titleMedium, color = CodeToMainText)
                            Text("+${selectedExercise.xpReward.toFa()} XP", style = MaterialTheme.typography.labelLarge, color = CodeToWarningYellow)
                        }
                        Text(selectedExercise.instructionsFa, style = MaterialTheme.typography.bodyMedium, color = CodeToMainText)

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = CodeToBackground,
                            border = BorderStroke(1.dp, CodeToBorder),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("خروجی مورد انتظار:", style = MaterialTheme.typography.labelSmall, color = CodeToAccentMint)
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                    Text(
                                        text = selectedExercise.expectedOutput,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 13.sp,
                                        color = CodeToMainText,
                                    )
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(onClick = { showHint = !showHint }) {
                                Icon(Icons.Filled.Lightbulb, contentDescription = null, tint = CodeToWarningYellow, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(if (showHint) "بستن راهنما" else "راهنمایی کُدی", color = CodeToWarningYellow)
                            }
                            TextButton(onClick = { showSolution = !showSolution }) {
                                Icon(Icons.Filled.Visibility, contentDescription = null, tint = CodeToSecondaryPurple, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(if (showSolution) "بستن پاسخ" else "مشاهده پاسخ", color = CodeToSecondaryPurple)
                            }
                        }

                        AnimatedVisibility(visible = showHint) {
                            CodiTipBanner(
                                title = "راهنمای کُدی",
                                message = selectedExercise.hintFa,
                                mood = CodiMood.THINKING,
                                accentColor = CodeToWarningYellow,
                            )
                        }

                        AnimatedVisibility(visible = showSolution) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                PythonCodeCard(
                                    code = selectedExercise.solutionCode,
                                    title = "راه‌حل استاندارد",
                                )
                                Text(
                                    text = selectedExercise.solutionExplanationFa,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CodeToSecondaryText,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Python Code Editor IDE Card
        item {
            val lineCount = remember(editorCode) { editorCode.lines().size.coerceAtLeast(5) }
            val quickSnippets = remember {
                listOf("    " to "Tab", "print()" to "print()", "()" to "()", "\"\"" to "\"\"", ":" to ":", "=" to "=", "[]" to "[]", "{}" to "{}")
            }

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color(0xFF0A1020),
                border = BorderStroke(1.dp, CodeToPrimaryBlue.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Editor Toolbar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(CodeToSurfaceSecondary)
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.Code, contentDescription = null, tint = CodeToAccentMint, modifier = Modifier.size(20.dp))
                            Text("main.py", fontFamily = JetBrainsMonoFontFamily, fontSize = 13.sp, color = CodeToMainText)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = {
                                    editorCode = if (isSandboxMode) "" else selectedExercise.starterCode
                                    executionResult = null
                                    exerciseMatchedExpected = false
                                },
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, CodeToBorder),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.testTag("reset_code_button"),
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = "بازنشانی", tint = CodeToSecondaryText, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("بازنشانی", style = MaterialTheme.typography.labelSmall, color = CodeToSecondaryText)
                            }
                            Button(
                                onClick = {
                                    scope.launch {
                                        val res = onExecutePython(editorCode, stdinInput)
                                        executionResult = res
                                        if (!isSandboxMode && res.isSuccess) {
                                            val actual = res.output.trimEnd()
                                            val expected = selectedExercise.expectedOutput.trimEnd()
                                            if (actual == expected) {
                                                exerciseMatchedExpected = true
                                                onExercisePassed(selectedExercise.id, editorCode, selectedExercise.xpReward)
                                            } else {
                                                exerciseMatchedExpected = false
                                            }
                                        }
                                    }
                                },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = CodeToAccentMint, contentColor = CodeToBackground),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                                modifier = Modifier.testTag("run_python_button"),
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = "اجرا", modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("اجرا", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }

                    // Quick Python Symbol Bar
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(CodeToSurface)
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            quickSnippets.forEach { (snippet, label) ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = CodeToSurfaceElevated,
                                    modifier = Modifier.clickable {
                                        editorCode += snippet
                                    },
                                ) {
                                    Text(
                                        text = label,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 12.sp,
                                        color = CodeToMainText,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    )
                                }
                            }
                        }

                        // Code Editor with Line Numbers (LTR)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                        ) {
                            Column(
                                horizontalAlignment = Alignment.End,
                                modifier = Modifier.padding(end = 10.dp, top = 2.dp),
                            ) {
                                for (line in 1..lineCount) {
                                    Text(
                                        text = "$line",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 13.sp,
                                        lineHeight = 22.sp,
                                        color = CodeToSecondaryText.copy(alpha = 0.5f),
                                    )
                                }
                            }
                            BasicTextField(
                                value = editorCode,
                                onValueChange = { editorCode = it },
                                textStyle = TextStyle(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 14.sp,
                                    lineHeight = 22.sp,
                                    color = CodeToMainText,
                                ),
                                cursorBrush = SolidColor(CodeToAccentMint),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(210.dp)
                                    .testTag("python_code_editor"),
                            )
                        }
                    }
                }
            }
        }

        // Optional Stdin field for input()
        item {
            OutlinedTextField(
                value = stdinInput,
                onValueChange = { stdinInput = it },
                label = { Text("ورودی برنامه (برای دستور input() - هر خط یک ورودی)", color = CodeToSecondaryText) },
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CodeToPrimaryBlue,
                    unfocusedBorderColor = CodeToBorder,
                    focusedContainerColor = CodeToSurface,
                    unfocusedContainerColor = CodeToSurface,
                    focusedTextColor = CodeToMainText,
                    unfocusedTextColor = CodeToMainText,
                ),
                modifier = Modifier.fillMaxWidth(),
            )
        }

        // Output Console
        item {
            val res = executionResult
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color(0xFF070B15),
                border = BorderStroke(
                    1.dp,
                    when {
                        res == null -> CodeToBorder
                        !res.isSuccess -> CodeToError
                        exerciseMatchedExpected -> CodeToAccentMint
                        else -> CodeToPrimaryBlue
                    },
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("python_output_console"),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "کنسول خروجی",
                            style = MaterialTheme.typography.titleSmall,
                            color = CodeToAccentMint,
                        )
                        if (res != null) {
                            Text(
                                text = "${res.executionTimeMs.toFa()} میلی‌ثانیه",
                                style = MaterialTheme.typography.labelSmall,
                                color = CodeToSecondaryText,
                            )
                        }
                    }

                    if (res == null) {
                        Text(
                            text = "دکمه «اجرا» را بزن تا خروجی کد پایتون تو اینجا نمایش داده شود.",
                            style = MaterialTheme.typography.bodySmall,
                            color = CodeToSecondaryText,
                        )
                    } else if (res.isSuccess) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Text(
                                text = res.output.ifBlank { "(برنامه بدون خروجی متنی اجرا شد)" },
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 14.sp,
                                color = CodeToMainText,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                        if (!isSandboxMode) {
                            if (exerciseMatchedExpected) {
                                CodiTipBanner(
                                    title = "آفرین! تمرین حل شد",
                                    message = "خروجی کد تو کاملاً با خروجی مورد انتظار مطابقت دارد!",
                                    mood = CodiMood.CELEBRATING,
                                    accentColor = CodeToAccentMint,
                                )
                            } else {
                                CodiTipBanner(
                                    title = "یک قدم دیگر مانده",
                                    message = "کد بدون خطا اجرا شد، اما خروجی هنوز با خروجی مورد انتظار این تمرین یکی نیست.",
                                    mood = CodiMood.THINKING,
                                    accentColor = CodeToWarningYellow,
                                )
                            }
                        }
                    } else {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Text(
                                text = res.errorMessage ?: "Execution Error",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 13.sp,
                                color = CodeToError,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                        if (!res.persianHint.isNullOrBlank()) {
                            CodiTipBanner(
                                title = "توضیح خطا از کُدی",
                                message = res.persianHint,
                                mood = CodiMood.ERROR,
                                accentColor = CodeToError,
                            )
                        }
                    }
                }
            }
        }
    }
}
