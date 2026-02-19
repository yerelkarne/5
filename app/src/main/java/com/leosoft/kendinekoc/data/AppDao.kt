package com.leosoft.kendinekoc.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLesson(lesson: Lesson): Long

    @Update
    suspend fun updateLesson(lesson: Lesson)

    @Query("DELETE FROM Lesson WHERE id = :id")
    suspend fun deleteLesson(id: Long)

    @Query("SELECT * FROM Lesson ORDER BY createdAt DESC")
    fun observeLessons(): Flow<List<Lesson>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTopic(topic: Topic): Long

    @Query("SELECT * FROM Topic WHERE lessonId = :lessonId")
    fun observeTopicsForLesson(lessonId: Long): Flow<List<Topic>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestionLog(log: QuestionLog): Long

    @Update
    suspend fun updateQuestionLog(log: QuestionLog)

    @Query("DELETE FROM QuestionLog WHERE id = :id")
    suspend fun deleteQuestionLog(id: Long)

    @Query("SELECT * FROM QuestionLog WHERE date = :date")
    fun observeQuestionLogsByDate(date: String): Flow<List<QuestionLog>>

    @Query("SELECT * FROM QuestionLog ORDER BY date DESC, createdAt DESC")
    fun observeQuestionLogs(): Flow<List<QuestionLog>>

    @Query("SELECT * FROM QuestionLog WHERE date BETWEEN :startDate AND :endDate")
    fun observeQuestionLogsBetween(startDate: String, endDate: String): Flow<List<QuestionLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReadingLog(log: ReadingLog): Long

    @Update
    suspend fun updateReadingLog(log: ReadingLog)

    @Query("DELETE FROM ReadingLog WHERE id = :id")
    suspend fun deleteReadingLog(id: Long)

    @Query("SELECT * FROM ReadingLog WHERE date = :date")
    fun observeReadingLogsByDate(date: String): Flow<List<ReadingLog>>

    @Query("SELECT * FROM ReadingLog WHERE date BETWEEN :startDate AND :endDate")
    fun observeReadingLogsBetween(startDate: String, endDate: String): Flow<List<ReadingLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBook(book: Book): Long

    @Update
    suspend fun updateBook(book: Book)

    @Query("DELETE FROM Book WHERE id = :id")
    suspend fun deleteBook(id: Long)

    @Query("SELECT * FROM Book ORDER BY title")
    fun observeBooks(): Flow<List<Book>>

    @Query("SELECT * FROM ReadingLog ORDER BY date DESC, createdAt DESC")
    fun observeReadingLogs(): Flow<List<ReadingLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHomework(homework: Homework): Long

    @Update
    suspend fun updateHomework(homework: Homework)

    @Query("SELECT * FROM Homework ORDER BY dueDate")
    fun observeHomework(): Flow<List<Homework>>

    @Query("DELETE FROM Homework WHERE id = :id")
    suspend fun deleteHomework(id: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMockExam(exam: MockExam): Long

    @Update
    suspend fun updateMockExam(exam: MockExam)

    @Query("DELETE FROM MockExam WHERE id = :id")
    suspend fun deleteMockExam(id: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMockExamResult(result: MockExamResult): Long

    @Query("SELECT * FROM MockExam ORDER BY date DESC")
    fun observeMockExams(): Flow<List<MockExam>>

    @Query(
        "SELECT Lesson.name as lessonName, " +
            "COALESCE(SUM(QuestionLog.total), 0) as total, " +
            "COALESCE(SUM(QuestionLog.correct), 0) as correct, " +
            "COALESCE(SUM(QuestionLog.wrong), 0) as wrong, " +
            "COALESCE(SUM(QuestionLog.blank), 0) as blank " +
            "FROM Lesson " +
            "LEFT JOIN QuestionLog ON Lesson.id = QuestionLog.lessonId " +
            "GROUP BY Lesson.id " +
            "ORDER BY Lesson.name"
    )
    fun observeLessonStats(): Flow<List<LessonStats>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDailyGoal(goal: DailyGoal): Long

    @Query("SELECT * FROM DailyGoal WHERE date = :date LIMIT 1")
    fun observeDailyGoal(date: String): Flow<DailyGoal?>

    @Update
    suspend fun updateDailyGoal(goal: DailyGoal)

    @Query("DELETE FROM DailyGoal WHERE id = :id")
    suspend fun deleteDailyGoal(id: Long)

    @Query("SELECT * FROM DailyGoal WHERE date = :date LIMIT 1")
    suspend fun getDailyGoal(date: String): DailyGoal?

    @Query("SELECT * FROM DailyGoal ORDER BY date DESC LIMIT 1")
    suspend fun getLatestDailyGoal(): DailyGoal?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPomodoroSession(session: PomodoroSession): Long

    @Query("SELECT * FROM PomodoroSession ORDER BY startTime DESC")
    fun observePomodoroSessions(): Flow<List<PomodoroSession>>

    @Query("DELETE FROM Lesson")
    suspend fun deleteAllLessons()

    @Query("DELETE FROM Topic")
    suspend fun deleteAllTopics()

    @Query("DELETE FROM QuestionLog")
    suspend fun deleteAllQuestionLogs()

    @Query("DELETE FROM ReadingLog")
    suspend fun deleteAllReadingLogs()

    @Query("DELETE FROM Book")
    suspend fun deleteAllBooks()

    @Query("DELETE FROM Homework")
    suspend fun deleteAllHomework()

    @Query("DELETE FROM MockExam")
    suspend fun deleteAllMockExams()

    @Query("DELETE FROM MockExamResult")
    suspend fun deleteAllMockExamResults()

    @Query("DELETE FROM DailyGoal")
    suspend fun deleteAllDailyGoals()

    @Query("DELETE FROM PomodoroSession")
    suspend fun deleteAllPomodoroSessions()
}
