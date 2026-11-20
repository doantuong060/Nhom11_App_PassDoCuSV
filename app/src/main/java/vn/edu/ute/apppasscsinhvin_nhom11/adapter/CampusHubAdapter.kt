package vn.edu.ute.apppasscsinhvin_nhom11.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import vn.edu.ute.apppasscsinhvin_nhom11.R
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.ItemCampusHubBinding
import vn.edu.ute.apppasscsinhvin_nhom11.model.CampusHub

class CampusHubAdapter(
    private val hubs: List<CampusHub>,
    private val onHubClick: (CampusHub, Boolean) -> Unit
) : RecyclerView.Adapter<CampusHubAdapter.CampusHubViewHolder>() {

    private var selectedHubId: String = "hub_all"

    fun setSelectedHubId(hubId: String?) {
        selectedHubId = hubId ?: "hub_all"
        notifyDataSetChanged()
    }

    fun getSelectedHubId(): String = selectedHubId

    inner class CampusHubViewHolder(private val binding: ItemCampusHubBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(hub: CampusHub) {
            binding.tvHubName.text = hub.name
            val isSelected = (hub.id == selectedHubId)
            binding.layoutHubChip.isSelected = isSelected
            binding.tvHubName.isSelected = isSelected

            if (isSelected) {
                binding.layoutHubChip.setBackgroundResource(R.drawable.bg_hub_chip_selected)
                binding.tvHubName.setTextColor(ContextCompat.getColor(binding.root.context, R.color.white))
            } else {
                binding.layoutHubChip.setBackgroundResource(R.drawable.bg_hub_chip)
                binding.tvHubName.setTextColor(ContextCompat.getColor(binding.root.context, R.color.text_secondary))
            }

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
