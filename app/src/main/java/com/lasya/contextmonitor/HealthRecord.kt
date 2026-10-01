package com.lasya.contextmonitor

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

// table: one row per check-up is heart rate + respiratory rate + 10 symptom ratings
// Generative AI Used: Claude (Anthropic, September 2026) - helped with the Room syntax for the database (entity, DAO and database class; logic is my own)
// reference used: https://developer.android.com/training/data-storage/room
@Entity(tableName = "health_records")
data class HealthRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "timestamp") val timestamp: Long = System.currentTimeMillis(),

    // Vital signs (from Activity 1)
    @ColumnInfo(name = "heart_rate") val heartRate: Int,
    @ColumnInfo(name = "respiratory_rate") val respiratoryRate: Int,

    // Symptoms (from Activity 2): 0-5 rating, 0 when not reported
    @ColumnInfo(name = "nausea") val nausea: Int = 0,
    @ColumnInfo(name = "headache") val headache: Int = 0,
    @ColumnInfo(name = "diarrhea") val diarrhea: Int = 0,
    @ColumnInfo(name = "sore_throat") val soreThroat: Int = 0,
    @ColumnInfo(name = "fever") val fever: Int = 0,
    @ColumnInfo(name = "muscle_ache") val muscleAche: Int = 0,
    @ColumnInfo(name = "loss_of_smell_or_taste") val lossOfSmellOrTaste: Int = 0,
    @ColumnInfo(name = "cough") val cough: Int = 0,
    @ColumnInfo(name = "shortness_of_breath") val shortnessOfBreath: Int = 0,
    @ColumnInfo(name = "feeling_tired") val feelingTired: Int = 0,
)