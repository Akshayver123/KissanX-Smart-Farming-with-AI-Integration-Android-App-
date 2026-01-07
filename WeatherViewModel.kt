package com.kissanx.smartfarming.ui.weather

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kissanx.smartfarming.data.database.entities.WeatherData
import com.kissanx.smartfarming.data.repository.WeatherRepository
import com.kissanx.smartfarming.data.repository.AIRecommendationRepository
import kotlinx.coroutines.launch

class WeatherViewModel(
    private val weatherRepository: WeatherRepository,
    private val aiRecommendationRepository: AIRecommendationRepository
) : ViewModel() {

    private val _currentWeather = MutableLiveData<WeatherData?>()
    val currentWeather: LiveData<WeatherData?> = _currentWeather

    private val _hourlyForecast = MutableLiveData<List<WeatherData>>()
    val hourlyForecast: LiveData<List<WeatherData>> = _hourlyForecast

    private val _dailyForecast = MutableLiveData<List<WeatherData>>()
    val dailyForecast: LiveData<List<WeatherData>> = _dailyForecast

    private val _farmingInsights = MutableLiveData<FarmingInsights>()
    val farmingInsights: LiveData<FarmingInsights> = _farmingInsights

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    fun loadWeatherData(latitude: Double, longitude: Double) {
        _isLoading.value = true
        _error.value = null
        
        viewModelScope.launch {
            try {
                // Load current weather from local database first
                val locationName = "Current Location" // You might want to reverse geocode this
                val localWeather = weatherRepository.getCurrentWeatherByLocation(locationName)
                
                if (localWeather != null) {
                    _currentWeather.value = localWeather
                    generateFarmingInsights(localWeather)
                }
                
                // Load forecast data
                loadForecastData(locationName)
                
                // In a real app, you would also fetch from API here
                // For demo purposes, we'll generate some sample data
                generateSampleWeatherData(latitude, longitude, locationName)
                
            } catch (e: Exception) {
                _error.value = "Failed to load weather data: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    private suspend fun loadForecastData(location: String) {
        weatherRepository.getWeatherForecastByLocation(location).observeForever { forecastList ->
            val hourlyData = mutableListOf<WeatherData>()
            val dailyData = mutableListOf<WeatherData>()
            
            forecastList.forEach { weather ->
                if (weather.isForecast) {
                    // Separate hourly and daily forecasts based on time intervals
                    val forecastTime = weather.forecastDate ?: 0
                    val currentTime = System.currentTimeMillis()
                    val timeDiff = forecastTime - currentTime
                    
                    if (timeDiff <= 24 * 60 * 60 * 1000) { // Next 24 hours
                        hourlyData.add(weather)
                    } else if (timeDiff <= 7 * 24 * 60 * 60 * 1000) { // Next 7 days
                        dailyData.add(weather)
                    }
                }
            }
            
            _hourlyForecast.value = hourlyData
            _dailyForecast.value = dailyData
        }
    }
    
    private suspend fun generateSampleWeatherData(latitude: Double, longitude: Double, location: String) {
        // Generate sample current weather
        val currentWeather = WeatherData(
            location = location,
            latitude = latitude,
            longitude = longitude,
            temperature = 28.0 + (Math.random() * 10 - 5), // 23-33°C
            humidity = 60.0 + (Math.random() * 30), // 60-90%
            pressure = 1013.0 + (Math.random() * 20 - 10), // 1003-1023 hPa
            windSpeed = 5.0 + (Math.random() * 15), // 5-20 km/h
            windDirection = Math.random() * 360,
            rainfall = if (Math.random() > 0.7) Math.random() * 10 else 0.0,
            uvIndex = 3.0 + (Math.random() * 8), // 3-11
            visibility = 8.0 + (Math.random() * 7), // 8-15 km
            weatherCondition = listOf("Clear", "Clouds", "Rain", "Drizzle").random(),
            weatherDescription = "Partly cloudy with occasional sunshine",
            iconCode = "02d",
            timestamp = System.currentTimeMillis(),
            isForecast = false
        )
        
        // Save to database and update UI
        weatherRepository.insertWeatherData(currentWeather)
        _currentWeather.value = currentWeather
        
        // Generate farming insights
        generateFarmingInsights(currentWeather)
        
        // Generate sample forecast data
        generateSampleForecastData(latitude, longitude, location)
    }
    
    private suspend fun generateSampleForecastData(latitude: Double, longitude: Double, location: String) {
        val forecastList = mutableListOf<WeatherData>()
        val currentTime = System.currentTimeMillis()
        
        // Generate 24 hours of hourly data
        for (i in 1..24) {
            val forecastTime = currentTime + (i * 60 * 60 * 1000) // Each hour
            val temp = 25.0 + (Math.random() * 8) + Math.sin(i * Math.PI / 12) * 5 // Temperature variation
            
            forecastList.add(
                WeatherData(
                    location = location,
                    latitude = latitude,
                    longitude = longitude,
                    temperature = temp,
                    humidity = 55.0 + (Math.random() * 35),
                    pressure = 1010.0 + (Math.random() * 15),
                    windSpeed = 8.0 + (Math.random() * 12),
                    windDirection = Math.random() * 360,
                    rainfall = if (Math.random() > 0.8) Math.random() * 5 else 0.0,
                    uvIndex = if (i in 6..18) 2.0 + (Math.random() * 9) else 0.0, // UV only during day
                    visibility = 10.0 + (Math.random() * 5),
                    weatherCondition = listOf("Clear", "Clouds", "Rain").random(),
                    weatherDescription = "Variable conditions",
                    iconCode = "02d",
                    timestamp = currentTime,
                    forecastDate = forecastTime,
                    isForecast = true
                )
            )
        }
        
        // Generate 7 days of daily data
        for (i in 1..7) {
            val forecastTime = currentTime + (i * 24 * 60 * 60 * 1000) // Each day
            val temp = 26.0 + (Math.random() * 10)
            
            forecastList.add(
                WeatherData(
                    location = location,
                    latitude = latitude,
                    longitude = longitude,
                    temperature = temp,
                    humidity = 60.0 + (Math.random() * 30),
                    pressure = 1012.0 + (Math.random() * 10),
                    windSpeed = 10.0 + (Math.random() * 10),
                    windDirection = Math.random() * 360,
                    rainfall = if (Math.random() > 0.6) Math.random() * 15 else 0.0,
                    uvIndex = 4.0 + (Math.random() * 7),
                    visibility = 12.0 + (Math.random() * 3),
                    weatherCondition = listOf("Clear", "Clouds", "Rain", "Thunderstorm").random(),
                    weatherDescription = "Daily forecast",
                    iconCode = "03d",
                    timestamp = currentTime,
                    forecastDate = forecastTime,
                    isForecast = true
                )
            )
        }
        
        // Save forecast data
        weatherRepository.insertWeatherDataList(forecastList)
    }
    
    private fun generateFarmingInsights(weather: WeatherData) {
        val insights = FarmingInsights(
            irrigationAdvice = getIrrigationAdvice(weather),
            plantingAdvice = getPlantingAdvice(weather),
            pestAdvice = getPestAdvice(weather)
        )
        
        _farmingInsights.value = insights
    }
    
    private fun getIrrigationAdvice(weather: WeatherData): String {
        return when {
            weather.rainfall > 10 -> "Reduce irrigation - sufficient rainfall expected"
            weather.temperature > 35 -> "Increase irrigation frequency due to high temperature"
            weather.humidity < 40 -> "Monitor soil moisture - low humidity may increase water needs"
            else -> "Maintain regular irrigation schedule"
        }
    }
    
    private fun getPlantingAdvice(weather: WeatherData): String {
        return when {
            weather.temperature in 20.0..30.0 && weather.humidity > 50 -> "Excellent conditions for planting"
            weather.temperature > 35 -> "Avoid planting - temperature too high"
            weather.rainfall > 20 -> "Wait for rain to subside before planting"
            else -> "Moderate conditions for planting with proper care"
        }
    }
    
    private fun getPestAdvice(weather: WeatherData): String {
        return when {
            weather.humidity > 80 && weather.temperature > 25 -> "High risk - monitor for fungal diseases"
            weather.temperature in 25.0..30.0 -> "Moderate pest activity expected"
            weather.rainfall > 15 -> "Increased pest breeding conditions"
            else -> "Low pest risk - maintain regular monitoring"
        }
    }
    
    fun refreshWeatherData(latitude: Double, longitude: Double) {
        loadWeatherData(latitude, longitude)
    }
}

data class FarmingInsights(
    val irrigationAdvice: String,
    val plantingAdvice: String,
    val pestAdvice: String
)
