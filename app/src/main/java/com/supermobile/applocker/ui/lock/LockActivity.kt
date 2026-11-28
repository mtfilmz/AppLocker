package com.supermobile.applocker.ui.lock

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.supermobile.applocker.data.PreferencesManager
import com.supermobile.applocker.databinding.ActivityLockBinding

class LockActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLockBinding
    private lateinit var prefsManager: PreferencesManager
    private var lockedPackage: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLockBinding.inflate(layoutInflater)
        setContentView(binding.root)
        prefsManager = PreferencesManager(this)
        lockedPackage = intent.getStringExtra(EXTRA_PACKAGE) ?: ""

        setupUI()
    }

    private fun setupUI() {
        when (prefsManager.lockType) {
            PreferencesManager.LOCK_TYPE_PIN -> showPinView()
            PreferencesManager.LOCK_TYPE_PATTERN -> showPatternView()
        }
        binding.btnUnlock.setOnClickListener { attemptUnlock() }
    }

    private fun showPinView() {
        binding.pinLayout.visibility = View.VISIBLE
        binding.patternLayout.visibility = View.GONE
    }

    private fun showPatternView() {
        binding.pinLayout.visibility = View.GONE
        binding.patternLayout.visibility = View.VISIBLE
    }

    private fun attemptUnlock() {
        val input = when (prefsManager.lockType) {
            PreferencesManager.LOCK_TYPE_PIN -> binding.etPin.text.toString()
            PreferencesManager.LOCK_TYPE_PATTERN -> binding.patternView.getPattern()
            else -> ""
        }
        if (prefsManager.verify(input)) {
            finish()
        } else {
            Toast.makeText(this, "Incorrecto, intenta de nuevo", Toast.LENGTH_SHORT).show()
            binding.etPin.text?.clear()
        }
    }

    override fun onBackPressed() {
        // Ir al home en vez de desbloquear
        val intent = android.content.Intent(android.content.Intent.ACTION_MAIN)
        intent.addCategory(android.content.Intent.CATEGORY_HOME)
        intent.flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK
        startActivity(intent)
    }

    companion object {
        const val EXTRA_PACKAGE = "extra_package"
    }
}
