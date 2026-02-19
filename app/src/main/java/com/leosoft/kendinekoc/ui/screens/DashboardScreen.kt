package com.leosoft.kendinekoc.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.leosoft.kendinekoc.ui.components.LineChart
import com.leosoft.kendinekoc.ui.components.ProgressRing
import com.leosoft.kendinekoc.ui.viewmodels.DashboardViewModel
import com.leosoft.kendinekoc.util.DateUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(paddingValues: PaddingValues, viewModel: DashboardViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsState()
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = DateUtils.toEpochMillis(state.selectedDate)
    )
    var showDatePicker by remember { mutableStateOf(false) }
    var showChart by remember { mutableStateOf(false) }
    val chartProgress by animateFloatAsState(
        targetValue = if (showChart) 1f else 0f,
        label = "chartProgress"
    )

    LaunchedEffect(state.selectedDate) {
        datePickerState.selectedDateMillis = DateUtils.toEpochMillis(state.selectedDate)
    }
    LaunchedEffect(Unit) {
        showChart = true
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Button(onClick = { showDatePicker = true }) {
                Text("Tarih Seç: ${state.selectedDate}")
            }
            Spacer(modifier = Modifier.height(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SummaryStatCard(
                    label = "Çözdüğün Soru Sayısı",
                    value = state.todayQuestions.toString()
                )
                SummaryStatCard(
                    label = "Okuduğun kitap sayfa sayısı",
                    value = state.todayPages.toString()
                )
                SummaryStatCard(
                    label = "Ders Çalışma Süren",
                    value = "${state.todayPomodoroMinutes} dk"
                )
            }
        }
        item {
            Text(
                "Günlük Hedefler",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                GoalRing(title = "Soru", progress = state.questionProgress)
                GoalRing(title = "Sayfa", progress = state.pageProgress)
                GoalRing(title = "Pomodoro", progress = state.pomodoroProgress)
            }
        }
        item {
            Text("Son 7 Gün", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Toplam Soru", fontWeight = FontWeight.SemiBold)
                    LineChart(values = state.weeklyQuestionTotals, progress = chartProgress)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Toplam Sayfa", fontWeight = FontWeight.SemiBold)
                    LineChart(values = state.weeklyPageTotals, progress = chartProgress)
                }
            }
        }
    }

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                Button(onClick = {
                    datePickerState.selectedDateMillis?.let { selectedMillis ->
                        viewModel.setSelectedDate(DateUtils.formatEpochMillis(selectedMillis))
                    }
                    showDatePicker = false
                }) { Text("Seç") }
            },
            dismissButton = {
                Button(onClick = { showDatePicker = false }) { Text("Vazgeç") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
private fun GoalRing(title: String, progress: Float) {
    val animated by animateFloatAsState(targetValue = progress, label = "goal")
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        ProgressRing(progress = animated)
        Spacer(modifier = Modifier.height(4.dp))
        Text(title, style = MaterialTheme.typography.bodyMedium)
        Text("%${(animated * 100).toInt()}")
    }
}

@Composable
private fun SummaryStatCard(label: String, value: String) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Text("Günlük İstatistik", style = MaterialTheme.typography.bodySmall)
            }
            Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }
    }
}
