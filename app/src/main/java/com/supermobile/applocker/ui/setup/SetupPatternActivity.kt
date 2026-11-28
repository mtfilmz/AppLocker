package com.supermobile.applocker.ui.setup

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.supermobile.applocker.data.PreferencesManager
import com.supermobile.applocker.databinding.ActivitySetupPatternBinding
import com.supermobile.applocker.service.AppLockService

class SetupPatternActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySetupPatternBinding
    private lateinit var prefs: PreferencesManager
    private var firstPattern = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySetupPatternBinding.inflate(layoutInflater)
        setContentView(binding.root)
        prefs = PreferencesManager(this)

        binding.tvInstruction.text = "Dibuja tu patrón"

        binding.patternView.patternListener = { pattern ->
            if (firstPattern.isEmpty()) {
                firstPattern = pattern
                binding.patternView.reset()
                binding.tvInstruction.text = "Confirma tu patrón"
            } else {
                if (pattern == firstPattern) {
                    prefs.pattern = pattern
                    prefs.lockType = PreferencesManager.LOCK_TYPE_PATTERN
                    startForegroundService(Intent(this, AppLockService::class.java))
                    Toast.makeText(this, "Patrón configurado", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    firstPattern = ""
                    binding.patternView.reset()
                    binding.tvInstruction.text = "No coinciden, intenta de nuevo"
                }
            }
        }
    }
}
