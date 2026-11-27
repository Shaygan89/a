package com.example.studenthelper.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.studenthelper.data.StudySubject
import com.example.studenthelper.data.SubjectEntry
import com.example.studenthelper.data.SubjectEntryType
import com.example.studenthelper.data.SubjectScoreSummary
import com.example.studenthelper.data.TaskStorage
import com.example.studenthelper.data.summarizeSubjectEntries
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.UUID

private val SUBJECT_HISTORY_FORMATTER: DateTimeFormatter by lazy {
    DateTimeFormatter.ofPattern("yyyy/MM/dd، HH:mm", Locale.forLanguageTag("fa"))
}

@Composable
fun SubjectsPage(
    storage: TaskStorage,
    onOpen: (StudySubject) -> Unit,
    onEdit: (StudySubject) -> Unit,
    onDelete: (StudySubject) -> Unit
) {
    val subjects by storage.subjects.collectAsStateWithLifecycle(
        initialValue = emptyList(),
        minActiveState = Lifecycle.State.STARTED
    )
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("درس‌ها", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.SemiBold)
                Text("درس‌ها و نمره‌هایتان را جداگانه پیگیری کنید.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (subjects.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 30.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Outlined.School, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(36.dp))
                        Text("هنوز درسی اضافه نکرده‌اید", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text("با دکمهٔ افزودن، درس‌هایتان را بسازید.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        } else {
            items(subjects, key = { it.id }, contentType = { "subject_card" }) { subject ->
                SubjectListCard(
                    subject = subject,
                    onOpen = { onOpen(subject) },
                    onEdit = { onEdit(subject) },
                    onDelete = { onDelete(subject) },
                    modifier = Modifier.animateItem()
                )
            }
        }
    }
}

@Composable
private fun SubjectListCard(
    subject: StudySubject,
    onOpen: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = subjectPaletteColors(subject.paletteId)
    Card(
        onClick = onOpen,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = colors.container)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, top = 12.dp, end = 8.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(shape = CircleShape, color = colors.primary, modifier = Modifier.size(46.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Outlined.School, contentDescription = null, tint = colors.onPrimary, modifier = Modifier.size(24.dp))
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(subject.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = colors.onContainer, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("برای دیدن نمره‌ها انتخاب کنید", style = MaterialTheme.typography.bodySmall, color = colors.onContainer.copy(alpha = 0.78f))
            }
            SubjectOptionsMenu(colors.onContainer, onEdit, onDelete)
        }
    }
}

@Composable
private fun SubjectOptionsMenu(
    tint: Color,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { expanded = true }) {
            Icon(Icons.Filled.MoreVert, contentDescription = "گزینه‌های درس", tint = tint)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(
                text = { Text("ویرایش درس") },
                leadingIcon = { Icon(Icons.Filled.Edit, contentDescription = null) },
                onClick = { expanded = false; onEdit() }
            )
            DropdownMenuItem(
                text = { Text("حذف درس") },
                leadingIcon = { Icon(Icons.Filled.Delete, contentDescription = null) },
                onClick = { expanded = false; onDelete() }
            )
        }
    }
}

