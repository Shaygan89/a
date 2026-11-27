package com.example.studenthelper.data

data class StudySubject(
    val id: String,
    val name: String,
    val paletteId: String
)

enum class SubjectEntryType {
    CLASS_ACTIVITY,
    EXAM,
    POSITIVE_POINT,
    NEGATIVE_POINT
}

/**
 * Regular entries store a score out of 20. Point entries store a positive
 * point value and a positive count; their type determines the sign.
 */
data class SubjectEntry(
    val id: String,
    val type: SubjectEntryType,
    val score: Double? = null,
    val pointValue: Double? = null,
    val pointCount: Int = 0,
    val note: String = "",
    val createdAtEpochMillis: Long
)

data class SubjectScoreSummary(
    val overallPercent: Float,
    val classAverage: Double?,
    val examAverage: Double?
)

/**
 * Overall = clamp((sum of regular scores + signed point adjustments) /
 * (20 * max(regular score count, 1)) * 100, 0, 100).
 * A point adjustment is point value * count, positive for bonuses and
 * negative for penalties. Class and exam averages exclude point entries.
 */
fun summarizeSubjectEntries(entries: List<SubjectEntry>): SubjectScoreSummary {
    val classEntries = entries.filter { it.type == SubjectEntryType.CLASS_ACTIVITY }
    val examEntries = entries.filter { it.type == SubjectEntryType.EXAM }
    val regularEntries = classEntries + examEntries
    val regularScoreTotal = regularEntries.sumOf { it.score ?: 0.0 }
    val pointAdjustment = entries.sumOf { entry ->
        val sign = when (entry.type) {
            SubjectEntryType.POSITIVE_POINT -> 1.0
            SubjectEntryType.NEGATIVE_POINT -> -1.0
            else -> 0.0
        }
        sign * (entry.pointValue ?: 0.0) * entry.pointCount
    }
    val denominator = 20.0 * regularEntries.size.coerceAtLeast(1)
    val overallPercent = (((regularScoreTotal + pointAdjustment) / denominator) * 100.0)
        .coerceIn(0.0, 100.0)
        .toFloat()

    return SubjectScoreSummary(
        overallPercent = overallPercent,
        classAverage = classEntries.mapNotNull { it.score }.averageOrNull(),
        examAverage = examEntries.mapNotNull { it.score }.averageOrNull()
    )
}

private fun List<Double>.averageOrNull(): Double? = if (isEmpty()) null else average()
