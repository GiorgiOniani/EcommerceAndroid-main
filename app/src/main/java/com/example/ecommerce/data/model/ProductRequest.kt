package com.example.ecommerce.data.model

data class ProductRequest(
    val title: String,
    val price: Double,
    val description: String,
    val category: String,
    val image: String
)
