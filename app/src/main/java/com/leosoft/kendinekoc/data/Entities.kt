package com.leosoft.kendinekoc.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity
 data class Lesson(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val createdAt: Long
)

@Entity(
    foreignKeys = [
        ForeignKey(
            entity = Lesson::class,
            parentColumns = ["id"],
            childColumns = ["lessonId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("lessonId")]
)
 data class Topic(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val lessonId: Long,
    val name: String
)

@Entity(
    foreignKeys = [
        ForeignKey(
            entity = Lesson::class,
            parentColumns = ["id"],
            childColumns = ["lessonId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Topic::class,
            parentColumns = ["id"],
            childColumns = ["topicId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("lessonId"), Index("topicId")]
)
 data class QuestionLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,
    val lessonId: Long,
    val topicId: Long?,
    val total: Int,
    val correct: Int,
    val wrong: Int,
    val blank: Int?,
    val createdAt: Long
)

@Entity
 data class Book(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val author: String?,
    val totalPages: Int?
)

@Entity(
    foreignKeys = [
        ForeignKey(
            entity = Book::class,
            parentColumns = ["id"],
            childColumns = ["bookId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("bookId")]
)
 data class ReadingLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,
    val bookId: Long,
    val pages: Int,
    val createdAt: Long
)

@Entity(
    foreignKeys = [
        ForeignKey(
            entity = Lesson::class,
            parentColumns = ["id"],
            childColumns = ["lessonId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Topic::class,
            parentColumns = ["id"],
            childColumns = ["topicId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("lessonId"), Index("topicId")]
)
 data class Homework(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val lessonId: Long,
    val topicId: Long?,
    val title: String,
    val detail: String,
    val dueDate: String?,
    val status: String,
    val priority: String,
    val createdAt: Long
)

@Entity
 data class MockExam(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val date: String,
    val durationMin: Int?
)

@Entity(
    foreignKeys = [
        ForeignKey(
            entity = MockExam::class,
            parentColumns = ["id"],
            childColumns = ["mockExamId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Lesson::class,
            parentColumns = ["id"],
            childColumns = ["lessonId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("mockExamId"), Index("lessonId")]
)
 data class MockExamResult(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val mockExamId: Long,
    val lessonId: Long,
    val correct: Int,
    val wrong: Int,
    val blank: Int
)

@Entity
 data class DailyGoal(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,
    val goalQuestions: Int,
    val goalPages: Int,
    val goalPomodoroMinutes: Int
)

@Entity(
    foreignKeys = [
        ForeignKey(
            entity = Lesson::class,
            parentColumns = ["id"],
            childColumns = ["lessonId"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = Topic::class,
            parentColumns = ["id"],
            childColumns = ["topicId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("lessonId"), Index("topicId")]
)
 data class PomodoroSession(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val startTime: Long,
    val durationMin: Int,
    val lessonId: Long?,
    val topicId: Long?
)
