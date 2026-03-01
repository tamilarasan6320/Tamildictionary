package vibame.tamildictionary.com.ui.screens.learn

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import vibame.tamildictionary.com.data.repository.ContentRepository
import vibame.tamildictionary.com.data.repository.FakeContentRepository
import vibame.tamildictionary.com.domain.model.GrammarTopic
import vibame.tamildictionary.com.ui.components.*

class GrammarViewModel(
    private val repository: ContentRepository = FakeContentRepository()
) : ViewModel() {
    private val _topics = MutableStateFlow<List<GrammarTopic>>(emptyList())
    val topics: StateFlow<List<GrammarTopic>> = _topics.asStateFlow()
    
    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    init {
        repository.getGrammarTopics()
            .onEach { 
                _topics.value = it
                _isLoading.value = false
            }
            .launchIn(viewModelScope)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GrammarScreen(
    onBackClick: () -> Unit,
    onTopicClick: (String) -> Unit,
    viewModel: GrammarViewModel = viewModel()
) {
    val topics by viewModel.topics.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    var section by rememberSaveable { mutableStateOf(GrammarSection.HOME) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            AppTopBar(
                title = if (section == GrammarSection.HOME) "English Grammar" else "Lessons",
                onBackClick = {
                    if (section == GrammarSection.LESSONS) {
                        section = GrammarSection.HOME
                    } else {
                        onBackClick()
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (isLoading) {
                LoadingIndicator()
            } else {
                when (section) {
                    GrammarSection.HOME -> {
                        GrammarHomeGrid(
                            onLessonsClick = { section = GrammarSection.LESSONS },
                            onComingSoonClick = { title ->
                                scope.launch {
                                    snackbarHostState.showSnackbar("$title coming soon")
                                }
                            }
                        )
                    }
                    GrammarSection.LESSONS -> {
                        LessonsList(
                            topics = topics,
                            onTopicClick = onTopicClick
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GrammarHomeGrid(
    onLessonsClick: () -> Unit,
    onComingSoonClick: (String) -> Unit
) {
    val menuItems = listOf(
        GrammarMenuItem("LESSONS", Icons.Outlined.MenuBook, GrammarMenuAction.LESSONS),
        GrammarMenuItem("PRACTICE", Icons.Outlined.ChatBubbleOutline, GrammarMenuAction.COMING_SOON),
        GrammarMenuItem("TEST LEVELS", Icons.Outlined.Quiz, GrammarMenuAction.COMING_SOON),
        GrammarMenuItem("STUDY PLAN", Icons.Outlined.HistoryEdu, GrammarMenuAction.COMING_SOON),
        GrammarMenuItem("Tips And Tricks", Icons.Outlined.LightbulbCircle, GrammarMenuAction.COMING_SOON),
        GrammarMenuItem("Reading / Writing", Icons.Outlined.AutoStories, GrammarMenuAction.COMING_SOON),
        GrammarMenuItem("Learn More", Icons.Outlined.Forum, GrammarMenuAction.COMING_SOON)
    )

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        gridItems(menuItems) { item ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .clickable {
                        when (item.action) {
                            GrammarMenuAction.LESSONS -> onLessonsClick()
                            GrammarMenuAction.COMING_SOON -> onComingSoonClick(item.title)
                        }
                    },
                shape = RoundedCornerShape(6.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun LessonsList(
    topics: List<GrammarTopic>,
    onTopicClick: (String) -> Unit
) {
    val badgeColors = listOf(
        Color(0xFF43C0C7),
        Color(0xFF53C6E5),
        Color(0xFFD4DD53),
        Color(0xFF55CFE3),
        Color(0xFF56C0BE),
        Color(0xFF8794DC),
        Color(0xFF57C8E2),
        Color(0xFFC67ADF),
        Color(0xFFD89CB9),
        Color(0xFF64B7FF)
    )

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        itemsIndexed(topics) { index, topic ->
            LessonListItem(
                lessonNo = index + 1,
                title = topic.title,
                badgeColor = badgeColors[index % badgeColors.size],
                onClick = { onTopicClick(topic.id) }
            )
        }
    }
}

@Composable
private fun LessonListItem(
    lessonNo: Int,
    title: String,
    badgeColor: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                modifier = Modifier.size(44.dp),
                shape = RoundedCornerShape(8.dp),
                color = badgeColor
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = lessonNo.toString(),
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

private enum class GrammarSection {
    HOME, LESSONS
}

private data class GrammarMenuItem(
    val title: String,
    val icon: ImageVector,
    val action: GrammarMenuAction
)

private enum class GrammarMenuAction {
    LESSONS, COMING_SOON
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GrammarDetailScreen(
    topicId: String,
    onBackClick: () -> Unit,
    onSubTopicClick: (String) -> Unit = {}
) {
    val repository = remember { FakeContentRepository() }
    var topic by remember { mutableStateOf<GrammarTopic?>(null) }
    var selectedTenseSection by rememberSaveable(topicId) { mutableStateOf(TenseSection.MENU) }
    
    LaunchedEffect(topicId) {
        repository.getGrammarTopic(topicId).collect { topic = it }
    }
    
    Scaffold(
        topBar = {
            val isTenseTopic = topic?.id == TENSES_TOPIC_ID
            AppTopBar(
                title = if (isTenseTopic) "Lessons" else topic?.title ?: "Grammar",
                onBackClick = {
                    if (isTenseTopic && selectedTenseSection != TenseSection.MENU) {
                        selectedTenseSection = TenseSection.MENU
                    } else {
                        onBackClick()
                    }
                }
            )
        }
    ) { paddingValues ->
        topic?.let { t ->
            if (t.id == TENSES_TOPIC_ID) {
                TensesLessonContent(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    selectedSection = selectedTenseSection,
                    onSectionSelect = { selectedTenseSection = it }
                )
            } else {
                val tabs = remember(t.id, t.description, t.content, t.examples) {
                    when (t.id) {
                        PARTS_OF_SPEECH_TOPIC_ID -> partsOfSpeechSubTopics()
                        PHRASES_TOPIC_ID -> phraseSubTopics()
                        CLAUSES_TOPIC_ID -> clausesSubTopics()
                        SINGULAR_PLURAL_TOPIC_ID -> singularPluralSubTopics()
                        else -> genericTopicTabs(t)
                    }
                }

                TabbedLessonContent(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    tabs = tabs,
                    showPhraseClassification = t.id == PHRASES_TOPIC_ID
                )
            }
        }
    }
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun TabbedLessonContent(
    modifier: Modifier = Modifier,
    tabs: List<GrammarSubTopic>,
    showPhraseClassification: Boolean = false
) {
    if (tabs.isEmpty()) {
        EmptyState(
            icon = Icons.Outlined.MenuBook,
            title = "No lesson content",
            subtitle = "Please try again later.",
            modifier = modifier
        )
        return
    }

    val pagerState = rememberPagerState(
        initialPage = 0,
        pageCount = { tabs.size }
    )
    val scope = rememberCoroutineScope()
    val safeIndex = pagerState.currentPage.coerceIn(0, tabs.lastIndex)

    Column(modifier = modifier) {
        ScrollableTabRow(
            selectedTabIndex = safeIndex,
            edgePadding = 8.dp,
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
        ) {
            tabs.forEachIndexed { index, tab ->
                Tab(
                    selected = safeIndex == index,
                    onClick = {
                        scope.launch { pagerState.animateScrollToPage(index) }
                    },
                    text = {
                        Text(
                            text = tab.title.uppercase(),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (safeIndex == index) FontWeight.Bold else FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                )
            }
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            PhraseTabPageContent(
                tab = tabs[page],
                showPhraseClassification = showPhraseClassification
            )
        }
    }
}

@Composable
private fun TensesLessonContent(
    modifier: Modifier = Modifier,
    selectedSection: TenseSection,
    onSectionSelect: (TenseSection) -> Unit
) {
    when (selectedSection) {
        TenseSection.MENU -> {
            val badgeColors = listOf(
                Color(0xFF43C0C7),
                Color(0xFFFC9F72),
                Color(0xFFED6E75)
            )

            LazyColumn(
                modifier = modifier,
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    LessonListItem(
                        lessonNo = 1,
                        title = "Present Tenses",
                        badgeColor = badgeColors[0],
                        onClick = { onSectionSelect(TenseSection.PRESENT) }
                    )
                }
                item {
                    LessonListItem(
                        lessonNo = 2,
                        title = "Past Tenses",
                        badgeColor = badgeColors[1],
                        onClick = { onSectionSelect(TenseSection.PAST) }
                    )
                }
                item {
                    LessonListItem(
                        lessonNo = 3,
                        title = "Future Tenses",
                        badgeColor = badgeColors[2],
                        onClick = { onSectionSelect(TenseSection.FUTURE) }
                    )
                }
            }
        }
        TenseSection.PRESENT -> {
            TabbedLessonContent(
                modifier = modifier,
                tabs = presentTenseSubTopics()
            )
        }
        TenseSection.PAST -> {
            TabbedLessonContent(
                modifier = modifier,
                tabs = pastTenseSubTopics()
            )
        }
        TenseSection.FUTURE -> {
            TabbedLessonContent(
                modifier = modifier,
                tabs = futureTenseSubTopics()
            )
        }
    }
}

@Composable
private fun PhraseTabPageContent(
    tab: GrammarSubTopic,
    showPhraseClassification: Boolean
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (tab.content.isNotBlank()) {
            item {
                Text(
                    text = tab.content,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }

        if (tab.tableSections.isNotEmpty()) {
            items(tab.tableSections) { section ->
                LessonTableSectionCard(section = section)
            }
        }

        if (tab.examples.isNotEmpty()) {
            item {
                Text(
                    text = "Eg.:-",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            itemsIndexed(tab.examples) { index, example ->
                Text(
                    text = "${index + 1}. $example",
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }

        if (showPhraseClassification && tab.id == "introduction") {
            item {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "The phrases can be classified as",
                    style = MaterialTheme.typography.bodyLarge
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "1. Noun Phrase\n2. Adjective Phrase\n3. Adverb Phrase",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun LessonTableSectionCard(section: LessonTableSection) {
    val borderColor = Color(0xFFAF4FA9)
    val headerColor = Color(0xFFE34DA5)

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (!section.heading.isNullOrBlank()) {
            Text(
                text = section.heading,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(width = 1.dp, color = borderColor)
        ) {
            TableGridRow(
                cells = section.columns,
                columnWeights = section.columnWeights,
                borderColor = borderColor,
                textColor = headerColor,
                isHeader = true
            )

            section.rows.forEach { row ->
                TableGridRow(
                    cells = row,
                    columnWeights = section.columnWeights,
                    borderColor = borderColor,
                    textColor = MaterialTheme.colorScheme.onSurface,
                    isHeader = false
                )
            }
        }
    }
}

@Composable
private fun TableGridRow(
    cells: List<String>,
    columnWeights: List<Float>,
    borderColor: Color,
    textColor: Color,
    isHeader: Boolean
) {
    val safeWeights = if (columnWeights.size == cells.size) {
        columnWeights
    } else {
        List(cells.size) { 1f }
    }

    Row(modifier = Modifier.fillMaxWidth()) {
        cells.forEachIndexed { index, cell ->
            val weight = safeWeights.getOrElse(index) { 1f }
            Box(
                modifier = Modifier
                    .weight(weight)
                    .border(width = 0.8.dp, color = borderColor)
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                Text(
                    text = cell,
                    style = if (isHeader) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyLarge,
                    fontWeight = if (isHeader) FontWeight.Bold else FontWeight.SemiBold,
                    color = textColor,
                    textAlign = if (isHeader) TextAlign.Center else TextAlign.Start
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GrammarSubTopicDetailScreen(
    topicId: String,
    subTopicId: String,
    onBackClick: () -> Unit
) {
    val repository = remember { FakeContentRepository() }
    var topic by remember { mutableStateOf<GrammarTopic?>(null) }
    val subTopic = remember(subTopicId) {
        partsOfSpeechSubTopics().firstOrNull { it.id == subTopicId }
    }

    LaunchedEffect(topicId) {
        repository.getGrammarTopic(topicId).collect { topic = it }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = subTopic?.title ?: "Lesson",
                onBackClick = onBackClick
            )
        }
    ) { paddingValues ->
        if (subTopic == null) {
            EmptyState(
                icon = Icons.Outlined.MenuBook,
                title = "Lesson not found",
                subtitle = "Please go back and try again.",
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            )
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = topic?.title ?: "Parts of Speech",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = subTopic.title,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        if (subTopic.titleTamil.isNotBlank()) {
                            Text(
                                text = subTopic.titleTamil,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Overview",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = subTopic.description,
                    style = MaterialTheme.typography.bodyLarge
                )
            }

            item {
                Text(
                    text = "Explanation",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = subTopic.content,
                    style = MaterialTheme.typography.bodyLarge
                )
            }

            if (subTopic.examples.isNotEmpty()) {
                item {
                    Text(
                        text = "Examples",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                items(subTopic.examples) { example ->
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        )
                    ) {
                        Text(
                            text = example,
                            modifier = Modifier.padding(16.dp),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }
    }
}

private const val PARTS_OF_SPEECH_TOPIC_ID = "1"
private const val PHRASES_TOPIC_ID = "2"
private const val CLAUSES_TOPIC_ID = "3"
private const val SINGULAR_PLURAL_TOPIC_ID = "4"
private const val TENSES_TOPIC_ID = "5"

private enum class TenseSection {
    MENU,
    PRESENT,
    PAST,
    FUTURE
}

private data class GrammarSubTopic(
    val id: String,
    val title: String,
    val titleTamil: String,
    val description: String,
    val content: String,
    val examples: List<String>,
    val tableSections: List<LessonTableSection> = emptyList()
)

private data class LessonTableSection(
    val heading: String? = null,
    val columns: List<String>,
    val rows: List<List<String>>,
    val columnWeights: List<Float> = List(columns.size) { 1f }
)

private fun partsOfSpeechSubTopics(): List<GrammarSubTopic> {
    return listOf(
        GrammarSubTopic(
            id = "introduction",
            title = "Introduction",
            titleTamil = "அறிமுகம்",
            description = "Why parts of speech are needed in English grammar.",
            content = "Language is made of words, and every word does a specific job in a sentence. " +
                "Parts of speech is the system that classifies words based on that job. " +
                "When you identify parts of speech correctly, you can build clearer sentences and avoid grammar mistakes.",
            examples = listOf(
                "The boy runs fast. (boy = noun, runs = verb, fast = adverb)",
                "This is a beautiful flower. (beautiful = adjective, flower = noun)"
            )
        ),
        GrammarSubTopic(
            id = "noun",
            title = "Noun",
            titleTamil = "பெயர்ச்சொல்",
            description = "Names a person, place, thing, animal, or idea.",
            content = "A noun is the naming word in a sentence. " +
                "Nouns can be proper, common, collective, abstract, or material. " +
                "A noun can function as subject, object, or complement.",
            examples = listOf(
                "Proper noun: Chennai is a coastal city.",
                "Common noun: The boy bought a book.",
                "Collective noun: The team won the match.",
                "Abstract noun: Honesty is important."
            )
        ),
        GrammarSubTopic(
            id = "pronoun",
            title = "Pronoun",
            titleTamil = "சுட்டுப்பெயர்",
            description = "Replaces a noun to avoid repetition.",
            content = "A pronoun is used in place of a noun. " +
                "Personal pronouns include I, you, he, she, it, we, they. " +
                "Pronouns improve sentence flow and reduce repeated nouns.",
            examples = listOf(
                "Ravi is absent. He is sick today.",
                "The books are new. They are on the table."
            )
        ),
        GrammarSubTopic(
            id = "adjective",
            title = "Adjective",
            titleTamil = "பெயரெச்சம்",
            description = "Describes or limits a noun/pronoun.",
            content = "An adjective gives more information about a noun or pronoun. " +
                "It can describe quality, quantity, number, possession, or identity.",
            examples = listOf(
                "She bought a red dress.",
                "He has three pencils.",
                "This book is interesting."
            )
        ),
        GrammarSubTopic(
            id = "verb",
            title = "Verb",
            titleTamil = "வினைச்சொல்",
            description = "Shows action, state, or occurrence.",
            content = "A verb is the heart of a sentence. " +
                "It expresses action (run, write), state (is, seem), or possession (have). " +
                "Main verbs and helping verbs work together in many tenses.",
            examples = listOf(
                "Action verb: The child laughed loudly.",
                "State verb: She is happy.",
                "Helping verb: They are playing football."
            )
        ),
        GrammarSubTopic(
            id = "adverb",
            title = "Adverb",
            titleTamil = "வினையெச்சம்",
            description = "Modifies a verb, adjective, or another adverb.",
            content = "Adverbs usually answer how, when, where, how often, or to what extent. " +
                "Many adverbs end in -ly, but not all.",
            examples = listOf(
                "He runs quickly. (how)",
                "She arrived yesterday. (when)",
                "They waited outside. (where)",
                "It is very useful. (degree)"
            )
        ),
        GrammarSubTopic(
            id = "preposition",
            title = "Preposition",
            titleTamil = "முன்னிடைச்சொல்",
            description = "Shows relation of noun/pronoun with other words.",
            content = "Prepositions connect words to show place, time, direction, cause, or manner. " +
                "Correct preposition usage depends on context and fixed usage patterns.",
            examples = listOf(
                "The keys are on the table.",
                "We meet at 6 PM.",
                "She walked into the room."
            )
        ),
        GrammarSubTopic(
            id = "conjunction",
            title = "Conjunction",
            titleTamil = "இணைப்புச்சொல்",
            description = "Joins words, phrases, or clauses.",
            content = "Conjunctions are linking words. " +
                "Coordinating conjunctions include and, but, or, so. " +
                "Subordinating conjunctions include because, although, if, when.",
            examples = listOf(
                "I wanted to go, but it started raining.",
                "She studied hard because exams were near."
            )
        ),
        GrammarSubTopic(
            id = "interjection",
            title = "Interjection",
            titleTamil = "உணர்ச்சிச் சொல்",
            description = "Expresses sudden feeling or emotion.",
            content = "Interjections are short exclamatory words that express emotion such as joy, pain, surprise, or regret. " +
                "They are often followed by an exclamation mark.",
            examples = listOf(
                "Wow! That was amazing.",
                "Alas! He lost the match.",
                "Hurrah! We won."
            )
        )
    )
}

private fun phraseSubTopics(): List<GrammarSubTopic> {
    return listOf(
        GrammarSubTopic(
            id = "introduction",
            title = "Introduction",
            titleTamil = "அறிமுகம்",
            description = "Basic definition of phrase and classification.",
            content = "A phrase is a group of words in a sentence with a need to say something, " +
                "but with no subject and predicate (verb) within the group.",
            examples = listOf(
                "The vehicle is halted near a tree.",
                "Proper arrangements are made for the guests.",
                "The Sun rises in the east.",
                "I prefer to have my tea in the hotel in the central bus stand.",
                "The actor behaves in a strange way."
            )
        ),
        GrammarSubTopic(
            id = "noun",
            title = "Noun",
            titleTamil = "பெயர்ச்சொல்",
            description = "Noun phrase definition with examples.",
            content = "A group of words in a sentence with no subject and predicate within the group " +
                "which does the work of a noun is called a noun phrase.",
            examples = listOf(
                "I always wear a nice white shirt.",
                "To run an Engineering College is my ambition.",
                "A dog on the street corner was barking.",
                "The goods vehicle carries different varieties of packages.",
                "To walk in early hours is good for health."
            )
        ),
        GrammarSubTopic(
            id = "adjective",
            title = "Adjective",
            titleTamil = "பெயரெச்சம்",
            description = "Adjective phrase definition with examples.",
            content = "A group of words in a sentence with no subject and predicate within the group " +
                "which does the work of an adjective is called an adjective phrase.",
            examples = listOf(
                "The man with a white beard is my uncle.",
                "We met a girl full of confidence.",
                "The boy in a blue shirt is my brother.",
                "She bought a dress made of silk.",
                "This is a story of great courage."
            )
        ),
        GrammarSubTopic(
            id = "adverb",
            title = "Adverb",
            titleTamil = "வினையெச்சம்",
            description = "Adverb phrase definition with examples.",
            content = "A group of words in a sentence with no subject and predicate within the group " +
                "which does the work of an adverb is called an adverb phrase.",
            examples = listOf(
                "He answered the question with great confidence.",
                "The children played in the park.",
                "We reached the station in the evening.",
                "She sings with a sweet voice.",
                "They completed the work in a short time."
            )
        )
    )
}

private fun clausesSubTopics(): List<GrammarSubTopic> {
    return listOf(
        GrammarSubTopic(
            id = "introduction",
            title = "Introduction",
            titleTamil = "அறிமுகம்",
            description = "Clause basics with main and subordinate clause.",
            content = "A group of words in a sentence, which contains a subject and a predicate within the group, is called a clause.\n\n" +
                "In the above pattern, there are two parts in many sentences, and each part can have a subject and a predicate. " +
                "In short, a clause contains a subject and a predicate, but a phrase does not. " +
                "Both phrase and clause can form part of a sentence.\n\n" +
                "1. I went to my village. (one clause)\n" +
                "2. I met my school mate at the village. (one clause)\n" +
                "3. When I went to my village, I met my school mates. (two clauses)\n\n" +
                "Sentence (1) and (2) stand independently as complete sentences, so they are main clauses. " +
                "In sentence (3), \"When I went to my village\" is a subordinate clause, while \"I met my school mates\" is a main clause.\n\n" +
                "One more example:\n" +
                "I went to the market where I purchased fruits.\n" +
                "I went to the market - Main clause\n" +
                "where I purchased fruits - Subordinate clause\n\n" +
                "Subordinate clauses in a sentence are divided by function as:\n" +
                "1. Noun clause\n" +
                "2. Adjective clause\n" +
                "3. Adverb clause",
            examples = listOf(
                "When I went to my village I met my school mates.",
                "Today I have seen the film which was released yesterday.",
                "This is my favorite dress which I prefer to wear during festive occasions."
            )
        ),
        GrammarSubTopic(
            id = "adverb",
            title = "Adverb",
            titleTamil = "வினையெச்சம்",
            description = "Adverb clause definition with examples.",
            content = "A subordinate clause that functions as an adverb in a sentence is called an adverb clause.",
            examples = listOf(
                "He takes medicine because he is ill.",
                "He cannot see unless he wears glasses.",
                "I am so busy that I cannot take part in the party.",
                "Unless you study well you cannot get high marks.",
                "We shall miss the train if we do not rush up by engaging a taxi."
            )
        ),
        GrammarSubTopic(
            id = "adjective",
            title = "Adjective",
            titleTamil = "பெயரெச்சம்",
            description = "Adjective clause definition with examples.",
            content = "A subordinate clause that functions as an adjective in a sentence is called an adjective clause.",
            examples = listOf(
                "My friend got a job in the town where he had his education.",
                "The professional course which I completed helped me to get a job.",
                "The book which I purchased is very helpful to prepare for the competition exam.",
                "I always prepare to wear dresses which gives a decent look."
            )
        ),
        GrammarSubTopic(
            id = "noun",
            title = "Noun",
            titleTamil = "பெயர்ச்சொல்",
            description = "Noun clause examples.",
            content = "A subordinate clause that functions as a noun in a sentence is called a noun clause.",
            examples = listOf(
                "What all I earned became assets for my family.",
                "What you commented on this issue irritated me a lot."
            )
        )
    )
}

private fun singularPluralSubTopics(): List<GrammarSubTopic> {
    return listOf(
        GrammarSubTopic(
            id = "regular-noun",
            title = "Regular Noun",
            titleTamil = "வழக்கமான பெயர்ச்சொற்கள்",
            description = "Regular plural formation patterns.",
            content = "",
            examples = emptyList(),
            tableSections = listOf(
                LessonTableSection(
                    heading = "Most singular nouns form the plural by adding - s",
                    columns = listOf("Singular", "Plural"),
                    rows = listOf(
                        listOf("boat", "boats"),
                        listOf("house", "houses"),
                        listOf("cat", "cats"),
                        listOf("river", "rivers")
                    )
                ),
                LessonTableSection(
                    heading = "A singular noun ending in s, x, z, ch, sh makes the plural by adding - es",
                    columns = listOf("Singular", "Plural"),
                    rows = listOf(
                        listOf("bus", "buses"),
                        listOf("wish", "wishes"),
                        listOf("pitch", "pitches"),
                        listOf("box", "boxes")
                    )
                ),
                LessonTableSection(
                    heading = "A singular noun ending in a consonant and then y makes the plural by dropping y and adding - ies",
                    columns = listOf("Singular", "Plural"),
                    rows = listOf(
                        listOf("penny", "pennies"),
                        listOf("spy", "spies"),
                        listOf("baby", "babies"),
                        listOf("city", "cities"),
                        listOf("daisy", "daisies")
                    )
                )
            )
        ),
        GrammarSubTopic(
            id = "plural-noun-plural-verb",
            title = "Plural Noun with Plural Verb",
            titleTamil = "பன்மை பெயர்ச்சொல் + பன்மை வினைச்சொல்",
            description = "Plural-form nouns that take plural verbs.",
            content = "Some nouns have a fixed plural form and take a plural verb. " +
                "They are not used in the singular, or they have a different meaning in the singular.\n\n" +
                "Nouns like this include: Trousers, Jeans, savings, thanks, steps, stairs, customs, congratulations, tropics, wages, spectacles, outskirts, goods, and wits.",
            examples = emptyList(),
            tableSections = listOf(
                LessonTableSection(
                    columns = listOf("Plural noun with plural verb", "Sentence"),
                    rows = listOf(
                        listOf("trousers", "My trousers are too tight."),
                        listOf("jeans", "Her jeans are black."),
                        listOf("glasses", "Those glasses are his.")
                    ),
                    columnWeights = listOf(1f, 1f)
                )
            )
        ),
        GrammarSubTopic(
            id = "irregular-noun-verb-agreement",
            title = "Irregular Noun/Verb Agreement",
            titleTamil = "ஒழுங்கற்ற பெயர்ச்சொல்/வினை ஒத்திசைவு",
            description = "Plural-looking nouns that use singular verbs.",
            content = "Some nouns have a plural form but take a singular verb.",
            examples = emptyList(),
            tableSections = listOf(
                LessonTableSection(
                    columns = listOf("Plural nouns used with a singular verb", "Sentence"),
                    rows = listOf(
                        listOf("news", "The news is at 6.30 p.m."),
                        listOf("athletics", "Athletics is good for young people."),
                        listOf("linguistics", "Linguistics is the study of language."),
                        listOf("darts", "Darts is a popular game in England."),
                        listOf("billiards", "Billiards is played all over the world.")
                    ),
                    columnWeights = listOf(1f, 1f)
                )
            )
        ),
        GrammarSubTopic(
            id = "same-singular-plural",
            title = "Same Singular & Plural",
            titleTamil = "ஒருமை-பன்மை ஒரே வடிவம்",
            description = "Nouns that keep the same form in singular and plural.",
            content = "",
            examples = emptyList(),
            tableSections = listOf(
                LessonTableSection(
                    columns = listOf("Singular", "Plural"),
                    rows = listOf(
                        listOf("sheep", "sheep"),
                        listOf("fish", "fish"),
                        listOf("deer", "deer"),
                        listOf("species", "species"),
                        listOf("aircraft", "aircraft")
                    )
                )
            )
        ),
        GrammarSubTopic(
            id = "irregular-forms",
            title = "Irregular Forms",
            titleTamil = "ஒழுங்கற்ற பன்மை வடிவங்கள்",
            description = "Common irregular singular-to-plural forms.",
            content = "",
            examples = emptyList(),
            tableSections = listOf(
                LessonTableSection(
                    columns = listOf("Singular", "Plural"),
                    rows = listOf(
                        listOf("woman", "women"),
                        listOf("man", "men"),
                        listOf("child", "children"),
                        listOf("tooth", "teeth"),
                        listOf("foot", "feet"),
                        listOf("person", "people"),
                        listOf("leaf", "leaves"),
                        listOf("mouse", "mice"),
                        listOf("goose", "geese"),
                        listOf("half", "halves"),
                        listOf("knife", "knives"),
                        listOf("wife", "wives"),
                        listOf("life", "lives"),
                        listOf("elf", "elves"),
                        listOf("loaf", "loaves"),
                        listOf("potato", "potatoes"),
                        listOf("tomato", "tomatoes"),
                        listOf("cactus", "cacti"),
                        listOf("focus", "foci"),
                        listOf("fungus", "fungi"),
                        listOf("nucleus", "nuclei"),
                        listOf("syllabus", "syllabi/syllabuses"),
                        listOf("analysis", "analyses"),
                        listOf("diagnosis", "diagnoses"),
                        listOf("oasis", "oases"),
                        listOf("thesis", "theses"),
                        listOf("crisis", "crises"),
                        listOf("phenomenon", "phenomena"),
                        listOf("criterion", "criteria"),
                        listOf("datum", "data")
                    )
                )
            )
        )
    )
}

private fun presentTenseSubTopics(): List<GrammarSubTopic> {
    return listOf(
        GrammarSubTopic(
            id = "simple-present",
            title = "Simple Present Tense",
            titleTamil = "",
            description = "Habitual actions and universal truths.",
            content = "The Present Tense indicates that an action is done regularly, repeatedly, or as a universal truth.\n\n" +
                "General form:\n" +
                "I / We / You / They + base verb\n" +
                "He / She / It + verb + s/es\n\n" +
                "Rule 1:\n" +
                "Used for repeated or habitual actions.\n\n" +
                "Rule 2:\n" +
                "Used for universal truths and scientific facts.\n\n" +
                "Rule 3:\n" +
                "Used for fixed future schedules (time table sense).\n\n" +
                "Rule 4:\n" +
                "Used in instructions and demonstrations.\n\n" +
                "Keywords:\n" +
                "always, often, usually, generally, sometimes, never, every day, every week, every month, every year",
            examples = listOf(
                "I wake up early every day.",
                "She reads the newspaper every morning.",
                "They go to school by bus.",
                "The sun rises in the east.",
                "Water boils at 100 degree Celsius.",
                "The train leaves at 8.30 p.m.",
                "First add sugar, then stir the milk."
            )
        ),
        GrammarSubTopic(
            id = "present-continuous",
            title = "Present Continuous Tense",
            titleTamil = "",
            description = "Action happening at the moment of speaking.",
            content = "We use the present continuous tense to show that an action is in progress now.\n\n" +
                "General form:\n" +
                "I + am + verb + ing\n" +
                "He / She / It + is + verb + ing\n" +
                "We / You / They + are + verb + ing\n\n" +
                "Rule 1:\n" +
                "Shows an action happening now or around now.\n\n" +
                "Rule 2:\n" +
                "Also used for near-future planned actions.\n\n" +
                "Keywords:\n" +
                "now, still, at present, at this moment, currently, right now, any longer, any more\n\n" +
                "Some verbs are usually not used in continuous form:\n" +
                "smell, hear, see, notice, think, believe, like, need, love, hate, seem, resemble, understand, forget, know, remember, prefer, want, wish, belong, appear, refuse, own, unlike",
            examples = listOf(
                "He is walking in the garden now.",
                "She is cleaning the room at this moment.",
                "They are reading their books.",
                "The family is going to Mumbai tomorrow.",
                "My uncle is getting married next Monday.",
                "She is attending an interview next week."
            )
        ),
        GrammarSubTopic(
            id = "present-perfect",
            title = "Present Perfect Tense",
            titleTamil = "",
            description = "Action completed in the past with present result.",
            content = "Present perfect tense is used to describe a past action connected with the present.\n\n" +
                "General form:\n" +
                "Subject + has/have + past participle\n" +
                "He / She / It + has + past participle\n" +
                "I / We / You / They + have + past participle\n\n" +
                "Rule 1:\n" +
                "Used for actions just completed.\n\n" +
                "Rule 2:\n" +
                "Used for action completed before now without exact time.\n\n" +
                "Rule 3:\n" +
                "Used with ever/never, already/yet, and similar adverbs.\n\n" +
                "Rule 4:\n" +
                "Used for repeated action up to now.\n\n" +
                "Rule 5:\n" +
                "Used for action started in the past and continuing till now (with since/for).\n\n" +
                "Keywords:\n" +
                "just, already, yet, ever, never, so far, till now, up to now, since, for",
            examples = listOf(
                "I have completed my homework.",
                "She has just arrived.",
                "They have gone home.",
                "Have you ever visited Chennai?",
                "We have already eaten dinner.",
                "He has worked here for ten years.",
                "I have not seen him today."
            )
        ),
        GrammarSubTopic(
            id = "present-perfect-continuous",
            title = "Present Perfect Continuous Tense",
            titleTamil = "",
            description = "Action started in the past and still continuing.",
            content = "This tense describes an action that started in the past and is still happening now.\n\n" +
                "General form:\n" +
                "Subject + has/have + been + verb + ing\n" +
                "He / She / It + has + been + verb + ing\n" +
                "I / We / You / They + have + been + verb + ing\n\n" +
                "Rule 1:\n" +
                "Used to show an action continued for a duration (with since/for).\n\n" +
                "Rule 2:\n" +
                "Without exact duration, use adverbs like recently/lately.\n\n" +
                "Keywords:\n" +
                "since, for, recently, lately",
            examples = listOf(
                "We have been working hard for the examination for three months.",
                "It has been raining heavily since last night.",
                "My father has been serving in the army for five years.",
                "The masons have been building the house for two months.",
                "I have been waiting for the guests since morning.",
                "Recently, I have been feeling really tired.",
                "She has been watching too much television lately.",
                "Have you been exercising lately?"
            )
        )
    )
}

private fun pastTenseSubTopics(): List<GrammarSubTopic> {
    return listOf(
        GrammarSubTopic(
            id = "simple-past",
            title = "Simple Past Tense",
            titleTamil = "",
            description = "Completed actions in the past.",
            content = "The simple past tense is used to express an action which took place in the past and is completed by the time of speaking. " +
                "It is commonly used with past time expressions.\n\n" +
                "General form:\n" +
                "subject + was/were/past tense verb\n" +
                "I / he / she / it / singular subject + was / past tense verb\n" +
                "we / you / they / plural subjects + were / past tense verb\n\n" +
                "Rule 1:\n" +
                "To express an action started and finished at a specific time in the past.\n\n" +
                "Rule 2:\n" +
                "To tell a series of completed actions in the past.\n\n" +
                "Rule 3:\n" +
                "To describe a past duration that started and ended in the past.\n\n" +
                "Rule 4:\n" +
                "To talk about habitual or repeated actions in the past.\n\n" +
                "Rule 5:\n" +
                "To describe past facts or generalizations that are no longer true.\n\n" +
                "Keywords:\n" +
                "yesterday, ago, last week, last month, last year, in olden times, once, once upon a time, in my childhood",
            examples = listOf(
                "He saw a movie yesterday.",
                "I did not see him yesterday.",
                "Last month, I did not travel to Mumbai.",
                "She finished work, walked to the bus stand, and found a big shop.",
                "I lived in Chennai for three years.",
                "They studied German for five years.",
                "He studied English when he was a child.",
                "She was shy as a child, but now she is very friendly."
            )
        ),
        GrammarSubTopic(
            id = "past-continuous",
            title = "Past Continuous Tense",
            titleTamil = "",
            description = "Ongoing actions at a point in the past.",
            content = "Past continuous tense is used to express a continued or ongoing action in the past.\n\n" +
                "General form:\n" +
                "Subject + was/were + verb + ing\n" +
                "I / he / she / it / singular subjects + was + verb + ing\n" +
                "we / you / they / plural subjects + were + verb + ing\n\n" +
                "Rule 1:\n" +
                "To express an action going on at some time in the past.\n\n" +
                "Rule 2:\n" +
                "To indicate interruption in a longer action in the past.\n\n" +
                "Note:\n" +
                "In simple past, a specific time shows when an action began or ended. " +
                "In past continuous, a specific time usually interrupts the action.\n\n" +
                "Rule 3:\n" +
                "To express two actions happening in parallel in the same sentence.",
            examples = listOf(
                "It was raining throughout the night.",
                "I was reading a story for a long time yesterday.",
                "They were playing football all evening yesterday.",
                "She was selling fruits from morning to evening.",
                "He was watching TV when the phone rang.",
                "While they were having the picnic, it started to rain.",
                "Last night at 8 PM, he was eating dinner.",
                "I was studying while she was making dinner.",
                "While Sneha was reading, Vela was watching television."
            )
        ),
        GrammarSubTopic(
            id = "past-perfect",
            title = "Past Perfect Tense",
            titleTamil = "",
            description = "Action completed before another past action/time.",
            content = "Past perfect tense is used to express an action that had occurred in the past before another action in the past.\n\n" +
                "General form:\n" +
                "Subject + had + past participle\n\n" +
                "Rule 1:\n" +
                "To express two past actions where one happened before the other.\n\n" +
                "Rule 2:\n" +
                "To show an action completed before a specific time in the past.\n\n" +
                "Rule 3:\n" +
                "With 'after' clauses, subordinate clause may use past perfect and main clause past tense.\n\n" +
                "Rule 4:\n" +
                "With 'before' clauses, one clause can be in past perfect to show earlier completion.\n\n" +
                "Rule 5:\n" +
                "To describe an action completed before a certain point in the past.\n\n" +
                "Rule 6:\n" +
                "To show an action started in the past and continued until another past action.\n\n" +
                "Keywords:\n" +
                "after, before",
            examples = listOf(
                "We had gone to bed when someone rang the bell.",
                "By 6 p.m., he had already reached home.",
                "After the train had come, the car started.",
                "We reached the railway station after the bus had left.",
                "The patient had died before the doctor came.",
                "By June, she had learned all the lessons.",
                "I had finished my work before they arrived."
            )
        ),
        GrammarSubTopic(
            id = "past-perfect-continuous",
            title = "Past Perfect Continuous Tense",
            titleTamil = "",
            description = "Action continuing in the past until another past point.",
            content = "Past perfect continuous tense is used to indicate a continuous action that was completed at some point in the past.\n\n" +
                "General form:\n" +
                "Subject + had + been + verb + ing\n" +
                "All singular and plural subjects + had + been + verb + ing\n\n" +
                "Rule 1:\n" +
                "Used to show that something started in the past and continued up until another time in the past.\n\n" +
                "Note:\n" +
                "Duration terms like 'for ten minutes' and 'for a week' show length, " +
                "but the action should stop before another point in the past.\n\n" +
                "Rule 2:\n" +
                "Used to show cause and effect before another action in the past.",
            examples = listOf(
                "We had been talking for over two hours before Raja arrived.",
                "He had been working at that company for two years when it went out of business.",
                "How long had you been waiting to get on the train?",
                "She wanted to sit down because she had been standing all day at work.",
                "Leila had been teaching at the university for more than two years before she left for London.",
                "Karuna was tired because he had been walking.",
                "Sam lost weight because he had not been eating properly."
            )
        )
    )
}

private fun futureTenseSubTopics(): List<GrammarSubTopic> {
    return listOf(
        GrammarSubTopic(
            id = "simple-future",
            title = "Simple Future Tense",
            titleTamil = "",
            description = "Future actions, promises, decisions, and predictions.",
            content = "The simple future refers to a time later than now and expresses facts, certainty, and decisions about the future.\n\n" +
                "General form:\n" +
                "Subject + shall / will + root verb\n" +
                "I / we + shall + root verb\n" +
                "he / she / it / singular subjects + will + root verb\n" +
                "you / they / plural subjects + will + root verb\n\n" +
                "Rule 1:\n" +
                "To express an action that will take place at some point in the future.\n\n" +
                "Rule 2:\n" +
                "To predict a future event.\n\n" +
                "Rule 3:\n" +
                "To make promises, vows, or formal commitments.\n\n" +
                "Rule 4:\n" +
                "In interrogative suggestions, 'shall' is commonly used.\n\n" +
                "Rule 5:\n" +
                "Use 'will' for voluntary actions, requests, and willingness.\n\n" +
                "Keywords:\n" +
                "tomorrow, next week, next month, next year, in future, soon, in a few minutes, later",
            examples = listOf(
                "We will have the final exams next month.",
                "We will know the result in a week.",
                "The students will complete this book next month.",
                "It will rain tomorrow.",
                "Shall I open the window?",
                "Will you help me move this heavy table?",
                "I will not do your homework for you."
            )
        ),
        GrammarSubTopic(
            id = "future-continuous",
            title = "Future Continuous Tense",
            titleTamil = "",
            description = "Action that will be in progress at a future time.",
            content = "Future continuous tense relates one future action to another future time and shows an action in progress.\n\n" +
                "General form:\n" +
                "Subject + shall / will + be + verb + ing\n\n" +
                "Rule 1:\n" +
                "To show an action that will be continuing at a specific time in the future.\n\n" +
                "Rule 2:\n" +
                "To indicate a future action interrupted by another future event.\n\n" +
                "Rule 3:\n" +
                "To express parallel actions in the future.\n\n" +
                "Rule 4:\n" +
                "To describe atmosphere or scene at a specific future time.\n\n" +
                "Rule 5:\n" +
                "To make assumptions about what may be happening.\n\n" +
                "Rule 6:\n" +
                "To refer to a simple future action in a softer/polite tone.",
            examples = listOf(
                "We will be traveling in the morning tomorrow.",
                "My father will be feeding the hens tomorrow.",
                "I will be waiting for you when your bus arrives.",
                "While Sneha will be reading, Vela will be watching television.",
                "When we arrive at home, her sisters will be studying.",
                "Will he be running home before 10 p.m.?"
            )
        ),
        GrammarSubTopic(
            id = "future-perfect",
            title = "Future Perfect Tense",
            titleTamil = "",
            description = "Action completed before a future point.",
            content = "The future perfect tense indicates that an action will have been completed by a specific point in the future.\n\n" +
                "General form:\n" +
                "Subject + shall/will + have + past participle\n\n" +
                "Rule 1:\n" +
                "To indicate completion of an action before a given future time.\n\n" +
                "Rule 2:\n" +
                "To show that something will occur before another action in the future.\n\n" +
                "Rule 3:\n" +
                "To show continuation up to another future point.",
            examples = listOf(
                "By April next year, I shall have completed these classes.",
                "My cousins will have arrived by the time you go home from school.",
                "By June next year, they will have completed this bridge.",
                "I shall have studied five lessons by December this year.",
                "By next November, she will have received her promotion.",
                "By the time she finishes this course, I will have taken five tests.",
                "I will have been in Germany for three months by the time I leave."
            )
        ),
        GrammarSubTopic(
            id = "future-perfect-continuous",
            title = "Future Perfect Continuous Tense",
            titleTamil = "",
            description = "Duration of action up to a future point.",
            content = "This tense is used to express a continued or ongoing action that will start in the future and continue until a reference point in the future.\n\n" +
                "General form:\n" +
                "Subject + shall / will + have + been + verb + ing\n\n" +
                "Rule 1:\n" +
                "Used to show that something will continue up until a specific event or time in the future.\n" +
                "Keywords like for ten minutes, for three weeks, and since Monday are commonly used.\n\n" +
                "Rule 2:\n" +
                "Used to show cause and effect of an action before another action in the future.",
            examples = listOf(
                "He will have been talking for over two hours by the time Raja arrives.",
                "James will have been teaching at the university for more than a year by the time he leaves for Asia.",
                "How long will he have been studying when he graduates?",
                "We are going to have been driving for over three days straight when we get to Anchorage.",
                "Jai will be tired when he gets home because he will have been walking for an hour.",
                "Ram's English will be perfect when he returns to Mumbai because he will have been studying English in London for two years."
            )
        )
    )
}

private fun genericTopicTabs(topic: GrammarTopic): List<GrammarSubTopic> {
    val introText = topic.description.ifBlank { "Introduction for ${topic.title}" }
    val lessonText = topic.content.ifBlank { "Lesson details will be updated soon." }
    val exampleText = if (topic.examples.isEmpty()) {
        "Examples will be updated soon."
    } else {
        "See the examples below."
    }

    return listOf(
        GrammarSubTopic(
            id = "introduction",
            title = "Introduction",
            titleTamil = "அறிமுகம்",
            description = introText,
            content = introText,
            examples = emptyList()
        ),
        GrammarSubTopic(
            id = "lesson",
            title = "Lesson",
            titleTamil = "பாடம்",
            description = topic.description,
            content = lessonText,
            examples = emptyList()
        ),
        GrammarSubTopic(
            id = "examples",
            title = "Examples",
            titleTamil = "எடுத்துக்காட்டுகள்",
            description = exampleText,
            content = exampleText,
            examples = topic.examples
        )
    )
}
