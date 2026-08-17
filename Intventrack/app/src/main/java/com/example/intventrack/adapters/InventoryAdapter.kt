package com.example.intventrack.adapters

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.example.intventrack.R
import com.example.intventrack.models.InventoryItem

class InventoryAdapter(
    private var itemList: List<InventoryItem>,
    private val onItemClick: (InventoryItem) -> Unit
) : RecyclerView.Adapter<InventoryAdapter.ItemViewHolder>() {

    // Called when RecyclerView needs a new ViewHolder
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ItemViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_inventory_row, parent, false)
        return ItemViewHolder(view)
    }

    // Called to display data at a specific position
    override fun onBindViewHolder(holder: ItemViewHolder, position: Int) {
        val item = itemList[position]

        holder.tvName.text     = item.name
        holder.tvCategory.text = item.category
        holder.tvLocation.text = item.location
        holder.tvQuantity.text = "Qty: ${item.quantity}"
        holder.tvMinStock.text = "Min: ${item.minStock}"

        // Show red if item is low stock
        if (item.isLowStock()) {
            holder.tvQuantity.setTextColor(Color.RED)
            holder.cardView.setCardBackgroundColor(
                holder.itemView.context.getColor(R.color.low_stock_bg)
            )
        } else {
            holder.tvQuantity.setTextColor(
                holder.itemView.context.getColor(R.color.colorPrimary)
            )
            holder.cardView.setCardBackgroundColor(Color.WHITE)
        }

        holder.itemView.setOnClickListener { onItemClick(item) }
    }

    override fun getItemCount(): Int = itemList.size

    fun updateList(newList: List<InventoryItem>) {
        itemList = newList
        notifyDataSetChanged()
    }

    // ViewHolder holds references to each view in the row
    class ItemViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val cardView:   CardView = itemView.findViewById(R.id.cardView)
        val tvName:     TextView = itemView.findViewById(R.id.tvItemName)
        val tvCategory: TextView = itemView.findViewById(R.id.tvCategory)
        val tvQuantity: TextView = itemView.findViewById(R.id.tvQuantity)
        val tvMinStock: TextView = itemView.findViewById(R.id.tvMinStock)
        val tvLocation: TextView = itemView.findViewById(R.id.tvLocation)
    }
}
