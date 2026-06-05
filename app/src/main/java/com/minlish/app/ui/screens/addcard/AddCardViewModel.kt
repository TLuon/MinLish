package com.minlish.app.ui.screens.addcard

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.minlish.app.data.entity.Word
import com.minlish.app.data.repository.WordRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AddCardViewModel @Inject constructor(
    private val wordRepo: WordRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val deckId: Long  = savedStateHandle["deckId"] ?: 0L
    private val wordId: Long? = savedStateHandle.get<Long>("wordId")?.takeIf { it != -1L }

    private val _saved = MutableStateFlow(false)
    val saved = _saved.asStateFlow()

    // Pre-fill nếu đang edit
    private val _word = MutableStateFlow<Word?>(null)
    val editWord = _word.asStateFlow()

    init {
        if (wordId != null) {
            viewModelScope.launch { _word.value = wordRepo.getWordById(wordId) }
        }
    }

    fun saveWord(
        wordText: String, pronunciation: String, meaning: String,
        definition: String, example: String, notes: String
    ) {
        if (wordText.isBlank() || meaning.isBlank()) return
        viewModelScope.launch {
            val existing = _word.value
            val w = Word(
                id            = existing?.id ?: 0L,
                deckId        = deckId,
                word          = wordText.trim(),
                pronunciation = pronunciation.trim(),
                meaning       = meaning.trim(),
                definition    = definition.trim(),
                example       = example.trim(),
                notes         = notes.trim(),
                // Giữ lại dữ liệu SM-2 khi edit
                repetitions   = existing?.repetitions ?: 0,
                easinessFactor = existing?.easinessFactor ?: 2.5f,
                interval      = existing?.interval ?: 0,
                nextReviewDate = existing?.nextReviewDate ?: System.currentTimeMillis(),
                lastReviewDate = existing?.lastReviewDate ?: 0L
            )
            wordRepo.saveWord(w)
            _saved.value = true
        }
    }
}
