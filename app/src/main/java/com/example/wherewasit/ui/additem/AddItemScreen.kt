package com.example.wherewasit.ui.additem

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
import androidx.compose.material.icons.filled.CameraAlt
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
import com.example.wherewasit.util.ImageUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddItemScreen(
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val app = context.applicationContext as WhereWasItApp
    val viewModel: AddItemViewModel = viewModel(
        factory = AddItemViewModelFactory(app.repository)
    )

    val itemImageUri by viewModel.itemImageUri.collectAsStateWithLifecycle()
    val itemName by viewModel.itemName.collectAsStateWithLifecycle()
    val locationImageUri by viewModel.locationImageUri.collectAsStateWithLifecycle()
    val locationDescription by viewModel.locationDescription.collectAsStateWithLifecycle()

    var currentTempUri by remember { mutableStateOf<Uri?>(null) }
    var isCapturingItemImage by remember { mutableStateOf(false) }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && currentTempUri != null) {
            if (isCapturingItemImage) {
                viewModel.updateItemImage(currentTempUri)
            } else {
                viewModel.updateLocationImage(currentTempUri)
            }
        }
    }

    // Pending action: which camera to launch after permission is granted
    var pendingCameraForItem by remember { mutableStateOf<Boolean?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            pendingCameraForItem?.let { forItem ->
                isCapturingItemImage = forItem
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

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Add New Item") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Item Info
            Text("1. What is the item?", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = itemName,
                onValueChange = viewModel::updateItemName,
                label = { Text("Item Name") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            
            Button(
                onClick = { launchCamera(forItem = true) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.CameraAlt, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(if (itemImageUri == null) "Take Photo of Item" else "Retake Photo of Item")
            }

            if (itemImageUri != null) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(itemImageUri)
                        .crossfade(true)
                        .build(),
                    contentDescription = "Item Image",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                )
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            // Location Info
            Text("2. Where is it stored?", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = locationDescription,
                onValueChange = viewModel::updateLocationDescription,
                label = { Text("Location Description") },
                modifier = Modifier.fillMaxWidth()
            )
            
            Button(
                onClick = { launchCamera(forItem = false) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.CameraAlt, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(if (locationImageUri == null) "Take Photo of Location" else "Retake Photo of Location")
            }

            if (locationImageUri != null) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(locationImageUri)
                        .crossfade(true)
                        .build(),
                    contentDescription = "Location Image",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            val isFormValid = itemName.isNotBlank() && itemImageUri != null && 
                    locationDescription.isNotBlank() && locationImageUri != null

            Button(
                onClick = {
                    viewModel.saveItem(context) {
                        onNavigateBack()
                    }
                },
                enabled = isFormValid,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text("Save Item")
            }
        }
    }
}
