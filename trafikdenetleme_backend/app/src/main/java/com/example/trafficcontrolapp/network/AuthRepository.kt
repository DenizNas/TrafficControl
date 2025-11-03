package com.example.trafficcontrolapp.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.io.IOException

class AuthRepository {
    private val apiService = ApiClient.apiService
    
    suspend fun login(username: String, password: String): Result<LoginResponse> {
        return withContext(Dispatchers.IO) {
            try {
                // Local admin kontrolü - internet bağlantısı olmadan çalışır
                if (username == "admin" && password == "admin123") {
                    delay(1000) // Gerçekçi bir gecikme
                    val adminUser = UserData(
                        id = "admin_001",
                        username = "admin",
                        fullName = "Sistem Yöneticisi",
                        email = "admin@traffic.gov.tr",
                        role = "ADMIN",
                        isAuthorized = true,
                        token = "admin_token_123"
                    )
                    val response = LoginResponse(
                        success = true,
                        message = "Giriş başarılı",
                        data = adminUser
                    )
                    return@withContext Result.success(response)
                }
                
                // Diğer kullanıcılar için normal API çağrısı
                val response = apiService.login(LoginRequest(username, password))
                if (response.success) {
                    Result.success(response)
                } else {
                    Result.failure(Exception(response.message))
                }
            } catch (e: HttpException) {
                when (e.code()) {
                    401 -> Result.failure(Exception("Kullanıcı adı veya şifre hatalı"))
                    403 -> Result.failure(Exception("Erişim reddedildi"))
                    404 -> Result.failure(Exception("Kullanıcı bulunamadı"))
                    500 -> Result.failure(Exception("Sunucu hatası"))
                    else -> Result.failure(Exception("Giriş yapılamadı: ${e.message}"))
                }
            } catch (e: IOException) {
                // Admin değilse internet hatası göster
                if (username != "admin") {
                    Result.failure(Exception("İnternet bağlantısı hatası"))
                } else {
                    Result.failure(Exception("Kullanıcı adı veya şifre hatalı"))
                }
            } catch (e: Exception) {
                Result.failure(Exception("Beklenmeyen hata: ${e.message}"))
            }
        }
    }
}
