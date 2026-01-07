package com.kissanx.smartfarming.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.kissanx.smartfarming.R
import com.kissanx.smartfarming.data.database.entities.AIRecommendation
import com.kissanx.smartfarming.databinding.ItemRecommendationBinding
import java.text.SimpleDateFormat
import java.util.*

class RecommendationAdapter(
    private val onRecommendationClick: (AIRecommendation) -> Unit
) : ListAdapter<AIRecommendation, RecommendationAdapter.RecommendationViewHolder>(RecommendationDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecommendationViewHolder {
        val binding = ItemRecommendationBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return RecommendationViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RecommendationViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class RecommendationViewHolder(
        private val binding: ItemRecommendationBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(recommendation: AIRecommendation) {
            binding.apply {
                tvRecommendationTitle.text = recommendation.title
                tvRecommendationDescription.text = recommendation.description
                
                // Set priority with appropriate background
                tvPriority.text = recommendation.priority.uppercase()
                val priorityBackground = when (recommendation.priority.lowercase()) {
                    "high" -> R.drawable.priority_background_high
                    "medium" -> R.drawable.priority_background_medium
                    "low" -> R.drawable.priority_background_low
                    else -> R.drawable.priority_background_medium
                }
                tvPriority.setBackgroundResource(priorityBackground)
                
                // Set recommendation icon based on type
                val iconResource = when (recommendation.recommendationType.lowercase()) {
                    "irrigation" -> R.drawable.ic_irrigation
                    "fertilizer" -> R.drawable.ic_fertilizer
                    "pesticide" -> R.drawable.ic_pesticide
                    "planting" -> R.drawable.ic_planting
                    "harvesting" -> R.drawable.ic_harvesting
                    else -> R.drawable.ic_ai_recommendation
                }
                ivRecommendationIcon.setImageResource(iconResource)
                
                // Format time
                val timeAgo = getTimeAgo(recommendation.createdAt)
                tvRecommendationTime.text = timeAgo
                
                root.setOnClickListener {
                    onRecommendationClick(recommendation)
                }
            }
        }
        
        private fun getTimeAgo(timestamp: Long): String {
            val now = System.currentTimeMillis()
            val diff = now - timestamp
            
            return when {
                diff < 60 * 1000 -> "Just now"
                diff < 60 * 60 * 1000 -> "${diff / (60 * 1000)} minutes ago"
                diff < 24 * 60 * 60 * 1000 -> "${diff / (60 * 60 * 1000)} hours ago"
                diff < 7 * 24 * 60 * 60 * 1000 -> "${diff / (24 * 60 * 60 * 1000)} days ago"
                else -> {
                    val dateFormat = SimpleDateFormat("MMM dd", Locale.getDefault())
                    dateFormat.format(Date(timestamp))
                }
            }
        }
    }

    class RecommendationDiffCallback : DiffUtil.ItemCallback<AIRecommendation>() {
        override fun areItemsTheSame(oldItem: AIRecommendation, newItem: AIRecommendation): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: AIRecommendation, newItem: AIRecommendation): Boolean {
            return oldItem == newItem
        }
    }
}
