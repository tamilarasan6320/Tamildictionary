package vibame.tamildictionary.com.ui.screens.settings
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import vibame.tamildictionary.com.data.preferences.UserPreferencesData
import vibame.tamildictionary.com.data.preferences.UserPreferencesRepository
import vibame.tamildictionary.com.data.preferences.dataStore

class SettingsViewModel(
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {
    
    val preferences: StateFlow<UserPreferencesData> = preferencesRepository.userPreferences
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserPreferencesData()
        )
    
    fun setDailyWordNotification(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.updateDailyWordNotification(enabled)
        }
    }
    
    fun setDailyQuoteNotification(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.updateDailyQuoteNotification(enabled)
        }
    }
    
    fun setGrammarTipNotification(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.updateGrammarTipNotification(enabled)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen() {
    val context = LocalContext.current
    val preferencesRepository = remember { UserPreferencesRepository(context.dataStore) }
    val viewModel: SettingsViewModel = viewModel { SettingsViewModel(preferencesRepository) }
    
    val preferences by viewModel.preferences.collectAsState()
    
    Scaffold(
        topBar = {
            LargeTopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Settings",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "அமைப்புகள்",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Notifications Section
            item {
                SettingsSectionHeader(title = "Notifications")
            }
            
            item {
                SettingsSwitchItem(
                    icon = Icons.Outlined.AutoAwesome,
                    title = "Word of the Day",
                    subtitle = "Get a new word every day",
                    checked = preferences.dailyWordNotification,
                    onCheckedChange = viewModel::setDailyWordNotification
                )
            }
            
            item {
                SettingsSwitchItem(
                    icon = Icons.Outlined.FormatQuote,
                    title = "Quote of the Day",
                    subtitle = "Receive daily inspirational quotes",
                    checked = preferences.dailyQuoteNotification,
                    onCheckedChange = viewModel::setDailyQuoteNotification
                )
            }
            
            item {
                SettingsSwitchItem(
                    icon = Icons.Outlined.School,
                    title = "Grammar Tips",
                    subtitle = "Learn grammar tips daily",
                    checked = preferences.grammarTipNotification,
                    onCheckedChange = viewModel::setGrammarTipNotification
                )
            }
            
            // About Section
            item {
                Spacer(modifier = Modifier.height(16.dp))
                SettingsSectionHeader(title = "About")
            }
            
            item {
                SettingsClickableItem(
                    icon = Icons.Outlined.Info,
                    title = "About",
                    subtitle = "Version 1.0.0",
                    onClick = { /* Show about dialog */ }
                )
            }
            
            item {
                SettingsClickableItem(
                    icon = Icons.Outlined.PrivacyTip,
                    title = "Privacy Policy",
                    subtitle = "Read our privacy policy",
                    onClick = { /* Open privacy policy */ }
                )
            }
            
            item {
                SettingsClickableItem(
                    icon = Icons.Outlined.Feedback,
                    title = "Feedback",
                    subtitle = "Send us your feedback",
                    onClick = { /* Open feedback */ }
                )
            }
            
            item {
                SettingsClickableItem(
                    icon = Icons.Outlined.Star,
                    title = "Rate Us",
                    subtitle = "Rate us on Play Store",
                    onClick = { /* Open Play Store */ }
                )
            }
            
            item {
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
private fun SettingsSectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(vertical = 8.dp)
    )
}

@Composable
private fun SettingsClickableItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .semantics { contentDescription = title },
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.Outlined.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SettingsSwitchItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .semantics { contentDescription = "$title toggle" },
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange
            )
        }
    }
}
