package vibame.tamildictionary.com.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import vibame.tamildictionary.com.data.repository.ContentRepository
import vibame.tamildictionary.com.data.repository.DictionaryRepository
import vibame.tamildictionary.com.data.repository.RepositoryProvider
import vibame.tamildictionary.com.domain.model.Quote
import vibame.tamildictionary.com.domain.model.Word

data class HomeUiState(
    val isLoading: Boolean = true,
    val isRandomLoading: Boolean = false,
    val wordOfTheDay: Word? = null,
    val quoteOfTheDay: Quote? = null,
    val recentWords: List<Word> = emptyList(),
    val randomWords: List<Word> = emptyList(),
    val favoriteCount: Int = 0,
    val error: String? = null
)

class HomeViewModel(
    private val dictionaryRepository: DictionaryRepository = RepositoryProvider.dictionaryRepository,
    private val contentRepository: ContentRepository = RepositoryProvider.contentRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()
    
    init {
        loadHomeData()
    }
    
    private fun loadHomeData() {
        // Load word of the day
        dictionaryRepository.getWordOfTheDay()
            .onEach { word ->
                _uiState.update { it.copy(wordOfTheDay = word, isLoading = false) }
            }
            .launchIn(viewModelScope)
        
        // Load quote of the day
        contentRepository.getQuoteOfTheDay()
            .onEach { quote ->
                _uiState.update { it.copy(quoteOfTheDay = quote) }
            }
            .launchIn(viewModelScope)
        
        // Load recent searches
        dictionaryRepository.getRecentSearches()
            .onEach { words ->
                _uiState.update { it.copy(recentWords = words.take(5)) }
            }
            .launchIn(viewModelScope)
        
        // Load favorites count
        dictionaryRepository.getFavorites()
            .onEach { favorites ->
                _uiState.update { it.copy(favoriteCount = favorites.size) }
            }
            .launchIn(viewModelScope)
    }
    
    fun refresh() {
        _uiState.update { it.copy(isLoading = true) }
        loadHomeData()
    }

    fun loadRandomWords(limit: Int = 8) {
        viewModelScope.launch {
            _uiState.update { it.copy(isRandomLoading = true) }
            dictionaryRepository.getRandomWords(limit)
                .take(1)
                .collect { words ->
                    _uiState.update {
                        it.copy(
                            randomWords = words,
                            isRandomLoading = false
                        )
                    }
                }
        }
    }
}
