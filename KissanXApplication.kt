
package com.kissanx.smartfarming

import android.app.Application
import com.kissanx.smartfarming.data.database.KissanXDatabase
import com.kissanx.smartfarming.data.repository.FarmerRepository
import com.kissanx.smartfarming.data.repository.CropRepository
import com.kissanx.smartfarming.data.repository.WeatherRepository
import com.kissanx.smartfarming.data.repository.AIRecommendationRepository

class KissanXApplication : Application() {
    
    val database by lazy { KissanXDatabase.getDatabase(this) }
    
    val farmerRepository by lazy { FarmerRepository(database.farmerDao()) }
    val cropRepository by lazy { CropRepository(database.cropDao()) }
    val weatherRepository by lazy { WeatherRepository(database.weatherDao()) }
    val aiRecommendationRepository by lazy { AIRecommendationRepository(database.aiRecommendationDao()) }
    
    override fun onCreate() {
        super.onCreate()
    }
}
