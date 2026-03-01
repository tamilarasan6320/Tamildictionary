package vibame.tamildictionary.com.ui.screens.categories

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.flow.*
import vibame.tamildictionary.com.data.repository.ContentRepository
import vibame.tamildictionary.com.data.repository.FakeContentRepository
import vibame.tamildictionary.com.domain.model.Thirukkural
import vibame.tamildictionary.com.ui.components.*

class ThirukkuralViewModel(
    private val repository: ContentRepository = FakeContentRepository()
) : ViewModel() {
    private val _kurals = MutableStateFlow<List<Thirukkural>>(emptyList())
    val kurals: StateFlow<List<Thirukkural>> = _kurals.asStateFlow()
    
    init {
        repository.getThirukkulals()
            .onEach { _kurals.value = it }
            .launchIn(viewModelScope)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThirukkuralScreen(
    onBackClick: () -> Unit,
    onKuralClick: (String) -> Unit,
    viewModel: ThirukkuralViewModel = viewModel()
) {
    val kurals by viewModel.kurals.collectAsState()
    
    Scaffold(
        topBar = {
            AppTopBar(title = "Thirukkural", onBackClick = onBackClick)
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "திருக்குறள்",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Ancient Tamil literature by Thiruvalluvar",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
            
            items(kurals) { kural ->
                ThirukkuralCard(
                    kural = kural,
                    onClick = { onKuralClick(kural.id) }
                )
            }
        }
    }
}

@Composable
private fun ThirukkuralCard(
    kural: Thirukkural,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AssistChip(
                    onClick = { },
                    label = { Text("Kural ${kural.number}") }
                )
                Text(
                    text = kural.chapter,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            
            Text(
                text = kural.kural,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            
            HorizontalDivider()
            
            Text(
                text = kural.meaning,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThirukkuralDetailScreen(
    kuralId: String,
    onBackClick: () -> Unit
) {
    val repository = remember { FakeContentRepository() }
    var kural by remember { mutableStateOf<Thirukkural?>(null) }
    
    LaunchedEffect(kuralId) {
        repository.getThirukkural(kuralId).collect { kural = it }
    }
    
    Scaffold(
        topBar = {
            AppTopBar(
                title = kural?.let { "Kural ${it.number}" } ?: "Thirukkural",
                onBackClick = onBackClick
            )
        }
    ) { paddingValues ->
        kural?.let { k ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        ),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "குறள் ${k.number}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = k.kural,
                                style = MaterialTheme.typography.headlineSmall,
                                textAlign = TextAlign.Center,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
                
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AssistChip(onClick = { }, label = { Text(k.section) })
                        AssistChip(onClick = { }, label = { Text(k.chapter) })
                    }
                }
                
                item {
                    Text(
                        text = "Tamil Meaning",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Card {
                        Text(
                            text = k.meaning,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
                
                item {
                    Text(
                        text = "English Meaning",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Card {
                        Text(
                            text = k.englishMeaning,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }
        }
    }
}
