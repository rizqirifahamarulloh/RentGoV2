package com.example.rentgo.ui.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import com.example.rentgo.data.Car
import com.example.rentgo.data.CarRepository

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val mCarRepository: CarRepository = CarRepository(application)

    // Fungsi untuk memantau data mobil dari database secara real-time
    fun getAllCars(): LiveData<List<Car>> = mCarRepository.getAllCars()
}