package vibame.tamildictionary.com.ui.navigation

sealed class NavRoutes(val route: String) {
    // Bottom navigation tabs
    data object Home : NavRoutes("home")
    data object Learn : NavRoutes("learn")
    data object Categories : NavRoutes("categories")
    data object Tools : NavRoutes("tools")
    data object Settings : NavRoutes("settings")

    // Detail/nested screens
    data object Search : NavRoutes("search")
    data object WordDetail : NavRoutes("word/{wordId}") {
        fun createRoute(wordId: String) = "word/$wordId"
    }
    data object Favorites : NavRoutes("favorites")
    data object History : NavRoutes("history")

    // Learn section screens
    data object Grammar : NavRoutes("grammar")
    data object GrammarDetail : NavRoutes("grammar/{topicId}") {
        fun createRoute(topicId: String) = "grammar/$topicId"
    }
    data object GrammarSubTopicDetail : NavRoutes("grammar/{topicId}/sub/{subTopicId}") {
        fun createRoute(topicId: String, subTopicId: String) = "grammar/$topicId/sub/$subTopicId"
    }
    data object Phrases : NavRoutes("phrases")
    data object Conversations : NavRoutes("conversations")
    data object ConversationDetail : NavRoutes("conversation/{conversationId}") {
        fun createRoute(conversationId: String) = "conversation/$conversationId"
    }
    data object Stories : NavRoutes("stories")
    data object StoryDetail : NavRoutes("story/{storyId}") {
        fun createRoute(storyId: String) = "story/$storyId"
    }
    data object VocabularyTest : NavRoutes("vocabulary-test")

    // Categories section screens
    data object Thirukkural : NavRoutes("thirukkural")
    data object ThirukkuralDetail : NavRoutes("thirukkural/{kuralId}") {
        fun createRoute(kuralId: String) = "thirukkural/$kuralId"
    }
    data object Proverbs : NavRoutes("proverbs")
    data object Aathichudi : NavRoutes("aathichudi")
    data object Abbreviations : NavRoutes("abbreviations")
    data object TechnicalDict : NavRoutes("technical-dictionary")
    data object Homophones : NavRoutes("homophones")
    data object ScientificNames : NavRoutes("scientific-names")
    data object InventionsInventors : NavRoutes("inventions-inventors")
    data object WordCategories : NavRoutes("word-categories")
    data object CategoryWords : NavRoutes("category/{categoryId}") {
        fun createRoute(categoryId: String) = "category/$categoryId"
    }

    // Tools section screens
    data object LetterTemplates : NavRoutes("letter-templates")
    data object LetterTemplateDetail : NavRoutes("letter-template/{templateId}") {
        fun createRoute(templateId: String) = "letter-template/$templateId"
    }
    data object VoiceToText : NavRoutes("voice-to-text")
    data object SmartTools : NavRoutes("smart-tools")
    data object WordSearchGame : NavRoutes("word-search-game")

    // Daily content
    data object WordOfTheDay : NavRoutes("word-of-the-day")
    data object QuoteOfTheDay : NavRoutes("quote-of-the-day")
    data object ArticleOfTheDay : NavRoutes("article-of-the-day")
    data object TodaysBirthday : NavRoutes("todays-birthday")
}

enum class BottomNavItem(
    val route: String,
    val titleRes: String,
    val icon: String
) {
    HOME(NavRoutes.Home.route, "Home", "home"),
    LEARN(NavRoutes.Learn.route, "Learn", "school"),
    CATEGORIES(NavRoutes.Categories.route, "Categories", "category"),
    TOOLS(NavRoutes.Tools.route, "Tools", "build"),
    SETTINGS(NavRoutes.Settings.route, "Settings", "settings")
}
