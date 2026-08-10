package com.example.wherewasit.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "items")
data class StoredItem(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val itemImageUri: String,      // URI to item photo in app storage
    val locationImageUri: String,  // URI to location photo in app storage
    val locationDescription: String,
    val createdAt: Long = System.currentTimeMillis()
)
