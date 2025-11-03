package com.example.trafficcontrolapp.network

import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ApiClient {
	private const val BASE_URL = "http://10.0.2.2:8000/" // FastAPI default port for emulator
	
	private val loggingInterceptor = HttpLoggingInterceptor().apply {
		level = HttpLoggingInterceptor.Level.BODY
	}
	
	private val authInterceptor = Interceptor { chain ->
		val original = chain.request()
		val token = TokenManager.getToken()
		val request = if (!token.isNullOrBlank()) {
			original.newBuilder()
				.header("Authorization", "Bearer $token")
				.build()
		} else original
		chain.proceed(request)
	}
	
	private val okHttpClient = OkHttpClient.Builder()
		.addInterceptor(authInterceptor)
		.addInterceptor(loggingInterceptor)
		.connectTimeout(30, TimeUnit.SECONDS)
		.readTimeout(30, TimeUnit.SECONDS)
		.writeTimeout(30, TimeUnit.SECONDS)
		.build()
	
	private val retrofit = Retrofit.Builder()
		.baseUrl(BASE_URL)
		.client(okHttpClient)
		.addConverterFactory(GsonConverterFactory.create())
		.build()
	
	val apiService: ApiService = retrofit.create(ApiService::class.java)
}
