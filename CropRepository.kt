package com.kissanx.smartfarming.data.repository

import androidx.lifecycle.LiveData
import com.kissanx.smartfarming.data.database.dao.CropDao
import com.kissanx.smartfarming.data.database.entities.Crop

class CropRepository(private val cropDao: CropDao) {
    
    fun getCropsByFarmerId(farmerId: Long): LiveData<List<Crop>> = cropDao.getCropsByFarmerId(farmerId)
    
    fun getActiveCropsByFarmerId(farmerId: Long): LiveData<List<Crop>> = cropDao.getActiveCropsByFarmerId(farmerId)
    
    fun getCropsByType(cropType: String): LiveData<List<Crop>> = cropDao.getCropsByType(cropType)
    
    suspend fun getCropById(cropId: Long): Crop? = cropDao.getCropById(cropId)
    
    suspend fun getCropsForHarvestPeriod(startDate: Long, endDate: Long): List<Crop> = 
        cropDao.getCropsForHarvestPeriod(startDate, endDate)
    
    suspend fun insertCrop(crop: Crop): Long = cropDao.insertCrop(crop)
    
    suspend fun updateCrop(crop: Crop) = cropDao.updateCrop(crop)
    
    suspend fun deleteCrop(crop: Crop) = cropDao.deleteCrop(crop)
    
    suspend fun updateCropStage(cropId: Long, stage: String) = 
        cropDao.updateCropStage(cropId, stage, System.currentTimeMillis())
    
    suspend fun harvestCrop(cropId: Long, yield: Double, harvestDate: Long) = 
        cropDao.harvestCrop(cropId, yield, harvestDate, System.currentTimeMillis())
    
    suspend fun getCropCountByFarmerId(farmerId: Long): Int = cropDao.getCropCountByFarmerId(farmerId)
    
    suspend fun getAverageYieldByFarmerId(farmerId: Long): Double? = cropDao.getAverageYieldByFarmerId(farmerId)
}
