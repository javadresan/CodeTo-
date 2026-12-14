package com.example.features.quizzes

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.core.PersianUtils.toFa
import com.example.data.curriculum.CurriculumRepository
import com.example.shared.components.GlowingProgressBar
import com.example.shared.components.GradientPrimaryButton
import com.example.shared.components.PythonCodeCard
import com.example.shared.mascot.CodiMascot
import com.example.shared.mascot.CodiMood
import com.example.shared.mascot.CodiTipBanner
import com.example.ui.theme.CodeToAccentMint
import com.example.ui.theme.CodeToBackground
import com.example.ui.theme.CodeToBorder
import com.example.ui.theme.CodeToError
import com.example.ui.theme.CodeToMainText
import com.example.ui.theme.CodeToSecondaryText
import com.example.ui.theme.CodeToSurface
import com.example.ui.theme.CodeToSurfaceElevated
import com.example.ui.theme.CodeToSurfaceSecondary
import com.example.ui.theme.CodeToWarningYellow

@Composable
fun QuizScreen(
    quizId: String,
    onBack: () -> Unit,
    onQuizCompleted: (quizId: String, score: Int, total: Int, xpReward: Int) -> Unit,
) {
    BackHandler(onBack = onBack)

    val quizData = remember(quizId) { CurriculumRepository.getQuizById(quizId) }
    if (quizData == null || quizData.second.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize().background(CodeToBackground), contentAlignment = Alignment.Center) {
            Text("آزمون پیدا نشد.", color = CodeToMainText)
        }
        return
    }

    val (quizTitle, questions) = quizData
    var currentIndex by remember(quizId) { mutableIntStateOf(0) }
    var selectedOption by remember(quizId) { mutableStateOf<Int?>(null) }
    var correctCount by remember(quizId) { mutableIntStateOf(0) }
    var isFinished by remember(quizId) { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CodeToBackground)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack, modifier = Modifier.minimumInteractiveComponentSize()) {
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "بازگشت", tint = CodeToMainText)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(quizTitle, style = MaterialTheme.typography.titleMedium, color = CodeToMainText)
                if (!isFinished) {
                    Text(
                        text = "سوال ${(currentIndex + 1).toFa()} از ${questions.size.toFa()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = CodeToAccentMint,
                    )
                }
            }
        }

        if (!isFinished) {
            GlowingProgressBar(
                progress = (currentIndex + 1).toFloat() / questions.size,
                heightDp = 7,
            )

            val q = questions[currentIndex]
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = CodeToSurface,
                    border = BorderStroke(1.dp, CodeToBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(q.promptFa, style = MaterialTheme.typography.titleMedium, color = CodeToMainText)
                        if (!q.codeSnippet.isNullOrBlank()) {
                            PythonCodeCard(code = q.codeSnippet, title = "قطعه کد")
                        }
                    }
                }

                q.options.forEachIndexed { idx, opt ->
                    val answered = selectedOption != null
                    val isSelected = selectedOption == idx
                    val isRight = idx == q.correctOptionIndex
                    val border = when {
                        !answered -> CodeToBorder
                        isRight -> CodeToAccentMint
                        isSelected && !isRight -> CodeToError
                        else -> CodeToBorder
                    }
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSelected) CodeToSurfaceElevated else CodeToSurface,
                        border = BorderStroke(1.5.dp, border),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = !answered) {
                                selectedOption = idx
                                if (idx == q.correctOptionIndex) {
                                    correctCount++
                                }
                            }
                            .testTag("quiz_option_$idx"),
                    ) {
                        Text(
                            text = opt,
                            style = MaterialTheme.typography.bodyLarge,
                            color = CodeToMainText,
                            modifier = Modifier.padding(16.dp),
                        )
                    }
                }

                if (selectedOption != null) {
                    val isCorrect = selectedOption == q.correctOptionIndex
                    CodiTipBanner(
                        title = if (isCorrect) "آفرین! پاسخ درست است" else "پاسخ درست نبود",
                        message = q.explanationFa,
                        mood = if (isCorrect) CodiMood.CELEBRATING else CodiMood.ENCOURAGING,
                        accentColor = if (isCorrect) CodeToAccentMint else CodeToWarningYellow,
                    )
                }
            }

            GradientPrimaryButton(
                text = if (currentIndex == questions.lastIndex) "مشاهده نتیجه نهایی" else "سوال بعدی",
                enabled = selectedOption != null,
                onClick = {
                    if (currentIndex == questions.lastIndex) {
                        val totalXp = questions.sumOf { it.xpReward }
                        onQuizCompleted(quizId, correctCount, questions.size, totalXp)
                        isFinished = true
                    } else {
                        currentIndex++
                        selectedOption = null
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                testTag = "quiz_next_button",
            )
        } else {
            val passed = (correctCount.toFloat() / questions.size) >= 0.6f
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = CodeToSurface,
                border = BorderStroke(1.5.dp, if (passed) CodeToAccentMint else CodeToWarningYellow),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    CodiMascot(
                        size = 130.dp,
                        mood = if (passed) CodiMood.CELEBRATING else CodiMood.ENCOURAGING,
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = if (passed) "تبریک! آزمون با موفقیت پاس شد" else "نیاز به مرور بیشتر داری!",
                        style = MaterialTheme.typography.headlineSmall,
                        color = if (passed) CodeToAccentMint else CodeToWarningYellow,
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "امتیاز تو: ${correctCount.toFa()} از ${questions.size.toFa()}",
                        style = MaterialTheme.typography.titleLarge,
                        color = CodeToMainText,
                    )
                    Spacer(Modifier.height(24.dp))
                    GradientPrimaryButton(
                        text = "بازگشت به مسیر یادگیری",
                        icon = Icons.Filled.CheckCircle,
                        onClick = onBack,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "quiz_finish_button",
                    )
                }
            }
        }
    }
}
