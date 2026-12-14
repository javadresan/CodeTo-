package com.example.features.lessons

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WorkOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.PersianUtils.toFa
import com.example.data.curriculum.CurriculumRepository
import com.example.data.models.QuestionType
import com.example.data.repository.AppLearningState
import com.example.python.ExecutionResult
import com.example.shared.components.GlowingProgressBar
import com.example.shared.components.GradientPrimaryButton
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
fun LessonDetailScreen(
    lessonId: String,
    state: AppLearningState,
    onBack: () -> Unit,
    onNavigateLesson: (String) -> Unit,
    onRunInPractice: (String) -> Unit,
    onExecutePython: suspend (String) -> ExecutionResult,
    onCompleteLesson: (String, Int) -> Unit,
) {
    BackHandler(onBack = onBack)

    val lesson = CurriculumRepository.getLesson(lessonId)
    if (lesson == null) {
        Box(modifier = Modifier.fillMaxSize().background(CodeToBackground), contentAlignment = Alignment.Center) {
            Text("درس مورد نظر پیدا نشد.", color = CodeToMainText)
        }
        return
    }

    val level = CurriculumRepository.getLevel(lesson.levelId)
    val module = CurriculumRepository.getModule(lesson.moduleId)
    val prevLesson = CurriculumRepository.getPreviousLesson(lesson.id)
    val nextLesson = CurriculumRepository.getNextLesson(lesson.id)
    val isCompleted = lesson.id in state.completedLessonIds

    val scope = rememberCoroutineScope()
    var challengeCode by remember(lesson.id) { mutableStateOf(lesson.interactiveChallengeStarter) }
    var challengeResult by remember(lesson.id) { mutableStateOf<ExecutionResult?>(null) }

    var selectedOption by remember(lesson.id) { mutableStateOf<Int?>(null) }
    var quizCodeAnswer by remember(lesson.id) { mutableStateOf(lesson.assessment.starterCodeForWrite ?: "") }
    var quizCodeResult by remember(lesson.id) { mutableStateOf<ExecutionResult?>(null) }
    var assessmentPassed by remember(lesson.id) { mutableStateOf(isCompleted) }
    var assessmentFeedback by remember(lesson.id) { mutableStateOf<String?>(null) }

    LaunchedEffect(isCompleted) {
        if (isCompleted) assessmentPassed = true
    }

    Scaffold(
        containerColor = CodeToBackground,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            Surface(
                color = CodeToSurface,
                border = BorderStroke(1.dp, CodeToBorder),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets(top = 0))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(onClick = onBack, modifier = Modifier.minimumInteractiveComponentSize()) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "بازگشت",
                                tint = CodeToMainText,
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "سطح ${lesson.levelId.toFa()} • ${module?.titleFa ?: ""}",
                                style = MaterialTheme.typography.labelSmall,
                                color = CodeToAccentMint,
                            )
                            Text(
                                text = lesson.titleFa,
                                style = MaterialTheme.typography.titleMedium,
                                color = CodeToMainText,
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = CodeToPrimaryBlue.copy(alpha = 0.2f),
                        ) {
                            Text(
                                text = "${lesson.estimatedMinutes.toFa()} دقیقه",
                                style = MaterialTheme.typography.labelSmall,
                                color = CodeToMainText,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            )
                        }
                    }

                    val levelLessonsCount = level?.modules?.sumOf { it.lessons.size } ?: 15
                    GlowingProgressBar(
                        progress = ((lesson.orderInLevel - ((lesson.levelId - 1) * 15)).toFloat() / levelLessonsCount).coerceIn(0f, 1f),
                        heightDp = 6,
                    )
                }
            }
        },
        bottomBar = {
            Surface(
                color = CodeToSurface,
                border = BorderStroke(1.dp, CodeToBorder),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedButton(
                        onClick = { prevLesson?.let { onNavigateLesson(it.id) } },
                        enabled = prevLesson != null,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, CodeToBorder),
                        modifier = Modifier.height(48.dp),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("قبلی")
                    }

                    GradientPrimaryButton(
                        text = if (isCompleted) "تکمیل‌شده" else "تکمیل درس (+${lesson.xpReward.toFa()} XP)",
                        icon = Icons.Filled.CheckCircle,
                        enabled = assessmentPassed && !isCompleted,
                        onClick = { onCompleteLesson(lesson.id, 100) },
                        modifier = Modifier.weight(1f),
                        testTag = "complete_lesson_button",
                    )

                    OutlinedButton(
                        onClick = { nextLesson?.let { onNavigateLesson(it.id) } },
                        enabled = nextLesson != null && isCompleted,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, if (isCompleted) CodeToAccentMint else CodeToBorder),
                        modifier = Modifier.height(48.dp),
                    ) {
                        Text("بعدی")
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                }
            }
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Learning Objectives
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = CodeToSurface,
                    border = BorderStroke(1.dp, CodeToBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("اهداف این درس", style = MaterialTheme.typography.titleSmall, color = CodeToAccentMint)
                        lesson.objectivesFa.forEach { obj ->
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = CodeToAccentMint, modifier = Modifier.size(16.dp))
                                Text(obj, style = MaterialTheme.typography.bodyMedium, color = CodeToMainText)
                            }
                        }
                    }
                }
            }

            // Explanation
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = CodeToSurface,
                    border = BorderStroke(1.dp, CodeToBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("آموزش گام‌به‌گام", style = MaterialTheme.typography.titleMedium, color = CodeToMainText)
                        Text(lesson.explanationFa, style = MaterialTheme.typography.bodyLarge, color = CodeToMainText)
                    }
                }
            }

            // Examples
            lesson.examples.forEach { ex ->
                item {
                    PythonCodeCard(
                        code = ex.code,
                        expectedOutput = ex.expectedOutput,
                        title = ex.title,
                        onRunInPractice = onRunInPractice,
                    )
                }
            }

            // Real World Example
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = CodeToSurfaceSecondary,
                    border = BorderStroke(1.dp, CodeToPrimaryBlue.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(Icons.Filled.WorkOutline, contentDescription = null, tint = CodeToPrimaryBlue)
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("کاربرد در دنیای واقعی", style = MaterialTheme.typography.labelLarge, color = CodeToPrimaryBlue)
                            Text(lesson.realWorldExampleFa, style = MaterialTheme.typography.bodyMedium, color = CodeToMainText)
                        }
                    }
                }
            }

            // Codi Tip + Common Mistake
            item {
                CodiTipBanner(
                    title = "نکته طلایی کُدی",
                    message = lesson.codiNoteFa,
                    mood = CodiMood.HAPPY,
                )
            }

            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = CodeToError.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, CodeToError.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(Icons.Filled.Warning, contentDescription = null, tint = CodeToWarningYellow)
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("اشتباه رایج مبتدی‌ها", style = MaterialTheme.typography.labelLarge, color = CodeToWarningYellow)
                            Text(lesson.commonMistakeFa, style = MaterialTheme.typography.bodyMedium, color = CodeToMainText)
                        }
                    }
                }
            }

            // Embedded Interactive Exercise
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = CodeToSurface,
                    border = BorderStroke(1.dp, CodeToSecondaryPurple.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("تمرین تعاملی داخل درس", style = MaterialTheme.typography.titleMedium, color = CodeToSecondaryPurple)
                        Text(lesson.interactiveChallengeInstruction, style = MaterialTheme.typography.bodyMedium, color = CodeToMainText)

                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            OutlinedTextField(
                                value = challengeCode,
                                onValueChange = { challengeCode = it },
                                textStyle = TextStyle(fontFamily = JetBrainsMonoFontFamily, fontSize = 14.sp, color = CodeToMainText),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = CodeToAccentMint,
                                    unfocusedBorderColor = CodeToBorder,
                                    focusedContainerColor = CodeToBackground,
                                    unfocusedContainerColor = CodeToBackground,
                                ),
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = {
                                    scope.launch {
                                        challengeResult = onExecutePython(challengeCode)
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = CodeToAccentMint, contentColor = CodeToBackground),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("lesson_run_code_button"),
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("اجرای کد")
                            }
                            OutlinedButton(
                                onClick = { onRunInPractice(challengeCode) },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, CodeToBorder),
                            ) {
                                Text("باز کردن در آزمایشگاه", color = CodeToMainText)
                            }
                        }

                        challengeResult?.let { res ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = CodeToBackground,
                                border = BorderStroke(1.dp, if (res.isSuccess) CodeToAccentMint else CodeToError),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = if (res.isSuccess) "خروجی واقعی پایتون:" else "خطای اجرا:",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (res.isSuccess) CodeToAccentMint else CodeToError,
                                    )
                                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                        Text(
                                            text = if (res.isSuccess) res.output.ifBlank { "(بدون خروجی چاپی)" } else (res.errorMessage ?: ""),
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontSize = 13.sp,
                                            color = CodeToMainText,
                                        )
                                    }
                                    if (!res.isSuccess && !res.persianHint.isNullOrBlank()) {
                                        Text(res.persianHint, style = MaterialTheme.typography.bodySmall, color = CodeToWarningYellow)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Assessment Question to unlock lesson completion
            item {
                val q = lesson.assessment
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = CodeToSurface,
                    border = BorderStroke(1.dp, if (assessmentPassed) CodeToAccentMint else CodeToPrimaryBlue),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.Psychology, contentDescription = null, tint = CodeToAccentMint)
                            Text("ارزیابی پایان درس (برای باز کردن درس بعدی)", style = MaterialTheme.typography.titleSmall, color = CodeToAccentMint)
                        }
                        Text(q.promptFa, style = MaterialTheme.typography.bodyLarge, color = CodeToMainText)

                        if (!q.codeSnippet.isNullOrBlank()) {
                            PythonCodeCard(code = q.codeSnippet, title = "کد سوال")
                        }

                        if (q.type == QuestionType.WRITE_CODE) {
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                OutlinedTextField(
                                    value = quizCodeAnswer,
                                    onValueChange = { quizCodeAnswer = it },
                                    textStyle = TextStyle(fontFamily = JetBrainsMonoFontFamily, fontSize = 14.sp, color = CodeToMainText),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = CodeToAccentMint,
                                        unfocusedBorderColor = CodeToBorder,
                                        focusedContainerColor = CodeToBackground,
                                        unfocusedContainerColor = CodeToBackground,
                                    ),
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                            Button(
                                onClick = {
                                    scope.launch {
                                        val res = onExecutePython(quizCodeAnswer)
                                        quizCodeResult = res
                                        val expected = q.expectedOutputForCode?.trim() ?: ""
                                        if (res.isSuccess && res.output.trim() == expected) {
                                            assessmentPassed = true
                                            assessmentFeedback = "آفرین! خروجی دقیقاً درست است. حالا می‌توانی درس را تکمیل کنی!"
                                        } else {
                                            assessmentFeedback = if (!res.isSuccess) {
                                                res.persianHint ?: res.errorMessage
                                            } else {
                                                "خروجی تو «${res.output.trim()}» شد، اما خروجی مورد انتظار «$expected» است."
                                            }
                                        }
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = CodeToPrimaryBlue),
                                modifier = Modifier.testTag("verify_lesson_code_quiz"),
                            ) {
                                Text("بررسی کد")
                            }
                        } else {
                            q.options.forEachIndexed { idx, option ->
                                val isSelected = selectedOption == idx
                                val isRight = idx == q.correctOptionIndex
                                val borderColor = when {
                                    selectedOption == null -> CodeToBorder
                                    isSelected && isRight -> CodeToAccentMint
                                    isSelected && !isRight -> CodeToError
                                    else -> CodeToBorder
                                }
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isSelected) CodeToSurfaceElevated else CodeToSurfaceSecondary,
                                    border = BorderStroke(1.dp, borderColor),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            selectedOption = idx
                                            if (idx == q.correctOptionIndex) {
                                                assessmentPassed = true
                                                assessmentFeedback = "پاسخ صحیح! ${q.explanationFa}"
                                            } else {
                                                assessmentFeedback = "دقیق‌تر نگاه کن! ${q.explanationFa}"
                                            }
                                        }
                                        .testTag("lesson_quiz_option_$idx"),
                                ) {
                                    Text(
                                        text = option,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = CodeToMainText,
                                        modifier = Modifier.padding(14.dp),
                                    )
                                }
                            }
                        }

                        if (!assessmentFeedback.isNullOrBlank()) {
                            CodiTipBanner(
                                title = if (assessmentPassed) "تایید کُدی" else "راهنمایی کُدی",
                                message = assessmentFeedback ?: "",
                                mood = if (assessmentPassed) CodiMood.CELEBRATING else CodiMood.ENCOURAGING,
                                accentColor = if (assessmentPassed) CodeToAccentMint else CodeToWarningYellow,
                            )
                        }
                    }
                }
            }
        }
    }
}
