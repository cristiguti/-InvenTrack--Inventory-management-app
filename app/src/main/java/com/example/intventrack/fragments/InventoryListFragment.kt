package com.example.intventrack.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.intventrack.R
import com.example.intventrack.activities.ItemDetailActivity
import com.example.intventrack.adapters.InventoryAdapter
import com.example.intventrack.database.DatabaseHelper

class InventoryListFragment : Fragment() {

    private lateinit var recyclerView:      RecyclerView
    private lateinit var adapter:           InventoryAdapter
    private lateinit var dbHelper:          DatabaseHelper
    private lateinit var btnFilterLowStock: Button
    private lateinit var tvEmptyState:      TextView
    private var showingLowStock = false

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_inventory_list, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        dbHelper          = DatabaseHelper(requireContext())
        recyclerView      = view.findViewById(R.id.recyclerView)
        btnFilterLowStock = view.findViewById(R.id.btnFilterLowStock)
        tvEmptyState      = view.findViewById(R.id.tvEmptyState)

        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        loadInventory()

        // Toggle between all items and low stock only
        btnFilterLowStock.setOnClickListener {
            showingLowStock = !showingLowStock
            if (showingLowStock) {
                val lowStock = dbHelper.getLowStockItems()
                adapter.updateList(lowStock)
                btnFilterLowStock.text = getString(R.string.show_all)
                setEmptyState(lowStock.isEmpty())
            } else {
                loadInventory()
                btnFilterLowStock.text = getString(R.string.show_low_stock)
            }
        }
    }

    private fun loadInventory() {
        val items = dbHelper.getAllItems()
        setEmptyState(items.isEmpty())

        if (!::adapter.isInitialized) {
            adapter = InventoryAdapter(items) { item ->
                // Pass item ID to ItemDetailActivity using putExtra
                val intent = Intent(requireContext(), ItemDetailActivity::class.java)
                intent.putExtra(ItemDetailActivity.EXTRA_ITEM_ID, item.id)
                startActivity(intent)
            }
            recyclerView.adapter = adapter
        } else {
            adapter.updateList(items)
        }
    }

    private fun setEmptyState(isEmpty: Boolean) {
        tvEmptyState.visibility = if (isEmpty) View.VISIBLE else View.GONE
        recyclerView.visibility = if (isEmpty) View.GONE    else View.VISIBLE
    }

    override fun onResume() {
        super.onResume()
        // Refresh the list every time we come back to this screen
        loadInventory()
        showingLowStock = false
        if (::btnFilterLowStock.isInitialized) {
            btnFilterLowStock.text = getString(R.string.show_low_stock)
        }
    }
}
