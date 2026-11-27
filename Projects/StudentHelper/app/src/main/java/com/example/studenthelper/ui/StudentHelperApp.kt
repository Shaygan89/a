package com.example.studenthelper.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.runtime.CompositionLocalProvider
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.studenthelper.data.StudyTask
import com.example.studenthelper.data.StudySubject
import com.example.studenthelper.data.SubjectEntry
import com.example.studenthelper.data.TaskStorage
import com.example.studenthelper.data.TaskType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.util.UUID

private enum class AppPage { HOME, TASKS, SUBJECTS, SUBJECT_DETAIL, SETTINGS }

@Composable
fun StudentHelperApp() {
    val context = LocalContext.current
    val storage = remember(context) { TaskStorage(context.applicationContext) }
    val fa = true
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    var page by rememberSaveable { mutableStateOf(AppPage.HOME) }
    var filter by rememberSaveable { mutableStateOf("ALL") }
    var showAdd by rememberSaveable { mutableStateOf(false) }
    var showSubjectEditor by rememberSaveable { mutableStateOf(false) }
    var subjectBeingEdited by remember { mutableStateOf<StudySubject?>(null) }
    var subjectBeingDeleted by remember { mutableStateOf<StudySubject?>(null) }
    var selectedSubjectId by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedSubject by remember { mutableStateOf<StudySubject?>(null) }
    var showSubjectEntryEditor by rememberSaveable { mutableStateOf(false) }
    var rename by remember { mutableStateOf<StudyTask?>(null) }
    var delete by remember { mutableStateOf<StudyTask?>(null) }
    BackHandler(enabled = page == AppPage.SUBJECT_DETAIL) { page = AppPage.SUBJECTS }

    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri: Uri? ->
        if (uri != null) scope.launch {
            runCatching {
                val json = withContext(Dispatchers.IO) { storage.exportBackup() }
                withContext(Dispatchers.IO) { context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { it.write(json) } ?: error("Unable to open file") }
            }.onSuccess { snackbar.showSnackbar(text("Export complete", "خروجی با موفقیت ذخیره شد", fa)) }
                .onFailure { snackbar.showSnackbar(text("Export failed", "ذخیرهٔ خروجی ناموفق بود", fa)) }
        }
    }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) scope.launch {
            runCatching {
                val json = withContext(Dispatchers.IO) { context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() } ?: error("Unable to read file") }
                withContext(Dispatchers.IO) { storage.importBackup(json) }
            }.onSuccess { snackbar.showSnackbar(text("Import complete", "داده‌ها با موفقیت وارد شدند", fa)) }
                .onFailure { snackbar.showSnackbar(text("Import failed: invalid file", "ورود ناموفق بود؛ فایل معتبر نیست", fa)) }
        }
    }

    CompositionLocalProvider(
        LocalPersian provides fa,
        LocalLayoutDirection provides LayoutDirection.Rtl
    ) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(snackbar) },
            floatingActionButton = {
                when (page) {
                    AppPage.TASKS -> ExtendedFloatingActionButton(
                        onClick = { showAdd = true },
                        icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                        text = { Text("افزودن کار") }
                    )
                    AppPage.SUBJECTS -> ExtendedFloatingActionButton(
                        onClick = { subjectBeingEdited = null; showSubjectEditor = true },
                        icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                        text = { Text("افزودن درس") }
                    )
                    AppPage.SUBJECT_DETAIL -> {
                        val palette = subjectPaletteColors(selectedSubject?.paletteId ?: "terracotta")
                        ExtendedFloatingActionButton(
                            onClick = { showSubjectEntryEditor = true },
                            icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                            text = { Text("ثبت نمره یا امتیاز") },
                            containerColor = palette.primary,
                            contentColor = palette.onPrimary
                        )
                    }
                    else -> Unit
                }
            },
            bottomBar = {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    NavigationBar {
                        NavigationBarItem(page == AppPage.HOME, { page = AppPage.HOME }, icon = { Icon(Icons.Outlined.Home, null) }, label = { Text("خانه") })
                        NavigationBarItem(page == AppPage.TASKS, { page = AppPage.TASKS }, icon = { Icon(Icons.Outlined.Checklist, null) }, label = { Text("کارها") })
                        NavigationBarItem(
                            page == AppPage.SUBJECTS || page == AppPage.SUBJECT_DETAIL,
                            { page = AppPage.SUBJECTS },
                            icon = { Icon(Icons.Outlined.School, null) },
                            label = { Text("درس‌ها") }
                        )
                        NavigationBarItem(page == AppPage.SETTINGS, { page = AppPage.SETTINGS }, icon = { Icon(Icons.Outlined.Settings, null) }, label = { Text("تنظیمات") })
                    }
                }
            }
        ) { padding ->
            AnimatedContent(
                targetState = page,
                modifier = Modifier.fillMaxSize().padding(padding),
                transitionSpec = {
                    (fadeIn() + slideInHorizontally { if (targetState.ordinal > initialState.ordinal) it / 5 else -it / 5 }) togetherWith
                        (fadeOut() + slideOutHorizontally { if (targetState.ordinal > initialState.ordinal) -it / 5 else it / 5 })
                },
                label = "pageTransition"
            ) { target ->
                when (target) {
                    AppPage.HOME -> HomePage(
                        storage = storage,
                        onComplete = { task -> scope.launch { storage.setCompleted(task.id, !task.isCompleted) } },
                        onRename = { rename = it },
                        onDelete = { delete = it }
                    )
                    AppPage.TASKS -> TasksPage(
                        storage = storage, filter = filter, onFilter = { filter = it },
                        onComplete = { task -> scope.launch { storage.setCompleted(task.id, !task.isCompleted) } },
                        onRename = { rename = it }, onDelete = { delete = it }
                    )
                    AppPage.SUBJECTS -> SubjectsPage(
                        storage = storage,
                        onOpen = { subject ->
                            selectedSubjectId = subject.id
                            selectedSubject = subject
                            page = AppPage.SUBJECT_DETAIL
                        },
                        onEdit = { subjectBeingEdited = it; showSubjectEditor = true },
                        onDelete = { subjectBeingDeleted = it }
                    )
                    AppPage.SUBJECT_DETAIL -> selectedSubjectId?.let { subjectId ->
                        SubjectDetailPage(
                            subjectId = subjectId,
                            storage = storage,
                            onBack = { page = AppPage.SUBJECTS },
                            onEditSubject = { subjectBeingEdited = it; showSubjectEditor = true },
                            onDeleteSubject = { subjectBeingDeleted = it },
                            showAddEntry = showSubjectEntryEditor,
                            onDismissAddEntry = { showSubjectEntryEditor = false },
                            onDeleteEntry = { id, entryId ->
                                scope.launch {
                                    runCatching { storage.deleteSubjectEntry(id, entryId) }
                                        .onFailure { snackbar.showSnackbar("حذف مورد انجام نشد.") }
                                }
                            },
                            onAddEntry = { id, entry ->
                                scope.launch {
                                    runCatching { storage.addSubjectEntry(id, entry) }
                                        .onFailure { snackbar.showSnackbar("ثبت نمره یا امتیاز انجام نشد.") }
                                }
                            }
                        )
                    }
                    AppPage.SETTINGS -> SettingsPage(
                        onExport = { exportLauncher.launch("student_helper_backup.json") },
                        onImport = { importLauncher.launch(arrayOf("application/json", "text/*")) },
                        onReset = { scope.launch { storage.resetAllData(); snackbar.showSnackbar(text("All data was reset", "همهٔ داده‌ها پاک شدند", fa)) } }
                    )
                }
            }
        }
    }

    if (showAdd) AddTaskBottomSheet(
        onDismiss = { showAdd = false },
        onSave = { title, type, due ->
            scope.launch {
                runCatching { storage.add(StudyTask(UUID.randomUUID().toString(), title, type, due)) }
                    .onFailure { snackbar.showSnackbar(text("Couldn't save this task.", "ذخیرهٔ کار ناموفق بود.", fa)) }
            }
            showAdd = false
        }
    )

    if (showSubjectEditor) {
        SubjectEditorDialog(
            subject = subjectBeingEdited,
            storage = storage,
            onDismiss = { showSubjectEditor = false },
            onSave = { subject ->
                val isNewSubject = subjectBeingEdited == null
                scope.launch {
                    runCatching {
                        if (isNewSubject) storage.addSubject(subject)
                        else storage.updateSubject(subject)
                    }.onSuccess {
                        if (selectedSubjectId == subject.id) selectedSubject = subject
                        showSubjectEditor = false
                    }.onFailure {
                        snackbar.showSnackbar("نام درس تکراری است یا ذخیرهٔ آن انجام نشد.")
                    }
                }
            }
        )
    }

    subjectBeingDeleted?.let { subject ->
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            AlertDialog(
                onDismissRequest = { subjectBeingDeleted = null },
                title = { Text("درس حذف شود؟") },
                text = { Text("درس «${subject.name}» و همهٔ نمره‌ها و امتیازهای آن حذف خواهند شد.") },
                confirmButton = {
                    TextButton(onClick = {
                        scope.launch {
                            storage.deleteSubject(subject.id)
                            if (selectedSubjectId == subject.id) {
                                selectedSubjectId = null
                                selectedSubject = null
                                page = AppPage.SUBJECTS
                            }
                            subjectBeingDeleted = null
                        }
                    }) { Text("حذف درس", color = MaterialTheme.colorScheme.error) }
                },
                dismissButton = { TextButton(onClick = { subjectBeingDeleted = null }) { Text("انصراف") } }
            )
        }
    }
    rename?.let { task -> RenameTaskDialog(task, { rename = null }) { title ->
        scope.launch { storage.rename(task.id, title) }; rename = null
    } }
    delete?.let { task -> DeleteTaskDialog(task, { delete = null }) {
        scope.launch { storage.delete(task.id) }; delete = null
    } }
}

