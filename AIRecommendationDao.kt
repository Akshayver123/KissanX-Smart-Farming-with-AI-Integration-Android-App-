package com.kissanx.smartfarming.data.database.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.kissanx.smartfarming.data.database.entities.AIRecommendation

@Dao
interface AIRecommendationDao {
    
    @Query("SELECT * FROM ai_recommendations WHERE farmerId = :farmerId ORDER BY priority DESC, createdAt DESC")
    fun getRecommendationsByFarmerId(farmerId: Long): LiveData<List<AIRecommendation>>
    
    @Query("SELECT * FROM ai_recommendations WHERE farmerId = :farmerId AND isImplemented = 0 ORDER BY priority DESC, createdAt DESC")
    fun getPendingRecommendationsByFarmerId(farmerId: Long): LiveData<List<AIRecommendation>>
    
    @Query("SELECT * FROM ai_recommendations WHERE cropId = :cropId ORDER BY createdAt DESC")
    fun getRecommendationsByCropId(cropId: Long): LiveData<List<AIRecommendation>>
    
    @Query("SELECT * FROM ai_recommendations WHERE id = :recommendationId")
    suspend fun getRecommendationById(recommendationId: Long): AIRecommendation?
    
    @Query("SELECT * FROM ai_recommendations WHERE recommendationType = :type AND farmerId = :farmerId ORDER BY createdAt DESC")
    fun getRecommendationsByType(farmerId: Long, type: String): LiveData<List<AIRecommendation>>
    
    @Query("SELECT * FROM ai_recommendations WHERE priority = :priority AND farmerId = :farmerId AND isImplemented = 0 ORDER BY createdAt DESC")
    fun getRecommendationsByPriority(farmerId: Long, priority: String): LiveData<List<AIRecommendation>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecommendation(recommendation: AIRecommendation): Long
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecommendations(recommendations: List<AIRecommendation>)
    
    @Update
    suspend fun updateRecommendation(recommendation: AIRecommendation)
    
    @Delete
    suspend fun deleteRecommendation(recommendation: AIRecommendation)
    
    @Query("UPDATE ai_recommendations SET isImplemented = 1, implementedDate = :implementedDate, updatedAt = :timestamp WHERE id = :recommendationId")
    suspend fun markAsImplemented(recommendationId: Long, implementedDate: Long, timestamp: Long)
    
    @Query("UPDATE ai_recommendations SET feedback = :feedback, updatedAt = :timestamp WHERE id = :recommendationId")
    suspend fun addFeedback(recommendationId: Long, feedback: String, timestamp: Long)
    
    @Query("DELETE FROM ai_recommendations WHERE validUntil < :currentTime")
    suspend fun deleteExpiredRecommendations(currentTime: Long)
    
    @Query("SELECT COUNT(*) FROM ai_recommendations WHERE farmerId = :farmerId AND isImplemented = 0")
    suspend fun getPendingRecommendationsCount(farmerId: Long): Int
    
    @Query("SELECT COUNT(*) FROM ai_recommendations WHERE farmerId = :farmerId AND priority = 'high' AND isImplemented = 0")
    suspend fun getHighPriorityRecommendationsCount(farmerId: Long): Int
}
