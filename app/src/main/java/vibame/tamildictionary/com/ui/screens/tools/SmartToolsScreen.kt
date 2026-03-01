package vibame.tamildictionary.com.ui.screens.tools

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
import vibame.tamildictionary.com.ui.components.*

data class SmartTool(
    val name: String,
    val nameTamil: String,
    val icon: ImageVector,
    val description: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmartToolsScreen(
    onBackClick: () -> Unit
) {
    val tools = remember {
        listOf(
            SmartTool("Calculator", "கால்குலேட்டர்", Icons.Outlined.Calculate, "Basic & scientific calculations"),
            SmartTool("Unit Converter", "அலகு மாற்றி", Icons.Outlined.SwapHoriz, "Convert length, weight, etc."),
            SmartTool("Age Calculator", "வயது கணக்கிடு", Icons.Outlined.Cake, "Calculate exact age"),
            SmartTool("Date Calculator", "தேதி கணக்கிடு", Icons.Outlined.CalendarMonth, "Days between dates"),
            SmartTool("Percentage", "சதவீதம்", Icons.Outlined.Percent, "Percentage calculations"),
            SmartTool("EMI Calculator", "EMI கணக்கிடு", Icons.Outlined.AccountBalance, "Loan EMI calculator"),
            SmartTool("Currency", "நாணயம்", Icons.Outlined.CurrencyExchange, "Currency converter"),
            SmartTool("BMI Calculator", "BMI கணக்கிடு", Icons.Outlined.MonitorWeight, "Body Mass Index")
        )
    }
    
    Scaffold(
        topBar = {
            AppTopBar(title = "Smart Tools", onBackClick = onBackClick)
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Info card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = "Smart tools are coming soon! These calculators and converters will help you with everyday tasks.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(tools) { tool ->
                    SmartToolCard(tool = tool)
                }
            }
        }
    }
}

@Composable
private fun SmartToolCard(tool: SmartTool) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        onClick = { /* Coming soon */ }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = tool.icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            
            Text(
                text = tool.name,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            
            Text(
                text = tool.nameTamil,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )
            
            Text(
                text = tool.description,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 2
            )
        }
    }
}
