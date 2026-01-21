package com.example.ecommerce.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.ecommerce.data.db.CartItemEntity
import com.example.ecommerce.databinding.RowCartItemBinding

class CartAdapter(
    private val onPlus: (CartItemEntity) -> Unit,
    private val onMinus: (CartItemEntity) -> Unit,
    private val onDelete: (CartItemEntity) -> Unit
) : RecyclerView.Adapter<CartAdapter.VH>() {

    private var items: List<CartItemEntity> = emptyList()

    fun submit(list: List<CartItemEntity>) {
        items = list
        notifyDataSetChanged()
    }

    class VH(val b: RowCartItemBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val b = RowCartItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(b)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]

        holder.b.iv.load(item.image)
        holder.b.tvTitle.text = item.title
        holder.b.tvPrice.text = "$${item.price}"
        holder.b.tvQty.text = item.quantity.toString()

        holder.b.btnPlus.setOnClickListener { onPlus(item) }
        holder.b.btnMinus.setOnClickListener { onMinus(item) }
        holder.b.btnDelete.setOnClickListener { onDelete(item) }
    }

    override fun getItemCount(): Int = items.size
}
