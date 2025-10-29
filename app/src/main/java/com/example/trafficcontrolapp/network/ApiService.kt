package com.example.trafficcontrolapp.network

import retrofit2.http.Body
import retrofit2.http.POST

interface ApiService {
    @POST("auth/login")
    suspend fun login(@Body loginRequest: LoginRequest): LoginResponse
}

data class LoginRequest(
    val username: String,
    val password: String
)

data class LoginResponse(
    val success: Boolean,
    val message: String,
    val data: UserData? = null
)

data class UserData(
    val id: String,
    val username: String,
    val fullName: String,
    val email: String? = null,
    val role: String,
    val isAuthorized: Boolean = false,
    val token: String? = null
)
