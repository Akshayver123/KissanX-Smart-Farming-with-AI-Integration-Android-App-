package com.kissanx.smartfarming.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey
import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
@Entity(
    tableName = "ai_recommendations",
    foreignKeys = [
        ForeignKey(
            entity = Farmer::class,
            parentColumns = ["id"],
            childColumns = ["farmerId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Crop::class,
            parentColumns = ["id"],
            childColumns = ["cropId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class AIRecommendation(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val farmerId: Long,
    val cropId: Long? = null,
    val recommendationType: String, // irrigation, fertilizer, pesticide, planting, harvesting
    val title: String,
    val description: String,
    val priority: String, // high, medium, low
    val actionRequired: String,
    val expectedBenefit: String,
    val implementationCost: Double? = null,
    val validUntil: Long? = null,
    val isImplemented: Boolean = false,
    val implementedDate: Long? = null,
    val feedback: String? = null,
    val confidence: Double, // AI confidence score 0-1
    val dataSource: String, // weather, soil, crop_stage, market_price
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) : Parcelable
