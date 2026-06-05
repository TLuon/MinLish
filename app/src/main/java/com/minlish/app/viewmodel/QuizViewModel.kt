package com.minlish.app.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.minlish.app.data.entity.Word
import com.minlish.app.data.repository.WordRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class QuizQuestion(
    val word: Word,
    val choices: List<String>,   // 4 lựa chọn (nghĩa)
    val correctIndex: Int
)

data class QuizUiState(
    val questions: List<QuizQuestion> = emptyList(),
    val currentIndex: Int             = 0,
    val selectedAnswer: Int?          = null,  // index đã chọn
    val isAnswered: Boolean           = false,
    val score: Int                    = 0,
    val isFinished: Boolean           = false,
    val isLoading: Boolean            = true
) {
    val current: QuizQuestion? get() = questions.getOrNull(currentIndex)
    val progress: Float get() = if (questions.isEmpty()) 0f
        else currentIndex.toFloat() / questions.size
}

@HiltViewModel
class QuizViewModel @Inject constructor(
    private val wordRepo: WordRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val deckId: Long = savedStateHandle["deckId"] ?: 0L

    private val _state = MutableStateFlow(QuizUiState())
    val state: StateFlow<QuizUiState> = _state.asStateFlow()

    init { loadQuiz() }

    private fun loadQuiz() {
        viewModelScope.launch {
            // Lấy tất cả từ của deck (kể cả chưa đến hạn) để làm nhiễu
            val allWords = wordRepo.getWordsForExport(deckId)
            if (allWords.size < 2) {
                _state.update { it.copy(isLoading = false, isFinished = true) }
                return@launch
            }
            val questions = buildQuestions(allWords)
            _state.update { it.copy(questions = questions, isLoading = false) }
        }
    }

    private fun buildQuestions(words: List<Word>): List<QuizQuestion> {
        val shuffled = words.shuffled().take(20) // tối đa 20 câu
        return shuffled.map { correct ->
            val distractors = words
                .filter { it.id != correct.id }
                .shuffled()
                .take(3)
                .map { it.meaning }
            val choices = (distractors + correct.meaning).shuffled()
            QuizQuestion(
                word         = correct,
                choices      = choices,
                correctIndex = choices.indexOf(correct.meaning)
            )
        }
    }

    fun answer(choiceIndex: Int) {
        if (_state.value.isAnswered) return
        val isCorrect = choiceIndex == _state.value.current?.correctIndex
        _state.update { it.copy(
            selectedAnswer = choiceIndex,
            isAnswered     = true,
            score          = if (isCorrect) it.score + 1 else it.score
        )}
    }

    fun next() {
        val nextIndex = _state.value.currentIndex + 1
        val finished  = nextIndex >= _state.value.questions.size
        _state.update { it.copy(
            currentIndex   = nextIndex,
            selectedAnswer = null,
            isAnswered     = false,
            isFinished     = finished
        )}
    }

    fun restart() {
        _state.update { QuizUiState() }
        loadQuiz()
    }
}
