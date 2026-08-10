package com.example.wherewasit.data

import kotlinx.coroutines.flow.Flow

class ItemRepository(private val dao: StoredItemDao) {
    fun getAllItems(): Flow<List<StoredItem>> = dao.getAllItems()

    fun searchItems(query: String): Flow<List<StoredItem>> = dao.searchByName(query)

    fun getItemById(id: Long): Flow<StoredItem?> = dao.getItemById(id)

    suspend fun insertItem(item: StoredItem): Long {
        return dao.insert(item)
    }

    suspend fun updateItem(item: StoredItem) {
        dao.update(item)
    }

    suspend fun deleteItem(id: Long) {
        dao.deleteById(id)
    }
}
