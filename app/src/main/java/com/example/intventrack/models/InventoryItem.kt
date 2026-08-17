package com.example.intventrack.models

data class InventoryItem(
    val id: Int = -1,
    val name: String,
    val category: String,
    val quantity: Int,
    val minStock: Int,
    val location: String
) {
    fun isLowStock(): Boolean = quantity < minStock

    companion object {
        const val TABLE_NAME    = "inventory_items"
        const val COL_ID        = "id"
        const val COL_NAME      = "item_name"
        const val COL_CATEGORY  = "category"
        const val COL_QUANTITY  = "quantity"
        const val COL_MIN_STOCK = "min_stock"
        const val COL_LOCATION  = "location"
    }
}