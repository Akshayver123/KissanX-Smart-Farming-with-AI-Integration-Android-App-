package com.kissanx.smartfarming.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
@Entity(tableName = "weather_data")
data class WeatherData(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val location: String,
    val latitude: Double,
    val longitude: Double,
    val temperature: Double, // in Celsius
    val humidity: Double, // percentage
    val pressure: Double, // in hPa
    val windSpeed: Double, // in km/h
    val windDirection: Double, // in degrees
    val rainfall: Double, // in mm
    val uvIndex: Double,
    val visibility: Double, // in km
    val weatherCondition: String, // sunny, cloudy, rainy, etc.
    val weatherDescription: String,
    val iconCode: String,
    val timestamp: Long = System.currentTimeMillis(),
    val forecastDate: Long? = null, // for forecast data
    val isForecast: Boolean = false
) : Parcelable
