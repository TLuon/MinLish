package com.minlish.app.utils

import com.minlish.app.data.entity.Word
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Thuật toán SM-2 (SuperMemo 2)
 *
 * quality: điểm đánh giá 0-5
 *   5 = Perfect (nhớ hoàn toàn)
 *   4 = Good    (nhớ sau chút do dự)
 *   3 = Hard    (nhớ nhưng khó)
 *   2 = Forgot  (quên, cần học lại)
 *   1 = Bad     (quên nhiều)
 *   0 = Blackout(không nhớ gì)
 */
object SM2 {

    private const val MIN_EF       = 1.3f
    private const val DAY_MS       = 24L * 60 * 60 * 1000L

    fun calculate(word: Word, quality: Int): Word {
        require(quality in 0..5) { "quality must be 0..5" }

        val now = System.currentTimeMillis()

        return if (quality < 3) {
            // Quên → reset vòng lặp, giữ EF cũ
            word.copy(
                repetitions    = 0,
                interval       = 1,
                nextReviewDate = now + DAY_MS,
                lastReviewDate = now,
                easinessFactor = updateEF(word.easinessFactor, quality)
            )
        } else {
            // Nhớ → tính interval mới
            val newRepetitions = word.repetitions + 1
            val newInterval = when (newRepetitions) {
                1    -> 1
                2    -> 6
                else -> (word.interval * word.easinessFactor).roundToInt()
                    .coerceAtLeast(1)
            }
            val newEF = updateEF(word.easinessFactor, quality)
            word.copy(
                repetitions    = newRepetitions,
                interval       = newInterval,
                easinessFactor = newEF,
                nextReviewDate = now + newInterval * DAY_MS,
                lastReviewDate = now
            )
        }
    }

    private fun updateEF(ef: Float, quality: Int): Float {
        val q = quality.toFloat()
        val newEF = ef + (0.1f - (5f - q) * (0.08f + (5f - q) * 0.02f))
        return max(MIN_EF, newEF)
    }

    /** Nhãn hiển thị theo quality */
    fun qualityLabel(q: Int) = when (q) {
        5    -> "Dễ lắm ✓"
        4    -> "Tốt ✓"
        3    -> "Khó một chút"
        2    -> "Quên rồi ✗"
        1    -> "Không nhớ ✗"
        else -> "Không biết ✗"
    }

    /** Ba nút nhanh cho UI */
    val quickRatings = listOf(
        Triple(2, "Quên", 0xFFEF5350.toInt()),   // đỏ
        Triple(3, "Khó",  0xFFFFA726.toInt()),   // cam
        Triple(5, "Dễ",   0xFF43A047.toInt()),   // xanh
    )
}
