package com.example.ecommerce.data.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface LocalProductDao {

    @Query("SELECT * FROM local_products ORDER BY localId DESC")
    fun observeLocalProducts(): Flow<List<LocalProductEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(product: LocalProductEntity)

    @Update
    suspend fun update(product: LocalProductEntity)

    @Query("DELETE FROM local_products WHERE localId = :id")
    suspend fun delete(id: Int)
}
