package vibame.tamildictionary.com.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

data class UserPreferencesData(
    val dailyWordNotification: Boolean = true,
    val dailyQuoteNotification: Boolean = false,
    val grammarTipNotification: Boolean = false
)

class UserPreferencesRepository(
    private val dataStore: DataStore<Preferences>
) {
    private object PreferencesKeys {
        val DAILY_WORD_NOTIFICATION = booleanPreferencesKey("daily_word_notification")
        val DAILY_QUOTE_NOTIFICATION = booleanPreferencesKey("daily_quote_notification")
        val GRAMMAR_TIP_NOTIFICATION = booleanPreferencesKey("grammar_tip_notification")
    }
    
    val userPreferences: Flow<UserPreferencesData> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            UserPreferencesData(
                dailyWordNotification = preferences[PreferencesKeys.DAILY_WORD_NOTIFICATION] ?: true,
                dailyQuoteNotification = preferences[PreferencesKeys.DAILY_QUOTE_NOTIFICATION] ?: false,
                grammarTipNotification = preferences[PreferencesKeys.GRAMMAR_TIP_NOTIFICATION] ?: false
            )
        }
    
    suspend fun updateDailyWordNotification(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.DAILY_WORD_NOTIFICATION] = enabled
        }
    }
    
    suspend fun updateDailyQuoteNotification(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.DAILY_QUOTE_NOTIFICATION] = enabled
        }
    }
    
    suspend fun updateGrammarTipNotification(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.GRAMMAR_TIP_NOTIFICATION] = enabled
        }
    }
}
