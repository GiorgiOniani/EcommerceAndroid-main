package com.example.ecommerce.ui.details

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ecommerce.data.model.Product
import com.example.ecommerce.data.repo.ShopRepository
import kotlinx.coroutines.launch

class DetailsViewModel(private val repo: ShopRepository) : ViewModel() {

    companion object {

        var selectedProduct: Product? = null
    }

    private val _product = MutableLiveData<Product>()
    val product: LiveData<Product> = _product

    fun load() {
        selectedProduct?.let { _product.value = it }
    }

    fun addToCart() {
        val p = _product.value ?: return
        viewModelScope.launch {
            repo.addToCart(p)
        }
    }
}
