package vibame.tamildictionary.com.ui.screens.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import vibame.tamildictionary.com.domain.model.Word
import vibame.tamildictionary.com.ui.components.*
import vibame.tamildictionary.com.ui.navigation.NavRoutes
import vibame.tamildictionary.com.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onSearchClick: () -> Unit,
    onFavoritesClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onWordClick: (String) -> Unit,
    onFeatureClick: (String) -> Unit,
    viewModel: HomeViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var showRandomWordsDialog by rememberSaveable { mutableStateOf(false) }
    
    Scaffold(
        topBar = {
            LargeTopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Tamil Dictionary",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "தமிழ் அகராதி",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            // Search Bar
            item {
                SearchBarSection(onClick = onSearchClick)
            }
            
            // Quick Actions
            item {
                QuickActionsSection(
                    favoriteCount = uiState.favoriteCount,
                    onFavoritesClick = onFavoritesClick,
                    onHistoryClick = onHistoryClick,
                    onVoiceClick = { onFeatureClick(NavRoutes.VoiceToText.route) },
                    onRandomClick = {
                        viewModel.loadRandomWords()
                        showRandomWordsDialog = true
                    }
                )
            }
            
            // Word of the Day
            uiState.wordOfTheDay?.let { word ->
                item {
                    SectionHeader(title = "Word of the Day")
                    WordOfTheDayCard(
                        word = word,
                        onClick = { onWordClick(word.id) },
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
            
            // Quote of the Day
            uiState.quoteOfTheDay?.let { quote ->
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    DailyContentCard(
                        title = "Quote of the Day",
                        subtitle = quote.author,
                        content = quote.text,
                        icon = Icons.Outlined.FormatQuote,
                        containerColor = MaterialTheme.colorScheme.tertiary,
                        onClick = { onFeatureClick(NavRoutes.QuoteOfTheDay.route) },
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
            
            // Recent Searches
            if (uiState.recentWords.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    SectionHeader(
                        title = "Recent Searches",
                        action = "See All",
                        onActionClick = onHistoryClick
                    )
                    RecentSearchesRow(
                        words = uiState.recentWords,
                        onWordClick = { onWordClick(it.id) }
                    )
                }
            }
            
            // Feature Categories
            item {
                Spacer(modifier = Modifier.height(16.dp))
                SectionHeader(title = "Explore")
                FeatureCategoriesGrid(onFeatureClick = onFeatureClick)
            }
        }
        
        if (uiState.isLoading) {
            LoadingIndicator()
        }

        if (showRandomWordsDialog) {
            RandomWordsDialog(
                words = uiState.randomWords,
                isLoading = uiState.isRandomLoading,
                onShuffle = { viewModel.loadRandomWords() },
                onWordClick = { word ->
                    showRandomWordsDialog = false
                    onWordClick(word.id)
                },
                onDismiss = { showRandomWordsDialog = false }
            )
        }
    }
}

@Composable
private fun SearchBarSection(onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .clip(RoundedCornerShape(28.dp))
            .clickable(onClick = onClick)
            .semantics { contentDescription = "Search for words" },
        color = MaterialTheme.colorScheme.surfaceVariant,
        tonalElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Search English or Tamil words...",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun QuickActionsSection(
    favoriteCount: Int,
    onFavoritesClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onVoiceClick: () -> Unit,
    onRandomClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        QuickActionButton(
            icon = Icons.Outlined.Favorite,
            label = if (favoriteCount > 0) "Favorites ($favoriteCount)" else "Favorites",
            onClick = onFavoritesClick
        )
        QuickActionButton(
            icon = Icons.Outlined.History,
            label = "History",
            onClick = onHistoryClick
        )
        QuickActionButton(
            icon = Icons.Outlined.Mic,
            label = "Voice to Text",
            onClick = onVoiceClick
        )
        QuickActionButton(
            icon = Icons.Outlined.Shuffle,
            label = "Random",
            onClick = onRandomClick
        )
    }
}

@Composable
private fun WordOfTheDayCard(
    word: Word,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "WORD OF THE DAY",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Text(
                text = word.english,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            
            Text(
                text = word.tamil,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
            
            if (word.pronunciation.isNotEmpty()) {
                Text(
                    text = "/${word.pronunciation}/",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            if (word.meanings.isNotEmpty()) {
                Text(
                    text = word.meanings.first(),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onClick) {
                    Text("Learn More")
                    Icon(
                        imageVector = Icons.Default.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier
                            .padding(start = 4.dp)
                            .size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun RecentSearchesRow(
    words: List<Word>,
    onWordClick: (Word) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(words) { word ->
            RecentWordChip(
                word = word,
                onClick = { onWordClick(word) }
            )
        }
    }
}

@Composable
private fun RecentWordChip(
    word: Word,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = word.english,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = word.tamil,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

data class FeatureItem(
    val title: String,
    val icon: ImageVector,
    val route: String,
    val gradientStart: androidx.compose.ui.graphics.Color,
    val gradientEnd: androidx.compose.ui.graphics.Color
)

@Composable
private fun FeatureCategoriesGrid(onFeatureClick: (String) -> Unit) {
    val features = listOf(
        FeatureItem("Grammar", Icons.Outlined.MenuBook, NavRoutes.Grammar.route, GrammarGradientStart, GrammarGradientEnd),
        FeatureItem("Phrases & Idioms", Icons.Outlined.ChatBubbleOutline, NavRoutes.Phrases.route, PhrasesGradientStart, PhrasesGradientEnd),
        FeatureItem("Conversations", Icons.Outlined.Forum, NavRoutes.Conversations.route, StoriesGradientStart, StoriesGradientEnd),
        FeatureItem("Stories", Icons.Outlined.AutoStories, NavRoutes.Stories.route, ToolsGradientStart, ToolsGradientEnd),
        FeatureItem("Thirukkural", Icons.Outlined.HistoryEdu, NavRoutes.Thirukkural.route, ThirukkuralGradientStart, ThirukkuralGradientEnd),
        FeatureItem("Proverbs", Icons.Outlined.LightbulbCircle, NavRoutes.Proverbs.route, ProverbsGradientStart, ProverbsGradientEnd),
        FeatureItem("Vocabulary Test", Icons.Outlined.Quiz, NavRoutes.VocabularyTest.route, VocabGradientStart, VocabGradientEnd),
        FeatureItem("Word Game", Icons.Outlined.Extension, NavRoutes.WordSearchGame.route, GamesGradientStart, GamesGradientEnd)
    )
    
    Column(
        modifier = Modifier.padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        features.chunked(2).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                rowItems.forEach { feature ->
                    FeatureCard(
                        title = feature.title,
                        icon = feature.icon,
                        gradientColors = listOf(feature.gradientStart, feature.gradientEnd),
                        onClick = { onFeatureClick(feature.route) },
                        modifier = Modifier.weight(1f),
                        compact = true
                    )
                }
                // If odd number of items in row, add spacer
                if (rowItems.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun RandomWordsDialog(
    words: List<Word>,
    isLoading: Boolean,
    onShuffle: () -> Unit,
    onWordClick: (Word) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Random Words") },
        text = {
            when {
                isLoading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
                words.isEmpty() -> {
                    Text(
                        text = "No random words found. Tap Shuffle again.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 360.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(words, key = { it.id }) { word ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onWordClick(word) },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = word.english,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    val tamilText = word.tamil.trim()
                                    if (tamilText.isNotBlank()) {
                                        Text(
                                            text = tamilText,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    val meaning = word.meanings
                                        .firstOrNull { it.isNotBlank() && it != tamilText }
                                        .orEmpty()
                                    if (meaning.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = meaning,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    } else if (tamilText.isBlank()) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "Meaning not available",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onShuffle) {
                Text("Shuffle")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}
