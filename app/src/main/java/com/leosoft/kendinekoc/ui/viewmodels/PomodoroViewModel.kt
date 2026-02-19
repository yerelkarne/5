package com.leosoft.kendinekoc.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import android.content.Context
import com.leosoft.kendinekoc.data.AppRepository
import com.leosoft.kendinekoc.data.PomodoroSession
import com.leosoft.kendinekoc.util.DateUtils
import com.leosoft.kendinekoc.util.NotificationUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class PomodoroViewModel @Inject constructor(
    private val repository: AppRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {
    private val _focusDurationSeconds = MutableStateFlow(DEFAULT_FOCUS_SECONDS)
    val focusDurationSeconds = _focusDurationSeconds.asStateFlow()

    private val _breakDurationSeconds = MutableStateFlow(DEFAULT_BREAK_SECONDS)
    val breakDurationSeconds = _breakDurationSeconds.asStateFlow()

    private val _totalDurationSeconds = MutableStateFlow(DEFAULT_FOCUS_SECONDS)
    val totalDurationSeconds = _totalDurationSeconds.asStateFlow()

    private val _totalSeconds = MutableStateFlow(DEFAULT_FOCUS_SECONDS)
    val totalSeconds = _totalSeconds.asStateFlow()

    private val _isRunning = MutableStateFlow(false)
    val isRunning = _isRunning.asStateFlow()
    private val _isBreak = MutableStateFlow(false)
    val isBreak = _isBreak.asStateFlow()

    private val _startTimeMillis = MutableStateFlow(0L)
    private val _sessionLogged = MutableStateFlow(false)

    private var timerJob: Job? = null

    val todaySessions = repository.observePomodoroSessions()
        .map { sessions ->
            sessions.filter { DateUtils.isSameDay(it.startTime) }
                .sortedByDescending { it.startTime }
        }
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun start() {
        if (_startTimeMillis.value == 0L && !_isBreak.value) {
            _startTimeMillis.value = System.currentTimeMillis()
            _sessionLogged.value = false
        }
        _isRunning.value = true
        if (timerJob?.isActive == true) return
        timerJob = viewModelScope.launch {
            while (true) {
                if (_isRunning.value) {
                    if (_totalSeconds.value > 0) {
                        delay(1000)
                        _totalSeconds.value = (_totalSeconds.value - 1).coerceAtLeast(0)
                    } else {
                        if (!_isBreak.value) {
                            finishFocus()
                            startBreak()
                        } else {
                            endBreak()
                            break
                        }
                    }
                } else {
                    delay(250)
                }
            }
        }
    }

    fun pause() {
        _isRunning.value = false
    }

    fun reset() {
        _totalDurationSeconds.value = _focusDurationSeconds.value
        _totalSeconds.value = _focusDurationSeconds.value
        _isRunning.value = false
        _isBreak.value = false
        _startTimeMillis.value = 0L
        _sessionLogged.value = false
        timerJob?.cancel()
        timerJob = null
    }

    fun setFocusDuration(minutes: Int) {
        val seconds = (minutes.coerceAtLeast(1)) * 60
        _focusDurationSeconds.value = seconds
        if (!_isBreak.value) {
            _totalDurationSeconds.value = seconds
            _totalSeconds.value = seconds
        }
        reset()
    }

    fun setBreakDuration(minutes: Int) {
        val seconds = (minutes.coerceAtLeast(1)) * 60
        _breakDurationSeconds.value = seconds
        if (_isBreak.value) {
            _totalDurationSeconds.value = seconds
            _totalSeconds.value = seconds
        }
    }

    private fun addSession(startTime: Long, durationMin: Int) {
        if (durationMin <= 0) return
        viewModelScope.launch {
            repository.addPomodoroSession(
                PomodoroSession(startTime = startTime, durationMin = durationMin, lessonId = null, topicId = null)
            )
        }
    }

    private fun finishFocus() {
        if (!_sessionLogged.value) {
            val durationMin = _focusDurationSeconds.value / 60
            val startTime = _startTimeMillis.value.takeIf { it != 0L } ?: System.currentTimeMillis()
            addSession(startTime, durationMin)
            _sessionLogged.value = true
        }
        NotificationUtils.showPomodoroFinished(context)
    }

    private fun startBreak() {
        _isBreak.value = true
        _totalDurationSeconds.value = _breakDurationSeconds.value
        _totalSeconds.value = _breakDurationSeconds.value
    }

    private fun endBreak() {
        _isRunning.value = false
        _isBreak.value = false
        _totalDurationSeconds.value = _focusDurationSeconds.value
        _totalSeconds.value = _focusDurationSeconds.value
        _startTimeMillis.value = 0L
        _sessionLogged.value = false
        timerJob?.cancel()
        timerJob = null
    }
}

private const val DEFAULT_FOCUS_SECONDS = 25 * 60
private const val DEFAULT_BREAK_SECONDS = 5 * 60
