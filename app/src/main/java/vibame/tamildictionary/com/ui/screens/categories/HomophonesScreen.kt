package vibame.tamildictionary.com.ui.screens.categories

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import vibame.tamildictionary.com.ui.components.*

data class HomophoneSet(
    val words: List<HomophoneWord>
)

data class HomophoneWord(
    val word: String,
    val meaning: String,
    val example: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomophonesScreen(
    onBackClick: () -> Unit
) {
    val homophones = remember {
        listOf(
            HomophoneSet(listOf(
                HomophoneWord("their", "Belonging to them", "Their house is big."),
                HomophoneWord("there", "In that place", "The book is there."),
                HomophoneWord("they're", "They are", "They're coming soon.")
            )),
            HomophoneSet(listOf(
                HomophoneWord("to", "Toward", "Go to school."),
                HomophoneWord("too", "Also/Excessive", "I want to go too."),
                HomophoneWord("two", "The number 2", "I have two books.")
            )),
            HomophoneSet(listOf(
                HomophoneWord("your", "Belonging to you", "Your bag is here."),
                HomophoneWord("you're", "You are", "You're welcome.")
            )),
            HomophoneSet(listOf(
                HomophoneWord("its", "Belonging to it", "The dog wagged its tail."),
                HomophoneWord("it's", "It is", "It's a beautiful day.")
            )),
            HomophoneSet(listOf(
                HomophoneWord("hear", "To perceive sound", "I can hear music."),
                HomophoneWord("here", "In this place", "Come here please.")
            ))
        )
    }
    
    Scaffold(
        topBar = {
            AppTopBar(title = "Homophones", onBackClick = onBackClick)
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
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.VolumeUp,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary
                        )
                        Column {
                            Text(
                                text = "What are Homophones?",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Words that sound the same but have different meanings and spellings.",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }
            
            items(homophones) { set ->
                HomophoneSetCard(homophoneSet = set)
            }
        }
    }
}

@Composable
private fun HomophoneSetCard(homophoneSet: HomophoneSet) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                homophoneSet.words.forEach { word ->
                    SuggestionChip(
                        onClick = { },
                        label = { 
                            Text(
                                text = word.word,
                                fontWeight = FontWeight.Bold
                            ) 
                        }
                    )
                }
            }
            
            HorizontalDivider()
            
            homophoneSet.words.forEach { word ->
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = word.word,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "- ${word.meaning}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    Text(
                        text = "Example: ${word.example}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
