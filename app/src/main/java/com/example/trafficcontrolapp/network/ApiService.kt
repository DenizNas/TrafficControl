package com.example.trafficcontrolapp.network

import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

interface ApiService {
	@FormUrlEncoded
	@POST("token")
	suspend fun login(
		@Field("username") username: String,
		@Field("password") password: String
	): TokenResponse

	@Multipart
	@POST("utils/upload-weapon-info/")
	suspend fun uploadPersonnel(
		@Part file: MultipartBody.Part
	): SimpleMessageResponse

	@Multipart
	@POST("utils/upload-duty-roster/")
	suspend fun uploadDutyRoster(
		@Part("gorev_gunu") gorevGunu: RequestBody,
		@Part file: MultipartBody.Part
	): SimpleMessageResponse

	@Multipart
	@POST("utils/upload-user-accounts/")
	suspend fun uploadUserAccounts(
		@Part file: MultipartBody.Part
	): SimpleMessageResponse

	@GET("utils/download-user-passwords/")
	suspend fun downloadUserPasswords(): ResponseBody

	@GET("users/me")
	suspend fun getMe(): UserDto

	@GET("users/")
	suspend fun getUsers(): List<UserDto>

	@GET("inspections/")
	suspend fun getInspections(): List<InspectionDto>
}

data class TokenResponse(
	val access_token: String,
	val token_type: String,
	val must_change_password: Boolean
)

data class SimpleMessageResponse(
	val message: String
)

// Minimal DTOs for viewing lists

data class UserDto(
	val id: Int,
	val sicil: String,
	val isim: String,
	val role: String,
	val kimlik_seri_no: String? = null,
	val tabanca_marka: String? = null,
	val tabanca_seri_no: String? = null
)

data class InspectionDto(
	val id: Int,
	val gorev_yeri: String? = null,
	val telsiz_kodu: String? = null,
	val arac_plakasi: String? = null
)
