package com.example.data.repository

import android.content.Context
import android.net.Uri
import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class CloudinaryUploadManager {

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    suspend fun uploadFile(
        context: Context,
        uri: Uri,
        onProgress: (String) -> Unit = {}
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            onProgress("Opening selected file...")
            val contentResolver = context.contentResolver
            
            // Determine MIME type & filename
            val mimeType = contentResolver.getType(uri) ?: "application/octet-stream"
            val extension = when {
                mimeType.contains("pdf") -> "pdf"
                mimeType.contains("png") -> "png"
                mimeType.contains("jpeg") -> "jpg"
                mimeType.contains("jpg") -> "jpg"
                mimeType.contains("gif") -> "gif"
                else -> "bin"
            }
            val fileName = "upload_${System.currentTimeMillis()}.$extension"

            // Read URI bytes
            val inputStream = contentResolver.openInputStream(uri)
                ?: return@withContext Result.failure(Exception("Could not read file data. Check storage permissions."))
            val bytes = inputStream.use { it.readBytes() }

            if (bytes.isEmpty()) {
                return@withContext Result.failure(Exception("Selected file is empty."))
            }

            onProgress("Preparing payload...")
            val cloudName = try { com.example.BuildConfig.CLOUDINARY_CLOUD_NAME?.trim() ?: "" } catch (e: Exception) { "" }
            val uploadPreset = try { com.example.BuildConfig.CLOUDINARY_UPLOAD_PRESET?.trim() ?: "" } catch (e: Exception) { "" }
            val apiKey = try { com.example.BuildConfig.CLOUDINARY_API_KEY?.trim() ?: "" } catch (e: Exception) { "" }

            if (cloudName.isEmpty() || cloudName == "Not Configured") {
                return@withContext Result.failure(Exception("Cloudinary Cloud Name is not configured or blank."))
            }

            // Endpoint using 'auto' resource type to handle images, pdf, and raw documents seamlessly
            val uploadUrl = "https://api.cloudinary.com/v1_1/$cloudName/auto/upload"

            val mediaType = mimeType.toMediaType()
            val fileRequestBody = bytes.toRequestBody(mediaType, 0, bytes.size)

            val requestBody = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("file", fileName, fileRequestBody)
                .addFormDataPart("upload_preset", uploadPreset)
                .addFormDataPart("api_key", apiKey)
                .build()

            onProgress("Uploading to Cloudinary [${(bytes.size / 1024)} KB]...")

            val request = Request.Builder()
                .url(uploadUrl)
                .post(requestBody)
                .build()

            client.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    val bodyString = response.body?.string() ?: ""
                    Log.d("CloudinaryUpload", "Success response: $bodyString")
                    val json = JSONObject(bodyString)
                    val secureUrl = json.optString("secure_url")
                    if (secureUrl.isNotEmpty()) {
                        Result.success(secureUrl)
                    } else {
                        Result.failure(Exception("Cloudinary responded successfully, but 'secure_url' was blank."))
                    }
                } else {
                    val errBody = response.body?.string() ?: ""
                    Log.e("CloudinaryUpload", "Failed upload [${response.code}]: $errBody")
                    Result.failure(Exception("Cloudinary HTTP ${response.code}: $errBody"))
                }
            }

        } catch (e: Exception) {
            Log.e("CloudinaryUpload", "Exception uploading", e)
            Result.failure(e)
        }
    }
}
