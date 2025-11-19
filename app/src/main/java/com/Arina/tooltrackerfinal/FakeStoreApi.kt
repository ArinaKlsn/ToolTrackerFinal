package com.Arina.tooltrackerfinal

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface FakeStoreApi {
    @POST("products")
    suspend fun addProduct(@Body product: ApiProduct): Response<ApiProduct>
}