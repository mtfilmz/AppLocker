package com.supermobile.applocker.ui.home

import android.app.AppOpsManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.supermobile.applocker.R
import com.supermobile.applocker.data.PreferencesManager
import com.supermobile.applocker.databinding.ActivityMainBinding
import com.supermobile.applocker.service.AppMonitorService
import com.supermobile.applocker.ui.setup.SetupActivity

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var viewModel: MainViewModel
    private lateinit var prefs: PreferencesManager
    private lateinit var adapter: AppListAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        prefs = PreferencesManager(this)
        viewModel = ViewModelProvider(this)[MainViewModel::class.java]

        // Si no hay setup, ir a configuración
        if (!prefs.isSetupDone) {
            startActivity(Intent(this, SetupActivity::class.java))
            finish()
            return
        }

        setupUI()
        checkPermissions()
        observeApps()
    }

    private fun setupUI() {
        setSupportActionBar(binding.toolbar)

        // Switch de servicio
        binding.switchService.isChecked = prefs.isServiceEnabled
        binding.switchService.setOnCheckedChangeListener { _, isChecked ->
            prefs.isServiceEnabled = isChecked
            if (isChecked) {
                startMonitorService()
                Snackbar.make(binding.root, "Protección activada ✓", Snackbar.LENGTH_SHORT).show()
            } else {
                stopService(Intent(this, AppMonitorService::class.java))
                Snackbar.make(binding.root, "Protección desactivada", Snackbar.LENGTH_SHORT).show()
            }
        }

        // Botón cambiar PIN/Patrón
        binding.btnChangeLock.setOnClickListener {
            startActivity(Intent(this, SetupActivity::class.java).apply {
                putExtra(SetupActivity.EXTRA_CHANGE_MODE, true)
            })
        }

        // RecyclerView
        adapter = AppListAdapter { appInfo, isLocked ->
            viewModel.toggleAppLock(appInfo)
        }
        binding.recyclerApps.layoutManager = LinearLayoutManager(this)
        binding.recyclerApps.adapter = adapter

        // Cargar apps
        viewModel.loadInstalledApps(this)
    }

    private fun observeApps() {
        viewModel.installedApps.observe(this) { apps ->
            adapter.submitList(apps)
            binding.tvAppCount.text = "${apps.count { it.isLocked }} apps bloqueadas"
        }
    }

    private fun checkPermissions() {
        if (!hasUsageStatsPermission()) {
            showUsageStatsDialog()
        } else {
            startMonitorService()
        }
    }

    private fun hasUsageStatsPermission(): Boolean {
        val appOps = getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            appOps.unsafeCheckOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                android.os.Process.myUid(),
                packageName
            )
        } else {
            @Suppress("DEPRECATION")
            appOps.checkOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                android.os.Process.myUid(),
                packageName
            )
        }
        return mode == AppOpsManager.MODE_ALLOWED
    }

    private fun showUsageStatsDialog() {
        MaterialAlertDialogBuilder(this)
            .setTitle("Permiso necesario")
            .setMessage("Para bloquear apps necesitamos el permiso de 'Acceso al uso'. Por favor, actívalo en la próxima pantalla.")
            .setPositiveButton("Ir a Ajustes") { _, _ ->
                startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
            }
            .setNegativeButton("Cancelar", null)
            .setCancelable(false)
            .show()
    }

    private fun startMonitorService() {
        if (!prefs.isServiceEnabled) return
        val intent = Intent(this, AppMonitorService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent)
        } else {
            startService(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        if (hasUsageStatsPermission() && prefs.isServiceEnabled) {
            startMonitorService()
        }
        viewModel.loadInstalledApps(this)
    }
}
