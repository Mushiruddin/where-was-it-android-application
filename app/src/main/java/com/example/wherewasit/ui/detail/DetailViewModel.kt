package com.example.wherewasit.ui.detail

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.wherewasit.data.ItemRepository
import com.example.wherewasit.data.StoredItem
import com.example.wherewasit.util.ImageUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class DetailViewModel(
    private val itemId: Long,
    private val repository: ItemRepository
) : ViewModel() {

    private val _item = MutableStateFlow<StoredItem?>(null)
    val item: StateFlow<StoredItem?> = _item.asStateFlow()

    init {
        viewModelScope.launch {
            repository.getItemById(itemId).collect {
                _item.value = it
            }
        }
    }

    fun deleteItem(context: Context, onComplete: () -> Unit) {
        viewModelScope.launch {
            val currentItem = _item.value ?: return@launch
            withContext(Dispatchers.IO) {
                ImageUtils.deleteImage(context, currentItem.itemImageUri)
                ImageUtils.deleteImage(context, currentItem.locationImageUri)
            }
            repository.deleteItem(currentItem.id)
            onComplete()
        }
    }

    fun updateName(newName: String) {
        val currentItem = _item.value ?: return
        viewModelScope.launch {
            repository.updateItem(currentItem.copy(name = newName))
        }
    }

    fun updateLocationDescription(newDesc: String) {
        val currentItem = _item.value ?: return
        viewModelScope.launch {
            repository.updateItem(currentItem.copy(locationDescription = newDesc))
        }
    }

    fun replaceItemImage(context: Context, newUri: Uri) {
        val currentItem = _item.value ?: return
        viewModelScope.launch {
            val finalUri = withContext(Dispatchers.IO) {
                ImageUtils.copyImageToAppStorage(context, newUri)
            }
            if (finalUri != null) {
                withContext(Dispatchers.IO) {
                    ImageUtils.deleteImage(context, currentItem.itemImageUri)
                }
                repository.updateItem(currentItem.copy(itemImageUri = finalUri.toString()))
            }
        }
    }

    fun replaceLocationImage(context: Context, newUri: Uri) {
        val currentItem = _item.value ?: return
        viewModelScope.launch {
            val finalUri = withContext(Dispatchers.IO) {
                ImageUtils.copyImageToAppStorage(context, newUri)
            }
            if (finalUri != null) {
                withContext(Dispatchers.IO) {
                    ImageUtils.deleteImage(context, currentItem.locationImageUri)
                }
                repository.updateItem(currentItem.copy(locationImageUri = finalUri.toString()))
            }
        }
    }
}

class DetailViewModelFactory(
    private val itemId: Long,
    private val repository: ItemRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DetailViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return DetailViewModel(itemId, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
