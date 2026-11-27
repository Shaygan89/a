package com.example.studenthelper.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.Dispatchers
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException

private val Context.studentDataStore by preferencesDataStore(name = "student_helper_tasks")
private val TASKS_JSON_KEY = stringPreferencesKey("tasks_json")
private val SUBJECTS_JSON_KEY = stringPreferencesKey("subjects_json")
private val LANGUAGE_KEY = stringPreferencesKey("language")
private const val SUBJECT_ENTRIES_KEY_PREFIX = "subject_entries_"

enum class TaskType {
    HOMEWORK,
    EXAM
}

data class StudyTask(
    val id: String,
    val title: String,
    val type: TaskType,
    val dueDateEpochDay: Long,
    val isCompleted: Boolean = false
)

/**
 * Stores the complete task list in app-private DataStore storage.
 * DataStore writes are transactional and run away from the UI thread.
 */
class TaskStorage(context: Context) {
    private val dataStore = context.applicationContext.studentDataStore

    val tasks: Flow<List<StudyTask>> = dataStore.data
        .catch { error ->
            if (error is IOException) {
                emit(emptyPreferences())
            } else {
                throw error
            }
        }
        .map { preferences -> decodeTasks(preferences[TASKS_JSON_KEY]) }
        // JSON parsing can become noticeable as the task list grows. Keep it off
        // the UI thread so the first screen frame and scrolling stay responsive.
        .flowOn(Dispatchers.Default)

    val subjects: Flow<List<StudySubject>> = dataStore.data
        .catch { error ->
            if (error is IOException) emit(emptyPreferences()) else throw error
        }
        .map { preferences -> decodeSubjects(preferences[SUBJECTS_JSON_KEY]) }
        .flowOn(Dispatchers.Default)

    fun subjectEntries(subjectId: String): Flow<List<SubjectEntry>> {
        val key = subjectEntriesKey(subjectId)
        return dataStore.data
            .catch { error ->
                if (error is IOException) emit(emptyPreferences()) else throw error
            }
            .map { preferences -> decodeSubjectEntries(preferences[key]) }
            .flowOn(Dispatchers.Default)
    }

    val language: Flow<String> = dataStore.data.map { it[LANGUAGE_KEY] ?: "en" }

    suspend fun setLanguage(language: String) {
        dataStore.edit { it[LANGUAGE_KEY] = if (language == "fa") "fa" else "en" }
    }

    suspend fun addSubject(subject: StudySubject) {
        require(subject.name.isNotBlank())
        dataStore.edit { preferences ->
            val current = decodeSubjects(preferences[SUBJECTS_JSON_KEY])
            require(current.none { it.name.equals(subject.name.trim(), ignoreCase = true) }) {
                "A subject with this name already exists"
            }
            preferences[SUBJECTS_JSON_KEY] = encodeSubjects(current + subject.copy(name = subject.name.trim()))
        }
    }

    suspend fun updateSubject(subject: StudySubject) {
        require(subject.name.isNotBlank())
        dataStore.edit { preferences ->
            val current = decodeSubjects(preferences[SUBJECTS_JSON_KEY])
            require(current.none { it.id != subject.id && it.name.equals(subject.name.trim(), ignoreCase = true) }) {
                "A subject with this name already exists"
            }
            preferences[SUBJECTS_JSON_KEY] = encodeSubjects(
                current.map { if (it.id == subject.id) subject.copy(name = subject.name.trim()) else it }
            )
        }
    }

    suspend fun deleteSubject(subjectId: String) {
        dataStore.edit { preferences ->
            val current = decodeSubjects(preferences[SUBJECTS_JSON_KEY])
            preferences[SUBJECTS_JSON_KEY] = encodeSubjects(current.filterNot { it.id == subjectId })
            preferences.remove(subjectEntriesKey(subjectId))
        }
    }

    suspend fun addSubjectEntry(subjectId: String, entry: SubjectEntry) {
        validateSubjectEntry(entry)
        val key = subjectEntriesKey(subjectId)
        dataStore.edit { preferences ->
            val current = decodeSubjectEntries(preferences[key])
            preferences[key] = encodeSubjectEntries(current + entry)
        }
    }

    suspend fun deleteSubjectEntry(subjectId: String, entryId: String) {
        val key = subjectEntriesKey(subjectId)
        dataStore.edit { preferences ->
            val current = decodeSubjectEntries(preferences[key])
            preferences[key] = encodeSubjectEntries(current.filterNot { it.id == entryId })
        }
    }

