package com.example.studenthelper.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
//import androidx.compose.animation.animateFloatAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studenthelper.data.StudyTask
import com.example.studenthelper.data.TaskType

@Composable
fun StudyHeader() {
    val fa = LocalPersian.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "همراهِ تحصیلی",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                letterSpacing = 1.5.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = text("Your study space", "فضای مطالعهٔ شما", fa),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = text("Keep every deadline in sight.", "همهٔ موعدها را به‌موقع پیگیری کنید.", fa),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.secondaryContainer,
            modifier = Modifier.size(58.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Outlined.School,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.size(30.dp)
                )
            }
        }
    }
}

@Composable
fun TomorrowProgressCard(
    total: Int,
    completed: Int,
    allTomorrowTasksComplete: Boolean
) {
    val targetProgress = if (total == 0) 0f else completed.toFloat() / total.toFloat()
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "tomorrowProgress"
    )
    val fa = LocalPersian.current

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(
            topStart = 26.dp,
            topEnd = 26.dp,
            bottomEnd = 12.dp,
            bottomStart = 12.dp
        ),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize(animationSpec = tween(300))
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = text("TOMORROW'S TASKS", "کارهای فردا", fa),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f),
                        letterSpacing = 1.1.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(5.dp))
                    Text(
                        text = if (total == 0) text("You're all clear", "برای فردا کاری ندارید", fa) else text("$completed of $total completed", "${completed.toPersianDigits()} از ${total.toPersianDigits()} انجام‌شده", fa),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(9.dp),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.12f)
            )

            AnimatedVisibility(
                visible = allTomorrowTasksComplete,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Text(
                    text = "از باقی روز خود لذت ببرید!",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f)
                )
            }
        }
    }
}

private fun Int.toPersianDigits(): String = toString().map { digit ->
    if (digit in '0'..'9') ('۰'.code + digit.code - '0'.code).toChar() else digit
}.joinToString("")

