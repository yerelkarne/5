package com.leosoft.kendinekoc.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.leosoft.kendinekoc.data.DailyGoal
import com.leosoft.kendinekoc.data.Lesson
import com.leosoft.kendinekoc.data.Book
import com.leosoft.kendinekoc.data.QuestionLog
import com.leosoft.kendinekoc.data.ReadingLog
import com.leosoft.kendinekoc.ui.viewmodels.RecordViewModel
import com.leosoft.kendinekoc.util.DateUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecordScreen(paddingValues: PaddingValues, viewModel: RecordViewModel = hiltViewModel()) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val lessons by viewModel.lessons.collectAsState()
    val books by viewModel.books.collectAsState()
    val questionLogs by viewModel.questionLogs.collectAsState()
    val readingLogs by viewModel.readingLogs.collectAsState()
    val dailyGoal by viewModel.dailyGoal.collectAsState()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .padding(16.dp)
    ) {
        TabRow(selectedTabIndex = selectedTab) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Soru") })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Kitap") })
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Hedef") })
        }
        when (selectedTab) {
            0 -> QuestionLogForm(
                lessons = lessons,
                logs = questionLogs,
                onAddLesson = viewModel::addLesson,
                onUpdateLesson = viewModel::updateLesson,
                onDeleteLesson = viewModel::deleteLesson,
                onSave = viewModel::saveQuestionLog,
                onDelete = viewModel::deleteQuestionLog
            )
            1 -> ReadingLogForm(
                books = books,
                logs = readingLogs,
                onAddBook = viewModel::addBook,
                onUpdateBook = viewModel::updateBook,
                onDeleteBook = viewModel::deleteBook,
                onSave = viewModel::saveReadingLog,
                onDelete = viewModel::deleteReadingLog
            )
            2 -> DailyGoalForm(
                goal = dailyGoal,
                onSave = viewModel::saveDailyGoal,
                onDelete = viewModel::deleteDailyGoal
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QuestionLogForm(
    lessons: List<Lesson>,
    logs: List<QuestionLog>,
    onAddLesson: (String) -> Unit,
    onUpdateLesson: (Long, String, Long) -> Unit,
    onDeleteLesson: (Long) -> Unit,
    onSave: (QuestionLog) -> Unit,
    onDelete: (Long) -> Unit
) {
    var lessonName by remember { mutableStateOf("") }
    var selectedLessonId by remember { mutableLongStateOf(lessons.firstOrNull()?.id ?: 0L) }
    var selectedLessonName by remember { mutableStateOf(lessons.firstOrNull()?.name ?: "") }
    var lessonExpanded by remember { mutableStateOf(false) }
    var showLessonDialog by remember { mutableStateOf(false) }
    var showLessonListDialog by remember { mutableStateOf(false) }
    var lessonAction by remember { mutableStateOf<Lesson?>(null) }
    var pendingDeleteLesson by remember { mutableStateOf<Lesson?>(null) }
    var editingLessonId by remember { mutableLongStateOf(0L) }
    var editingLessonCreatedAt by remember { mutableLongStateOf(0L) }
    var showLogDialog by remember { mutableStateOf(false) }
    var total by remember { mutableStateOf("") }
    var correct by remember { mutableStateOf("") }
    var wrong by remember { mutableStateOf("") }
    var blank by remember { mutableStateOf("") }
    var editingId by remember { mutableLongStateOf(0L) }
    var actionLog by remember { mutableStateOf<QuestionLog?>(null) }
    var pendingDeleteLog by remember { mutableStateOf<QuestionLog?>(null) }
    val today = DateUtils.todayString()

    LaunchedEffect(lessons) {
        if (lessons.isNotEmpty()) {
            if (selectedLessonId == 0L) {
                selectedLessonId = lessons.first().id
            }
            selectedLessonName = lessons.firstOrNull { it.id == selectedLessonId }?.name
                ?: lessons.first().name
        }
    }

    val lessonNameById = remember(lessons) { lessons.associate { it.id to it.name } }
    val logsByDate = remember(logs) { logs.sortedWith(compareByDescending<QuestionLog> { it.date }.thenByDescending { it.createdAt }) }
    val groupedLogs = remember(logsByDate) { logsByDate.groupBy { it.date } }

    LazyColumn(modifier = Modifier.padding(top = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(onClick = { showLessonListDialog = true }) { Text("Dersler") }
                Button(onClick = {
                    showLogDialog = true
                    editingId = 0L
                    total = ""
                    correct = ""
                    wrong = ""
                    blank = ""
                }) { Text("Soru kaydı ekle") }
            }
        }
        item {
            Text("Geçmiş kayıtlar", style = MaterialTheme.typography.titleMedium)
            if (logsByDate.isEmpty()) {
                Text("Henüz soru kaydı yok.")
            }
        }
        groupedLogs.forEach { (date, entries) ->
            item {
                Text(date, style = MaterialTheme.typography.titleMedium)
            }
            items(entries.size) { index ->
                val log = entries[index]
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 40.dp)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        val lessonNameText = lessonNameById[log.lessonId] ?: "Ders"
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "$lessonNameText • ${log.total} soru",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                "D: ${log.correct} Y: ${log.wrong} B: ${log.blank ?: 0}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        IconButton(onClick = { actionLog = log }) {
                            Icon(imageVector = Icons.Default.Edit, contentDescription = "Düzenle/Sil")
                        }
                    }
                }
            }
        }
    }

    actionLog?.let { log ->
        AlertDialog(
            onDismissRequest = { actionLog = null },
            title = { Text("Soru kaydı") },
            text = { Text("Bu kaydı düzenlemek veya silmek ister misiniz?") },
            confirmButton = {
                Button(onClick = {
                    total = log.total.toString()
                    correct = log.correct.toString()
                    wrong = log.wrong.toString()
                    blank = log.blank?.toString() ?: ""
                    editingId = log.id
                    selectedLessonId = log.lessonId
                    selectedLessonName = lessonNameById[log.lessonId] ?: ""
                    showLogDialog = true
                    actionLog = null
                }) { Text("Düzenle") }
            },
            dismissButton = {
                Button(onClick = {
                    actionLog = null
                    pendingDeleteLog = log
                }) { Text("Sil") }
            }
        )
    }

    pendingDeleteLog?.let { log ->
        AlertDialog(
            onDismissRequest = { pendingDeleteLog = null },
            title = { Text("Silinsin mi?") },
            text = { Text("Bu soru kaydı silinecek. Emin misiniz?") },
            confirmButton = {
                Button(onClick = {
                    onDelete(log.id)
                    pendingDeleteLog = null
                }) { Text("Evet") }
            },
            dismissButton = {
                Button(onClick = { pendingDeleteLog = null }) { Text("Hayır") }
            }
        )
    }

    if (showLessonListDialog) {
        AlertDialog(
            onDismissRequest = { showLessonListDialog = false },
            title = { Text("Dersler") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (lessons.isEmpty()) {
                        Text("Henüz ders yok.")
                    } else {
                        lessons.forEach { lesson ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 40.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(lesson.name, style = MaterialTheme.typography.bodyMedium)
                                    Text(
                                        DateUtils.formatEpochMillis(lesson.createdAt),
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                                IconButton(onClick = { lessonAction = lesson }) {
                                    Icon(imageVector = Icons.Default.Edit, contentDescription = "Düzenle/Sil")
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    editingLessonId = 0L
                    editingLessonCreatedAt = 0L
                    lessonName = ""
                    showLessonDialog = true
                }) { Text("Yeni ders ekle") }
            },
            dismissButton = {
                Button(onClick = { showLessonListDialog = false }) { Text("Kapat") }
            }
        )
    }

    lessonAction?.let { lesson ->
        AlertDialog(
            onDismissRequest = { lessonAction = null },
            title = { Text("Ders") },
            text = { Text("Bu dersi düzenlemek veya silmek ister misiniz?") },
            confirmButton = {
                Button(onClick = {
                    editingLessonId = lesson.id
                    editingLessonCreatedAt = lesson.createdAt
                    lessonName = lesson.name
                    showLessonDialog = true
                    lessonAction = null
                }) { Text("Düzenle") }
            },
            dismissButton = {
                Button(onClick = {
                    lessonAction = null
                    pendingDeleteLesson = lesson
                }) { Text("Sil") }
            }
        )
    }

    pendingDeleteLesson?.let { lesson ->
        AlertDialog(
            onDismissRequest = { pendingDeleteLesson = null },
            title = { Text("Silinsin mi?") },
            text = { Text("Bu ders silinecek. Emin misiniz?") },
            confirmButton = {
                Button(onClick = {
                    onDeleteLesson(lesson.id)
                    pendingDeleteLesson = null
                }) { Text("Evet") }
            },
            dismissButton = {
                Button(onClick = { pendingDeleteLesson = null }) { Text("Hayır") }
            }
        )
    }

    if (showLessonDialog) {
        AlertDialog(
            onDismissRequest = { showLessonDialog = false },
            title = { Text(if (editingLessonId == 0L) "Ders ekle" else "Dersi düzenle") },
            text = {
                OutlinedTextField(
                    value = lessonName,
                    onValueChange = { lessonName = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Ders adı") }
                )
            },
            confirmButton = {
                Button(onClick = {
                    if (lessonName.isNotBlank()) {
                        if (editingLessonId == 0L) {
                            onAddLesson(lessonName)
                        } else {
                            onUpdateLesson(editingLessonId, lessonName, editingLessonCreatedAt)
                        }
                        lessonName = ""
                        editingLessonId = 0L
                        editingLessonCreatedAt = 0L
                        showLessonDialog = false
                    }
                }) { Text("Kaydet") }
            },
            dismissButton = {
                Button(onClick = {
                    editingLessonId = 0L
                    editingLessonCreatedAt = 0L
                    showLessonDialog = false
                }) { Text("Vazgeç") }
            }
        )
    }

    if (showLogDialog) {
        AlertDialog(
            onDismissRequest = { showLogDialog = false },
            title = { Text(if (editingId == 0L) "Soru kaydı ekle" else "Soru kaydını düzenle") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (lessons.isEmpty()) {
                        Text("Soru kaydı için önce ders ekleyin.")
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
                                modifier = Modifier.fillMaxWidth().menuAnchor()
                            )
                            ExposedDropdownMenu(
                                expanded = lessonExpanded,
                                onDismissRequest = { lessonExpanded = false }
                            ) {
                                lessons.forEach { lesson ->
                                    DropdownMenuItem(
                                        text = { Text(lesson.name) },
                                        onClick = {
                                            selectedLessonId = lesson.id
                                            selectedLessonName = lesson.name
                                            lessonExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                    OutlinedTextField(value = total, onValueChange = { total = it }, label = { Text("Toplam") })
                    OutlinedTextField(value = correct, onValueChange = { correct = it }, label = { Text("Doğru") })
                    OutlinedTextField(value = wrong, onValueChange = { wrong = it }, label = { Text("Yanlış") })
                    OutlinedTextField(value = blank, onValueChange = { blank = it }, label = { Text("Boş") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    val lessonId = selectedLessonId.takeIf { it != 0L } ?: return@Button
                    val log = QuestionLog(
                        id = editingId,
                        date = today,
                        lessonId = lessonId,
                        topicId = null,
                        total = total.toIntOrNull() ?: 0,
                        correct = correct.toIntOrNull() ?: 0,
                        wrong = wrong.toIntOrNull() ?: 0,
                        blank = blank.toIntOrNull(),
                        createdAt = System.currentTimeMillis()
                    )
                    onSave(log)
                    total = ""
                    correct = ""
                    wrong = ""
                    blank = ""
                    editingId = 0L
                    showLogDialog = false
                }) { Text(if (editingId == 0L) "Kaydet" else "Güncelle") }
            },
            dismissButton = {
                Button(onClick = { showLogDialog = false }) { Text("Vazgeç") }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReadingLogForm(
    books: List<Book>,
    logs: List<ReadingLog>,
    onAddBook: (String) -> Unit,
    onUpdateBook: (Long, String, String?, Int?) -> Unit,
    onDeleteBook: (Long) -> Unit,
    onSave: (ReadingLog) -> Unit,
    onDelete: (Long) -> Unit
) {
    var bookTitle by remember { mutableStateOf("") }
    var selectedBookId by remember { mutableLongStateOf(books.firstOrNull()?.id ?: 0L) }
    var selectedBookTitle by remember { mutableStateOf(books.firstOrNull()?.title ?: "") }
    var bookExpanded by remember { mutableStateOf(false) }
    var showBookListDialog by remember { mutableStateOf(false) }
    var showBookDialog by remember { mutableStateOf(false) }
    var showLogDialog by remember { mutableStateOf(false) }
    var bookAction by remember { mutableStateOf<Book?>(null) }
    var pendingDeleteBook by remember { mutableStateOf<Book?>(null) }
    var actionLog by remember { mutableStateOf<ReadingLog?>(null) }
    var pendingDeleteLog by remember { mutableStateOf<ReadingLog?>(null) }
    var editingBookId by remember { mutableLongStateOf(0L) }
    var pages by remember { mutableStateOf("") }
    var editingId by remember { mutableLongStateOf(0L) }
    val today = DateUtils.todayString()

    LaunchedEffect(books) {
        if (books.isNotEmpty()) {
            if (selectedBookId == 0L) {
                selectedBookId = books.first().id
            }
            selectedBookTitle = books.firstOrNull { it.id == selectedBookId }?.title
                ?: books.first().title
        }
    }

    val bookTitleById = remember(books) { books.associate { it.id to it.title } }
    val logsByDate = remember(logs) { logs.sortedWith(compareByDescending<ReadingLog> { it.date }.thenByDescending { it.createdAt }) }
    val groupedLogs = remember(logsByDate) { logsByDate.groupBy { it.date } }

    LazyColumn(modifier = Modifier.padding(top = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(onClick = { showBookListDialog = true }) { Text("Kitaplarım") }
                Button(onClick = {
                    showLogDialog = true
                    editingId = 0L
                    pages = ""
                }) { Text("Kaç sayfa okudum") }
            }
        }
        item {
            Text("Okuma kayıtları", style = MaterialTheme.typography.titleMedium)
            if (logsByDate.isEmpty()) {
                Text("Henüz okuma kaydı yok.")
            }
        }
        groupedLogs.forEach { (date, entries) ->
            item { Text(date, style = MaterialTheme.typography.titleMedium) }
            items(entries.size) { index ->
                val log = entries[index]
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 40.dp)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        val bookNameText = bookTitleById[log.bookId] ?: "Kitap"
                        Column(modifier = Modifier.weight(1f)) {
                            Text("$bookNameText • ${log.pages} sayfa", style = MaterialTheme.typography.bodyMedium)
                        }
                        IconButton(onClick = { actionLog = log }) {
                            Icon(imageVector = Icons.Default.Edit, contentDescription = "Düzenle/Sil")
                        }
                    }
                }
            }
        }
    }

    actionLog?.let { log ->
        AlertDialog(
            onDismissRequest = { actionLog = null },
            title = { Text("Okuma kaydı") },
            text = { Text("Bu kaydı düzenlemek veya silmek ister misiniz?") },
            confirmButton = {
                Button(onClick = {
                    pages = log.pages.toString()
                    editingId = log.id
                    selectedBookId = log.bookId
                    selectedBookTitle = bookTitleById[log.bookId] ?: ""
                    showLogDialog = true
                    actionLog = null
                }) { Text("Düzenle") }
            },
            dismissButton = {
                Button(onClick = {
                    actionLog = null
                    pendingDeleteLog = log
                }) { Text("Sil") }
            }
        )
    }

    pendingDeleteLog?.let { log ->
        AlertDialog(
            onDismissRequest = { pendingDeleteLog = null },
            title = { Text("Silinsin mi?") },
            text = { Text("Bu okuma kaydı silinecek. Emin misiniz?") },
            confirmButton = {
                Button(onClick = {
                    onDelete(log.id)
                    pendingDeleteLog = null
                }) { Text("Evet") }
            },
            dismissButton = {
                Button(onClick = { pendingDeleteLog = null }) { Text("Hayır") }
            }
        )
    }

    if (showBookListDialog) {
        AlertDialog(
            onDismissRequest = { showBookListDialog = false },
            title = { Text("Kitaplarım") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (books.isEmpty()) {
                        Text("Henüz kitap yok.")
                    } else {
                        books.forEach { book ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 40.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(book.title, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                                IconButton(onClick = { bookAction = book }) {
                                    Icon(imageVector = Icons.Default.Edit, contentDescription = "Düzenle/Sil")
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    editingBookId = 0L
                    bookTitle = ""
                    showBookDialog = true
                }) { Text("Yeni kitap ekle") }
            },
            dismissButton = {
                Button(onClick = { showBookListDialog = false }) { Text("Kapat") }
            }
        )
    }

    bookAction?.let { book ->
        AlertDialog(
            onDismissRequest = { bookAction = null },
            title = { Text("Kitap") },
            text = { Text("Bu kitabı düzenlemek veya silmek ister misiniz?") },
            confirmButton = {
                Button(onClick = {
                    editingBookId = book.id
                    bookTitle = book.title
                    showBookDialog = true
                    bookAction = null
                }) { Text("Düzenle") }
            },
            dismissButton = {
                Button(onClick = {
                    bookAction = null
                    pendingDeleteBook = book
                }) { Text("Sil") }
            }
        )
    }

    pendingDeleteBook?.let { book ->
        AlertDialog(
            onDismissRequest = { pendingDeleteBook = null },
            title = { Text("Silinsin mi?") },
            text = { Text("Bu kitap silinecek. Emin misiniz?") },
            confirmButton = {
                Button(onClick = {
                    onDeleteBook(book.id)
                    pendingDeleteBook = null
                }) { Text("Evet") }
            },
            dismissButton = {
                Button(onClick = { pendingDeleteBook = null }) { Text("Hayır") }
            }
        )
    }

    if (showBookDialog) {
        AlertDialog(
            onDismissRequest = { showBookDialog = false },
            title = { Text(if (editingBookId == 0L) "Kitap ekle" else "Kitabı düzenle") },
            text = {
                OutlinedTextField(
                    value = bookTitle,
                    onValueChange = { bookTitle = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Kitap adı") }
                )
            },
            confirmButton = {
                Button(onClick = {
                    if (bookTitle.isNotBlank()) {
                        if (editingBookId == 0L) {
                            onAddBook(bookTitle)
                        } else {
                            onUpdateBook(editingBookId, bookTitle, null, null)
                        }
                        bookTitle = ""
                        editingBookId = 0L
                        showBookDialog = false
                    }
                }) { Text("Kaydet") }
            },
            dismissButton = {
                Button(onClick = {
                    editingBookId = 0L
                    showBookDialog = false
                }) { Text("Vazgeç") }
            }
        )
    }

    if (showLogDialog) {
        AlertDialog(
            onDismissRequest = { showLogDialog = false },
            title = { Text(if (editingId == 0L) "Kaç sayfa okudum" else "Okuma kaydını düzenle") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (books.isEmpty()) {
                        Text("Okuma kaydı için önce kitap ekleyin.")
                    } else {
                        ExposedDropdownMenuBox(
                            expanded = bookExpanded,
                            onExpandedChange = { bookExpanded = !bookExpanded }
                        ) {
                            OutlinedTextField(
                                value = selectedBookTitle,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Kitap seç") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = bookExpanded) },
                                modifier = Modifier.fillMaxWidth().menuAnchor()
                            )
                            ExposedDropdownMenu(
                                expanded = bookExpanded,
                                onDismissRequest = { bookExpanded = false }
                            ) {
                                books.forEach { book ->
                                    DropdownMenuItem(
                                        text = { Text(book.title) },
                                        onClick = {
                                            selectedBookId = book.id
                                            selectedBookTitle = book.title
                                            bookExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                    OutlinedTextField(value = pages, onValueChange = { pages = it }, label = { Text("Sayfa") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    val bookId = selectedBookId.takeIf { it != 0L } ?: return@Button
                    val log = ReadingLog(
                        id = editingId,
                        date = today,
                        bookId = bookId,
                        pages = pages.toIntOrNull() ?: 0,
                        createdAt = System.currentTimeMillis()
                    )
                    onSave(log)
                    pages = ""
                    editingId = 0L
                    showLogDialog = false
                }) { Text(if (editingId == 0L) "Kaydet" else "Güncelle") }
            },
            dismissButton = {
                Button(onClick = { showLogDialog = false }) { Text("Vazgeç") }
            }
        )
    }
}

@Composable
private fun DailyGoalForm(
    goal: DailyGoal?,
    onSave: (DailyGoal) -> Unit,
    onDelete: (Long) -> Unit
) {
    var questions by remember { mutableStateOf("") }
    var pages by remember { mutableStateOf("") }
    var minutes by remember { mutableStateOf("") }
    var editingId by remember { mutableLongStateOf(0L) }
    val today = DateUtils.todayString()

    LaunchedEffect(goal) {
        if (goal != null) {
            questions = goal.goalQuestions.toString()
            pages = goal.goalPages.toString()
            minutes = goal.goalPomodoroMinutes.toString()
            editingId = goal.id
        }
    }

    Column(modifier = Modifier.padding(top = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Günlük hedef belirle", style = MaterialTheme.typography.titleMedium)
        OutlinedTextField(value = questions, onValueChange = { questions = it }, label = { Text("Soru") })
        OutlinedTextField(value = pages, onValueChange = { pages = it }, label = { Text("Sayfa") })
        OutlinedTextField(value = minutes, onValueChange = { minutes = it }, label = { Text("Pomodoro dakika") })
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                val goal = DailyGoal(
                    id = editingId,
                    date = today,
                    goalQuestions = questions.toIntOrNull() ?: 0,
                    goalPages = pages.toIntOrNull() ?: 0,
                    goalPomodoroMinutes = minutes.toIntOrNull() ?: 0
                )
                onSave(goal)
                editingId = goal.id
            }) { Text(if (editingId == 0L) "Kaydet" else "Güncelle") }
            Button(onClick = {
                if (editingId != 0L) {
                    onDelete(editingId)
                    editingId = 0L
                    questions = ""
                    pages = ""
                    minutes = ""
                }
            }) { Text("Sil") }
        }
    }
}
