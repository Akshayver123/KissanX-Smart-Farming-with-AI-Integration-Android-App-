package com.kissanx.smartfarming.data.database.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.kissanx.smartfarming.data.database.entities.WeatherData

@Dao
interface WeatherDao {
    
    @Query("SELECT * FROM weather_data WHERE location = :location AND isForecast = 0 ORDER BY timestamp DESC LIMIT 1")
    suspend fun getCurrentWeatherByLocation(location: String): WeatherData?
    
    @Query("SELECT * FROM weather_data WHERE location = :location AND isForecast = 1 ORDER BY forecastDate ASC")
    fun getWeatherForecastByLocation(location: String): LiveData<List<WeatherData>>
    
    @Query("SELECT * FROM weather_data WHERE location = :location AND timestamp BETWEEN :startDate AND :endDate ORDER BY timestamp DESC")
    suspend fun getWeatherHistoryByLocation(location: String, startDate: Long, endDate: Long): List<WeatherData>
    
    @Query("SELECT * FROM weather_data WHERE latitude BETWEEN :minLat AND :maxLat AND longitude BETWEEN :minLon AND :maxLon AND isForecast = 0 ORDER BY timestamp DESC LIMIT 1")
    suspend fun getNearestWeatherData(minLat: Double, maxLat: Double, minLon: Double, maxLon: Double): WeatherData?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeatherData(weatherData: WeatherData): Long
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeatherDataList(weatherDataList: List<WeatherData>)
    
    @Update
    suspend fun updateWeatherData(weatherData: WeatherData)
    
    @Delete
    suspend fun deleteWeatherData(weatherData: WeatherData)
    
    @Query("DELETE FROM weather_data WHERE timestamp < :cutoffTime")
    suspend fun deleteOldWeatherData(cutoffTime: Long)
    
    @Query("DELETE FROM weather_data WHERE isForecast = 1 AND forecastDate < :currentTime")
    suspend fun deleteExpiredForecasts(currentTime: Long)
    
    @Query("SELECT AVG(temperature) FROM weather_data WHERE location = :location AND timestamp BETWEEN :startDate AND :endDate")
    suspend fun getAverageTemperature(location: String, startDate: Long, endDate: Long): Double?
    
    @Query("SELECT SUM(rainfall) FROM weather_data WHERE location = :location AND timestamp BETWEEN :startDate AND :endDate")
    suspend fun getTotalRainfall(location: String, startDate: Long, endDate: Long): Double?
}
