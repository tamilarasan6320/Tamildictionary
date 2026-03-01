# Data Integration Guide

This document outlines how to integrate real dictionary data when it becomes available.

## Current Architecture

The app uses a clean architecture with repository interfaces:
- `DictionaryRepository` - For words, search, favorites, history
- `ContentRepository` - For content like grammar, phrases, stories, etc.

Currently implemented with `FakeDictionaryRepository` and `FakeContentRepository` returning demo data.

## Integration Steps

### 1. Add Room Database Dependencies

In `gradle/libs.versions.toml`:
```toml
[versions]
room = "2.6.1"

[libraries]
androidx-room-runtime = { group = "androidx.room", name = "room-runtime", version.ref = "room" }
androidx-room-ktx = { group = "androidx.room", name = "room-ktx", version.ref = "room" }
androidx-room-compiler = { group = "androidx.room", name = "room-compiler", version.ref = "room" }

[plugins]
ksp = { id = "com.google.devtools.ksp", version = "2.0.0-1.0.21" }
```

In `app/build.gradle.kts`:
```kotlin
plugins {
    alias(libs.plugins.ksp)
}

dependencies {
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
}
```

### 2. Create Room Entities

```kotlin
// data/local/entity/WordEntity.kt
@Entity(tableName = "words")
@Fts4(contentEntity = WordEntity::class) // For full-text search
data class WordEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "english") val english: String,
    @ColumnInfo(name = "tamil") val tamil: String,
    @ColumnInfo(name = "pronunciation") val pronunciation: String,
    @ColumnInfo(name = "part_of_speech") val partOfSpeech: String,
    @ColumnInfo(name = "meanings") val meanings: String, // JSON array
    @ColumnInfo(name = "examples") val examples: String, // JSON array
    @ColumnInfo(name = "synonyms") val synonyms: String, // JSON array
    @ColumnInfo(name = "antonyms") val antonyms: String  // JSON array
)

// FTS table for fast search
@Entity(tableName = "words_fts")
@Fts4(contentEntity = WordEntity::class)
data class WordFtsEntity(
    @ColumnInfo(name = "english") val english: String,
    @ColumnInfo(name = "tamil") val tamil: String
)
```

### 3. Create DAOs

```kotlin
// data/local/dao/WordDao.kt
@Dao
interface WordDao {
    @Query("SELECT * FROM words WHERE id = :id")
    fun getWord(id: String): Flow<WordEntity?>
    
    @Query("""
        SELECT words.* FROM words
        JOIN words_fts ON words.id = words_fts.rowid
        WHERE words_fts MATCH :query
    """)
    fun searchWords(query: String): Flow<List<WordEntity>>
    
    @Query("SELECT * FROM words ORDER BY english ASC LIMIT :limit")
    fun getAllWords(limit: Int = 100): Flow<List<WordEntity>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWords(words: List<WordEntity>)
}
```

### 4. Create Database

```kotlin
// data/local/AppDatabase.kt
@Database(
    entities = [WordEntity::class, WordFtsEntity::class, FavoriteEntity::class, HistoryEntity::class],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun wordDao(): WordDao
    abstract fun favoriteDao(): FavoriteDao
    abstract fun historyDao(): HistoryDao
    
    companion object {
        @Volatile private var instance: AppDatabase? = null
        
        fun getInstance(context: Context): AppDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "tamil_dictionary.db"
                )
                .createFromAsset("database/dictionary.db") // Pre-populated DB
                .build()
                .also { instance = it }
            }
        }
    }
}
```

### 5. Implement Real Repository

```kotlin
// data/repository/RoomDictionaryRepository.kt
class RoomDictionaryRepository(
    private val wordDao: WordDao,
    private val favoriteDao: FavoriteDao,
    private val historyDao: HistoryDao
) : DictionaryRepository {
    
    override fun searchWords(query: String): Flow<List<Word>> {
        return wordDao.searchWords("$query*").map { entities ->
            entities.map { it.toDomain() }
        }
    }
    
    override fun getWord(id: String): Flow<Word?> {
        return wordDao.getWord(id).map { it?.toDomain() }
    }
    
    // ... implement other methods
}
```

