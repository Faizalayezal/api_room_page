package com.example.api_room_page.paging

import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.RemoteMediator
import androidx.paging.RemoteMediator.MediatorResult.Success
import androidx.paging.RemoteMediator.MediatorResult.Error
import androidx.paging.PagingState
import androidx.room.withTransaction
import com.example.api_room_page.data.ProductRepository
import com.example.api_room_page.data.local.AppDatabase
import com.example.api_room_page.data.local.ProductEntity
import com.example.api_room_page.data.local.RemoteKeys
import io.github.aakira.napier.Napier
import java.io.IOException
import javax.inject.Inject

private const val NETWORK_PAGE_SIZE = 20

@OptIn(ExperimentalPagingApi::class)
class ProductRemoteMediator @Inject constructor(
    //private val api: ProductApi,
    private val repository: ProductRepository,
    private val db: AppDatabase
) : RemoteMediator<Int, ProductEntity>() {
    override suspend fun load(loadType: LoadType, state: PagingState<Int, ProductEntity>): MediatorResult {
        try {
            val page = when (loadType) {
                LoadType.REFRESH -> 0
                LoadType.PREPEND -> return Success(endOfPaginationReached = true)
                LoadType.APPEND -> {
                   // val lastItem = state.lastItemOrNull()
                   // if (lastItem == null) 0 else (lastItem.id / NETWORK_PAGE_SIZE)
                    val remoteKey = db.remoteKeysDao().getLastKey()
                    remoteKey?.nextKey ?: return Success(endOfPaginationReached = true)
                }
            }

            val skip = page * NETWORK_PAGE_SIZE
            val response = repository.fetch(NETWORK_PAGE_SIZE, skip)
            val products = response.products.map { dto ->
                ProductEntity(
                    id = dto.id,
                    title = dto.title,
                    description = dto.description,
                    price = dto.price,
                    thumbnail = dto.thumbnail
                )
            }

            val endOfPaginationReached = products.isEmpty()

            db.withTransaction {
                if (loadType == LoadType.REFRESH) {
                    db.remoteKeysDao().clearRemoteKeys()
                    db.productDao().clearAll()
                }
                db.productDao().insertAll(products)
                val keys = products.map {
                    RemoteKeys(productId = it.id, prevKey = if (page == 0) null else page - 1, nextKey = if (endOfPaginationReached) null else page + 1)
                }
                db.remoteKeysDao().insertAll(keys)
            }
            return Success(endOfPaginationReached = endOfPaginationReached)
        } catch (e: IOException) {
            Napier.e("IOException in remote mediator", e)
            return Error(e)
        } catch (e: Exception) {
            Napier.e("Exception in remote mediator", e)
            return Error(e)
        }
    }
}
