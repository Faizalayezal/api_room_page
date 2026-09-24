package com.example.api_room_page.upload.domain.usecase

import com.example.api_room_page.upload.domain.model.ImageUploadParam
import com.example.api_room_page.upload.domain.model.UploadStatus
import com.example.api_room_page.upload.domain.repository.ImageUploadRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/**
 * Clean Architecture UseCase for uploading image with validations
 */
class UploadImageUseCase(
    private val repository: ImageUploadRepository
) {
    operator fun invoke(
        token: String,
        param: ImageUploadParam
    ): Flow<UploadStatus> {
        if (token.isBlank()) {
            return flowOf(UploadStatus.Error("Authorization token cannot be empty."))
        }
        if (param.fileBytes.isEmpty()) {
            return flowOf(UploadStatus.Error("Please select a valid image file to upload."))
        }
        return repository.uploadImage(token, param)
    }
}
