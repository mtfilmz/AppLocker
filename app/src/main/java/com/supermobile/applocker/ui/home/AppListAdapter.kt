package com.supermobile.applocker.ui.home

import android.content.pm.PackageManager
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.supermobile.applocker.R
import com.supermobile.applocker.data.AppInfo
import com.supermobile.applocker.databinding.ItemAppBinding

class AppListAdapter(
    private val onToggle: (AppInfo, Boolean) -> Unit
) : ListAdapter<AppInfo, AppListAdapter.AppViewHolder>(DIFF_CALLBACK) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AppViewHolder {
        val binding = ItemAppBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return AppViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AppViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class AppViewHolder(
        private val binding: ItemAppBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(appInfo: AppInfo) {
            binding.tvAppName.text = appInfo.appName
            binding.tvPackageName.text = appInfo.packageName

            // Cargar icono de la app
            try {
                val pm = binding.root.context.packageManager
                val icon = pm.getApplicationIcon(appInfo.packageName)
                binding.ivAppIcon.setImageDrawable(icon)
            } catch (e: PackageManager.NameNotFoundException) {
                binding.ivAppIcon.setImageResource(R.drawable.ic_default_app)
            }

            // Estado del switch
            binding.switchLock.setOnCheckedChangeListener(null)
            binding.switchLock.isChecked = appInfo.isLocked

            // Ícono de candado
            binding.ivLockIcon.setImageResource(
                if (appInfo.isLocked) R.drawable.ic_lock_closed
                else R.drawable.ic_lock_open
            )

            // Color del card según estado
            val colorRes = if (appInfo.isLocked) R.color.card_locked else R.color.card_unlocked
            binding.root.setCardBackgroundColor(
                binding.root.context.getColor(colorRes)
            )

            binding.switchLock.setOnCheckedChangeListener { _, isChecked ->
                onToggle(appInfo, isChecked)
            }

            binding.root.setOnClickListener {
                binding.switchLock.isChecked = !binding.switchLock.isChecked
            }
        }
    }

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<AppInfo>() {
            override fun areItemsTheSame(oldItem: AppInfo, newItem: AppInfo) =
                oldItem.packageName == newItem.packageName

            override fun areContentsTheSame(oldItem: AppInfo, newItem: AppInfo) =
                oldItem == newItem
        }
    }
}
