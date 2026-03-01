package vibame.tamildictionary.com.data.repository

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import vibame.tamildictionary.com.domain.model.Word
import java.io.FileOutputStream

object DictionaryDbDataSource {
    private const val DB_NAME = "dic_new.db"
    private const val TABLE_NAME = "Dic_Unicode"
    private const val LOCAL_ID_PREFIX = "db:"

    fun searchWords(context: Context, query: String, limit: Int = 100): List<Word> {
        val normalized = query.trim()
        if (normalized.isBlank()) return emptyList()

        val safeLimit = limit.coerceIn(1, 500)
        return withDatabase(context) { database ->
            val sql = """
                SELECT id, EngWord, TamilWord, TamilWord_one, TamilWord_two, Grammar
                FROM $TABLE_NAME
                WHERE EngWord LIKE ? OR TamilWord LIKE ?
                ORDER BY CASE WHEN EngWord LIKE ? THEN 0 ELSE 1 END, EngWord
                LIMIT $safeLimit
            """.trimIndent()

            database.rawQuery(
                sql,
                arrayOf("$normalized%", "$normalized%", "$normalized%")
            ).use { cursor ->
                val words = mutableListOf<Word>()
                while (cursor.moveToNext()) {
                    words.add(cursorToWord(cursor))
                }
                words
            }
        }
    }

    fun getSuggestions(context: Context, query: String, limit: Int = 8): List<String> {
        val normalized = query.trim()
        if (normalized.isBlank()) return emptyList()

        val safeLimit = limit.coerceIn(1, 20)
        val column = if (normalized.containsTamilCharacters()) "TamilWord" else "EngWord"

        return withDatabase(context) { database ->
            val sql = """
                SELECT DISTINCT $column
                FROM $TABLE_NAME
                WHERE $column LIKE ?
                ORDER BY $column
                LIMIT $safeLimit
            """.trimIndent()

            database.rawQuery(sql, arrayOf("$normalized%")).use { cursor ->
                val values = mutableListOf<String>()
                while (cursor.moveToNext()) {
                    val value = cursor.getString(0).orEmpty().trim()
                    if (value.isNotBlank()) {
                        values.add(value)
                    }
                }
                values
            }
        }
    }

    fun getWordByLocalId(context: Context, localId: Int): Word? {
        return withDatabase(context) { database ->
            val sql = """
                SELECT id, EngWord, TamilWord, TamilWord_one, TamilWord_two, Grammar
                FROM $TABLE_NAME
                WHERE id = ?
                LIMIT 1
            """.trimIndent()

            database.rawQuery(sql, arrayOf(localId.toString())).use { cursor ->
                if (cursor.moveToFirst()) cursorToWord(cursor) else null
            }
        }
    }

    fun getRandomWords(context: Context, limit: Int = 10): List<Word> {
        val safeLimit = limit.coerceIn(1, 100)
        return withDatabase(context) { database ->
            val sql = """
                SELECT id, EngWord, TamilWord, TamilWord_one, TamilWord_two, Grammar
                FROM $TABLE_NAME
                WHERE EngWord IS NOT NULL AND TRIM(EngWord) <> ''
                  AND (
                    (TamilWord IS NOT NULL AND TRIM(TamilWord) <> '' AND TRIM(TamilWord) <> '-')
                    OR (TamilWord_one IS NOT NULL AND TRIM(TamilWord_one) <> '' AND TRIM(TamilWord_one) <> '-')
                    OR (TamilWord_two IS NOT NULL AND TRIM(TamilWord_two) <> '' AND TRIM(TamilWord_two) <> '-')
                  )
                ORDER BY RANDOM()
                LIMIT $safeLimit
            """.trimIndent()

            database.rawQuery(sql, null).use { cursor ->
                val words = mutableListOf<Word>()
                while (cursor.moveToNext()) {
                    words.add(cursorToWord(cursor))
                }
                words
            }
        }
    }

    private fun <T> withDatabase(context: Context, block: (SQLiteDatabase) -> T): T {
        ensureDatabase(context)
        val path = context.getDatabasePath(DB_NAME).absolutePath
        val database = SQLiteDatabase.openDatabase(path, null, SQLiteDatabase.OPEN_READONLY)
        return try {
            block(database)
        } finally {
            database.close()
        }
    }

    private fun ensureDatabase(context: Context) {
        val dbFile = context.getDatabasePath(DB_NAME)
        if (dbFile.exists()) return

        dbFile.parentFile?.mkdirs()
        context.assets.open(DB_NAME).use { input ->
            FileOutputStream(dbFile).use { output ->
                input.copyTo(output)
            }
        }
    }

    private fun cursorToWord(cursor: android.database.Cursor): Word {
        val id = cursor.getInt(cursor.getColumnIndexOrThrow("id"))
        val english = cursor.getString(cursor.getColumnIndexOrThrow("EngWord")).orEmpty().trim()
        val tamil = cursor.getString(cursor.getColumnIndexOrThrow("TamilWord")).orEmpty().trim()
        val tamilOne = cursor.getString(cursor.getColumnIndexOrThrow("TamilWord_one")).orEmpty().trim()
        val tamilTwo = cursor.getString(cursor.getColumnIndexOrThrow("TamilWord_two")).orEmpty().trim()
        val grammar = cursor.getString(cursor.getColumnIndexOrThrow("Grammar")).orEmpty().trim()

        val meanings = listOf(tamil, tamilOne, tamilTwo)
            .map { it.trim() }
            .filter { it.isValidMeaning() }
            .distinct()
        val primaryTamil = meanings.firstOrNull().orEmpty()

        return Word(
            id = "$LOCAL_ID_PREFIX$id",
            english = english,
            tamil = primaryTamil,
            partOfSpeech = grammar.takeIf { it.isNotBlank() && it != "-" } ?: "",
            meanings = meanings
        )
    }

    private fun String.isValidMeaning(): Boolean {
        return isNotBlank() && this != "-"
    }

    private fun String.containsTamilCharacters(): Boolean {
        return any { character -> character in '\u0B80'..'\u0BFF' }
    }
}
