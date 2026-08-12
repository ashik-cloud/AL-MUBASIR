package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        SavedHoroscopeEntity::class,
        TarotReadingEntity::class,
        CosmicJournalEntity::class,
        UserProfileEntity::class,
        ProductEntity::class,
        OrderEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class Star365Database : RoomDatabase() {
    abstract fun horoscopeDao(): HoroscopeDao
    abstract fun tarotDao(): TarotDao
    abstract fun journalDao(): JournalDao
    abstract fun profileDao(): ProfileDao
    abstract fun productDao(): ProductDao
    abstract fun orderDao(): OrderDao

    companion object {
        @Volatile
        private var INSTANCE: Star365Database? = null

        fun getDatabase(context: Context): Star365Database {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    Star365Database::class.java,
                    "star365_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
