package com.example.api_room_page.upload.presentation.ui

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.api_room_page.upload.domain.model.UploadStatus
import com.example.api_room_page.upload.presentation.mvi.UploadUiEffect
import com.example.api_room_page.upload.presentation.mvi.UploadUiIntent
import com.example.api_room_page.upload.presentation.mvi.UploadViewModel
import kotlinx.coroutines.flow.collectLatest

/**
 * Jetpack Compose UI Screen for Multipart Image Upload using MVI Architecture
 */
@Composable
fun UploadImageScreen(
    viewModel: UploadViewModel,
    onNavigateBack: () -> Unit = {}
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    // Launcher for selecting an image from system gallery
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            val inputStream = context.contentResolver.openInputStream(it)
            val bytes = inputStream?.readBytes()
            val fileName = uri.lastPathSegment ?: "image_upload.jpg"

            if (bytes != null) {
                viewModel.handleIntent(UploadUiIntent.OnImageSelected(fileName, bytes))
            }
        }
    }

    // Collect MVI Side Effects
    LaunchedEffect(Unit) {
        viewModel.uiEffect.collectLatest { effect ->
            when (effect) {
                is UploadUiEffect.ShowToast -> {
                    Toast.makeText(context, effect.message, Toast.LENGTH_LONG).show()
                }
                is UploadUiEffect.ShowSnackbar -> {
                    snackbarHostState.showSnackbar(effect.message)
                }
                is UploadUiEffect.NavigateBack -> {
                    onNavigateBack()
                }
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Ktor Multipart Upload (MVI)",
                style = MaterialTheme.typography.headlineSmall
            )

            // Authorization Token Field
            OutlinedTextField(
                value = state.token,
                onValueChange = { viewModel.handleIntent(UploadUiIntent.OnTokenChanged(it)) },
                label = { Text("Authorization Token (Bearer)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // Description Field
            OutlinedTextField(
                value = state.description,
                onValueChange = { viewModel.handleIntent(UploadUiIntent.OnDescriptionChanged(it)) },
                label = { Text("Description") },
                modifier = Modifier.fillMaxWidth()
            )

            // Category Field
            OutlinedTextField(
                value = state.category,
                onValueChange = { viewModel.handleIntent(UploadUiIntent.OnCategoryChanged(it)) },
                label = { Text("Category") },
                modifier = Modifier.fillMaxWidth()
            )

            // Image Picker Button
            OutlinedButton(
                onClick = { imagePickerLauncher.launch("image/*") },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = state.selectedFileName?.let { "Selected: $it" } ?: "Select Image from Gallery"
                )
            }

            // Upload Progress Status View
            when (val status = state.uploadStatus) {
                is UploadStatus.Loading -> {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("Uploading... ${status.progressPercentage}%")
                            Spacer(modifier = Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { status.progressPercentage / 100f },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
                is UploadStatus.Success -> {
                    Text(
                        text = "Upload Completed Successfully!",
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
                is UploadStatus.Error -> {
                    Text(
                        text = "Error: ${status.message}",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                UploadStatus.Idle -> { /* Idle State */ }
            }

            // Upload POST Action Button
            Button(
                onClick = { viewModel.handleIntent(UploadUiIntent.OnUploadClicked) },
                enabled = !state.isUploading && state.selectedFileBytes != null,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (state.isUploading) {
                    CircularProgressIndicator(
                        modifier = Modifier.height(20.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Upload Image (POST Multipart)")
                }
            }

            // Reset Button
            OutlinedButton(
                onClick = { viewModel.handleIntent(UploadUiIntent.OnResetClicked) },
                enabled = !state.isUploading,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Reset Form")
            }
        }
    }
}
