package vibame.tamildictionary.com.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import vibame.tamildictionary.com.data.repository.DictionaryRepository
import vibame.tamildictionary.com.data.repository.RepositoryProvider
import vibame.tamildictionary.com.domain.model.Word

data class SearchUiState(
    val query: String = "",
    val isSearching: Boolean = false,
    val results: List<Word> = emptyList(),
    val recentSearches: List<Word> = emptyList(),
    val showResults: Boolean = false,
    val error: String? = null
)

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class SearchViewModel(
    private val repository: DictionaryRepository = RepositoryProvider.dictionaryRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()
    
    private val searchQuery = MutableStateFlow("")
    
    init {
        // Load recent searches initially
        repository.getRecentSearches()
            .onEach { recent ->
                _uiState.update { it.copy(recentSearches = recent) }
            }
            .launchIn(viewModelScope)

        // Debounced live search: typing directly updates result cards.
        searchQuery
            .debounce(300)
            .distinctUntilChanged()
            .onEach { query ->
                if (query.isBlank()) {
                    _uiState.update {
                        it.copy(
                            isSearching = false,
                            results = emptyList(),
                            showResults = false,
                            error = null
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            isSearching = true,
                            showResults = true,
                            error = null
                        )
                    }
                }
            }
            .filter { it.isNotBlank() }
            .flatMapLatest { query ->
                repository.searchWords(query)
            }
            .onEach { results ->
                _uiState.update {
                    it.copy(
                        results = results,
                        isSearching = false,
                        showResults = true
                    )
                }
            }
            .launchIn(viewModelScope)
    }
    
    fun onQueryChange(query: String) {
        _uiState.update { 
            it.copy(
                query = query,
                showResults = query.isNotBlank()
            ) 
        }
        searchQuery.value = query
    }
    
    fun performSearch() {
        val query = _uiState.value.query
        if (query.isBlank()) return
        
        viewModelScope.launch {
            _uiState.update { it.copy(isSearching = true, showResults = true) }
            
            repository.searchWords(query)
                .collect { results ->
                    _uiState.update { 
                        it.copy(
                            results = results,
                            isSearching = false,
                            showResults = true
                        ) 
                    }
                }
        }
    }
    
    fun onWordClick(wordId: String) {
        viewModelScope.launch {
            repository.addToHistory(wordId)
        }
    }
    
    fun toggleFavorite(wordId: String) {
        viewModelScope.launch {
            repository.toggleFavorite(wordId)
            // Refresh results
            if (_uiState.value.showResults) {
                performSearch()
            }
        }
    }
    
    fun clearSearch() {
        _uiState.update { 
            it.copy(
                query = "",
                results = emptyList(),
                showResults = false
            ) 
        }
        searchQuery.value = ""
    }
}
