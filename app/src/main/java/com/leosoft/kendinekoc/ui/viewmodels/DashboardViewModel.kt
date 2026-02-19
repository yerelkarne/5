package com.leosoft.kendinekoc.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.leosoft.kendinekoc.data.AppRepository
import com.leosoft.kendinekoc.data.DailyGoal
import com.leosoft.kendinekoc.data.Lesson
import com.leosoft.kendinekoc.data.PomodoroSession
import com.leosoft.kendinekoc.data.QuestionLog
import com.leosoft.kendinekoc.data.ReadingLog
import com.leosoft.kendinekoc.util.DateUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val repository: AppRepository
) : ViewModel() {
    private val today = DateUtils.todayString()
    private val selectedDate = MutableStateFlow(today)
    val selectedDateState = selectedDate.asStateFlow()

    private val questionLogs = selectedDate.flatMapLatest { date ->
        val weekDates = DateUtils.datesForLastDaysFrom(date, 7)
        repository.observeQuestionLogsBetween(weekDates.first(), weekDates.last())
    }

    private val readingLogs = selectedDate.flatMapLatest { date ->
        val weekDates = DateUtils.datesForLastDaysFrom(date, 7)
        repository.observeReadingLogsBetween(weekDates.first(), weekDates.last())
    }

    private val dailyGoal = selectedDate.flatMapLatest { date ->
        repository.observeDailyGoal(date)
    }

    val state = combine(
        selectedDate,
        repository.observeLessons(),
        questionLogs,
        readingLogs,
        repository.observePomodoroSessions(),
        dailyGoal
    ) { values ->
        val currentDate = values[0] as String
        val lessons = values[1] as List<Lesson>
        val questions = values[2] as List<QuestionLog>
        val readings = values[3] as List<ReadingLog>
        val pomodoros = values[4] as List<PomodoroSession>
        val goal = values[5] as DailyGoal?
        val todayQuestions = questions.filter { it.date == currentDate }
        val todayReadings = readings.filter { it.date == currentDate }
        val todayPomodoros = pomodoros.filter {
            DateUtils.formatEpochMillis(it.startTime) == currentDate
        }
        val lessonNameById = lessons.associateBy({ it.id }, { it.name })
        val lessonDistribution = todayQuestions.groupBy { it.lessonId }
            .mapValues { entry -> entry.value.sumOf { it.total } }
            .mapKeys { entry -> lessonNameById[entry.key] ?: "Ders" }
        val weekDates = DateUtils.datesForLastDaysFrom(currentDate, 7)
        val questionTotalsByDate = weekDates.map { date ->
            questions.filter { it.date == date }.sumOf { it.total }
        }
        val pageTotalsByDate = weekDates.map { date ->
            readings.filter { it.date == date }.sumOf { it.pages }
        }
        val goalQuestions = goal?.goalQuestions ?: 0
        val goalPages = goal?.goalPages ?: 0
        val goalPomodoro = goal?.goalPomodoroMinutes ?: 0
        val questionProgress = if (goalQuestions > 0) {
            (todayQuestions.sumOf { it.total }.toFloat() / goalQuestions).coerceAtMost(1f)
        } else 0f
        val pageProgress = if (goalPages > 0) {
            (todayReadings.sumOf { it.pages }.toFloat() / goalPages).coerceAtMost(1f)
        } else 0f
        val pomodoroProgress = if (goalPomodoro > 0) {
            (todayPomodoros.sumOf { it.durationMin }.toFloat() / goalPomodoro).coerceAtMost(1f)
        } else 0f
        DashboardState(
            selectedDate = currentDate,
            todayQuestions = todayQuestions.sumOf { it.total },
            todayPages = todayReadings.sumOf { it.pages },
            todayPomodoroMinutes = todayPomodoros.sumOf { it.durationMin },
            todayHomeworkDone = 0,
            weeklyQuestionTotals = questionTotalsByDate,
            weeklyPageTotals = pageTotalsByDate,
            lessonDistribution = lessonDistribution,
            questionProgress = questionProgress,
            pageProgress = pageProgress,
            pomodoroProgress = pomodoroProgress
        )
    }.stateIn(viewModelScope, SharingStarted.Lazily, DashboardState())

    fun setSelectedDate(date: String) {
        selectedDate.value = date
    }

    fun saveGoal(goal: DailyGoal) {
        viewModelScope.launch { repository.upsertDailyGoal(goal) }
    }
}

data class DashboardState(
    val selectedDate: String = DateUtils.todayString(),
    val todayQuestions: Int = 0,
    val todayPages: Int = 0,
    val todayPomodoroMinutes: Int = 0,
    val todayHomeworkDone: Int = 0,
    val weeklyQuestionTotals: List<Int> = emptyList(),
    val weeklyPageTotals: List<Int> = emptyList(),
    val lessonDistribution: Map<String, Int> = emptyMap(),
    val questionProgress: Float = 0f,
    val pageProgress: Float = 0f,
    val pomodoroProgress: Float = 0f
)
