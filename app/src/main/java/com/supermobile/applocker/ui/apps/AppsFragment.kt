package com.supermobile.applocker.ui.apps

import android.content.pm.PackageManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.supermobile.applocker.AppLockerApplication
import com.supermobile.applocker.data.AppRepository
import com.supermobile.applocker.data.LockedApp
import com.supermobile.applocker.databinding.FragmentAppsBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AppsFragment : Fragment() {

    private var _binding: FragmentAppsBinding? = null
    private val binding get() = _binding!!
    private lateinit var repository: AppRepository
    private lateinit var adapter: AppsAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAppsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val db = (requireActivity().application as AppLockerApplication).database
        repository = AppRepository(db.lockedAppDao())

        adapter = AppsAdapter { item, locked ->
            lifecycleScope.launch(Dispatchers.IO) {
                repository.setLocked(LockedApp(item.packageName, item.appName), locked)
            }
        }
        binding.rvApps.adapter = adapter
        loadApps()
    }

    private fun loadApps() {
        lifecycleScope.launch {
            val pm = requireContext().packageManager
            val lockedApps = withContext(Dispatchers.IO) {
                repository.getLockedApps()
            }
            val installed = withContext(Dispatchers.IO) {
                pm.getInstalledApplications(PackageManager.GET_META_DATA)
                    .filter { pm.getLaunchIntentForPackage(it.packageName) != null }
                    .map { info ->
                        AppItem(
                            packageName = info.packageName,
                            appName = pm.getApplicationLabel(info).toString(),
                            icon = pm.getApplicationIcon(info.packageName)
                        )
                    }.sortedBy { it.appName }
            }
            lockedApps.collect { locked ->
                val lockedPkgs = locked.map { it.packageName }.toSet()
                val items = installed.map { it.copy(isLocked = lockedPkgs.contains(it.packageName)) }
                adapter.submitList(items)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
