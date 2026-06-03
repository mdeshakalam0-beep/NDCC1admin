package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "students")
data class StudentEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val studentId: String,
    val fullName: String,
    val mobileNumber: String,
    val parentName: String,
    val parentMobileNumber: String,
    val address: String,
    val className: String,
    val section: String,
    val admissionDate: String,
    val profilePhoto: String = "",
    val status: String = "Active", // Active, Deactivated
    val passwordResetCount: Int = 0,
    val attendanceRate: Float = 0.92f,
    val pendingFees: Int = 0
)

@Entity(tableName = "teachers")
data class TeacherEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val fullName: String,
    val mobileNumber: String,
    val subjects: String, // CSV list
    val classesAssigned: String, // CSV list
    val qualification: String,
    val joiningDate: String,
    val profilePhoto: String = "",
    val status: String = "Active", // Active, Deactivated
    val passwordResetCount: Int = 0
)

@Entity(tableName = "classes")
data class ClassEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val className: String, // Class 1, Class 2 ... Class 12
    val assignedSubjects: String, // CSV of subject IDs/names
    val assignedTeachers: String  // CSV of teacher IDs/names
)

@Entity(tableName = "subjects")
data class SubjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val code: String,
    val assignedClasses: String, // CSV list
    val assignedTeachers: String // CSV list
)

@Entity(tableName = "attendance")
data class AttendanceEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: String, // YYYY-MM-DD
    val studentId: String,
    val studentName: String,
    val className: String,
    val status: String // Present, Absent, Late
)

@Entity(tableName = "fees")
data class FeeEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val studentId: String,
    val studentName: String,
    val amount: Int,
    val dueDate: String,
    val paymentStatus: String, // Paid, Pending
    val paymentMethod: String, // UPI, Card, Cash, NetBanking, Razorpay (Arch)
    val transactionId: String = "",
    val receiptDate: String = ""
)

@Entity(tableName = "homework")
data class HomeworkEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val className: String,
    val subjectName: String,
    val teacherName: String,
    val dueDate: String,
    val createdDate: String
)

@Entity(tableName = "notes")
data class NotesEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val notesUrl: String, // Cloudinary link Simulation
    val className: String,
    val subjectName: String,
    val chapterName: String
)

@Entity(tableName = "recorded_classes")
data class RecordedClassEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val duration: String,
    val className: String,
    val subjectName: String,
    val chapterName: String,
    val url: String, // YouTube Unlisted URL
    val description: String
)

@Entity(tableName = "live_classes")
data class LiveClassEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val className: String,
    val subjectName: String,
    val teacherName: String,
    val date: String,
    val time: String,
    val url: String, // YouTube Live URL
    val status: String = "Scheduled" // Scheduled, Live, Cancelled
)

@Entity(tableName = "online_tests")
data class TestEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val className: String,
    val subjectName: String,
    val durationMinutes: Int,
    val totalMarks: Int,
    val passingMarks: Int,
    val questionsJson: String // Serialized MCQ list
)

@Entity(tableName = "test_results")
data class TestResultEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val testId: Int,
    val testTitle: String,
    val studentId: String,
    val studentName: String,
    val score: Int,
    val totalMarks: Int,
    val rank: Int,
    val date: String
)

@Entity(tableName = "announcements")
data class AnnouncementEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val content: String,
    val targetGroup: String, // All, Class Wise, Teachers
    val specificClass: String = "",
    val date: String
)

@Entity(tableName = "chats")
data class ChatEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val senderName: String,
    val senderType: String, // Student, Teacher
    val originalMessage: String,
    val replyMessage: String = "",
    val timestamp: String,
    val isReplied: Boolean = false
)

@Entity(tableName = "audit_logs")
data class AuditLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestamp: Long,
    val actionType: String, // Student Created, Student Deleted, etc.
    val details: String,
    val adminUserName: String = "Administrator"
)

@Entity(tableName = "institute_settings")
data class SettingsEntity(
    @PrimaryKey val id: Int = 1,
    val instituteName: String = "Apex Academy of Excellence",
    val contactPhone: String = "+91 98765 43210",
    val email: String = "admin@apexacademy.edu",
    val address: String = "Kormangala Extension, Tech Block B, Bengaluru",
    val secondaryColor: String = "Emerald Green",
    val isFCMEnabled: Boolean = true,
    val isAutoReceiptGen: Boolean = true
)
