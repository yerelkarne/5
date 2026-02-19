package com.leosoft.kendinekoc.ui.viewmodels

import android.content.ContentResolver
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.leosoft.kendinekoc.data.AppRepository
import com.leosoft.kendinekoc.data.BackupManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BackupViewModel @Inject constructor(
    private val repository: AppRepository
) : ViewModel() {
    fun export(resolver: ContentResolver, uri: Uri) {
        viewModelScope.launch {
            BackupManager(resolver, repository).export(uri)
        }
    }

    fun import(resolver: ContentResolver, uri: Uri, replaceAll: Boolean) {
        viewModelScope.launch {
            BackupManager(resolver, repository).import(uri, replaceAll)
        }
    }
}
