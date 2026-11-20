package vn.edu.ute.apppasscsinhvin_nhom11.adapter

import android.view.LayoutInflater
import android.view.View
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

    private var selectedHubId: String? = null

    fun setSelectedHubId(hubId: String?) {
        selectedHubId = if (hubId == "hub_all" || hubId.isNullOrEmpty()) null else hubId
        notifyDataSetChanged()
    }

    fun getSelectedHubId(): String? = selectedHubId

    inner class CampusHubViewHolder(private val binding: ItemCampusHubBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(hub: CampusHub) {
            binding.tvHubName.text = hub.name
            val isSelected = (selectedHubId != null && hub.id == selectedHubId)
            binding.layoutHubChip.isSelected = isSelected
            binding.tvHubName.isSelected = isSelected

            if (isSelected) {
                binding.layoutHubChip.setBackgroundResource(R.drawable.bg_hub_chip_selected)
                binding.tvHubName.setTextColor(ContextCompat.getColor(binding.root.context, R.color.white))
            } else {
                binding.layoutHubChip.setBackgroundResource(R.drawable.bg_hub_chip)
                binding.tvHubName.setTextColor(ContextCompat.getColor(binding.root.context, R.color.text_secondary))
            }

            val clickListener = View.OnClickListener {
                val newTargetId = if (selectedHubId == hub.id) null else hub.id
                setSelectedHubId(newTargetId)
                val isNowSelected = (newTargetId != null)
                onHubClick(hub, isNowSelected)
            }
            binding.root.setOnClickListener(clickListener)
            binding.layoutHubChip.setOnClickListener(clickListener)
            binding.tvHubName.setOnClickListener(clickListener)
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
