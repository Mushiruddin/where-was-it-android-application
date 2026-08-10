package com.example.wherewasit

import android.app.Application
import com.example.wherewasit.data.AppDatabase
import com.example.wherewasit.data.ItemRepository

class WhereWasItApp : Application() {
    val database by lazy { AppDatabase.getDatabase(this) }
    val repository by lazy { ItemRepository(database.storedItemDao()) }
}
