package com.example.notes

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.calendar.VietnameseLunarCalendar
import com.example.model.SolarDate
import com.example.reminder.ReminderScheduler
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class NotesUiState(
    val notes: List<CalendarNote> = emptyList(),
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val selectedFilter: NoteFilter = NoteFilter.ALL,
    val searchQuery: String = "",
    val todayDateKey: String = VietnameseLunarCalendar.todayVietnam().toDateKey(),
) {
    val notesByDateKey: Map<String, List<CalendarNote>>
        get() = notes.groupBy { it.dateKey }

    val pendingCount: Int
        get() = notes.count { !it.completed }

    val todayPendingCount: Int
        get() = notes.count { !it.completed && it.dateKey == todayDateKey }

    val activeReminderCount: Int
        get() = notes.count { !it.completed && it.reminderEnabled }

    val filteredNotes: List<CalendarNote>
        get() {
            val query = searchQuery.trim().lowercase()
            return notes.filter { note ->
                val matchesFilter = when (selectedFilter) {
                    NoteFilter.ALL -> true
                    NoteFilter.TODAY -> note.dateKey == todayDateKey
                    NoteFilter.PENDING -> !note.completed
                    NoteFilter.REMINDERS -> note.reminderEnabled && !note.completed
                    NoteFilter.COMPLETED -> note.completed
                }
                val matchesQuery = query.isEmpty() ||
                    note.title.lowercase().contains(query) ||
                    note.content.lowercase().contains(query) ||
                    note.dateKey.contains(query) ||
                    note.categoryEnum().label.lowercase().contains(query)
                matchesFilter && matchesQuery
            }
        }
}

class NotesViewModel(
    private val repository: NoteRepository,
    private val userId: String,
    appContext: Context,
) : ViewModel() {

    private val applicationContext = appContext.applicationContext
    private val _isLoading = MutableStateFlow(true)
    private val _isSaving = MutableStateFlow(false)
    private val _errorMessage = MutableStateFlow<String?>(null)
    private val _selectedFilter = MutableStateFlow(NoteFilter.ALL)
    private val _searchQuery = MutableStateFlow("")

    private val notesStream: StateFlow<List<CalendarNote>> = repository.observeNotes(userId)
        .onEach { list ->
            _isLoading.value = false
            _errorMessage.value = null
            ReminderScheduler.syncReminders(applicationContext, list)
        }
        .catch { cause ->
            if (cause is CancellationException) throw cause
            _isLoading.value = false
            _errorMessage.value = mapFirestoreErrorToVietnamese(cause)
            emit(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    private val metaState = combine(
        _isLoading,
        _isSaving,
        _errorMessage,
        _selectedFilter,
        _searchQuery,
    ) { isLoading, isSaving, error, filter, query ->
        MetaFields(isLoading, isSaving, error, filter, query)
    }

    val uiState: StateFlow<NotesUiState> = combine(
        notesStream,
        metaState,
    ) { notes, meta ->
        NotesUiState(
            notes = notes,
            isLoading = meta.isLoading,
            isSaving = meta.isSaving,
            errorMessage = meta.error,
            selectedFilter = meta.filter,
            searchQuery = meta.query,
            todayDateKey = VietnameseLunarCalendar.todayVietnam().toDateKey(),
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = NotesUiState(),
    )

    fun setFilter(filter: NoteFilter) {
        _selectedFilter.value = filter
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun clearError() {
        _errorMessage.value = null
    }

    fun saveNote(
        editingNote: CalendarNote?,
        draft: NoteDraft,
        onComplete: (Boolean, String) -> Unit,
    ) {
        viewModelScope.launch {
            _isSaving.value = true
            val result = if (editingNote == null) {
                repository.addNote(userId, draft)
            } else {
                repository.updateNote(
                    userId = userId,
                    noteId = editingNote.id,
                    draft = draft,
                    completed = editingNote.completed,
                )
            }
            _isSaving.value = false

            result.fold(
                onSuccess = { saved ->
                    if (saved.reminderEnabled && !saved.completed) {
                        ReminderScheduler.scheduleReminder(applicationContext, saved)
                    } else {
                        ReminderScheduler.cancelReminder(applicationContext, saved.id)
                    }
                    val message = if (editingNote == null) {
                        if (saved.reminderEnabled) {
                            "Đã thêm ghi chú và đặt nhắc nhở lúc ${saved.formattedReminderTime()}."
                        } else {
                            "Đã lưu ghi chú mới."
                        }
                    } else {
                        "Đã cập nhật ghi chú."
                    }
                    onComplete(true, message)
                },
                onFailure = { error ->
                    val message = mapFirestoreErrorToVietnamese(error)
                    _errorMessage.value = message
                    onComplete(false, message)
                },
            )
        }
    }

    fun toggleCompleted(
        note: CalendarNote,
        onComplete: (Boolean, String) -> Unit = { _, _ -> },
    ) {
        viewModelScope.launch {
            val nextCompleted = !note.completed
            val result = repository.toggleCompleted(userId, note.id, nextCompleted)
            result.fold(
                onSuccess = {
                    val updatedNote = note.copy(completed = nextCompleted)
                    if (nextCompleted) {
                        ReminderScheduler.cancelReminder(applicationContext, note.id)
                    } else if (updatedNote.reminderEnabled) {
                        ReminderScheduler.scheduleReminder(applicationContext, updatedNote)
                    }
                    val msg = if (nextCompleted) "Đã đánh dấu hoàn thành." else "Đã mở lại công việc."
                    onComplete(true, msg)
                },
                onFailure = { error ->
                    val msg = mapFirestoreErrorToVietnamese(error)
                    _errorMessage.value = msg
                    onComplete(false, msg)
                },
            )
        }
    }

    fun deleteNote(
        note: CalendarNote,
        onComplete: (Boolean, String) -> Unit = { _, _ -> },
    ) {
        viewModelScope.launch {
            val result = repository.deleteNote(userId, note.id)
            result.fold(
                onSuccess = {
                    ReminderScheduler.cancelReminder(applicationContext, note.id)
                    onComplete(true, "Đã xóa ghi chú.")
                },
                onFailure = { error ->
                    val msg = mapFirestoreErrorToVietnamese(error)
                    _errorMessage.value = msg
                    onComplete(false, msg)
                },
            )
        }
    }

    fun notesForDate(date: SolarDate): List<CalendarNote> {
        val key = date.toDateKey()
        return uiState.value.notesByDateKey[key].orEmpty()
    }

    private fun mapFirestoreErrorToVietnamese(cause: Throwable): String {
        return when {
            cause is IllegalArgumentException && !cause.message.isNullOrBlank() ->
                cause.message!!
            cause is FirebaseFirestoreException &&
                cause.code == FirebaseFirestoreException.Code.PERMISSION_DENIED ->
                "Không có quyền truy cập dữ liệu ghi chú. Vui lòng đăng nhập lại."
            cause is FirebaseFirestoreException &&
                cause.code == FirebaseFirestoreException.Code.UNAVAILABLE ->
                "Mất kết nối mạng. Thay đổi sẽ tự động đồng bộ khi có mạng."
            else ->
                "Không thể đồng bộ ghi chú lúc này. Vui lòng thử lại."
        }
    }

    private data class MetaFields(
        val isLoading: Boolean,
        val isSaving: Boolean,
        val error: String?,
        val filter: NoteFilter,
        val query: String,
    )
}
