package vibame.tamildictionary.com.ui.screens.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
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

data class FavoritesUiState(
    val isLoading: Boolean = true,
    val favorites: List<Word> = emptyList()
)

class FavoritesViewModel(
    private val repository: DictionaryRepository = RepositoryProvider.dictionaryRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(FavoritesUiState())
    val uiState: StateFlow<FavoritesUiState> = _uiState.asStateFlow()
    
    init {
        repository.getFavorites()
            .onEach { favorites ->
                _uiState.update { it.copy(isLoading = false, favorites = favorites) }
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
fun FavoritesScreen(
    onBackClick: () -> Unit,
    onWordClick: (String) -> Unit,
    viewModel: FavoritesViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    
    Scaffold(
        topBar = {
            AppTopBar(
                title = "Favorites",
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
                uiState.favorites.isEmpty() -> {
                    EmptyState(
                        icon = Icons.Outlined.FavoriteBorder,
                        title = "No favorites yet",
                        subtitle = "Save words you want to remember"
                    )
                }
                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(uiState.favorites, key = { it.id }) { word ->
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
