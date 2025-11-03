package com.example.trafficcontrolapp.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class UserRepository(private val userDao: UserDao) {
    
    suspend fun authenticateUser(username: String, password: String): User? {
        return withContext(Dispatchers.IO) {
            userDao.authenticateUser(username, password)
        }
    }
    
    suspend fun getUserByUsername(username: String): User? {
        return withContext(Dispatchers.IO) {
            userDao.getUserByUsername(username)
        }
    }
    
    suspend fun insertUser(user: User) {
        withContext(Dispatchers.IO) {
            userDao.insertUser(user)
        }
    }
    
    suspend fun updateAuthorization(username: String, isAuthorized: Boolean) {
        withContext(Dispatchers.IO) {
            userDao.updateAuthorization(username, isAuthorized)
        }
    }
    
    // Demo kullanıcıları ekle
    suspend fun initializeDemoUsers() {
        val demoUsers = listOf(
            User("admin", "admin123", "Sistem Yöneticisi", true, "admin"),
            User("inspector", "inspector123", "Denetim Uzmanı", true, "inspector"),
            User("user", "user123", "Normal Kullanıcı", false, "user")
        )
        
        demoUsers.forEach { user ->
            insertUser(user)
        }
    }
}
