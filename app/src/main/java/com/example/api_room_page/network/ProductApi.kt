package com.example.api_room_page.network

import com.example.api_room_page.data.remote.ProductsResponse
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import javax.inject.Inject

private const val BASE = "https://dummyjson.com"

class ProductApi @Inject constructor(private val client: HttpClient) {
    suspend fun fetchProducts(limit: Int, skip: Int): ProductsResponse {
        val url = "$BASE/products?limit=$limit&skip=$skip"
        return client.get(url).body()
    }
}
