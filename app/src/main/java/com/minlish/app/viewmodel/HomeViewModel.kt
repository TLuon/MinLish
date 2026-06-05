package com.minlish.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.minlish.app.data.entity.Deck
import com.minlish.app.data.repository.DeckRepository
import com.minlish.app.data.repository.WordRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val totalWords: Int   = 0,
    val learnedWords: Int = 0,
    val masteredWords: Int = 0,
    val totalDue: Int     = 0,
    val recentDecks: List<Deck> = emptyList()
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val deckRepo: DeckRepository,
    private val wordRepo: WordRepository
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = combine(
        wordRepo.getTotalWordCount(),
        wordRepo.getLearnedWordCount(),
        wordRepo.getMasteredWordCount(),
        wordRepo.getTotalDueCount(),
        deckRepo.getAllDecks()
    ) { total, learned, mastered, due, decks ->
        HomeUiState(
            totalWords    = total,
            learnedWords  = learned,
            masteredWords = mastered,
            totalDue      = due,
            recentDecks   = decks.take(3)
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HomeUiState())
}
