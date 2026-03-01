package vibame.tamildictionary.com.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.update
import vibame.tamildictionary.com.BuildConfig
import vibame.tamildictionary.com.domain.model.*
import java.net.URLDecoder
import java.net.URLEncoder

class FakeDictionaryRepository : DictionaryRepository {
    private val favorites = MutableStateFlow(setOf<String>())
    private val history = MutableStateFlow(listOf<String>())
    private val cachedWords = MutableStateFlow<Map<String, Word>>(emptyMap())

    override fun searchWords(query: String): Flow<List<Word>> = flow {
        val normalizedQuery = query.trim()
        if (normalizedQuery.isBlank() || !normalizedQuery.isSingleToken()) {
            emit(emptyList())
            return@flow
        }

        val localMatches = AppContextProvider.getOrNull()
            ?.let { DictionaryDbDataSource.searchWords(it, normalizedQuery, limit = 120) }
            .orEmpty()

        if (localMatches.isNotEmpty()) {
            localMatches.forEach(::cacheWord)
            emit(localMatches.map { it.copy(isFavorite = favorites.value.contains(it.id)) })
            return@flow
        }

        val word = fetchRemoteTranslatedWord(normalizedQuery)
        if (word != null) {
            cacheWord(word)
            emit(listOf(word.copy(isFavorite = favorites.value.contains(word.id))))
        } else {
            emit(emptyList())
        }
    }

    override fun getWord(id: String): Flow<Word?> = combine(favorites, cachedWords) { favs, _ ->
        resolveWordById(id)?.copy(isFavorite = favs.contains(id))
    }

    override fun getSuggestions(query: String): Flow<List<SearchSuggestion>> = flow {
        val normalizedQuery = query.trim()
        val suggestions = mutableListOf<SearchSuggestion>()

        // Add recent searches first
        history.value.take(3).forEach { wordId ->
            resolveWordById(wordId)?.let {
                if (normalizedQuery.isBlank() ||
                    it.english.startsWith(normalizedQuery, ignoreCase = true) ||
                    it.tamil.startsWith(normalizedQuery)
                ) {
                    suggestions.add(SearchSuggestion(it.english, SuggestionType.RECENT))
                }
            }
        }

        if (normalizedQuery.isNotBlank() && normalizedQuery.isSingleToken()) {
            val localSuggestions = AppContextProvider.getOrNull()
                ?.let { DictionaryDbDataSource.getSuggestions(it, normalizedQuery, limit = 8) }
                .orEmpty()

            if (localSuggestions.isNotEmpty()) {
                localSuggestions.forEach { suggestions.add(SearchSuggestion(it, SuggestionType.SUGGESTION)) }
            } else {
                suggestions.add(SearchSuggestion(normalizedQuery, SuggestionType.SUGGESTION))
            }
        }

        emit(suggestions.distinctBy { it.word })
    }

    override fun getRecentSearches(): Flow<List<Word>> = combine(history, favorites, cachedWords) { ids, favs, _ ->
        ids.mapNotNull { id ->
            resolveWordById(id)?.copy(isFavorite = favs.contains(id))
        }
    }

    override fun getRandomWords(limit: Int): Flow<List<Word>> = flow {
        val safeLimit = limit.coerceIn(1, 50)
        val fromDb = AppContextProvider.getOrNull()
            ?.let { DictionaryDbDataSource.getRandomWords(it, safeLimit) }
            .orEmpty()

        if (fromDb.isNotEmpty()) {
            fromDb.forEach(::cacheWord)
            emit(fromDb.map { it.copy(isFavorite = favorites.value.contains(it.id)) })
            return@flow
        }

        val fromCache = cachedWords.value.values.shuffled().take(safeLimit)
        emit(fromCache.map { it.copy(isFavorite = favorites.value.contains(it.id)) })
    }

    override fun getFavorites(): Flow<List<Word>> = combine(favorites, cachedWords) { favIds, _ ->
        favIds.mapNotNull { id ->
            resolveWordById(id)?.copy(isFavorite = true)
        }
    }

    override fun getWordOfTheDay(): Flow<Word?> = combine(favorites, history, cachedWords) { favs, historyIds, _ ->
        val candidateId = favs.firstOrNull() ?: historyIds.firstOrNull() ?: return@combine null
        resolveWordById(candidateId)?.copy(isFavorite = favs.contains(candidateId))
    }

