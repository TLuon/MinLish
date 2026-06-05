package com.minlish.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.minlish.app.data.dao.DeckDao
import com.minlish.app.data.dao.WordDao
import com.minlish.app.data.entity.Deck
import com.minlish.app.data.entity.Word

@Database(
    entities = [Deck::class, Word::class],
    version  = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun deckDao(): DeckDao
    abstract fun wordDao(): WordDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "minlish.db"
                )
                    .fallbackToDestructiveMigration()  // ← thêm dòng này
                    .build().also { INSTANCE = it }
            }
    }
}