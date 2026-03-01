package vibame.tamildictionary.com.ui.screens.tools

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import vibame.tamildictionary.com.ui.components.*
import kotlin.random.Random

data class WordSearchPuzzle(
    val grid: List<List<Char>>,
    val words: List<String>,
    val size: Int = 8
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WordSearchGameScreen(
    onBackClick: () -> Unit
) {
    var score by remember { mutableIntStateOf(0) }
    var foundWords by remember { mutableStateOf(setOf<String>()) }
    var selectedCells by remember { mutableStateOf(setOf<Pair<Int, Int>>()) }
    var currentWord by remember { mutableStateOf("") }
    
    val puzzle = remember {
        // Simple demo grid
        val words = listOf("CAT", "DOG", "SUN", "RUN", "FUN")
        val grid = listOf(
            listOf('C', 'A', 'T', 'B', 'D', 'O', 'G', 'X'),
            listOf('R', 'S', 'U', 'N', 'K', 'P', 'Q', 'Y'),
            listOf('F', 'U', 'N', 'L', 'M', 'R', 'U', 'N'),
            listOf('A', 'B', 'C', 'D', 'E', 'F', 'G', 'H'),
            listOf('I', 'J', 'K', 'L', 'M', 'N', 'O', 'P'),
            listOf('Q', 'R', 'S', 'T', 'U', 'V', 'W', 'X'),
            listOf('Y', 'Z', 'A', 'B', 'C', 'D', 'E', 'F'),
            listOf('G', 'H', 'I', 'J', 'K', 'L', 'M', 'N')
        )
        WordSearchPuzzle(grid, words)
    }
    
    Scaffold(
        topBar = {
            AppTopBar(
                title = "Word Search Game",
                onBackClick = onBackClick,
                actions = {
                    Text(
                        text = "Score: $score",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(end = 16.dp)
                    )
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Words to find
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Find these words:",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        puzzle.words.forEach { word ->
                            val isFound = foundWords.contains(word)
                            SuggestionChip(
                                onClick = { },
                                label = {
                                    Text(
                                        text = word,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            textDecoration = if (isFound) 
                                                androidx.compose.ui.text.style.TextDecoration.LineThrough 
                                            else 
                                                null
                                        )
                                    )
                                },
                                icon = if (isFound) {
                                    {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp),
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                } else null
                            )
                        }
                    }
                }
            }
            
            // Current selection
            if (currentWord.isNotEmpty()) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Text(
                        text = "Selected: $currentWord",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }
            
            // Game grid
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
            ) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(8),
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(64) { index ->
                        val row = index / 8
                        val col = index % 8
                        val char = puzzle.grid[row][col]
                        val isSelected = selectedCells.contains(row to col)
                        
                        GridCell(
                            char = char,
                            isSelected = isSelected,
                            onClick = {
                                val cell = row to col
                                if (selectedCells.contains(cell)) {
                                    selectedCells = selectedCells - cell
                                    currentWord = buildWordFromSelection(selectedCells, puzzle.grid)
                                } else {
                                    selectedCells = selectedCells + cell
                                    currentWord = buildWordFromSelection(selectedCells, puzzle.grid)
                                    
                                    // Check if word is found
                                    if (puzzle.words.contains(currentWord) && !foundWords.contains(currentWord)) {
                                        foundWords = foundWords + currentWord
                                        score += currentWord.length * 10
                                        selectedCells = emptySet()
                                        currentWord = ""
                                    }
                                }
                            }
                        )
                    }
                }
            }
            
            // Controls
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        selectedCells = emptySet()
                        currentWord = ""
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.Clear,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Clear")
                }
                
                Button(
                    onClick = {
                        // Reset game
                        score = 0
                        foundWords = emptySet()
                        selectedCells = emptySet()
                        currentWord = ""
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("New Game")
                }
            }
            
            // Win message
            AnimatedVisibility(
                visible = foundWords.size == puzzle.words.size
            ) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Filled.EmojiEvents,
                            contentDescription = null,
                            modifier = Modifier.size(48.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Congratulations!",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "You found all words!",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GridCell(
    char: Char,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(4.dp))
            .clickable(onClick = onClick),
        color = if (isSelected) 
            MaterialTheme.colorScheme.primaryContainer 
        else 
            MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(4.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = char.toString(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                color = if (isSelected) 
                    MaterialTheme.colorScheme.primary 
                else 
                    MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun buildWordFromSelection(
    selectedCells: Set<Pair<Int, Int>>,
    grid: List<List<Char>>
): String {
    return selectedCells.sortedWith(compareBy({ it.first }, { it.second }))
        .map { (row, col) -> grid[row][col] }
        .joinToString("")
}
