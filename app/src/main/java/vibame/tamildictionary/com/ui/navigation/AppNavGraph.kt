package vibame.tamildictionary.com.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import vibame.tamildictionary.com.ui.screens.categories.AathichudiScreen
import vibame.tamildictionary.com.ui.screens.categories.AbbreviationsScreen
import vibame.tamildictionary.com.ui.screens.categories.CategoriesScreen
import vibame.tamildictionary.com.ui.screens.categories.CategoryWordsScreen
import vibame.tamildictionary.com.ui.screens.categories.HomophonesScreen
import vibame.tamildictionary.com.ui.screens.categories.InventionsInventorsScreen
import vibame.tamildictionary.com.ui.screens.categories.ProverbsScreen
import vibame.tamildictionary.com.ui.screens.categories.ScientificNamesScreen
import vibame.tamildictionary.com.ui.screens.categories.TechnicalDictScreen
import vibame.tamildictionary.com.ui.screens.categories.ThirukkuralDetailScreen
import vibame.tamildictionary.com.ui.screens.categories.ThirukkuralScreen
import vibame.tamildictionary.com.ui.screens.categories.WordCategoriesScreen
import vibame.tamildictionary.com.ui.screens.home.FavoritesScreen
import vibame.tamildictionary.com.ui.screens.home.HistoryScreen
import vibame.tamildictionary.com.ui.screens.home.HomeScreen
import vibame.tamildictionary.com.ui.screens.home.SearchScreen
import vibame.tamildictionary.com.ui.screens.home.WordDetailScreen
import vibame.tamildictionary.com.ui.screens.learn.ConversationDetailScreen
import vibame.tamildictionary.com.ui.screens.learn.ConversationsScreen
import vibame.tamildictionary.com.ui.screens.learn.GrammarDetailScreen
import vibame.tamildictionary.com.ui.screens.learn.GrammarScreen
import vibame.tamildictionary.com.ui.screens.learn.GrammarSubTopicDetailScreen
import vibame.tamildictionary.com.ui.screens.learn.LearnScreen
import vibame.tamildictionary.com.ui.screens.learn.PhrasesScreen
import vibame.tamildictionary.com.ui.screens.learn.StoriesScreen
import vibame.tamildictionary.com.ui.screens.learn.StoryDetailScreen
import vibame.tamildictionary.com.ui.screens.learn.VocabularyTestScreen
import vibame.tamildictionary.com.ui.screens.settings.SettingsScreen
import vibame.tamildictionary.com.ui.screens.tools.LetterTemplateDetailScreen
import vibame.tamildictionary.com.ui.screens.tools.LetterTemplatesScreen
import vibame.tamildictionary.com.ui.screens.tools.SmartToolsScreen
import vibame.tamildictionary.com.ui.screens.tools.ToolsScreen
import vibame.tamildictionary.com.ui.screens.tools.VoiceToTextScreen
import vibame.tamildictionary.com.ui.screens.tools.WordSearchGameScreen

private const val ANIM_DURATION = 300

