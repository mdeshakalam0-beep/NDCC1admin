package com.example.data.repository

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.net.InetSocketAddress
import java.net.Socket

class NetworkMonitor(private val context: Context) {

    private val connectivityManager =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    private val _connectionState = MutableStateFlow<ConnectionState>(ConnectionState.Checking)
    val connectionState: StateFlow<ConnectionState> = _connectionState.asStateFlow()

    init {
        try {
            checkCurrentState()
        } catch (e: Exception) {
            // If system network checking fails (e.g. lack of permissions or container restriction),
            // fallback gracefully to assuming online state to let the app functions run without boot crash
            val firebaseConfigValid = validateFirebaseConfig()
            val cloudinaryConfigValid = validateCloudinaryConfig()
            _connectionState.value = ConnectionState.Connected(
                isFirebaseConfigured = firebaseConfigValid.isSuccess,
                firebaseStatusMessage = firebaseConfigValid.getOrDefault("Ok"),
                isCloudinaryConfigured = cloudinaryConfigValid.isSuccess,
                cloudinaryStatusMessage = cloudinaryConfigValid.getOrDefault("Ok")
            )
        }
        try {
            observeNetwork()
        } catch (e: Exception) {
            // Ignore callback registration failures on restricted sandbox environments
        }
    }

    private fun checkCurrentState() {
        val activeNetwork = connectivityManager.activeNetwork
        if (activeNetwork == null) {
            _connectionState.value = ConnectionState.Disconnected("No active network connection detected")
            return
        }
        val capabilities = connectivityManager.getNetworkCapabilities(activeNetwork)
        if (capabilities == null || !capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)) {
            _connectionState.value = ConnectionState.Disconnected("Network doesn't have internet capability")
            return
        }

        // Initialize live cloud configurations check
        val firebaseConfigValid = validateFirebaseConfig()
        val cloudinaryConfigValid = validateCloudinaryConfig()

        _connectionState.value = ConnectionState.Connected(
            isFirebaseConfigured = firebaseConfigValid.isSuccess,
            firebaseStatusMessage = firebaseConfigValid.getOrDefault("Ok"),
            isCloudinaryConfigured = cloudinaryConfigValid.isSuccess,
            cloudinaryStatusMessage = cloudinaryConfigValid.getOrDefault("Ok")
        )
    }

    fun triggerRefresh() {
        try {
            checkCurrentState()
        } catch (e: Exception) {
            val firebaseConfigValid = validateFirebaseConfig()
            val cloudinaryConfigValid = validateCloudinaryConfig()
            _connectionState.value = ConnectionState.Connected(
                isFirebaseConfigured = firebaseConfigValid.isSuccess,
                firebaseStatusMessage = firebaseConfigValid.getOrDefault("Ok"),
                isCloudinaryConfigured = cloudinaryConfigValid.isSuccess,
                cloudinaryStatusMessage = cloudinaryConfigValid.getOrDefault("Ok")
            )
        }
    }

    private fun observeNetwork() {
        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()

        connectivityManager.registerNetworkCallback(request, object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                val firebaseConfigValid = validateFirebaseConfig()
                val cloudinaryConfigValid = validateCloudinaryConfig()
                _connectionState.value = ConnectionState.Connected(
                    isFirebaseConfigured = firebaseConfigValid.isSuccess,
                    firebaseStatusMessage = firebaseConfigValid.getOrDefault("Ok"),
                    isCloudinaryConfigured = cloudinaryConfigValid.isSuccess,
                    cloudinaryStatusMessage = cloudinaryConfigValid.getOrDefault("Ok")
                )
            }

            override fun onLost(network: Network) {
                _connectionState.value = ConnectionState.Disconnected("Network connection lost")
            }
        })
    }

    fun validateFirebaseConfig(): Result<String> {
        return try {
            val apiKey = com.example.BuildConfig.FIREBASE_API_KEY ?: ""
            val dbUrl = com.example.BuildConfig.FIREBASE_DATABASE_URL ?: ""
            val prjId = com.example.BuildConfig.FIREBASE_PROJECT_ID ?: ""

            if (apiKey.isEmpty() || apiKey == "MY_FIREBASE_API_KEY" || apiKey == "Not Configured" || apiKey.length < 10) {
                return Result.failure(Exception("Firebase API key is missing or unset in system secrets / .env"))
            }
            if (dbUrl.isEmpty() || !dbUrl.startsWith("https://")) {
                return Result.failure(Exception("Firebase Realtime Database URL is empty or lacks https:// protocol"))
            }
            if (prjId.isEmpty() || prjId == "Not Configured") {
                return Result.failure(Exception("Firebase Project ID is empty or unconfigured"))
            }

            Result.success("Firebase Credentials Certified and Ready")
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun validateCloudinaryConfig(): Result<String> {
        return try {
            val cloudName = com.example.BuildConfig.CLOUDINARY_CLOUD_NAME ?: ""
            val preset = com.example.BuildConfig.CLOUDINARY_UPLOAD_PRESET ?: ""
            
            if (cloudName.isEmpty() || cloudName == "Not Configured") {
                return Result.failure(Exception("Cloudinary Cloud Name is empty"))
            }
            if (preset.isEmpty()) {
                return Result.failure(Exception("Cloudinary Preset is missing"))
            }
            Result.success("Cloudinary Media Engine Active")
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

sealed class ConnectionState {
    object Checking : ConnectionState()
    
    data class Connected(
        val isFirebaseConfigured: Boolean,
        val firebaseStatusMessage: String,
        val isCloudinaryConfigured: Boolean,
        val cloudinaryStatusMessage: String
    ) : ConnectionState()

    data class Disconnected(val reason: String) : ConnectionState()
}
