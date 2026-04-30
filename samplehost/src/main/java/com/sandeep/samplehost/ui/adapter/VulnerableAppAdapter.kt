package com.sandeep.samplehost.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.sandeep.componentanalyzer.model.VulnerableAppInfo
import com.sandeep.samplehost.R

class VulnerableAppAdapter : ListAdapter<VulnerableAppInfo, VulnerableAppAdapter.ViewHolder>(DiffCallback()) {

    // Keep track of expanded positions
    private val expandedPositions = mutableSetOf<Int>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(
            R.layout.item_vulnerable_app, parent, false
        )
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val appInfo = getItem(position)
        val isExpanded = expandedPositions.contains(position)
        holder.bind(appInfo, isExpanded) {
            if (expandedPositions.contains(position)) {
                expandedPositions.remove(position)
            } else {
                expandedPositions.add(position)
            }
            notifyItemChanged(position)
        }
    }

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvAppName: TextView = itemView.findViewById(R.id.tvAppName)
        private val tvPackageName: TextView = itemView.findViewById(R.id.tvPackageName)
        private val tvCount: TextView = itemView.findViewById(R.id.tvVulnerabilityCount)
        private val layoutDetails: LinearLayout = itemView.findViewById(R.id.layoutDetails)
        private val tvDetails: TextView = itemView.findViewById(R.id.tvDetails)

        fun bind(appInfo: VulnerableAppInfo, isExpanded: Boolean, onClick: () -> Unit) {
            tvAppName.text = appInfo.appName
            tvPackageName.text = appInfo.packageName
            tvCount.text = "${appInfo.totalVulnerabilities} vulnerabilities detected"
            
            if (isExpanded) {
                layoutDetails.visibility = View.VISIBLE
                val details = StringBuilder()
                
                if (appInfo.exportedActivities.isNotEmpty()) {
                    details.append("ACTIVITIES:\n")
                    appInfo.exportedActivities.forEach { details.append("• $it\n") }
                    details.append("\n")
                }
                
                if (appInfo.exportedServices.isNotEmpty()) {
                    details.append("SERVICES:\n")
                    appInfo.exportedServices.forEach { details.append("• $it\n") }
                    details.append("\n")
                }
                
                if (appInfo.exportedReceivers.isNotEmpty()) {
                    details.append("RECEIVERS:\n")
                    appInfo.exportedReceivers.forEach { details.append("• $it\n") }
                }
                
                tvDetails.text = details.toString().trim()
            } else {
                layoutDetails.visibility = View.GONE
            }

            itemView.setOnClickListener { onClick() }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<VulnerableAppInfo>() {
        override fun areItemsTheSame(oldItem: VulnerableAppInfo, newItem: VulnerableAppInfo): Boolean {
            return oldItem.packageName == newItem.packageName
        }

        override fun areContentsTheSame(oldItem: VulnerableAppInfo, newItem: VulnerableAppInfo): Boolean {
            return oldItem == newItem
        }
    }
}
