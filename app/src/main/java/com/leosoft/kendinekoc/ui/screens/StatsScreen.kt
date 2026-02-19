package com.leosoft.kendinekoc.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.leosoft.kendinekoc.ui.viewmodels.StatsViewModel

@Composable
fun StatsScreen(paddingValues: PaddingValues, viewModel: StatsViewModel = hiltViewModel()) {
    val stats by viewModel.lessonStats.collectAsState()
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("İstatistik", style = MaterialTheme.typography.titleLarge)
            Text("Ders ders soru performansı", style = MaterialTheme.typography.bodyMedium)
        }
        items(stats.size) { index ->
            val lesson = stats[index]
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(lesson.lessonName, style = MaterialTheme.typography.titleMedium)
                    Text("Toplam: ${lesson.total}")
                    Text("Doğru: ${lesson.correct}  Yanlış: ${lesson.wrong}  Boş: ${lesson.blank}")
                    Text("Net: ${"%.2f".format(lesson.net)}")
                }
            }
        }
        if (stats.isEmpty()) {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Henüz istatistik yok")
                        Text("Ders ve soru kaydı ekleyin.")
                    }
                }
            }
        }
    }
}
