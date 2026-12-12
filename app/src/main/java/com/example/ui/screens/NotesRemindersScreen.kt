package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EventNote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.auth.GoogleSignInButton
import com.example.calendar.VietnameseLunarCalendar
import com.example.model.SolarDate
import com.example.notes.CalendarNote
import com.example.notes.NoteCategory
import com.example.notes.NoteFilter
import com.example.notes.NotePriority
import com.example.notes.NotesUiState
import com.example.ui.theme.LocalAdaptiveMetrics
import com.example.ui.theme.LocalCalendarColors

@Composable
fun NotesAuthGateScreen(
    isSigningIn: Boolean,
    authErrorMessage: String?,
    onSignInClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val metrics = LocalAdaptiveMetrics.current
    val ext = LocalCalendarColors.current

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = metrics.horizontalPadding, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Card(
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, ext.cardBorder),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(64.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.EventNote,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(34.dp),
                            )
                        }
                    }

                    Text(
                        text = "Ghi chú & Nhắc nhở công việc",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )

                    Text(
                        text = "Đăng nhập bằng tài khoản Google để tạo ghi chú gắn liền với ngày Dương lịch – Âm lịch, đặt chuông nhắc nhở công việc và sao lưu an toàn trên đám mây.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        FeatureBenefitRow(
                            icon = Icons.Rounded.TaskAlt,
                            text = "Quản lý công việc, sự kiện, ngày giỗ chạp và lịch hẹn theo từng ngày",
                        )
                        FeatureBenefitRow(
                            icon = Icons.Rounded.NotificationsActive,
                            text = "Đặt lịch thông báo nhắc nhở đúng giờ ngay trên điện thoại",
                        )
                        FeatureBenefitRow(
                            icon = Icons.Rounded.CheckCircle,
                            text = "Đồng bộ và bảo vệ dữ liệu riêng tư theo tài khoản Google của bạn",
                        )
                    }

                    if (!authErrorMessage.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = authErrorMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(12.dp),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    GoogleSignInButton(
                        isLoading = isSigningIn,
                        onClick = onSignInClick,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
private fun FeatureBenefitRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
) {
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = LocalCalendarColors.current.jade,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(18.dp),
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
fun NotesRemindersScreen(
    uiState: NotesUiState,
    userDisplayName: String,
    userEmail: String,
    onAddClick: () -> Unit,
    onEditClick: (CalendarNote) -> Unit,
    onToggleCompleted: (CalendarNote) -> Unit,
    onDeleteNote: (CalendarNote) -> Unit,
    onOpenNoteDate: (SolarDate) -> Unit,
    onSelectFilter: (NoteFilter) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSignOutClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val metrics = LocalAdaptiveMetrics.current
    var pendingDeleteNote by remember { mutableStateOf<CalendarNote?>(null) }

    pendingDeleteNote?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDeleteNote = null },
            title = { Text("Xóa ghi chú này?") },
            text = {
                Text("Ghi chú “${target.title}” và lịch nhắc nhở đi kèm sẽ bị xóa vĩnh viễn.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteNote(target)
                        pendingDeleteNote = null
                    },
                    modifier = Modifier.testTag("confirm_delete_note_button"),
                ) {
                    Text("Xóa")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteNote = null }) {
                    Text("Hủy")
                }
            },
        )
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        if (metrics.useTwoPaneLayout) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = metrics.contentMaxWidth)
                    .padding(horizontal = metrics.horizontalPadding, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Column(
                    modifier = Modifier
                        .weight(0.42f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    NotesHeaderSection(
                        userDisplayName = userDisplayName,
                        userEmail = userEmail,
                        uiState = uiState,
                        onAddClick = onAddClick,
                        onSignOutClick = onSignOutClick,
                        onSearchQueryChange = onSearchQueryChange,
                        onSelectFilter = onSelectFilter,
                    )
                }

                Box(modifier = Modifier.weight(0.58f)) {
                    NotesListContent(
                        uiState = uiState,
                        onAddClick = onAddClick,
                        onEditClick = onEditClick,
                        onToggleCompleted = onToggleCompleted,
                        onDeleteRequest = { pendingDeleteNote = it },
                        onOpenNoteDate = onOpenNoteDate,
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = metrics.contentMaxWidth)
                    .padding(horizontal = metrics.horizontalPadding),
            ) {
                NotesHeaderSection(
                    userDisplayName = userDisplayName,
                    userEmail = userEmail,
                    uiState = uiState,
                    onAddClick = onAddClick,
                    onSignOutClick = onSignOutClick,
                    onSearchQueryChange = onSearchQueryChange,
                    onSelectFilter = onSelectFilter,
                    modifier = Modifier.padding(top = 8.dp, bottom = 8.dp),
                )

                NotesListContent(
                    uiState = uiState,
                    onAddClick = onAddClick,
                    onEditClick = onEditClick,
                    onToggleCompleted = onToggleCompleted,
                    onDeleteRequest = { pendingDeleteNote = it },
                    onOpenNoteDate = onOpenNoteDate,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun NotesHeaderSection(
    userDisplayName: String,
    userEmail: String,
    uiState: NotesUiState,
    onAddClick: () -> Unit,
    onSignOutClick: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSelectFilter: (NoteFilter) -> Unit,
    modifier: Modifier = Modifier,
) {
    val ext = LocalCalendarColors.current

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Title & Account Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Ghi chú & Nhắc nhở",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = userDisplayName.ifBlank { userEmail.ifBlank { "Tài khoản Google" } },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Button(
                    onClick = onAddClick,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("notes_add_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Thêm mới",
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        softWrap = false,
                    )
                }

                IconButton(
                    onClick = onSignOutClick,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("notes_sign_out_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Logout,
                        contentDescription = stringResource(R.string.action_sign_out),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // Compact 3-Metric Summary Strip
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SummaryStatPill(
                label = "Chưa xong",
                count = uiState.pendingCount,
                accentColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f),
            )
            SummaryStatPill(
                label = "Hôm nay",
                count = uiState.todayPendingCount,
                accentColor = ext.gold,
                modifier = Modifier.weight(1f),
            )
            SummaryStatPill(
                label = "Nhắc nhở",
                count = uiState.activeReminderCount,
                accentColor = ext.jade,
                modifier = Modifier.weight(1f),
            )
        }

        // Search Field
        OutlinedTextField(
            value = uiState.searchQuery,
            onValueChange = onSearchQueryChange,
            placeholder = {
                Text(
                    text = "Tìm ghi chú, công việc...",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                )
            },
            trailingIcon = {
                if (uiState.searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchQueryChange("") }) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.cd_clear_search),
                        )
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("notes_search_input"),
        )

        // Filter Chips Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            NoteFilter.entries.forEach { filter ->
                FilterChip(
                    selected = uiState.selectedFilter == filter,
                    onClick = { onSelectFilter(filter) },
                    label = {
                        Text(
                            text = filter.label,
                            maxLines = 1,
                            softWrap = false,
                        )
                    },
                    modifier = Modifier.testTag("notes_filter_${filter.name.lowercase()}"),
                )
            }
        }

        if (!uiState.errorMessage.isNullOrBlank()) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.errorContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = uiState.errorMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(12.dp),
                )
            }
        }
    }
}

