package com.biosprint.app.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.biosprint.app.ui.screens.booster.ExamBoosterScreen
import com.biosprint.app.ui.screens.flashcards.FlashcardStudyScreen
import com.biosprint.app.ui.screens.flashcards.FlashcardsScreen
import com.biosprint.app.ui.screens.home.HomeScreen
import com.biosprint.app.ui.screens.notes.ChapterDetailScreen
import com.biosprint.app.ui.screens.notes.QuickNotesScreen
import com.biosprint.app.ui.screens.notes.TopicDetailScreen
import com.biosprint.app.ui.screens.onboarding.OnboardingScreen
import com.biosprint.app.ui.screens.practice.PracticeScreen
import com.biosprint.app.ui.screens.practice.QuizScreen
import com.biosprint.app.ui.screens.profile.ProfileScreen
import com.biosprint.app.ui.screens.splash.SplashScreen
import com.biosprint.app.ui.viewmodel.MainViewModel

private data class BottomNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)

private val bottomNavItems = listOf(
    BottomNavItem(Routes.HOME, "Home", Icons.Rounded.Home),
    BottomNavItem(Routes.QUICK_NOTES, "Notes", Icons.Rounded.MenuBook),
    BottomNavItem(Routes.FLASHCARDS, "Cards", Icons.Rounded.Style),
    BottomNavItem(Routes.PRACTICE, "Practice", Icons.Rounded.Quiz),
    BottomNavItem(Routes.PROFILE, "Profile", Icons.Rounded.Person)
)

@Composable
fun BioSprintNavHost(viewModel: MainViewModel) {
    val navController = rememberNavController()
    val settings by viewModel.settings.collectAsState()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val showBottomBar = currentRoute in bottomNavItems.map { it.route }

    fun navigateTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 4.dp
                ) {
                    bottomNavItems.forEach { item ->
                        val selected = currentRoute == item.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = { navigateTab(item.route) },
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = {
                                Text(
                                    text = item.label,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = if (showBottomBar) innerPadding.calculateBottomPadding() else 0.dp)
        ) {
            NavHost(
                navController = navController,
                startDestination = Routes.SPLASH
            ) {
                composable(Routes.SPLASH) {
                    SplashScreen(
                        onFinished = {
                            val next = if (settings.onboardingCompleted) Routes.HOME else Routes.ONBOARDING
                            navController.navigate(next) {
                                popUpTo(Routes.SPLASH) { inclusive = true }
                            }
                        }
                    )
                }

                composable(Routes.ONBOARDING) {
                    OnboardingScreen(
                        onComplete = { name, board, goal ->
                            viewModel.completeOnboarding(name, board, goal)
                            navController.navigate(Routes.HOME) {
                                popUpTo(Routes.ONBOARDING) { inclusive = true }
                            }
                        }
                    )
                }

                composable(Routes.HOME) {
                    HomeScreen(
                        viewModel = viewModel,
                        onOpenChapter = { navController.navigate(Routes.chapterDetail(it)) },
                        onOpenTopic = { navController.navigate(Routes.topicDetail(it)) },
                        onOpenQuickNotes = { navigateTab(Routes.QUICK_NOTES) },
                        onOpenFlashcards = { navigateTab(Routes.FLASHCARDS) },
                        onStartDailyChallenge = {
                            viewModel.startFlashcardDeck(
                                "Daily 10-Card Challenge",
                                viewModel.allFlashcards.shuffled().take(10)
                            )
                            navController.navigate(Routes.FLASHCARD_STUDY)
                        },
                        onOpenPractice = { navigateTab(Routes.PRACTICE) },
                        onOpenExamBooster = { navController.navigate(Routes.EXAM_BOOSTER) },
                        onOpenProfile = { navigateTab(Routes.PROFILE) }
                    )
                }

                composable(Routes.QUICK_NOTES) {
                    QuickNotesScreen(
                        viewModel = viewModel,
                        onOpenChapter = { navController.navigate(Routes.chapterDetail(it)) },
                        onOpenTopic = { navController.navigate(Routes.topicDetail(it)) }
                    )
                }

                composable(
                    route = Routes.CHAPTER_DETAIL,
                    arguments = listOf(navArgument("chapterId") { type = NavType.StringType })
                ) { entry ->
                    val chapterId = entry.arguments?.getString("chapterId") ?: return@composable
                    ChapterDetailScreen(
                        chapterId = chapterId,
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() },
                        onOpenTopic = { navController.navigate(Routes.topicDetail(it)) },
                        onStartChapterQuiz = { id ->
                            viewModel.startChapterQuiz(id)
                            navController.navigate(Routes.QUIZ_PLAYER)
                        },
                        onStartChapterFlashcards = { id ->
                            val ch = viewModel.getChapter(id)
                            viewModel.startFlashcardDeck(
                                ch?.title ?: "Chapter Cards",
                                viewModel.getFlashcardsForChapter(id)
                            )
                            navController.navigate(Routes.FLASHCARD_STUDY)
                        }
                    )
                }

                composable(
                    route = Routes.TOPIC_DETAIL,
                    arguments = listOf(navArgument("topicId") { type = NavType.StringType })
                ) { entry ->
                    val topicId = entry.arguments?.getString("topicId") ?: return@composable
                    TopicDetailScreen(
                        topicId = topicId,
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() },
                        onNavigateTopic = { nextId ->
                            navController.navigate(Routes.topicDetail(nextId)) {
                                popUpTo(Routes.TOPIC_DETAIL) { inclusive = true }
                            }
                        }
                    )
                }

                composable(Routes.FLASHCARDS) {
                    FlashcardsScreen(
                        viewModel = viewModel,
                        onOpenDeck = { title, cards ->
                            viewModel.startFlashcardDeck(title, cards)
                            navController.navigate(Routes.FLASHCARD_STUDY)
                        }
                    )
                }

                composable(Routes.FLASHCARD_STUDY) {
                    FlashcardStudyScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Routes.PRACTICE) {
                    PracticeScreen(
                        viewModel = viewModel,
                        onStartFullMock = {
                            viewModel.startFullMockTest()
                            navController.navigate(Routes.QUIZ_PLAYER)
                        },
                        onStartChapterQuiz = { id ->
                            viewModel.startChapterQuiz(id)
                            navController.navigate(Routes.QUIZ_PLAYER)
                        },
                        onStartMistakeReview = {
                            viewModel.startMistakeReviewQuiz()
                            navController.navigate(Routes.QUIZ_PLAYER)
                        },
                        onOpenExamBooster = { navController.navigate(Routes.EXAM_BOOSTER) }
                    )
                }

                composable(Routes.QUIZ_PLAYER) {
                    QuizScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Routes.EXAM_BOOSTER) {
                    ExamBoosterScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Routes.PROFILE) {
                    ProfileScreen(
                        viewModel = viewModel,
                        onOpenTopic = { navController.navigate(Routes.topicDetail(it)) },
                        onStartMistakeReview = {
                            viewModel.startMistakeReviewQuiz()
                            navController.navigate(Routes.QUIZ_PLAYER)
                        }
                    )
                }
            }
        }
    }
}
