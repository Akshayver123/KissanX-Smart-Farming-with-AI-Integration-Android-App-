package com.kissanx.smartfarming.data.repository

import androidx.lifecycle.LiveData
import com.kissanx.smartfarming.data.database.dao.FarmerDao
import com.kissanx.smartfarming.data.database.entities.Farmer

class FarmerRepository(private val farmerDao: FarmerDao) {
    
    fun getAllActiveFarmers(): LiveData<List<Farmer>> = farmerDao.getAllActiveFarmers()
    
    suspend fun getFarmerById(farmerId: Long): Farmer? = farmerDao.getFarmerById(farmerId)
    
    suspend fun getFarmerByEmail(email: String): Farmer? = farmerDao.getFarmerByEmail(email)
    
    suspend fun insertFarmer(farmer: Farmer): Long = farmerDao.insertFarmer(farmer)
    
    suspend fun updateFarmer(farmer: Farmer) = farmerDao.updateFarmer(farmer)
    
    suspend fun deleteFarmer(farmer: Farmer) = farmerDao.deleteFarmer(farmer)
    
    suspend fun deactivateFarmer(farmerId: Long) = farmerDao.deactivateFarmer(farmerId)
    
    suspend fun getActiveFarmersCount(): Int = farmerDao.getActiveFarmersCount()
}
