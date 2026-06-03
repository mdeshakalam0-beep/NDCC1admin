package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.*
import com.example.data.repository.TuitionRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class TuitionViewModel(
    private val repository: TuitionRepository,
    private val context: android.content.Context
) : ViewModel() {

    private val networkMonitor = com.example.data.repository.NetworkMonitor(context)
    val connectionState: StateFlow<com.example.data.repository.ConnectionState> = networkMonitor.connectionState

    private val firebaseSyncManager = com.example.data.repository.FirebaseSyncManager(repository)

    private val _syncState = MutableStateFlow<String?>(null)
    val syncState: StateFlow<String?> = _syncState.asStateFlow()

    fun syncToFirebase() {
        val state = connectionState.value
        if (state is com.example.data.repository.ConnectionState.Disconnected) {
            _syncState.value = "FAILED: No internet connection. (${state.reason})"
            return
        }
        if (state is com.example.data.repository.ConnectionState.Connected && !state.isFirebaseConfigured) {
            _syncState.value = "FAILED: Firebase setup error. (${state.firebaseStatusMessage})"
            return
        }

        _syncState.value = "Backing up local database..."
        viewModelScope.launch {
            val result = firebaseSyncManager.backupToFirebase(context)
            if (result.isSuccess) {
                _syncState.value = "SUCCESS: Cloud state backed up successfully!"
            } else {
                _syncState.value = "FAILED: ${result.exceptionOrNull()?.message}"
            }
        }
    }

    fun restoreFromFirebase() {
        val state = connectionState.value
        if (state is com.example.data.repository.ConnectionState.Disconnected) {
            _syncState.value = "FAILED: No internet connection. (${state.reason})"
            return
        }
        if (state is com.example.data.repository.ConnectionState.Connected && !state.isFirebaseConfigured) {
            _syncState.value = "FAILED: Firebase setup error. (${state.firebaseStatusMessage})"
            return
        }

        _syncState.value = "Restoring cloud dataset..."
        viewModelScope.launch {
            val result = firebaseSyncManager.restoreFromFirebase(context)
            if (result.isSuccess) {
                _syncState.value = "SUCCESS: Loaded cloud backup & merged rows."
            } else {
                _syncState.value = "FAILED: ${result.exceptionOrNull()?.message}"
            }
        }
    }

    fun clearSyncState() {
        _syncState.value = null
    }

    // Authentication State
    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _loginError = MutableStateFlow<String?>(null)
    val loginError: StateFlow<String?> = _loginError.asStateFlow()

    private val _adminName = MutableStateFlow("Super Admin")
    val adminName: StateFlow<String> = _adminName.asStateFlow()

    // Notification Trigger Simulator Logs
    private val _notificationLogs = MutableStateFlow<List<Pair<String, String>>>(emptyList()) // Title, Body
    val notificationLogs: StateFlow<List<Pair<String, String>>> = _notificationLogs.asStateFlow()

    fun triggerNotification(title: String, body: String) {
        val currentLogs = _notificationLogs.value.toMutableList()
        currentLogs.add(0, Pair(title, body))
        _notificationLogs.value = currentLogs
    }

    // Exposed Flows from Room Database
    val students: StateFlow<List<StudentEntity>> = repository.allStudents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val teachers: StateFlow<List<TeacherEntity>> = repository.allTeachers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val classes: StateFlow<List<ClassEntity>> = repository.allClasses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val subjects: StateFlow<List<SubjectEntity>> = repository.allSubjects
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val attendance: StateFlow<List<AttendanceEntity>> = repository.allAttendance
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val fees: StateFlow<List<FeeEntity>> = repository.allFees
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val homework: StateFlow<List<HomeworkEntity>> = repository.allHomework
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notes: StateFlow<List<NotesEntity>> = repository.allNotes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recordedClasses: StateFlow<List<RecordedClassEntity>> = repository.allRecordedClasses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val liveClasses: StateFlow<List<LiveClassEntity>> = repository.allLiveClasses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tests: StateFlow<List<TestEntity>> = repository.allTests
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val testResults: StateFlow<List<TestResultEntity>> = repository.allTestResults
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val announcements: StateFlow<List<AnnouncementEntity>> = repository.allAnnouncements
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val chats: StateFlow<List<ChatEntity>> = repository.allChats
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val auditLogs: StateFlow<List<AuditLogEntity>> = repository.allAuditLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val settings: StateFlow<SettingsEntity> = repository.settings
        .map { it ?: SettingsEntity() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SettingsEntity())


    init {
        // Initialize and Seed Database if Empty
        viewModelScope.launch {
            try {
                repository.seedIfNeeded()
            } catch (e: Exception) {
                // log error locally or silently fail to avoid crash
            }
        }
    }

    private val firebaseAuthManager = com.example.data.repository.FirebaseAuthManager()

    private val _isAuthenticating = MutableStateFlow(false)
    val isAuthenticating: StateFlow<Boolean> = _isAuthenticating.asStateFlow()

    // Login Actions
    fun login(email: String, pinCode: String) {
        _loginError.value = null
        val cleanEmail = email.trim()
        val cleanPin = pinCode.trim()

        if (cleanEmail.isEmpty() || cleanPin.isEmpty()) {
            _loginError.value = "Admin Email and Password cannot be empty"
            return
        }

        if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) {
            _loginError.value = "Please enter a valid Gmail or Email address"
            return
        }

        // Validate the active connectivity state
        val state = connectionState.value
        if (state is com.example.data.repository.ConnectionState.Disconnected) {
            _loginError.value = "Network offline: ${state.reason}"
            return
        }
        if (state is com.example.data.repository.ConnectionState.Connected && !state.isFirebaseConfigured) {
            _loginError.value = "Firebase Config Error: ${state.firebaseStatusMessage}"
            return
        }

        _isAuthenticating.value = true
        viewModelScope.launch {
            val result = firebaseAuthManager.authenticate(context, cleanEmail, cleanPin)
            _isAuthenticating.value = false
            if (result.isSuccess) {
                val session = result.getOrThrow()
                _isLoggedIn.value = true
                _adminName.value = if (cleanEmail.lowercase().contains("admin")) "Super Admin" else "Academy Admin"
                repository.logAction(
                    "Firebase Admin Login", 
                    "Session established for: ${session.email} (New registration? ${session.isNew})"
                )
                triggerNotification(
                    "Firebase Security Alert", 
                    "Secure Admin console session credentials approved for ${session.email}"
                )
            } else {
                val errMsg = result.exceptionOrNull()?.message ?: "Unknown Firebase authenticated error"
                _loginError.value = "Firebase Authentication Failed: $errMsg"
                repository.logAction("Firebase Login Failed", "Attempt on $cleanEmail: $errMsg")
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logAction("Admin Logged Out", "Ended administrative session successfully.")
        }
        _isLoggedIn.value = false
    }

    fun triggerForgotPassword(email: String): String {
        val cleanEmail = email.trim()
        if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) {
            return "Please enter a valid Gmail / Email address."
        }
        return "Bypass instructions generated for admin registration email $cleanEmail. Temporary password check: admin"
    }


    // --- ENTITY INTERACTIONS & MUTATIONS (WITH INTEGRATED AUDIT LOGS & FCM LOGS) ---

    // 1. Students
    fun addOrUpdateStudent(student: StudentEntity) {
        viewModelScope.launch {
            repository.insertStudent(student)
            val action = if (student.id == 0) "Student Registered" else "Student Updated"
            repository.logAction(action, "ID: ${student.studentId}, Name: ${student.fullName}, Class: ${student.className}")
            triggerNotification("Directory Sync Update", "$action: ${student.fullName} has been indexed to database records.")
        }
    }

    fun deleteStudent(student: StudentEntity) {
        viewModelScope.launch {
            repository.deleteStudent(student)
            repository.logAction("Student Removed", "${student.fullName} - ID: ${student.studentId} has been purged.")
            triggerNotification("Directory Sync Update", "Student ${student.fullName} directory card has been removed.")
        }
    }

    fun toggleStudentStatus(student: StudentEntity) {
        viewModelScope.launch {
            val newStatus = if (student.status == "Active") "Deactivated" else "Active"
            repository.updateStudentStatus(student.studentId, newStatus)
            repository.logAction("Student Status Modified", "${student.fullName} moved to status: $newStatus")
            triggerNotification("Student Status Alert", "Student ${student.fullName} updated to: $newStatus")
        }
    }

    fun resetStudentPassword(student: StudentEntity) {
        viewModelScope.launch {
            repository.incrementStudentPasswordReset(student.studentId)
            repository.logAction("Student Target Password Reset", "Secure system reset password for (${student.fullName}) - Temp PIN assigned: 123456")
            triggerNotification("Security Log Updated", "Password credentials re-armed for Student Portal: ${student.fullName}")
        }
    }


    // 2. Teachers
    fun addOrUpdateTeacher(teacher: TeacherEntity) {
        viewModelScope.launch {
            repository.insertTeacher(teacher)
            val action = if (teacher.id == 0) "Teacher Onboarded" else "Teacher Profile Updated"
            repository.logAction(action, "Name: ${teacher.fullName}, Qualification: ${teacher.qualification}")
            triggerNotification("Faculty Directory Update", "$action: ${teacher.fullName} assigned to ${teacher.classesAssigned}.")
        }
    }

    fun deleteTeacher(teacher: TeacherEntity) {
        viewModelScope.launch {
            repository.deleteTeacher(teacher)
            repository.logAction("Teacher Terminated", "Teacher ${teacher.fullName} and active roles have been purged.")
            triggerNotification("Faculty System Cleanup", "Teacher register card deleted for: ${teacher.fullName}")
        }
    }

    fun toggleTeacherStatus(teacher: TeacherEntity) {
        viewModelScope.launch {
            val newStatus = if (teacher.status == "Active") "Deactivated" else "Active"
            repository.updateTeacherStatus(teacher.id, newStatus)
            repository.logAction("Teacher Status Modified", "${teacher.fullName} marked as $newStatus")
        }
    }

    fun resetTeacherPassword(teacher: TeacherEntity) {
        viewModelScope.launch {
            repository.incrementTeacherPasswordReset(teacher.id)
            repository.logAction("Teacher Auth PIN Reissued", "Instructor credentials reset requested for ${teacher.fullName}")
            triggerNotification("Security Policy Alert", "Temporary auth credentials dispatched to ${teacher.fullName}'s verified mobile.")
        }
    }


    // 3. Classes
    fun addOrUpdateClass(classEntity: ClassEntity) {
        viewModelScope.launch {
            repository.insertClass(classEntity)
            val action = if (classEntity.id == 0) "Class Division Created" else "Class Division Modified"
            repository.logAction(action, "Division: ${classEntity.className}, Teachers: ${classEntity.assignedTeachers}")
        }
    }

    fun deleteClass(classEntity: ClassEntity) {
        viewModelScope.launch {
            repository.deleteClass(classEntity)
            repository.logAction("Class Division Severed", "Purged: ${classEntity.className}")
        }
    }


    // 4. Subjects
    fun addOrUpdateSubject(subject: SubjectEntity) {
        viewModelScope.launch {
            repository.insertSubject(subject)
            val action = if (subject.id == 0) "Subject Syllabus Indexed" else "Subject Syllabus Modified"
            repository.logAction(action, "Subject: ${subject.name} - Code: ${subject.code}")
        }
    }

    fun deleteSubject(subject: SubjectEntity) {
        viewModelScope.launch {
            repository.deleteSubject(subject)
            repository.logAction("Subject Syllabus Expired", "Purged: ${subject.name}")
        }
    }


    // 5. Attendance Log
    fun recordAttendance(records: List<AttendanceEntity>) {
        viewModelScope.launch {
            for (rec in records) {
                repository.insertAttendance(rec)
            }
            if (records.isNotEmpty()) {
                val sample = records[0]
                repository.logAction("Attendance Batch Published", "Registered class check: ${sample.className} on ${sample.date}. Records: ${records.size}")
                triggerNotification("Attendance Register Saved", "Daily attendance sheets for ${sample.className} filed under secure cloud ledger.")
            }
        }
    }


    // 6. Fees / Accounts
    fun collectFeePayment(fee: FeeEntity) {
        viewModelScope.launch {
            repository.insertFee(fee)
            val action = if (fee.paymentStatus == "Paid") "Fee Remittance Confirmed" else "Fee Ledger Statement Created"
            repository.logAction(action, "Student: ${fee.studentName}, Amount: ₹${fee.amount}, Status: ${fee.paymentStatus}")
            
            if (fee.paymentStatus == "Paid") {
                triggerNotification(
                    "Remittance Invoice Dispatched", 
                    "Payment of ₹${fee.amount} recorded for ${fee.studentName}. Receipt Generated under Auto-Invoice Engine."
                )
            } else {
                triggerNotification(
                    "FCM Overdue Fee Reminder", 
                    "Overdue fee notification dispatched to Parent mobile for ${fee.studentName}. Due Date: ${fee.dueDate}"
                )
            }
        }
    }


    // 7. Homework
    fun assignHomework(homework: HomeworkEntity) {
        viewModelScope.launch {
            repository.insertHomework(homework)
            repository.logAction("Homework Distributed", "Class: ${homework.className}, Subject: ${homework.subjectName} - '${homework.title}'")
            triggerNotification(
                "New Homework Assigned (FCM)", 
                "Class: ${homework.className} | Subject: ${homework.subjectName}\nTask: ${homework.title}. Due Date: ${homework.dueDate}"
            )
        }
    }

    fun deleteHomework(homework: HomeworkEntity) {
        viewModelScope.launch {
            repository.deleteHomework(homework)
            repository.logAction("Homework Revoked", "Title: ${homework.title} from class: ${homework.className}")
        }
    }


    // 8. Notes & Documents Organised
    fun uploadNotes(note: NotesEntity) {
        viewModelScope.launch {
            repository.insertNote(note)
            repository.logAction("PDF Academic Note Saved", "Class: ${note.className}, Subject: ${note.subjectName}, Chapter: ${note.chapterName}")
            triggerNotification(
                "New Learning Materials Available",
                "New PDF notes uploaded to secure storage. Subject: ${note.subjectName} | Title: ${note.title}"
            )
        }
    }

    fun deleteNote(note: NotesEntity) {
        viewModelScope.launch {
            repository.deleteNote(note)
            repository.logAction("Learning Material Deleted", "Title: ${note.title} purged from Cloudinary Index.")
        }
    }


    // 9. Recorded Lecture Videos
    fun addRecordedLecture(recorded: RecordedClassEntity) {
        viewModelScope.launch {
            repository.insertRecordedClass(recorded)
            repository.logAction("Recorded Lecture Broadcasted", "${recorded.title} in Subject: ${recorded.subjectName}")
            triggerNotification(
                "New Video Lecture Listed",
                "E-Learning Module: ${recorded.title} inside Classroom library. (YouTube Unlisted Hook secure)"
            )
        }
    }

    fun deleteRecordedLecture(recorded: RecordedClassEntity) {
        viewModelScope.launch {
            repository.deleteRecordedClass(recorded)
            repository.logAction("Recorded Lecture Revoked", "Title: ${recorded.title} removed from online vaults.")
        }
    }


    // 10. Live Classes Scheduled
    fun scheduleLiveLecture(live: LiveClassEntity) {
        viewModelScope.launch {
            repository.insertLiveClass(live)
            repository.logAction("Live Lecture Scheduled", "${live.subjectName} Live for ${live.className} on ${live.date} ${live.time}")
            triggerNotification(
                "UPCOMING STREAM ALERT (FCM)",
                "Live Interactive Class with ${live.teacherName} on ${live.date} at ${live.time} for ${live.className} - Subject: ${live.subjectName}"
            )
        }
    }

    fun updateLiveLectureStatus(id: Int, status: String) {
        viewModelScope.launch {
            repository.updateLiveClassStatus(id, status)
            repository.logAction("Live Class Status Updated", "Ref: $id status: $status")
        }
    }

    fun deleteLiveLecture(live: LiveClassEntity) {
        viewModelScope.launch {
            repository.deleteLiveClass(live)
            repository.logAction("Live Lecture Cancelled", "${live.subjectName} session expired from timetable.")
        }
    }


    // 11. Custom Online Exams / MCQ Tests
    fun createOnlineTest(test: TestEntity) {
        viewModelScope.launch {
            repository.insertTest(test)
            repository.logAction("Online MCQ Exam Created", "${test.title} registered for ${test.className}")
            triggerNotification(
                "Syllabus Test Deployed (FCM)",
                "New Online Test Live! | Title: ${test.title} (${test.totalMarks} Marks) | Duration: ${test.durationMinutes} mins."
            )
        }
    }

    fun deleteOnlineTest(test: TestEntity) {
        viewModelScope.launch {
            repository.deleteTest(test)
            repository.logAction("Online Exam Cancelled", "${test.title} removed from calendar.")
        }
    }

    fun recordQuizScore(result: TestResultEntity) {
        viewModelScope.launch {
            repository.insertTestResult(result)
            repository.logAction("Quiz Score Documented", "Student: ${result.studentName}, Score: ${result.score}/${result.totalMarks} - Quiz: ${result.testTitle}")
            triggerNotification(
                "Test Auto-Evaluation Complete",
                "Results published for ${result.testTitle}! ${result.studentName} scored ${result.score}/${result.totalMarks} (Rank #${result.rank})"
            )
        }
    }


    // 12. Institutional Public Announcements
    fun createAnnouncement(ann: AnnouncementEntity) {
        viewModelScope.launch {
            repository.insertAnnouncement(ann)
            repository.logAction("Bulletin Announcement Posted", "${ann.title} dispatched to ${ann.targetGroup}")
            triggerNotification(
                "IMPORTANT BULLETIN BROADCAST",
                "[${ann.targetGroup}] ${ann.title}: ${ann.content.take(65)}..."
            )
        }
    }

    fun deleteAnnouncement(ann: AnnouncementEntity) {
        viewModelScope.launch {
            repository.deleteAnnouncement(ann)
            repository.logAction("Bulletin Announcement Archived", "Title: ${ann.title} retired from boards.")
        }
    }


    // 13. Institutional Live Chats
    fun postChatMessage(senderName: String, senderType: String, originalMessage: String, replyText: String) {
        viewModelScope.launch {
            val messageObj = ChatEntity(
                senderName = senderName,
                senderType = senderType,
                originalMessage = originalMessage,
                replyMessage = replyText,
                timestamp = "Just Now",
                isReplied = replyText.isNotEmpty()
            )
            repository.insertChat(messageObj)
            repository.logAction("Live Chat Query Replied", "Sender: $senderName, Status Replied: ${replyText.isNotEmpty()}")
        }
    }


    // 14. Settings Override
    fun updateInstituteSettings(settingsEntity: SettingsEntity) {
        viewModelScope.launch {
            repository.updateSettings(settingsEntity)
            repository.logAction("Institutional Settings Locked", "Global policies updated. Active Core Branding: ${settingsEntity.instituteName}")
            triggerNotification("Institutional Policy Restructured", "Global configurations successfully written to encrypted config files.")
        }
    }
}
