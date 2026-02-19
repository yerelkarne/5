package com.leosoft.kendinekoc.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.leosoft.kendinekoc.ui.viewmodels.PomodoroViewModel

@Composable
fun PomodoroScreen(paddingValues: PaddingValues, viewModel: PomodoroViewModel = hiltViewModel()) {
    val totalDurationSeconds by viewModel.totalDurationSeconds.collectAsState()
    val totalSeconds by viewModel.totalSeconds.collectAsState()
    val focusDurationSeconds by viewModel.focusDurationSeconds.collectAsState()
    val breakDurationSeconds by viewModel.breakDurationSeconds.collectAsState()
    val isBreak by viewModel.isBreak.collectAsState()
    var showFocusDialog by remember { mutableStateOf(false) }
    var showBreakDialog by remember { mutableStateOf(false) }
    var focusMinutesInput by remember { mutableStateOf((focusDurationSeconds / 60).toString()) }
    var breakMinutesInput by remember { mutableStateOf((breakDurationSeconds / 60).toString()) }
    val progress = if (totalDurationSeconds > 0) {
        (totalSeconds.toFloat() / totalDurationSeconds.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    if (isBreak) "Dinlenme" else "Odaklan",
                    style = MaterialTheme.typography.titleMedium
                )
                Box(contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(
                        progress = 1f,
                        strokeWidth = 10.dp,
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.size(220.dp)
                    )
                    CircularProgressIndicator(
                        progress = progress,
                        strokeWidth = 10.dp,
                        color = MaterialTheme.colorScheme.primary,
                        strokeCap = StrokeCap.Round,
                        modifier = Modifier.size(220.dp)
                    )
                    Text(
                        formatTime(totalSeconds),
                        style = MaterialTheme.typography.displaySmall,
                        modifier = Modifier.clickable {
                            focusMinutesInput = (focusDurationSeconds / 60).toString()
                            showFocusDialog = true
                        }
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    TextButton(onClick = {
                        focusMinutesInput = (focusDurationSeconds / 60).toString()
                        showFocusDialog = true
                    }) {
                        Text("Ders: ${focusDurationSeconds / 60} dk")
                    }
                    TextButton(onClick = {
                        breakMinutesInput = (breakDurationSeconds / 60).toString()
                        showBreakDialog = true
                    }) {
                        Text("Mola: ${breakDurationSeconds / 60} dk")
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FilledTonalButton(
                        onClick = {
                            viewModel.start()
                        },
                        modifier = Modifier.height(36.dp)
                    ) {
                        Icon(imageVector = Icons.Filled.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Başlat")
                    }
                    OutlinedButton(
                        onClick = { viewModel.pause() },
                        modifier = Modifier.height(36.dp)
                    ) {
                        Icon(imageVector = Icons.Filled.Pause, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Duraklat")
                    }
                    TextButton(
                        onClick = { viewModel.reset() },
                        modifier = Modifier.height(36.dp)
                    ) {
                        Icon(imageVector = Icons.Filled.Refresh, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Sıfırla")
                    }
                }
            }
        }
    }

    if (showFocusDialog) {
        AlertDialog(
            onDismissRequest = { showFocusDialog = false },
            title = { Text("Ders süresi (dk)") },
            text = {
                OutlinedTextField(
                    value = focusMinutesInput,
                    onValueChange = { focusMinutesInput = it },
                    label = { Text("Dakika") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val minutes = focusMinutesInput.toIntOrNull() ?: return@TextButton
                    viewModel.setFocusDuration(minutes)
                    showFocusDialog = false
                }) { Text("Kaydet") }
            },
            dismissButton = {
                TextButton(onClick = { showFocusDialog = false }) { Text("Vazgeç") }
            }
        )
    }

    if (showBreakDialog) {
        AlertDialog(
            onDismissRequest = { showBreakDialog = false },
            title = { Text("Mola süresi (dk)") },
            text = {
                OutlinedTextField(
                    value = breakMinutesInput,
                    onValueChange = { breakMinutesInput = it },
                    label = { Text("Dakika") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val minutes = breakMinutesInput.toIntOrNull() ?: return@TextButton
                    viewModel.setBreakDuration(minutes)
                    showBreakDialog = false
                }) { Text("Kaydet") }
            },
            dismissButton = {
                TextButton(onClick = { showBreakDialog = false }) { Text("Vazgeç") }
            }
        )
    }
}

private fun formatTime(totalSeconds: Int): String {
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return String.format("%02d:%02d", minutes, seconds)
}
