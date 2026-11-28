package com.supermobile.applocker.ui.lock

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import com.supermobile.applocker.R
import com.supermobile.applocker.data.PreferencesManager
import com.supermobile.applocker.databinding.ActivityLockBinding
import java.security.MessageDigest

class LockActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLockBinding
    private lateinit var prefs: PreferencesManager
    private var pinInput = ""
    private var failedAttempts = 0

    companion object {
        const val EXTRA_PACKAGE_NAME = "package_name"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLockBinding.inflate(layoutInflater)
        setContentView(binding.root)

        prefs = PreferencesManager(this)
        val lockedPackage = intent.getStringExtra(EXTRA_PACKAGE_NAME) ?: ""

        // Nombre de la app bloqueada
        try {
            val pm = packageManager
            val appName = pm.getApplicationLabel(pm.getApplicationInfo(lockedPackage, 0)).toString()
            binding.tvLockedAppName.text = appName
            binding.ivLockedAppIcon.setImageDrawable(pm.getApplicationIcon(lockedPackage))
        } catch (e: Exception) {
            binding.tvLockedAppName.text = "App bloqueada"
        }

        when (prefs.lockType) {
            PreferencesManager.LOCK_TYPE_PIN -> showPinMode()
            PreferencesManager.LOCK_TYPE_PATTERN -> showPatternMode()
        }
    }

    // ─── PIN ─────────────────────────────────────────────────────────────────

    private fun showPinMode() {
        binding.pinLockContainer.visibility = View.VISIBLE
        binding.patternLockContainer.visibility = View.GONE
        setupPinPad()
    }

    private fun setupPinPad() {
        val digits = listOf(
            binding.lockBtn0, binding.lockBtn1, binding.lockBtn2, binding.lockBtn3,
            binding.lockBtn4, binding.lockBtn5, binding.lockBtn6, binding.lockBtn7,
            binding.lockBtn8, binding.lockBtn9
        )
        digits.forEachIndexed { index, btn ->
            btn.text = index.toString()
            btn.setOnClickListener { appendLockPin(index.toString()) }
        }
        binding.lockBtnDelete.setOnClickListener {
            if (pinInput.isNotEmpty()) {
                pinInput = pinInput.dropLast(1)
                updateLockDots()
            }
        }
        binding.lockBtnConfirm.setOnClickListener { validatePin() }
    }

    private fun appendLockPin(digit: String) {
        if (pinInput.length >= 6) return
        pinInput += digit
        updateLockDots()
    }

    private fun updateLockDots() {
        val dots = listOf(
            binding.lockDot1, binding.lockDot2, binding.lockDot3,
            binding.lockDot4, binding.lockDot5, binding.lockDot6
        )
        dots.forEachIndexed { index, view ->
            view.isSelected = index < pinInput.length
        }
    }

    private fun validatePin() {
        val hashed = hashString(pinInput)
        if (hashed == prefs.pinHash) {
            unlockSuccess()
        } else {
            failedAttempts++
            pinInput = ""
            updateLockDots()
            binding.tvPinError.visibility = View.VISIBLE
            binding.tvPinError.text = "PIN incorrecto ($failedAttempts intentos)"
            binding.pinLockContainer.animate().translationX(20f).setDuration(50)
                .withEndAction {
                    binding.pinLockContainer.animate().translationX(-20f).setDuration(50)
                        .withEndAction {
                            binding.pinLockContainer.animate().translationX(0f).setDuration(50).start()
                        }.start()
                }.start()
        }
    }

    // ─── PATRÓN ──────────────────────────────────────────────────────────────

    private fun showPatternMode() {
        binding.pinLockContainer.visibility = View.GONE
        binding.patternLockContainer.visibility = View.VISIBLE
        setupPatternLock()
    }

    private fun setupPatternLock() {
        binding.lockPatternView.setOnPatternDetected { pattern ->
            val patternStr = pattern.joinToString(",")
            val hashed = hashString(patternStr)
            if (hashed == prefs.patternHash) {
                unlockSuccess()
            } else {
                failedAttempts++
                binding.tvPatternError.visibility = View.VISIBLE
                binding.tvPatternError.text = "Patrón incorrecto ($failedAttempts intentos)"
                binding.lockPatternView.showError()
                binding.lockPatternView.clearPattern()
            }
        }
    }

    // ─── DESBLOQUEO ──────────────────────────────────────────────────────────

    private fun unlockSuccess() {
        // Ir al home y la app bloqueada podrá abrirse
        // El servicio ignora la misma app por unos segundos
        val homeIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        // No vamos al home; simplemente terminamos para que el sistema regrese a la app
        finish()
    }

    override fun onBackPressed() {
        // No permitir saltar con el botón Atrás - ir al home
        val homeIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        startActivity(homeIntent)
    }

    private fun hashString(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hashBytes = digest.digest(input.toByteArray())
        return hashBytes.joinToString("") { "%02x".format(it) }
    }
}
