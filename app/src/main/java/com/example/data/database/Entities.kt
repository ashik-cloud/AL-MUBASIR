package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_horoscopes")
data class SavedHoroscopeEntity(
    @PrimaryKey val id: String, // e.g. "2026-08-07_LEO"
    val dateIso: String,
    val signName: String,
    val overallScore: Int,
    val loveScore: Int,
    val loveText: String,
    val careerScore: Int,
    val careerText: String,
    val energyScore: Int,
    val energyText: String,
    val luckyNumber: Int,
    val luckyColor: String,
    val luckyTime: String,
    val affirmation: String,
    val moonPhase: String,
    val savedAtTimestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "tarot_readings")
data class TarotReadingEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val dateIso: String,
    val cardName: String,
    val isUpright: Boolean,
    val keywordsJson: String,
    val meaningText: String,
    val cosmicAdviceText: String,
    val userNotes: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "cosmic_journals")
data class CosmicJournalEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val dateIso: String,
    val moodEmoji: String,
    val intentionText: String,
    val gratitudeText: String,
    val cosmicObservation: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val name: String,
    val birthYear: Int,
    val birthMonth: Int,
    val birthDay: Int,
    val birthHour: Int,
    val birthMinute: Int,
    val birthCity: String,
    val sunSignName: String,
    val moonSignName: String,
    val risingSignName: String
)
