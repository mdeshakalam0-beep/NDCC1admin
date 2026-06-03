package com.example.data.repository

import com.example.data.database.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class TuitionRepository(private val tuitionDao: TuitionDao) {

    // Students
    val allStudents: Flow<List<StudentEntity>> = tuitionDao.getAllStudents()
    suspend fun insertStudent(student: StudentEntity): Long = tuitionDao.insertStudent(student)
    suspend fun deleteStudent(student: StudentEntity) = tuitionDao.deleteStudent(student)
    suspend fun updateStudentStatus(studentId: String, status: String) = tuitionDao.updateStudentStatus(studentId, status)
    suspend fun incrementStudentPasswordReset(studentId: String) = tuitionDao.incrementStudentPasswordReset(studentId)

    // Teachers
    val allTeachers: Flow<List<TeacherEntity>> = tuitionDao.getAllTeachers()
    suspend fun insertTeacher(teacher: TeacherEntity): Long = tuitionDao.insertTeacher(teacher)
    suspend fun deleteTeacher(teacher: TeacherEntity) = tuitionDao.deleteTeacher(teacher)
    suspend fun updateTeacherStatus(id: Int, status: String) = tuitionDao.updateTeacherStatus(id, status)
    suspend fun incrementTeacherPasswordReset(id: Int) = tuitionDao.incrementTeacherPasswordReset(id)

    // Classes
    val allClasses: Flow<List<ClassEntity>> = tuitionDao.getAllClasses()
    suspend fun insertClass(classEntity: ClassEntity): Long = tuitionDao.insertClass(classEntity)
    suspend fun deleteClass(classEntity: ClassEntity) = tuitionDao.deleteClass(classEntity)

    // Subjects
    val allSubjects: Flow<List<SubjectEntity>> = tuitionDao.getAllSubjects()
    suspend fun insertSubject(subject: SubjectEntity): Long = tuitionDao.insertSubject(subject)
    suspend fun deleteSubject(subject: SubjectEntity) = tuitionDao.deleteSubject(subject)

    // Attendance
    val allAttendance: Flow<List<AttendanceEntity>> = tuitionDao.getAllAttendance()
    fun getAttendanceForClassAndDate(className: String, date: String): Flow<List<AttendanceEntity>> =
        tuitionDao.getAttendanceForClassAndDate(className, date)
    suspend fun insertAttendance(attendance: AttendanceEntity): Long = tuitionDao.insertAttendance(attendance)

    // Fees
    val allFees: Flow<List<FeeEntity>> = tuitionDao.getAllFees()
    suspend fun insertFee(fee: FeeEntity): Long = tuitionDao.insertFee(fee)

    // Homework
    val allHomework: Flow<List<HomeworkEntity>> = tuitionDao.getAllHomework()
    suspend fun insertHomework(homework: HomeworkEntity) = tuitionDao.insertHomework(homework)
    suspend fun deleteHomework(homework: HomeworkEntity) = tuitionDao.deleteHomework(homework)

    // Notes
    val allNotes: Flow<List<NotesEntity>> = tuitionDao.getAllNotes()
    suspend fun insertNote(note: NotesEntity) = tuitionDao.insertNote(note)
    suspend fun deleteNote(note: NotesEntity) = tuitionDao.deleteNote(note)

    // Recorded Classes
    val allRecordedClasses: Flow<List<RecordedClassEntity>> = tuitionDao.getAllRecordedClasses()
    suspend fun insertRecordedClass(recorded: RecordedClassEntity) = tuitionDao.insertRecordedClass(recorded)
    suspend fun deleteRecordedClass(recorded: RecordedClassEntity) = tuitionDao.deleteRecordedClass(recorded)

    // Live Classes
    val allLiveClasses: Flow<List<LiveClassEntity>> = tuitionDao.getAllLiveClasses()
    suspend fun insertLiveClass(live: LiveClassEntity) = tuitionDao.insertLiveClass(live)
    suspend fun deleteLiveClass(live: LiveClassEntity) = tuitionDao.deleteLiveClass(live)
    suspend fun updateLiveClassStatus(id: Int, status: String) = tuitionDao.updateLiveClassStatus(id, status)

    // Online Tests
    val allTests: Flow<List<TestEntity>> = tuitionDao.getAllTests()
    suspend fun insertTest(test: TestEntity) = tuitionDao.insertTest(test)
    suspend fun deleteTest(test: TestEntity) = tuitionDao.deleteTest(test)

    // Test Results
    val allTestResults: Flow<List<TestResultEntity>> = tuitionDao.getAllTestResults()
    suspend fun insertTestResult(result: TestResultEntity) = tuitionDao.insertTestResult(result)

    // Announcements
    val allAnnouncements: Flow<List<AnnouncementEntity>> = tuitionDao.getAllAnnouncements()
    suspend fun insertAnnouncement(announcement: AnnouncementEntity) = tuitionDao.insertAnnouncement(announcement)
    suspend fun deleteAnnouncement(announcement: AnnouncementEntity) = tuitionDao.deleteAnnouncement(announcement)

    // Chats
    val allChats: Flow<List<ChatEntity>> = tuitionDao.getAllChats()
    suspend fun insertChat(chat: ChatEntity) = tuitionDao.insertChat(chat)

    // Audit Logs
    val allAuditLogs: Flow<List<AuditLogEntity>> = tuitionDao.getAllAuditLogs()
    suspend fun insertAuditLog(log: AuditLogEntity) = tuitionDao.insertAuditLog(log)
    suspend fun logAction(actionType: String, details: String) {
        tuitionDao.insertAuditLog(
            AuditLogEntity(
                timestamp = System.currentTimeMillis(),
                actionType = actionType,
                details = details
            )
        )
    }

    // Settings
    val settings: Flow<SettingsEntity?> = tuitionDao.getSettings()
    suspend fun updateSettings(settings: SettingsEntity) = tuitionDao.insertSettings(settings)

    // Seeding logic
    suspend fun seedIfNeeded() {
        val settingsVal = tuitionDao.getSettings().first()
        if (settingsVal == null) {
            // Seed initial settings
            tuitionDao.insertSettings(SettingsEntity())
            logAction("Database Initialized", "Initialized clean real-data database with default system settings.")
        }
    }
}
