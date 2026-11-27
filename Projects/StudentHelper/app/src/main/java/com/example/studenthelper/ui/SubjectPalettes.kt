package com.example.studenthelper.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

data class SubjectPaletteColors(
    val primary: Color,
    val onPrimary: Color,
    val container: Color,
    val onContainer: Color,
    val secondaryContainer: Color,
    val onSecondaryContainer: Color
)

private data class SubjectPaletteSpec(
    val id: String,
    val name: String,
    val light: SubjectPaletteColors,
    val dark: SubjectPaletteColors
)

private val subjectPalettes = listOf(
    SubjectPaletteSpec(
        "terracotta", "خاکی",
        SubjectPaletteColors(Color(0xFF8C4A2F), Color.White, Color(0xFFFFDCCB), Color(0xFF351000), Color(0xFFF5DED4), Color(0xFF2D160E)),
        SubjectPaletteColors(Color(0xFFFFB596), Color(0xFF541F08), Color(0xFF6F381F), Color(0xFFFFDCCB), Color(0xFF5A4035), Color(0xFFF5DED4))
    ),
    SubjectPaletteSpec(
        "blue", "آبی",
        SubjectPaletteColors(Color(0xFF3F5F90), Color.White, Color(0xFFD7E3FF), Color(0xFF001B3F), Color(0xFFE9EFFA), Color(0xFF171D28)),
        SubjectPaletteColors(Color(0xFFA9C7FF), Color(0xFF102F60), Color(0xFF284777), Color(0xFFD7E3FF), Color(0xFF424D60), Color(0xFFE9EFFA))
    ),
    SubjectPaletteSpec(
        "green", "سبز",
        SubjectPaletteColors(Color(0xFF42683B), Color.White, Color(0xFFC5EAB8), Color(0xFF00210B), Color(0xFFE6F3E1), Color(0xFF172117)),
        SubjectPaletteColors(Color(0xFFABD69F), Color(0xFF173916), Color(0xFF2B5027), Color(0xFFC5EAB8), Color(0xFF414F3D), Color(0xFFE6F3E1))
    ),
    SubjectPaletteSpec(
        "violet", "بنفش",
        SubjectPaletteColors(Color(0xFF66558F), Color.White, Color(0xFFEADDFF), Color(0xFF211047), Color(0xFFF0EAF9), Color(0xFF211B2B)),
        SubjectPaletteColors(Color(0xFFD0BCFF), Color(0xFF381E72), Color(0xFF4F378B), Color(0xFFEADDFF), Color(0xFF4A4458), Color(0xFFF0EAF9))
    ),
    SubjectPaletteSpec(
        "rose", "صورتی",
        SubjectPaletteColors(Color(0xFF99434C), Color.White, Color(0xFFFFDAD8), Color(0xFF3B080F), Color(0xFFF8E9E8), Color(0xFF29191A)),
        SubjectPaletteColors(Color(0xFFFFB3B1), Color(0xFF5F121E), Color(0xFF7F2930), Color(0xFFFFDAD8), Color(0xFF5A3F40), Color(0xFFF8E9E8))
    ),
    SubjectPaletteSpec(
        "amber", "کهربایی",
        SubjectPaletteColors(Color(0xFF785900), Color.White, Color(0xFFFFDEA6), Color(0xFF261900), Color(0xFFF5EDDD), Color(0xFF241E12)),
        SubjectPaletteColors(Color(0xFFF5BF4F), Color(0xFF402D00), Color(0xFF5D4100), Color(0xFFFFDEA6), Color(0xFF514633), Color(0xFFF5EDDD))
    ),
    SubjectPaletteSpec(
        "teal", "فیروزه‌ای",
        SubjectPaletteColors(Color(0xFF006A62), Color.White, Color(0xFF9CF1E5), Color(0xFF00201D), Color(0xFFD7F4EF), Color(0xFF14201E)),
        SubjectPaletteColors(Color(0xFF80D5CA), Color(0xFF003731), Color(0xFF005049), Color(0xFF9CF1E5), Color(0xFF344B47), Color(0xFFD7F4EF))
    )
)

val LocalSubjectPalette = staticCompositionLocalOf {
    subjectPalettes.first().light
}

@Composable
fun subjectPaletteColors(paletteId: String): SubjectPaletteColors {
    val isDark = isSystemInDarkTheme()
    val palette = subjectPalettes.firstOrNull { it.id == paletteId } ?: subjectPalettes.first()
    return if (isDark) palette.dark else palette.light
}

fun subjectPaletteName(paletteId: String): String =
    subjectPalettes.firstOrNull { it.id == paletteId }?.name ?: subjectPalettes.first().name

fun allSubjectPaletteIds(): List<String> = subjectPalettes.map { it.id }
