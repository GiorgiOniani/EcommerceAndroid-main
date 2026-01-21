package com.example.ecommerce.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.findNavController
import androidx.navigation.ui.setupWithNavController
import com.example.ecommerce.R
import com.example.ecommerce.data.api.RetrofitClient
import com.example.ecommerce.data.db.AppDatabase
import com.example.ecommerce.data.repo.ShopRepository
import com.example.ecommerce.databinding.ActivityMainBinding
import androidx.lifecycle.ViewModelProvider
import com.example.ecommerce.ui.cart.CartViewModel


class MainActivity : AppCompatActivity() {

    lateinit var factory: ViewModelFactory
        private set

    private lateinit var b: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityMainBinding.inflate(layoutInflater)
        setContentView(b.root)

        val db = AppDatabase.get(this)
        val repo = ShopRepository(RetrofitClient.api, db.cartDao(), db.localProductDao())

        factory = ViewModelFactory(repo)

        val navHostFragment =
            supportFragmentManager.findFragmentById(R.id.navHost) as androidx.navigation.fragment.NavHostFragment
        val navController = navHostFragment.navController
        b.bottomNav.setupWithNavController(navController)

        val cartVm = ViewModelProvider(this, factory)[CartViewModel::class.java]

        val badge = b.bottomNav.getOrCreateBadge(R.id.cartFragment)
        badge.isVisible = false

        cartVm.cart.observe(this) { list ->
            val totalQty = list.sumOf { it.quantity }
            badge.isVisible = totalQty > 0
            badge.number = totalQty
        }


    }
}
