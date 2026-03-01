package vibame.tamildictionary.com.ui.screens.categories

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
fun CategoriesScreen(
    onThirukkuralClick: () -> Unit,
    onProverbsClick: () -> Unit,
    onAathichudiClick: () -> Unit,
    onAbbreviationsClick: () -> Unit,
    onTechnicalDictClick: () -> Unit,
    onHomophonesClick: () -> Unit,
    onScientificNamesClick: () -> Unit,
    onInventionsClick: () -> Unit,
    onWordCategoriesClick: () -> Unit
) {
    Scaffold(
        topBar = {
            LargeTopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Categories",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "வகைகள்",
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SectionHeader(title = "Tamil Literature")
            }
            
            item {
                FeatureCard(
                    title = "Thirukkural",
                    subtitle = "Ancient Tamil literature & wisdom",
                    icon = Icons.Outlined.HistoryEdu,
                    gradientColors = listOf(ThirukkuralGradientStart, ThirukkuralGradientEnd),
                    onClick = onThirukkuralClick
                )
            }
            
            item {
                FeatureCard(
                    title = "Proverbs",
                    subtitle = "Tamil proverbs with meanings",
                    icon = Icons.Outlined.LightbulbCircle,
                    gradientColors = listOf(ProverbsGradientStart, ProverbsGradientEnd),
                    onClick = onProverbsClick
                )
            }
            
            item {
                FeatureCard(
                    title = "Aathichudi",
                    subtitle = "Avvaiyar's moral verses",
                    icon = Icons.Outlined.AutoAwesome,
                    gradientColors = listOf(GrammarGradientStart, GrammarGradientEnd),
                    onClick = onAathichudiClick
                )
            }
            
            item {
                Spacer(modifier = Modifier.height(8.dp))
                SectionHeader(title = "Reference")
            }
            
            item {
                FeatureCard(
                    title = "Abbreviations",
                    subtitle = "Common abbreviations explained",
                    icon = Icons.Outlined.ShortText,
                    gradientColors = listOf(PhrasesGradientStart, PhrasesGradientEnd),
                    onClick = onAbbreviationsClick
                )
            }
            
            item {
                FeatureCard(
                    title = "Technical Dictionary",
                    subtitle = "Technical & professional terms",
                    icon = Icons.Outlined.Engineering,
                    gradientColors = listOf(StoriesGradientStart, StoriesGradientEnd),
                    onClick = onTechnicalDictClick
                )
            }
            
            item {
                FeatureCard(
                    title = "Homophones",
                    subtitle = "Words that sound alike",
                    icon = Icons.Outlined.RecordVoiceOver,
                    gradientColors = listOf(ToolsGradientStart, ToolsGradientEnd),
                    onClick = onHomophonesClick
                )
            }
            
            item {
                Spacer(modifier = Modifier.height(8.dp))
                SectionHeader(title = "Knowledge")
            }
            
            item {
                FeatureCard(
                    title = "Scientific Names",
                    subtitle = "Scientific names of plants & animals",
                    icon = Icons.Outlined.Science,
                    gradientColors = listOf(VocabGradientStart, VocabGradientEnd),
                    onClick = onScientificNamesClick
                )
            }
            
            item {
                FeatureCard(
                    title = "Inventions & Inventors",
                    subtitle = "Famous inventions and their creators",
                    icon = Icons.Outlined.Lightbulb,
                    gradientColors = listOf(GamesGradientStart, GamesGradientEnd),
                    onClick = onInventionsClick
                )
            }
            
            item {
                FeatureCard(
                    title = "Word Categories",
                    subtitle = "Words organized by topics",
                    icon = Icons.Outlined.Category,
                    gradientColors = listOf(ThirukkuralGradientStart, ThirukkuralGradientEnd),
                    onClick = onWordCategoriesClick
                )
            }
        }
    }
}
