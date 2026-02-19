package com.leosoft.kendinekoc.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.togetherWith
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.ExperimentalFoundationApi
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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.leosoft.kendinekoc.data.CountdownDataStore
import com.leosoft.kendinekoc.data.CountdownItem
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CounterScreen(
    paddingValues: PaddingValues
) {
    val context = LocalContext.current
    val dataStore = remember { CountdownDataStore(context) }
    val counters by dataStore.countdownsFlow.collectAsState(initial = emptyList())
    val coroutineScope = rememberCoroutineScope()
    var showDialog by remember { mutableStateOf(false) }
    var editItem by remember { mutableStateOf<CountdownItem?>(null) }
    var deleteItem by remember { mutableStateOf<CountdownItem?>(null) }
    var now by remember { mutableStateOf(LocalDateTime.now()) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            now = LocalDateTime.now()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .padding(16.dp)
    ) {
        Button(onClick = { showDialog = true }) {
            Text("Geri Sayım Sayacı Ekle")
        }
        Spacer(modifier = Modifier.height(16.dp))
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(counters, key = { it.id }) { item ->
                var isVisible by remember(item.id) { mutableStateOf(false) }
                LaunchedEffect(item.id) {
                    isVisible = true
                }
                AnimatedVisibility(
                    visible = isVisible,
                    enter = slideInVertically(
                        initialOffsetY = { -it },
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessLow
                        )
                    ) + fadeIn()
                ) {
                    CountdownCard(
                        item = item,
                        now = now,
                        onEdit = { editItem = item },
                        onDelete = { deleteItem = item },
                        modifier = Modifier.animateItemPlacement(
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessLow
                            )
                        )
                    )
                }
            }
        }
    }

    if (showDialog) {
        AddCountdownDialog(
            now = now,
            onDismiss = { showDialog = false },
            onConfirm = { newItem ->
                coroutineScope.launch {
                    dataStore.addCountdown(newItem)
                }
                showDialog = false
            }
        )
    }

    editItem?.let { item ->
        AddCountdownDialog(
            now = now,
            initialItem = item,
            onDismiss = { editItem = null },
            onConfirm = { updatedItem ->
                coroutineScope.launch {
                    dataStore.updateCountdown(updatedItem)
                }
                editItem = null
            }
        )
    }

    deleteItem?.let { item ->
        AlertDialog(
            onDismissRequest = { deleteItem = null },
            title = { Text("Sayaç silinsin mi?") },
            text = { Text("\"${item.name}\" sayacı silinecek. Emin misin?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        coroutineScope.launch {
                            dataStore.deleteCountdown(item.id)
                        }
                        deleteItem = null
                    }
                ) {
                    Text("Sil")
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteItem = null }) {
                    Text("Vazgeç")
                }
            }
        )
    }
}

