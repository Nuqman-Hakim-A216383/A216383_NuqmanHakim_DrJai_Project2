package com.example.a216383_nuqmanhakim_drjai_project2.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AduanDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(aduan: AduanEntity)

    @Query("SELECT * FROM aduan_table ORDER BY id DESC")
    fun getAllAduan(): Flow<List<AduanEntity>>

    @Update
    suspend fun update(aduan: AduanEntity)

    @Delete
    suspend fun delete(aduan: AduanEntity)

    @Query("DELETE FROM aduan_table")
    suspend fun deleteAll()
}
