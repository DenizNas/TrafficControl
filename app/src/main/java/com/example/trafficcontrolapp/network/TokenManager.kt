package com.example.trafficcontrolapp.network

import android.content.Context
import android.content.SharedPreferences

object TokenManager {
	private const val PREFS_NAME = "auth_prefs"
	private const val KEY_TOKEN = "access_token"

	@Volatile
	private var cachedToken: String? = null

	fun init(context: Context) {
		if (cachedToken == null) {
			cachedToken = prefs(context).getString(KEY_TOKEN, null)
		}
	}

	fun setToken(context: Context, token: String?) {
		cachedToken = token
		prefs(context).edit().putString(KEY_TOKEN, token).apply()
	}

	fun getToken(): String? = cachedToken

	private fun prefs(context: Context): SharedPreferences =
		context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
}
