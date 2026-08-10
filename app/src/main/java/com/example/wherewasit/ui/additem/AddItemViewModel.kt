package com.example.wherewasit.ui.additem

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

class AddItemViewModel(private val repository: ItemRepository) : ViewModel() {

    private val _itemImageUri = MutableStateFlow<Uri?>(null)
    val itemImageUri: StateFlow<Uri?> = _itemImageUri.asStateFlow()

    private val _itemName = MutableStateFlow("")
    val itemName: StateFlow<String> = _itemName.asStateFlow()

    private val _locationImageUri = MutableStateFlow<Uri?>(null)
    val locationImageUri: StateFlow<Uri?> = _locationImageUri.asStateFlow()

    private val _locationDescription = MutableStateFlow("")
    val locationDescription: StateFlow<String> = _locationDescription.asStateFlow()

    fun updateItemImage(uri: Uri?) {
        _itemImageUri.value = uri
    }

    fun updateItemName(name: String) {
        _itemName.value = name
    }

    fun updateLocationImage(uri: Uri?) {
        _locationImageUri.value = uri
    }

    fun updateLocationDescription(description: String) {
        _locationDescription.value = description
    }

    fun saveItem(context: Context, onComplete: () -> Unit) {
        viewModelScope.launch {
            val iImageUri = _itemImageUri.value ?: return@launch
            val lImageUri = _locationImageUri.value ?: return@launch

            // Offload heavy image compression and disk I/O to the background thread
            val (finalItemImage, finalLocationImage) = withContext(Dispatchers.IO) {
                val img1 = ImageUtils.copyImageToAppStorage(context, iImageUri)
                val img2 = ImageUtils.copyImageToAppStorage(context, lImageUri)
                Pair(img1, img2)
            }

            if (finalItemImage != null && finalLocationImage != null) {
                val item = StoredItem(
                    name = _itemName.value,
                    itemImageUri = finalItemImage.toString(),
                    locationImageUri = finalLocationImage.toString(),
                    locationDescription = _locationDescription.value
                )
                repository.insertItem(item)
                onComplete()
            }
        }
    }
}

class AddItemViewModelFactory(private val repository: ItemRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AddItemViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AddItemViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
