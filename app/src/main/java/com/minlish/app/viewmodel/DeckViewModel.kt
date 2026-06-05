package com.minlish.app.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.minlish.app.data.entity.Deck
import com.minlish.app.data.entity.Word
import com.minlish.app.data.repository.DeckRepository
import com.minlish.app.data.repository.WordRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

// ─── DeckList ─────────────────────────────────────────────────
@HiltViewModel
class DeckListViewModel @Inject constructor(
    private val deckRepo: DeckRepository
) : ViewModel() {

    val decks: StateFlow<List<Deck>> = deckRepo.getAllDecks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun createDeck(name: String, description: String) {
        if (name.isBlank()) return
        viewModelScope.launch { deckRepo.createDeck(name.trim(), description.trim()) }
    }

    fun deleteDeck(deck: Deck) {
        viewModelScope.launch { deckRepo.deleteDeck(deck) }
    }

    fun renameDeck(deck: Deck, name: String, description: String) {
        viewModelScope.launch {
            deckRepo.updateDeck(deck.copy(name = name.trim(), description = description.trim()))
        }
    }
}

// ─── DeckDetail ───────────────────────────────────────────────
data class DeckDetailUiState(
    val deck: Deck?         = null,
    val words: List<Word>   = emptyList(),
    val totalWords: Int     = 0,
    val dueWords: Int       = 0,
    val searchQuery: String = "",
    val isLoading: Boolean  = true
)

@HiltViewModel
class DeckDetailViewModel @Inject constructor(
    private val deckRepo: DeckRepository,
    private val wordRepo: WordRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val deckId: Long = savedStateHandle["deckId"] ?: 0L
    private val _search = MutableStateFlow("")
    private val _deck   = MutableStateFlow<Deck?>(null)

    val uiState: StateFlow<DeckDetailUiState> = combine(
        _deck,
        _search.flatMapLatest { q ->
            if (q.isBlank()) wordRepo.getWordsByDeck(deckId)
            else wordRepo.searchWords(deckId, q)
        },
        deckRepo.getWordCount(deckId),
        deckRepo.getDueWordCount(deckId),
        _search
    ) { deck, words, total, due, q ->
        DeckDetailUiState(
            deck        = deck,
            words       = words,
            totalWords  = total,
            dueWords    = due,
            searchQuery = q,
            isLoading   = false
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DeckDetailUiState())

    init {
        viewModelScope.launch {
            _deck.value = deckRepo.getDeckById(deckId)
        }
    }

    fun onSearch(q: String) { _search.value = q }

    fun deleteWord(word: Word) {
        viewModelScope.launch { wordRepo.deleteWord(word) }
    }
}