### 6. Data Import Options

#### Option A: Pre-populated SQLite database
1. Prepare dictionary.db file with all data
2. Place in `app/src/main/assets/database/dictionary.db`
3. Use `createFromAsset()` in Room builder

#### Option B: Import from JSON/CSV at first launch
```kotlin
// DataImporter.kt
class DataImporter(
    private val context: Context,
    private val database: AppDatabase
) {
    suspend fun importIfNeeded() {
        val prefs = context.getSharedPreferences("app", Context.MODE_PRIVATE)
        if (!prefs.getBoolean("data_imported", false)) {
            importFromAssets()
            prefs.edit().putBoolean("data_imported", true).apply()
        }
    }
    
    private suspend fun importFromAssets() {
        // Read JSON from assets
        val json = context.assets.open("dictionary.json").bufferedReader().use { it.readText() }
        val words = Gson().fromJson<List<WordEntity>>(json, ...)
        database.wordDao().insertWords(words)
    }
}
```

### 7. Dependency Injection

Consider adding Hilt for DI:

```kotlin
// di/AppModule.kt
@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return AppDatabase.getInstance(context)
    }
    
    @Provides
    fun provideDictionaryRepository(database: AppDatabase): DictionaryRepository {
        return RoomDictionaryRepository(
            database.wordDao(),
            database.favoriteDao(),
            database.historyDao()
        )
    }
}
```

## Content Data Structure

### Expected JSON format for dictionary data:
```json
{
  "words": [
    {
      "id": "1",
      "english": "Hello",
      "tamil": "வணக்கம்",
      "pronunciation": "Vaṇakkam",
      "partOfSpeech": "interjection",
      "meanings": ["A greeting", "An expression of goodwill"],
      "examples": ["Hello, how are you?"],
      "synonyms": ["Hi", "Hey"],
      "antonyms": ["Goodbye"]
    }
  ]
}
```

### Thirukkural data:
```json
{
  "kurals": [
    {
      "number": 1,
      "kural": "அகர முதல எழுத்தெல்லாம்...",
      "meaning": "Tamil meaning...",
      "englishMeaning": "English meaning...",
      "chapter": "கடவுள் வாழ்த்து",
      "section": "அறத்துப்பால்"
    }
  ]
}
```

## Notification Scheduler

For daily word/quote notifications, use WorkManager:

```kotlin
// workers/DailyWordWorker.kt
class DailyWordWorker(
    context: Context,
    params: WorkerParameters,
    private val repository: DictionaryRepository
) : CoroutineWorker(context, params) {
    
    override suspend fun doWork(): Result {
        val word = repository.getWordOfTheDay().first()
        word?.let { showNotification(it) }
        return Result.success()
    }
}

// Schedule in Application class
class DictionaryApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        scheduleDailyNotifications()
    }
    
    private fun scheduleDailyNotifications() {
        val dailyWorkRequest = PeriodicWorkRequestBuilder<DailyWordWorker>(
            1, TimeUnit.DAYS
        )
        .setInitialDelay(calculateDelayUntil8AM(), TimeUnit.MILLISECONDS)
        .build()
        
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "daily_word",
            ExistingPeriodicWorkPolicy.KEEP,
            dailyWorkRequest
        )
    }
}
```

## Testing

The repository interface pattern allows easy testing:

```kotlin
// Test with fake repository
@Test
fun searchReturnsMatchingWords() = runTest {
    val fakeRepo = FakeDictionaryRepository()
    val viewModel = SearchViewModel(fakeRepo)
    
    viewModel.onQueryChange("hello")
    viewModel.performSearch()
    
    val results = viewModel.uiState.value.results
    assertTrue(results.any { it.english.contains("Hello", ignoreCase = true) })
}
```

## Migration Checklist

- [ ] Add Room dependencies
- [ ] Create entity classes for all data types
- [ ] Create DAO interfaces
- [ ] Create database class
- [ ] Implement real repository classes
- [ ] Prepare and import dictionary data
- [ ] Update ViewModels to use real repositories (via DI)
- [ ] Add WorkManager for notifications
- [ ] Test offline functionality
- [ ] Handle database migrations for future updates
