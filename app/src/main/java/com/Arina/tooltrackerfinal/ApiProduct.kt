package com.Arina.tooltrackerfinal

data class ApiProduct(
    val id: Int,
    val title: String,
    val price: Double,
    val description: String,
    val category: String,
    val image: String
)

data class ApiResponse(
    val products: List<ApiProduct>
)