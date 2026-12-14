package com.example.python

data class ExecutionResult(
    val isSuccess: Boolean,
    val output: String,
    val errorType: String? = null,
    val errorMessage: String? = null,
    val persianHint: String? = null,
    val errorLine: Int? = null,
    val executionTimeMs: Long = 0L,
)

interface PythonExecutionEngine {
    suspend fun execute(code: String, stdinLines: List<String> = emptyList()): ExecutionResult
}

class PythonRuntimeException(
    val errorType: String,
    override val message: String,
    val persianHint: String,
    val line: Int = 1,
) : RuntimeException(message)

object LocalPythonEngine : PythonExecutionEngine {
    override suspend fun execute(code: String, stdinLines: List<String>): ExecutionResult {
        val startTime = System.currentTimeMillis()
        if (code.isBlank()) {
            return ExecutionResult(
                isSuccess = false,
                output = "",
                errorType = "EmptyCode",
                errorMessage = "No Python code provided.",
                persianHint = "ویرایشگر خالی است! چند خط کد پایتون بنویس و دکمه اجرا را بزن.",
                executionTimeMs = System.currentTimeMillis() - startTime,
            )
        }
        return try {
            val tokens = PythonLexer(code).tokenize()
            val program = PythonParser(tokens).parseProgram()
            val evaluator = PythonEvaluator(stdinLines)
            evaluator.execute(program)
            ExecutionResult(
                isSuccess = true,
                output = evaluator.getOutput(),
                executionTimeMs = (System.currentTimeMillis() - startTime).coerceAtLeast(1L),
            )
        } catch (e: PythonRuntimeException) {
            ExecutionResult(
                isSuccess = false,
                output = "",
                errorType = e.errorType,
                errorMessage = "Line ${e.line}: ${e.errorType}: ${e.message}",
                persianHint = e.persianHint,
                errorLine = e.line,
                executionTimeMs = (System.currentTimeMillis() - startTime).coerceAtLeast(1L),
            )
        } catch (e: Throwable) {
            ExecutionResult(
                isSuccess = false,
                output = "",
                errorType = "RuntimeError",
                errorMessage = e.message ?: "Unexpected execution error",
                persianHint = "خطای غیرمنتظره‌ای در اجرای کد رخ داد. ساختار کد و پرانتزها را بررسی کن.",
                executionTimeMs = (System.currentTimeMillis() - startTime).coerceAtLeast(1L),
            )
        }
    }
}
