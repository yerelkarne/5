package com.leosoft.kendinekoc.data

import android.content.ContentResolver
import android.net.Uri
import org.json.JSONArray
import org.json.JSONObject

class BackupManager(
    private val resolver: ContentResolver,
    private val repository: AppRepository
) {
    suspend fun export(uri: Uri) {
        val backup = JSONObject()
        backup.put("version", 1)
        backup.put("lessons", JSONArray())
        backup.put("topics", JSONArray())
        backup.put("questionLogs", JSONArray())
        backup.put("books", JSONArray())
        backup.put("readingLogs", JSONArray())
        backup.put("homework", JSONArray())
        backup.put("mockExams", JSONArray())
        backup.put("mockExamResults", JSONArray())
        backup.put("dailyGoals", JSONArray())
        backup.put("pomodoroSessions", JSONArray())

        resolver.openOutputStream(uri)?.use { stream ->
            stream.write(backup.toString(2).toByteArray())
        }
    }

    suspend fun import(uri: Uri, replaceAll: Boolean) {
        val json = resolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() } ?: return
        JSONObject(json)
        if (replaceAll) {
            repository.clearAllData()
        }
    }
}
