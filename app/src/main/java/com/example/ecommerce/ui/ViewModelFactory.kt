package com.example.ecommerce.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.ecommerce.data.repo.ShopRepository
import com.example.ecommerce.ui.admin.AdminViewModel
import com.example.ecommerce.ui.cart.CartViewModel
import com.example.ecommerce.ui.details.DetailsViewModel
import com.example.ecommerce.ui.home.HomeViewModel

class ViewModelFactory(private val repo: ShopRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(HomeViewModel::class.java) -> HomeViewModel(repo) as T
            modelClass.isAssignableFrom(DetailsViewModel::class.java) -> DetailsViewModel(repo) as T
            modelClass.isAssignableFrom(CartViewModel::class.java) -> CartViewModel(repo) as T
            modelClass.isAssignableFrom(AdminViewModel::class.java) -> AdminViewModel(repo) as T
            else -> throw IllegalArgumentException("Unknown ViewModel")
        }
    }
}
