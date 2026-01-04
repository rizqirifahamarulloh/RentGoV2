package com.example.rentgo.data.api

import retrofit2.Call
import retrofit2.http.GET

interface ApiService {
    // endpoint sementara untuk tes koneksi
    @GET("users")
    fun getListUsers(): Call<Any>
}