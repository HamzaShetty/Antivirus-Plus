package com.junkcleanerplus.antivirusplus.presention.scanning

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.junkcleanerplus.antivirusplus.R

class ThreatsAdapter(
    private val threats: MutableList<DetectedThreat>,
    private val onIgnoreClick: (DetectedThreat) -> Unit,
    private val onRemoveClick: (DetectedThreat) -> Unit
) : RecyclerView.Adapter<ThreatsAdapter.ThreatViewHolder>() {

    fun removeItem(threat: DetectedThreat) {
        val position = threats.indexOf(threat)
        if (position != -1) {
            threats.removeAt(position)
            notifyItemRemoved(position)
            notifyItemRangeChanged(position, threats.size)
        }
    }

    class ThreatViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivThreatIcon: ImageView = view.findViewById(R.id.ivThreatIcon)
        val tvThreatTitle: TextView = view.findViewById(R.id.tvThreatTitle)
        val tvThreatPath: TextView = view.findViewById(R.id.tvThreatPath)
        val tvDetectionId: TextView = view.findViewById(R.id.tvDetectionId)
        val btnIgnore: TextView = view.findViewById(R.id.btnIgnore)
        val btnRemove: Button = view.findViewById(R.id.btnRemove)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ThreatViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_threat, parent, false)
        return ThreatViewHolder(view)
    }

    override fun onBindViewHolder(holder: ThreatViewHolder, position: Int) {
        val threat = threats[position]
        
        holder.tvThreatTitle.text = "Malware Detected"
        holder.tvThreatPath.text = "File \"${threat.pathOrPackage}\" contains malicious code."
        holder.tvDetectionId.text = "Detection ID: ${threat.detectionId}"
        
        holder.btnIgnore.setOnClickListener {
            onIgnoreClick(threat)
        }
        
        holder.btnRemove.setOnClickListener {
            onRemoveClick(threat)
        }
    }

    override fun getItemCount() = threats.size
}
