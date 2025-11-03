package com.example.trafficcontrolapp.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey
    val username: String,
    val password: String,
    val fullName: String,
    val isAuthorized: Boolean = false,
    val role: String = "user" // user, admin, inspector
)
