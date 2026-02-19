package com.leosoft.kendinekoc.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.leosoft.kendinekoc.data.Homework
import com.leosoft.kendinekoc.ui.viewmodels.RecordViewModel
import com.leosoft.kendinekoc.util.DateUtils

@Composable
fun HomeworkScreen(paddingValues: PaddingValues, viewModel: RecordViewModel = hiltViewModel()) {
    val lessons by viewModel.lessons.collectAsState()
    val homework by viewModel.homework.collectAsState()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .padding(16.dp)
    ) {
        HomeworkForm(
            lessons = lessons.map { it.name to it.id },
            homework = homework,
            onSave = viewModel::saveHomework,
            onDelete = viewModel::deleteHomework,
            modifier = Modifier.padding(top = 16.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeworkForm(
    lessons: List<Pair<String, Long>>,
    homework: List<Homework>,
    onSave: (Homework) -> Unit,
    onDelete: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedLessonId by remember { mutableLongStateOf(lessons.firstOrNull()?.second ?: 0L) }
    var selectedLessonName by remember { mutableStateOf(lessons.firstOrNull()?.first ?: "") }
    var lessonExpanded by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("") }
    var detail by remember { mutableStateOf("") }
    var dueDate by remember { mutableStateOf(DateUtils.todayString()) }
    val datePickerState = rememberDatePickerState()
    var showDatePicker by remember { mutableStateOf(false) }
    val statusOptions = listOf("Yapıldı", "Yapılmadı")
    val priorityOptions = listOf("Az", "Orta", "Yüksek")
    var status by remember { mutableStateOf("Yapılmadı") }
    var statusExpanded by remember { mutableStateOf(false) }
    var priority by remember { mutableStateOf("Orta") }
    var priorityExpanded by remember { mutableStateOf(false) }
    var editingId by remember { mutableLongStateOf(0L) }
    var showHomeworkDialog by remember { mutableStateOf(false) }
    var actionHomework by remember { mutableStateOf<Homework?>(null) }
    var pendingDeleteHomework by remember { mutableStateOf<Homework?>(null) }

    LaunchedEffect(lessons) {
        if (lessons.isNotEmpty()) {
            if (selectedLessonId == 0L) {
                selectedLessonId = lessons.first().second
            }
            selectedLessonName = lessons.firstOrNull { it.second == selectedLessonId }?.first
                ?: lessons.first().first
        }
    }

    LazyColumn(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Button(onClick = {
                showHomeworkDialog = true
                editingId = 0L
                title = ""
                detail = ""
                dueDate = DateUtils.todayString()
                status = "Yapılmadı"
                priority = "Orta"
            }) { Text("Ödev ekle") }
        }
        item {
            Text("Ödevler", style = MaterialTheme.typography.titleMedium)
            if (homework.isEmpty()) {
                Text("Henüz ödev yok.")
            }
        }
        items(homework.size) { index ->
            val item = homework[index]
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 40.dp)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(item.title, style = MaterialTheme.typography.bodyMedium)
                        Text(
                            "Teslim: ${item.dueDate ?: "-"} • ${item.status}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    IconButton(onClick = { actionHomework = item }) {
                        Icon(imageVector = Icons.Default.Edit, contentDescription = "Düzenle/Sil")
                    }
                }
            }
        }
    }

    actionHomework?.let { item ->
        AlertDialog(
            onDismissRequest = { actionHomework = null },
            title = { Text("Ödev") },
            text = { Text("Bu ödevi düzenlemek veya silmek ister misiniz?") },
            confirmButton = {
                Button(onClick = {
                    selectedLessonId = item.lessonId
                    title = item.title
                    detail = item.detail
                    dueDate = item.dueDate ?: DateUtils.todayString()
                    status = item.status
                    priority = item.priority
                    editingId = item.id
                    showHomeworkDialog = true
                    actionHomework = null
                }) { Text("Düzenle") }
            },
            dismissButton = {
                Button(onClick = {
                    actionHomework = null
                    pendingDeleteHomework = item
                }) { Text("Sil") }
            }
        )
    }

    pendingDeleteHomework?.let { item ->
        AlertDialog(
            onDismissRequest = { pendingDeleteHomework = null },
            title = { Text("Silinsin mi?") },
            text = { Text("Bu ödev silinecek. Emin misiniz?") },
            confirmButton = {
                Button(onClick = {
                    onDelete(item.id)
                    pendingDeleteHomework = null
                }) { Text("Evet") }
            },
            dismissButton = {
                Button(onClick = { pendingDeleteHomework = null }) { Text("Hayır") }
            }
        )
    }

    if (showHomeworkDialog) {
        AlertDialog(
            onDismissRequest = { showHomeworkDialog = false },
            title = { Text(if (editingId == 0L) "Ödev ekle" else "Ödevi düzenle") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (lessons.isEmpty()) {
                        Text("Ödev eklemek için önce ders ekleyin.")
                    } else {
                        ExposedDropdownMenuBox(
                            expanded = lessonExpanded,
                            onExpandedChange = { lessonExpanded = !lessonExpanded }
                        ) {
                            OutlinedTextField(
                                value = selectedLessonName,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Ders seç") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = lessonExpanded) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor()
                            )
                            ExposedDropdownMenu(
                                expanded = lessonExpanded,
                                onDismissRequest = { lessonExpanded = false }
                            ) {
                                lessons.forEach { (name, id) ->
                                    DropdownMenuItem(
                                        text = { Text(name) },
                                        onClick = {
                                            selectedLessonId = id
                                            selectedLessonName = name
                                            lessonExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Başlık") })
                    OutlinedTextField(value = detail, onValueChange = { detail = it }, label = { Text("Detay") })
                    OutlinedTextField(
                        value = dueDate,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Teslim tarihi") },
                        trailingIcon = {
                            IconButton(onClick = { showDatePicker = true }) {
                                Icon(imageVector = Icons.Default.Edit, contentDescription = "Tarih seç")
                            }
                        }
                    )
                    ExposedDropdownMenuBox(
                        expanded = statusExpanded,
                        onExpandedChange = { statusExpanded = !statusExpanded }
                    ) {
                        OutlinedTextField(
                            value = status,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Durum") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = statusExpanded) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = statusExpanded,
                            onDismissRequest = { statusExpanded = false }
                        ) {
                            statusOptions.forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(option) },
                                    onClick = {
                                        status = option
                                        statusExpanded = false
                                    }
                                )
                            }
                        }
                    }
                    ExposedDropdownMenuBox(
                        expanded = priorityExpanded,
                        onExpandedChange = { priorityExpanded = !priorityExpanded }
                    ) {
                        OutlinedTextField(
                            value = priority,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Öncelik") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = priorityExpanded) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = priorityExpanded,
                            onDismissRequest = { priorityExpanded = false }
                        ) {
                            priorityOptions.forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(option) },
                                    onClick = {
                                        priority = option
                                        priorityExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val lessonId = selectedLessonId.takeIf { it != 0L } ?: return@Button
                    val item = Homework(
                        id = editingId,
                        lessonId = lessonId,
                        topicId = null,
                        title = title,
                        detail = detail,
                        dueDate = dueDate,
                        status = status,
                        priority = priority,
                        createdAt = System.currentTimeMillis()
                    )
                    onSave(item)
                    title = ""
                    detail = ""
                    dueDate = DateUtils.todayString()
                    status = "Yapılmadı"
                    priority = "Orta"
                    editingId = 0L
                    showHomeworkDialog = false
                }) { Text(if (editingId == 0L) "Kaydet" else "Güncelle") }
            },
            dismissButton = {
                Button(onClick = { showHomeworkDialog = false }) { Text("Vazgeç") }
            }
        )
    }

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                Button(onClick = {
                    datePickerState.selectedDateMillis?.let { selectedMillis ->
                        dueDate = DateUtils.formatEpochMillis(selectedMillis)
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
