package com.example.ecommerce.ui.cart

import androidx.lifecycle.*
import com.example.ecommerce.data.db.CartItemEntity
import com.example.ecommerce.data.repo.ShopRepository
import kotlinx.coroutines.launch

class CartViewModel(private val repo: ShopRepository) : ViewModel() {

    val cart: LiveData<List<CartItemEntity>> = repo.observeCart().asLiveData()

    fun increase(id: Int) = viewModelScope.launch { repo.increase(id) }
    fun decrease(id: Int) = viewModelScope.launch { repo.decrease(id) }
    fun remove(id: Int) = viewModelScope.launch { repo.removeFromCart(id) }

    fun checkout(onDone: () -> Unit) = viewModelScope.launch {
        repo.clearCart()
        onDone()
    }
}
