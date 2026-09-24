package com.example.api_room_page.upload.domain.repository

import com.example.api_room_page.upload.domain.model.ImageUploadParam
import com.example.api_room_page.upload.domain.model.UploadStatus
import kotlinx.coroutines.flow.Flow

/**
 * Domain layer repository interface for image upload
 */
interface ImageUploadRepository {
    fun uploadImage(
        token: String,
        param: ImageUploadParam
    ): Flow<UploadStatus>
}
