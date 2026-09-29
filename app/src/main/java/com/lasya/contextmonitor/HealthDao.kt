package com.lasya.contextmonitor

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

// this app performs all the database operations on the health_records table
@Dao
interface HealthDao {

    // upload the symptoms from activity 2, it adds one row and returns new row's id
    @Insert
    suspend fun insert(record: HealthRecord): Long

    //it deletes all the recorded data from activity 0, removes every row and returns how many were deleted
    @Query("DELETE FROM health_records")
    suspend fun deleteAll(): Int

    // this has number of stored rows
    @Query("SELECT COUNT(*) FROM health_records")
    suspend fun count(): Int

}