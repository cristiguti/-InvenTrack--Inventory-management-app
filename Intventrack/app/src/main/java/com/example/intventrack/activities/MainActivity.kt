package com.example.intventrack.activities

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.example.intventrack.R
import com.example.intventrack.database.PrefsManager
import com.example.intventrack.fragments.AddEditItemFragment
import com.example.intventrack.fragments.InventoryListFragment
import com.example.intventrack.fragments.SettingsFragment
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    private lateinit var bottomNav: BottomNavigationView
    private lateinit var prefsManager: PrefsManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        prefsManager = PrefsManager(this)

        // Set up toolbar
        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        val username = prefsManager.getUsername()
        if (username.isNotEmpty()) {
            supportActionBar?.title = "InvenTrack – $username"
        }

        bottomNav = findViewById(R.id.bottomNav)

        // Load the inventory list as the default screen
        if (savedInstanceState == null) {
            loadFragment(InventoryListFragment())
        }

        // Switch fragments when bottom nav items are tapped
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_inventory -> { loadFragment(InventoryListFragment()); true }
                R.id.nav_add       -> { loadFragment(AddEditItemFragment());   true }
                R.id.nav_settings  -> { loadFragment(SettingsFragment());      true }
                else               -> false
            }
        }

        // Check if we came back from ItemDetailActivity wanting to edit an item
        val editItemId = intent.getIntExtra(ItemDetailActivity.EXTRA_ITEM_ID, -1)
        if (editItemId != -1) {
            openEditFragment(editItemId)
        }
    }

    // Replace the fragment container with a new fragment
    fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .addToBackStack(null)
            .commit()
    }

    // Open AddEditItemFragment with an item pre-loaded for editing
    fun openEditFragment(itemId: Int) {
        val fragment = AddEditItemFragment()
        val args = Bundle()
        args.putInt(AddEditItemFragment.ARG_ITEM_ID, itemId)
        fragment.arguments = args
        loadFragment(fragment)
        bottomNav.selectedItemId = R.id.nav_add
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_api -> {
                startActivity(Intent(this, ApiPlaceholderActivity::class.java))
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun onBackPressed() {
        if (supportFragmentManager.backStackEntryCount <= 1) finish()
        else super.onBackPressed()
    }
}