package vibame.tamildictionary.com.ui.screens.categories

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Computer
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.MedicalServices
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import vibame.tamildictionary.com.ui.components.*

data class TechnicalTerm(
    val english: String,
    val tamil: String,
    val definition: String,
    val category: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TechnicalDictScreen(
    onBackClick: () -> Unit
) {
    val terms = remember {
        listOf(
            TechnicalTerm("Algorithm", "நெறிமுறை", "A step-by-step procedure for calculations", "Computer Science"),
            TechnicalTerm("Database", "தரவுத்தளம்", "An organized collection of data", "Computer Science"),
            TechnicalTerm("Software", "மென்பொருள்", "Computer programs and associated data", "Computer Science"),
            TechnicalTerm("Atom", "அணு", "The basic unit of a chemical element", "Science"),
            TechnicalTerm("Molecule", "மூலக்கூறு", "A group of atoms bonded together", "Science"),
            TechnicalTerm("Diagnosis", "நோய்கண்டறிதல்", "Identification of a disease by examination", "Medical"),
            TechnicalTerm("Prescription", "மருந்துச்சீட்டு", "A doctor's written instruction for medicine", "Medical"),
            TechnicalTerm("Investment", "முதலீடு", "Putting money into financial schemes", "Finance"),
            TechnicalTerm("Inflation", "பணவீக்கம்", "A general increase in prices", "Finance")
        )
    }
    
    var selectedCategory by remember { mutableStateOf("All") }
    val categories = listOf("All", "Computer Science", "Science", "Medical", "Finance")
    
    val filteredTerms = if (selectedCategory == "All") terms else terms.filter { it.category == selectedCategory }
    
    Scaffold(
        topBar = {
            AppTopBar(title = "Technical Dictionary", onBackClick = onBackClick)
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Category filter chips
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                categories.forEachIndexed { index, category ->
                    SegmentedButton(
                        selected = category == selectedCategory,
                        onClick = { selectedCategory = category },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = categories.size)
                    ) {
                        Text(
                            text = if (category == "Computer Science") "CS" else if (category == "All") "All" else category.take(3),
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }
            
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredTerms) { term ->
                    TechnicalTermCard(term = term)
                }
            }
        }
    }
}

@Composable
private fun TechnicalTermCard(term: TechnicalTerm) {
    val icon: ImageVector = when (term.category) {
        "Computer Science" -> Icons.Outlined.Computer
        "Science" -> Icons.Outlined.Science
        "Medical" -> Icons.Outlined.MedicalServices
        "Finance" -> Icons.Outlined.AccountBalance
        else -> Icons.Outlined.Science
    }
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
            
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = term.english,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = term.tamil,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = term.definition,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                AssistChip(
                    onClick = { },
                    label = { Text(term.category) }
                )
            }
        }
    }
}
