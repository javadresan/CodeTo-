package com.example.data.curriculum

import com.example.data.models.CodeExample
import com.example.data.models.Lesson
import com.example.data.models.QuestionType
import com.example.data.models.QuizQuestion

/**
 * Helper builders to keep all 12 level curriculum files clean, readable, and strictly typed.
 */
fun lessonSpec(
    id: String,
    levelId: Int,
    moduleId: String,
    orderInLevel: Int,
    titleFa: String,
    minutes: Int,
    xp: Int,
    objectives: List<String>,
    explanation: String,
    code: String,
    expectedOutput: String,
    exampleTitle: String = "مثال عملی پایتون",
    realWorld: String,
    codiNote: String,
    commonMistake: String,
    challengeStarter: String,
    challengeInstruction: String,
    challengeExpected: String,
    quizType: QuestionType = QuestionType.MULTIPLE_CHOICE,
    quizPrompt: String,
    quizCode: String? = null,
    quizOptions: List<String>,
    quizCorrectIdx: Int,
    quizExplanation: String,
): Lesson = Lesson(
    id = id,
    levelId = levelId,
    moduleId = moduleId,
    orderInLevel = orderInLevel,
    titleFa = titleFa,
    estimatedMinutes = minutes,
    xpReward = xp,
    objectivesFa = objectives,
    explanationFa = explanation,
    examples = listOf(CodeExample(exampleTitle, code, expectedOutput)),
    realWorldExampleFa = realWorld,
    codiNoteFa = codiNote,
    commonMistakeFa = commonMistake,
    interactiveChallengeStarter = challengeStarter,
    interactiveChallengeInstruction = challengeInstruction,
    interactiveChallengeExpectedOutput = challengeExpected,
    assessment = QuizQuestion(
        id = "${id}_Q",
        type = quizType,
        promptFa = quizPrompt,
        codeSnippet = quizCode,
        options = quizOptions,
        correctOptionIndex = quizCorrectIdx,
        expectedOutputForCode = if (quizType == QuestionType.WRITE_CODE) challengeExpected else null,
        starterCodeForWrite = if (quizType == QuestionType.WRITE_CODE) challengeStarter else null,
        explanationFa = quizExplanation,
        xpReward = 15,
    ),
)

fun mcq(
    id: String,
    prompt: String,
    options: List<String>,
    correctIdx: Int,
    explanation: String,
    code: String? = null,
    type: QuestionType = QuestionType.MULTIPLE_CHOICE,
): QuizQuestion = QuizQuestion(
    id = id,
    type = type,
    promptFa = prompt,
    codeSnippet = code,
    options = options,
    correctOptionIndex = correctIdx,
    explanationFa = explanation,
    xpReward = 20,
)
