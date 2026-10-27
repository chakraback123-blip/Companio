package com.nishan.companion

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.nishan.companion.databinding.ActivitySettingsBinding

class SettingsActivity : AppCompatActivity() {

    private lateinit var b: ActivitySettingsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(b.root)

        val prefs = getSharedPreferences("companion_prefs", MODE_PRIVATE)
        b.nameInput.setText(prefs.getString("companion_name", "Nova"))
        b.darkSwitch.isChecked =
            prefs.getInt("night_mode", AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM) ==
                AppCompatDelegate.MODE_NIGHT_YES

        b.saveButton.setOnClickListener {
            val name = b.nameInput.text.toString().trim().ifEmpty { "Nova" }
            val mode = if (b.darkSwitch.isChecked)
                AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
            prefs.edit().putString("companion_name", name).putInt("night_mode", mode).apply()
            Toast.makeText(this, "Saved", Toast.LENGTH_SHORT).show()
            AppCompatDelegate.setDefaultNightMode(mode)
            finish()
        }
        b.backButton.setOnClickListener { finish() }
    }
}
