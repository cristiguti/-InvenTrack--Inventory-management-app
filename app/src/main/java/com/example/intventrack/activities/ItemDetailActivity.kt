package com.example.intventrack.activities

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.intventrack.R
import com.example.intventrack.database.DatabaseHelper
import com.example.intventrack.models.InventoryItem

class ItemDetailActivity : AppCompatActivity() {

        companion object {
            const val EXTRA_ITEM_ID = "extra_item_id"
        }

        private lateinit var tvName:        TextView
        private lateinit var tvCategory:    TextView
        private lateinit var tvQuantity:    TextView
        private lateinit var tvMinStock:    TextView
        private lateinit var tvLocation:    TextView
        private lateinit var tvStockStatus: TextView
        private lateinit var btnIncrease:   Button
        private lateinit var btnDecrease:   Button
        private lateinit var btnEdit:       Button
        private lateinit var btnDeleteItem: Button
        private lateinit var dbHelper:      DatabaseHelper
        private var currentItem: InventoryItem? = null

        override fun onCreate(savedInstanceState: Bundle?) {
            super.onCreate(savedInstanceState)
            setContentView(R.layout.activity_item_detail)

            val toolbar = findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)
            setSupportActionBar(toolbar)
            supportActionBar?.setDisplayHomeAsUpEnabled(true)
            supportActionBar?.title = "Item Details"

            dbHelper = DatabaseHelper(this)

            tvName        = findViewById(R.id.tvDetailName)
            tvCategory    = findViewById(R.id.tvDetailCategory)
            tvQuantity    = findViewById(R.id.tvDetailQuantity)
            tvMinStock    = findViewById(R.id.tvDetailMinStock)
            tvLocation    = findViewById(R.id.tvDetailLocation)
            tvStockStatus = findViewById(R.id.tvStockStatus)
            btnIncrease   = findViewById(R.id.btnIncrease)
            btnDecrease   = findViewById(R.id.btnDecrease)
            btnEdit       = findViewById(R.id.btnEdit)
            btnDeleteItem = findViewById(R.id.btnDeleteItem)

            val itemId = intent.getIntExtra(EXTRA_ITEM_ID, -1)
            if (itemId == -1) {
                Toast.makeText(this, "Error loading item", Toast.LENGTH_SHORT).show()
                finish()
                return
            }

            currentItem = dbHelper.getItemById(itemId)
            if (currentItem == null) {
                Toast.makeText(this, "Item not found", Toast.LENGTH_SHORT).show()
                finish()
                return
            }

            displayItem()

            btnIncrease.setOnClickListener {
                currentItem = currentItem!!.copy(quantity = currentItem!!.quantity + 1)
                dbHelper.updateItem(currentItem!!)
                displayItem()
                Toast.makeText(this, "Quantity increased", Toast.LENGTH_SHORT).show()
            }

            btnDecrease.setOnClickListener {
                if (currentItem!!.quantity > 0) {
                    currentItem = currentItem!!.copy(quantity = currentItem!!.quantity - 1)
                    dbHelper.updateItem(currentItem!!)
                    displayItem()
                    Toast.makeText(this, "Quantity decreased", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Quantity cannot go below 0", Toast.LENGTH_SHORT).show()
                }
            }

            btnEdit.setOnClickListener {
                val intent = Intent(this, MainActivity::class.java)
                intent.putExtra(EXTRA_ITEM_ID, currentItem!!.id)
                intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
                startActivity(intent)
            }

            // DELETE - removes item from database and returns to inventory list
            btnDeleteItem.setOnClickListener {
                dbHelper.deleteItem(currentItem!!.id)
                Toast.makeText(this, "${currentItem!!.name} deleted!", Toast.LENGTH_SHORT).show()
                finish()
            }
        }

        private fun displayItem() {
            currentItem?.let {
                tvName.text        = it.name
                tvCategory.text    = "Category: ${it.category}"
                tvQuantity.text    = "Quantity: ${it.quantity}"
                tvMinStock.text    = "Minimum Stock: ${it.minStock}"
                tvLocation.text    = "Location: ${it.location}"
                if (it.isLowStock()) {
                    tvStockStatus.text = "⚠ LOW STOCK"
                    tvStockStatus.setTextColor(getColor(R.color.colorError))
                } else {
                    tvStockStatus.text = "✓ Stock OK"
                    tvStockStatus.setTextColor(getColor(R.color.colorSuccess))
                }
            }
        }

        override fun onSupportNavigateUp(): Boolean {
            onBackPressedDispatcher.onBackPressed()
            return true
        }
    }
