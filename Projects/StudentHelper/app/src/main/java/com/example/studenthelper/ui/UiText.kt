package com.example.studenthelper.ui

import androidx.compose.runtime.compositionLocalOf

val LocalPersian = compositionLocalOf { true }

fun text(en: String, fa: String, persian: Boolean): String = fa
