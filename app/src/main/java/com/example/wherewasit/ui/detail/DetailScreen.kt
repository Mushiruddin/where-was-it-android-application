package com.example.wherewasit.ui.detail

import android.Manifest
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.wherewasit.WhereWasItApp
import com.example.wherewasit.ui.components.FullScreenImageDialog
import com.example.wherewasit.util.ImageUtils
import androidx.compose.foundation.clickable

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    itemId: Long,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val app = context.applicationContext as WhereWasItApp
    val viewModel: DetailViewModel = viewModel(
        factory = DetailViewModelFactory(itemId, app.repository)
    )

    val item by viewModel.item.collectAsStateWithLifecycle()

    var showDeleteDialog by remember { mutableStateOf(false) }
    
    var isEditingName by remember { mutableStateOf(false) }
    var editNameText by remember { mutableStateOf("") }
    
    var isEditingLocation by remember { mutableStateOf(false) }
    var editLocationText by remember { mutableStateOf("") }

    var currentTempUri by remember { mutableStateOf<Uri?>(null) }
    var isReplacingItemImage by remember { mutableStateOf(false) }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && currentTempUri != null) {
            if (isReplacingItemImage) {
                viewModel.replaceItemImage(context, currentTempUri!!)
            } else {
                viewModel.replaceLocationImage(context, currentTempUri!!)
            }
        }
    }

    var pendingCameraForItem by remember { mutableStateOf<Boolean?>(null) }
    var fullscreenImageUri by remember { mutableStateOf<String?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            pendingCameraForItem?.let { forItem ->
                isReplacingItemImage = forItem
                val tempFile = ImageUtils.createTempImageFile(context)
                val uri = ImageUtils.getUriForFile(context, tempFile)
                currentTempUri = uri
                cameraLauncher.launch(uri)
            }
        } else {
            Toast.makeText(context, "Camera permission is required to take photos", Toast.LENGTH_SHORT).show()
        }
        pendingCameraForItem = null
    }

    fun launchCamera(forItem: Boolean) {
        pendingCameraForItem = forItem
        permissionLauncher.launch(Manifest.permission.CAMERA)
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Item?") },
            text = { Text("Are you sure you want to delete this item? This cannot be undone.") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    viewModel.deleteItem(context) {
                        onNavigateBack()
                    }
                }) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Item Details") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                    }
                }
            )
        }
    ) { paddingValues ->
        if (item != null) {
            val storedItem = item!!
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Item Name Header
                if (isEditingName) {
                    OutlinedTextField(
                        value = editNameText,
                        onValueChange = { editNameText = it },
                        label = { Text("Item Name") },
                        modifier = Modifier.fillMaxWidth(),
                        trailingIcon = {
                            TextButton(onClick = {
                                viewModel.updateName(editNameText)
                                isEditingName = false
                            }) { Text("Save") }
                        }
                    )
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = storedItem.name,
                            style = MaterialTheme.typography.headlineMedium
                        )
                        IconButton(onClick = {
                            editNameText = storedItem.name
                            isEditingName = true
                        }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit Name")
                        }
                    }
                }

                // Item Image
                Box(modifier = Modifier.fillMaxWidth()) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(storedItem.itemImageUri)
                            .crossfade(true)
                            .build(),
                        contentDescription = "Item Image",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(250.dp)
                            .clickable { fullscreenImageUri = storedItem.itemImageUri }
                    )
                    SmallFloatingActionButton(
                        onClick = { launchCamera(forItem = true) },
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(8.dp)
                    ) {
                        Icon(Icons.Default.PhotoCamera, contentDescription = "Replace Item Image")
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                Text("Stored At", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)

                // Location Description
                if (isEditingLocation) {
                    OutlinedTextField(
                        value = editLocationText,
                        onValueChange = { editLocationText = it },
                        label = { Text("Location Description") },
                        modifier = Modifier.fillMaxWidth(),
                        trailingIcon = {
                            TextButton(onClick = {
                                viewModel.updateLocationDescription(editLocationText)
                                isEditingLocation = false
                            }) { Text("Save") }
                        }
                    )
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = storedItem.locationDescription,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = {
                            editLocationText = storedItem.locationDescription
                            isEditingLocation = true
                        }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit Location Description")
                        }
                    }
                }

                // Location Image
                Box(modifier = Modifier.fillMaxWidth()) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(storedItem.locationImageUri)
                            .crossfade(true)
                            .build(),
                        contentDescription = "Location Image",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(250.dp)
                            .clickable { fullscreenImageUri = storedItem.locationImageUri }
                    )
                    SmallFloatingActionButton(
                        onClick = { launchCamera(forItem = false) },
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(8.dp)
                    ) {
                        Icon(Icons.Default.PhotoCamera, contentDescription = "Replace Location Image")
                    }
                }
                
                Spacer(modifier = Modifier.height(32.dp))
            }

            if (fullscreenImageUri != null) {
                FullScreenImageDialog(
                    imageUri = fullscreenImageUri!!,
                    onDismiss = { fullscreenImageUri = null }
                )
            }
        } else {
            // Loading or not found state
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
    }
}
