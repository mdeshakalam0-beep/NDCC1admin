package com.example.data.repository

import android.util.Log
import com.example.BuildConfig
import com.example.data.database.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class FirebaseSyncManager(private val repository: TuitionRepository) {

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    suspend fun backupToFirebase(context: android.content.Context): Result<String> = withContext(Dispatchers.IO) {
        try {
            val databaseUrl = try {
                val rawUrl = com.example.BuildConfig.FIREBASE_DATABASE_URL ?: ""
                val trimmed = rawUrl.trim()
                if (trimmed.endsWith("/")) trimmed.dropLast(1) else trimmed
            } catch (e: Exception) {
                ""
            }
            if (databaseUrl.isEmpty()) {
                return@withContext Result.failure(Exception("Firebase Database URL is not configured. Please check your system secrets / .env configuration."))
            }

            val students = repository.allStudents.first()
            val teachers = repository.allTeachers.first()
            val classes = repository.allClasses.first()
            val fees = repository.allFees.first()
            val announcements = repository.allAnnouncements.first()
            val liveClasses = repository.allLiveClasses.first()

            val rootJson = JSONObject().apply {
                put("syncTimestamp", System.currentTimeMillis())
                put("instituteName", "Apex Academy of Excellence")
                
                // 1. Students
                val studentsArray = JSONArray()
                students.forEach { s ->
                    studentsArray.put(JSONObject().apply {
                        put("studentId", s.studentId)
                        put("fullName", s.fullName)
                        put("mobileNumber", s.mobileNumber)
                        put("parentName", s.parentName)
                        put("parentMobileNumber", s.parentMobileNumber)
                        put("address", s.address)
                        put("className", s.className)
                        put("section", s.section)
                        put("admissionDate", s.admissionDate)
                        put("status", s.status)
                        put("attendanceRate", s.attendanceRate.toDouble())
                        put("pendingFees", s.pendingFees)
                    })
                }
                put("students", studentsArray)

                // 2. Teachers
                val teachersArray = JSONArray()
                teachers.forEach { t ->
                    teachersArray.put(JSONObject().apply {
                        put("fullName", t.fullName)
                        put("mobileNumber", t.mobileNumber)
                        put("subjects", t.subjects)
                        put("classesAssigned", t.classesAssigned)
                        put("qualification", t.qualification)
                        put("joiningDate", t.joiningDate)
                        put("status", t.status)
                    })
                }
                put("teachers", teachersArray)

                // 3. Classes
                val classesArray = JSONArray()
                classes.forEach { c ->
                    classesArray.put(JSONObject().apply {
                        put("className", c.className)
                        put("assignedSubjects", c.assignedSubjects)
                        put("assignedTeachers", c.assignedTeachers)
                    })
                }
                put("classes", classesArray)

                // 4. Fees
                val feesArray = JSONArray()
                fees.forEach { f ->
                    feesArray.put(JSONObject().apply {
                        put("studentId", f.studentId)
                        put("studentName", f.studentName)
                        put("amount", f.amount)
                        put("dueDate", f.dueDate)
                        put("paymentStatus", f.paymentStatus)
                        put("paymentMethod", f.paymentMethod)
                        put("transactionId", f.transactionId)
                        put("receiptDate", f.receiptDate)
                    })
                }
                put("fees", feesArray)

                // 5. Announcements
                val annArray = JSONArray()
                announcements.forEach { a ->
                    annArray.put(JSONObject().apply {
                        put("title", a.title)
                        put("content", a.content)
                        put("targetGroup", a.targetGroup)
                        put("specificClass", a.specificClass)
                        put("date", a.date)
                    })
                }
                put("announcements", annArray)

                // 6. Live Classes
                val liveArray = JSONArray()
                liveClasses.forEach { lc ->
                    liveArray.put(JSONObject().apply {
                        put("className", lc.className)
                        put("subjectName", lc.subjectName)
                        put("teacherName", lc.teacherName)
                        put("date", lc.date)
                        put("time", lc.time)
                        put("url", lc.url)
                        put("status", lc.status)
                    })
                }
                put("liveClasses", liveArray)
            }

            val requestBody = rootJson.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
            val request = Request.Builder()
                .url("$databaseUrl/tuition_sync_data.json")
                .put(requestBody)
                .build()

            client.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    repository.logAction("Firebase Backup Success", "Uploaded all records to Firebase Realtime Database.")
                    Result.success("Backup uploaded successfully")
                } else {
                    val errMsg = "HTTP ${response.code}: ${response.message}"
                    repository.logAction("Firebase Backup Failed", errMsg)
                    Result.failure(Exception(errMsg))
                }
            }
        } catch (e: Exception) {
            Log.e("FirebaseSync", "Backup failed", e)
            Result.failure(e)
        }
    }

    suspend fun restoreFromFirebase(context: android.content.Context): Result<String> = withContext(Dispatchers.IO) {
        try {
            val databaseUrl = try {
                val rawUrl = com.example.BuildConfig.FIREBASE_DATABASE_URL ?: ""
                val trimmed = rawUrl.trim()
                if (trimmed.endsWith("/")) trimmed.dropLast(1) else trimmed
            } catch (e: Exception) {
                ""
            }
            if (databaseUrl.isEmpty()) {
                return@withContext Result.failure(Exception("Firebase Database URL is not configured. Please check your system secrets / .env configuration."))
            }

            val request = Request.Builder()
                .url("$databaseUrl/tuition_sync_data.json")
                .get()
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext Result.failure(Exception("HTTP ${response.code}: ${response.message}"))
                }
                val bodyString = response.body?.string() ?: return@withContext Result.failure(Exception("Empty response body"))
                if (bodyString == "null") {
                    return@withContext Result.failure(Exception("No backup found on Firebase Realtime Database"))
                }

                val rootJson = JSONObject(bodyString)

                // 1. Process Students
                if (rootJson.has("students")) {
                    val jsonArray = rootJson.getJSONArray("students")
                    for (i in 0 until jsonArray.length()) {
                        val obj = jsonArray.getJSONObject(i)
                        repository.insertStudent(
                            StudentEntity(
                                studentId = obj.optString("studentId"),
                                fullName = obj.optString("fullName"),
                                mobileNumber = obj.optString("mobileNumber"),
                                parentName = obj.optString("parentName"),
                                parentMobileNumber = obj.optString("parentMobileNumber"),
                                address = obj.optString("address"),
                                className = obj.optString("className"),
                                section = obj.optString("section"),
                                admissionDate = obj.optString("admissionDate"),
                                status = obj.optString("status", "Active"),
                                attendanceRate = obj.optDouble("attendanceRate", 0.92).toFloat(),
                                pendingFees = obj.optInt("pendingFees", 0)
                            )
                        )
                    }
                }

                // 2. Process Teachers
                if (rootJson.has("teachers")) {
                    val jsonArray = rootJson.getJSONArray("teachers")
                    for (i in 0 until jsonArray.length()) {
                        val obj = jsonArray.getJSONObject(i)
                        repository.insertTeacher(
                            TeacherEntity(
                                fullName = obj.optString("fullName"),
                                mobileNumber = obj.optString("mobileNumber"),
                                subjects = obj.optString("subjects"),
                                classesAssigned = obj.optString("classesAssigned"),
                                qualification = obj.optString("qualification"),
                                joiningDate = obj.optString("joiningDate"),
                                status = obj.optString("status", "Active")
                            )
                        )
                    }
                }

                // 3. Process Classes
                if (rootJson.has("classes")) {
                    val jsonArray = rootJson.getJSONArray("classes")
                    for (i in 0 until jsonArray.length()) {
                        val obj = jsonArray.getJSONObject(i)
                        repository.insertClass(
                            ClassEntity(
                                className = obj.optString("className"),
                                assignedSubjects = obj.optString("assignedSubjects"),
                                assignedTeachers = obj.optString("assignedTeachers")
                            )
                        )
                    }
                }

                // 4. Process Fees
                if (rootJson.has("fees")) {
                    val jsonArray = rootJson.getJSONArray("fees")
                    for (i in 0 until jsonArray.length()) {
                        val obj = jsonArray.getJSONObject(i)
                        repository.insertFee(
                            FeeEntity(
                                studentId = obj.optString("studentId"),
                                studentName = obj.optString("studentName"),
                                amount = obj.optInt("amount"),
                                dueDate = obj.optString("dueDate"),
                                paymentStatus = obj.optString("paymentStatus"),
                                paymentMethod = obj.optString("paymentMethod"),
                                transactionId = obj.optString("transactionId"),
                                receiptDate = obj.optString("receiptDate")
                            )
                        )
                    }
                }

                // 5. Process Announcements
                if (rootJson.has("announcements")) {
                    val jsonArray = rootJson.getJSONArray("announcements")
                    for (i in 0 until jsonArray.length()) {
                        val obj = jsonArray.getJSONObject(i)
                        repository.insertAnnouncement(
                            AnnouncementEntity(
                                title = obj.optString("title"),
                                content = obj.optString("content"),
                                targetGroup = obj.optString("targetGroup"),
                                specificClass = obj.optString("specificClass"),
                                date = obj.optString("date")
                            )
                        )
                    }
                }

                // 6. Process Live Classes
                if (rootJson.has("liveClasses")) {
                    val jsonArray = rootJson.getJSONArray("liveClasses")
                    for (i in 0 until jsonArray.length()) {
                        val obj = jsonArray.getJSONObject(i)
                        repository.insertLiveClass(
                            LiveClassEntity(
                                className = obj.optString("className"),
                                subjectName = obj.optString("subjectName"),
                                teacherName = obj.optString("teacherName"),
                                date = obj.optString("date"),
                                time = obj.optString("time"),
                                url = obj.optString("url"),
                                status = obj.optString("status")
                            )
                        )
                    }
                }

                repository.logAction("Firebase Restore Success", "Merged cloud records from Firebase Realtime Database.")
                Result.success("Restore succeeded and database synchronized")
            }
        } catch (e: Exception) {
            Log.e("FirebaseSync", "Restore failed", e)
            Result.failure(e)
        }
    }
}