@Composable
private fun SummaryStatPill(
    label: String,
    count: Int,
    accentColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, LocalCalendarColors.current.cardBorder),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = accentColor,
                maxLines = 1,
                softWrap = false,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun NotesListContent(
    uiState: NotesUiState,
    onAddClick: () -> Unit,
    onEditClick: (CalendarNote) -> Unit,
    onToggleCompleted: (CalendarNote) -> Unit,
    onDeleteRequest: (CalendarNote) -> Unit,
    onOpenNoteDate: (SolarDate) -> Unit,
    modifier: Modifier = Modifier,
) {
    val displayedNotes = uiState.filteredNotes

    when {
        uiState.isLoading -> {
            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
        }

        displayedNotes.isEmpty() -> {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .padding(vertical = 24.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(horizontal = 24.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EventNote,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.size(48.dp),
                    )
                    Text(
                        text = if (uiState.notes.isEmpty()) {
                            "Chưa có ghi chú hay nhắc nhở nào"
                        } else {
                            "Không tìm thấy ghi chú phù hợp"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "Tạo ghi chú công việc, ngày giỗ, lịch hẹn kèm chuông nhắc nhở để luôn chủ động mỗi ngày.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    OutlinedButton(
                        onClick = onAddClick,
                        modifier = Modifier.testTag("notes_empty_add_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.action_add_note))
                    }
                }
            }
        }

        else -> {
            LazyColumn(
                modifier = modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = 4.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(items = displayedNotes, key = { it.id }) { note ->
                    NoteItemCard(
                        note = note,
                        isToday = note.dateKey == uiState.todayDateKey,
                        onToggleCompleted = { onToggleCompleted(note) },
                        onEditClick = { onEditClick(note) },
                        onDeleteClick = { onDeleteRequest(note) },
                        onOpenDate = { solar -> onOpenNoteDate(solar) },
                    )
                }
            }
        }
    }
}

@Composable
private fun NoteItemCard(
    note: CalendarNote,
    isToday: Boolean,
    onToggleCompleted: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onOpenDate: (SolarDate) -> Unit,
) {
    val ext = LocalCalendarColors.current
    val solarDate = remember(note.dateKey) { note.toSolarDate() }
    val lunarDate = remember(solarDate) { solarDate?.let { VietnameseLunarCalendar.solarToLunar(it) } }
    val category = note.categoryEnum()
    val priority = note.priorityEnum()

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (note.completed) {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
            } else {
                MaterialTheme.colorScheme.surface
            },
        ),
        border = BorderStroke(
            width = 1.dp,
            color = if (priority == NotePriority.HIGH && !note.completed) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
            } else {
                ext.cardBorder
            },
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("note_card_${note.id}"),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Checkbox(
                    checked = note.completed,
                    onCheckedChange = { onToggleCompleted() },
                    modifier = Modifier.testTag("note_checkbox_${note.id}"),
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(top = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = when (category) {
                                NoteCategory.TASK -> MaterialTheme.colorScheme.primaryContainer
                                NoteCategory.EVENT -> ext.goldContainer
                                NoteCategory.NOTE -> ext.jadeContainer
                            },
                        ) {
                            Text(
                                text = category.label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = when (category) {
                                    NoteCategory.TASK -> MaterialTheme.colorScheme.onPrimaryContainer
                                    NoteCategory.EVENT -> ext.onGoldContainer
                                    NoteCategory.NOTE -> ext.onJadeContainer
                                },
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            )
                        }

                        if (priority == NotePriority.HIGH && !note.completed) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MaterialTheme.colorScheme.primary,
                            ) {
                                Text(
                                    text = "Quan trọng",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                )
                            }
                        }

                        if (isToday) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = ext.gold,
                            ) {
                                Text(
                                    text = "Hôm nay",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                )
                            }
                        }
                    }

                    Text(
                        text = note.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (note.completed) {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        textDecoration = if (note.completed) TextDecoration.LineThrough else TextDecoration.None,
                    )

                    if (note.content.isNotBlank()) {
                        Text(
                            text = note.content,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    if (solarDate != null) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onOpenDate(solarDate) },
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CalendarToday,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(13.dp),
                                )
                                Text(
                                    text = buildString {
                                        append(solarDate.formatDdMmYyyy())
                                        if (lunarDate != null) {
                                            append(" • ÂL ")
                                            append(lunarDate.formatNumeric())
                                        }
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }

                    if (note.reminderEnabled) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (note.completed) {
                                MaterialTheme.colorScheme.surfaceVariant
                            } else {
                                ext.jadeContainer
                            },
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.NotificationsActive,
                                    contentDescription = null,
                                    tint = if (note.completed) {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    } else {
                                        ext.jade
                                    },
                                    modifier = Modifier.size(13.dp),
                                )
                                Text(
                                    text = note.formattedReminderTime(),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (note.completed) {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    } else {
                                        ext.onJadeContainer
                                    },
                                    maxLines = 1,
                                    softWrap = false,
                                )
                            }
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onEditClick,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("note_edit_${note.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = stringResource(R.string.cd_edit_note),
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    IconButton(
                        onClick = onDeleteClick,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("note_delete_${note.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = stringResource(R.string.cd_delete_note),
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
    }
}
