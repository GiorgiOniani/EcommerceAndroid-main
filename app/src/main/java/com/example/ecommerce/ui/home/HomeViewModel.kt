package com.example.ecommerce.ui.home

import androidx.lifecycle.*
import com.example.ecommerce.data.model.Product
import com.example.ecommerce.data.repo.ShopRepository
import com.example.ecommerce.util.UiState
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class HomeViewModel(private val repo: ShopRepository) : ViewModel() {

    private val _state = MutableLiveData<UiState<List<Product>>>()
    val state: LiveData<UiState<List<Product>>> = _state

    private var all: List<Product> = emptyList()

    fun load() {
        _state.value = UiState.Loading
        viewModelScope.launch {
            try {
                val apiList = repo.getProducts()
                val localList = repo.observeLocalProducts().first()

                val localAsProducts = localList.map {
                    Product(
                        id = 1_000_000_000 + it.localId, // big id to avoid clash
                        title = it.title,
                        price = it.price,
                        description = it.description,
                        category = it.category,
                        image = it.image
                    )
                }

                all = localAsProducts + apiList
                _state.value = UiState.Success(all)
            } catch (e: Exception) {
                _state.value = UiState.Error(e.message ?: "Error loading products")
            }
        }
    }

    fun filter(category: String) {
        val list = if (category == "All") all else all.filter { it.category.equals(category, true) }
        _state.value = UiState.Success(list)
    }

    fun search(query: String) {
        val q = query.trim()
        val list = if (q.isEmpty()) all else all.filter { it.title.contains(q, true) }
        _state.value = UiState.Success(list)
    }
}