@Composable
private fun CountdownCard(
    item: CountdownItem,
    now: LocalDateTime,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val targetDateTime = remember(item.targetEpochMillis) {
        Instant.ofEpochMilli(item.targetEpochMillis)
            .atZone(ZoneId.systemDefault())
            .toLocalDateTime()
    }
    val remaining = remember(item, now) {
        val duration = Duration.between(now, targetDateTime)
        val totalSeconds = duration.seconds.coerceAtLeast(0)
        val days = totalSeconds / 86_400
        val hours = (totalSeconds % 86_400) / 3_600
        val minutes = (totalSeconds % 3_600) / 60
        val seconds = totalSeconds % 60
        RemainingTime(days = days, hours = hours, minutes = minutes, seconds = seconds)
    }
    val isExpired = remember(remaining) {
        remaining.days == 0L && remaining.hours == 0L && remaining.minutes == 0L && remaining.seconds == 0L
    }
    val formatter = remember { DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm") }
    Card(
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Text(item.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(
                        "Hedef: ${targetDateTime.format(formatter)}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onEdit) {
                        Icon(imageVector = Icons.Default.Edit, contentDescription = "Düzenle")
                    }
                    IconButton(onClick = onDelete) {
                        Icon(imageVector = Icons.Default.Delete, contentDescription = "Sil")
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text("Kalan Süre", style = MaterialTheme.typography.bodySmall)
            if (isExpired) {
                Text(
                    "Süre doldu",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TimeUnitColumn(
                        value = remaining.days,
                        label = "Gün",
                        modifier = Modifier.weight(1f)
                    )
                    TimeUnitColumn(
                        value = remaining.hours,
                        label = "Saat",
                        modifier = Modifier.weight(1f)
                    )
                    TimeUnitColumn(
                        value = remaining.minutes,
                        label = "Dakika",
                        modifier = Modifier.weight(1f)
                    )
                    TimeUnitColumn(
                        value = remaining.seconds,
                        label = "Saniye",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

private data class RemainingTime(
    val days: Long,
    val hours: Long,
    val minutes: Long,
    val seconds: Long
)

@Composable
private fun TimeUnitColumn(
    value: Long,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AnimatedContent(
            targetState = value,
            transitionSpec = {
                (scaleIn(initialScale = 0.92f) + fadeIn()) togetherWith
                    (scaleOut(targetScale = 1.06f) + fadeOut())
            },
            label = "countdown-unit"
        ) { animatedValue ->
            Text(
                animatedValue.toString().padStart(2, '0'),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Text(label, style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
private fun AddCountdownDialog(
    now: LocalDateTime,
    initialItem: CountdownItem? = null,
    onDismiss: () -> Unit,
    onConfirm: (CountdownItem) -> Unit
) {
    val context = LocalContext.current
    val initialDateTime = remember(initialItem) {
        initialItem?.let {
            Instant.ofEpochMilli(it.targetEpochMillis)
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime()
        }
    }
    var name by remember { mutableStateOf(initialItem?.name.orEmpty()) }
    var selectedDate by remember { mutableStateOf(initialDateTime?.toLocalDate()) }
    var selectedTime by remember { mutableStateOf(initialDateTime?.toLocalTime()) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val dateFormatter = remember { DateTimeFormatter.ofPattern("dd.MM.yyyy") }
    val timeFormatter = remember { DateTimeFormatter.ofPattern("HH:mm") }

    val targetDateTime = remember(selectedDate, selectedTime) {
        if (selectedDate != null && selectedTime != null) {
            LocalDateTime.of(selectedDate, selectedTime)
        } else {
            null
        }
    }

    val isValid = name.isNotBlank() && targetDateTime != null && targetDateTime.isAfter(now)

    fun validateSelection() {
        errorMessage = if (targetDateTime != null && !targetDateTime.isAfter(LocalDateTime.now())) {
            "Geçmiş bir tarih seçilemez."
        } else {
            null
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Yeni Geri Sayım") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Sayaç İsmi") },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(onClick = {
                        val currentDate = selectedDate ?: now.toLocalDate()
                        DatePickerDialog(
                            context,
                            { _, year, month, dayOfMonth ->
                                selectedDate = LocalDate.of(year, month + 1, dayOfMonth)
                                validateSelection()
                            },
                            currentDate.year,
                            currentDate.monthValue - 1,
                            currentDate.dayOfMonth
                        ).apply {
                            datePicker.minDate = System.currentTimeMillis()
                        }.show()
                    }) {
                        Text("Tarih Seç")
                    }
                    Text(
                        selectedDate?.format(dateFormatter) ?: "Tarih seçilmedi",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(onClick = {
                        val currentTime = selectedTime ?: now.toLocalTime()
                        TimePickerDialog(
                            context,
                            { _, hourOfDay, minute ->
                                selectedTime = LocalTime.of(hourOfDay, minute)
                                validateSelection()
                            },
                            currentTime.hour,
                            currentTime.minute,
                            true
                        ).show()
                    }) {
                        Text("Saat Seç")
                    }
                    Text(
                        selectedTime?.format(timeFormatter) ?: "Saat seçilmedi",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                if (errorMessage != null) {
                    Text(errorMessage ?: "", color = Color.Red, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val target = targetDateTime ?: return@TextButton
                    val epochMillis = target.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
                    val item = if (initialItem == null) {
                        CountdownItem(
                            name = name.trim(),
                            targetEpochMillis = epochMillis
                        )
                    } else {
                        CountdownItem(
                            id = initialItem.id,
                            name = name.trim(),
                            targetEpochMillis = epochMillis
                        )
                    }
                    onConfirm(item)
                },
                enabled = isValid
            ) {
                Text(if (initialItem == null) "Ekle" else "Kaydet")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("İptal")
            }
        }
    )
}
