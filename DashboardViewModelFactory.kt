package com.kissanx.smartfarming.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.kissanx.smartfarming.data.repository.FarmerRepository
import com.kissanx.smartfarming.data.repository.CropRepository
import com.kissanx.smartfarming.data.repository.WeatherRepository
import com.kissanx.smartfarming.data.repository.AIRecommendationRepository

class DashboardViewModelFactory(
    private val farmerRepository: FarmerRepository,
    private val cropRepository: CropRepository,
    private val weatherRepository: WeatherRepository,
    private val aiRecommendationRepository: AIRecommendationRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DashboardViewModel::class.java)) {
            return DashboardViewModel(
                farmerRepository,
                cropRepository,
                weatherRepository,
                aiRecommendationRepository
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
