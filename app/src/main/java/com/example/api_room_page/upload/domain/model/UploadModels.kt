package com.example.api_room_page.upload.domain.model

import kotlinx.serialization.Serializable

/**
 * Data model for API Upload Response
 */
@Serializable
data class UploadResponse(
    val id: Int? = null,
    val title: String? = null,
    val imageUrl: String? = null,
    val message: String? = null
)

/**
 * Parameters for uploading an image via Multipart
 */
data class ImageUploadParam(
    val fileName: String,
    val fileBytes: ByteArray,
    val description: String,
    val category: String,
    val mimeType: String = "image/jpeg"
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as ImageUploadParam

        if (fileName != other.fileName) return false
        if (!fileBytes.contentEquals(other.fileBytes)) return false
        if (description != other.description) return false
        if (category != other.category) return false
        if (mimeType != other.mimeType) return false

        return true
    }

    override fun hashCode(): Int {
        var result = fileName.hashCode()
        result = 31 * result + fileBytes.contentHashCode()
        result = 31 * result + description.hashCode()
        result = 31 * result + category.hashCode()
        result = 31 * result + mimeType.hashCode()
        return result
    }
}

/**
 * Sealed interface representing upload progress and status states
 */
sealed interface UploadStatus {
    data object Idle : UploadStatus
    data class Loading(val progressPercentage: Int) : UploadStatus
    data class Success(val response: UploadResponse) : UploadStatus
    data class Error(val message: String) : UploadStatus
}
