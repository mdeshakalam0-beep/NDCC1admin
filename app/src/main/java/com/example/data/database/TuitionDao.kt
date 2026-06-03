package com.example.data.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface TuitionDao {

    // Students
    @Query("SELECT * FROM students ORDER BY id DESC")
    fun getAllStudents(): Flow<List<StudentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudent(student: StudentEntity): Long

    @Delete
    suspend fun deleteStudent(student: StudentEntity)

    @Query("UPDATE students SET status = :status WHERE studentId = :studentId")
    suspend fun updateStudentStatus(studentId: String, status: String)

    @Query("UPDATE students SET passwordResetCount = passwordResetCount + 1 WHERE studentId = :studentId")
    suspend fun incrementStudentPasswordReset(studentId: String)


    // Teachers
    @Query("SELECT * FROM teachers ORDER BY id DESC")
    fun getAllTeachers(): Flow<List<TeacherEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTeacher(teacher: TeacherEntity): Long

    @Delete
    suspend fun deleteTeacher(teacher: TeacherEntity)

    @Query("UPDATE teachers SET status = :status WHERE id = :id")
    suspend fun updateTeacherStatus(id: Int, status: String)

    @Query("UPDATE teachers SET passwordResetCount = passwordResetCount + 1 WHERE id = :id")
    suspend fun incrementTeacherPasswordReset(id: Int)


    // Classes
    @Query("SELECT * FROM classes ORDER BY id ASC")
    fun getAllClasses(): Flow<List<ClassEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClass(classEntity: ClassEntity): Long

    @Delete
    suspend fun deleteClass(classEntity: ClassEntity)


    // Subjects
    @Query("SELECT * FROM subjects ORDER BY id DESC")
    fun getAllSubjects(): Flow<List<SubjectEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubject(subject: SubjectEntity): Long

    @Delete
    suspend fun deleteSubject(subject: SubjectEntity)


    // Attendance
    @Query("SELECT * FROM attendance ORDER BY date DESC, id DESC")
    fun getAllAttendance(): Flow<List<AttendanceEntity>>

    @Query("SELECT * FROM attendance WHERE className = :className AND date = :date")
    fun getAttendanceForClassAndDate(className: String, date: String): Flow<List<AttendanceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendance(attendance: AttendanceEntity): Long


    // Fees
    @Query("SELECT * FROM fees ORDER BY id DESC")
    fun getAllFees(): Flow<List<FeeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFee(fee: FeeEntity): Long


    // Homework
    @Query("SELECT * FROM homework ORDER BY id DESC")
    fun getAllHomework(): Flow<List<HomeworkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHomework(homework: HomeworkEntity): Long

    @Delete
    suspend fun deleteHomework(homework: HomeworkEntity)


    // Notes
    @Query("SELECT * FROM notes ORDER BY id DESC")
    fun getAllNotes(): Flow<List<NotesEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(notes: NotesEntity): Long

    @Delete
    suspend fun deleteNote(notes: NotesEntity)


    // Recorded Classes
    @Query("SELECT * FROM recorded_classes ORDER BY id DESC")
    fun getAllRecordedClasses(): Flow<List<RecordedClassEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecordedClass(recorded: RecordedClassEntity): Long

    @Delete
    suspend fun deleteRecordedClass(recorded: RecordedClassEntity)


    // Live Classes
    @Query("SELECT * FROM live_classes ORDER BY id DESC")
    fun getAllLiveClasses(): Flow<List<LiveClassEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLiveClass(live: LiveClassEntity): Long

    @Delete
    suspend fun deleteLiveClass(live: LiveClassEntity)

    @Query("UPDATE live_classes SET status = :status WHERE id = :id")
    suspend fun updateLiveClassStatus(id: Int, status: String)


    // Online Tests
    @Query("SELECT * FROM online_tests ORDER BY id DESC")
    fun getAllTests(): Flow<List<TestEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTest(test: TestEntity): Long

    @Delete
    suspend fun deleteTest(test: TestEntity)


    // Test Results
    @Query("SELECT * FROM test_results ORDER BY id DESC")
    fun getAllTestResults(): Flow<List<TestResultEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTestResult(result: TestResultEntity): Long


    // Announcements
    @Query("SELECT * FROM announcements ORDER BY id DESC")
    fun getAllAnnouncements(): Flow<List<AnnouncementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnnouncement(announcement: AnnouncementEntity): Long

    @Delete
    suspend fun deleteAnnouncement(announcement: AnnouncementEntity)


    // Chats
    @Query("SELECT * FROM chats ORDER BY id DESC")
    fun getAllChats(): Flow<List<ChatEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChat(chat: ChatEntity): Long


    // Audit Logs
    @Query("SELECT * FROM audit_logs ORDER BY timestamp DESC")
    fun getAllAuditLogs(): Flow<List<AuditLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAuditLog(log: AuditLogEntity): Long


    // Settings
    @Query("SELECT * FROM institute_settings WHERE id = 1 LIMIT 1")
    fun getSettings(): Flow<SettingsEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSettings(settings: SettingsEntity): Long
}
