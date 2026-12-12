package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.calendar.VietnameseLunarCalendar
import com.example.model.SolarDate
import com.example.notes.CalendarNote
import com.example.notes.NoteCategory
import com.example.notes.NoteDraft
import com.example.notes.NotePriority
import com.example.notes.toDateKey
import com.example.ui.theme.LocalCalendarColors
import java.util.Locale

private val QUICK_TIME_PRESETS = listOf(
    7 to 0,
    9 to 0,
    14 to 0,
    20 to 0,
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NoteEditorDialog(
    initialDate: SolarDate,
    editingNote: CalendarNote? = null,
    isSaving: Boolean = false,
    onDismiss: () -> Unit,
    onSave: (NoteDraft) -> Unit,
) {
    val context = LocalContext.current
    val ext = LocalCalendarColors.current

    var title by remember(editingNote) { mutableStateOf(editingNote?.title.orEmpty()) }
    var content by remember(editingNote) { mutableStateOf(editingNote?.content.orEmpty()) }
    var selectedDate by remember(editingNote, initialDate) {
        mutableStateOf(editingNote?.toSolarDate() ?: initialDate)
    }
    var category by remember(editingNote) {
        mutableStateOf(editingNote?.categoryEnum() ?: NoteCategory.TASK)
    }
    var priority by remember(editingNote) {
        mutableStateOf(editingNote?.priorityEnum() ?: NotePriority.NORMAL)
    }
    var reminderEnabled by remember(editingNote) {
        mutableStateOf(editingNote?.reminderEnabled ?: false)
    }
    var reminderHour by remember(editingNote) {
        mutableIntStateOf(editingNote?.reminderHour ?: 8)
    }
    var reminderMinute by remember(editingNote) {
        mutableIntStateOf(editingNote?.reminderMinute ?: 0)
    }
    var showDatePicker by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }
    var notificationPermissionDenied by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        notificationPermissionDenied = !granted
    }

    val dayInfo = remember(selectedDate) {
        VietnameseLunarCalendar.getFullDayInfo(selectedDate)
    }

    if (showDatePicker) {
        QuickDateJumpDialog(
            initialDate = selectedDate,
            onDismiss = { showDatePicker = false },
            onConfirm = { picked ->
                selectedDate = picked
                showDatePicker = false
            },
        )
    }

    AlertDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        title = {
            Text(
                text = if (editingNote == null) "Thêm ghi chú & nhắc nhở" else "Chỉnh sửa ghi chú",
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { next ->
                        if (next.length <= 120) {
                            title = next
                            validationError = null
                        }
                    },
                    label = { Text("Tiêu đề *") },
                    placeholder = { Text("VD: Cúng Rằm, Họp nhóm, Nộp báo cáo...") },
                    singleLine = true,
                    isError = validationError != null,
                    supportingText = {
                        if (validationError != null) {
                            Text(validationError!!)
                        } else {
                            Text("${title.trim().length}/120 ký tự")
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("note_title_input"),
                )

                OutlinedTextField(
                    value = content,
                    onValueChange = { next ->
                        if (next.length <= 2000) content = next
                    },
                    label = { Text("Nội dung chi tiết (không bắt buộc)") },
                    placeholder = { Text("Ghi chú địa điểm, danh sách việc cần chuẩn bị...") },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("note_content_input"),
                )

                // Date Picker Row with Solar + Lunar preview
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, ext.cardBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { showDatePicker = true }
                        .testTag("note_date_picker_row"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${dayInfo.weekdayName}, ${selectedDate.formatDdMmYyyy()}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "Âm lịch: ${dayInfo.lunarDate.formatFull()}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Text(
                            text = "Đổi ngày",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }

                // Category Chips
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Phân loại",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        NoteCategory.entries.forEach { option ->
                            FilterChip(
                                selected = category == option,
                                onClick = { category = option },
                                label = {
                                    Text(
                                        text = option.label,
                                        maxLines = 1,
                                        softWrap = false,
                                    )
                                },
                                modifier = Modifier.testTag("note_category_${option.name.lowercase()}"),
                            )
                        }
                    }
                }

                // Priority Chips
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Mức độ ưu tiên",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        NotePriority.entries.forEach { option ->
                            FilterChip(
                                selected = priority == option,
                                onClick = { priority = option },
                                label = {
                                    Text(
                                        text = option.label,
                                        maxLines = 1,
                                        softWrap = false,
                                    )
                                },
                                modifier = Modifier.testTag("note_priority_${option.name.lowercase()}"),
                            )
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // Reminder Toggle & Time Picker
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            tint = if (reminderEnabled) ext.jade else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                        Column {
                            Text(
                                text = "Nhắc nhở thông báo",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = if (reminderEnabled) {
                                    "Thông báo lúc ${String.format(Locale.US, "%02d:%02d", reminderHour, reminderMinute)}"
                                } else {
                                    "Bật để nhận chuông nhắc đúng giờ"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    Switch(
                        checked = reminderEnabled,
                        onCheckedChange = { checked ->
                            reminderEnabled = checked
                            if (checked && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                val granted = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.POST_NOTIFICATIONS,
                                ) == PackageManager.PERMISSION_GRANTED
                                if (!granted) {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    notificationPermissionDenied = false
                                }
                            }
                        },
                        modifier = Modifier.testTag("note_reminder_switch"),
                    )
                }

                AnimatedVisibility(visible = reminderEnabled) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (notificationPermissionDenied) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = "Chưa có quyền thông báo. Bạn có thể bật lại trong Cài đặt ứng dụng để nhận nhắc nhở.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.padding(10.dp),
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            TimeStepperBox(
                                label = "Giờ",
                                value = reminderHour,
                                onDecrement = { reminderHour = if (reminderHour <= 0) 23 else reminderHour - 1 },
                                onIncrement = { reminderHour = if (reminderHour >= 23) 0 else reminderHour + 1 },
                                modifier = Modifier.weight(1f),
                            )
                            TimeStepperBox(
                                label = "Phút",
                                value = reminderMinute,
                                onDecrement = {
                                    reminderMinute = when {
                                        reminderMinute >= 5 -> reminderMinute - 5
                                        reminderMinute == 0 -> 55
                                        else -> 0
                                    }
                                },
                                onIncrement = {
                                    reminderMinute = if (reminderMinute >= 55) 0 else reminderMinute + 5
                                },
                                modifier = Modifier.weight(1f),
                            )
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            QUICK_TIME_PRESETS.forEach { (h, m) ->
                                val selected = reminderHour == h && reminderMinute == m
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        reminderHour = h
                                        reminderMinute = m
                                    },
                                    label = {
                                        Text(
                                            text = String.format(Locale.US, "%02d:%02d", h, m),
                                            maxLines = 1,
                                            softWrap = false,
                                        )
                                    },
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isSaving,
                onClick = {
                    val cleanTitle = title.trim()
                    if (cleanTitle.isEmpty()) {
                        validationError = "Vui lòng nhập tiêu đề ghi chú hoặc công việc."
                        return@Button
                    }
                    onSave(
                        NoteDraft(
                            title = cleanTitle,
                            content = content.trim(),
                            dateKey = selectedDate.toDateKey(),
                            category = category,
                            priority = priority,
                            reminderEnabled = reminderEnabled,
                            reminderHour = reminderHour,
                            reminderMinute = reminderMinute,
                        )
                    )
                },
                modifier = Modifier.testTag("note_save_button"),
            ) {
                if (isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = if (editingNote == null) "Lưu ghi chú" else "Cập nhật",
                    maxLines = 1,
                    softWrap = false,
                )
            }
        },
        dismissButton = {
            TextButton(
                enabled = !isSaving,
                onClick = onDismiss,
            ) {
                Text("Hủy")
            }
        },
    )
}

@Composable
private fun TimeStepperBox(
    label: String,
    value: Int,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, LocalCalendarColors.current.cardBorder),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                IconButton(
                    onClick = onDecrement,
                    modifier = Modifier.size(40.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Remove,
                        contentDescription = "Giảm $label",
                        modifier = Modifier.size(18.dp),
                    )
                }
                Text(
                    text = String.format(Locale.US, "%02d", value),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
                IconButton(
                    onClick = onIncrement,
                    modifier = Modifier.size(40.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Tăng $label",
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}
