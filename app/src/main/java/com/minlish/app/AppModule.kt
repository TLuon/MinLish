package com.minlish.app

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.minlish.app.data.AppDatabase
import com.minlish.app.data.dao.DeckDao
import com.minlish.app.data.dao.WordDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides @Singleton
    fun provideDatabase(@ApplicationContext ctx: Context): AppDatabase {
        var db: AppDatabase? = null

        val callback = object : RoomDatabase.Callback() {
            override fun onCreate(database: SupportSQLiteDatabase) {
                super.onCreate(database)
                // Chạy khi database được tạo LẦN ĐẦU
                CoroutineScope(Dispatchers.IO).launch {
                    db?.let { insertDefaultData(it) }
                }
            }
        }

        db = Room.databaseBuilder(ctx, AppDatabase::class.java, "minlish.db")
            .fallbackToDestructiveMigration()
            .addCallback(callback)
            .build()

        return db
    }

    private suspend fun insertDefaultData(db: AppDatabase) {
        val deckDao = db.deckDao()
        val wordDao = db.wordDao()

        // Tạo deck mặc định
        val deckId = deckDao.insertDeck(
            com.minlish.app.data.entity.Deck(
                name        = "Từ vựng cơ bản",
                description = "7 từ vựng tiếng Anh thông dụng nhất"
            )
        )

        // 7 từ mặc định
        val defaultWords = listOf(
            com.minlish.app.data.entity.Word(
                deckId        = deckId,
                word          = "Resilience",
                pronunciation = "rɪˈzɪliəns",
                meaning       = "Sự kiên cường, khả năng phục hồi",
                definition    = "The ability to recover quickly from difficulties",
                example       = "She showed great resilience after the setback.",
                notes         = "Danh từ không đếm được"
            ),
            com.minlish.app.data.entity.Word(
                deckId        = deckId,
                word          = "Ambiguous",
                pronunciation = "æmˈbɪɡjuəs",
                meaning       = "Mơ hồ, có nhiều nghĩa",
                definition    = "Open to more than one interpretation",
                example       = "His answer was deliberately ambiguous.",
                notes         = "Tính từ"
            ),
            com.minlish.app.data.entity.Word(
                deckId        = deckId,
                word          = "Eloquent",
                pronunciation = "ˈeləkwənt",
                meaning       = "Hùng hồn, diễn đạt lưu loát",
                definition    = "Fluent or persuasive in speaking or writing",
                example       = "She gave an eloquent speech at the ceremony.",
                notes         = "Tính từ"
            ),
            com.minlish.app.data.entity.Word(
                deckId        = deckId,
                word          = "Perseverance",
                pronunciation = "ˌpɜːsɪˈvɪərəns",
                meaning       = "Sự kiên trì, bền bỉ",
                definition    = "Continued effort despite difficulty or delay",
                example       = "Success requires perseverance and hard work.",
                notes         = "Danh từ không đếm được"
            ),
            com.minlish.app.data.entity.Word(
                deckId        = deckId,
                word          = "Versatile",
                pronunciation = "ˈvɜːsətaɪl",
                meaning       = "Linh hoạt, đa năng",
                definition    = "Able to adapt or be adapted to many functions",
                example       = "She is a versatile actress who can play any role.",
                notes         = "Tính từ"
            ),
            com.minlish.app.data.entity.Word(
                deckId        = deckId,
                word          = "Integrity",
                pronunciation = "ɪnˈteɡrɪti",
                meaning       = "Sự chính trực, liêm khiết",
                definition    = "The quality of being honest and having strong moral principles",
                example       = "He is known for his integrity and honesty.",
                notes         = "Danh từ không đếm được"
            ),
            com.minlish.app.data.entity.Word(
                deckId        = deckId,
                word          = "Endeavor",
                pronunciation = "ɪnˈdevər",
                meaning       = "Nỗ lực, cố gắng",
                definition    = "An attempt to achieve a goal",
                example       = "We must endeavor to finish the project on time.",
                notes         = "Vừa là danh từ vừa là động từ"
            )
        )

        wordDao.insertWords(defaultWords)
    }

    @Provides fun provideDeckDao(db: AppDatabase): DeckDao = db.deckDao()
    @Provides fun provideWordDao(db: AppDatabase): WordDao = db.wordDao()
}