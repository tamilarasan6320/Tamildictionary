package vibame.tamildictionary.com.ui.screens.learn

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import vibame.tamildictionary.com.ui.components.*

data class QuizQuestion(
    val word: String,
    val correctAnswer: String,
    val options: List<String>
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VocabularyTestScreen(
    onBackClick: () -> Unit
) {
    var currentQuestionIndex by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var selectedAnswer by remember { mutableStateOf<String?>(null) }
    var showResult by remember { mutableStateOf(false) }
    var quizComplete by remember { mutableStateOf(false) }
    
    val questions = remember {
        listOf(
            QuizQuestion("Hello", "வணக்கம்", listOf("வணக்கம்", "நன்றி", "அன்பு", "நண்பன்")),
            QuizQuestion("Thank you", "நன்றி", listOf("வணக்கம்", "நன்றி", "தண்ணீர்", "உணவு")),
            QuizQuestion("Love", "அன்பு", listOf("மகிழ்ச்சி", "அன்பு", "நல்ல", "அழகான")),
            QuizQuestion("Water", "தண்ணீர்", listOf("உணவு", "நண்பன்", "தண்ணீர்", "குடும்பம்")),
            QuizQuestion("Friend", "நண்பன்", listOf("குடும்பம்", "நண்பன்", "அழகான", "நல்ல"))
        )
    }
    
    val currentQuestion = questions.getOrNull(currentQuestionIndex)
    
    Scaffold(
        topBar = {
            AppTopBar(
                title = "Vocabulary Test",
                onBackClick = onBackClick
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (quizComplete) {
                QuizResultContent(
                    score = score,
                    totalQuestions = questions.size,
                    onRetry = {
                        currentQuestionIndex = 0
                        score = 0
                        selectedAnswer = null
                        showResult = false
                        quizComplete = false
                    }
                )
            } else {
                currentQuestion?.let { question ->
                    QuizQuestionContent(
                        questionNumber = currentQuestionIndex + 1,
                        totalQuestions = questions.size,
                        question = question,
                        selectedAnswer = selectedAnswer,
                        showResult = showResult,
                        onAnswerSelect = { answer ->
                            if (!showResult) {
                                selectedAnswer = answer
                                showResult = true
                                if (answer == question.correctAnswer) {
                                    score++
                                }
                            }
                        },
                        onNextQuestion = {
                            if (currentQuestionIndex < questions.size - 1) {
                                currentQuestionIndex++
                                selectedAnswer = null
                                showResult = false
                            } else {
                                quizComplete = true
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun QuizQuestionContent(
    questionNumber: Int,
    totalQuestions: Int,
    question: QuizQuestion,
    selectedAnswer: String?,
    showResult: Boolean,
    onAnswerSelect: (String) -> Unit,
    onNextQuestion: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // Progress
        LinearProgressIndicator(
            progress = { questionNumber.toFloat() / totalQuestions },
            modifier = Modifier.fillMaxWidth()
        )
        
        Text(
            text = "Question $questionNumber of $totalQuestions",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        // Question Card
        Card(
            modifier = Modifier.fillMaxWidth(),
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
                    text = "What is the Tamil word for:",
                    style = MaterialTheme.typography.bodyLarge
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = question.word,
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
        
        // Options
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            question.options.forEach { option ->
                val isSelected = option == selectedAnswer
                val isCorrect = option == question.correctAnswer
                
                val containerColor = when {
                    showResult && isCorrect -> MaterialTheme.colorScheme.primaryContainer
                    showResult && isSelected && !isCorrect -> MaterialTheme.colorScheme.errorContainer
                    isSelected -> MaterialTheme.colorScheme.secondaryContainer
                    else -> MaterialTheme.colorScheme.surfaceVariant
                }
                
                val borderColor = when {
                    showResult && isCorrect -> MaterialTheme.colorScheme.primary
                    showResult && isSelected && !isCorrect -> MaterialTheme.colorScheme.error
                    isSelected -> MaterialTheme.colorScheme.secondary
                    else -> MaterialTheme.colorScheme.outline
                }
                
                OutlinedCard(
                    onClick = { onAnswerSelect(option) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.outlinedCardColors(containerColor = containerColor),
                    border = CardDefaults.outlinedCardBorder().copy(
                        brush = androidx.compose.ui.graphics.SolidColor(borderColor)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = option,
                            style = MaterialTheme.typography.titleMedium
                        )
                        if (showResult && isCorrect) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        } else if (showResult && isSelected && !isCorrect) {
                            Icon(
                                imageVector = Icons.Default.Cancel,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.weight(1f))
        
        // Next button
        AnimatedVisibility(visible = showResult) {
            Button(
                onClick = onNextQuestion,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (questionNumber == totalQuestions) "See Results" else "Next Question")
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Default.ArrowForward,
                    contentDescription = null
                )
            }
        }
    }
}

@Composable
private fun QuizResultContent(
    score: Int,
    totalQuestions: Int,
    onRetry: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        val percentage = (score.toFloat() / totalQuestions * 100).toInt()
        val (icon, message) = when {
            percentage >= 80 -> Icons.Filled.EmojiEvents to "Excellent!"
            percentage >= 60 -> Icons.Filled.ThumbUp to "Good Job!"
            percentage >= 40 -> Icons.Outlined.SentimentSatisfied to "Keep Practicing!"
            else -> Icons.Outlined.School to "Let's Learn More!"
        }
        
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(80.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Text(
            text = message,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = "You scored",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        Text(
            text = "$score / $totalQuestions",
            style = MaterialTheme.typography.displayMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        
        Text(
            text = "$percentage%",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Button(
            onClick = onRetry,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = Icons.Default.Refresh,
                contentDescription = null
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Try Again")
        }
    }
}
