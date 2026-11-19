package vn.edu.ute.apppasscsinhvin_nhom11.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.ItemCampusHubBinding
import vn.edu.ute.apppasscsinhvin_nhom11.model.CampusHub

class CampusHubAdapter(
    private val hubs: List<CampusHub>,
    private val onHubClick: (CampusHub) -> Unit
) : RecyclerView.Adapter<CampusHubAdapter.CampusHubViewHolder>() {

    inner class CampusHubViewHolder(private val binding: ItemCampusHubBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(hub: CampusHub) {
            binding.tvHubName.text = hub.name
            binding.root.setOnClickListener {
                onHubClick(hub)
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
