package com.example.rentgo.data

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.parcelize.Parcelize

@Entity(tableName = "car_table")
@Parcelize
data class Car(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val brand: String,
    val type: String,
    val price: String,
    val description: String,
    val category: String,
    val transmission: String,
    val imageUri: String? = null // Menyimpan alamat foto dari galeri
) : Parcelable