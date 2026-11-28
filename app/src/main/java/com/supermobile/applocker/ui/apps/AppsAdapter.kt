package com.supermobile.applocker.ui.apps

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.supermobile.applocker.databinding.ItemAppBinding

class AppsAdapter(
    private val onToggle: (AppItem, Boolean) -> Unit
) : ListAdapter<AppItem, AppsAdapter.ViewHolder>(DIFF) {

    class ViewHolder(val binding: ItemAppBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        ViewHolder(ItemAppBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = getItem(position)
        holder.binding.apply {
            tvAppName.text = item.appName
            ivAppIcon.setImageDrawable(item.icon)
            switchLock.isChecked = item.isLocked
            switchLock.setOnCheckedChangeListener { _, checked ->
                onToggle(item, checked)
            }
        }
    }

    companion object {
        val DIFF = object : DiffUtil.ItemCallback<AppItem>() {
            override fun areItemsTheSame(a: AppItem, b: AppItem) = a.packageName == b.packageName
            override fun areContentsTheSame(a: AppItem, b: AppItem) = a == b
        }
    }
}