@Composable
fun SubjectDetailPage(
    subjectId: String,
    storage: TaskStorage,
    onBack: () -> Unit,
    onEditSubject: (StudySubject) -> Unit,
    onDeleteSubject: (StudySubject) -> Unit,
    showAddEntry: Boolean,
    onDismissAddEntry: () -> Unit,
    onDeleteEntry: (String, String) -> Unit,
    onAddEntry: (String, SubjectEntry) -> Unit
) {
    val subjects by storage.subjects.collectAsStateWithLifecycle(
        initialValue = emptyList(),
        minActiveState = Lifecycle.State.STARTED
    )
    val subject = subjects.firstOrNull { it.id == subjectId }
    val entriesFlow = remember(storage, subjectId) { storage.subjectEntries(subjectId) }
    val entries by entriesFlow.collectAsStateWithLifecycle(
        initialValue = emptyList(),
        minActiveState = Lifecycle.State.STARTED
    )
    val recentEntries = remember(entries) { entries.sortedByDescending { it.createdAtEpochMillis } }
    var entryToDelete by remember { mutableStateOf<SubjectEntry?>(null) }

    if (subject == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val palette = subjectPaletteColors(subject.paletteId)
    CompositionLocalProvider(LocalSubjectPalette provides palette) {
        Column(Modifier.fillMaxSize()) {
            SubjectDetailHeader(
                subject = subject,
                onBack = onBack,
                onEdit = { onEditSubject(subject) },
                onDelete = { onDeleteSubject(subject) }
            )
            SubjectOverview(entries)
            Text(
                "تاریخچهٔ نمره‌ها و امتیازها",
                modifier = Modifier.padding(start = 20.dp, top = 14.dp, end = 20.dp, bottom = 8.dp),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            if (entries.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
                    colors = CardDefaults.cardColors(containerColor = palette.secondaryContainer)
                ) {
                    Text(
                        "هنوز نمره یا امتیازی ثبت نشده است.",
                        modifier = Modifier.padding(20.dp),
                        color = palette.onSecondaryContainer
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(start = 20.dp, top = 4.dp, end = 20.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(recentEntries, key = { it.id }, contentType = { "subject_history" }) { entry ->
                        SubjectHistoryCard(entry, palette, onDelete = { entryToDelete = entry }, modifier = Modifier.animateItem())
                    }
                }
            }
        }
    }

    if (showAddEntry) {
        SubjectEntryEditor(
            palette = palette,
            onDismiss = onDismissAddEntry,
            onSave = { entry ->
                onAddEntry(subjectId, entry)
                onDismissAddEntry()
            }
        )
    }

    entryToDelete?.let { entry ->
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            AlertDialog(
                onDismissRequest = { entryToDelete = null },
                title = { Text("این مورد حذف شود؟") },
                text = { Text("این نمره یا امتیاز از تاریخچه حذف خواهد شد.") },
                confirmButton = {
                    TextButton(onClick = {
                        onDeleteEntry(subjectId, entry.id)
                        entryToDelete = null
                    }) { Text("حذف", color = MaterialTheme.colorScheme.error) }
                },
                dismissButton = { TextButton(onClick = { entryToDelete = null }) { Text("انصراف") } }
            )
        }
    }
}

@Composable
private fun SubjectDetailHeader(
    subject: StudySubject,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val palette = LocalSubjectPalette.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 8.dp, top = 4.dp, end = 8.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "بازگشت", tint = palette.primary) }
        Column(Modifier.weight(1f)) {
            Text(subject.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold, color = palette.onContainer, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text("کارنامهٔ درس", style = MaterialTheme.typography.bodySmall, color = palette.onContainer.copy(alpha = 0.75f))
        }
        SubjectOptionsMenu(palette.onContainer, onEdit, onDelete)
    }
}

@Composable
private fun SubjectOverview(entries: List<SubjectEntry>) {
    val palette = LocalSubjectPalette.current
    val summary = remember(entries) { summarizeSubjectEntries(entries) }
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = palette.secondaryContainer)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OverallScoreCard(summary, palette)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AverageScoreCard("فعالیت کلاسی", summary.classAverage, palette, Modifier.weight(1f))
                AverageScoreCard("آزمون‌ها", summary.examAverage, palette, Modifier.weight(1f))
            }
            Text(
                "درصد کل = (مجموع نمره‌ها + امتیازهای مثبت − امتیازهای منفی) ÷ (۲۰ × تعداد نمره‌ها، حداقل ۱) × ۱۰۰؛ نتیجه بین ۰ تا ۱۰۰٪ محدود می‌شود.",
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                style = MaterialTheme.typography.bodySmall,
                color = palette.onSecondaryContainer.copy(alpha = 0.78f)
            )
        }
    }
}

