package com.supermobile.applocker.ui.main

import android.app.AppOpsManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.supermobile.applocker.AppLockerApplication
import com.supermobile.applocker.data.PreferencesManager
import com.supermobile.applocker.databinding.ActivityMainBinding
import com.supermobile.applocker.service.AppLockService
import com.supermobile.applocker.ui.apps.AppsFragment
import com.supermobile.applocker.ui.setup.SetupPinActivity
import com.supermobile.applocker.ui.setup.SetupPatternActivity

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var prefsManager: PreferencesManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        prefsManager = PreferencesManager(this)

        checkPermissions()
        setupUI()

        if (prefsManager.isConfigured()) {
            startLockService()
        }
    }

    private fun setupUI() {
        binding.btnSetPin.setOnClickListener {
            startActivity(Intent(this, SetupPinActivity::class.java))
        }
        binding.btnSetPattern.setOnClickListener {
            startActivity(Intent(this, SetupPatternActivity::class.java))
        }
        binding.btnManageApps.setOnClickListener {
            supportFragmentManager.beginTransaction()
                .replace(binding.fragmentContainer.id, AppsFragment())
                .addToBackStack(null)
                .commit()
        }
    }

    private fun startLockService() {
        val intent = Intent(this, AppLockService::class.java)
        startForegroundService(intent)
    }

    private fun checkPermissions() {
        if (!hasUsageStatsPermission()) {
            MaterialAlertDialogBuilder(this)
                .setTitle("Permiso requerido")
                .setMessage("AppLocker necesita permiso para ver el uso de aplicaciones.")
                .setPositiveButton("Dar permiso") { _, _ ->
                    startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
                }
                .show()
        }
        if (!Settings.canDrawOverlays(this)) {
            MaterialAlertDialogBuilder(this)
                .setTitle("Permiso de superposición")
                .setMessage("AppLocker necesita mostrar la pantalla de bloqueo sobre otras apps.")
                .setPositiveButton("Dar permiso") { _, _ ->
                    val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName"))
                    startActivity(intent)
                }
                .show()
        }
    }

    private fun hasUsageStatsPermission(): Boolean {
        val appOps = getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = appOps.checkOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            android.os.Process.myUid(), packageName
        )
        return mode == AppOpsManager.MODE_ALLOWED
    }
}
