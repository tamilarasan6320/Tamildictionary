package vibame.tamildictionary.com.ui.screens.categories

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import vibame.tamildictionary.com.ui.components.*

data class Aathichudi(
    val id: String,
    val tamil: String,
    val meaning: String,
    val englishMeaning: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AathichudiScreen(
    onBackClick: () -> Unit
) {
    val aathichudis = remember {
        listOf(
            Aathichudi("1", "அறம் செய விரும்பு", "நல்லறம் செய்ய விரும்பு", "Desire to do good deeds"),
            Aathichudi("2", "ஆறுவது சினம்", "கோபத்தை தணிக்க வேண்டும்", "Let anger subside"),
            Aathichudi("3", "இயல்வது கரவேல்", "இயன்றதை மறைக்காதே", "Don't hide what you can give"),
            Aathichudi("4", "ஈவது விலக்கேல்", "கொடுப்பதை தடுக்காதே", "Don't prevent giving"),
            Aathichudi("5", "உடையது விளம்பேல்", "உன்னிடம் உள்ளதை பெருமையாக சொல்லாதே", "Don't boast about your possessions")
        )
    }
    
    Scaffold(
        topBar = {
            AppTopBar(title = "Aathichudi", onBackClick = onBackClick)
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
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "ஆத்திசூடி",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Moral verses by Avvaiyar",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
            
            items(aathichudis) { aathichudi ->
                AathichudiCard(aathichudi = aathichudi)
            }
        }
    }
}

@Composable
private fun AathichudiCard(aathichudi: Aathichudi) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = aathichudi.id,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            
            Text(
                text = aathichudi.tamil,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )
            
            HorizontalDivider()
            
            Text(
                text = aathichudi.meaning,
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center
            )
            
            Text(
                text = aathichudi.englishMeaning,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}
