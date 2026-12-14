package com.example

import com.example.core.PersianUtils
import com.example.data.curriculum.AchievementsCatalog
import com.example.data.curriculum.CurriculumRepository
import com.example.data.curriculum.PracticeExercisesBank
import com.example.python.LocalPythonEngine
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun curriculum_has_12_levels_60_modules_and_180_unique_lessons() {
        assertEquals(12, CurriculumRepository.levels.size)
        assertEquals(60, CurriculumRepository.allModules.size)
        assertEquals(180, CurriculumRepository.allLessons.size)

        val uniqueIds = CurriculumRepository.allLessons.map { it.id }.toSet()
        assertEquals(180, uniqueIds.size)

        CurriculumRepository.allLessons.forEach { lesson ->
            assertTrue("Missing Persian title for ${lesson.id}", lesson.titleFa.isNotBlank())
            assertTrue("Missing explanation for ${lesson.id}", lesson.explanationFa.isNotBlank())
            assertTrue("Missing examples for ${lesson.id}", lesson.examples.isNotEmpty())
        }

        CurriculumRepository.levels.forEach { level ->
            assertEquals(5, level.modules.size)
            assertTrue("Missing finalExam for level ${level.id}", level.finalExam.isNotEmpty())
        }
    }

    @Test
    fun achievements_and_practice_bank_are_populated() {
        assertEquals(12, AchievementsCatalog.allAchievements.size)
        assertTrue(PracticeExercisesBank.exercises.size >= 15)
    }

    @Test
    fun python_engine_executes_variables_fstrings_and_loops() = runBlocking {
        val code = """
            name = "CodeTo"
            total = 0
            for i in range(1, 5):
                total += i
            print(f"{name}:{total}")
        """.trimIndent()
        val result = LocalPythonEngine.execute(code)
        assertTrue("Expected success, got ${result.errorMessage}", result.isSuccess)
        assertEquals("CodeTo:10", result.output)
    }

    @Test
    fun python_engine_executes_functions_recursion_and_list_comprehensions() = runBlocking {
        val code = """
            def fact(n):
                if n <= 1:
                    return 1
                return n * fact(n - 1)

            squares = [x ** 2 for x in range(1, 5) if x % 2 == 0]
            print(fact(5))
            print(squares)
        """.trimIndent()
        val result = LocalPythonEngine.execute(code)
        assertTrue("Expected success, got ${result.errorMessage}", result.isSuccess)
        assertEquals("120\n[4, 16]", result.output)
    }

    @Test
    fun python_engine_executes_oop_classes_and_try_except() = runBlocking {
        val code = """
            class Robot:
                def __init__(self, name):
                    self.name = name
                def greet(self):
                    return "Hi " + self.name

            c = Robot("Codi")
            print(c.greet())
            try:
                x = 10 // 0
            except ZeroDivisionError:
                print("handled")
        """.trimIndent()
        val result = LocalPythonEngine.execute(code)
        assertTrue("Expected success, got ${result.errorMessage}", result.isSuccess)
        assertEquals("Hi Codi\nhandled", result.output)
    }

    @Test
    fun python_engine_reports_real_errors_for_invalid_code() = runBlocking {
        val zeroDiv = LocalPythonEngine.execute("print(5 / 0)")
        assertFalse(zeroDiv.isSuccess)
        assertTrue((zeroDiv.errorMessage ?: "").contains("ZeroDivisionError"))

        val syntaxErr = LocalPythonEngine.execute("if True\n    print(1)")
        assertFalse(syntaxErr.isSuccess)
        assertTrue((syntaxErr.errorMessage ?: "").contains("SyntaxError"))
    }

    @Test
    fun persian_utils_formats_digits_and_levels() {
        assertEquals("۱۲۳", PersianUtils.toPersianDigits("123"))
        assertEquals(1, PersianUtils.calculateUserLevel(0))
        assertTrue(PersianUtils.calculateUserLevel(5000) >= 10)
    }
}
