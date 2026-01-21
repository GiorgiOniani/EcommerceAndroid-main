package com.example.ecommerce.ui.admin

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.ecommerce.data.db.LocalProductEntity
import com.example.ecommerce.databinding.RowAdminLocalProductBinding

class LocalProductsAdminAdapter(
    private val onEdit: (LocalProductEntity) -> Unit,
    private val onDelete: (LocalProductEntity) -> Unit
) : RecyclerView.Adapter<LocalProductsAdminAdapter.VH>() {

    private var items: List<LocalProductEntity> = emptyList()

    fun submitList(list: List<LocalProductEntity>) {
        items = list
        notifyDataSetChanged()
    }

    class VH(val b: RowAdminLocalProductBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val b = RowAdminLocalProductBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(b)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        holder.b.tvTitle.text = item.title
        holder.b.tvPrice.text = "$${item.price}"
        holder.b.tvCategory.text = item.category

        holder.b.btnEdit.setOnClickListener { onEdit(item) }
        holder.b.btnDelete.setOnClickListener { onDelete(item) }
    }

    override fun getItemCount(): Int = items.size
}
