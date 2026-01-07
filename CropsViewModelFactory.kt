package com.kissanx.smartfarming.ui.crops

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.kissanx.smartfarming.data.repository.CropRepository

class CropsViewModelFactory(
    private val cropRepository: CropRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CropsViewModel::class.java)) {
            return CropsViewModel(cropRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
