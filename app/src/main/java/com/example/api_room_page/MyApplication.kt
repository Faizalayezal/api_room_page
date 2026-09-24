package com.example.api_room_page

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache
import com.example.api_room_page.upload.di.uploadKoinModule
import dagger.hilt.android.HiltAndroidApp
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

@HiltAndroidApp
class MyApplication : Application(), ImageLoaderFactory {

   /* override fun onCreate() {
        super.onCreate()

        // Initialize Koin and pass uploadKoinModule
        startKoin {
            androidContext(this@MyApplication)
            modules(uploadKoinModule)
        }
    }*/

    override fun newImageLoader(): ImageLoader {
        return ImageLoader.Builder(this)
            .diskCache {
                DiskCache.Builder()
                    //.directory(cacheDir.resolve("image_cache"))
                    .directory(filesDir.resolve("image_cache"))
                    .maxSizeBytes(250L * 1024 * 1024) // 250MB cache
                    .build()
            }
            .memoryCache {
                MemoryCache.Builder(this)
                    .maxSizePercent(0.25)
                    .build()
            }
            .respectCacheHeaders(false)   // IMPORTANT
            .build()
    }
}