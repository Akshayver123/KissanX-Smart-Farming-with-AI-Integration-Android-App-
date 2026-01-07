package com.kissanx.smartfarming.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
@Entity(tableName = "farmers")
data class Farmer(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val email: String,
    val phoneNumber: String,
    val farmLocation: String,
    val farmSize: Double, // in acres
    val farmType: String, // organic, conventional, etc.
    val registrationDate: Long = System.currentTimeMillis(),
    val profileImageUrl: String? = null,
    val isActive: Boolean = true
) : Parcelable
