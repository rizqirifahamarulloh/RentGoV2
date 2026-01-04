package com.example.rentgo.data.local.room

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Update
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.rentgo.data.Car

@Dao
interface CarDao {
    // Perintah untuk menyimpan data
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun insert(car: Car)

    // Perintah untuk menghapus data
    @Delete
    fun delete(car: Car)

    @Update
    fun update(car: Car)

    // Perintah untuk mengambil semua data
    @Query("SELECT * from car_table ORDER BY id DESC")
    fun getAllCars(): LiveData<List<Car>>
}