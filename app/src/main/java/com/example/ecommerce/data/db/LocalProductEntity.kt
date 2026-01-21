package com.example.ecommerce.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "local_products")
data class LocalProductEntity(
    @PrimaryKey val localId: Int,
    val title: String,
    val price: Double,
    val description: String,
    val category: String,
    val image: String
)