    suspend fun exportBackup(): String {
        val preferences = dataStore.data.first()
        val savedSubjects = decodeSubjects(preferences[SUBJECTS_JSON_KEY])
        val subjectArray = JSONArray().apply {
            savedSubjects.forEach { subject ->
                put(
                    JSONObject()
                        .put("id", subject.id)
                        .put("name", subject.name)
                        .put("paletteId", subject.paletteId)
                        .put("entries", JSONArray(preferences[subjectEntriesKey(subject.id)] ?: "[]"))
                )
            }
        }
        return JSONObject()
            .put("format", "student_helper_backup")
            .put("version", 1)
            .put("tasks", JSONArray(encodeTasks(decodeTasks(preferences[TASKS_JSON_KEY]))))
            .put("subjects", subjectArray)
            .toString()
    }

    suspend fun importBackup(json: String) {
        val trimmed = json.trim()
        if (trimmed.startsWith("[")) {
            // Keep compatibility with task-only backups created by older app versions.
            val importedTasks = decodeTasks(trimmed)
            require(JSONArray(trimmed).length() == importedTasks.size) { "Invalid task backup" }
            dataStore.edit { it[TASKS_JSON_KEY] = encodeTasks(importedTasks) }
            return
        }

        val backup = JSONObject(trimmed)
        require(backup.optString("format") == "student_helper_backup") { "Unsupported backup format" }
        require(backup.optInt("version", -1) == 1) { "Unsupported backup version" }
        val taskArray = backup.getJSONArray("tasks")
        val importedTasks = decodeTasks(taskArray.toString())
        require(taskArray.length() == importedTasks.size) { "Invalid tasks in backup" }
        val subjectArray = backup.getJSONArray("subjects")
        val importedSubjects = mutableListOf<StudySubject>()
        val importedEntries = mutableMapOf<String, List<SubjectEntry>>()
        for (index in 0 until subjectArray.length()) {
            val item = subjectArray.getJSONObject(index)
            val id = item.getString("id").trim()
            val name = item.getString("name").trim()
            require(id.isNotBlank() && name.isNotBlank()) { "Invalid subject in backup" }
            val subject = StudySubject(id, name, item.optString("paletteId", "terracotta"))
            require(importedSubjects.none { it.id == id || it.name.equals(name, ignoreCase = true) }) {
                "Duplicate subject in backup"
            }
            val entriesArray = item.getJSONArray("entries")
            val entries = decodeSubjectEntries(entriesArray.toString())
            require(entriesArray.length() == entries.size) { "Invalid subject entries in backup" }
            importedSubjects += subject
            importedEntries[id] = entries
        }

        dataStore.edit { preferences ->
            decodeSubjects(preferences[SUBJECTS_JSON_KEY]).forEach { oldSubject ->
                preferences.remove(subjectEntriesKey(oldSubject.id))
            }
            preferences[TASKS_JSON_KEY] = encodeTasks(importedTasks)
            preferences[SUBJECTS_JSON_KEY] = encodeSubjects(importedSubjects)
            importedEntries.forEach { (subjectId, entries) ->
                preferences[subjectEntriesKey(subjectId)] = encodeSubjectEntries(entries)
            }
        }
    }

    suspend fun resetAllData() {
        dataStore.edit { preferences ->
            decodeSubjects(preferences[SUBJECTS_JSON_KEY]).forEach { subject ->
                preferences.remove(subjectEntriesKey(subject.id))
            }
            preferences[TASKS_JSON_KEY] = "[]"
            preferences[SUBJECTS_JSON_KEY] = "[]"
        }
    }

    suspend fun add(task: StudyTask) {
        changeTasks { current ->
            current.filterNot { it.id == task.id } + task
        }
    }

    suspend fun setCompleted(taskId: String, completed: Boolean) {
        changeTasks { current ->
            current.map { task ->
                if (task.id == taskId) task.copy(isCompleted = completed) else task
            }
        }
    }

    suspend fun rename(taskId: String, newTitle: String) {
        changeTasks { current ->
            current.map { task ->
                if (task.id == taskId) task.copy(title = newTitle) else task
            }
        }
    }

    suspend fun delete(taskId: String) {
        changeTasks { current -> current.filterNot { it.id == taskId } }
    }

    private suspend fun changeTasks(transform: (List<StudyTask>) -> List<StudyTask>) {
        dataStore.edit { preferences ->
            val current = decodeTasks(preferences[TASKS_JSON_KEY])
            preferences[TASKS_JSON_KEY] = encodeTasks(transform(current))
        }
    }

    private fun subjectEntriesKey(subjectId: String) =
        stringPreferencesKey("$SUBJECT_ENTRIES_KEY_PREFIX$subjectId")
}


private fun encodeTasks(tasks: List<StudyTask>): String {
    val array = JSONArray()

    tasks.forEach { task ->
        val item = JSONObject()
            .put("id", task.id)
            .put("title", task.title)
            .put("type", task.type.name)
            .put("dueDateEpochDay", task.dueDateEpochDay)
            .put("completed", task.isCompleted)

        array.put(item)
    }

    return array.toString()
}

