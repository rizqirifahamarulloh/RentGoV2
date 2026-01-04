package com.example.rentgo.ui.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.rentgo.data.Car
import com.example.rentgo.data.CarRepository

class AddCarViewModel(application: Application) : AndroidViewModel(application) {
    private val mCarRepository: CarRepository = CarRepository(application)

    fun insert(car: Car) {
        mCarRepository.insert(car)
    }

    fun update(car: Car) {
        mCarRepository.update(car)
    }
}