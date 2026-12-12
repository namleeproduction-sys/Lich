package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.calendar.VietnameseLunarCalendar
import com.example.model.SolarDate

@Composable
fun QuickDateJumpDialog(
    initialDate: SolarDate,
    onDismiss: () -> Unit,
    onConfirm: (SolarDate) -> Unit,
) {
    var yearText by remember { mutableStateOf(initialDate.year.toString()) }
    var month by remember { mutableIntStateOf(initialDate.month) }
    var day by remember { mutableIntStateOf(initialDate.day) }

    val parsedYear = (yearText.toIntOrNull() ?: initialDate.year).coerceIn(1, 9999)
    val maxDay = VietnameseLunarCalendar.daysInSolarMonth(month, parsedYear)
    val clampedDay = day.coerceIn(1, maxDay)
    val previewDate = SolarDate(clampedDay, month, parsedYear)
    val previewLunar = remember(previewDate) { VietnameseLunarCalendar.solarToLunar(previewDate) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 12.dp,
        shape = RoundedCornerShape(28.dp),
        title = {
            Text(
                text = "Đi tới ngày bất kỳ",
                style = MaterialTheme.typography.headlineSmall,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Lịch vô hạn — nhập năm bất kỳ từ 1 đến 9999",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                // Year selector row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilledTonalIconButton(
                        onClick = {
                            val next = (parsedYear - 1).coerceAtLeast(1)
                            yearText = next.toString()
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("dialog_prev_year"),
                    ) {
                        Icon(Icons.Rounded.Remove, contentDescription = "Giảm năm")
                    }

                    OutlinedTextField(
                        value = yearText,
                        onValueChange = { input ->
                            val digits = input.filter { it.isDigit() }.take(4)
                            yearText = digits
                        },
                        label = { Text("Năm") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("dialog_year_input"),
                    )

                    FilledTonalIconButton(
                        onClick = {
                            val next = (parsedYear + 1).coerceAtMost(9999)
                            yearText = next.toString()
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("dialog_next_year"),
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Tăng năm")
                    }
                }

                // Month & Day steppers
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    NumberStepperBox(
                        label = "Tháng",
                        value = month,
                        onDecrement = { month = if (month > 1) month - 1 else 12 },
                        onIncrement = { month = if (month < 12) month + 1 else 1 },
                        modifier = Modifier.weight(1f),
                        testTagPrefix = "dialog_month",
                    )
                    NumberStepperBox(
                        label = "Ngày",
                        value = clampedDay,
                        onDecrement = { day = if (clampedDay > 1) clampedDay - 1 else maxDay },
                        onIncrement = { day = if (clampedDay < maxDay) clampedDay + 1 else 1 },
                        modifier = Modifier.weight(1f),
                        testTagPrefix = "dialog_day",
                    )
                }

                // Live lunar preview pill
                SpatialGlassInsetBox(
                    cornerRadius = 14.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = "${VietnameseLunarCalendar.WEEKDAY_NAMES[previewDate.dayOfWeekIndex]}, ${previewDate.formatDdMmYyyy()}",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Âm lịch: ${previewLunar.formatFull()} năm ${VietnameseLunarCalendar.getYearCanChi(previewLunar.year)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(previewDate) },
                modifier = Modifier.testTag("dialog_confirm_date"),
            ) {
                Text("Xem ngày")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Đóng")
            }
        },
    )
}

@Composable
fun MonthYearJumpDialog(
    initialMonth: Int,
    initialYear: Int,
    onDismiss: () -> Unit,
    onConfirm: (month: Int, year: Int) -> Unit,
) {
    var yearText by remember { mutableStateOf(initialYear.toString()) }
    var selectedMonth by remember { mutableIntStateOf(initialMonth) }
    val parsedYear = (yearText.toIntOrNull() ?: initialYear).coerceIn(1, 9999)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 12.dp,
        shape = RoundedCornerShape(28.dp),
        title = {
            Text(
                text = "Chọn tháng và năm",
                style = MaterialTheme.typography.headlineSmall,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilledTonalIconButton(
                        onClick = { yearText = (parsedYear - 1).coerceAtLeast(1).toString() },
                        modifier = Modifier.size(48.dp),
                    ) {
                        Icon(Icons.Rounded.Remove, contentDescription = "Năm trước")
                    }
                    OutlinedTextField(
                        value = yearText,
                        onValueChange = { input -> yearText = input.filter { it.isDigit() }.take(4) },
                        label = { Text("Năm") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("month_dialog_year_input"),
                    )
                    FilledTonalIconButton(
                        onClick = { yearText = (parsedYear + 1).coerceAtMost(9999).toString() },
                        modifier = Modifier.size(48.dp),
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Năm sau")
                    }
                }

                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.height(196.dp),
                ) {
                    items(12) { idx ->
                        val monthNum = idx + 1
                        val isSelected = monthNum == selectedMonth
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            border = if (isSelected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .height(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { selectedMonth = monthNum },
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "Tháng $monthNum",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(selectedMonth, parsedYear) },
                modifier = Modifier.testTag("month_dialog_confirm"),
            ) {
                Text("Đi tới")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Hủy")
            }
        },
    )
}

@Composable
fun NumberStepperBox(
    label: String,
    value: Int,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    modifier: Modifier = Modifier,
    testTagPrefix: String = "stepper",
) {
    SpatialGlassInsetBox(
        cornerRadius = 15.dp,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface)
                        .clickable(onClick = onDecrement)
                        .testTag("${testTagPrefix}_dec"),
                ) {
                    Icon(
                        Icons.Rounded.Remove,
                        contentDescription = "Giảm $label",
                        modifier = Modifier.size(18.dp),
                    )
                }
                Text(
                    text = "%02d".format(value),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface)
                        .clickable(onClick = onIncrement)
                        .testTag("${testTagPrefix}_inc"),
                ) {
                    Icon(
                        Icons.Rounded.Add,
                        contentDescription = "Tăng $label",
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}
