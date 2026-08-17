package com.example.intventrack.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Switch
import android.widget.Toast
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.Fragment
import com.example.intventrack.R
import com.example.intventrack.activities.LoginActivity
import com.example.intventrack.database.PrefsManager

class SettingsFragment : Fragment() {

    private lateinit var switchDarkMode:  Switch
    private lateinit var etThreshold:     EditText
    private lateinit var spinnerSort:     Spinner
    private lateinit var btnSaveSettings: Button
    private lateinit var btnLogout:       Button
    private lateinit var prefsManager:    PrefsManager

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_settings, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        prefsManager    = PrefsManager(requireContext())
        switchDarkMode  = view.findViewById(R.id.switchDarkMode)
        etThreshold     = view.findViewById(R.id.etThreshold)
        spinnerSort     = view.findViewById(R.id.spinnerSort)
        btnSaveSettings = view.findViewById(R.id.btnSaveSettings)
        btnLogout       = view.findViewById(R.id.btnLogout)

        // Set up sort options spinner
        val sortOptions = resources.getStringArray(R.array.sort_options)
        spinnerSort.adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            sortOptions
        ).also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }

        loadSettings()

        btnSaveSettings.setOnClickListener { saveSettings() }

        // Logout - clears username and goes back to login screen
        btnLogout.setOnClickListener {
            prefsManager.saveUsername("")
            Toast.makeText(requireContext(), "Logged out!", Toast.LENGTH_SHORT).show()
            val intent = Intent(requireContext(), LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }
    }

    private fun loadSettings() {
        switchDarkMode.isChecked = prefsManager.isDarkMode()
        etThreshold.setText(prefsManager.getLowStockThreshold().toString())

        val savedSort   = prefsManager.getSortOption()
        val sortOptions = resources.getStringArray(R.array.sort_options)
        val index       = sortOptions.indexOfFirst { it.equals(savedSort, ignoreCase = true) }
        if (index >= 0) spinnerSort.setSelection(index)
    }

    private fun saveSettings() {
        val thresholdStr = etThreshold.text.toString().trim()
        if (thresholdStr.isEmpty()) {
            Toast.makeText(requireContext(), "Please enter a threshold value", Toast.LENGTH_SHORT).show()
            return
        }

        val threshold  = thresholdStr.toInt()
        val darkMode   = switchDarkMode.isChecked
        val sortOption = spinnerSort.selectedItem.toString()

        prefsManager.saveAllSettings(threshold, darkMode, sortOption)

        AppCompatDelegate.setDefaultNightMode(
            if (darkMode) AppCompatDelegate.MODE_NIGHT_YES
            else          AppCompatDelegate.MODE_NIGHT_NO
        )

        Toast.makeText(requireContext(), "Settings saved!", Toast.LENGTH_SHORT).show()
    }
}