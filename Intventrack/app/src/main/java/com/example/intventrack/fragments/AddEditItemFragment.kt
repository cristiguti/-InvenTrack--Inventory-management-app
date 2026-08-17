package com.example.intventrack.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.intventrack.R
import com.example.intventrack.database.DatabaseHelper
import com.example.intventrack.models.InventoryItem
class AddEditItemFragment : Fragment() {

    companion object {
        const val ARG_ITEM_ID = "arg_item_id"
    }

    private lateinit var etName:          EditText
    private lateinit var etQuantity:      EditText
    private lateinit var etMinStock:      EditText
    private lateinit var etLocation:      EditText
    private lateinit var spinnerCategory: Spinner
    private lateinit var btnSave:         Button
    private lateinit var btnDelete:       Button
    private lateinit var dbHelper:        DatabaseHelper

    private var existingItem: InventoryItem? = null
    private var isEditMode = false

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_add_edit_item, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        dbHelper = DatabaseHelper(requireContext())

        etName          = view.findViewById(R.id.etItemName)
        etQuantity      = view.findViewById(R.id.etQuantity)
        etMinStock      = view.findViewById(R.id.etMinStock)
        etLocation      = view.findViewById(R.id.etLocation)
        spinnerCategory = view.findViewById(R.id.spinnerCategory)
        btnSave         = view.findViewById(R.id.btnSave)
        btnDelete       = view.findViewById(R.id.btnDelete)

        // Set up the category dropdown spinner
        val categories = resources.getStringArray(R.array.categories)
        spinnerCategory.adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            categories
        ).also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }

        // Check if an item ID was passed via Bundle (edit mode)
        val itemId = arguments?.getInt(ARG_ITEM_ID, -1) ?: -1
        if (itemId != -1) {
            existingItem = dbHelper.getItemById(itemId)
            existingItem?.let {
                isEditMode = true
                fillForm(it)
            }
        }

        // Only show Delete button in edit mode
        btnDelete.visibility = if (isEditMode) View.VISIBLE else View.GONE

        btnSave.setOnClickListener   { saveItem() }
        btnDelete.setOnClickListener { deleteItem() }
    }

    private fun fillForm(item: InventoryItem) {
        etName.setText(item.name)
        etQuantity.setText(item.quantity.toString())
        etMinStock.setText(item.minStock.toString())
        etLocation.setText(item.location)
        val categories = resources.getStringArray(R.array.categories)
        val index = categories.indexOf(item.category)
        if (index >= 0) spinnerCategory.setSelection(index)
    }

    private fun saveItem() {
        val name     = etName.text.toString().trim()
        val qtyStr   = etQuantity.text.toString().trim()
        val minStr   = etMinStock.text.toString().trim()
        val location = etLocation.text.toString().trim()
        val category = spinnerCategory.selectedItem.toString()

        // Validate required fields
        if (name.isEmpty() || qtyStr.isEmpty() || minStr.isEmpty()) {
            Toast.makeText(requireContext(), "Name, Quantity and Min Stock are required", Toast.LENGTH_SHORT).show()
            return
        }

        val quantity = qtyStr.toInt()
        val minStock = minStr.toInt()

        if (isEditMode && existingItem != null) {
            // Update existing item
            val updated = existingItem!!.copy(
                name = name, category = category,
                quantity = quantity, minStock = minStock, location = location
            )
            dbHelper.updateItem(updated)
            Toast.makeText(requireContext(), "$name updated!", Toast.LENGTH_SHORT).show()
        } else {
            // Insert new item
            dbHelper.insertItem(InventoryItem(
                name = name, category = category,
                quantity = quantity, minStock = minStock, location = location
            ))
            Toast.makeText(requireContext(), "$name added!", Toast.LENGTH_SHORT).show()
        }

        clearForm()
        requireActivity().supportFragmentManager.popBackStack()
    }

    private fun deleteItem() {
        existingItem?.let {
            dbHelper.deleteItem(it.id)
            Toast.makeText(requireContext(), "${it.name} deleted", Toast.LENGTH_SHORT).show()
            requireActivity().supportFragmentManager.popBackStack()
        }
    }

    private fun clearForm() {
        etName.text.clear()
        etQuantity.text.clear()
        etMinStock.text.clear()
        etLocation.text.clear()
        spinnerCategory.setSelection(0)
    }
}