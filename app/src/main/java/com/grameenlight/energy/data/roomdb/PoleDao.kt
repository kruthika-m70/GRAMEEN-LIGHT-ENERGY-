package com.grameenlight.energy.data.roomdb

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface PoleDao {
    @Query("SELECT * FROM poles ORDER BY number ASC")
    fun observePoles(): Flow<List<PoleEntity>>

    @Query("SELECT COUNT(*) FROM poles")
    suspend fun poleCount(): Int

    @Upsert
    suspend fun upsertPole(pole: PoleEntity)

    @Upsert
    suspend fun upsertPoles(poles: List<PoleEntity>)
}
