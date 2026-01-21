package com.example.ecommerce.data.api

import com.example.ecommerce.data.model.Product
import com.example.ecommerce.data.model.ProductRequest
import com.example.ecommerce.data.model.ProductResponse
import retrofit2.http.*

interface FakeStoreApi {

    @GET("products")
    suspend fun getProducts(): List<Product>

    @GET("products/{id}")
    suspend fun getProduct(@Path("id") id: Int): Product

    @POST("products")
    suspend fun createProduct(@Body body: ProductRequest): ProductResponse

    @PUT("products/{id}")
    suspend fun updateProduct(@Path("id") id: Int, @Body body: ProductRequest): ProductResponse

    @DELETE("products/{id}")
    suspend fun deleteProduct(@Path("id") id: Int): ProductResponse
}
