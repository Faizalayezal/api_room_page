package com.example.api_room_page.upload.di

import com.example.api_room_page.upload.data.remote.UploadApiService
import com.example.api_room_page.upload.data.repository.ImageUploadRepositoryImpl
import com.example.api_room_page.upload.domain.repository.ImageUploadRepository
import com.example.api_room_page.upload.domain.usecase.UploadImageUseCase
import com.example.api_room_page.upload.presentation.mvi.UploadViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

/**
 * Koin Dependency Injection Module for Upload Feature
 */
val uploadKoinModule = module {
    // 1. Ktor Api Service Singleton
    single { UploadApiService(httpClient = get()) }

    // 2. Repository Binding
    single<ImageUploadRepository> { ImageUploadRepositoryImpl(apiService = get()) }

    // 3. Domain UseCase Factory
    factory { UploadImageUseCase(repository = get()) }

    // 4. MVI ViewModel Instance
    viewModel { UploadViewModel(uploadImageUseCase = get()) }
}
