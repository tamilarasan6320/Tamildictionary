package vibame.tamildictionary.com.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import vibame.tamildictionary.com.data.repository.DictionaryRepository
import vibame.tamildictionary.com.data.repository.RepositoryProvider
import vibame.tamildictionary.com.domain.model.Word

data class WordDetailUiState(
    val isLoading: Boolean = true,
    val word: Word? = null,
    val error: String? = null
)

class WordDetailViewModel(
    private val repository: DictionaryRepository = RepositoryProvider.dictionaryRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(WordDetailUiState())
    val uiState: StateFlow<WordDetailUiState> = _uiState.asStateFlow()
    
    fun loadWord(wordId: String) {
        viewModelScope.launch {
            repository.addToHistory(wordId)
        }
        
        repository.getWord(wordId)
            .onEach { word ->
                _uiState.update { 
                    it.copy(
                        isLoading = false,
                        word = word,
                        error = if (word == null) "Word not found" else null
                    ) 
                }
            }
            .launchIn(viewModelScope)
    }
    
    fun toggleFavorite() {
        val wordId = _uiState.value.word?.id ?: return
        viewModelScope.launch {
            repository.toggleFavorite(wordId)
        }
    }
}
