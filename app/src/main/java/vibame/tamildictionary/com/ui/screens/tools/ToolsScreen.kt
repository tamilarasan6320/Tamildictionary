package vibame.tamildictionary.com.ui.screens.tools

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
fun ToolsScreen(
    onLetterTemplatesClick: () -> Unit,
    onVoiceToTextClick: () -> Unit,
    onSmartToolsClick: () -> Unit,
    onWordSearchGameClick: () -> Unit
) {
    Scaffold(
        topBar = {
            LargeTopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Tools",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "கருவிகள்",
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
                    text = "Useful tools to help you learn",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            item {
                FeatureCard(
                    title = "Letter Templates",
                    subtitle = "Ready-to-use letter formats",
                    icon = Icons.Outlined.Description,
                    gradientColors = listOf(GrammarGradientStart, GrammarGradientEnd),
                    onClick = onLetterTemplatesClick
                )
            }
            
            item {
                FeatureCard(
                    title = "Voice to Text",
                    subtitle = "Convert speech to text",
                    icon = Icons.Outlined.Mic,
                    gradientColors = listOf(PhrasesGradientStart, PhrasesGradientEnd),
                    onClick = onVoiceToTextClick
                )
            }
            
            item {
                FeatureCard(
                    title = "Smart Tools",
                    subtitle = "Calculator, converter & more",
                    icon = Icons.Outlined.Calculate,
                    gradientColors = listOf(StoriesGradientStart, StoriesGradientEnd),
                    onClick = onSmartToolsClick
                )
            }
            
            item {
                FeatureCard(
                    title = "Word Search Game",
                    subtitle = "Fun way to learn new words",
                    icon = Icons.Outlined.Extension,
                    gradientColors = listOf(GamesGradientStart, GamesGradientEnd),
                    onClick = onWordSearchGameClick
                )
            }
        }
    }
}
