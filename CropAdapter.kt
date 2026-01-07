package com.kissanx.smartfarming.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.kissanx.smartfarming.R
import com.kissanx.smartfarming.data.database.entities.Crop
import com.kissanx.smartfarming.databinding.ItemCropBinding
import java.text.SimpleDateFormat
import java.util.*

class CropAdapter(
    private val onCropClick: (Crop) -> Unit
) : ListAdapter<Crop, CropAdapter.CropViewHolder>(CropDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CropViewHolder {
        val binding = ItemCropBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return CropViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CropViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class CropViewHolder(
        private val binding: ItemCropBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(crop: Crop) {
            binding.apply {
                tvCropName.text = crop.cropName
                tvCropStage.text = crop.currentStage.replaceFirstChar { 
                    if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() 
                }
                
                val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
                tvPlantingDate.text = "Planted: ${dateFormat.format(Date(crop.plantingDate))}"
                
                tvFieldArea.text = "${crop.fieldArea} acres"
                
                // Set health status with appropriate background
                tvHealthStatus.text = crop.healthStatus.replaceFirstChar { 
                    if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() 
                }
                
                val healthStatusBackground = when (crop.healthStatus.lowercase()) {
                    "excellent" -> R.drawable.status_background_excellent
                    "good" -> R.drawable.status_background_good
                    "fair" -> R.drawable.status_background_fair
                    "poor" -> R.drawable.status_background_poor
                    else -> R.drawable.status_background_good
                }
                tvHealthStatus.setBackgroundResource(healthStatusBackground)
                
                // Set crop image based on crop type
                val cropImageResource = when (crop.cropType.lowercase()) {
                    "cereal" -> R.drawable.ic_cereal_crop
                    "vegetable" -> R.drawable.ic_vegetable_crop
                    "fruit" -> R.drawable.ic_fruit_crop
                    else -> R.drawable.ic_crop_placeholder
                }
                ivCropImage.setImageResource(cropImageResource)
                
                root.setOnClickListener {
                    onCropClick(crop)
                }
            }
        }
    }

    class CropDiffCallback : DiffUtil.ItemCallback<Crop>() {
        override fun areItemsTheSame(oldItem: Crop, newItem: Crop): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Crop, newItem: Crop): Boolean {
            return oldItem == newItem
        }
    }
}
