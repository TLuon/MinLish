package com.minlish.app.data.dao

import androidx.room.*
import com.minlish.app.data.entity.Deck
import com.minlish.app.data.entity.Word
import kotlinx.coroutines.flow.Flow

// ─── DeckDao ─────────────────────────────────────────────────
@Dao
interface DeckDao {

    @Query("SELECT * FROM decks ORDER BY createdAt DESC")
    fun getAllDecks(): Flow<List<Deck>>

    @Query("SELECT * FROM decks WHERE id = :id")
    suspend fun getDeckById(id: Long): Deck?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDeck(deck: Deck): Long

    @Update
    suspend fun updateDeck(deck: Deck)

    @Delete
    suspend fun deleteDeck(deck: Deck)

    @Query("SELECT COUNT(*) FROM words WHERE deckId = :deckId")
    fun getWordCount(deckId: Long): Flow<Int>

    @Query("""
        SELECT COUNT(*) FROM words 
        WHERE deckId = :deckId AND nextReviewDate <= :now
    """)
    fun getDueWordCount(deckId: Long, now: Long = System.currentTimeMillis()): Flow<Int>
}

// ─── WordDao ──────────────────────────────────────────────────
@Dao
interface WordDao {

    @Query("SELECT * FROM words WHERE deckId = :deckId ORDER BY createdAt DESC")
    fun getWordsByDeck(deckId: Long): Flow<List<Word>>

    @Query("SELECT * FROM words WHERE id = :id")
    suspend fun getWordById(id: Long): Word?

    @Query("""
        SELECT * FROM words 
        WHERE deckId = :deckId AND nextReviewDate <= :now
        ORDER BY nextReviewDate ASC
    """)
    suspend fun getDueWords(
        deckId: Long,
        now: Long = System.currentTimeMillis()
    ): List<Word>

    @Query("""
        SELECT * FROM words 
        WHERE nextReviewDate <= :now
        ORDER BY nextReviewDate ASC
    """)
    suspend fun getAllDueWords(now: Long = System.currentTimeMillis()): List<Word>

    @Query("""
        SELECT COUNT(*) FROM words 
        WHERE nextReviewDate <= :now
    """)
    fun getTotalDueCount(now: Long = System.currentTimeMillis()): Flow<Int>

    @Query("""
        SELECT * FROM words 
        WHERE deckId = :deckId 
        AND (word LIKE '%' || :query || '%' OR meaning LIKE '%' || :query || '%')
        ORDER BY word ASC
    """)
    fun searchWords(deckId: Long, query: String): Flow<List<Word>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWord(word: Word): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWords(words: List<Word>)

    @Update
    suspend fun updateWord(word: Word)

    @Delete
    suspend fun deleteWord(word: Word)

    @Query("DELETE FROM words WHERE deckId = :deckId")
    suspend fun deleteWordsByDeck(deckId: Long)

    @Query("SELECT * FROM words WHERE deckId = :deckId")
    suspend fun getWordsForExport(deckId: Long): List<Word>

    // Thống kê
    @Query("SELECT COUNT(*) FROM words")
    fun getTotalWordCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM words WHERE repetitions > 0")
    fun getLearnedWordCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM words WHERE interval >= 21")
    fun getMasteredWordCount(): Flow<Int>
}
