package com.leosoft.kendinekoc.data

import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class AppRepository @Inject constructor(
    private val appDao: AppDao
) {
    fun observeLessons(): Flow<List<Lesson>> = appDao.observeLessons()

    suspend fun addLesson(name: String, createdAt: Long): Long {
        return appDao.insertLesson(Lesson(name = name, createdAt = createdAt))
    }

    suspend fun updateLesson(lesson: Lesson) = appDao.updateLesson(lesson)

    suspend fun deleteLesson(id: Long) = appDao.deleteLesson(id)

    fun observeTopicsForLesson(lessonId: Long): Flow<List<Topic>> =
        appDao.observeTopicsForLesson(lessonId)

    suspend fun addTopic(lessonId: Long, name: String): Long {
        return appDao.insertTopic(Topic(lessonId = lessonId, name = name))
    }

    fun observeQuestionLogsByDate(date: String): Flow<List<QuestionLog>> =
        appDao.observeQuestionLogsByDate(date)

    fun observeQuestionLogs(): Flow<List<QuestionLog>> = appDao.observeQuestionLogs()

    fun observeQuestionLogsBetween(startDate: String, endDate: String): Flow<List<QuestionLog>> =
        appDao.observeQuestionLogsBetween(startDate, endDate)

    suspend fun addQuestionLog(log: QuestionLog): Long = appDao.insertQuestionLog(log)

    suspend fun updateQuestionLog(log: QuestionLog) = appDao.updateQuestionLog(log)

    suspend fun deleteQuestionLog(id: Long) = appDao.deleteQuestionLog(id)

    fun observeReadingLogsByDate(date: String): Flow<List<ReadingLog>> =
        appDao.observeReadingLogsByDate(date)

    fun observeReadingLogsBetween(startDate: String, endDate: String): Flow<List<ReadingLog>> =
        appDao.observeReadingLogsBetween(startDate, endDate)

    suspend fun addReadingLog(log: ReadingLog): Long = appDao.insertReadingLog(log)

    suspend fun updateReadingLog(log: ReadingLog) = appDao.updateReadingLog(log)

    suspend fun deleteReadingLog(id: Long) = appDao.deleteReadingLog(id)

    fun observeBooks(): Flow<List<Book>> = appDao.observeBooks()

    suspend fun addBook(book: Book): Long = appDao.insertBook(book)

    suspend fun updateBook(book: Book) = appDao.updateBook(book)

    suspend fun deleteBook(id: Long) = appDao.deleteBook(id)

    fun observeHomework(): Flow<List<Homework>> = appDao.observeHomework()

    fun observeReadingLogs(): Flow<List<ReadingLog>> = appDao.observeReadingLogs()

    suspend fun addHomework(homework: Homework): Long = appDao.insertHomework(homework)

    suspend fun updateHomework(homework: Homework) = appDao.updateHomework(homework)

    suspend fun deleteHomework(id: Long) = appDao.deleteHomework(id)

    fun observeMockExams(): Flow<List<MockExam>> = appDao.observeMockExams()

    fun observeLessonStats(): Flow<List<LessonStats>> = appDao.observeLessonStats()

    suspend fun addMockExam(exam: MockExam): Long = appDao.insertMockExam(exam)

    suspend fun updateMockExam(exam: MockExam) = appDao.updateMockExam(exam)

    suspend fun deleteMockExam(id: Long) = appDao.deleteMockExam(id)

    suspend fun addMockExamResult(result: MockExamResult): Long = appDao.insertMockExamResult(result)

    suspend fun upsertDailyGoal(goal: DailyGoal): Long = appDao.insertDailyGoal(goal)

    suspend fun getDailyGoal(date: String): DailyGoal? = appDao.getDailyGoal(date)

    fun observeDailyGoal(date: String): Flow<DailyGoal?> = appDao.observeDailyGoal(date)

    suspend fun updateDailyGoal(goal: DailyGoal) = appDao.updateDailyGoal(goal)

    suspend fun deleteDailyGoal(id: Long) = appDao.deleteDailyGoal(id)

    suspend fun getLatestDailyGoal(): DailyGoal? = appDao.getLatestDailyGoal()

    fun observePomodoroSessions(): Flow<List<PomodoroSession>> = appDao.observePomodoroSessions()

    suspend fun addPomodoroSession(session: PomodoroSession): Long = appDao.insertPomodoroSession(session)

    suspend fun clearAllData() {
        appDao.deleteAllMockExamResults()
        appDao.deleteAllMockExams()
        appDao.deleteAllHomework()
        appDao.deleteAllReadingLogs()
        appDao.deleteAllBooks()
        appDao.deleteAllQuestionLogs()
        appDao.deleteAllTopics()
        appDao.deleteAllLessons()
        appDao.deleteAllDailyGoals()
        appDao.deleteAllPomodoroSessions()
    }
}
