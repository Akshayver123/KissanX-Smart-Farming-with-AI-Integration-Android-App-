package com.kissanx.smartfarming.ui.dashboard

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kissanx.smartfarming.data.database.entities.Farmer
import com.kissanx.smartfarming.data.database.entities.Crop
import com.kissanx.smartfarming.data.database.entities.WeatherData
import com.kissanx.smartfarming.data.database.entities.AIRecommendation
import com.kissanx.smartfarming.data.repository.FarmerRepository
import com.kissanx.smartfarming.data.repository.CropRepository
import com.kissanx.smartfarming.data.repository.WeatherRepository
import com.kissanx.smartfarming.data.repository.AIRecommendationRepository
import kotlinx.coroutines.launch

class DashboardViewModel(
    private val farmerRepository: FarmerRepository,
    private val cropRepository: CropRepository,
    private val weatherRepository: WeatherRepository,
    private val aiRecommendationRepository: AIRecommendationRepository
) : ViewModel() {

    private val _farmer = MutableLiveData<Farmer?>()
    val farmer: LiveData<Farmer?> = _farmer

    private val _recentCrops = MutableLiveData<List<Crop>>()
    val recentCrops: LiveData<List<Crop>> = _recentCrops

    private val _recommendations = MutableLiveData<List<AIRecommendation>>()
    val recommendations: LiveData<List<AIRecommendation>> = _recommendations

    private val _activeCropsCount = MutableLiveData<Int>()
    val activeCropsCount: LiveData<Int> = _activeCropsCount

    private val _currentWeather = MutableLiveData<WeatherData?>()
    val currentWeather: LiveData<WeatherData?> = _currentWeather

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    fun loadDashboardData(farmerId: Long) {
        _isLoading.value = true
        
        viewModelScope.launch {
            try {
                // Load farmer data
                val farmer = farmerRepository.getFarmerById(farmerId)
                _farmer.value = farmer
                
                // Load crops count
                val cropsCount = cropRepository.getCropCountByFarmerId(farmerId)
                _activeCropsCount.value = cropsCount
                
                // Load weather data for farmer's location
                farmer?.let {
                    val weather = weatherRepository.getCurrentWeatherByLocation(it.farmLocation)
                    _currentWeather.value = weather
                }
                
                // Observe live data
                cropRepository.getActiveCropsByFarmerId(farmerId).observeForever { crops ->
                    _recentCrops.value = crops
                }
                
                aiRecommendationRepository.getPendingRecommendationsByFarmerId(farmerId).observeForever { recommendations ->
                    _recommendations.value = recommendations
                }
                
            } catch (e: Exception) {
                // Handle error
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun refreshWeatherData(location: String) {
        viewModelScope.launch {
            try {
                // In a real app, this would call a weather API
                // For now, we'll just fetch from local database
                val weather = weatherRepository.getCurrentWeatherByLocation(location)
                _currentWeather.value = weather
            } catch (e: Exception) {
                // Handle error
            }
        }
    }
}
