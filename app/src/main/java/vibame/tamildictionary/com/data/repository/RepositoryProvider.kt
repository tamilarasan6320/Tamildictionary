package vibame.tamildictionary.com.data.repository

object RepositoryProvider {
    val dictionaryRepository: DictionaryRepository by lazy { FakeDictionaryRepository() }
    val contentRepository: ContentRepository by lazy { FakeContentRepository() }
}
