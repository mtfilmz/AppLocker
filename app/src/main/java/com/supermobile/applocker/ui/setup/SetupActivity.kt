package com.supermobile.applocker.ui.setup

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.supermobile.applocker.R
import com.supermobile.applocker.data.PreferencesManager
import com.supermobile.applocker.databinding.ActivitySetupBinding
import java.security.MessageDigest

class SetupActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySetupBinding
    private lateinit var prefs: PreferencesManager
    private var selectedMode = PreferencesManager.LOCK_TYPE_PIN
    private var firstInput = ""
    private var isConfirming = false

    companion object {
        const val EXTRA_CHANGE_MODE = "change_mode"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySetupBinding.inflate(layoutInflater)
        setContentView(binding.root)

        prefs = PreferencesManager(this)
        val isChangeMode = intent.getBooleanExtra(EXTRA_CHANGE_MODE, false)

        setupModeSelector()
        setupPinPad()
        setupPatternView()

        if (isChangeMode) {
            binding.tvTitle.text = "Cambiar contraseña"
        }
    }

    private fun setupModeSelector() {
        binding.btnPin.setOnClickListener { selectMode(PreferencesManager.LOCK_TYPE_PIN) }
        binding.btnPattern.setOnClickListener { selectMode(PreferencesManager.LOCK_TYPE_PATTERN) }
        selectMode(selectedMode)
    }

    private fun selectMode(mode: String) {
        selectedMode = mode
        resetInput()

        if (mode == PreferencesManager.LOCK_TYPE_PIN) {
            binding.pinContainer.visibility = View.VISIBLE
            binding.patternContainer.visibility = View.GONE
            binding.btnPin.isSelected = true
            binding.btnPattern.isSelected = false
        } else {
            binding.pinContainer.visibility = View.GONE
            binding.patternContainer.visibility = View.VISIBLE
            binding.btnPin.isSelected = false
            binding.btnPattern.isSelected = true
        }
    }

    // ─── PIN ────────────────────────────────────────────────────────────────

    private var pinInput = ""

    private fun setupPinPad() {
        val digits = listOf(
            binding.btn0, binding.btn1, binding.btn2, binding.btn3,
            binding.btn4, binding.btn5, binding.btn6, binding.btn7,
            binding.btn8, binding.btn9
        )
        digits.forEachIndexed { index, btn ->
            btn.text = index.toString()
            btn.setOnClickListener { appendPin(index.toString()) }
        }
        binding.btnPinDelete.setOnClickListener {
            if (pinInput.isNotEmpty()) {
                pinInput = pinInput.dropLast(1)
                updatePinDots()
            }
        }
        binding.btnPinConfirm.setOnClickListener { confirmPin() }
    }

    private fun appendPin(digit: String) {
        if (pinInput.length >= 6) return
        pinInput += digit
        updatePinDots()
        if (pinInput.length == 4) {
            // Auto-confirmar al llegar a 4 dígitos (mínimo)
        }
    }

    private fun updatePinDots() {
        val dots = listOf(
            binding.dot1, binding.dot2, binding.dot3,
            binding.dot4, binding.dot5, binding.dot6
        )
        dots.forEachIndexed { index, view ->
            view.isSelected = index < pinInput.length
        }
    }

    private fun confirmPin() {
        if (pinInput.length < 4) {
            Toast.makeText(this, "Mínimo 4 dígitos", Toast.LENGTH_SHORT).show()
            return
        }
        if (!isConfirming) {
            firstInput = pinInput
            pinInput = ""
            updatePinDots()
            isConfirming = true
            binding.tvPinInstruction.text = "Confirma tu PIN"
        } else {
            if (pinInput == firstInput) {
                prefs.lockType = PreferencesManager.LOCK_TYPE_PIN
                prefs.pinHash = hashString(pinInput)
                prefs.isSetupDone = true
                finish()
            } else {
                Toast.makeText(this, "PINs no coinciden, intenta de nuevo", Toast.LENGTH_SHORT).show()
                resetInput()
            }
        }
    }

    // ─── PATRÓN ─────────────────────────────────────────────────────────────

    private fun setupPatternView() {
        binding.patternView.setOnPatternDetected { pattern ->
            if (!isConfirming) {
                if (pattern.size < 4) {
                    binding.tvPatternInstruction.text = "Conecta al menos 4 puntos"
                    binding.patternView.clearPattern()
                    return@setOnPatternDetected
                }
                firstInput = pattern.joinToString(",")
                isConfirming = true
                binding.tvPatternInstruction.text = "Dibuja el patrón de nuevo para confirmar"
                binding.patternView.clearPattern()
            } else {
                val confirmPattern = pattern.joinToString(",")
                if (confirmPattern == firstInput) {
                    prefs.lockType = PreferencesManager.LOCK_TYPE_PATTERN
                    prefs.patternHash = hashString(firstInput)
                    prefs.isSetupDone = true
                    finish()
                } else {
                    binding.tvPatternInstruction.text = "No coincide, dibuja de nuevo"
                    binding.patternView.showError()
                    isConfirming = false
                    firstInput = ""
                }
            }
        }
    }

    private fun resetInput() {
        pinInput = ""
        firstInput = ""
        isConfirming = false
        updatePinDots()
        binding.tvPinInstruction.text = "Crea tu PIN"
        binding.tvPatternInstruction.text = "Dibuja tu patrón"
        binding.patternView.clearPattern()
    }

    private fun hashString(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hashBytes = digest.digest(input.toByteArray())
        return hashBytes.joinToString("") { "%02x".format(it) }
    }
}
