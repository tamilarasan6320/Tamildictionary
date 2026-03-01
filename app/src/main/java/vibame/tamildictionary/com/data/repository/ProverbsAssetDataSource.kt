package vibame.tamildictionary.com.data.repository

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import vibame.tamildictionary.com.domain.model.Proverb

object ProverbsAssetDataSource {
    private const val PROVERBS_FILE_NAME = "proverbs_500.json"

    fun loadProverbs(context: Context): List<Proverb> {
        return runCatching {
            context.assets.open(PROVERBS_FILE_NAME).bufferedReader().use { reader ->
                parseProverbs(reader.readText())
            }
        }.getOrDefault(emptyList())
    }

    private fun parseProverbs(json: String): List<Proverb> {
        val array = JSONArray(json)
        val proverbs = mutableListOf<Proverb>()

        for (index in 0 until array.length()) {
            val item = array.optJSONObject(index) ?: continue
            val proverb = item.toProverb()
            if (proverb.tamil.isNotBlank() && proverb.english.isNotBlank()) {
                proverbs.add(proverb)
            }
        }

        return proverbs
    }

    private fun JSONObject.toProverb(): Proverb {
        return Proverb(
            id = optString("id"),
            tamil = optString("tamil"),
            english = optString("english"),
            meaning = optString("meaning")
        )
    }
}
