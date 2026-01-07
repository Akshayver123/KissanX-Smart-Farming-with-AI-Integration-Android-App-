
package com.kissanx.smartfarming.data.database

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import android.content.Context
import com.kissanx.smartfarming.data.database.entities.*
import com.kissanx.smartfarming.data.database.dao.*

@Database(
    entities = [
        Farmer::class,
        Crop::class,
        WeatherData::class,
        AIRecommendation::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class KissanXDatabase : RoomDatabase() {
    
    abstract fun farmerDao(): FarmerDao
    abstract fun cropDao(): CropDao
    abstract fun weatherDao(): WeatherDao
    abstract fun aiRecommendationDao(): AIRecommendationDao
    
    companion object {
        @Volatile
        private var INSTANCE: KissanXDatabase? = null
        
        fun getDatabase(context: Context): KissanXDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    KissanXDatabase::class.java,
                    "kissanx_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
