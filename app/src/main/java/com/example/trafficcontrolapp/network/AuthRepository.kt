package com.example.trafficcontrolapp.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.io.IOException

class AuthRepository {
	private val apiService = ApiClient.apiService
	
	suspend fun login(username: String, password: String): Result<TokenResponse> {
		return withContext(Dispatchers.IO) {
			try {
				// Local admin fallback (offline)
				if (username == "admin" && password == "admin123") {
					delay(1000)
					val token = TokenResponse(
						access_token = "admin_token_123",
						token_type = "bearer",
						must_change_password = false
					)
					return@withContext Result.success(token)
				}
				// OAuth2 form login against FastAPI
				val response = apiService.login(username, password)
				Result.success(response)
			} catch (e: HttpException) {
				when (e.code()) {
					401 -> Result.failure(Exception("Kullanıcı adı veya şifre hatalı"))
					403 -> Result.failure(Exception("Erişim reddedildi"))
					404 -> Result.failure(Exception("Kaynak bulunamadı"))
					500 -> Result.failure(Exception("Sunucu hatası"))
					else -> Result.failure(Exception("Giriş yapılamadı: ${e.message}"))
				}
			} catch (e: IOException) {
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
