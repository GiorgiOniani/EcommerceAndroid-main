package com.example.ecommerce.ui.details
import androidx.navigation.fragment.findNavController

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import coil.load
import com.example.ecommerce.R
import com.example.ecommerce.databinding.FragmentDetailsBinding
import com.example.ecommerce.ui.MainActivity

class DetailsFragment : Fragment(R.layout.fragment_details) {

    private var _b: FragmentDetailsBinding? = null
    private val b get() = _b!!

    private lateinit var vm: DetailsViewModel

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        _b = FragmentDetailsBinding.bind(view)

        val factory = (requireActivity() as MainActivity).factory
        vm = ViewModelProvider(this, factory)[DetailsViewModel::class.java]

        vm.load()

        vm.product.observe(viewLifecycleOwner) { p ->
            b.tvTitle.text = p.title
            b.tvCategory.text = p.category
            b.tvPrice.text = "$${p.price}"
            b.tvDesc.text = p.description
            b.iv.load(p.image)
        }

        b.btnAddCart.setOnClickListener {
            vm.addToCart()
            Toast.makeText(requireContext(), "Added to cart", Toast.LENGTH_SHORT).show()
        }

        b.btnBack.setOnClickListener {
            findNavController().navigate(
                R.id.homeFragment,
                null,
                androidx.navigation.NavOptions.Builder()
                    .setPopUpTo(R.id.nav_graph, false)
                    .build()
            )
        }

    }

    override fun onDestroyView() {
        super.onDestroyView()
        _b = null
    }
}
