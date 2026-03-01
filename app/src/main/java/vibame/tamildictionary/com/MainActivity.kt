package vibame.tamildictionary.com

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import vibame.tamildictionary.com.data.repository.AppContextProvider
import vibame.tamildictionary.com.ui.TamilDictionaryApp
import vibame.tamildictionary.com.ui.theme.TamilDictionaryTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        AppContextProvider.init(applicationContext)

        setContent {
            TamilDictionaryTheme(
                darkTheme = false,
                dynamicColor = false
            ) {
                TamilDictionaryApp()
            }
        }
    }
}