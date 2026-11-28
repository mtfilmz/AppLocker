package com.supermobile.applocker.ui.setup

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.supermobile.applocker.data.PreferencesManager
import com.supermobile.applocker.databinding.ActivitySetupPinBinding
import com.supermobile.applocker.service.AppLockService

class SetupPinActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySetupPinBinding
    private lateinit var prefs: PreferencesManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySetupPinBinding.inflate(layoutInflater)
        setContentView(binding.root)
        prefs = PreferencesManager(this)

        binding.btnSave.setOnClickListener {
            val pin = binding.etPin.text.toString()
            val confirm = binding.etConfirm.text.toString()
            when {
                pin.length < 4 -> Toast.makeText(this, "El PIN debe tener al menos 4 dígitos", Toast.LENGTH_SHORT).show()
                pin != confirm -> Toast.makeText(this, "Los PINs no coinciden", Toast.LENGTH_SHORT).show()
                else -> {
                    prefs.pin = pin
                    prefs.lockType = PreferencesManager.LOCK_TYPE_PIN
                    startForegroundService(Intent(this, AppLockService::class.java))
                    Toast.makeText(this, "PIN configurado", Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
        }
    }
}