    override suspend fun toggleFavorite(wordId: String) {
        favorites.value = if (favorites.value.contains(wordId)) {
            favorites.value - wordId
        } else {
            favorites.value + wordId
        }
    }

    override suspend fun addToHistory(wordId: String) {
        if (resolveWordById(wordId) == null) return
        history.value = (listOf(wordId) + history.value.filter { it != wordId }).take(20)
    }

    companion object {
        private const val LOCAL_WORD_ID_PREFIX = "db:"
        private const val REMOTE_WORD_ID_PREFIX = "remote:"
    }

    private suspend fun fetchRemoteTranslatedWord(query: String): Word? {
        if (BuildConfig.GOOGLE_TRANSLATE_API_KEY.isBlank() || !query.isSingleToken()) return null

        val isTamilInput = query.containsTamilCharacters()
        val translated = if (isTamilInput) {
            GoogleTranslateRemoteDataSource.translate(
                text = query,
                sourceLanguage = "ta",
                targetLanguage = "en",
                apiKey = BuildConfig.GOOGLE_TRANSLATE_API_KEY
            )
        } else {
            GoogleTranslateRemoteDataSource.translate(
                text = query,
                sourceLanguage = "en",
                targetLanguage = "ta",
                apiKey = BuildConfig.GOOGLE_TRANSLATE_API_KEY
            )
        }

        val english = (if (isTamilInput) translated else query)?.trim().orEmpty()
        val tamil = (if (isTamilInput) query else translated)?.trim().orEmpty()
        if (english.isBlank() || tamil.isBlank() || !english.isSingleToken()) return null

        val id = createRemoteWordId(english = english, tamil = tamil)
        return Word(
            id = id,
            english = english,
            tamil = tamil,
            pronunciation = english,
            partOfSpeech = "translated",
            meanings = listOf(tamil),
            examples = listOf("$english means $tamil."),
            synonyms = listOf("Not available"),
            antonyms = listOf("Not available")
        )
    }

    private fun resolveWordById(wordId: String): Word? {
        cachedWords.value[wordId]?.let { return it }
        parseLocalWordId(wordId)?.let { parsed ->
            cacheWord(parsed)
            return parsed
        }
        return parseRemoteWordId(wordId)?.also { parsed ->
            cacheWord(parsed)
        }
    }

    private fun cacheWord(word: Word) {
        cachedWords.update { current ->
            current + (word.id to word.copy(isFavorite = false))
        }
    }

    private fun createRemoteWordId(english: String, tamil: String): String {
        val encodedEnglish = URLEncoder.encode(english, Charsets.UTF_8.name())
        val encodedTamil = URLEncoder.encode(tamil, Charsets.UTF_8.name())
        return "$REMOTE_WORD_ID_PREFIX$encodedEnglish:$encodedTamil"
    }

    private fun parseLocalWordId(wordId: String): Word? {
        if (!wordId.startsWith(LOCAL_WORD_ID_PREFIX)) return null
        val localId = wordId.removePrefix(LOCAL_WORD_ID_PREFIX).toIntOrNull() ?: return null
        val context = AppContextProvider.getOrNull() ?: return null
        return DictionaryDbDataSource.getWordByLocalId(context, localId)
    }

    private fun parseRemoteWordId(wordId: String): Word? {
        if (!wordId.startsWith(REMOTE_WORD_ID_PREFIX)) return null

        val payload = wordId.removePrefix(REMOTE_WORD_ID_PREFIX)
        val encodedParts = payload.split(":", limit = 2)
        if (encodedParts.size != 2) return null

        val english = runCatching {
            URLDecoder.decode(encodedParts[0], Charsets.UTF_8.name())
        }.getOrNull().orEmpty()
        val tamil = runCatching {
            URLDecoder.decode(encodedParts[1], Charsets.UTF_8.name())
        }.getOrNull().orEmpty()

        if (english.isBlank() || tamil.isBlank() || !english.isSingleToken()) return null

        return Word(
            id = wordId,
            english = english,
            tamil = tamil,
            pronunciation = english,
            partOfSpeech = "translated",
            meanings = listOf(tamil),
            examples = listOf("$english means $tamil."),
            synonyms = listOf("Not available"),
            antonyms = listOf("Not available")
        )
    }

    private fun String.containsTamilCharacters(): Boolean {
        return any { character -> character in '\u0B80'..'\u0BFF' }
    }

    private fun String.isSingleToken(): Boolean {
        return isNotBlank() && none { it.isWhitespace() }
    }
}
