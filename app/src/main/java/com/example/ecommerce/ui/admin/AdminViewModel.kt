package com.example.ecommerce.ui.admin

import androidx.lifecycle.*
import com.example.ecommerce.data.db.LocalProductEntity
import com.example.ecommerce.data.model.ProductRequest
import com.example.ecommerce.data.repo.ShopRepository
import com.example.ecommerce.util.UiState
import kotlinx.coroutines.launch

class AdminViewModel(private val repo: ShopRepository) : ViewModel() {

    private val _state = MutableLiveData<UiState<String>>()
    val state: LiveData<UiState<String>> = _state

    private val _localProducts = MutableLiveData<List<LocalProductEntity>>(emptyList())
    val localProducts: LiveData<List<LocalProductEntity>> = _localProducts

    fun loadLocal() {
        viewModelScope.launch {
            repo.observeLocalProducts().collect { list ->
                _localProducts.postValue(list)
            }
        }
    }

    fun createLocal(req: ProductRequest) {
        _state.value = UiState.Loading
        viewModelScope.launch {
            try {
                repo.createLocalProduct(req)
                _state.value = UiState.Success("Created (saved locally)")
            } catch (e: Exception) {
                _state.value = UiState.Error(e.message ?: "Create failed")
            }
        }
    }

    fun updateLocal(localId: Int, req: ProductRequest) {
        _state.value = UiState.Loading
        viewModelScope.launch {
            try {
                repo.updateLocalProduct(localId, req)
                _state.value = UiState.Success("Updated local product")
            } catch (e: Exception) {
                _state.value = UiState.Error(e.message ?: "Update failed")
            }
        }
    }

    fun deleteLocal(localId: Int) {
        _state.value = UiState.Loading
        viewModelScope.launch {
            try {
                repo.deleteLocalProduct(localId)
                _state.value = UiState.Success("Deleted local product")
            } catch (e: Exception) {
                _state.value = UiState.Error(e.message ?: "Delete failed")
            }
        }
    }
}
