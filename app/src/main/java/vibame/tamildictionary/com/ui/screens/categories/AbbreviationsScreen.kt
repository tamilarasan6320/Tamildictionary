package vibame.tamildictionary.com.ui.screens.categories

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
import vibame.tamildictionary.com.domain.model.Abbreviation
import vibame.tamildictionary.com.ui.components.*

class AbbreviationsViewModel(
    private val repository: ContentRepository = FakeContentRepository()
) : ViewModel() {
    private val _abbreviations = MutableStateFlow<List<Abbreviation>>(emptyList())
    val abbreviations: StateFlow<List<Abbreviation>> = _abbreviations.asStateFlow()
    
    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()
    
    val categories: StateFlow<List<String>> = _abbreviations.map { list ->
        listOf("All") + list.map { it.category }.distinct()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), listOf("All"))
    
    val filteredAbbreviations: StateFlow<List<Abbreviation>> = combine(_abbreviations, _selectedCategory) { abbrs, category ->
        if (category == "All") abbrs else abbrs.filter { it.category == category }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    
    init {
        repository.getAbbreviations()
            .onEach { _abbreviations.value = it }
            .launchIn(viewModelScope)
    }
    
    fun selectCategory(category: String) {
        _selectedCategory.value = category
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AbbreviationsScreen(
    onBackClick: () -> Unit,
    viewModel: AbbreviationsViewModel = viewModel()
) {
    val abbreviations by viewModel.filteredAbbreviations.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    
    Scaffold(
        topBar = {
            AppTopBar(title = "Abbreviations", onBackClick = onBackClick)
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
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
                items(abbreviations) { abbreviation ->
                    AbbreviationCard(abbreviation = abbreviation)
                }
            }
        }
    }
}

@Composable
private fun AbbreviationCard(abbreviation: Abbreviation) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = abbreviation.short,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                AssistChip(
                    onClick = { },
                    label = { Text(abbreviation.category) }
                )
            }
            
            Text(
                text = abbreviation.full,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )
            
            Text(
                text = abbreviation.meaning,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
