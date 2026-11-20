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

    private var selectedPosition = -1

    fun setSelectedHubId(hubId: String?) {
        val prev = selectedPosition
        if (hubId == null) {
            selectedPosition = -1
        } else {
            selectedPosition = hubs.indexOfFirst { it.id == hubId }
        }
        if (prev != -1) notifyItemChanged(prev)
        if (selectedPosition != -1) notifyItemChanged(selectedPosition)
    }

    fun getSelectedPosition(): Int = selectedPosition

    inner class CampusHubViewHolder(private val binding: ItemCampusHubBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(hub: CampusHub, position: Int) {
            binding.tvHubName.text = hub.name
            val isSelected = (position == selectedPosition)
            binding.layoutHubChip.isSelected = isSelected
            binding.tvHubName.isSelected = isSelected

            binding.root.setOnClickListener {
                if (selectedPosition == position) {
                    val prev = selectedPosition
                    selectedPosition = -1
                    notifyItemChanged(prev)
                    onHubClick(hub, false)
                } else {
                    val prev = selectedPosition
                    selectedPosition = position
                    if (prev != -1) notifyItemChanged(prev)
                    notifyItemChanged(selectedPosition)
                    onHubClick(hub, true)
                }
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
        holder.bind(hubs[position], position)
    }

    override fun getItemCount(): Int = hubs.size
}
