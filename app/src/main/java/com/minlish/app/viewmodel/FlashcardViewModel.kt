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

data class FlashcardUiState(
    val cards: List<Word>    = emptyList(),
    val currentIndex: Int    = 0,
    val isFlipped: Boolean   = false,
    val isFinished: Boolean  = false,
    val reviewedCount: Int   = 0,
    val isLoading: Boolean   = true
) {
    val currentCard: Word? get() = cards.getOrNull(currentIndex)
    val progress: Float     get() = if (cards.isEmpty()) 0f else currentIndex.toFloat() / cards.size
}

@HiltViewModel
class FlashcardViewModel @Inject constructor(
    private val wordRepo: WordRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val deckId: Long = savedStateHandle["deckId"] ?: 0L

    private val _state = MutableStateFlow(FlashcardUiState())
    val state: StateFlow<FlashcardUiState> = _state.asStateFlow()

    init {
        loadCards()
    }

    private fun loadCards() {
        viewModelScope.launch {
            val cards = if (deckId == 0L)
                wordRepo.getAllDueWords()
            else
                wordRepo.getDueWords(deckId)
            _state.update { it.copy(cards = cards, isLoading = false) }
        }
    }

    fun flip() {
        _state.update { it.copy(isFlipped = !it.isFlipped) }
    }

    /** quality: 2=Quên, 3=Khó, 5=Dễ */
    fun rate(quality: Int) {
        val card = _state.value.currentCard ?: return
        viewModelScope.launch {
            wordRepo.applyReview(card, quality)
            val nextIndex = _state.value.currentIndex + 1
            val finished  = nextIndex >= _state.value.cards.size
            _state.update { it.copy(
                currentIndex  = nextIndex,
                isFlipped     = false,
                isFinished    = finished,
                reviewedCount = it.reviewedCount + 1
            )}
        }
    }

    fun restart() {
        _state.update { FlashcardUiState() }
        loadCards()
    }
}
