package com.kissanx.smartfarming.data.database.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.kissanx.smartfarming.data.database.entities.Crop

@Dao
interface CropDao {
    
    @Query("SELECT * FROM crops WHERE farmerId = :farmerId ORDER BY plantingDate DESC")
    fun getCropsByFarmerId(farmerId: Long): LiveData<List<Crop>>
    
    @Query("SELECT * FROM crops WHERE id = :cropId")
    suspend fun getCropById(cropId: Long): Crop?
    
    @Query("SELECT * FROM crops WHERE farmerId = :farmerId AND currentStage != 'harvested' ORDER BY plantingDate DESC")
    fun getActiveCropsByFarmerId(farmerId: Long): LiveData<List<Crop>>
    
    @Query("SELECT * FROM crops WHERE expectedHarvestDate BETWEEN :startDate AND :endDate")
    suspend fun getCropsForHarvestPeriod(startDate: Long, endDate: Long): List<Crop>
    
    @Query("SELECT * FROM crops WHERE cropType = :cropType ORDER BY plantingDate DESC")
    fun getCropsByType(cropType: String): LiveData<List<Crop>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCrop(crop: Crop): Long
    
    @Update
    suspend fun updateCrop(crop: Crop)
    
    @Delete
    suspend fun deleteCrop(crop: Crop)
    
    @Query("UPDATE crops SET currentStage = :stage, updatedAt = :timestamp WHERE id = :cropId")
    suspend fun updateCropStage(cropId: Long, stage: String, timestamp: Long)
    
    @Query("UPDATE crops SET actualYield = :yield, actualHarvestDate = :harvestDate, currentStage = 'harvested', updatedAt = :timestamp WHERE id = :cropId")
    suspend fun harvestCrop(cropId: Long, yield: Double, harvestDate: Long, timestamp: Long)
    
    @Query("SELECT COUNT(*) FROM crops WHERE farmerId = :farmerId")
    suspend fun getCropCountByFarmerId(farmerId: Long): Int
    
    @Query("SELECT AVG(actualYield) FROM crops WHERE farmerId = :farmerId AND actualYield IS NOT NULL")
    suspend fun getAverageYieldByFarmerId(farmerId: Long): Double?
}
