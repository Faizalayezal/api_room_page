package com.example.api_room_page.upload.data.remote

import com.example.api_room_page.upload.domain.model.ImageUploadParam
import com.example.api_room_page.upload.domain.model.UploadResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.onUpload
import io.ktor.client.request.forms.MultiPartFormDataContent
import io.ktor.client.request.forms.formData
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders

/**
 * Ktor API Service to perform POST request with Bearer Auth, Multipart form data & upload progress listener
 */
class UploadApiService(
    private val httpClient: HttpClient
) {
    companion object {
        private const val BASE_URL = "https://dummyjson.com"
        private const val UPLOAD_ENDPOINT = "$BASE_URL/products/add"
    }

    suspend fun uploadImageWithMultipart(
        token: String,
        param: ImageUploadParam,
        onProgress: (bytesSent: Long, totalBytes: Long) -> Unit
    ): UploadResponse {
        return httpClient.post(UPLOAD_ENDPOINT) {
            // 1. Authorization Bearer Token Header
            header(HttpHeaders.Authorization, "Bearer $token")

            // 2. Track Upload Progress
            onUpload { bytesSentTotal, contentLength ->
                if (contentLength > 0) {
                    onProgress(bytesSentTotal, contentLength)
                }
            }

            // 3. Multipart Body Content (Text Params + File Bytes)
            setBody(
                MultiPartFormDataContent(
                    formData {
                        // Text Parameters
                        append("description", param.description)
                        append("category", param.category)

                        // Multipart Image Binary Part
                        append(
                            key = "image",
                            value = param.fileBytes,
                            headers = Headers.build {
                                append(HttpHeaders.ContentType, param.mimeType)
                                append(HttpHeaders.ContentDisposition, "filename=\"${param.fileName}\"")
                            }
                        )
                    }
                )
            )
        }.body()
    }
}
