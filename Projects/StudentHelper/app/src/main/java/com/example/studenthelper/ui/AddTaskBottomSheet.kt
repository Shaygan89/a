package com.example.studenthelper.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.studenthelper.data.TaskType
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val ADD_TASK_DATE_FORMATTER: DateTimeFormatter by lazy {
    DateTimeFormatter.ofPattern("EEE، d MMM yyyy", Locale.forLanguageTag("fa"))
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTaskBottomSheet(
    onDismiss: () -> Unit,
    onSave: (title: String, type: TaskType, dueDateEpochDay: Long) -> Unit
) {
    val fa = LocalPersian.current
    var title by rememberSaveable { mutableStateOf("") }
    var selectedTypeName by rememberSaveable { mutableStateOf(TaskType.HOMEWORK.name) }
    var selectedDueDate by rememberSaveable {
        mutableStateOf(LocalDate.now().plusDays(1).toEpochDay())
    }
    var showDatePicker by remember { mutableStateOf(false) }

    val selectedType = TaskType.valueOf(selectedTypeName)
    val formattedDate = remember(selectedDueDate) {
        LocalDate.ofEpochDay(selectedDueDate).format(ADD_TASK_DATE_FORMATTER)
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        ModalBottomSheet(
            onDismissRequest = onDismiss,
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp)
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(17.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = text("Add a task", "افزودن کار", fa),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = text("Add the details and set your deadline.", "جزئیات را وارد و موعد را مشخص کنید.", fa),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(text("Task name", "عنوان کار", fa)) },
                placeholder = { Text(text("For example, Math exercises", "مثلاً تمرین‌های ریاضی", fa)) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp)
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = text("Task type", "نوع کار", fa),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FilterChip(
                        selected = selectedType == TaskType.HOMEWORK,
                        onClick = { selectedTypeName = TaskType.HOMEWORK.name },
                        label = { Text(text("Homework", "تکلیف", fa)) }
                    )
                    FilterChip(
                        selected = selectedType == TaskType.EXAM,
                        onClick = { selectedTypeName = TaskType.EXAM.name },
                        label = { Text(text("Exam", "امتحان", fa)) }
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = text("Deadline", "موعد", fa),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                OutlinedButton(
                    onClick = { showDatePicker = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    androidx.compose.material3.Icon(
                        imageVector = Icons.Outlined.CalendarMonth,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(formattedDate)
                }
            }

            Button(
                onClick = { onSave(title.trim(), selectedType, selectedDueDate) },
                enabled = title.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(18.dp)
            ) {
                Text(text("Save task", "ذخیرهٔ کار", fa), style = MaterialTheme.typography.titleMedium)
            }
        }
        }
    }

    if (showDatePicker) {
        DueDatePickerDialog(
            initialDateEpochDay = selectedDueDate,
            onDismiss = { showDatePicker = false },
            onSelect = { selectedDueDate = it }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DueDatePickerDialog(
    initialDateEpochDay: Long,
    onDismiss: () -> Unit,
    onSelect: (Long) -> Unit
) {
    val fa = LocalPersian.current
    val pickerState = rememberDatePickerState(
        initialSelectedDateMillis = epochDayToPickerMillis(initialDateEpochDay)
    )

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        DatePickerDialog(
            onDismissRequest = onDismiss,
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { millis ->
                            onSelect(pickerMillisToEpochDay(millis))
                        }
                        onDismiss()
                    }
                ) {
                    Text(text("Select", "انتخاب", fa))
                }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) {
                    Text(text("Cancel", "انصراف", fa))
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}
