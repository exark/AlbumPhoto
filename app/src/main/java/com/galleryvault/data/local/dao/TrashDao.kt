package com.galleryvault.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.galleryvault.data.local.entity.TrashEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TrashDao {

    @Query("SELECT * FROM trash ORDER BY dateDeleted DESC")
    fun getAllTrash(): Flow<List<TrashEntity>>

    @Query("SELECT * FROM trash WHERE id = :id")
    suspend fun getTrashById(id: Long): TrashEntity?

    @Query("SELECT * FROM trash WHERE dateDeleted < :timestamp")
    suspend fun getTrashOlderThan(timestamp: Long): List<TrashEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(trash: TrashEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<TrashEntity>)

    @Delete
    suspend fun delete(trash: TrashEntity)

    @Query("DELETE FROM trash WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM trash WHERE id IN (:ids)")
    suspend fun deleteByIds(ids: List<Long>)

    @Query("DELETE FROM trash")
    suspend fun deleteAll()

    @Query("SELECT COUNT(*) FROM trash")
    suspend fun getCount(): Int
}
