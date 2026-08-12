package com.example.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface HoroscopeDao {
    @Query("SELECT * FROM saved_horoscopes ORDER BY savedAtTimestamp DESC")
    fun getAllSavedHoroscopes(): Flow<List<SavedHoroscopeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveHoroscope(entity: SavedHoroscopeEntity)

    @Query("DELETE FROM saved_horoscopes WHERE id = :id")
    suspend fun deleteHoroscopeById(id: String)

    @Query("SELECT EXISTS(SELECT 1 FROM saved_horoscopes WHERE id = :id)")
    suspend fun isHoroscopeSaved(id: String): Boolean
}

@Dao
interface TarotDao {
    @Query("SELECT * FROM tarot_readings ORDER BY timestamp DESC")
    fun getAllTarotReadings(): Flow<List<TarotReadingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveTarotReading(reading: TarotReadingEntity)

    @Query("SELECT * FROM tarot_readings WHERE dateIso = :dateIso LIMIT 1")
    suspend fun getReadingForDate(dateIso: String): TarotReadingEntity?
}

@Dao
interface JournalDao {
    @Query("SELECT * FROM cosmic_journals ORDER BY timestamp DESC")
    fun getAllJournals(): Flow<List<CosmicJournalEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJournal(journal: CosmicJournalEntity)

    @Query("DELETE FROM cosmic_journals WHERE id = :id")
    suspend fun deleteJournalById(id: Int)
}

@Dao
interface ProfileDao {
    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    fun getUserProfile(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    suspend fun getUserProfileDirect(): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveUserProfile(profile: UserProfileEntity)
}
