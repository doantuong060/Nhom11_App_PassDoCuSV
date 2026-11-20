package vn.edu.ute.apppasscsinhvin_nhom11.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.ItemCampusHubBinding
import vn.edu.ute.apppasscsinhvin_nhom11.model.CampusHub

class CampusHubAdapter(
    private val hubs: List<CampusHub>,
    private val onHubClick: (CampusHub, Boolean) -> Unit
) : RecyclerView.Adapter<CampusHubAdapter.CampusHubViewHolder>() {

    private var selectedHubId: String = "hub_all"

    fun setSelectedHubId(hubId: String?) {
        val targetId = hubId ?: "hub_all"
        val prevPosition = hubs.indexOfFirst { it.id == selectedHubId }
        val newPosition = hubs.indexOfFirst { it.id == targetId }
        selectedHubId = targetId
        if (prevPosition != -1) notifyItemChanged(prevPosition)
        if (newPosition != -1) notifyItemChanged(newPosition)
    }

    fun getSelectedHubId(): String = selectedHubId

    inner class CampusHubViewHolder(private val binding: ItemCampusHubBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(hub: CampusHub) {
            binding.tvHubName.text = hub.name
            val isSelected = (hub.id == selectedHubId)
            binding.layoutHubChip.isSelected = isSelected
            binding.tvHubName.isSelected = isSelected

            binding.root.setOnClickListener {
                val newTargetId = if (selectedHubId == hub.id && hub.id != "hub_all") {
                    "hub_all"
                } else {
                    hub.id
                }
                setSelectedHubId(newTargetId)
                val isNowSelected = (newTargetId == hub.id && newTargetId != "hub_all")
                onHubClick(hub, isNowSelected)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CampusHubViewHolder {
        val binding = ItemCampusHubBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return CampusHubViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CampusHubViewHolder, position: Int) {
        holder.bind(hubs[position])
    }

    override fun getItemCount(): Int = hubs.size
}
