package com.kissanx.smartfarming.data.repository

import androidx.lifecycle.LiveData
import com.kissanx.smartfarming.data.database.dao.WeatherDao
import com.kissanx.smartfarming.data.database.entities.WeatherData

class WeatherRepository(private val weatherDao: WeatherDao) {
    
    suspend fun getCurrentWeatherByLocation(location: String): WeatherData? = 
        weatherDao.getCurrentWeatherByLocation(location)
    
    fun getWeatherForecastByLocation(location: String): LiveData<List<WeatherData>> = 
        weatherDao.getWeatherForecastByLocation(location)
    
    suspend fun getWeatherHistoryByLocation(location: String, startDate: Long, endDate: Long): List<WeatherData> = 
        weatherDao.getWeatherHistoryByLocation(location, startDate, endDate)
    
    suspend fun getNearestWeatherData(minLat: Double, maxLat: Double, minLon: Double, maxLon: Double): WeatherData? = 
        weatherDao.getNearestWeatherData(minLat, maxLat, minLon, maxLon)
    
    suspend fun insertWeatherData(weatherData: WeatherData): Long = weatherDao.insertWeatherData(weatherData)
    
    suspend fun insertWeatherDataList(weatherDataList: List<WeatherData>) = 
        weatherDao.insertWeatherDataList(weatherDataList)
    
    suspend fun updateWeatherData(weatherData: WeatherData) = weatherDao.updateWeatherData(weatherData)
    
    suspend fun deleteWeatherData(weatherData: WeatherData) = weatherDao.deleteWeatherData(weatherData)
    
    suspend fun deleteOldWeatherData(cutoffTime: Long) = weatherDao.deleteOldWeatherData(cutoffTime)
    
    suspend fun deleteExpiredForecasts(currentTime: Long) = weatherDao.deleteExpiredForecasts(currentTime)
    
    suspend fun getAverageTemperature(location: String, startDate: Long, endDate: Long): Double? = 
        weatherDao.getAverageTemperature(location, startDate, endDate)
    
    suspend fun getTotalRainfall(location: String, startDate: Long, endDate: Long): Double? = 
        weatherDao.getTotalRainfall(location, startDate, endDate)
}
