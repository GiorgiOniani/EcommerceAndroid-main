package com.example.ecommerce.ui.cart

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.ecommerce.R
import com.example.ecommerce.databinding.FragmentCartBinding
import com.example.ecommerce.ui.MainActivity
import com.example.ecommerce.ui.adapter.CartAdapter

class CartFragment : Fragment(R.layout.fragment_cart) {

    private var _b: FragmentCartBinding? = null
    private val b get() = _b!!

    private lateinit var vm: CartViewModel
    private lateinit var adapter: CartAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        _b = FragmentCartBinding.bind(view)

        val factory = (requireActivity() as MainActivity).factory
        vm = ViewModelProvider(this, factory)[CartViewModel::class.java]

        adapter = CartAdapter(
            onPlus = { vm.increase(it.productId) },
            onMinus = { vm.decrease(it.productId) },
            onDelete = { vm.remove(it.productId) }
        )

        b.recycler.layoutManager = LinearLayoutManager(requireContext())
        b.recycler.adapter = adapter

        vm.cart.observe(viewLifecycleOwner) { list ->
            adapter.submit(list)
            b.tvEmpty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
            val total = list.sumOf { it.price * it.quantity }
            b.tvTotal.text = "Total: $${"%.2f".format(total)}"
        }

        b.btnCheckout.setOnClickListener {
            vm.checkout {
                findNavController().navigate(R.id.successFragment)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _b = null
    }
}
