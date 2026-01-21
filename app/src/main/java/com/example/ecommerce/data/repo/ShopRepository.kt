package com.example.ecommerce.data.repo

import com.example.ecommerce.data.api.FakeStoreApi
import com.example.ecommerce.data.db.*
import com.example.ecommerce.data.model.Product
import com.example.ecommerce.data.model.ProductRequest
import com.example.ecommerce.data.model.ProductResponse
import kotlinx.coroutines.flow.Flow

class ShopRepository(
    private val api: FakeStoreApi,
    private val cartDao: CartDao,
    private val localDao: LocalProductDao
) {
    // ---------- NETWORK ----------
    suspend fun getProducts(): List<Product> = api.getProducts()
    suspend fun getProduct(id: Int): Product = api.getProduct(id)

    suspend fun createProductApi(req: ProductRequest): ProductResponse = api.createProduct(req)
    suspend fun updateProductApi(id: Int, req: ProductRequest): ProductResponse = api.updateProduct(id, req)
    suspend fun deleteProductApi(id: Int): ProductResponse = api.deleteProduct(id)

    // ---------- LOCAL PRODUCTS ----------
    fun observeLocalProducts(): Flow<List<LocalProductEntity>> = localDao.observeLocalProducts()

    suspend fun createLocalProduct(req: ProductRequest): Int {
        val localId = (System.currentTimeMillis() % Int.MAX_VALUE).toInt()
        localDao.insert(
            LocalProductEntity(
                localId = localId,
                title = req.title,
                price = req.price,
                description = req.description,
                category = req.category,
                image = req.image
            )
        )
        return localId
    }

    suspend fun updateLocalProduct(localId: Int, req: ProductRequest) {
        localDao.update(
            LocalProductEntity(
                localId = localId,
                title = req.title,
                price = req.price,
                description = req.description,
                category = req.category,
                image = req.image
            )
        )
    }

    suspend fun deleteLocalProduct(localId: Int) {
        localDao.delete(localId)
    }

    // ---------- CART ----------
    fun observeCart(): Flow<List<CartItemEntity>> = cartDao.observeCart()

    suspend fun addToCart(product: Product) {
        val old = cartDao.getById(product.id)
        val qty = (old?.quantity ?: 0) + 1
        cartDao.upsert(
            CartItemEntity(
                productId = product.id,
                title = product.title,
                price = product.price,
                image = product.image,
                quantity = qty
            )
        )
    }

    suspend fun increase(productId: Int) {
        val old = cartDao.getById(productId) ?: return
        cartDao.upsert(old.copy(quantity = old.quantity + 1))
    }

    suspend fun decrease(productId: Int) {
        val old = cartDao.getById(productId) ?: return
        val qty = old.quantity - 1
        if (qty <= 0) cartDao.remove(productId) else cartDao.upsert(old.copy(quantity = qty))
    }

    suspend fun removeFromCart(productId: Int) = cartDao.remove(productId)
    suspend fun clearCart() = cartDao.clear()
}
