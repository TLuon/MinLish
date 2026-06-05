package com.minlish.app.data.repository

import com.minlish.app.data.dao.DeckDao
import com.minlish.app.data.dao.WordDao
import com.minlish.app.data.entity.Deck
import com.minlish.app.data.entity.Word
import com.minlish.app.utils.SM2
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DeckRepository @Inject constructor(private val deckDao: DeckDao) {

    fun getAllDecks(): Flow<List<Deck>> = deckDao.getAllDecks()

    suspend fun getDeckById(id: Long): Deck? = deckDao.getDeckById(id)

    suspend fun createDeck(name: String, description: String = ""): Long =
        deckDao.insertDeck(Deck(name = name, description = description))

    suspend fun updateDeck(deck: Deck) = deckDao.updateDeck(deck)

    suspend fun deleteDeck(deck: Deck) = deckDao.deleteDeck(deck)

    fun getWordCount(deckId: Long): Flow<Int> = deckDao.getWordCount(deckId)

    fun getDueWordCount(deckId: Long): Flow<Int> = deckDao.getDueWordCount(deckId)
}

@Singleton
class WordRepository @Inject constructor(private val wordDao: WordDao) {

    fun getWordsByDeck(deckId: Long): Flow<List<Word>> = wordDao.getWordsByDeck(deckId)

    suspend fun getWordById(id: Long): Word? = wordDao.getWordById(id)

    suspend fun getDueWords(deckId: Long): List<Word> = wordDao.getDueWords(deckId)

    suspend fun getAllDueWords(): List<Word> = wordDao.getAllDueWords()

    fun getTotalDueCount(): Flow<Int> = wordDao.getTotalDueCount()

    fun searchWords(deckId: Long, query: String): Flow<List<Word>> =
        wordDao.searchWords(deckId, query)

    suspend fun saveWord(word: Word): Long = wordDao.insertWord(word)

    suspend fun importWords(words: List<Word>, deckId: Long) {
        val mapped = words.map { it.copy(deckId = deckId, id = 0) }
        wordDao.insertWords(mapped)
    }

    suspend fun updateWord(word: Word) = wordDao.updateWord(word)

    suspend fun deleteWord(word: Word) = wordDao.deleteWord(word)

    suspend fun getWordsForExport(deckId: Long): List<Word> =
        wordDao.getWordsForExport(deckId)

    /** Áp dụng kết quả SM-2 sau khi người dùng đánh giá */
    suspend fun applyReview(word: Word, quality: Int) {
        val updated = SM2.calculate(word, quality)
        wordDao.updateWord(updated)
    }

    // Stats
    fun getTotalWordCount(): Flow<Int> = wordDao.getTotalWordCount()
    fun getLearnedWordCount(): Flow<Int> = wordDao.getLearnedWordCount()
    fun getMasteredWordCount(): Flow<Int> = wordDao.getMasteredWordCount()
}
