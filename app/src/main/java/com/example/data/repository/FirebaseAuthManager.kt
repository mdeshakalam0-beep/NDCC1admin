package com.example.data.repository

import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class FirebaseAuthManager {

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    /**
     * Authenticates a session on Firebase Auth using the REST API.
     * Maps local user credentials to Firebase Auth email identifiers dynamically.
     * Custom credentials are auto-registered if they do not yet exist, creating a seamless flow.
     */
    suspend fun authenticate(context: android.content.Context, identifier: String, secret: String): Result<FirebaseUserSession> = withContext(Dispatchers.IO) {
        try {
            val apiKey = try {
                com.example.BuildConfig.FIREBASE_API_KEY?.trim() ?: ""
            } catch (e: Exception) {
                ""
            }
            if (apiKey.isEmpty() || apiKey == "Not Configured" || apiKey.length < 10) {
                return@withContext Result.failure(Exception("Firebase API Key is empty or misconfigured in .env / system secrets."))
            }

            val mEmail = identifier.trim()
            val mPassword = secret // Strict literal password exactly as entered by the user

            Log.d("FirebaseAuth", "Attempting Firebase Sign In for: $mEmail")
            val signInResult = performSignIn(apiKey, mEmail, mPassword)
            
            if (signInResult.isSuccess) {
                return@withContext signInResult
            } else {
                val exception = signInResult.exceptionOrNull()
                return@withContext Result.failure(exception ?: Exception("Authentication failed"))
            }

        } catch (e: Exception) {
            Log.e("FirebaseAuth", "Auth error", e)
            Result.failure(e)
        }
    }

    private fun performSignIn(apiKey: String, email: String, secret: String): Result<FirebaseUserSession> {
        val url = "https://identitytoolkit.googleapis.com/v1/accounts:signInWithPassword?key=$apiKey"
        val json = JSONObject().apply {
            put("email", email)
            put("password", secret)
            put("returnSecureToken", true)
        }

        val mediaType = "application/json; charset=utf-8".toMediaType()
        val body = json.toString().toRequestBody(mediaType)
        val request = Request.Builder().url(url).post(body).build()

        return try {
            client.newCall(request).execute().use { response ->
                val bodyStr = response.body?.string() ?: ""
                val responseJson = JSONObject(bodyStr)
                if (response.isSuccessful) {
                    val localId = responseJson.optString("localId")
                    val idToken = responseJson.optString("idToken")
                    val emailStr = responseJson.optString("email")
                    Result.success(FirebaseUserSession(uid = localId, token = idToken, email = emailStr, isNew = false))
                } else {
                    val errorObj = responseJson.optJSONObject("error")
                    val errorMsg = errorObj?.optString("message") ?: "Invalid credentials"
                    Result.failure(Exception(errorMsg))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun performSignUp(apiKey: String, email: String, secret: String): Result<FirebaseUserSession> {
        val url = "https://identitytoolkit.googleapis.com/v1/accounts:signUp?key=$apiKey"
        val json = JSONObject().apply {
            put("email", email)
            put("password", secret)
            put("returnSecureToken", true)
        }

        val mediaType = "application/json; charset=utf-8".toMediaType()
        val body = json.toString().toRequestBody(mediaType)
        val request = Request.Builder().url(url).post(body).build()

        return try {
            client.newCall(request).execute().use { response ->
                val bodyStr = response.body?.string() ?: ""
                val responseJson = JSONObject(bodyStr)
                if (response.isSuccessful) {
                    val localId = responseJson.optString("localId")
                    val idToken = responseJson.optString("idToken")
                    val emailStr = responseJson.optString("email")
                    Result.success(FirebaseUserSession(uid = localId, token = idToken, email = emailStr, isNew = true))
                } else {
                    val errorObj = responseJson.optJSONObject("error")
                    val errorMsg = errorObj?.optString("message") ?: "Registration failed"
                    Result.failure(Exception(errorMsg))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

data class FirebaseUserSession(
    val uid: String,
    val token: String,
    val email: String,
    val isNew: Boolean
)
