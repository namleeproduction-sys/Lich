package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.ui.theme.LocalCalendarColors
import com.example.update.AppReleaseInfo
import com.example.update.AppUpdateManager
import com.example.update.UpdateChannel
import com.example.update.UpdateCheckResult
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Wireless Over-The-Air (OTA) App Update Studio Card inside Utilities.
 * Allows users to connect a GitHub Releases repository or HTTPS JSON feed so the app automatically
 * checks for updates on launch and installs new versions directly on-device via browser without a PC.
 */
@Composable
fun AppUpdateCard(
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val ext = LocalCalendarColors.current
    val scope = rememberCoroutineScope()

    var settings by remember { mutableStateOf(AppUpdateManager.loadSettings(context)) }
    var sourceInput by remember(settings.channel) { mutableStateOf(settings.sourceValue) }
    var isChecking by remember { mutableStateOf(false) }
    var checkResult by remember { mutableStateOf<UpdateCheckResult?>(null) }
    var showGuide by remember { mutableStateOf(false) }

    val lastCheckedLabel = remember(settings.lastCheckedEpochMs) {
        if (settings.lastCheckedEpochMs <= 0L) {
            "Chưa kiểm tra"
        } else {
            val fmt = SimpleDateFormat("HH:mm dd/MM/yyyy", Locale("vi", "VN"))
            "Kiểm tra lúc ${fmt.format(Date(settings.lastCheckedEpochMs))}"
        }
    }

    SpatialGlassCard(
        cornerRadius = 26.dp,
        elevation = 12.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("app_update_card"),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SystemUpdate,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(10.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "Cập Nhật Tự Động",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        if (settings.autoCheckOnLaunch && settings.sourceValue.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = MaterialTheme.colorScheme.tertiaryContainer,
                            ) {
                                Text(
                                    text = "Đang bật",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                )
                            }
                        }
                    }
                    Text(
                        text = "Phiên bản hiện tại: v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE}) • $lastCheckedLabel",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            // Channel Selector (GitHub Releases vs Custom HTTPS JSON)
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                FilterChip(
                    selected = settings.channel == UpdateChannel.GITHUB_RELEASES,
                    onClick = {
                        val updated = settings.copy(channel = UpdateChannel.GITHUB_RELEASES)
                        settings = updated
                        AppUpdateManager.saveSettings(context, updated)
                    },
                    label = { Text("GitHub Releases", maxLines = 1, softWrap = false) },
                    modifier = Modifier.testTag("update_channel_github"),
                )
                FilterChip(
                    selected = settings.channel == UpdateChannel.CUSTOM_JSON,
                    onClick = {
                        val updated = settings.copy(channel = UpdateChannel.CUSTOM_JSON)
                        settings = updated
                        AppUpdateManager.saveSettings(context, updated)
                    },
                    label = { Text("Liên kết JSON", maxLines = 1, softWrap = false) },
                    modifier = Modifier.testTag("update_channel_json"),
                )
            }

            // Source Input
            OutlinedTextField(
                value = sourceInput,
                onValueChange = { sourceInput = it },
                label = {
                    Text(
                        if (settings.channel == UpdateChannel.GITHUB_RELEASES) {
                            "Đường dẫn hoặc tên kho GitHub"
                        } else {
                            "Liên kết HTTPS tệp version.json"
                        }
                    )
                },
                placeholder = {
                    Text(
                        if (settings.channel == UpdateChannel.GITHUB_RELEASES) {
                            "https://github.com/ten-ban/lich"
                        } else {
                            "https://domain.com/lich/version.json"
                        }
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = spatialGlassTextFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("update_source_input"),
            )

            // Auto-check toggle
            SpatialGlassInsetBox(
                cornerRadius = 16.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                        Text(
                            text = "Tự động kiểm tra khi mở ứng dụng",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = "Tự thông báo ngay trên điện thoại khi có bản APK mới",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = settings.autoCheckOnLaunch,
                        onCheckedChange = { enabled ->
                            val updated = settings.copy(
                                sourceValue = sourceInput.trim(),
                                autoCheckOnLaunch = enabled,
                            )
                            settings = updated
                            AppUpdateManager.saveSettings(context, updated)
                        },
                        modifier = Modifier.testTag("update_auto_check_switch"),
                    )
                }
            }

            // Action Buttons: Save + Check Now
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                OutlinedButton(
                    onClick = {
                        val updated = settings.copy(sourceValue = sourceInput.trim())
                        AppUpdateManager.saveSettings(context, updated)
                        val persisted = AppUpdateManager.loadSettings(context)
                        settings = persisted
                        sourceInput = persisted.sourceValue
                        onShowMessage("Đã lưu đường dẫn cập nhật tự động.")
                    },
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                    modifier = Modifier
                        .weight(0.42f)
                        .testTag("update_save_button"),
                ) {
                    Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Lưu", maxLines = 1, softWrap = false)
                }

                Button(
                    onClick = {
                        if (!isChecking) {
                            val updated = settings.copy(sourceValue = sourceInput.trim())
                            AppUpdateManager.saveSettings(context, updated)
                            val persisted = AppUpdateManager.loadSettings(context)
                            settings = persisted
                            sourceInput = persisted.sourceValue
                            scope.launch {
                                isChecking = true
                                checkResult = AppUpdateManager.checkForUpdates(context, persisted)
                                settings = AppUpdateManager.loadSettings(context)
                                isChecking = false
                            }
                        }
                    },
                    enabled = !isChecking,
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                    modifier = Modifier
                        .weight(0.58f)
                        .testTag("update_check_now_button"),
                ) {
                    if (isChecking) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Đang kiểm tra...", maxLines = 1, softWrap = false)
                    } else {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Kiểm tra ngay", maxLines = 1, softWrap = false)
                    }
                }
            }

            // Live Check Result Box
            checkResult?.let { result ->
                UpdateResultBanner(
                    result = result,
                    onInstallClick = { release ->
                        val opened = AppUpdateManager.openWirelessUpdate(context, release.downloadUrl)
                        if (!opened) {
                            onShowMessage("Không thể mở trình duyệt cho liên kết cập nhật này.")
                        }
                    },
                )
            }

            HorizontalDivider(color = ext.cardBorder.copy(alpha = 0.6f))

            // Expandable 3-step wireless workflow guide
            TextButton(
                onClick = { showGuide = !showGuide },
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("update_guide_toggle"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Info,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "Cách cập nhật tự động không cần cáp máy tính (3 bước)",
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Icon(
                    imageVector = if (showGuide) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = null,
                )
            }

            AnimatedVisibility(visible = showGuide) {
                SpatialGlassInsetBox(
                    cornerRadius = 16.dp,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = "1. Dán đường dẫn kho GitHub của bạn vào ô phía trên và bấm Lưu một lần duy nhất (kho nên đặt Công khai).",
                            style = MaterialTheme.typography.bodySmall,
                        )
                        Text(
                            text = "2. Mỗi khi sửa lỗi hoặc thêm tính năng mới xong, chỉ cần Push lên GitHub — GitHub Actions tích hợp sẵn sẽ tự biên dịch APK mới, tự tăng số phiên bản và đăng bản phát hành (Release) sau khoảng 2–3 phút.",
                            style = MaterialTheme.typography.bodySmall,
                        )
                        Text(
                            text = "3. Mở lại ứng dụng Lịch trên điện thoại: máy tự động báo có bản mới, chạm \"Tải & Cài Đặt\" để cập nhật đè ngay mà không cần cáp máy tính và giữ nguyên dữ liệu.",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun UpdateResultBanner(
    result: UpdateCheckResult,
    onInstallClick: (AppReleaseInfo) -> Unit,
) {
    when (result) {
        is UpdateCheckResult.UpdateAvailable -> {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.CloudDownload,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Có phiên bản mới: v${result.release.versionName}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                    if (result.release.releaseNotes.isNotBlank()) {
                        Text(
                            text = result.release.releaseNotes,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            maxLines = 4,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Button(
                        onClick = { onInstallClick(result.release) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("update_download_now_button"),
                    ) {
                        Icon(Icons.Rounded.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Tải & Cài Đặt Trên Điện Thoại", maxLines = 1, softWrap = false)
                    }
                }
            }
        }

        is UpdateCheckResult.UpToDate -> {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                    )
                    Text(
                        text = "Bạn đang sử dụng phiên bản mới nhất (v${result.currentVersionName}).",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }
        }

        is UpdateCheckResult.NotConfigured -> {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
            ) {
                Text(
                    text = result.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(12.dp),
                )
            }
        }

        is UpdateCheckResult.Error -> {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f),
            ) {
                Text(
                    text = result.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(12.dp),
                )
            }
        }
    }
}

/**
 * Non-intrusive dialog shown automatically on startup when a newer wireless release is detected.
 */
@Composable
fun AppUpdateAvailableDialog(
    release: AppReleaseInfo,
    onDismiss: () -> Unit,
    onDownloadClick: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 12.dp,
        shape = RoundedCornerShape(28.dp),
        icon = {
            Icon(
                imageVector = Icons.Rounded.SystemUpdate,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
        },
        title = {
            Text(
                text = "Đã có phiên bản mới v${release.versionName}",
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Ứng dụng Lịch hiện tại là v${BuildConfig.VERSION_NAME}. Bạn có thể tải và cài đặt trực tiếp trên điện thoại mà không cần kết nối máy tính.",
                    style = MaterialTheme.typography.bodyMedium,
                )
                if (release.releaseNotes.isNotBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    ) {
                        Text(
                            text = release.releaseNotes,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(10.dp),
                            maxLines = 6,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDownloadClick,
                modifier = Modifier.testTag("update_dialog_confirm_button"),
            ) {
                Text("Tải & Cài Đặt")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("update_dialog_later_button"),
            ) {
                Text("Để sau")
            }
        },
    )
}
