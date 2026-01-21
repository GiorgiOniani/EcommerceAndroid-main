package com.example.ecommerce.ui.admin

import android.os.Bundle
import android.text.InputType
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.ecommerce.R
import com.example.ecommerce.data.db.LocalProductEntity
import com.example.ecommerce.data.model.ProductRequest
import com.example.ecommerce.databinding.FragmentAdminBinding
import com.example.ecommerce.ui.MainActivity
import com.example.ecommerce.util.UiState

class AdminFragment : Fragment(R.layout.fragment_admin) {

    private var _b: FragmentAdminBinding? = null
    private val b get() = _b!!

    private lateinit var vm: AdminViewModel
    private lateinit var adapter: LocalProductsAdminAdapter

    private var editingLocalId: Int? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        _b = FragmentAdminBinding.bind(view)

        // show login first; only after success we init admin UI
        showAdminLogin {
            val factory = (requireActivity() as MainActivity).factory
            vm = ViewModelProvider(this, factory)[AdminViewModel::class.java]

            setupList()
            setupButtons()
            observeData()

            vm.loadLocal()
        }
    }

    private fun setupList() {
        adapter = LocalProductsAdminAdapter(
            onEdit = { entity -> startEdit(entity) },
            onDelete = { entity -> vm.deleteLocal(entity.localId) }
        )

        b.rvLocal.layoutManager = LinearLayoutManager(requireContext())
        b.rvLocal.adapter = adapter
    }

    private fun setupButtons() {
        // default mode = create
        setCreateMode()

        b.btnCreate.setOnClickListener {
            val req = readForm() ?: return@setOnClickListener

            val id = editingLocalId
            if (id == null) {
                vm.createLocal(req)
            } else {
                vm.updateLocal(id, req)
            }
        }

        b.btnCancelEdit.setOnClickListener {
            setCreateMode()
        }
    }

    private fun observeData() {
        vm.localProducts.observe(viewLifecycleOwner) { list ->
            adapter.submitList(list)
            b.tvLocalCount.text = "Local products: ${list.size}"
        }

        vm.state.observe(viewLifecycleOwner) { state ->
            b.progress.visibility = if (state is UiState.Loading) View.VISIBLE else View.GONE

            when (state) {
                is UiState.Loading -> Unit
                is UiState.Success -> {
                    Toast.makeText(requireContext(), state.data, Toast.LENGTH_SHORT).show()
                    clearForm()
                    setCreateMode()
                    vm.loadLocal()
                }
                is UiState.Error -> Toast.makeText(requireContext(), state.message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun startEdit(entity: LocalProductEntity) {
        editingLocalId = entity.localId
        b.etTitle.setText(entity.title)
        b.etPrice.setText(entity.price.toString())
        b.etCategory.setText(entity.category)
        b.etImage.setText(entity.image)
        b.etDescription.setText(entity.description)

        b.btnCreate.text = "Update product"
        b.btnCancelEdit.visibility = View.VISIBLE
        Toast.makeText(requireContext(), "Editing local product", Toast.LENGTH_SHORT).show()
    }

    private fun setCreateMode() {
        editingLocalId = null
        b.btnCreate.text = "Create product"
        b.btnCancelEdit.visibility = View.GONE
        clearForm()
    }

    private fun readForm(): ProductRequest? {
        val title = b.etTitle.text?.toString()?.trim().orEmpty()
        val priceStr = b.etPrice.text?.toString()?.trim().orEmpty()
        val category = b.etCategory.text?.toString()?.trim().orEmpty()
        val image = b.etImage.text?.toString()?.trim().orEmpty()
        val description = b.etDescription.text?.toString()?.trim().orEmpty()

        if (title.isEmpty() || priceStr.isEmpty() || category.isEmpty() || image.isEmpty() || description.isEmpty()) {
            Toast.makeText(requireContext(), "Fill all fields", Toast.LENGTH_SHORT).show()
            return null
        }

        val price = priceStr.toDoubleOrNull()
        if (price == null) {
            Toast.makeText(requireContext(), "Price must be a number (example: 29.99)", Toast.LENGTH_SHORT).show()
            return null
        }

        return ProductRequest(
            title = title,
            price = price,
            description = description,
            category = category,
            image = image
        )
    }

    private fun clearForm() {
        b.etTitle.setText("")
        b.etPrice.setText("")
        b.etCategory.setText("")
        b.etImage.setText("")
        b.etDescription.setText("")
    }

    private fun showAdminLogin(onSuccess: () -> Unit) {
        val userEt = EditText(requireContext()).apply { hint = "Username" }
        val passEt = EditText(requireContext()).apply {
            hint = "Password"
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        }

        val box = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(50, 20, 50, 10)
            addView(userEt)
            addView(passEt)
        }

        AlertDialog.Builder(requireContext())
            .setTitle("Admin Login")
            .setCancelable(false)
            .setView(box)
            .setPositiveButton("Login") { _, _ ->
                val u = userEt.text?.toString()?.trim().orEmpty()
                val p = passEt.text?.toString()?.trim().orEmpty()

                if (u == "admin" && p == "admin") {
                    onSuccess()
                } else {
                    Toast.makeText(requireContext(), "Wrong credentials", Toast.LENGTH_SHORT).show()
                    requireActivity().onBackPressedDispatcher.onBackPressed()
                }
            }
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _b = null
    }
}
