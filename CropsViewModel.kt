package com.kissanx.smartfarming.ui.crops

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kissanx.smartfarming.data.database.entities.Crop
import com.kissanx.smartfarming.data.repository.CropRepository
import kotlinx.coroutines.launch

class CropsViewModel(
    private val cropRepository: CropRepository
) : ViewModel() {

    private val _crops = MutableLiveData<List<Crop>>()
    val crops: LiveData<List<Crop>> = _crops

    private val _filteredCrops = MutableLiveData<List<Crop>>()
    val filteredCrops: LiveData<List<Crop>> = _filteredCrops

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private var allCrops: List<Crop> = emptyList()
    private var currentSearchQuery: String = ""

    fun loadCrops(farmerId: Long) {
        _isLoading.value = true
        
        cropRepository.getCropsByFarmerId(farmerId).observeForever { cropsList ->
            allCrops = cropsList
            _crops.value = cropsList
            _isLoading.value = false
            
            // Apply current search if any
            if (currentSearchQuery.isNotEmpty()) {
                searchCrops(currentSearchQuery)
            }
        }
    }
    
    fun searchCrops(query: String) {
        currentSearchQuery = query
        
        if (query.isEmpty()) {
            _crops.value = allCrops
            return
        }
        
        val filteredList = allCrops.filter { crop ->
            crop.cropName.contains(query, ignoreCase = true) ||
            crop.cropType.contains(query, ignoreCase = true) ||
            crop.currentStage.contains(query, ignoreCase = true) ||
            crop.healthStatus.contains(query, ignoreCase = true)
        }
        
        _crops.value = filteredList
    }
    
    fun filterCropsByType(cropType: String) {
        if (cropType == "all") {
            _crops.value = allCrops
            return
        }
        
        val filteredList = allCrops.filter { crop ->
            crop.cropType.equals(cropType, ignoreCase = true)
        }
        
        _crops.value = filteredList
    }
    
    fun filterCropsByStage(stage: String) {
        if (stage == "all") {
            _crops.value = allCrops
            return
        }
        
        val filteredList = allCrops.filter { crop ->
            crop.currentStage.equals(stage, ignoreCase = true)
        }
        
        _crops.value = filteredList
    }
    
    fun filterCropsByHealth(healthStatus: String) {
        if (healthStatus == "all") {
            _crops.value = allCrops
            return
        }
        
        val filteredList = allCrops.filter { crop ->
            crop.healthStatus.equals(healthStatus, ignoreCase = true)
        }
        
        _crops.value = filteredList
    }
    
    fun sortCrops(sortBy: String) {
        val currentList = _crops.value ?: return
        
        val sortedList = when (sortBy) {
            "name" -> currentList.sortedBy { it.cropName }
            "planting_date" -> currentList.sortedByDescending { it.plantingDate }
            "harvest_date" -> currentList.sortedBy { it.expectedHarvestDate }
            "area" -> currentList.sortedByDescending { it.fieldArea }
            "health" -> currentList.sortedBy { getHealthPriority(it.healthStatus) }
            else -> currentList
        }
        
        _crops.value = sortedList
    }
    
    private fun getHealthPriority(healthStatus: String): Int {
        return when (healthStatus.lowercase()) {
            "poor" -> 1
            "fair" -> 2
            "good" -> 3
            "excellent" -> 4
            else -> 0
        }
    }
    
    fun deleteCrop(crop: Crop) {
        viewModelScope.launch {
            try {
                cropRepository.deleteCrop(crop)
                // The LiveData will automatically update the UI
            } catch (e: Exception) {
                // Handle error
            }
        }
    }
    
    fun updateCropStage(cropId: Long, newStage: String) {
        viewModelScope.launch {
            try {
                cropRepository.updateCropStage(cropId, newStage)
                // The LiveData will automatically update the UI
            } catch (e: Exception) {
                // Handle error
            }
        }
    }
}