@Composable
fun AppNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = NavRoutes.Home.route,
        modifier = modifier,
        enterTransition = {
            fadeIn(animationSpec = tween(ANIM_DURATION)) + slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Start,
                animationSpec = tween(ANIM_DURATION)
            )
        },
        exitTransition = {
            fadeOut(animationSpec = tween(ANIM_DURATION)) + slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Start,
                animationSpec = tween(ANIM_DURATION)
            )
        },
        popEnterTransition = {
            fadeIn(animationSpec = tween(ANIM_DURATION)) + slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.End,
                animationSpec = tween(ANIM_DURATION)
            )
        },
        popExitTransition = {
            fadeOut(animationSpec = tween(ANIM_DURATION)) + slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.End,
                animationSpec = tween(ANIM_DURATION)
            )
        }
    ) {
        // Bottom nav tabs
        composable(NavRoutes.Home.route) {
            HomeScreen(
                onSearchClick = { navController.navigate(NavRoutes.Search.route) },
                onFavoritesClick = { navController.navigate(NavRoutes.Favorites.route) },
                onHistoryClick = { navController.navigate(NavRoutes.History.route) },
                onWordClick = { wordId -> navController.navigate(NavRoutes.WordDetail.createRoute(wordId)) },
                onFeatureClick = { route -> navController.navigate(route) }
            )
        }

        composable(NavRoutes.Learn.route) {
            LearnScreen(
                onGrammarClick = { navController.navigate(NavRoutes.Grammar.route) },
                onPhrasesClick = { navController.navigate(NavRoutes.Phrases.route) },
                onConversationsClick = { navController.navigate(NavRoutes.Conversations.route) },
                onStoriesClick = { navController.navigate(NavRoutes.Stories.route) },
                onVocabularyTestClick = { navController.navigate(NavRoutes.VocabularyTest.route) }
            )
        }

        composable(NavRoutes.Categories.route) {
            CategoriesScreen(
                onThirukkuralClick = { navController.navigate(NavRoutes.Thirukkural.route) },
                onProverbsClick = { navController.navigate(NavRoutes.Proverbs.route) },
                onAathichudiClick = { navController.navigate(NavRoutes.Aathichudi.route) },
                onAbbreviationsClick = { navController.navigate(NavRoutes.Abbreviations.route) },
                onTechnicalDictClick = { navController.navigate(NavRoutes.TechnicalDict.route) },
                onHomophonesClick = { navController.navigate(NavRoutes.Homophones.route) },
                onScientificNamesClick = { navController.navigate(NavRoutes.ScientificNames.route) },
                onInventionsClick = { navController.navigate(NavRoutes.InventionsInventors.route) },
                onWordCategoriesClick = { navController.navigate(NavRoutes.WordCategories.route) }
            )
        }

        composable(NavRoutes.Tools.route) {
            ToolsScreen(
                onLetterTemplatesClick = { navController.navigate(NavRoutes.LetterTemplates.route) },
                onVoiceToTextClick = { navController.navigate(NavRoutes.VoiceToText.route) },
                onSmartToolsClick = { navController.navigate(NavRoutes.SmartTools.route) },
                onWordSearchGameClick = { navController.navigate(NavRoutes.WordSearchGame.route) }
            )
        }

        composable(NavRoutes.Settings.route) {
            SettingsScreen()
        }

        // Home nested screens
        composable(NavRoutes.Search.route) {
            SearchScreen(
                onBackClick = { navController.popBackStack() },
                onWordClick = { wordId -> navController.navigate(NavRoutes.WordDetail.createRoute(wordId)) }
            )
        }

        composable(
            route = NavRoutes.WordDetail.route,
            arguments = listOf(navArgument("wordId") { type = NavType.StringType })
        ) { backStackEntry ->
            val wordId = backStackEntry.arguments?.getString("wordId") ?: ""
            WordDetailScreen(
                wordId = wordId,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(NavRoutes.Favorites.route) {
            FavoritesScreen(
                onBackClick = { navController.popBackStack() },
                onWordClick = { wordId -> navController.navigate(NavRoutes.WordDetail.createRoute(wordId)) }
            )
        }

        composable(NavRoutes.History.route) {
            HistoryScreen(
                onBackClick = { navController.popBackStack() },
                onWordClick = { wordId -> navController.navigate(NavRoutes.WordDetail.createRoute(wordId)) }
            )
        }

        // Learn nested screens
        composable(NavRoutes.Grammar.route) {
            GrammarScreen(
                onBackClick = { navController.popBackStack() },
                onTopicClick = { topicId -> navController.navigate(NavRoutes.GrammarDetail.createRoute(topicId)) }
            )
        }

        composable(
            route = NavRoutes.GrammarDetail.route,
            arguments = listOf(navArgument("topicId") { type = NavType.StringType })
        ) { backStackEntry ->
            val topicId = backStackEntry.arguments?.getString("topicId") ?: ""
            GrammarDetailScreen(
                topicId = topicId,
                onBackClick = { navController.popBackStack() },
                onSubTopicClick = { subTopicId ->
                    navController.navigate(NavRoutes.GrammarSubTopicDetail.createRoute(topicId, subTopicId))
                }
            )
        }

        composable(
            route = NavRoutes.GrammarSubTopicDetail.route,
            arguments = listOf(
                navArgument("topicId") { type = NavType.StringType },
                navArgument("subTopicId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val topicId = backStackEntry.arguments?.getString("topicId") ?: ""
            val subTopicId = backStackEntry.arguments?.getString("subTopicId") ?: ""
            GrammarSubTopicDetailScreen(
                topicId = topicId,
                subTopicId = subTopicId,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(NavRoutes.Phrases.route) {
            PhrasesScreen(onBackClick = { navController.popBackStack() })
        }

        composable(NavRoutes.Conversations.route) {
            ConversationsScreen(
                onBackClick = { navController.popBackStack() },
                onConversationClick = { id -> navController.navigate(NavRoutes.ConversationDetail.createRoute(id)) }
            )
        }

        composable(
            route = NavRoutes.ConversationDetail.route,
            arguments = listOf(navArgument("conversationId") { type = NavType.StringType })
        ) { backStackEntry ->
            val conversationId = backStackEntry.arguments?.getString("conversationId") ?: ""
            ConversationDetailScreen(
                conversationId = conversationId,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(NavRoutes.Stories.route) {
            StoriesScreen(
                onBackClick = { navController.popBackStack() },
                onStoryClick = { storyId -> navController.navigate(NavRoutes.StoryDetail.createRoute(storyId)) }
            )
        }

        composable(
            route = NavRoutes.StoryDetail.route,
            arguments = listOf(navArgument("storyId") { type = NavType.StringType })
        ) { backStackEntry ->
            val storyId = backStackEntry.arguments?.getString("storyId") ?: ""
            StoryDetailScreen(
                storyId = storyId,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(NavRoutes.VocabularyTest.route) {
            VocabularyTestScreen(onBackClick = { navController.popBackStack() })
        }

        // Categories nested screens
        composable(NavRoutes.Thirukkural.route) {
            ThirukkuralScreen(
                onBackClick = { navController.popBackStack() },
                onKuralClick = { kuralId -> navController.navigate(NavRoutes.ThirukkuralDetail.createRoute(kuralId)) }
            )
        }

        composable(
            route = NavRoutes.ThirukkuralDetail.route,
            arguments = listOf(navArgument("kuralId") { type = NavType.StringType })
        ) { backStackEntry ->
            val kuralId = backStackEntry.arguments?.getString("kuralId") ?: ""
            ThirukkuralDetailScreen(
                kuralId = kuralId,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(NavRoutes.Proverbs.route) {
            ProverbsScreen(onBackClick = { navController.popBackStack() })
        }

        composable(NavRoutes.Aathichudi.route) {
            AathichudiScreen(onBackClick = { navController.popBackStack() })
        }

        composable(NavRoutes.Abbreviations.route) {
            AbbreviationsScreen(onBackClick = { navController.popBackStack() })
        }

        composable(NavRoutes.TechnicalDict.route) {
            TechnicalDictScreen(onBackClick = { navController.popBackStack() })
        }

        composable(NavRoutes.Homophones.route) {
            HomophonesScreen(onBackClick = { navController.popBackStack() })
        }

        composable(NavRoutes.ScientificNames.route) {
            ScientificNamesScreen(onBackClick = { navController.popBackStack() })
        }

        composable(NavRoutes.InventionsInventors.route) {
            InventionsInventorsScreen(onBackClick = { navController.popBackStack() })
        }

        composable(NavRoutes.WordCategories.route) {
            WordCategoriesScreen(
                onBackClick = { navController.popBackStack() },
                onCategoryClick = { categoryId -> navController.navigate(NavRoutes.CategoryWords.createRoute(categoryId)) }
            )
        }

        composable(
            route = NavRoutes.CategoryWords.route,
            arguments = listOf(navArgument("categoryId") { type = NavType.StringType })
        ) { backStackEntry ->
            val categoryId = backStackEntry.arguments?.getString("categoryId") ?: ""
            CategoryWordsScreen(
                categoryId = categoryId,
                onBackClick = { navController.popBackStack() },
                onWordClick = { wordId -> navController.navigate(NavRoutes.WordDetail.createRoute(wordId)) }
            )
        }

        // Tools nested screens
        composable(NavRoutes.LetterTemplates.route) {
            LetterTemplatesScreen(
                onBackClick = { navController.popBackStack() },
                onTemplateClick = { templateId -> navController.navigate(NavRoutes.LetterTemplateDetail.createRoute(templateId)) }
            )
        }

        composable(
            route = NavRoutes.LetterTemplateDetail.route,
            arguments = listOf(navArgument("templateId") { type = NavType.StringType })
        ) { backStackEntry ->
            val templateId = backStackEntry.arguments?.getString("templateId") ?: ""
            LetterTemplateDetailScreen(
                templateId = templateId,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(NavRoutes.VoiceToText.route) {
            VoiceToTextScreen(onBackClick = { navController.popBackStack() })
        }

        composable(NavRoutes.SmartTools.route) {
            SmartToolsScreen(onBackClick = { navController.popBackStack() })
        }

        composable(NavRoutes.WordSearchGame.route) {
            WordSearchGameScreen(onBackClick = { navController.popBackStack() })
        }
    }
}
