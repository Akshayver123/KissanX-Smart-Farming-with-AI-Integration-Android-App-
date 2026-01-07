package com.kissanx.smartfarming.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey
import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
@Entity(
    tableName = "crops",
    foreignKeys = [
        ForeignKey(
            entity = Farmer::class,
            parentColumns = ["id"],
            childColumns = ["farmerId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class Crop(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val farmerId: Long,
    val cropName: String,
    val cropType: String, // cereal, vegetable, fruit, etc.
    val plantingDate: Long,
    val expectedHarvestDate: Long,
    val actualHarvestDate: Long? = null,
    val fieldArea: Double, // in acres
    val soilType: String,
    val irrigationType: String,
    val currentStage: String, // seedling, vegetative, flowering, fruiting, harvest
    val healthStatus: String, // excellent, good, fair, poor
    val expectedYield: Double? = null,
    val actualYield: Double? = null,
    val notes: String? = null,
    val imageUrl: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) : Parcelable
