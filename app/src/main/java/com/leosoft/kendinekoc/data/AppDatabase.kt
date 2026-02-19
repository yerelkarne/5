package com.leosoft.kendinekoc.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        Lesson::class,
        Topic::class,
        QuestionLog::class,
        Book::class,
        ReadingLog::class,
        Homework::class,
        MockExam::class,
        MockExamResult::class,
        DailyGoal::class,
        PomodoroSession::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun appDao(): AppDao
}