@Composable
private fun HomePage(
    storage: TaskStorage,
    onComplete: (StudyTask) -> Unit,
    onRename: (StudyTask) -> Unit,
    onDelete: (StudyTask) -> Unit
) {
    val fa = LocalPersian.current
    val tasks by storage.tasks.collectAsStateWithLifecycle(
        initialValue = emptyList(),
        minActiveState = Lifecycle.State.STARTED
    )
    val today = remember { LocalDate.now().toEpochDay() }
    val tomorrow = remember(today) { today + 1L }
    val dueTomorrow = remember(tasks, tomorrow) { tasks.filter { it.dueDateEpochDay == tomorrow } }
    val tomorrowHomework = dueTomorrow.filter { it.type == TaskType.HOMEWORK }
    val homeworkDueTomorrow = tomorrowHomework.count { !it.isCompleted }
    val examsDueTomorrow = dueTomorrow.count { it.type == TaskType.EXAM && !it.isCompleted }
    val allTomorrowTasksComplete = dueTomorrow.isNotEmpty() && dueTomorrow.all { it.isCompleted }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { StudyHeader() }
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
            ) {
                Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    TomorrowProgressCard(
                        total = dueTomorrow.size,
                        completed = dueTomorrow.count { it.isCompleted },
                        allTomorrowTasksComplete = allTomorrowTasksComplete
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        SummaryCard(text("Homework left", "تکلیف باقی‌مانده", fa), homeworkDueTomorrow, Modifier.weight(1f))
                        SummaryCard(text("Exams left", "امتحان باقی‌مانده", fa), examsDueTomorrow, Modifier.weight(1f))
                    }
                }
            }
        }
        item { Text(text("Due tomorrow", "موعد فردا", fa), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold) }
        if (dueTomorrow.isEmpty()) item { EmptyTaskState("ALL") }
        else items(dueTomorrow, key = { it.id }, contentType = { "task_card" }) { task ->
            TaskCard(task, today, Modifier.animateItem(), { onComplete(task) }, { onRename(task) }, { onDelete(task) })
        }
    }
}

