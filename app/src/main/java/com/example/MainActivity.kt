package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.features.achievements.AchievementsScreen
import com.example.features.home.HomeScreen
import com.example.features.learning_path.LearningPathScreen
import com.example.features.lessons.LessonDetailScreen
import com.example.features.onboarding.OnboardingScreen
import com.example.features.onboarding.SplashScreen
import com.example.features.practice.PracticeScreen
import com.example.features.profile.ProfileScreen
import com.example.features.quizzes.QuizScreen
import com.example.features.settings.SettingsScreen
import com.example.shared.components.AchievementUnlockDialog
import com.example.shared.components.CodeToBottomNavBar
import com.example.shared.components.MainTab
import com.example.ui.MainViewModel
import com.example.ui.theme.CodeToBackground
import com.example.ui.theme.CodeToTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CodeToAppRoot()
        }
    }
}

@Composable
fun CodeToAppRoot(viewModel: MainViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val pendingAchievement by viewModel.pendingAchievement.collectAsStateWithLifecycle()
    val practiceInitialCode by viewModel.practiceInitialCode.collectAsStateWithLifecycle()
    val isSettingsLoaded by viewModel.isSettingsLoaded.collectAsStateWithLifecycle()

    CodeToTheme(
        fontScale = state.settings.fontSizeScale,
        animationsEnabled = state.settings.animationsEnabled,
    ) {
        val navController = rememberNavController()
        val backStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = backStackEntry?.destination?.route

        val normalizedTabRoute = when {
            currentRoute == null -> null
            currentRoute.startsWith("practice") -> MainTab.PRACTICE.route
            else -> currentRoute
        }
        val showBottomBar = normalizedTabRoute in MainTab.entries.map { it.route }

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = CodeToBackground,
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (showBottomBar) {
                    CodeToBottomNavBar(
                        currentRoute = normalizedTabRoute,
                        onNavigate = { tab ->
                            val targetRoute = if (tab == MainTab.PRACTICE) "practice" else tab.route
                            navController.navigate(targetRoute) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                    )
                }
            },
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = "splash",
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                composable("splash") {
                    SplashScreen(
                        isSettingsLoaded = isSettingsLoaded,
                        onboardingCompleted = state.settings.onboardingCompleted,
                        onNavigateToOnboarding = {
                            navController.navigate("onboarding") {
                                popUpTo("splash") { inclusive = true }
                            }
                        },
                        onNavigateToHome = {
                            navController.navigate(MainTab.HOME.route) {
                                popUpTo("splash") { inclusive = true }
                            }
                        },
                    )
                }

                composable("onboarding") {
                    OnboardingScreen(
                        onFinishOnboarding = {
                            viewModel.completeOnboarding()
                            navController.navigate(MainTab.HOME.route) {
                                popUpTo("onboarding") { inclusive = true }
                            }
                        },
                    )
                }

                composable(MainTab.HOME.route) {
                    HomeScreen(
                        state = state,
                        onContinueLesson = { lessonId ->
                            navController.navigate("lesson/$lessonId")
                        },
                        onOpenDailyChallenge = { exId ->
                            navController.navigate("practice?exId=$exId")
                        },
                        onOpenAchievements = {
                            navController.navigate(MainTab.ACHIEVEMENTS.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onOpenLearningPath = {
                            navController.navigate(MainTab.PATH.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                    )
                }

                composable(MainTab.PATH.route) {
                    LearningPathScreen(
                        state = state,
                        onOpenLesson = { lessonId ->
                            navController.navigate("lesson/$lessonId")
                        },
                        onOpenQuiz = { quizId ->
                            navController.navigate("quiz/$quizId")
                        },
                    )
                }

                composable(
                    route = "practice?exId={exId}",
                    arguments = listOf(
                        navArgument("exId") {
                            type = NavType.StringType
                            nullable = true
                            defaultValue = null
                        }
                    ),
                ) { entry ->
                    val exId = entry.arguments?.getString("exId")
                    PracticeScreen(
                        state = state,
                        initialExerciseId = exId,
                        initialCustomCode = practiceInitialCode,
                        onConsumeCustomCode = { viewModel.setPracticeInitialCode(null) },
                        onExecutePython = { code, stdin -> viewModel.runPythonCode(code, stdin) },
                        onExercisePassed = { exerciseId, code, xp ->
                            viewModel.completeExercise(exerciseId, code, xp)
                        },
                    )
                }

                composable(MainTab.ACHIEVEMENTS.route) {
                    AchievementsScreen(state = state)
                }

                composable(MainTab.PROFILE.route) {
                    ProfileScreen(
                        state = state,
                        onUpdateDisplayName = { viewModel.updateDisplayName(it) },
                        onOpenSettings = { navController.navigate("settings") },
                    )
                }

                composable("settings") {
                    SettingsScreen(
                        settings = state.settings,
                        onBack = { navController.popBackStack() },
                        onUpdateFontScale = { viewModel.updateFontScale(it) },
                        onUpdateSoundEnabled = { viewModel.updateSoundEnabled(it) },
                        onUpdateAnimationsEnabled = { viewModel.updateAnimationsEnabled(it) },
                        onUpdateDailyGoal = { viewModel.updateDailyGoal(it) },
                        onResetProgress = { viewModel.resetAllProgress() },
                    )
                }

                composable(
                    route = "lesson/{lessonId}",
                    arguments = listOf(navArgument("lessonId") { type = NavType.StringType }),
                ) { entry ->
                    val lessonId = entry.arguments?.getString("lessonId") ?: return@composable
                    LaunchedEffect(lessonId) {
                        viewModel.onLessonOpened(lessonId)
                    }
                    LessonDetailScreen(
                        lessonId = lessonId,
                        state = state,
                        onBack = { navController.popBackStack() },
                        onNavigateLesson = { nextId ->
                            navController.navigate("lesson/$nextId") {
                                popUpTo("lesson/$lessonId") { inclusive = true }
                            }
                        },
                        onRunInPractice = { code ->
                            viewModel.setPracticeInitialCode(code)
                            navController.navigate("practice") {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                            }
                        },
                        onExecutePython = { code -> viewModel.runPythonCode(code) },
                        onCompleteLesson = { id, score -> viewModel.completeLesson(id, score) },
                    )
                }

                composable(
                    route = "quiz/{quizId}",
                    arguments = listOf(navArgument("quizId") { type = NavType.StringType }),
                ) { entry ->
                    val quizId = entry.arguments?.getString("quizId") ?: return@composable
                    QuizScreen(
                        quizId = quizId,
                        onBack = { navController.popBackStack() },
                        onQuizCompleted = { id, score, total, xp ->
                            viewModel.completeQuiz(id, score, total, xp)
                        },
                    )
                }
            }
        }

        pendingAchievement?.let { achievement ->
            AchievementUnlockDialog(
                achievement = achievement,
                onDismiss = { viewModel.dismissAchievementDialog() },
            )
        }
    }
}
