package com.example.api_room_page.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.ExperimentalPagingApi
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.example.api_room_page.data.ProductRepository
import com.example.api_room_page.data.local.AppDatabase
import com.example.api_room_page.data.local.ProductEntity
import com.example.api_room_page.data.remote.NetworkMonitor
import com.example.api_room_page.paging.ProductRemoteMediator
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import javax.inject.Inject

@HiltViewModel
class ProductViewModel @Inject constructor(
    //private val api: ProductApi,
    private val repository: ProductRepository,
    private val db: AppDatabase,
    @ApplicationContext private val context: Context
) : ViewModel() {


    private val networkMonitor = NetworkMonitor(context)

    @OptIn(ExperimentalPagingApi::class)
    val productsFlow: Flow<PagingData<ProductEntity>> =
        networkMonitor.status
            .flatMapLatest {
                Pager(
                    config = PagingConfig(pageSize = 20, enablePlaceholders = false),
                    remoteMediator = ProductRemoteMediator(repository, db),
                    pagingSourceFactory = { db.productDao().pagingSource() }
                ).flow
            }
            .cachedIn(viewModelScope)
}
