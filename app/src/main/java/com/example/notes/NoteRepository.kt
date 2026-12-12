package com.example.notes

import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class NoteRepository(
    private val db: FirebaseFirestore,
) {
    private val dateKeyRegex = Regex("^[0-9]{4}-[0-9]{2}-[0-9]{2}$")

    private fun notesCollection(userId: String) =
        db.collection("users").document(userId).collection("calendarNotes")

    private fun collectionPath(userId: String) = "users/$userId/calendarNotes"

    fun observeNotes(userId: String): Flow<List<CalendarNote>> {
        if (userId.isBlank()) return emptyFlow()
        val path = collectionPath(userId)
        return notesCollection(userId)
            .orderBy("dateKey", Query.Direction.ASCENDING)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    CalendarNote::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                ).sortedWith(
                    compareBy<CalendarNote> { it.completed }
                        .thenBy { it.dateKey }
                        .thenBy { if (it.reminderEnabled) 0 else 1 }
                        .thenBy { it.reminderHour * 60 + it.reminderMinute }
                        .thenByDescending { it.priorityEnum().ordinal }
                )
            }
            .catch { cause ->
                if (cause is CancellationException) throw cause
                if (cause is Exception) {
                    handleFirestoreError(cause, OperationType.LIST, path)
                }
                throw cause
            }
    }

    suspend fun addNote(userId: String, draft: NoteDraft): Result<CalendarNote> {
        if (userId.isBlank()) {
            return Result.failure(IllegalStateException("Vui lòng đăng nhập để lưu ghi chú."))
        }
        val validated = validateDraft(draft)
            ?: return Result.failure(IllegalArgumentException("Tiêu đề ghi chú không hợp lệ (1–120 ký tự)."))

        val colRef = notesCollection(userId)
        val docRef = colRef.document()
        val path = "${collectionPath(userId)}/${docRef.id}"

        val payload = hashMapOf<String, Any>(
            "userId" to userId,
            "title" to validated.title,
            "content" to validated.content,
            "dateKey" to validated.dateKey,
            "category" to validated.category.name,
            "priority" to validated.priority.name,
            "completed" to false,
            "reminderEnabled" to validated.reminderEnabled,
            "reminderHour" to validated.reminderHour,
            "reminderMinute" to validated.reminderMinute,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
        )

        return try {
            docRef.set(payload).await()
            val saved = CalendarNote(
                id = docRef.id,
                userId = userId,
                title = validated.title,
                content = validated.content,
                dateKey = validated.dateKey,
                category = validated.category.name,
                priority = validated.priority.name,
                completed = false,
                reminderEnabled = validated.reminderEnabled,
                reminderHour = validated.reminderHour,
                reminderMinute = validated.reminderMinute,
            )
            Result.success(saved)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateNote(
        userId: String,
        noteId: String,
        draft: NoteDraft,
        completed: Boolean,
    ): Result<CalendarNote> {
        if (userId.isBlank() || noteId.isBlank()) {
            return Result.failure(IllegalStateException("Không xác định được ghi chú cần cập nhật."))
        }
        val validated = validateDraft(draft)
            ?: return Result.failure(IllegalArgumentException("Tiêu đề ghi chú không hợp lệ (1–120 ký tự)."))

        val docRef = notesCollection(userId).document(noteId)
        val path = "${collectionPath(userId)}/$noteId"

        val updates = hashMapOf<String, Any>(
            "title" to validated.title,
            "content" to validated.content,
            "dateKey" to validated.dateKey,
            "category" to validated.category.name,
            "priority" to validated.priority.name,
            "completed" to completed,
            "reminderEnabled" to validated.reminderEnabled,
            "reminderHour" to validated.reminderHour,
            "reminderMinute" to validated.reminderMinute,
            "updatedAt" to FieldValue.serverTimestamp(),
        )

        return try {
            docRef.update(updates).await()
            val updated = CalendarNote(
                id = noteId,
                userId = userId,
                title = validated.title,
                content = validated.content,
                dateKey = validated.dateKey,
                category = validated.category.name,
                priority = validated.priority.name,
                completed = completed,
                reminderEnabled = validated.reminderEnabled,
                reminderHour = validated.reminderHour,
                reminderMinute = validated.reminderMinute,
            )
            Result.success(updated)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleCompleted(
        userId: String,
        noteId: String,
        completed: Boolean,
    ): Result<Unit> {
        if (userId.isBlank() || noteId.isBlank()) {
            return Result.failure(IllegalStateException("Thiếu thông tin ghi chú."))
        }
        val path = "${collectionPath(userId)}/$noteId"
        return try {
            notesCollection(userId).document(noteId).update(
                mapOf(
                    "completed" to completed,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteNote(
        userId: String,
        noteId: String,
    ): Result<Unit> {
        if (userId.isBlank() || noteId.isBlank()) {
            return Result.failure(IllegalStateException("Thiếu thông tin ghi chú."))
        }
        val path = "${collectionPath(userId)}/$noteId"
        return try {
            notesCollection(userId).document(noteId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    private fun validateDraft(draft: NoteDraft): NoteDraft? {
        val cleanTitle = draft.title.trim()
        val cleanContent = draft.content.trim().take(2000)
        if (cleanTitle.isEmpty() || cleanTitle.length > 120) return null
        if (!dateKeyRegex.matches(draft.dateKey)) return null
        return draft.copy(
            title = cleanTitle,
            content = cleanContent,
            reminderHour = draft.reminderHour.coerceIn(0, 23),
            reminderMinute = draft.reminderMinute.coerceIn(0, 59),
        )
    }
}
