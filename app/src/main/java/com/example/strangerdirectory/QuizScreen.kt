package com.example.strangerdirectory

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

private val quizAccent = Color(0xFFFF8589)
private val quizActionColor = Color(0xFFA6172C)

@Composable
fun QuizScreen() {
    val context = LocalContext.current
    var currentQuestionIndex by rememberSaveable { mutableIntStateOf(0) }
    var score by rememberSaveable { mutableIntStateOf(0) }
    var isFinished by rememberSaveable { mutableStateOf(false) }
    var selectedOptionIndex by rememberSaveable { mutableStateOf<Int?>(null) }
    var bestScore by remember { mutableStateOf(LocalDataManager.getBestQuizScore(context)) }

    val questions = DataRepository.quizQuestions

    Box(
        modifier = Modifier.fillMaxSize().background(Color(0xFF100D10)),
        contentAlignment = Alignment.TopCenter
    ) {
        if (isFinished) {
            // Результаты
            Column(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("Испытание завершено!", color = Color.White, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Результат: $score из ${questions.size}",
                    color = quizAccent,
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center
                )
                bestScore?.let { best ->
                    Text(
                        text = "Личный рекорд: $best из ${questions.size}",
                        color = Color.LightGray,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))

                val rank = when {
                    score == questions.size -> "🏆 Легенда Хоукинса (Мастер D&D)"
                    score >= 12 -> "🎖️ Старший агент лаборатории"
                    score >= 8 -> "🔥 Член Клуба Адского Пламени"
                    score >= 5 -> "📦 Новобранец на выживании"
                    else -> "💀 Обед для Демогоргона"
                }

                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A24)),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Color(0xFFE50914)),
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp).fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Присвоено звание:", color = Color.Gray, style = MaterialTheme.typography.labelMedium)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(rank, color = Color(0xFF00FFCC), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                val resultText = when {
                    score == questions.size -> "Невероятно! Ты знаешь Хоукинс и Изнанку лучше братьев Даффер. Векна бежит в страхе!"
                    score >= 12 -> "Отличный результат! Ты готов к экспедиции в Изнанку вместе с Хоппером."
                    score >= 8 -> "Неплохо, но Истязатель Разума еще может застать тебя врасплох в Старкорте."
                    else -> "Слабовато, боец. Советуем пересмотреть все сезоны, пока тебя не утащили демопсы."
                }
                Text(resultText, color = Color.LightGray, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)

                Spacer(modifier = Modifier.height(32.dp))
                Button(
                    onClick = {
                        currentQuestionIndex = 0
                        score = 0
                        isFinished = false
                        selectedOptionIndex = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = quizActionColor),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Пройти заново", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        } else {
            // Вопросы
            val currentQuestion = questions[currentQuestionIndex]
            val answeredCount = currentQuestionIndex + if (selectedOptionIndex != null) 1 else 0
            val progress = answeredCount.toFloat() / questions.size
            val questionScroll = key(currentQuestionIndex) { rememberScrollState() }

            Column(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxSize()
                    .verticalScroll(questionScroll)
                    .padding(16.dp)
            ) {
                // Шкала прогресса
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(6.dp),
                    color = quizAccent,
                    trackColor = Color(0xFF222222)
                )
                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Вопрос ${currentQuestionIndex + 1} из ${questions.size}",
                        color = Color.LightGray,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Счёт: $score",
                        color = quizAccent,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = currentQuestion.question,
                    color = Color.White,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(24.dp))

                currentQuestion.options.forEachIndexed { index, optionText ->
                    val isSelected = selectedOptionIndex == index
                    val isCorrect = index == currentQuestion.correctOptionIndex
                    val showCorrectness = selectedOptionIndex != null

                    val buttonColor = if (showCorrectness) {
                        when {
                            isCorrect -> Color(0xFF185438)
                            isSelected -> Color(0xFF7D2530)
                            else -> Color(0xFF1E1E1E)
                        }
                    } else {
                        Color(0xFF111111)
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .clickable(enabled = !showCorrectness) {
                                if (selectedOptionIndex == null) {
                                    selectedOptionIndex = index
                                    if (isCorrect) score++
                                }
                            },
                        colors = CardDefaults.cardColors(containerColor = buttonColor),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, if (showCorrectness && isCorrect) Color(0xFF88D9A9) else Color(0xFF655861))
                    ) {
                        Text(
                            text = optionText,
                            color = Color.White,
                            modifier = Modifier.padding(16.dp),
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }

                if (selectedOptionIndex != null) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF14202B)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            val feedback = if (selectedOptionIndex == currentQuestion.correctOptionIndex) {
                                "Верно"
                            } else {
                                "Верный ответ: ${currentQuestion.options[currentQuestion.correctOptionIndex]}"
                            }
                            Text(
                                text = feedback,
                                color = Color(0xFF9DE7EA),
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleSmall
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = currentQuestion.explanation,
                                color = Color.White,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                    Button(
                        onClick = {
                            if (selectedOptionIndex != null && !isFinished) {
                                if (currentQuestionIndex < questions.lastIndex) {
                                    currentQuestionIndex++
                                    selectedOptionIndex = null
                                } else {
                                    bestScore = LocalDataManager.recordQuizScore(context, score)
                                    isFinished = true
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = quizActionColor),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = if (currentQuestionIndex < questions.size - 1) "Следующий вопрос →" else "Завершить аттестацию",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
