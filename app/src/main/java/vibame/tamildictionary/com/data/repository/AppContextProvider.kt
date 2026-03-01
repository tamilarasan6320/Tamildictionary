package vibame.tamildictionary.com.data.repository

import android.content.Context

object AppContextProvider {
    @Volatile
    private var applicationContext: Context? = null

    fun init(context: Context) {
        applicationContext = context.applicationContext
    }

    fun getOrNull(): Context? = applicationContext
}
