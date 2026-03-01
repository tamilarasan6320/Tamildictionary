package vibame.tamildictionary.com.domain.model

data class Word(
    val id: String,
    val english: String,
    val tamil: String,
    val pronunciation: String = "",
    val partOfSpeech: String = "",
    val meanings: List<String> = emptyList(),
    val examples: List<String> = emptyList(),
    val synonyms: List<String> = emptyList(),
    val antonyms: List<String> = emptyList(),
    val isFavorite: Boolean = false
)

data class DailyContent(
    val wordOfTheDay: Word?,
    val quoteOfTheDay: Quote?,
    val articleOfTheDay: Article?
)

data class Quote(
    val id: String,
    val text: String,
    val tamilText: String,
    val author: String,
    val authorTamil: String
)

data class Article(
    val id: String,
    val title: String,
    val titleTamil: String,
    val summary: String,
    val content: String,
    val category: String,
    val imageUrl: String? = null
)

data class GrammarTopic(
    val id: String,
    val title: String,
    val titleTamil: String,
    val description: String,
    val content: String,
    val examples: List<String> = emptyList()
)

data class Phrase(
    val id: String,
    val english: String,
    val tamil: String,
    val meaning: String,
    val usage: String,
    val category: String
)

data class Conversation(
    val id: String,
    val title: String,
    val titleTamil: String,
    val scenario: String,
    val dialogues: List<Dialogue> = emptyList()
)

data class Dialogue(
    val speaker: String,
    val english: String,
    val tamil: String
)

data class Story(
    val id: String,
    val title: String,
    val titleTamil: String,
    val content: String,
    val contentTamil: String,
    val moral: String = "",
    val category: String
)

data class Thirukkural(
    val id: String,
    val number: Int,
    val kural: String,
    val meaning: String,
    val englishMeaning: String,
    val chapter: String,
    val section: String
)

data class Proverb(
    val id: String,
    val tamil: String,
    val english: String,
    val meaning: String
)

data class Abbreviation(
    val id: String,
    val short: String,
    val full: String,
    val meaning: String,
    val category: String
)

data class LetterTemplate(
    val id: String,
    val title: String,
    val titleTamil: String,
    val category: String,
    val content: String,
    val contentTamil: String
)

data class CategoryItem(
    val id: String,
    val name: String,
    val nameTamil: String,
    val iconName: String,
    val itemCount: Int = 0
)

data class ScientificName(
    val id: String,
    val commonName: String,
    val tamilName: String,
    val scientificName: String,
    val category: String
)

data class Invention(
    val id: String,
    val invention: String,
    val inventionTamil: String,
    val inventor: String,
    val inventorTamil: String,
    val year: String,
    val description: String
)

data class SearchSuggestion(
    val word: String,
    val type: SuggestionType
)

enum class SuggestionType {
    RECENT, SUGGESTION, POPULAR
}
