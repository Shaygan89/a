package com.example.studenthelper.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

@Composable
fun SettingsPage(
    onExport: () -> Unit,
    onImport: () -> Unit,
    onReset: () -> Unit
) {
    var showResetDialog by rememberSaveable { mutableStateOf(false) }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("تنظیمات", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.SemiBold)
                Text("پشتیبان‌گیری و مدیریت داده‌های برنامه", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item {
            Text(
                "پشتیبان‌گیری و بازیابی",
                modifier = Modifier.padding(top = 6.dp),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
        }
        item {
            SettingsActionCard(
                icon = Icons.Outlined.FileDownload,
                title = "گرفتن نسخهٔ پشتیبان",
                description = "کارها، درس‌ها و نمره‌ها را در یک فایل ذخیره کنید.",
                buttonLabel = "ذخیرهٔ پشتیبان",
                onClick = onExport
            )
        }
        item {
            SettingsActionCard(
                icon = Icons.Outlined.FileUpload,
                title = "بازیابی نسخهٔ پشتیبان",
                description = "داده‌ها را از فایل پشتیبان بازیابی کنید.",
                buttonLabel = "انتخاب فایل",
                onClick = onImport
            )
        }
        item {
            Text(
                "مدیریت فضای برنامه",
                modifier = Modifier.padding(top = 8.dp),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
        }
        item {
            SettingsActionCard(
                icon = Icons.Outlined.RestartAlt,
                title = "پاک‌کردن همهٔ داده‌ها",
                description = "کارها، درس‌ها و همهٔ نمره‌ها از این دستگاه حذف می‌شوند.",
                buttonLabel = "پاک‌کردن همهٔ داده‌ها",
                onClick = { showResetDialog = true },
                destructive = true
            )
        }
    }

    if (showResetDialog) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            AlertDialog(
                onDismissRequest = { showResetDialog = false },
                title = { Text("همهٔ داده‌ها پاک شوند؟") },
                text = { Text("کارها، درس‌ها و نمره‌ها حذف می‌شوند. این کار قابل بازگشت نیست.") },
                confirmButton = {
                    TextButton(onClick = { showResetDialog = false; onReset() }) {
                        Text("پاک‌کردن", color = MaterialTheme.colorScheme.error)
                    }
                },
                dismissButton = { TextButton(onClick = { showResetDialog = false }) { Text("انصراف") } }
            )
        }
    }
}

@Composable
private fun SettingsActionCard(
    icon: ImageVector,
    title: String,
    description: String,
    buttonLabel: String,
    onClick: () -> Unit,
    destructive: Boolean = false
) {
    val shape = androidx.compose.foundation.shape.RoundedCornerShape(24.dp)
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
        )
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier.size(46.dp),
                    shape = androidx.compose.foundation.shape.CircleShape,
                    color = if (destructive) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (destructive) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            if (destructive) {
                OutlinedButton(
                    onClick = onClick,
                    modifier = Modifier.fillMaxWidth(),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)
                ) {
                    Text(buttonLabel, color = MaterialTheme.colorScheme.error)
                }
            } else {
                Button(
                    onClick = onClick,
                    modifier = Modifier.fillMaxWidth(),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer, contentColor = MaterialTheme.colorScheme.onSecondaryContainer)
                ) {
                    Text(buttonLabel)
                }
            }
        }
    }
}
