package com.example.ecommerce.ui.home

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.example.ecommerce.R
import com.example.ecommerce.databinding.FragmentHomeBinding
import com.example.ecommerce.ui.MainActivity
import com.example.ecommerce.ui.adapter.ProductsAdapter
import com.example.ecommerce.util.UiState
import com.google.android.material.chip.Chip
import androidx.navigation.fragment.findNavController
import com.example.ecommerce.ui.details.DetailsViewModel


class HomeFragment : Fragment(R.layout.fragment_home) {

    private var _b: FragmentHomeBinding? = null
    private val b get() = _b!!

    private lateinit var vm: HomeViewModel
    private lateinit var adapter: ProductsAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        _b = FragmentHomeBinding.bind(view)

        val factory = (requireActivity() as MainActivity).factory
        vm = ViewModelProvider(this, factory)[HomeViewModel::class.java]

        adapter = ProductsAdapter { product ->
            val bundle = Bundle().apply {
                putInt("productId", product.id)
            }
            DetailsViewModel.selectedProduct = product
            findNavController().navigate(R.id.detailsFragment, bundle)
        }
        b.recycler.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(requireContext())
        b.recycler.adapter = adapter

        b.swipeRefresh.setOnRefreshListener { vm.load() }

        b.etSearch.addTextChangedListener {
            vm.search(it?.toString().orEmpty())
        }

        setupChips()

        vm.state.observe(viewLifecycleOwner) { state ->
            b.swipeRefresh.isRefreshing = state is UiState.Loading
            when (state) {
                is UiState.Loading -> Unit
                is UiState.Success -> adapter.submit(state.data)
                is UiState.Error -> Toast.makeText(requireContext(), state.message, Toast.LENGTH_SHORT).show()
            }
        }

        vm.load()
    }

    private fun setupChips() {
        val categories = listOf("All", "electronics", "jewelery", "men's clothing", "women's clothing")
        b.chipGroup.removeAllViews()

        categories.forEachIndexed { idx, c ->
            val chip = Chip(requireContext()).apply {
                text = c
                isCheckable = true
                isChecked = idx == 0
                setOnCheckedChangeListener { _, checked ->
                    if (checked) vm.filter(c)
                }
            }
            b.chipGroup.addView(chip)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _b = null
    }
    override fun onResume() {
        super.onResume()
        vm.load()
    }

}
