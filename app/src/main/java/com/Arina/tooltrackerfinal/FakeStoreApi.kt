package com.Arina.tooltrackerfinal



import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface FakeStoreApi {


    @GET("products")
    suspend fun getProducts(): Response<List<ApiProduct>>


    @POST("products")
    suspend fun addProduct(@Body product: ApiProduct): Response<ApiProduct>
}