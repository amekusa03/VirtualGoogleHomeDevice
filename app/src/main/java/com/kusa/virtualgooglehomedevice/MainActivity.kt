package com.kusa.virtualgooglehomedevice

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var statusIndicator: View
    private lateinit var statusText: TextView
    private lateinit var btnOn: Button
    private lateinit var btnOff: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        val toolbar: Toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        statusIndicator = findViewById(R.id.statusIndicator)
        statusText = findViewById(R.id.statusText)
        btnOn = findViewById(R.id.btnOn)
        btnOff = findViewById(R.id.btnOff)

        btnOn.setOnClickListener {
            lifecycleScope.launch {
                DeviceRepository.sendWakeOnLan(applicationContext)
            }
        }

        btnOff.setOnClickListener {
            lifecycleScope.launch {
                DeviceRepository.sendShutdownCommand(applicationContext)
            }
        }

        // Observe local state
        lifecycleScope.launch {
            DeviceRepository.powerStatus.collect { isOn ->
                updateUI(isOn)
            }
        }

        // Start Monitoring
        lifecycleScope.launch {
            DeviceRepository.startMonitoring(applicationContext)
        }
    }

    private fun updateUI(isOn: Boolean) {
        if (isOn) {
            statusIndicator.setBackgroundColor(Color.YELLOW)
            statusText.text = getString(R.string.status_pc_on)
        } else {
            statusIndicator.setBackgroundColor(Color.DKGRAY)
            statusText.text = getString(R.string.status_pc_off)
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_settings -> {
                startActivity(Intent(this, SettingsActivity::class.java))
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
