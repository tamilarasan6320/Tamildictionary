package vibame.tamildictionary.com.ui.screens.categories

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.flow.*
import vibame.tamildictionary.com.data.repository.ContentRepository
import vibame.tamildictionary.com.data.repository.FakeContentRepository
import vibame.tamildictionary.com.domain.model.CategoryItem
import vibame.tamildictionary.com.domain.model.Word
import vibame.tamildictionary.com.ui.components.*

class WordCategoriesViewModel(
    private val repository: ContentRepository = FakeContentRepository()
) : ViewModel() {
    private val _categories = MutableStateFlow<List<CategoryItem>>(emptyList())
    val categories: StateFlow<List<CategoryItem>> = _categories.asStateFlow()
    
    init {
        repository.getWordCategories()
            .onEach { _categories.value = it }
            .launchIn(viewModelScope)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WordCategoriesScreen(
    onBackClick: () -> Unit,
    onCategoryClick: (String) -> Unit,
    viewModel: WordCategoriesViewModel = viewModel()
) {
    val categories by viewModel.categories.collectAsState()
    
    Scaffold(
        topBar = {
            AppTopBar(title = "Word Categories", onBackClick = onBackClick)
        }
    ) { paddingValues ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(categories) { category ->
                CategoryCard(
                    category = category,
                    onClick = { onCategoryClick(category.id) }
                )
            }
        }
    }
}

@Composable
private fun CategoryCard(
    category: CategoryItem,
    onClick: () -> Unit
) {
    val icon: ImageVector = when (category.iconName) {
        "pets" -> Icons.Outlined.Pets
        "apple" -> Icons.Outlined.Spa // Using Spa for fruits
        "eco" -> Icons.Outlined.Eco
        "palette" -> Icons.Outlined.Palette
        "numbers" -> Icons.Outlined.Numbers
        "accessibility" -> Icons.Outlined.Accessibility
        "family_restroom" -> Icons.Outlined.FamilyRestroom
        "restaurant" -> Icons.Outlined.Restaurant
        "work" -> Icons.Outlined.Work
        "directions_car" -> Icons.Outlined.DirectionsCar
        else -> Icons.Outlined.Category
    }
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Text(
                text = category.name,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                text = category.nameTamil,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Text(
                text = "${category.itemCount} words",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryWordsScreen(
    categoryId: String,
    onBackClick: () -> Unit,
    onWordClick: (String) -> Unit
) {
    val repository = remember { FakeContentRepository() }
    var words by remember { mutableStateOf<List<Word>>(emptyList()) }
    var categoryName by remember { mutableStateOf("Category") }
    
    LaunchedEffect(categoryId) {
        repository.getWordCategories().collect { categories ->
            categories.find { it.id == categoryId }?.let {
                categoryName = it.name
            }
        }
        repository.getWordsByCategory(categoryId).collect { words = it }
    }
    
    Scaffold(
        topBar = {
            AppTopBar(title = categoryName, onBackClick = onBackClick)
        }
    ) { paddingValues ->
        if (words.isEmpty()) {
            EmptyState(
                icon = Icons.Outlined.Category,
                title = "No words yet",
                subtitle = "Words will be added soon",
                modifier = Modifier.padding(paddingValues)
            )
        } else {
            androidx.compose.foundation.lazy.LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(words.size) { index ->
                    val word = words[index]
                    WordListItem(
                        word = word,
                        onClick = { onWordClick(word.id) }
                    )
                }
            }
        }
    }
}
