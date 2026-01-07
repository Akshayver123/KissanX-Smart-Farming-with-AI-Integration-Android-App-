package com.kissanx.smartfarming.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.kissanx.smartfarming.R
import com.kissanx.smartfarming.data.database.entities.WeatherData
import com.kissanx.smartfarming.databinding.ItemDailyWeatherBinding
import java.text.SimpleDateFormat
import java.util.*

class DailyWeatherAdapter : ListAdapter<WeatherData, DailyWeatherAdapter.DailyWeatherViewHolder>(DailyWeatherDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DailyWeatherViewHolder {
        val binding = ItemDailyWeatherBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return DailyWeatherViewHolder(binding)
    }

    override fun onBindViewHolder(holder: DailyWeatherViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class DailyWeatherViewHolder(
        private val binding: ItemDailyWeatherBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(weather: WeatherData) {
            binding.apply {
                // Format day
                val dayFormat = SimpleDateFormat("EEE", Locale.getDefault())
                val forecastTime = weather.forecastDate ?: weather.timestamp
                tvDay.text = dayFormat.format(Date(forecastTime))
                
                // Weather icon
                val iconResource = getWeatherIcon(weather.weatherCondition)
                ivWeatherIcon.setImageResource(iconResource)
                
                // Weather description
                tvWeatherDescription.text = weather.weatherCondition
                
                // Temperature range (simulated high/low)
                val highTemp = weather.temperature + 3
                val lowTemp = weather.temperature - 5
                tvTemperatureRange.text = "${highTemp.toInt()}° / ${lowTemp.toInt()}°"
                
                // Precipitation
                tvPrecipitation.text = "${weather.rainfall.toInt()}%"
            }
        }
        
        private fun getWeatherIcon(condition: String): Int {
            return when (condition.lowercase()) {
                "clear" -> R.drawable.ic_sunny
                "clouds" -> R.drawable.ic_cloudy
                "rain" -> R.drawable.ic_rainy
                "drizzle" -> R.drawable.ic_drizzle
                "thunderstorm" -> R.drawable.ic_thunderstorm
                "snow" -> R.drawable.ic_snowy
                else -> R.drawable.ic_partly_cloudy
            }
        }
    }

    class DailyWeatherDiffCallback : DiffUtil.ItemCallback<WeatherData>() {
        override fun areItemsTheSame(oldItem: WeatherData, newItem: WeatherData): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: WeatherData, newItem: WeatherData): Boolean {
            return oldItem == newItem
        }
    }
}
