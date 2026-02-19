package com.leosoft.kendinekoc.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.leosoft.kendinekoc.data.AppRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class StatsViewModel @Inject constructor(
    repository: AppRepository
) : ViewModel() {
    val lessonStats = repository.observeLessonStats()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
}
