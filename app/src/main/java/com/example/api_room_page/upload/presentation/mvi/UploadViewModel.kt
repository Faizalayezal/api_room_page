package com.example.api_room_page.upload.presentation.mvi

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.api_room_page.upload.domain.model.ImageUploadParam
import com.example.api_room_page.upload.domain.model.UploadStatus
import com.example.api_room_page.upload.domain.usecase.UploadImageUseCase
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * MVI ViewModel managing state transitions, handling intents, and emitting side effects
 */
class UploadViewModel(
    private val uploadImageUseCase: UploadImageUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(UploadUiState())
    val uiState: StateFlow<UploadUiState> = _uiState.asStateFlow()

    private val _uiEffect = MutableSharedFlow<UploadUiEffect>()
    val uiEffect: SharedFlow<UploadUiEffect> = _uiEffect.asSharedFlow()

    fun handleIntent(intent: UploadUiIntent) {
        when (intent) {
            is UploadUiIntent.OnTokenChanged -> {
                _uiState.update { it.copy(token = intent.token) }
            }
            is UploadUiIntent.OnDescriptionChanged -> {
                _uiState.update { it.copy(description = intent.description) }
            }
            is UploadUiIntent.OnCategoryChanged -> {
                _uiState.update { it.copy(category = intent.category) }
            }
            is UploadUiIntent.OnImageSelected -> {
                _uiState.update {
                    it.copy(
                        selectedFileName = intent.fileName,
                        selectedFileBytes = intent.bytes
                    )
                }
            }
            is UploadUiIntent.OnUploadClicked -> {
                executeUpload()
            }
            is UploadUiIntent.OnResetClicked -> {
                resetState()
            }
        }
    }

    private fun executeUpload() {
        val currentState = _uiState.value

        val bytes = currentState.selectedFileBytes
        val fileName = currentState.selectedFileName

        if (bytes == null || fileName == null) {
            viewModelScope.launch {
                _uiEffect.emit(UploadUiEffect.ShowSnackbar("Please select an image file first."))
            }
            return
        }

        val param = ImageUploadParam(
            fileName = fileName,
            fileBytes = bytes,
            description = currentState.description,
            category = currentState.category
        )

        viewModelScope.launch {
            uploadImageUseCase(
                token = currentState.token,
                param = param
            ).collect { status ->
                when (status) {
                    is UploadStatus.Idle -> {
                        _uiState.update { it.copy(isUploading = false, uploadStatus = status) }
                    }
                    is UploadStatus.Loading -> {
                        _uiState.update { it.copy(isUploading = true, uploadStatus = status) }
                    }
                    is UploadStatus.Success -> {
                        _uiState.update { it.copy(isUploading = false, uploadStatus = status) }
                        _uiEffect.emit(
                            UploadUiEffect.ShowToast("Upload Successful! Response ID: ${status.response.id ?: 1}")
                        )
                    }
                    is UploadStatus.Error -> {
                        _uiState.update { it.copy(isUploading = false, uploadStatus = status) }
                        _uiEffect.emit(
                            UploadUiEffect.ShowSnackbar("Upload Failed: ${status.message}")
                        )
                    }
                }
            }
        }
    }

    private fun resetState() {
        _uiState.update { UploadUiState() }
    }
}
