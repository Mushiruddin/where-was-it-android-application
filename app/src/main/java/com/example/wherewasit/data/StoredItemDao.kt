package com.example.wherewasit.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface StoredItemDao {
    @Query("SELECT * FROM items ORDER BY createdAt DESC")
    fun getAllItems(): Flow<List<StoredItem>>

    @Query("SELECT * FROM items WHERE name LIKE '%' || :query || '%' ORDER BY createdAt DESC")
    fun searchByName(query: String): Flow<List<StoredItem>>

    @Query("SELECT * FROM items WHERE id = :id")
    fun getItemById(id: Long): Flow<StoredItem?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: StoredItem): Long

    @Update
    suspend fun update(item: StoredItem)

    @Query("DELETE FROM items WHERE id = :id")
    suspend fun deleteById(id: Long)
}
