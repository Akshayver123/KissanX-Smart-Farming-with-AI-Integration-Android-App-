package com.kissanx.smartfarming.data.database.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.kissanx.smartfarming.data.database.entities.Farmer

@Dao
interface FarmerDao {
    
    @Query("SELECT * FROM farmers WHERE id = :farmerId")
    suspend fun getFarmerById(farmerId: Long): Farmer?
    
    @Query("SELECT * FROM farmers WHERE email = :email LIMIT 1")
    suspend fun getFarmerByEmail(email: String): Farmer?
    
    @Query("SELECT * FROM farmers WHERE isActive = 1")
    fun getAllActiveFarmers(): LiveData<List<Farmer>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFarmer(farmer: Farmer): Long

    @Update
    suspend fun updateFarmer(farmer: Farmer)
    
    @Delete
    suspend fun deleteFarmer(farmer: Farmer)
    
    @Query("UPDATE farmers SET isActive = 0 WHERE id = :farmerId")
    suspend fun deactivateFarmer(farmerId: Long)
    
    @Query("SELECT COUNT(*) FROM farmers WHERE isActive = 1")
    suspend fun getActiveFarmersCount(): Int
}