@Composable
private fun OverallScoreCard(summary: SubjectScoreSummary, palette: SubjectPaletteColors) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(summary.overallPercent) {
        progress.animateTo(
            targetValue = summary.overallPercent / 100f,
            animationSpec = tween(650, easing = FastOutSlowInEasing)
        )
    }
    Card(
        modifier = Modifier.fillMaxWidth().height(132.dp),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(
            topStart = 24.dp,
            topEnd = 24.dp,
            bottomEnd = 8.dp,
            bottomStart = 8.dp
        ),
        colors = CardDefaults.cardColors(containerColor = palette.container)
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CircularProgressIndicator(
                progress = { progress.value },
                modifier = Modifier.size(82.dp),
                color = palette.primary,
                trackColor = palette.onContainer.copy(alpha = 0.14f),
                strokeWidth = 8.dp
            )
            Column(horizontalAlignment = Alignment.Start, verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("وضعیت کلی", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = palette.onContainer)
                AnimatedContent(targetState = summary.overallPercent.toInt(), label = "subjectOverallPercent") { percent ->
                    Text(
                        "${percent.toString().toPersianDigits()}٪",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = palette.onContainer
                    )
                }
            }
        }
    }
}

@Composable
private fun AverageScoreCard(
    title: String,
    average: Double?,
    palette: SubjectPaletteColors,
    modifier: Modifier = Modifier
) {
    val targetProgress = ((average ?: 0.0) / 20.0).toFloat().coerceIn(0f, 1f)
    val progress = remember { Animatable(0f) }
    LaunchedEffect(targetProgress) {
        progress.animateTo(targetProgress, animationSpec = tween(600, easing = FastOutSlowInEasing))
    }
    Card(
        modifier = modifier.height(100.dp),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(
            topStart = 8.dp,
            topEnd = 8.dp,
            bottomEnd = 20.dp,
            bottomStart = 20.dp
        ),
        colors = CardDefaults.cardColors(containerColor = palette.container)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Text(title, style = MaterialTheme.typography.labelLarge, color = palette.onContainer, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                average?.let { "${it.formatScore().toPersianDigits()} از ۲۰" } ?: "— از ۲۰",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = palette.onContainer
            )
            LinearProgressIndicator(
                progress = { progress.value },
                modifier = Modifier.fillMaxWidth().height(6.dp),
                color = palette.primary,
                trackColor = palette.onContainer.copy(alpha = 0.14f)
            )
        }
    }
}

@Composable
private fun SubjectHistoryCard(
    entry: SubjectEntry,
    palette: SubjectPaletteColors,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val displayedDate = remember(entry.createdAtEpochMillis) { formatSubjectTimestamp(entry.createdAtEpochMillis) }
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = palette.container)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 14.dp, top = 10.dp, end = 6.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(entry.title(), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = palette.onContainer)
                if (entry.note.isNotBlank()) {
                    Text(entry.note, style = MaterialTheme.typography.bodySmall, color = palette.onContainer.copy(alpha = 0.8f))
                }
                Text(
                    displayedDate,
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.onContainer.copy(alpha = 0.72f)
                )
            }
            Text(
                entry.valueLabel(),
                modifier = Modifier.padding(horizontal = 6.dp),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = if (entry.type == SubjectEntryType.NEGATIVE_POINT) MaterialTheme.colorScheme.error else palette.primary
            )
            IconButton(onClick = onDelete) {
                Icon(Icons.Filled.Delete, contentDescription = "حذف مورد", tint = palette.onContainer.copy(alpha = 0.8f))
            }
        }
    }
}

