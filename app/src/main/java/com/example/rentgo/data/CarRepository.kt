package com.example.rentgo.data

import android.app.Application
import androidx.lifecycle.LiveData
import com.example.rentgo.data.local.room.CarDao
import com.example.rentgo.data.local.room.RentGoDatabase
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class CarRepository(application: Application) {
    private val mCarDao: CarDao
    private val executorService: ExecutorService = Executors.newSingleThreadExecutor()

    init {
        val db = RentGoDatabase.getDatabase(application)
        mCarDao = db.carDao()
    }

    fun getAllCars(): LiveData<List<Car>> = mCarDao.getAllCars()

    fun insert(car: Car) {
        executorService.execute { mCarDao.insert(car) }
    }

    fun update(car: Car) {
        executorService.execute { mCarDao.update(car) }
    }

    fun delete(car: Car) {
        executorService.execute { mCarDao.delete(car) }
    }
}