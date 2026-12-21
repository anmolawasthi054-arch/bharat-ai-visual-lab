package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface VaultDao {
    @Query("SELECT * FROM revision_vault ORDER BY timestamp DESC")
    fun getAllSnapshots(): Flow<List<VaultEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSnapshot(snapshot: VaultEntity)

    @Query("DELETE FROM revision_vault WHERE id = :id")
    suspend fun deleteById(id: Int)
}
