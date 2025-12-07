package com.example.api_room_page.data

import com.example.api_room_page.network.ProductApi
import javax.inject.Inject

class ProductRepository @Inject constructor(private val api: ProductApi) {
    suspend fun fetch(limit: Int, skip: Int) = api.fetchProducts(limit, skip)
}
