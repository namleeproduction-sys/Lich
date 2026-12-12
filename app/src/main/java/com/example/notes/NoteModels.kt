package com.example.notes

import androidx.annotation.Keep
import com.example.model.SolarDate
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.util.Locale

enum class NoteCategory(val label: String) {
    TASK("Công việc"),
    NOTE("Ghi chú"),
    EVENT("Sự kiện");

    companion object {
        fun fromString(raw: String?): NoteCategory =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: TASK
    }
}

enum class NotePriority(val label: String) {
    LOW("Thấp"),
    NORMAL("Bình thường"),
    HIGH("Quan trọng");

    companion object {
        fun fromString(raw: String?): NotePriority =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: NORMAL
    }
}

enum class NoteFilter(val label: String) {
    ALL("Tất cả"),
    TODAY("Hôm nay"),
    PENDING("Chưa xong"),
    REMINDERS("Nhắc nhở"),
    COMPLETED("Đã xong"),
}

@Keep
@IgnoreExtraProperties
data class CalendarNote(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val content: String = "",
    val dateKey: String = "",
    val category: String = NoteCategory.TASK.name,
    val priority: String = NotePriority.NORMAL.name,
    val completed: Boolean = false,
    val reminderEnabled: Boolean = false,
    val reminderHour: Int = 8,
    val reminderMinute: Int = 0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun categoryEnum(): NoteCategory = NoteCategory.fromString(category)
    fun priorityEnum(): NotePriority = NotePriority.fromString(priority)

    fun toSolarDate(): SolarDate? = parseDateKey(dateKey)

    fun formattedReminderTime(): String =
        String.format(Locale.US, "%02d:%02d", reminderHour.coerceIn(0, 23), reminderMinute.coerceIn(0, 59))
}

data class NoteDraft(
    val title: String,
    val content: String,
    val dateKey: String,
    val category: NoteCategory,
    val priority: NotePriority,
    val reminderEnabled: Boolean,
    val reminderHour: Int,
    val reminderMinute: Int,
)

fun SolarDate.toDateKey(): String =
    String.format(Locale.US, "%04d-%02d-%02d", year.coerceIn(1, 9999), month.coerceIn(1, 12), day.coerceIn(1, 31))

fun parseDateKey(dateKey: String): SolarDate? {
    val parts = dateKey.split("-")
    if (parts.size != 3) return null
    val year = parts[0].toIntOrNull() ?: return null
    val month = parts[1].toIntOrNull() ?: return null
    val day = parts[2].toIntOrNull() ?: return null
    if (year !in 1..9999 || month !in 1..12 || day !in 1..31) return null
    return SolarDate(day = day, month = month, year = year)
}
