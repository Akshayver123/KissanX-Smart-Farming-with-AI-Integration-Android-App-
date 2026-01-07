package com.kissanx.smartfarming.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.kissanx.smartfarming.R
import com.kissanx.smartfarming.data.database.entities.WeatherData
import com.kissanx.smartfarming.databinding.ItemHourlyWeatherBinding
import java.text.SimpleDateFormat
import java.util.*

class HourlyWeatherAdapter : ListAdapter<WeatherData, HourlyWeatherAdapter.HourlyWeatherViewHolder>(HourlyWeatherDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HourlyWeatherViewHolder {
        val binding = ItemHourlyWeatherBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return HourlyWeatherViewHolder(binding)
    }

    override fun onBindViewHolder(holder: HourlyWeatherViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class HourlyWeatherViewHolder(
        private val binding: ItemHourlyWeatherBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(weather: WeatherData) {
            binding.apply {
                // Format time
                val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
                val forecastTime = weather.forecastDate ?: weather.timestamp
                tvTime.text = timeFormat.format(Date(forecastTime))
                
                // Temperature
                tvTemperature.text = "${weather.temperature.toInt()}°"
                
                // Weather icon
                val iconResource = getWeatherIcon(weather.weatherCondition)
                ivWeatherIcon.setImageResource(iconResource)
                
                // Precipitation probability
                if (weather.rainfall > 0) {
                    tvPrecipitation.text = "${weather.rainfall.toInt()}%"
                } else {
                    tvPrecipitation.text = "0%"
                }
            }
        }
        
        private fun getWeatherIcon(condition: String): Int {
            return when (condition.lowercase()) {
                "clear" -> R.drawable.ic_sunny_small
                "clouds" -> R.drawable.ic_cloudy_small
                "rain" -> R.drawable.ic_rainy_small
                "drizzle" -> R.drawable.ic_drizzle_small
                "thunderstorm" -> R.drawable.ic_thunderstorm_small
                "snow" -> R.drawable.ic_snowy_small
                else -> R.drawable.ic_partly_cloudy_small
            }
        }
    }

    class HourlyWeatherDiffCallback : DiffUtil.ItemCallback<WeatherData>() {
        override fun areItemsTheSame(oldItem: WeatherData, newItem: WeatherData): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: WeatherData, newItem: WeatherData): Boolean {
            return oldItem == newItem
        }
    }
}
