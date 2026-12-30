package com.biosprint.app.ui.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.biosprint.app.ui.components.tactileClickable
import com.biosprint.app.ui.screens.ai.AiAnswerEvaluatorScreen
import com.biosprint.app.ui.screens.ai.AiHubScreen
import com.biosprint.app.ui.screens.ai.AiNumericalSolverScreen
import com.biosprint.app.ui.screens.ai.AiStudyPlannerScreen
import com.biosprint.app.ui.screens.ai.AiTutorScreen
import com.biosprint.app.ui.screens.booster.ExamBoosterScreen
import com.biosprint.app.ui.screens.chemistry.ChemistryBankScreen
import com.biosprint.app.ui.screens.chemistry.ChemistryChapterScreen
import com.biosprint.app.ui.screens.chemistry.ChemistryDefinitionsScreen
import com.biosprint.app.ui.screens.chemistry.ChemistryDiagramsScreen
import com.biosprint.app.ui.screens.chemistry.ChemistryHomeScreen
import com.biosprint.app.ui.screens.chemistry.ChemistryTopicScreen
import com.biosprint.app.ui.screens.chemistry.ChemistryTricksScreen
import com.biosprint.app.ui.screens.flashcards.FlashcardStudyScreen
import com.biosprint.app.ui.screens.physics.PhysicsBankScreen
import com.biosprint.app.ui.screens.physics.PhysicsChapterScreen
import com.biosprint.app.ui.screens.physics.PhysicsDefinitionsScreen
import com.biosprint.app.ui.screens.physics.PhysicsDiagramsScreen
import com.biosprint.app.ui.screens.physics.PhysicsFormulasScreen
import com.biosprint.app.ui.screens.physics.PhysicsHomeScreen
import com.biosprint.app.ui.screens.physics.PhysicsNumericalsScreen
import com.biosprint.app.ui.screens.physics.PhysicsTopicScreen
import com.biosprint.app.ui.screens.physics.PhysicsTricksScreen
import com.biosprint.app.ui.screens.flashcards.FlashcardsScreen
import com.biosprint.app.ui.screens.home.HomeScreen
import com.biosprint.app.ui.screens.notes.ChapterDetailScreen
import com.biosprint.app.ui.screens.notes.QuickNotesScreen
import com.biosprint.app.ui.screens.notes.TopicDetailScreen
import com.biosprint.app.ui.screens.onboarding.OnboardingScreen
import com.biosprint.app.ui.screens.practice.PracticeScreen
import com.biosprint.app.ui.screens.practice.QuizScreen
import com.biosprint.app.ui.screens.profile.ProfileScreen
import com.biosprint.app.ui.screens.pyq.PyqScreen
import com.biosprint.app.BioSprintApplication
import com.biosprint.app.monetization.ContentAccessManager
import com.biosprint.app.ui.screens.pro.ProLockedGateScreen
import com.biosprint.app.ui.screens.pro.ProSubscriptionScreen
import com.biosprint.app.ui.screens.settings.AboutScreen
import com.biosprint.app.ui.screens.settings.SettingsScreen
import com.biosprint.app.ui.screens.splash.SplashScreen
import com.biosprint.app.ui.screens.tools.DefinitionsScreen
import com.biosprint.app.ui.screens.tools.DiagramsScreen
import com.biosprint.app.ui.screens.tools.FormulaAndQuestionsBankScreen
import com.biosprint.app.ui.screens.tools.HandwrittenNotesScreen
import com.biosprint.app.ui.screens.tools.OmrPracticeScreen
import com.biosprint.app.ui.screens.tools.MemoryTricksScreen
import com.biosprint.app.ui.theme.BioSprintStrings
import com.biosprint.app.ui.theme.BioSprintTokens
import com.biosprint.app.ui.viewmodel.MainViewModel

private data class BottomNavItem(
    val route: String,
    val label: String,
    val inactiveIcon: ImageVector,
    val activeIcon: ImageVector
)

// 5 Balanced Tabs — Home | Notes | Tutor | Cards | Bookmarks (Practice stays in Exam Prep Tools)
private val bottomNavItems = listOf(
    BottomNavItem(Routes.HOME, "Home", Icons.Outlined.Home, Icons.Rounded.Home),
    BottomNavItem(Routes.QUICK_NOTES, "Notes", Icons.Outlined.MenuBook, Icons.Rounded.MenuBook),
    BottomNavItem(Routes.AI_TUTOR, "Tutor", Icons.Outlined.AutoAwesome, Icons.Rounded.AutoAwesome),
    BottomNavItem(Routes.FLASHCARDS, "Cards", Icons.Outlined.Style, Icons.Rounded.Style),
    BottomNavItem(Routes.PROFILE, "Bookmarks", Icons.Outlined.BookmarkBorder, Icons.Rounded.Bookmark)
)