private fun decodeTasks(json: String?): List<StudyTask> {
    if (json.isNullOrBlank()) return emptyList()

    return try {
        val array = JSONArray(json)
        buildList {
            for (index in 0 until array.length()) {
                val item = array.optJSONObject(index) ?: continue
                val id = item.optString("id").trim()
                val title = item.optString("title").trim()
                val type = runCatching {
                    TaskType.valueOf(item.optString("type"))
                }.getOrNull() ?: continue
                val dueDate = item.optLong("dueDateEpochDay", Long.MIN_VALUE)

                if (id.isBlank() || title.isBlank() || dueDate == Long.MIN_VALUE) continue

                add(
                    StudyTask(
                        id = id,
                        title = title,
                        type = type,
                        dueDateEpochDay = dueDate,
                        isCompleted = item.optBoolean("completed", false)
                    )
                )
            }
        }
    } catch (_: Exception) {
        emptyList()
    }
}

private fun encodeSubjects(subjects: List<StudySubject>): String = JSONArray().apply {
    subjects.forEach { subject ->
        put(JSONObject().put("id", subject.id).put("name", subject.name).put("paletteId", subject.paletteId))
    }
}.toString()

private fun decodeSubjects(json: String?): List<StudySubject> {
    if (json.isNullOrBlank()) return emptyList()
    return runCatching {
        val array = JSONArray(json)
        buildList {
            for (index in 0 until array.length()) {
                val item = array.optJSONObject(index) ?: continue
                val id = item.optString("id").trim()
                val name = item.optString("name").trim()
                val paletteId = item.optString("paletteId", "terracotta")
                if (id.isNotBlank() && name.isNotBlank()) add(StudySubject(id, name, paletteId))
            }
        }
    }.getOrDefault(emptyList())
}

private fun encodeSubjectEntries(entries: List<SubjectEntry>): String = JSONArray().apply {
    entries.forEach { entry ->
        put(
            JSONObject()
                .put("id", entry.id)
                .put("type", entry.type.name)
                .put("score", entry.score ?: JSONObject.NULL)
                .put("pointValue", entry.pointValue ?: JSONObject.NULL)
                .put("pointCount", entry.pointCount)
                .put("note", entry.note)
                .put("createdAtEpochMillis", entry.createdAtEpochMillis)
        )
    }
}.toString()

private fun decodeSubjectEntries(json: String?): List<SubjectEntry> {
    if (json.isNullOrBlank()) return emptyList()
    return runCatching {
        val array = JSONArray(json)
        buildList {
            for (index in 0 until array.length()) {
                val item = array.optJSONObject(index) ?: continue
                val id = item.optString("id").trim()
                val type = runCatching { SubjectEntryType.valueOf(item.optString("type")) }.getOrNull() ?: continue
                val score = if (item.isNull("score")) null else item.optDouble("score", Double.NaN)
                val pointValue = if (item.isNull("pointValue")) null else item.optDouble("pointValue", Double.NaN)
                val pointCount = item.optInt("pointCount", 0)
                val createdAt = item.optLong("createdAtEpochMillis", Long.MIN_VALUE)
                val valid = when (type) {
                    SubjectEntryType.CLASS_ACTIVITY, SubjectEntryType.EXAM -> score != null && score.isFinite() && score in 0.0..20.0
                    SubjectEntryType.POSITIVE_POINT, SubjectEntryType.NEGATIVE_POINT ->
                        pointValue != null && pointValue.isFinite() && pointValue in 0.0..20.0 && pointCount > 0
                }
                if (id.isBlank() || createdAt == Long.MIN_VALUE || !valid) continue
                add(
                    SubjectEntry(
                        id = id,
                        type = type,
                        score = score,
                        pointValue = pointValue,
                        pointCount = pointCount,
                        note = item.optString("note", ""),
                        createdAtEpochMillis = createdAt
                    )
                )
            }
        }
    }.getOrDefault(emptyList())
}

private fun validateSubjectEntry(entry: SubjectEntry) {
    require(entry.id.isNotBlank())
    when (entry.type) {
        SubjectEntryType.CLASS_ACTIVITY, SubjectEntryType.EXAM ->
            require(entry.score != null && entry.score.isFinite() && entry.score in 0.0..20.0)
        SubjectEntryType.POSITIVE_POINT, SubjectEntryType.NEGATIVE_POINT ->
            require(entry.pointValue != null && entry.pointValue.isFinite() && entry.pointValue in 0.0..20.0 && entry.pointCount > 0)
    }
}
