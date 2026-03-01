package vibame.tamildictionary.com.ui.screens.learn

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.flow.*
import vibame.tamildictionary.com.data.repository.ContentRepository
import vibame.tamildictionary.com.data.repository.FakeContentRepository
import vibame.tamildictionary.com.domain.model.Phrase
import vibame.tamildictionary.com.ui.components.*

class PhrasesViewModel(
    private val repository: ContentRepository = FakeContentRepository()
) : ViewModel() {
    private val _phrases = MutableStateFlow<List<Phrase>>(emptyList())
    val phrases: StateFlow<List<Phrase>> = _phrases.asStateFlow()
    
    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()
    
    val categories: StateFlow<List<String>> = _phrases.map { list ->
        listOf("All") + list.map { it.category }.distinct()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), listOf("All"))
    
    val filteredPhrases: StateFlow<List<Phrase>> = combine(_phrases, _selectedCategory) { phrases, category ->
        if (category == "All") phrases else phrases.filter { it.category == category }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    
    init {
        repository.getPhrases()
            .onEach { _phrases.value = it }
            .launchIn(viewModelScope)
    }
    
    fun selectCategory(category: String) {
        _selectedCategory.value = category
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhrasesScreen(
    onBackClick: () -> Unit,
    viewModel: PhrasesViewModel = viewModel()
) {
    val phrases by viewModel.filteredPhrases.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    
    Scaffold(
        topBar = {
            AppTopBar(title = "Phrases & Idioms", onBackClick = onBackClick)
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Category chips
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories) { category ->
                    FilterChip(
                        selected = category == selectedCategory,
                        onClick = { viewModel.selectCategory(category) },
                        label = { Text(category) }
                    )
                }
            }
            
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(phrases) { phrase ->
                    PhraseCard(phrase = phrase)
                }
            }
        }
    }
}

@Composable
private fun PhraseCard(phrase: Phrase) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = phrase.english,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = phrase.tamil,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.primary
            )
            HorizontalDivider()
            Text(
                text = "Meaning: ${phrase.meaning}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (phrase.usage.isNotEmpty()) {
                Text(
                    text = "Usage: ${phrase.usage}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            AssistChip(
                onClick = { },
                label = { Text(phrase.category) }
            )
        }
    }
}
