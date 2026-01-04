package com.example.rentgo.ui.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.rentgo.data.Car
import com.example.rentgo.data.CarRepository

class DetailViewModel(application: Application) : AndroidViewModel(application) {
    private val mCarRepository: CarRepository = CarRepository(application)

    fun delete(car: Car) {
        mCarRepository.delete(car)
    }
}