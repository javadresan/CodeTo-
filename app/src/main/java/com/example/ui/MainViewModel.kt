package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.SoundEffects
import com.example.data.database.CodeToDatabase
import com.example.data.local_storage.SettingsDataStore
import com.example.data.models.Achievement
import com.example.data.repository.AppLearningState
import com.example.data.repository.CodeToRepository
import com.example.python.ExecutionResult
import com.example.python.LocalPythonEngine
import com.example.python.PythonExecutionEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val database = CodeToDatabase.getInstance(application)
    private val settingsStore = SettingsDataStore(application)
    private val repository = CodeToRepository(database, settingsStore)
    private val pythonEngine: PythonExecutionEngine = LocalPythonEngine

    val uiState: StateFlow<AppLearningState> = repository.appStateFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = AppLearningState(),
        )

    private val _pendingAchievement = MutableStateFlow<Achievement?>(null)
    val pendingAchievement: StateFlow<Achievement?> = _pendingAchievement.asStateFlow()

    private val _practiceInitialCode = MutableStateFlow<String?>(null)
    val practiceInitialCode: StateFlow<String?> = _practiceInitialCode.asStateFlow()

    private val _isSettingsLoaded = MutableStateFlow(false)
    val isSettingsLoaded: StateFlow<Boolean> = _isSettingsLoaded.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureInitialized()
            repository.appStateFlow.collect { state ->
                SoundEffects.setEnabled(state.settings.soundEnabled)
                _isSettingsLoaded.value = true
            }
        }
    }

    fun dismissAchievementDialog() {
        _pendingAchievement.value = null
    }

    fun setPracticeInitialCode(code: String?) {
        _practiceInitialCode.value = code
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            repository.setOnboardingCompleted(true)
        }
    }

    fun onLessonOpened(lessonId: String) {
        viewModelScope.launch {
            repository.recordLessonOpened(lessonId)
        }
    }

    fun completeLesson(lessonId: String, quizScore: Int = 100) {
        viewModelScope.launch {
            val unlocked = repository.completeLesson(lessonId, quizScore)
            if (unlocked.isNotEmpty()) {
                SoundEffects.playAchievement()
                _pendingAchievement.value = unlocked.first()
            } else {
                SoundEffects.playSuccess()
            }
        }
    }

    fun completeExercise(exerciseId: String, code: String, xpReward: Int) {
        viewModelScope.launch {
            val unlocked = repository.completeExercise(exerciseId, code, xpReward)
            if (unlocked.isNotEmpty()) {
                SoundEffects.playAchievement()
                _pendingAchievement.value = unlocked.first()
            } else {
                SoundEffects.playSuccess()
            }
        }
    }

    fun completeQuiz(quizId: String, score: Int, totalQuestions: Int, xpReward: Int) {
        viewModelScope.launch {
            val unlocked = repository.completeQuiz(quizId, score, totalQuestions, xpReward)
            if (unlocked.isNotEmpty()) {
                SoundEffects.playAchievement()
                _pendingAchievement.value = unlocked.first()
            } else if (totalQuestions > 0 && score.toFloat() / totalQuestions >= 0.6f) {
                SoundEffects.playSuccess()
            }
        }
    }

    suspend fun runPythonCode(code: String, stdinText: String = ""): ExecutionResult {
        val stdinLines = if (stdinText.isBlank()) emptyList() else stdinText.lines()
        val result = withContext(Dispatchers.Default) {
            pythonEngine.execute(code, stdinLines)
        }
        if (result.isSuccess) SoundEffects.playSuccess() else SoundEffects.playError()
        return result
    }

    fun updateFontScale(scale: Float) = viewModelScope.launch { repository.setFontSizeScale(scale) }
    fun updateSoundEnabled(enabled: Boolean) = viewModelScope.launch { repository.setSoundEnabled(enabled) }
    fun updateAnimationsEnabled(enabled: Boolean) = viewModelScope.launch { repository.setAnimationsEnabled(enabled) }
    fun updateDailyGoal(count: Int) = viewModelScope.launch { repository.setDailyGoalLessons(count) }
    fun updateDisplayName(name: String) = viewModelScope.launch { repository.setDisplayName(name) }

    fun resetAllProgress() {
        viewModelScope.launch {
            repository.resetAllProgress()
        }
    }
}