@Composable
fun TaskFilters(
    selected: String,
    onSelected: (String) -> Unit
) {
    val fa = LocalPersian.current
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(
            selected = selected == "ALL",
            onClick = { onSelected("ALL") },
            label = { Text(text("All", "همه", fa)) }
        )
        FilterChip(
            selected = selected == "HOMEWORK",
            onClick = { onSelected("HOMEWORK") },
            label = { Text(text("Homework", "تکلیف", fa)) }
        )
        FilterChip(
            selected = selected == "EXAM",
            onClick = { onSelected("EXAM") },
            label = { Text(text("Exams", "امتحان", fa)) }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TaskCard(
    task: StudyTask,
    todayEpochDay: Long,
    modifier: Modifier = Modifier,
    onToggleCompleted: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit
) {
    val fa = LocalPersian.current
    // Popup state is transient; saving it in a Bundle for every lazy-list row
    // adds needless save/restore work as the list grows.
    var menuExpanded by remember(task.id) { mutableStateOf(false) }
    val isOverdue = !task.isCompleted && task.dueDateEpochDay < todayEpochDay
    val dueLabel = remember(task.dueDateEpochDay, todayEpochDay, task.isCompleted, fa) {
        taskDueLabel(
            dueDateEpochDay = task.dueDateEpochDay,
            todayEpochDay = todayEpochDay,
            isCompleted = task.isCompleted,
            isPersian = fa
        )
    }

    val cardColor by animateColorAsState(
        targetValue = if (task.isCompleted) {
            MaterialTheme.colorScheme.surfaceVariant
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        animationSpec = tween(300),
        label = "taskCardColor"
    )
    val checkContainer by animateColorAsState(
        targetValue = if (task.isCompleted) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.secondaryContainer
        },
        animationSpec = tween(250),
        label = "taskCheckColor"
    )
    val checkContent by animateColorAsState(
        targetValue = if (task.isCompleted) {
            MaterialTheme.colorScheme.onPrimary
        } else {
            MaterialTheme.colorScheme.onSecondaryContainer
        },
        animationSpec = tween(250),
        label = "taskCheckContentColor"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = { },
                onLongClick = { menuExpanded = true }
            ),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = cardColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilledIconButton(
                onClick = onToggleCompleted,
                modifier = Modifier.size(44.dp),
                shape = CircleShape,
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = checkContainer,
                    contentColor = checkContent
                )
            ) {
                AnimatedContent(
                    targetState = task.isCompleted,
                    label = "taskCheckIcon"
                ) { completed ->
                    Icon(
                        imageVector = if (completed) Icons.Filled.Check else Icons.Outlined.RadioButtonUnchecked,
                        contentDescription = if (completed) text("Mark as not completed", "علامت‌گذاری به‌عنوان انجام‌نشده", fa) else text("Mark as completed", "علامت‌گذاری به‌عنوان انجام‌شده", fa),
                        modifier = Modifier.size(21.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(13.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (task.isCompleted) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TaskTypeTag(task.type)
                    Text(
                        text = dueLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isOverdue) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Box {
                IconButton(onClick = { menuExpanded = true }) {
                    Icon(
                        imageVector = Icons.Filled.MoreVert,
                        contentDescription = text("Task options", "گزینه‌های کار", fa),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text(text("Rename", "ویرایش", fa)) },
                        leadingIcon = {
                            Icon(imageVector = Icons.Filled.Edit, contentDescription = null)
                        },
                        onClick = {
                            menuExpanded = false
                            onRename()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(text("Delete", "حذف", fa)) },
                        leadingIcon = {
                            Icon(imageVector = Icons.Filled.Delete, contentDescription = null)
                        },
                        onClick = {
                            menuExpanded = false
                            onDelete()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun TaskTypeTag(type: TaskType) {
    val fa = LocalPersian.current
    val background = if (type == TaskType.HOMEWORK) {
        MaterialTheme.colorScheme.secondaryContainer
    } else {
        MaterialTheme.colorScheme.tertiaryContainer
    }
    val foreground = if (type == TaskType.HOMEWORK) {
        MaterialTheme.colorScheme.onSecondaryContainer
    } else {
        MaterialTheme.colorScheme.onTertiaryContainer
    }

    Surface(
        shape = RoundedCornerShape(50),
        color = background
    ) {
        Text(
            text = if (type == TaskType.HOMEWORK) text("Homework", "تکلیف", fa) else text("Exam", "امتحان", fa),
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Medium,
            color = foreground
        )
    }
}

@Composable
fun EmptyTaskState(selectedFilter: String) {
    val fa = LocalPersian.current
    val message = when (selectedFilter) {
        "HOMEWORK" -> text("No homework yet", "هنوز تکلیفی ندارید", fa)
        "EXAM" -> text("No exams yet", "هنوز امتحانی ندارید", fa)
        else -> text("Your task list is empty", "فهرست کارها خالی است", fa)
    }
    val subtitle = when (selectedFilter) {
        "HOMEWORK" -> text("Homework you add will appear here.", "تکالیفی که اضافه کنید اینجا نمایش داده می‌شوند.", fa)
        "EXAM" -> text("Your upcoming exams will appear here.", "امتحان‌های پیش رو اینجا نمایش داده می‌شوند.", fa)
        else -> text("Add a homework or exam and keep its deadline here.", "تکلیف یا امتحان اضافه کنید و موعدش را پیگیری کنید.", fa)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 30.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.School,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(34.dp)
            )
            Text(
                text = message,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun RenameTaskDialog(
    task: StudyTask,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    val fa = LocalPersian.current
    var title by rememberSaveable(task.id) { mutableStateOf(task.title) }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text(text("Rename task", "ویرایش کار", fa)) },
            text = {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text(text("Task name", "عنوان کار", fa)) }
                )
            },
            confirmButton = {
                TextButton(
                    enabled = title.isNotBlank(),
                    onClick = { onSave(title.trim()) }
                ) { Text(text("Save", "ذخیره", fa)) }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) { Text(text("Cancel", "انصراف", fa)) }
            }
        )
    }
}

@Composable
fun DeleteTaskDialog(
    task: StudyTask,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val fa = LocalPersian.current
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text(text("Delete task?", "این کار حذف شود؟", fa)) },
            text = { Text(text("\"${task.title}\" will be permanently removed from this device.", "«${task.title}» برای همیشه از این دستگاه حذف می‌شود.", fa)) },
            confirmButton = {
                TextButton(onClick = onConfirm) {
                    Text(text("Delete", "حذف", fa), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) { Text(text("Cancel", "انصراف", fa)) }
            }
        )
    }
}
