package com.example.data.models

enum class QuestionType {
    MULTIPLE_CHOICE,
    TRUE_FALSE,
    FIND_OUTPUT,
    IDENTIFY_ERROR,
    COMPLETE_CODE,
    WRITE_CODE,
}

data class CodeExample(
    val title: String,
    val code: String,
    val expectedOutput: String,
)

data class QuizQuestion(
    val id: String,
    val type: QuestionType,
    val promptFa: String,
    val codeSnippet: String? = null,
    val options: List<String> = emptyList(),
    val correctOptionIndex: Int = 0,
    val expectedOutputForCode: String? = null,
    val starterCodeForWrite: String? = null,
    val explanationFa: String,
    val xpReward: Int = 15,
)

data class Lesson(
    val id: String,
    val levelId: Int,
    val moduleId: String,
    val orderInLevel: Int,
    val titleFa: String,
    val estimatedMinutes: Int,
    val xpReward: Int,
    val objectivesFa: List<String>,
    val explanationFa: String,
    val examples: List<CodeExample>,
    val realWorldExampleFa: String,
    val codiNoteFa: String,
    val commonMistakeFa: String,
    val interactiveChallengeStarter: String,
    val interactiveChallengeInstruction: String,
    val interactiveChallengeExpectedOutput: String,
    val assessment: QuizQuestion,
)

data class LearningModule(
    val id: String,
    val levelId: Int,
    val order: Int,
    val titleFa: String,
    val descriptionFa: String,
    val lessons: List<Lesson>,
    val moduleQuiz: List<QuizQuestion>,
)

data class CurriculumLevel(
    val id: Int,
    val titleFa: String,
    val subtitleFa: String,
    val introductionFa: String,
    val badgeTitleFa: String,
    val accentColorHex: Long,
    val modules: List<LearningModule>,
    val finalExam: List<QuizQuestion>,
)

data class PracticeExercise(
    val id: String,
    val categoryFa: String,
    val titleFa: String,
    val difficultyFa: String,
    val xpReward: Int,
    val instructionsFa: String,
    val starterCode: String,
    val expectedOutput: String,
    val stdinLines: List<String> = emptyList(),
    val hintFa: String,
    val solutionCode: String,
    val solutionExplanationFa: String,
)

data class Achievement(
    val id: String,
    val titleFa: String,
    val descriptionFa: String,
    val categoryFa: String,
    val xpReward: Int,
    val iconKey: String,
)

data class DailyMission(
    val id: String,
    val titleFa: String,
    val targetCount: Int,
    val currentCount: Int,
    val xpReward: Int,
) {
    val isCompleted: Boolean get() = currentCount >= targetCount
}
