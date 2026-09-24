package com.example.api_room_page.upload.presentation.mvi

import com.example.api_room_page.upload.domain.model.UploadStatus

/**
 * MVI Architecture Contract: UI State, User Intent, and Side Effects
 */

// 1. UI State
data class UploadUiState(
    val token: String = "sample_bearer_token_12345",
    val description: String = "",
    val category: String = "",
    val selectedFileName: String? = null,
    val selectedFileBytes: ByteArray? = null,
    val uploadStatus: UploadStatus = UploadStatus.Idle,
    val isUploading: Boolean = false
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as UploadUiState

        if (token != other.token) return false
        if (description != other.description) return false
        if (category != other.category) return false
        if (selectedFileName != other.selectedFileName) return false
        if (selectedFileBytes != null) {
            if (other.selectedFileBytes == null) return false
            if (!selectedFileBytes.contentEquals(other.selectedFileBytes)) return false
        } else if (other.selectedFileBytes != null) return false
        if (uploadStatus != other.uploadStatus) return false
        if (isUploading != other.isUploading) return false

        return true
    }

    override fun hashCode(): Int {
        var result = token.hashCode()
        result = 31 * result + description.hashCode()
        result = 31 * result + category.hashCode()
        result = 31 * result + (selectedFileName?.hashCode() ?: 0)
        result = 31 * result + (selectedFileBytes?.contentHashCode() ?: 0)
        result = 31 * result + uploadStatus.hashCode()
        result = 31 * result + isUploading.hashCode()
        return result
    }
}

// 2. User Intent (Actions)
sealed interface UploadUiIntent {
    data class OnTokenChanged(val token: String) : UploadUiIntent
    data class OnDescriptionChanged(val description: String) : UploadUiIntent
    data class OnCategoryChanged(val category: String) : UploadUiIntent
    data class OnImageSelected(val fileName: String, val bytes: ByteArray) : UploadUiIntent
    data object OnUploadClicked : UploadUiIntent
    data object OnResetClicked : UploadUiIntent
}

// 3. UI Side Effect (One-off events)
sealed interface UploadUiEffect {
    data class ShowToast(val message: String) : UploadUiEffect
    data class ShowSnackbar(val message: String) : UploadUiEffect
    data object NavigateBack : UploadUiEffect
}
