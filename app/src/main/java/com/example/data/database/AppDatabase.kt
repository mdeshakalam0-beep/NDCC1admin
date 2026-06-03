package com.example.data.database

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        StudentEntity::class,
        TeacherEntity::class,
        ClassEntity::class,
        SubjectEntity::class,
        AttendanceEntity::class,
        FeeEntity::class,
        HomeworkEntity::class,
        NotesEntity::class,
        RecordedClassEntity::class,
        LiveClassEntity::class,
        TestEntity::class,
        TestResultEntity::class,
        AnnouncementEntity::class,
        ChatEntity::class,
        AuditLogEntity::class,
        SettingsEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun tuitionDao(): TuitionDao
}
