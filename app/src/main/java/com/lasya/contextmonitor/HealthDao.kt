package com.lasya.contextmonitor

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

// Database operations on the health_records table
// reference used: https://developer.android.com/training/data-storage/room
@Dao
interface HealthDao {

    // UPLOAD SYMPTOMS (Activity 2) adds one row and returns its id
    @Insert
    suspend fun insert(record: HealthRecord): Long

    // Delete all recorded data (Activity 0): removes every row and returns how many were deleted
    @Query("DELETE FROM health_records")
    suspend fun deleteAll(): Int

    // Number of stored rows are shown on the home screen
    @Query("SELECT COUNT(*) FROM health_records")
    suspend fun count(): Int
}