@Composable
private fun SummaryCard(title: String, count: Int, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = androidx.compose.foundation.shape.RoundedCornerShape(
            topStart = 12.dp,
            topEnd = 12.dp,
            bottomEnd = 26.dp,
            bottomStart = 26.dp
        ),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
    ) {
        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSecondaryContainer)
            androidx.compose.animation.AnimatedContent(
                targetState = count,
                transitionSpec = { fadeIn() + slideInHorizontally { it / 3 } togetherWith fadeOut() + slideOutHorizontally { -it / 3 } },
                label = "summaryCount"
            ) { animatedCount ->
                Text(animatedCount.toString().toPersianDigits(), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSecondaryContainer)
            }
        }
    }
}

private fun String.toPersianDigits(): String = buildString(length) {
    for (character in this@toPersianDigits) {
        append(if (character in '0'..'9') ('۰'.code + character.code - '0'.code).toChar() else character)
    }
}

@Composable
private fun TasksPage(
    storage: TaskStorage, filter: String, onFilter: (String) -> Unit,
    onComplete: (StudyTask) -> Unit, onRename: (StudyTask) -> Unit, onDelete: (StudyTask) -> Unit
) {
    val tasks by storage.tasks.collectAsStateWithLifecycle(
        initialValue = emptyList(),
        minActiveState = Lifecycle.State.STARTED
    )
    val today = remember { LocalDate.now().toEpochDay() }
    val visible = remember(tasks, filter) {
        tasks.filter {
            filter == "ALL" ||
                (filter == "HOMEWORK" && it.type == TaskType.HOMEWORK) ||
                (filter == "EXAM" && it.type == TaskType.EXAM)
        }.sortedWith { first, second ->
            val dueDateOrder = first.dueDateEpochDay.compareTo(second.dueDateEpochDay)
            if (dueDateOrder != 0) dueDateOrder
            else {
                val completionOrder = first.isCompleted.compareTo(second.isCompleted)
                if (completionOrder != 0) completionOrder
                else first.title.compareTo(second.title, ignoreCase = true)
            }
        }
    }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(start = 20.dp, top = 14.dp, end = 20.dp, bottom = 100.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { StudyHeader() }
        item { TaskFilters(filter, onFilter) }
        item { Text(text("All tasks", "همهٔ کارها", LocalPersian.current), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold) }
        if (visible.isEmpty()) item { EmptyTaskState(filter) }
        else items(visible, key = { it.id }, contentType = { "task_card" }) { task ->
            TaskCard(task, today, Modifier.animateItem(), { onComplete(task) }, { onRename(task) }, { onDelete(task) })
        }
    }
}
