package vibame.tamildictionary.com.ui.screens.learn

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import vibame.tamildictionary.com.ui.components.*
import vibame.tamildictionary.com.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LearnScreen(
    onGrammarClick: () -> Unit,
    onPhrasesClick: () -> Unit,
    onConversationsClick: () -> Unit,
    onStoriesClick: () -> Unit,
    onVocabularyTestClick: () -> Unit
) {
    Scaffold(
        topBar = {
            LargeTopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Learn",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "கற்றுக்கொள்",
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
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    text = "Master English with Tamil explanations",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            item {
                FeatureCard(
                    title = "Grammar",
                    subtitle = "Parts of speech, tenses, and more",
                    icon = Icons.Outlined.MenuBook,
                    gradientColors = listOf(GrammarGradientStart, GrammarGradientEnd),
                    onClick = onGrammarClick
                )
            }
            
            item {
                FeatureCard(
                    title = "Phrases & Idioms",
                    subtitle = "Common expressions and their meanings",
                    icon = Icons.Outlined.ChatBubbleOutline,
                    gradientColors = listOf(PhrasesGradientStart, PhrasesGradientEnd),
                    onClick = onPhrasesClick
                )
            }
            
            item {
                FeatureCard(
                    title = "Conversations",
                    subtitle = "Practice real-life dialogues",
                    icon = Icons.Outlined.Forum,
                    gradientColors = listOf(StoriesGradientStart, StoriesGradientEnd),
                    onClick = onConversationsClick
                )
            }
            
            item {
                FeatureCard(
                    title = "Stories",
                    subtitle = "English and Tamil stories",
                    icon = Icons.Outlined.AutoStories,
                    gradientColors = listOf(ToolsGradientStart, ToolsGradientEnd),
                    onClick = onStoriesClick
                )
            }
            
            item {
                FeatureCard(
                    title = "Vocabulary Test",
                    subtitle = "Test your word knowledge",
                    icon = Icons.Outlined.Quiz,
                    gradientColors = listOf(VocabGradientStart, VocabGradientEnd),
                    onClick = onVocabularyTestClick
                )
            }
        }
    }
}
