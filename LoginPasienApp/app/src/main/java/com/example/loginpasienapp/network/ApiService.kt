package com.example.loginpasienapp.network

import com.example.loginpasienapp.model.LoginRequest
import com.example.loginpasienapp.model.LoginResponse
import com.example.loginpasienapp.model.PasienResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

interface ApiService {

    // Endpoint login - tidak butuh token
    @POST("login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<LoginResponse>

    // Endpoint data pasien - wajib pakai Bearer token
    @GET("pasien")
    suspend fun getPasien(
        @Header("Authorization") token: String
    ): Response<PasienResponse>
}
