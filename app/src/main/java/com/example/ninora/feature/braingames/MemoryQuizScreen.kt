package com.example.ninora.feature.braingames

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ninora.R
import com.example.ninora.core.components.AppTopBar
import com.example.ninora.core.components.AppTopBarStyle
import com.example.ninora.core.components.ElderlyFriendlyCard
import com.example.ninora.core.components.EmptyState
import com.example.ninora.core.components.PrimaryButton
import com.example.ninora.core.components.SecondaryButton
import com.example.ninora.core.components.StatusBadge
import com.example.ninora.core.designsystem.NinoraTheme
import com.example.ninora.data.ai.TextToSpeechService
import com.example.ninora.domain.repository.FamilyRepository
import com.example.ninora.domain.repository.MemoryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

data class QuizQuestion(
    val prompt: String,
    val hint: String,
    val options: List<String>,
    val correctAnswer: String
)

@HiltViewModel
class MemoryQuizViewModel @Inject constructor(
    familyRepository: FamilyRepository,
    memoryRepository: MemoryRepository,
    private val ttsService: TextToSpeechService
) : ViewModel() {

    private val _questions = MutableStateFlow<List<QuizQuestion>>(emptyList())
    val questions: StateFlow<List<QuizQuestion>> = _questions.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                familyRepository.observeApprovedFamilyMembers(),
                memoryRepository.observeApprovedMemories()
            ) { members, memories ->
                val list = mutableListOf<QuizQuestion>()
                if (members.size >= 2) {
                    val pool = members.map { it.name }.distinct()
                    members.take(3).forEach { member ->
                        val distractors = pool.filter { it != member.name }.take(2)
                        val opts = (listOf(member.name) + distractors).shuffled()
                        list.add(
                            QuizQuestion(
                                prompt = "Who is your ${member.relationship.lowercase()}?",
                                hint = member.description.take(90),
                                options = opts,
                                correctAnswer = member.name
                            )
                        )
                    }
                }
                memories.take(2).forEach { mem ->
                    val otherDates = memories.filter { it.id != mem.id }.map { it.dateLabel }.distinct().take(2)
                    if (otherDates.isNotEmpty()) {
                        val opts = (listOf(mem.dateLabel) + otherDates).shuffled()
                        list.add(
                            QuizQuestion(
                                prompt = "When did \"${mem.title}\" happen?",
                                hint = mem.description.take(90),
                                options = opts,
                                correctAnswer = mem.dateLabel
                            )
                        )
                    }
                }
                list
            }.collect { generated ->
                _questions.value = generated
            }
        }
    }

    fun speakText(text: String, languageCode: String = "en") {
        ttsService.speak(text, languageCode)
    }

    override fun onCleared() {
        ttsService.stop()
        super.onCleared()
    }
}

@Composable
fun MemoryQuizScreen(
    questions: List<QuizQuestion>,
    languageCode: String,
    onSpeak: (String, String) -> Unit,
    onCompleted: (scorePercent: Int, completed: Int, total: Int) -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    var currentIndex by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var showHint by remember { mutableStateOf(false) }
    var feedback by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AppTopBar(
            title = stringResource(R.string.memory_quiz_title),
            subtitle = "From your caregiver-approved memories • No timer",
            style = AppTopBarStyle.LIGHT,
            onBackClick = onExit
        )

        if (questions.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.Center
            ) {
                EmptyState(
                    title = "Not enough verified memories yet",
                    message = "Ask your caregiver to approve at least 2 family profiles to create a personalized memory quiz.",
                    icon = Icons.Rounded.Quiz,
                    actionLabel = "Back to Games",
                    onAction = onExit
                )
            }
            return@Column
        }

        val safeIndex = currentIndex.coerceIn(0, questions.lastIndex)
        val q = questions[safeIndex]

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatusBadge(
                text = "Question ${safeIndex + 1} of ${questions.size}",
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.primary
            )

            ElderlyFriendlyCard {
                Text(
                    text = q.prompt,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(10.dp))
                SecondaryButton(
                    text = "Read Question Aloud",
                    leadingIcon = Icons.AutoMirrored.Rounded.VolumeUp,
                    onClick = { onSpeak(q.prompt, languageCode) },
                    height = 46.dp
                )
            }

            if (showHint) {
                ElderlyFriendlyCard(containerColor = NinoraTheme.colors.infoContainer) {
                    Text("Gentle Hint", style = MaterialTheme.typography.labelLarge, color = NinoraTheme.colors.info)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(q.hint, style = MaterialTheme.typography.bodyMedium)
                }
            }

            if (feedback != null) {
                StatusBadge(
                    text = feedback!!,
                    containerColor = NinoraTheme.colors.successContainer,
                    contentColor = NinoraTheme.colors.success
                )
            }

            q.options.forEach { option ->
                PrimaryButton(
                    text = option,
                    onClick = {
                        val isCorrect = option == q.correctAnswer
                        val updatedCorrect = if (isCorrect) correctCount + 1 else correctCount
                        feedback = if (isCorrect) {
                            "Wonderful memory! That's ${q.correctAnswer}."
                        } else {
                            "Good try! The saved answer is ${q.correctAnswer}."
                        }
                        correctCount = updatedCorrect
                        showHint = false
                        if (safeIndex + 1 >= questions.size) {
                            val pct = ((updatedCorrect * 100) / questions.size).coerceIn(0, 100)
                            onCompleted(pct, questions.size, questions.size)
                        } else {
                            currentIndex = safeIndex + 1
                        }
                    }
                )
            }

            SecondaryButton(
                text = if (showHint) "Hint Shown" else "Show Gentle Hint",
                leadingIcon = Icons.Rounded.Lightbulb,
                onClick = { showHint = true },
                height = 48.dp
            )

            Text(
                text = "Quiz results are for gentle engagement only — never a medical diagnosis.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(top = 6.dp)
            )
        }
    }
}
