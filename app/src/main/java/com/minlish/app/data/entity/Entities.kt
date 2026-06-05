package com.minlish.app.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

// ─── Deck (Bộ thẻ) ───────────────────────────────────────────
@Entity(tableName = "decks")
data class Deck(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val description: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val color: Int = 0  // index màu để hiển thị
)

// ─── Word (Thẻ từ vựng) ───────────────────────────────────────
@Entity(
    tableName = "words",
    foreignKeys = [
        ForeignKey(
            entity = Deck::class,
            parentColumns = ["id"],
            childColumns  = ["deckId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("deckId"),
        Index("nextReviewDate"),
        Index("word")
    ]
)
data class Word(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val deckId: Long,
    val word: String,
    val pronunciation: String = "",   // phiên âm
    val meaning: String,              // nghĩa tiếng Việt
    val definition: String = "",      // định nghĩa tiếng Anh
    val example: String = "",         // ví dụ câu
    val notes: String = "",           // ghi chú cá nhân

    // ─── SM-2 fields ───
    val repetitions: Int = 0,         // số lần lặp thành công
    val easinessFactor: Float = 2.5f, // EF (min 1.3)
    val interval: Int = 0,            // khoảng cách ngày
    val nextReviewDate: Long = System.currentTimeMillis(), // mốc ôn tiếp theo
    val lastReviewDate: Long = 0,

    val createdAt: Long = System.currentTimeMillis()
)
