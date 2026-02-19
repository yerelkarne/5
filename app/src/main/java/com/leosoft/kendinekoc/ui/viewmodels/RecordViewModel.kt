package com.leosoft.kendinekoc.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.leosoft.kendinekoc.data.AppRepository
import com.leosoft.kendinekoc.data.Book
import com.leosoft.kendinekoc.data.DailyGoal
import com.leosoft.kendinekoc.data.Lesson
import com.leosoft.kendinekoc.data.Homework
import com.leosoft.kendinekoc.data.QuestionLog
import com.leosoft.kendinekoc.data.ReadingLog
import com.leosoft.kendinekoc.util.DateUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RecordViewModel @Inject constructor(
    private val repository: AppRepository
) : ViewModel() {
    private val today = DateUtils.todayString()

    val lessons = repository.observeLessons().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val books = repository.observeBooks().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val questionLogs = repository.observeQuestionLogs()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val readingLogs = repository.observeReadingLogs()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val homework = repository.observeHomework().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    private val _dailyGoal = MutableStateFlow<DailyGoal?>(null)
    val dailyGoal: StateFlow<DailyGoal?> = _dailyGoal

    init {
        viewModelScope.launch {
            refreshDailyGoal()
        }
    }

    fun addLesson(name: String) {
        viewModelScope.launch { repository.addLesson(name.trim(), System.currentTimeMillis()) }
    }

    fun updateLesson(id: Long, name: String, createdAt: Long) {
        viewModelScope.launch {
            repository.updateLesson(Lesson(id = id, name = name.trim(), createdAt = createdAt))
        }
    }

    fun deleteLesson(id: Long) {
        viewModelScope.launch { repository.deleteLesson(id) }
    }

    fun addBook(title: String) {
        viewModelScope.launch { repository.addBook(Book(title = title.trim(), author = null, totalPages = null)) }
    }

    fun updateBook(id: Long, title: String, author: String?, totalPages: Int?) {
        viewModelScope.launch {
            repository.updateBook(Book(id = id, title = title.trim(), author = author, totalPages = totalPages))
        }
    }

    fun deleteBook(id: Long) {
        viewModelScope.launch { repository.deleteBook(id) }
    }

    fun saveQuestionLog(log: QuestionLog) {
        viewModelScope.launch {
            if (log.id == 0L) repository.addQuestionLog(log) else repository.updateQuestionLog(log)
        }
    }

    fun deleteQuestionLog(id: Long) {
        viewModelScope.launch { repository.deleteQuestionLog(id) }
    }

    fun saveReadingLog(log: ReadingLog) {
        viewModelScope.launch {
            if (log.id == 0L) repository.addReadingLog(log) else repository.updateReadingLog(log)
        }
    }

    fun deleteReadingLog(id: Long) {
        viewModelScope.launch { repository.deleteReadingLog(id) }
    }

    fun saveHomework(homework: Homework) {
        viewModelScope.launch {
            if (homework.id == 0L) repository.addHomework(homework) else repository.updateHomework(homework)
        }
    }

    fun deleteHomework(id: Long) {
        viewModelScope.launch { repository.deleteHomework(id) }
    }

    fun saveDailyGoal(goal: DailyGoal) {
        viewModelScope.launch {
            if (goal.id == 0L) repository.upsertDailyGoal(goal) else repository.updateDailyGoal(goal)
            refreshDailyGoal()
        }
    }

    fun deleteDailyGoal(id: Long) {
        viewModelScope.launch {
            repository.deleteDailyGoal(id)
            refreshDailyGoal()
        }
    }

    private suspend fun refreshDailyGoal() {
        val todayGoal = repository.getDailyGoal(today)
        if (todayGoal != null) {
            _dailyGoal.value = todayGoal
            return
        }
        val fallback = repository.getLatestDailyGoal()
        _dailyGoal.value = fallback
    }
}

fun Lesson.displayName(): String = name
