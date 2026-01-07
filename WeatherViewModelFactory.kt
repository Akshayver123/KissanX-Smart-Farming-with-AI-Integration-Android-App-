package com.kissanx.smartfarming.ui.weather

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.kissanx.smartfarming.data.repository.WeatherRepository
import com.kissanx.smartfarming.data.repository.AIRecommendationRepository

class WeatherViewModelFactory(
    private val weatherRepository: WeatherRepository,
    private val aiRecommendationRepository: AIRecommendationRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(WeatherViewModel::class.java)) {
            return WeatherViewModel(weatherRepository, aiRecommendationRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
