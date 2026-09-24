package com.example.api_room_page.upload.data.repository

import com.example.api_room_page.upload.data.remote.UploadApiService
import com.example.api_room_page.upload.domain.model.ImageUploadParam
import com.example.api_room_page.upload.domain.model.UploadStatus
import com.example.api_room_page.upload.domain.repository.ImageUploadRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.flowOn

/**
 * Implementation of ImageUploadRepository using UploadApiService and Flow
 */
class ImageUploadRepositoryImpl(
    private val apiService: UploadApiService
) : ImageUploadRepository {

    override fun uploadImage(
        token: String,
        param: ImageUploadParam
    ): Flow<UploadStatus> = channelFlow {
        // Emit initial loading status
        send(UploadStatus.Loading(progressPercentage = 0))

        try {
            val response = apiService.uploadImageWithMultipart(
                token = token,
                param = param,
                onProgress = { bytesSent, totalBytes ->
                    val percentage = ((bytesSent.toDouble() / totalBytes.toDouble()) * 100).toInt()
                    trySend(UploadStatus.Loading(progressPercentage = percentage))
                }
            )
            send(UploadStatus.Success(response = response))
        } catch (e: Exception) {
            send(UploadStatus.Error(message = e.localizedMessage ?: "Upload failed unexpectedly."))
        }
    }.flowOn(Dispatchers.IO)
}
