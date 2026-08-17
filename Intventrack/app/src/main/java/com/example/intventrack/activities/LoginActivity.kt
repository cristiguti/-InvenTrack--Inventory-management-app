package com.example.intventrack.activities


import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.intventrack.R
import com.example.intventrack.database.PrefsManager

class LoginActivity : AppCompatActivity() {

    private lateinit var etUsername: EditText
    private lateinit var btnContinue: Button
    private lateinit var prefsManager: PrefsManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login_activity)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        prefsManager = PrefsManager(this)

        // If username already saved, skip login and go straight to MainActivity
        if (prefsManager.hasUsername()) {
            goToMain()
            return
        }

        etUsername  = findViewById(R.id.etUsername)
        btnContinue = findViewById(R.id.btnContinue)

        btnContinue.setOnClickListener {
            val username = etUsername.text.toString().trim()
            if (username.isEmpty()) {
                Toast.makeText(this, "Please enter your name or store name", Toast.LENGTH_SHORT).show()
            } else {
                prefsManager.saveUsername(username)
                Toast.makeText(this, "Welcome, $username!", Toast.LENGTH_SHORT).show()
                goToMain()
            }
        }
    }

    private fun goToMain() {
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        finish()
    }
}
