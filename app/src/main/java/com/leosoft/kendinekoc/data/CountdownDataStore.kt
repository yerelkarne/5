package com.leosoft.kendinekoc.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

private val Context.countdownDataStore by preferencesDataStore(name = "countdowns")

data class CountdownItem(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val targetEpochMillis: Long
)

class CountdownDataStore(
    context: Context
) {
    private val dataStore = context.countdownDataStore

    private object Keys {
        val items = stringPreferencesKey("countdown_items")
    }

    val countdownsFlow: Flow<List<CountdownItem>> = dataStore.data.map { prefs ->
        parseItems(prefs[Keys.items])
    }

    suspend fun addCountdown(item: CountdownItem) {
        val items = readItems().toMutableList()
        items.add(item)
        persistItems(items)
    }

    suspend fun updateCountdown(item: CountdownItem) {
        val items = readItems().toMutableList()
        val index = items.indexOfFirst { it.id == item.id }
        if (index != -1) {
            items[index] = item
            persistItems(items)
        }
    }

    suspend fun deleteCountdown(id: String) {
        val items = readItems().filterNot { it.id == id }
        persistItems(items)
    }

    private suspend fun readItems(): List<CountdownItem> {
        val prefs = dataStore.data.first()
        return parseItems(prefs[Keys.items])
    }

    private suspend fun persistItems(items: List<CountdownItem>) {
        val payload = JSONArray().apply {
            items.forEach { item ->
                put(
                    JSONObject()
                        .put("id", item.id)
                        .put("name", item.name)
                        .put("targetEpochMillis", item.targetEpochMillis)
                )
            }
        }.toString()
        dataStore.edit { prefs ->
            prefs[Keys.items] = payload
        }
    }

    private fun parseItems(raw: String?): List<CountdownItem> {
        if (raw.isNullOrBlank()) return emptyList()
        val jsonArray = JSONArray(raw)
        val items = mutableListOf<CountdownItem>()
        for (index in 0 until jsonArray.length()) {
            val item = jsonArray.getJSONObject(index)
            items.add(
                CountdownItem(
                    id = item.optString("id", UUID.randomUUID().toString()),
                    name = item.optString("name", "Sayaç"),
                    targetEpochMillis = item.optLong("targetEpochMillis", 0L)
                )
            )
        }
        return items
    }
}
