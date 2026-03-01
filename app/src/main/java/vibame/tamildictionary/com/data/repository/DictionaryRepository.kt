package vibame.tamildictionary.com.data.repository

import kotlinx.coroutines.flow.Flow
import vibame.tamildictionary.com.domain.model.*

interface DictionaryRepository {
    fun searchWords(query: String): Flow<List<Word>>
    fun getWord(id: String): Flow<Word?>
    fun getSuggestions(query: String): Flow<List<SearchSuggestion>>
    fun getRandomWords(limit: Int = 10): Flow<List<Word>>
    fun getRecentSearches(): Flow<List<Word>>
    fun getFavorites(): Flow<List<Word>>
    fun getWordOfTheDay(): Flow<Word?>
    suspend fun toggleFavorite(wordId: String)
    suspend fun addToHistory(wordId: String)
}

interface ContentRepository {
    // Daily content
    fun getQuoteOfTheDay(): Flow<Quote?>
    fun getArticleOfTheDay(): Flow<Article?>
    
    // Grammar
    fun getGrammarTopics(): Flow<List<GrammarTopic>>
    fun getGrammarTopic(id: String): Flow<GrammarTopic?>
    
    // Phrases & Idioms
    fun getPhrases(): Flow<List<Phrase>>
    fun getPhrasesByCategory(category: String): Flow<List<Phrase>>
    
    // Conversations
    fun getConversations(): Flow<List<Conversation>>
    fun getConversation(id: String): Flow<Conversation?>
    
    // Stories
    fun getStories(): Flow<List<Story>>
    fun getStory(id: String): Flow<Story?>
    
    // Thirukkural
    fun getThirukkulals(): Flow<List<Thirukkural>>
    fun getThirukkural(id: String): Flow<Thirukkural?>
    fun getThirukkuralByChapter(chapter: String): Flow<List<Thirukkural>>
    
    // Proverbs
    fun getProverbs(): Flow<List<Proverb>>
    
    // Abbreviations
    fun getAbbreviations(): Flow<List<Abbreviation>>
    fun getAbbreviationsByCategory(category: String): Flow<List<Abbreviation>>
    
    // Letter Templates
    fun getLetterTemplates(): Flow<List<LetterTemplate>>
    fun getLetterTemplate(id: String): Flow<LetterTemplate?>
    
    // Categories
    fun getWordCategories(): Flow<List<CategoryItem>>
    fun getWordsByCategory(categoryId: String): Flow<List<Word>>
    
    // Scientific names
    fun getScientificNames(): Flow<List<ScientificName>>
    
    // Inventions
    fun getInventions(): Flow<List<Invention>>
}
