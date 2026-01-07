package com.kissanx.smartfarming.data.repository

import androidx.lifecycle.LiveData
import com.kissanx.smartfarming.data.database.dao.AIRecommendationDao
import com.kissanx.smartfarming.data.database.entities.AIRecommendation

class AIRecommendationRepository(private val aiRecommendationDao: AIRecommendationDao) {
    
    fun getRecommendationsByFarmerId(farmerId: Long): LiveData<List<AIRecommendation>> = 
        aiRecommendationDao.getRecommendationsByFarmerId(farmerId)
    
    fun getPendingRecommendationsByFarmerId(farmerId: Long): LiveData<List<AIRecommendation>> = 
        aiRecommendationDao.getPendingRecommendationsByFarmerId(farmerId)
    
    fun getRecommendationsByCropId(cropId: Long): LiveData<List<AIRecommendation>> = 
        aiRecommendationDao.getRecommendationsByCropId(cropId)
    
    fun getRecommendationsByType(farmerId: Long, type: String): LiveData<List<AIRecommendation>> = 
        aiRecommendationDao.getRecommendationsByType(farmerId, type)
    
    fun getRecommendationsByPriority(farmerId: Long, priority: String): LiveData<List<AIRecommendation>> = 
        aiRecommendationDao.getRecommendationsByPriority(farmerId, priority)
    
    suspend fun getRecommendationById(recommendationId: Long): AIRecommendation? = 
        aiRecommendationDao.getRecommendationById(recommendationId)
    
    suspend fun insertRecommendation(recommendation: AIRecommendation): Long = 
        aiRecommendationDao.insertRecommendation(recommendation)
    
    suspend fun insertRecommendations(recommendations: List<AIRecommendation>) = 
        aiRecommendationDao.insertRecommendations(recommendations)
    
    suspend fun updateRecommendation(recommendation: AIRecommendation) = 
        aiRecommendationDao.updateRecommendation(recommendation)
    
    suspend fun deleteRecommendation(recommendation: AIRecommendation) = 
        aiRecommendationDao.deleteRecommendation(recommendation)
    
    suspend fun markAsImplemented(recommendationId: Long, implementedDate: Long) = 
        aiRecommendationDao.markAsImplemented(recommendationId, implementedDate, System.currentTimeMillis())
    
    suspend fun addFeedback(recommendationId: Long, feedback: String) = 
        aiRecommendationDao.addFeedback(recommendationId, feedback, System.currentTimeMillis())
    
    suspend fun deleteExpiredRecommendations(currentTime: Long) = 
        aiRecommendationDao.deleteExpiredRecommendations(currentTime)
    
    suspend fun getPendingRecommendationsCount(farmerId: Long): Int = 
        aiRecommendationDao.getPendingRecommendationsCount(farmerId)
    
    suspend fun getHighPriorityRecommendationsCount(farmerId: Long): Int = 
        aiRecommendationDao.getHighPriorityRecommendationsCount(farmerId)
}