private fun SubjectEntry.title(): String = when (type) {
    SubjectEntryType.CLASS_ACTIVITY -> "فعالیت کلاسی"
    SubjectEntryType.EXAM -> "آزمون"
    SubjectEntryType.POSITIVE_POINT -> "امتیاز مثبت"
    SubjectEntryType.NEGATIVE_POINT -> "امتیاز منفی"
}

private fun SubjectEntry.valueLabel(): String = when (type) {
    SubjectEntryType.CLASS_ACTIVITY, SubjectEntryType.EXAM -> "${score?.formatScore()?.toPersianDigits()} از ۲۰"
    SubjectEntryType.POSITIVE_POINT -> "+${(pointValue!! * pointCount).formatScore().toPersianDigits()}"
    SubjectEntryType.NEGATIVE_POINT -> "−${(pointValue!! * pointCount).formatScore().toPersianDigits()}"
}

private fun formatSubjectTimestamp(epochMillis: Long): String =
    Instant.ofEpochMilli(epochMillis).atZone(ZoneId.systemDefault()).format(SUBJECT_HISTORY_FORMATTER)

private fun Double.formatScore(): String =
    BigDecimal.valueOf(this).setScale(1, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString()

private fun String.toPersianDigits(): String = buildString(length) {
    for (character in this@toPersianDigits) {
        append(if (character in '0'..'9') ('۰'.code + character.code - '0'.code).toChar() else character)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubjectEditorDialog(
    subject: StudySubject?,
    storage: TaskStorage,
    onDismiss: () -> Unit,
    onSave: (StudySubject) -> Unit
) {
    val existingSubjects by storage.subjects.collectAsStateWithLifecycle(
        initialValue = emptyList(),
        minActiveState = Lifecycle.State.STARTED
    )
    var name by rememberSaveable(subject?.id) { mutableStateOf(subject?.name.orEmpty()) }
    var paletteId by rememberSaveable(subject?.id) { mutableStateOf(subject?.paletteId ?: allSubjectPaletteIds().first()) }
    val duplicate = existingSubjects.any {
        it.id != subject?.id && it.name.equals(name.trim(), ignoreCase = true)
    }
    val palette = subjectPaletteColors(paletteId)

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        ModalBottomSheet(
            onDismissRequest = onDismiss,
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 22.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        if (subject == null) "افزودن درس" else "ویرایش درس",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text("نام و رنگی برای درس انتخاب کنید.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("نام درس") },
                    isError = duplicate,
                    shape = RoundedCornerShape(16.dp)
                )
                if (duplicate) Text("درسی با این نام وجود دارد.", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                Text("رنگ درس", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                allSubjectPaletteIds().chunked(2).forEach { rowPalettes ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        rowPalettes.forEach { id ->
                            val colors = subjectPaletteColors(id)
                            FilterChip(
                                selected = paletteId == id,
                                onClick = { paletteId = id },
                                modifier = Modifier.weight(1f),
                                label = { Text(subjectPaletteName(id), maxLines = 1) },
                                leadingIcon = {
                                    Surface(shape = CircleShape, color = colors.primary, modifier = Modifier.size(16.dp)) { }
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = colors.container,
                                    selectedLabelColor = colors.onContainer,
                                    selectedLeadingIconColor = colors.onContainer
                                )
                            )
                        }
                        if (rowPalettes.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
                Button(
                    enabled = name.isNotBlank() && !duplicate,
                    onClick = {
                        val updated = subject?.copy(name = name.trim(), paletteId = paletteId)
                            ?: StudySubject(UUID.randomUUID().toString(), name.trim(), paletteId)
                        onSave(updated)
                    },
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = palette.primary, contentColor = palette.onPrimary)
                ) {
                    Text("ذخیرهٔ درس", style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubjectEntryEditor(
    palette: SubjectPaletteColors,
    onDismiss: () -> Unit,
    onSave: (SubjectEntry) -> Unit
) {
    var mode by rememberSaveable { mutableStateOf(SubjectEntryType.CLASS_ACTIVITY) }
    var scoreText by rememberSaveable { mutableStateOf("") }
    var pointValueText by rememberSaveable { mutableStateOf("") }
    var pointCountText by rememberSaveable { mutableStateOf("1") }
    var note by rememberSaveable { mutableStateOf("") }
    val isPoint = mode == SubjectEntryType.POSITIVE_POINT || mode == SubjectEntryType.NEGATIVE_POINT
    val score = scoreText.toAsciiNumber().toDoubleOrNull()
    val pointValue = pointValueText.toAsciiNumber().toDoubleOrNull()
    val pointCount = pointCountText.toAsciiNumber().toIntOrNull()
    val valid = if (isPoint) pointValue != null && pointValue in 0.0..20.0 && pointCount != null && pointCount > 0
    else score != null && score in 0.0..20.0

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
            Column(
                modifier = Modifier.fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 22.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("ثبت نمره یا امتیاز", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
                    Text("نوع ثبت را انتخاب و مقدار را وارد کنید.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = palette.secondaryContainer)
                ) {
                    Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            SubjectEntryType.CLASS_ACTIVITY to "فعالیت کلاسی",
                            SubjectEntryType.EXAM to "آزمون",
                            SubjectEntryType.POSITIVE_POINT to "امتیاز مثبت",
                            SubjectEntryType.NEGATIVE_POINT to "امتیاز منفی"
                        ).chunked(2).forEach { rowModes ->
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                rowModes.forEach { (entryType, title) ->
                                    FilterChip(
                                        selected = mode == entryType,
                                        onClick = { mode = entryType },
                                        modifier = Modifier.weight(1f),
                                        label = { Text(title, maxLines = 1) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = palette.primary,
                                            selectedLabelColor = palette.onPrimary,
                                            selectedLeadingIconColor = palette.onPrimary
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
                AnimatedContent(targetState = isPoint, label = "subjectEntryFields") { pointMode ->
                    if (pointMode) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = pointValueText,
                                onValueChange = { pointValueText = it },
                                modifier = Modifier.weight(1.2f),
                                label = { Text("ارزش هر امتیاز") },
                                supportingText = { Text("از ۲۰") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                shape = RoundedCornerShape(16.dp),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = pointCountText,
                                onValueChange = { pointCountText = it },
                                modifier = Modifier.weight(0.8f),
                                label = { Text("تعداد") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(16.dp),
                                singleLine = true
                            )
                        }
                    } else {
                        OutlinedTextField(
                            value = scoreText,
                            onValueChange = { scoreText = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("نمره از ۲۰") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            shape = RoundedCornerShape(16.dp),
                            singleLine = true
                        )
                    }
                }
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("توضیح (اختیاری)") },
                    shape = RoundedCornerShape(16.dp),
                    singleLine = true
                )
                Button(
                    enabled = valid,
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = palette.primary, contentColor = palette.onPrimary),
                    onClick = {
                        val entry = if (isPoint) {
                            SubjectEntry(
                                id = UUID.randomUUID().toString(),
                                type = mode,
                                pointValue = pointValue,
                                pointCount = pointCount ?: 0,
                                note = note.trim(),
                                createdAtEpochMillis = System.currentTimeMillis()
                            )
                        } else {
                            SubjectEntry(
                                id = UUID.randomUUID().toString(),
                                type = mode,
                                score = score,
                                note = note.trim(),
                                createdAtEpochMillis = System.currentTimeMillis()
                            )
                        }
                        onSave(entry)
                    }
                ) { Text("ثبت", style = MaterialTheme.typography.titleMedium) }
            }
        }
    }
}

private fun String.toAsciiNumber(): String = buildString(length) {
    for (character in this@toAsciiNumber) {
        val digit = character.digitToIntOrNull()
        append(when {
            digit != null -> ('0'.code + digit).toChar()
            character == '٫' || character == '،' -> '.'
            else -> character
        })
    }
}