@Composable
fun BioSprintNavHost(viewModel: MainViewModel) {
    val navController = rememberNavController()
    val settings by viewModel.settings.collectAsState()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val t = BioSprintTokens.colors
    val s = BioSprintStrings.current

    val showBottomBar = currentRoute in bottomNavItems.map { it.route }

    fun navigateTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(t.canvas)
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
                    onComplete = { name, board, goal, language, prepLevel, priorities ->
                        viewModel.completeOnboarding(name, board, goal, language, prepLevel, priorities)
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
                        val hi = viewModel.settings.value.language.equals("Hindi", ignoreCase = true)
                        viewModel.startFlashcardDeck(
                            if (hi) "दैनिक 10-कार्ड चुनौती" else "Daily 10-Card Challenge",
                            viewModel.getFlashcardsLocalized(hi).shuffled().take(10)
                        )
                        navController.navigate(Routes.FLASHCARD_STUDY)
                    },
                    onOpenPractice = { navigateTab(Routes.PRACTICE) },
                    onOpenExamBooster = { navController.navigate(Routes.EXAM_BOOSTER) },
                    onOpenProfile = { navigateTab(Routes.PROFILE) },
                    onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                    onOpenPyqBank = { navController.navigate(Routes.PYQ_BANK) },
                    onOpenDefinitions = { navController.navigate(Routes.DEFINITIONS) },
                    onOpenDiagrams = { navController.navigate(Routes.DIAGRAMS) },
                    onOpenMemoryTricks = { navController.navigate(Routes.MEMORY_TRICKS) },
                    onOpenHandwrittenNotes = { navController.navigate(Routes.HANDWRITTEN_NOTES) },
                    onOpenOmrPractice = { navController.navigate(Routes.OMR_PRACTICE) },
                    onOpenFormulaBank = { navController.navigate(Routes.FORMULA_BANK) },
                    onOpenChemistry = { navController.navigate(Routes.CHEMISTRY_HOME) },
                    onOpenPhysics = { navController.navigate(Routes.PHYSICS_HOME) },
                    onStartFullScienceMock = {
                        viewModel.startFullScienceMockTest()
                        navController.navigate(Routes.QUIZ_PLAYER)
                    },
                    onOpenAiSuite = { navController.navigate(Routes.AI_HUB) }
                )
            }

            composable(Routes.QUICK_NOTES) {
                QuickNotesScreen(
                    viewModel = viewModel,
                    onOpenChapter = { navController.navigate(Routes.chapterDetail(it)) },
                    onOpenTopic = { navController.navigate(Routes.topicDetail(it)) },
                    onOpenChemistryChapter = { navController.navigate(Routes.chemistryChapter(it)) },
                    onOpenChemistryTopic = { navController.navigate(Routes.chemistryTopic(it)) },
                    onOpenPhysicsChapter = { navController.navigate(Routes.physicsChapter(it)) },
                    onOpenPhysicsTopic = { navController.navigate(Routes.physicsTopic(it)) },
                    onOpenHandwrittenChapter = { subj, chId ->
                        navController.navigate(Routes.handwrittenNotesChapter(subj, chId))
                    },
                    onOpenPro = { navController.navigate(Routes.PRO) }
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
                    onOpenExamBooster = { navController.navigate(Routes.EXAM_BOOSTER) },
                    onStartFullScienceMock = {
                        viewModel.startFullScienceMockTest()
                        navController.navigate(Routes.QUIZ_PLAYER)
                    },
                    onOpenChemBank = { navController.navigate(Routes.CHEMISTRY_BANK) },
                    onOpenPhysBank = { navController.navigate(Routes.PHYSICS_BANK) },
                    onOpenBioPyq = { navController.navigate(Routes.PYQ_BANK) },
                    onOpenQuizPlayer = { navController.navigate(Routes.QUIZ_PLAYER) },
                    onOpenPro = { navController.navigate(Routes.PRO) }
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
                    },
                    onOpenSettings = { navController.navigate(Routes.SETTINGS) }
                )
            }

            composable(Routes.SETTINGS) {
                SettingsScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                    onOpenAbout = { navController.navigate(Routes.ABOUT) },
                    onOpenPro = { navController.navigate(Routes.PRO) }
                )
            }

            composable(Routes.PRO) {
                val app = androidx.compose.ui.platform.LocalContext.current.applicationContext as BioSprintApplication
                ProSubscriptionScreen(
                    billingManager = app.billingManager,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.ABOUT) {
                AboutScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.PYQ_BANK) {
                val app = androidx.compose.ui.platform.LocalContext.current.applicationContext as BioSprintApplication
                val isPro = app.billingManager.entitlement.collectAsState().value.isPro
                if (ContentAccessManager.canAccessPracticeQuestions(isPro)) {
                    PyqScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() }
                    )
                } else {
                    ProLockedGateScreen(
                        title = "Practice Questions Bank",
                        subtitle = "Unlock the complete Practice Questions & PYQ bank for Biology, Chemistry and Physics with SciSprint Pro.",
                        benefitLine = "All Handwritten Notes · All Mock Tests & OMR · Ad-Free",
                        onBack = { navController.popBackStack() },
                        onUnlock = { navController.navigate(Routes.PRO) }
                    )
                }
            }

            composable(Routes.DEFINITIONS) {
                DefinitionsScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.DIAGRAMS) {
                DiagramsScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.MEMORY_TRICKS) {
                val app = androidx.compose.ui.platform.LocalContext.current.applicationContext as BioSprintApplication
                val isPro = app.billingManager.entitlement.collectAsState().value.isPro
                if (ContentAccessManager.canAccessMemoryTricks(isPro)) {
                    MemoryTricksScreen(
                        onBack = { navController.popBackStack() }
                    )
                } else {
                    ProLockedGateScreen(
                        title = "Memory Tricks",
                        subtitle = "Unlock every Biology, Chemistry & Physics mnemonic and exam memory trick with SciSprint Pro.",
                        benefitLine = "All Memory Tricks · Practice Questions · Ad-Free",
                        onBack = { navController.popBackStack() },
                        onUnlock = { navController.navigate(Routes.PRO) }
                    )
                }
            }

            composable(Routes.HANDWRITTEN_NOTES) {
                HandwrittenNotesScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                    onOpenPro = { navController.navigate(Routes.PRO) }
                )
            }

            composable(
                route = Routes.HANDWRITTEN_NOTES_CHAPTER,
                arguments = listOf(
                    navArgument("subject") { type = NavType.StringType },
                    navArgument("chapterId") { type = NavType.StringType }
                )
            ) { entry ->
                val subj = entry.arguments?.getString("subject") ?: "BIOLOGY"
                val chId = entry.arguments?.getString("chapterId") ?: return@composable
                HandwrittenNotesScreen(
                    viewModel = viewModel,
                    initialSubject = subj,
                    initialChapterId = chId,
                    onBack = { navController.popBackStack() },
                    onOpenPro = { navController.navigate(Routes.PRO) }
                )
            }

            composable(Routes.OMR_PRACTICE) {
                OmrPracticeScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                    onOpenPro = { navController.navigate(Routes.PRO) }
                )
            }

            composable(Routes.FORMULA_BANK) {
                FormulaAndQuestionsBankScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            // --- Chemistry Routes ---
            composable(Routes.CHEMISTRY_HOME) {
                ChemistryHomeScreen(
                    viewModel = viewModel,
                    onSwitchToBiology = { navController.popBackStack(Routes.HOME, inclusive = false) },
                    onSwitchToPhysics = {
                        navController.navigate(Routes.PHYSICS_HOME) {
                            popUpTo(Routes.HOME) { inclusive = false }
                        }
                    },
                    onOpenChapter = { navController.navigate(Routes.chemistryChapter(it)) },
                    onOpenTopic = { navController.navigate(Routes.chemistryTopic(it)) },
                    onOpenHandwrittenChapter = { navController.navigate(Routes.handwrittenNotesChapter("CHEMISTRY", it)) },
                    onOpenPro = { navController.navigate(Routes.PRO) },
                    onOpenBank = { navController.navigate(Routes.CHEMISTRY_BANK) },
                    onOpenDefinitions = { navController.navigate(Routes.CHEMISTRY_DEFINITIONS) },
                    onOpenTricks = { navController.navigate(Routes.CHEMISTRY_TRICKS) },
                    onOpenDiagrams = { navController.navigate(Routes.CHEMISTRY_DIAGRAMS) },
                    onOpenFlashcards = {
                        val hi = viewModel.settings.value.language.equals("Hindi", ignoreCase = true)
                        viewModel.startFlashcardDeck(
                            if (hi) "रसायन विज्ञान फ़्लैशकार्ड्स" else "Chemistry Flashcards",
                            viewModel.chemistryRepository.getFlashcards(hi)
                        )
                        navController.navigate(Routes.FLASHCARD_STUDY)
                    },
                    onStartMockTest = {
                        viewModel.startChemistryFullMockTest()
                        navController.navigate(Routes.QUIZ_PLAYER)
                    },
                    onOpenSettings = { navController.navigate(Routes.SETTINGS) }
                )
            }

            composable(
                route = Routes.CHEMISTRY_CHAPTER,
                arguments = listOf(navArgument("chapterId") { type = NavType.StringType })
            ) { entry ->
                val chId = entry.arguments?.getString("chapterId") ?: return@composable
                ChemistryChapterScreen(
                    chapterId = chId,
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                    onOpenTopic = { navController.navigate(Routes.chemistryTopic(it)) },
                    onStartQuiz = { id ->
                        viewModel.startChemistryChapterQuiz(id)
                        navController.navigate(Routes.QUIZ_PLAYER)
                    },
                    onStartFlashcards = { id ->
                        val hi = viewModel.settings.value.language.equals("Hindi", ignoreCase = true)
                        val ch = viewModel.chemistryRepository.getChapter(id)
                        val title = if (hi && ch?.hindiTitle?.isNotBlank() == true) ch.hindiTitle else (ch?.title ?: "Chemistry Cards")
                        viewModel.startFlashcardDeck(
                            title,
                            viewModel.chemistryRepository.getFlashcardsForChapter(id, hi)
                        )
                        navController.navigate(Routes.FLASHCARD_STUDY)
                    }
                )
            }

            composable(
                route = Routes.CHEMISTRY_TOPIC,
                arguments = listOf(navArgument("topicId") { type = NavType.StringType })
            ) { entry ->
                val tId = entry.arguments?.getString("topicId") ?: return@composable
                ChemistryTopicScreen(
                    topicId = tId,
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.CHEMISTRY_BANK) {
                val app = androidx.compose.ui.platform.LocalContext.current.applicationContext as BioSprintApplication
                val isPro = app.billingManager.entitlement.collectAsState().value.isPro
                if (ContentAccessManager.canAccessPracticeQuestions(isPro)) {
                    ChemistryBankScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
                } else {
                    ProLockedGateScreen(
                        title = "Chemistry Practice Questions",
                        subtitle = "Unlock all 500+ Chemistry practice questions with SciSprint Pro.",
                        benefitLine = "All Practice Questions · Handwritten Notes · Ad-Free",
                        onBack = { navController.popBackStack() },
                        onUnlock = { navController.navigate(Routes.PRO) }
                    )
                }
            }

            composable(Routes.CHEMISTRY_DEFINITIONS) {
                ChemistryDefinitionsScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
            }

            composable(Routes.CHEMISTRY_TRICKS) {
                val app = androidx.compose.ui.platform.LocalContext.current.applicationContext as BioSprintApplication
                val isPro = app.billingManager.entitlement.collectAsState().value.isPro
                if (ContentAccessManager.canAccessMemoryTricks(isPro)) {
                    ChemistryTricksScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
                } else {
                    ProLockedGateScreen(
                        title = "Chemistry Memory Tricks",
                        subtitle = "Unlock all Chemistry mnemonics and revision tricks with SciSprint Pro.",
                        benefitLine = "All Memory Tricks · Practice Questions · Ad-Free",
                        onBack = { navController.popBackStack() },
                        onUnlock = { navController.navigate(Routes.PRO) }
                    )
                }
            }

            composable(Routes.CHEMISTRY_DIAGRAMS) {
                ChemistryDiagramsScreen(onBack = { navController.popBackStack() })
            }

            // --- Physics Routes ---
            composable(Routes.PHYSICS_HOME) {
                PhysicsHomeScreen(
                    viewModel = viewModel,
                    onSwitchToBiology = { navController.popBackStack(Routes.HOME, inclusive = false) },
                    onSwitchToChemistry = {
                        navController.navigate(Routes.CHEMISTRY_HOME) {
                            popUpTo(Routes.HOME) { inclusive = false }
                        }
                    },
                    onOpenChapter = { navController.navigate(Routes.physicsChapter(it)) },
                    onOpenTopic = { navController.navigate(Routes.physicsTopic(it)) },
                    onOpenHandwrittenChapter = { navController.navigate(Routes.handwrittenNotesChapter("PHYSICS", it)) },
                    onOpenPro = { navController.navigate(Routes.PRO) },
                    onOpenBank = { navController.navigate(Routes.PHYSICS_BANK) },
                    onOpenFormulas = { navController.navigate(Routes.PHYSICS_FORMULAS) },
                    onOpenNumericals = { navController.navigate(Routes.PHYSICS_NUMERICALS) },
                    onOpenDefinitions = { navController.navigate(Routes.PHYSICS_DEFINITIONS) },
                    onOpenTricks = { navController.navigate(Routes.PHYSICS_TRICKS) },
                    onOpenDiagrams = { navController.navigate(Routes.PHYSICS_DIAGRAMS) },
                    onOpenFlashcards = {
                        val hi = viewModel.settings.value.language.equals("Hindi", ignoreCase = true)
                        viewModel.startFlashcardDeck(
                            if (hi) "भौतिक विज्ञान फ़्लैशकार्ड्स" else "Physics Flashcards",
                            viewModel.physicsRepository.getFlashcards(hi)
                        )
                        navController.navigate(Routes.FLASHCARD_STUDY)
                    },
                    onStartMockTest = {
                        viewModel.startPhysicsFullMockTest()
                        navController.navigate(Routes.QUIZ_PLAYER)
                    },
                    onOpenSettings = { navController.navigate(Routes.SETTINGS) }
                )
            }

            composable(
                route = Routes.PHYSICS_CHAPTER,
                arguments = listOf(navArgument("chapterId") { type = NavType.StringType })
            ) { entry ->
                val chId = entry.arguments?.getString("chapterId") ?: return@composable
                PhysicsChapterScreen(
                    chapterId = chId,
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                    onOpenTopic = { navController.navigate(Routes.physicsTopic(it)) },
                    onStartQuiz = { id ->
                        viewModel.startPhysicsChapterQuiz(id)
                        navController.navigate(Routes.QUIZ_PLAYER)
                    },
                    onStartFlashcards = { id ->
                        val hi = viewModel.settings.value.language.equals("Hindi", ignoreCase = true)
                        val ch = viewModel.physicsRepository.getChapter(id)
                        val title = if (hi && ch?.hindiTitle?.isNotBlank() == true) ch.hindiTitle else (ch?.title ?: "Physics Cards")
                        viewModel.startFlashcardDeck(title, viewModel.physicsRepository.getFlashcardsForChapter(id, hi))
                        navController.navigate(Routes.FLASHCARD_STUDY)
                    }
                )
            }

            composable(
                route = Routes.PHYSICS_TOPIC,
                arguments = listOf(navArgument("topicId") { type = NavType.StringType })
            ) { entry ->
                val tId = entry.arguments?.getString("topicId") ?: return@composable
                PhysicsTopicScreen(topicId = tId, viewModel = viewModel, onBack = { navController.popBackStack() })
            }

            composable(Routes.PHYSICS_BANK) {
                val app = androidx.compose.ui.platform.LocalContext.current.applicationContext as BioSprintApplication
                val isPro = app.billingManager.entitlement.collectAsState().value.isPro
                if (ContentAccessManager.canAccessPracticeQuestions(isPro)) {
                    PhysicsBankScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
                } else {
                    ProLockedGateScreen(
                        title = "Physics Practice Questions",
                        subtitle = "Unlock all 500+ Physics practice questions with SciSprint Pro.",
                        benefitLine = "All Practice Questions · Handwritten Notes · Ad-Free",
                        onBack = { navController.popBackStack() },
                        onUnlock = { navController.navigate(Routes.PRO) }
                    )
                }
            }

            composable(Routes.PHYSICS_FORMULAS) {
                PhysicsFormulasScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
            }

            composable(Routes.PHYSICS_NUMERICALS) {
                PhysicsNumericalsScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
            }

            composable(Routes.PHYSICS_DEFINITIONS) {
                PhysicsDefinitionsScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
            }

            composable(Routes.PHYSICS_TRICKS) {
                val app = androidx.compose.ui.platform.LocalContext.current.applicationContext as BioSprintApplication
                val isPro = app.billingManager.entitlement.collectAsState().value.isPro
                if (ContentAccessManager.canAccessMemoryTricks(isPro)) {
                    PhysicsTricksScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
                } else {
                    ProLockedGateScreen(
                        title = "Physics Memory Tricks",
                        subtitle = "Unlock all Physics mnemonics and revision tricks with SciSprint Pro.",
                        benefitLine = "All Memory Tricks · Practice Questions · Ad-Free",
                        onBack = { navController.popBackStack() },
                        onUnlock = { navController.navigate(Routes.PRO) }
                    )
                }
            }

            composable(Routes.PHYSICS_DIAGRAMS) {
                PhysicsDiagramsScreen(onBack = { navController.popBackStack() })
            }

            // --- AI Science Suite Routes ---
            composable(Routes.AI_HUB) {
                AiHubScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                    onOpenTutor = { navController.navigate(Routes.AI_TUTOR) },
                    onOpenSolver = { navController.navigate(Routes.AI_SOLVER) },
                    onOpenPlanner = { navController.navigate(Routes.AI_PLANNER) },
                    onOpenEvaluator = { navController.navigate(Routes.AI_EVALUATOR) },
                    onGenerateAiQuiz = {
                        viewModel.startFullScienceMockTest()
                        navController.navigate(Routes.QUIZ_PLAYER)
                    }
                )
            }
            composable(Routes.AI_TUTOR) {
                AiTutorScreen(
                    viewModel = viewModel,
                    onBack = { navigateTab(Routes.HOME) }
                )
            }
            composable(Routes.AI_SOLVER) { AiNumericalSolverScreen(onBack = { navController.popBackStack() }) }
            composable(Routes.AI_PLANNER) { AiStudyPlannerScreen(viewModel = viewModel, onBack = { navController.popBackStack() }) }
            composable(Routes.AI_EVALUATOR) { AiAnswerEvaluatorScreen(onBack = { navController.popBackStack() }) }
        }

        // Floating Obsidian Liquid Glass 5-Tab Pill Navigation Bar
        if (showBottomBar) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .clip(androidx.compose.foundation.shape.RoundedCornerShape(999.dp))
                        .background(t.navBar)
                        .border(
                            androidx.compose.foundation.BorderStroke(
                                1.dp,
                                androidx.compose.ui.graphics.Brush.verticalGradient(
                                    listOf(
                                        androidx.compose.ui.graphics.Color.White.copy(alpha = 0.28f),
                                        androidx.compose.ui.graphics.Color.White.copy(alpha = 0.08f)
                                    )
                                )
                            ),
                            androidx.compose.foundation.shape.RoundedCornerShape(999.dp)
                        )
                        .padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    bottomNavItems.forEach { item ->
                        val selected = currentRoute == item.route
                        val isCenterTutor = item.route == Routes.AI_TUTOR
                        val iconTint by animateColorAsState(
                            targetValue = when {
                                selected -> androidx.compose.ui.graphics.Color(0xFF1D2027)
                                isCenterTutor -> androidx.compose.ui.graphics.Color(0xFF8F98F5)
                                else -> androidx.compose.ui.graphics.Color(0xFFA2A8B8)
                            },
                            animationSpec = tween(180),
                            label = "nav_tint"
                        )
                        val localizedLabel = when (item.route) {
                            Routes.HOME -> s.navHome
                            Routes.QUICK_NOTES -> s.navNotes
                            Routes.AI_TUTOR -> "Tutor"
                            Routes.FLASHCARDS -> s.navCards
                            Routes.PROFILE -> if (settings.language.contains("हिंदी") || settings.language.equals("Hindi", true)) "बुकमार्क" else "Bookmarks"
                            else -> item.label
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(androidx.compose.foundation.shape.RoundedCornerShape(999.dp))
                                .background(
                                    if (selected) androidx.compose.ui.graphics.Color(0xFF34D37B)
                                    else androidx.compose.ui.graphics.Color.Transparent
                                )
                                .tactileClickable { navigateTab(item.route) },
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = if (selected) item.activeIcon else item.inactiveIcon,
                                    contentDescription = localizedLabel,
                                    tint = iconTint,
                                    modifier = Modifier.size(if (isCenterTutor) 22.dp else 20.dp)
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = localizedLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 10.sp,
                                        letterSpacing = 0.sp
                                    ),
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = iconTint,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
