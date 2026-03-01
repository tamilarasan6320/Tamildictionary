package vibame.tamildictionary.com.data.repository

import android.text.Html
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

object GoogleTranslateRemoteDataSource {
    private const val BASE_URL = "https://translation.googleapis.com/language/translate/v2"

    suspend fun translate(
        text: String,
        sourceLanguage: String?,
        targetLanguage: String,
        apiKey: String
    ): String? = withContext(Dispatchers.IO) {
        if (apiKey.isBlank() || text.isBlank()) return@withContext null

        val encodedKey = URLEncoder.encode(apiKey, Charsets.UTF_8.name())
        val encodedText = URLEncoder.encode(text, Charsets.UTF_8.name())
        val encodedTarget = URLEncoder.encode(targetLanguage, Charsets.UTF_8.name())
        val sourceParam = sourceLanguage
            ?.takeIf { it.isNotBlank() }
            ?.let { "&source=${URLEncoder.encode(it, Charsets.UTF_8.name())}" }
            .orEmpty()

        val requestUrl = "$BASE_URL?key=$encodedKey&q=$encodedText&target=$encodedTarget$sourceParam&format=text"
        val connection = (URL(requestUrl).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 8000
            readTimeout = 8000
        }

        try {
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
                ?: return@withContext null

            val response = stream.bufferedReader().use { it.readText() }
            if (code !in 200..299) return@withContext null

            parseTranslatedText(response).takeIf { it.isNotBlank() }
        } catch (_: Exception) {
            null
        } finally {
            connection.disconnect()
        }
    }

    private fun parseTranslatedText(response: String): String {
        val translatedRaw = JSONObject(response)
            .optJSONObject("data")
            ?.optJSONArray("translations")
            ?.optJSONObject(0)
            ?.optString("translatedText")
            .orEmpty()

        return Html.fromHtml(translatedRaw, Html.FROM_HTML_MODE_LEGACY).toString().trim()
    }
}
