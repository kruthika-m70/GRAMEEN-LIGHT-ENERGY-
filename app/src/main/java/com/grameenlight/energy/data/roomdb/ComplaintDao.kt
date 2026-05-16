package com.grameenlight.energy.data.roomdb

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface ComplaintDao {
    @Query("SELECT * FROM complaints ORDER BY timestamp DESC")
    fun observeComplaints(): Flow<List<ComplaintEntity>>

    @Query("SELECT * FROM complaints WHERE synced = 0 ORDER BY timestamp ASC")
    suspend fun unsyncedComplaints(): List<ComplaintEntity>

    @Query("SELECT COUNT(*) FROM complaints")
    suspend fun complaintCount(): Int

    @Upsert
    suspend fun upsertComplaint(complaint: ComplaintEntity)

    @Upsert
    suspend fun upsertComplaints(complaints: List<ComplaintEntity>)

    @Query("UPDATE complaints SET synced = 1 WHERE complaintId = :complaintId")
    suspend fun markSynced(complaintId: String)
}
