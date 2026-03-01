package vibame.tamildictionary.com.ui.screens.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import vibame.tamildictionary.com.data.repository.DictionaryRepository
import vibame.tamildictionary.com.data.repository.RepositoryProvider
import vibame.tamildictionary.com.domain.model.Word
import vibame.tamildictionary.com.ui.components.*

data class HistoryUiState(
    val isLoading: Boolean = true,
    val history: List<Word> = emptyList()
)

class HistoryViewModel(
    private val repository: DictionaryRepository = RepositoryProvider.dictionaryRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(HistoryUiState())
    val uiState: StateFlow<HistoryUiState> = _uiState.asStateFlow()
    
    init {
        repository.getRecentSearches()
            .onEach { history ->
                _uiState.update { it.copy(isLoading = false, history = history) }
            }
            .launchIn(viewModelScope)
    }
    
    fun toggleFavorite(wordId: String) {
        viewModelScope.launch {
            repository.toggleFavorite(wordId)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    onBackClick: () -> Unit,
    onWordClick: (String) -> Unit,
    viewModel: HistoryViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    
    Scaffold(
        topBar = {
            AppTopBar(
                title = "Search History",
                onBackClick = onBackClick
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                uiState.isLoading -> LoadingIndicator()
                uiState.history.isEmpty() -> {
                    EmptyState(
                        icon = Icons.Outlined.History,
                        title = "No search history",
                        subtitle = "Your recent searches will appear here"
                    )
                }
                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(uiState.history, key = { it.id }) { word ->
                            WordListItem(
                                word = word,
                                onClick = { onWordClick(word.id) },
                                onFavoriteClick = { viewModel.toggleFavorite(word.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}
