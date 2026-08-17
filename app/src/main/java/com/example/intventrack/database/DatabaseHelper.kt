package com.example.intventrack.database

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.intventrack.models.InventoryItem


class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    companion object {
        private const val DB_NAME    = "inventrack.db"
        private const val DB_VERSION = 1
    }

    // Called once when the database is first created
    override fun onCreate(db: SQLiteDatabase) {
        val createTable = "CREATE TABLE ${InventoryItem.TABLE_NAME} (" +
                "${InventoryItem.COL_ID} INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "${InventoryItem.COL_NAME} TEXT NOT NULL, " +
                "${InventoryItem.COL_CATEGORY} TEXT, " +
                "${InventoryItem.COL_QUANTITY} INTEGER DEFAULT 0, " +
                "${InventoryItem.COL_MIN_STOCK} INTEGER DEFAULT 0, " +
                "${InventoryItem.COL_LOCATION} TEXT)"
        db.execSQL(createTable)
    }

    // Called when DB version changes
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS ${InventoryItem.TABLE_NAME}")
        onCreate(db)
    }

    // CREATE - insert a new item
    fun insertItem(item: InventoryItem): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(InventoryItem.COL_NAME,      item.name)
            put(InventoryItem.COL_CATEGORY,  item.category)
            put(InventoryItem.COL_QUANTITY,  item.quantity)
            put(InventoryItem.COL_MIN_STOCK, item.minStock)
            put(InventoryItem.COL_LOCATION,  item.location)
        }
        val newId = db.insert(InventoryItem.TABLE_NAME, null, values)
        db.close()
        return newId
    }

    // READ - get all items
    fun getAllItems(): List<InventoryItem> {
        val items   = mutableListOf<InventoryItem>()
        val db      = readableDatabase
        val cursor  = db.rawQuery("SELECT * FROM ${InventoryItem.TABLE_NAME}", null)
        cursor.use { while (it.moveToNext()) items.add(cursorToItem(it)) }
        db.close()
        return items
    }

    // READ - get one item by ID
    fun getItemById(id: Int): InventoryItem? {
        val db     = readableDatabase
        val cursor = db.query(
            InventoryItem.TABLE_NAME, null,
            "${InventoryItem.COL_ID} = ?", arrayOf(id.toString()),
            null, null, null
        )
        val item = cursor.use { if (it.moveToFirst()) cursorToItem(it) else null }
        db.close()
        return item
    }

    // READ - get only low stock items
    fun getLowStockItems(): List<InventoryItem> {
        val items  = mutableListOf<InventoryItem>()
        val db     = readableDatabase
        val cursor = db.rawQuery(
            "SELECT * FROM ${InventoryItem.TABLE_NAME} " +
                    "WHERE ${InventoryItem.COL_QUANTITY} < ${InventoryItem.COL_MIN_STOCK}", null
        )
        cursor.use { while (it.moveToNext()) items.add(cursorToItem(it)) }
        db.close()
        return items
    }

    // UPDATE - update an existing item
    fun updateItem(item: InventoryItem): Int {
        val db     = writableDatabase
        val values = ContentValues().apply {
            put(InventoryItem.COL_NAME,      item.name)
            put(InventoryItem.COL_CATEGORY,  item.category)
            put(InventoryItem.COL_QUANTITY,  item.quantity)
            put(InventoryItem.COL_MIN_STOCK, item.minStock)
            put(InventoryItem.COL_LOCATION,  item.location)
        }
        val rows = db.update(
            InventoryItem.TABLE_NAME, values,
            "${InventoryItem.COL_ID} = ?", arrayOf(item.id.toString())
        )
        db.close()
        return rows
    }

    // DELETE - delete an item by ID
    fun deleteItem(id: Int): Int {
        val db   = writableDatabase
        val rows = db.delete(
            InventoryItem.TABLE_NAME,
            "${InventoryItem.COL_ID} = ?", arrayOf(id.toString())
        )
        db.close()
        return rows
    }

    // Helper - convert cursor row into an InventoryItem object
    private fun cursorToItem(cursor: Cursor): InventoryItem {
        return InventoryItem(
            id       = cursor.getInt(cursor.getColumnIndexOrThrow(InventoryItem.COL_ID)),
            name     = cursor.getString(cursor.getColumnIndexOrThrow(InventoryItem.COL_NAME)),
            category = cursor.getString(cursor.getColumnIndexOrThrow(InventoryItem.COL_CATEGORY)),
            quantity = cursor.getInt(cursor.getColumnIndexOrThrow(InventoryItem.COL_QUANTITY)),
            minStock = cursor.getInt(cursor.getColumnIndexOrThrow(InventoryItem.COL_MIN_STOCK)),
            location = cursor.getString(cursor.getColumnIndexOrThrow(InventoryItem.COL_LOCATION))
        )
    }
}
