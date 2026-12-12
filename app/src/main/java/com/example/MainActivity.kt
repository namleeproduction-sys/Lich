package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Celebration
import androidx.compose.material.icons.outlined.DashboardCustomize
import androidx.compose.material.icons.outlined.EventNote
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.DashboardCustomize
import androidx.compose.material.icons.rounded.EventNote
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.AuthCancelledException
import com.example.auth.GoogleAuthHelper
import com.example.icon.DynamicAppIconManager
import com.example.model.SolarDate
import com.example.notes.CalendarNote
import com.example.notes.NoteRepository
import com.example.notes.NotesUiState
import com.example.notes.NotesViewModel
import com.example.notes.parseDateKey
import com.example.reminder.ReminderScheduler
import com.example.ui.CalendarTab
import com.example.ui.CalendarViewModel
import com.example.ui.components.AppUpdateAvailableDialog
import com.example.ui.components.NoteEditorDialog
import com.example.ui.components.SpatialGlassBackdrop
import com.example.ui.screens.DailyCalendarScreen
import com.example.ui.screens.HolidaysScreen
import com.example.ui.screens.MonthlyCalendarScreen
import com.example.ui.screens.NotesAuthGateScreen
import com.example.ui.screens.NotesRemindersScreen
import com.example.ui.screens.UtilitiesScreen
import com.example.ui.theme.LichVanNienTheme
import com.example.ui.theme.LocalAdaptiveMetrics
import com.example.ui.theme.LocalCalendarColors
import com.example.ui.theme.computeAdaptiveMetrics
import com.example.update.AppReleaseInfo
import com.example.update.AppUpdateManager
import com.example.update.UpdateCheckResult
import com.example.widget.CalendarWidgetProvider
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val pendingOpenNotesState = mutableStateOf(false)
    private val pendingDateKeyState = mutableStateOf<String?>(null)
    private val foregroundResumeTickState = mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleNotificationIntent(intent)

        setContent {
            LichVanNienTheme {
                LichVanNienApp(
                    pendingOpenNotes = pendingOpenNotesState.value,
                    pendingDateKey = pendingDateKeyState.value,
                    foregroundResumeTick = foregroundResumeTickState.intValue,
                    onConsumeNotificationIntent = {
                        pendingOpenNotesState.value = false
                        pendingDateKeyState.value = null
                    },
                )
            }
        }

        // Perform background initialization AFTER setContent so the first frame & SurfaceSyncGroup complete immediately.
        val appContext = applicationContext
        lifecycleScope.launch(Dispatchers.IO) {
            ReminderScheduler.ensureNotificationChannel(appContext)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleNotificationIntent(intent)
    }

    override fun onResume() {
        super.onResume()
        foregroundResumeTickState.intValue += 1
        val appContext = applicationContext
        lifecycleScope.launch(Dispatchers.IO) {
            // Wait until the initial WindowManager/SurfaceSyncGroup launch transaction is settled
            // before toggling launcher activity-aliases or refreshing widgets.
            delay(1_500L)
            CalendarWidgetProvider.refreshAllWidgets(appContext)
            DynamicAppIconManager.syncIconForToday(appContext)
        }
    }

    private fun handleNotificationIntent(intent: Intent?) {
        if (intent == null) return
        if (intent.getBooleanExtra(ReminderScheduler.EXTRA_OPEN_NOTES, false)) {
            pendingOpenNotesState.value = true
            pendingDateKeyState.value = intent.getStringExtra(ReminderScheduler.EXTRA_DATE_KEY)
        }
    }
}

private data class NavItemSpec(
    val tab: CalendarTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

private val NAV_ITEMS = listOf(
    NavItemSpec(
        tab = CalendarTab.DAILY,
        labelRes = R.string.nav_daily,
        selectedIcon = Icons.Rounded.Today,
        unselectedIcon = Icons.Outlined.Today,
        testTag = "nav_tab_daily",
    ),
    NavItemSpec(
        tab = CalendarTab.MONTHLY,
        labelRes = R.string.nav_monthly,
        selectedIcon = Icons.Rounded.CalendarMonth,
        unselectedIcon = Icons.Outlined.CalendarMonth,
        testTag = "nav_tab_monthly",
    ),
    NavItemSpec(
        tab = CalendarTab.NOTES,
        labelRes = R.string.nav_notes,
        selectedIcon = Icons.Rounded.EventNote,
        unselectedIcon = Icons.Outlined.EventNote,
        testTag = "nav_tab_notes",
    ),
    NavItemSpec(
        tab = CalendarTab.HOLIDAYS,
        labelRes = R.string.nav_holidays,
        selectedIcon = Icons.Rounded.Celebration,
        unselectedIcon = Icons.Outlined.Celebration,
        testTag = "nav_tab_holidays",
    ),
    NavItemSpec(
        tab = CalendarTab.UTILITIES,
        labelRes = R.string.nav_utilities,
        selectedIcon = Icons.Rounded.DashboardCustomize,
        unselectedIcon = Icons.Outlined.DashboardCustomize,
        testTag = "nav_tab_utilities",
    ),
)

@Composable
fun LichVanNienApp(
    pendingOpenNotes: Boolean = false,
    pendingDateKey: String? = null,
    foregroundResumeTick: Int = 0,
    onConsumeNotificationIntent: () -> Unit = {},
    viewModel: CalendarViewModel = viewModel(),
) {
    val context = LocalContext.current
    val appContext = context.applicationContext
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val currentUser by remember { GoogleAuthHelper.observeAuthState() }
        .collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    var isSigningIn by remember { mutableStateOf(false) }
    var authErrorMessage by remember { mutableStateOf<String?>(null) }
    var availableUpdate by remember { mutableStateOf<AppReleaseInfo?>(null) }
    var dismissedReleaseKey by remember { mutableStateOf<String?>(null) }

    // Attempt silent returning-user sign-in once on startup without blocking calendar usage
    LaunchedEffect(Unit) {
        GoogleAuthHelper.attemptAutoSignIn(context)
    }

    // Automatic wireless OTA update check on launch & when returning to foreground (throttled)
    LaunchedEffect(foregroundResumeTick) {
        if (foregroundResumeTick <= 0) return@LaunchedEffect
        val isInitialLaunch = foregroundResumeTick == 1
        delay(if (isInitialLaunch) 1_800L else 600L)
        val updateSettings = AppUpdateManager.loadSettings(appContext)
        if (AppUpdateManager.shouldAutoCheck(updateSettings, forceInitial = isInitialLaunch)) {
            val result = AppUpdateManager.checkForUpdates(appContext, updateSettings)
            if (result is UpdateCheckResult.UpdateAvailable && result.release.uniqueKey != dismissedReleaseKey) {
                availableUpdate = result.release
            }
        }
    }

    availableUpdate?.let { release ->
        AppUpdateAvailableDialog(
            release = release,
            onDismiss = {
                dismissedReleaseKey = release.uniqueKey
                availableUpdate = null
            },
            onDownloadClick = {
                availableUpdate = null
                val opened = AppUpdateManager.openWirelessUpdate(context, release.downloadUrl)
                if (!opened) {
                    coroutineScope.launch {
                        snackbarHostState.showSnackbar("Không thể mở liên kết cập nhật trên trình duyệt.")
                    }
                }
            },
        )
    }

    LaunchedEffect(pendingOpenNotes, pendingDateKey) {
        if (pendingOpenNotes) {
            pendingDateKey?.let { parseDateKey(it) }?.let { date ->
                viewModel.selectDate(date, switchToDaily = false)
            }
            viewModel.selectTab(CalendarTab.NOTES)
            onConsumeNotificationIntent()
        }
    }

    val firestoreDb = remember(appContext) {
        FirebaseFirestore.getInstance(appContext.getString(R.string.firestore_database_id))
    }
    val noteRepository = remember(firestoreDb) { NoteRepository(firestoreDb) }

    val handleGoogleSignIn: () -> Unit = {
        if (!isSigningIn) {
            coroutineScope.launch {
                isSigningIn = true
                authErrorMessage = null
                val result = GoogleAuthHelper.signInWithGoogle(context)
                isSigningIn = false
                result.fold(
                    onSuccess = { user ->
                        val name = user.displayName?.takeIf { it.isNotBlank() } ?: user.email.orEmpty()
                        snackbarHostState.showSnackbar("Xin chào $name! Ghi chú đã sẵn sàng đồng bộ.")
                    },
                    onFailure = { err ->
                        if (err !is AuthCancelledException) {
                            authErrorMessage = err.message ?: "Không thể đăng nhập Google."
                        }
                    },
                )
            }
        }
    }

    val handleSignOut: () -> Unit = {
        coroutineScope.launch {
            GoogleAuthHelper.signOut(context)
            snackbarHostState.showSnackbar("Đã đăng xuất khỏi tài khoản Google.")
        }
    }

    val signedInUser = currentUser?.takeIf { it.uid.isNotBlank() }

    if (signedInUser != null) {
        // Strict Auth Gate: Firestore ViewModel & snapshot listeners exist ONLY for a signed-in UID.
        key(signedInUser.uid) {
            val notesViewModel: NotesViewModel = viewModel(
                key = signedInUser.uid,
                factory = viewModelFactory {
                    initializer {
                        NotesViewModel(
                            repository = noteRepository,
                            userId = signedInUser.uid,
                            appContext = appContext,
                        )
                    }
                },
            )
            val notesUiState by notesViewModel.uiState.collectAsStateWithLifecycle()

            var showEditorDialog by remember { mutableStateOf(false) }
            var editorInitialDate by remember { mutableStateOf(uiState.selectedDate) }
            var editingNote by remember { mutableStateOf<CalendarNote?>(null) }

            if (showEditorDialog) {
                NoteEditorDialog(
                    initialDate = editorInitialDate,
                    editingNote = editingNote,
                    isSaving = notesUiState.isSaving,
                    onDismiss = {
                        showEditorDialog = false
                        editingNote = null
                    },
                    onSave = { draft ->
                        notesViewModel.saveNote(
                            editingNote = editingNote,
                            draft = draft,
                        ) { success, message ->
                            if (success) {
                                showEditorDialog = false
                                editingNote = null
                            }
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar(message)
                            }
                        }
                    },
                )
            }

            LichVanNienScaffold(
                viewModel = viewModel,
                uiState = uiState,
                snackbarHostState = snackbarHostState,
                signedInUser = signedInUser,
                notesUiState = notesUiState,
                isSigningIn = isSigningIn,
                authErrorMessage = authErrorMessage,
                onSignInClick = handleGoogleSignIn,
                onSignOutClick = handleSignOut,
                onOpenNewNote = { targetDate ->
                    editingNote = null
                    editorInitialDate = targetDate
                    showEditorDialog = true
                },
                onOpenEditNote = { note ->
                    editingNote = note
                    editorInitialDate = note.toSolarDate() ?: uiState.selectedDate
                    showEditorDialog = true
                },
                onToggleNoteCompleted = { note ->
                    notesViewModel.toggleCompleted(note) { _, message ->
                        coroutineScope.launch { snackbarHostState.showSnackbar(message) }
                    }
                },
                onDeleteNote = { note ->
                    notesViewModel.deleteNote(note) { _, message ->
                        coroutineScope.launch { snackbarHostState.showSnackbar(message) }
                    }
                },
                onSelectNotesFilter = notesViewModel::setFilter,
                onSearchNotesQueryChange = notesViewModel::setSearchQuery,
            )
        }
    } else {
        LichVanNienScaffold(
            viewModel = viewModel,
            uiState = uiState,
            snackbarHostState = snackbarHostState,
            signedInUser = null,
            notesUiState = null,
            isSigningIn = isSigningIn,
            authErrorMessage = authErrorMessage,
            onSignInClick = handleGoogleSignIn,
            onSignOutClick = handleSignOut,
            onOpenNewNote = {
                viewModel.selectTab(CalendarTab.NOTES)
            },
            onOpenEditNote = {},
            onToggleNoteCompleted = {},
            onDeleteNote = {},
            onSelectNotesFilter = {},
            onSearchNotesQueryChange = {},
        )
    }
}

@Composable
private fun LichVanNienScaffold(
    viewModel: CalendarViewModel,
    uiState: com.example.ui.CalendarUiState,
    snackbarHostState: SnackbarHostState,
    signedInUser: FirebaseUser?,
    notesUiState: NotesUiState?,
    isSigningIn: Boolean,
    authErrorMessage: String?,
    onSignInClick: () -> Unit,
    onSignOutClick: () -> Unit,
    onOpenNewNote: (SolarDate) -> Unit,
    onOpenEditNote: (CalendarNote) -> Unit,
    onToggleNoteCompleted: (CalendarNote) -> Unit,
    onDeleteNote: (CalendarNote) -> Unit,
    onSelectNotesFilter: (com.example.notes.NoteFilter) -> Unit,
    onSearchNotesQueryChange: (String) -> Unit,
) {
    val coroutineScope = rememberCoroutineScope()
    val notesByDateKey = notesUiState?.notesByDateKey ?: emptyMap()
    val todayPendingBadgeCount = notesUiState?.todayPendingCount ?: 0

    BackHandler(enabled = uiState.activeTab != CalendarTab.DAILY) {
        viewModel.selectTab(CalendarTab.DAILY)
    }

    val ext = LocalCalendarColors.current

    SpatialGlassBackdrop(
        accentChiIndex = uiState.selectedDayInfo.dayChiIndex,
        modifier = Modifier.fillMaxSize(),
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val adaptiveMetrics = remember(maxWidth, maxHeight) {
                computeAdaptiveMetrics(maxWidth = maxWidth, maxHeight = maxHeight)
            }

            CompositionLocalProvider(LocalAdaptiveMetrics provides adaptiveMetrics) {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = Color.Transparent,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                    bottomBar = {
                        if (!adaptiveMetrics.useNavigationRail) {
                            NavigationBar(
                                containerColor = ext.navGlassBg,
                                tonalElevation = 0.dp,
                                modifier = Modifier.drawBehind {
                                    // Top specular 3D glass rim hairline
                                    drawLine(
                                        brush = Brush.horizontalGradient(
                                            colors = listOf(
                                                ext.navGlassBorder.copy(alpha = 0.25f),
                                                ext.navGlassBorder,
                                                ext.navGlassBorder.copy(alpha = 0.25f),
                                            ),
                                        ),
                                        start = Offset(0f, 0f),
                                        end = Offset(size.width, 0f),
                                        strokeWidth = 1.25.dp.toPx(),
                                    )
                                },
                            ) {
                                NAV_ITEMS.forEach { item ->
                                    val selected = uiState.activeTab == item.tab
                                    val label = stringResource(item.labelRes)
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { viewModel.selectTab(item.tab) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.primary,
                                            selectedTextColor = MaterialTheme.colorScheme.primary,
                                            indicatorColor = ext.navIndicatorBg,
                                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        ),
                                        icon = {
                                            NavTabIcon(
                                                item = item,
                                                selected = selected,
                                                label = label,
                                                badgeCount = if (item.tab == CalendarTab.NOTES) todayPendingBadgeCount else 0,
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = label,
                                                maxLines = 1,
                                                softWrap = false,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        },
                                        modifier = Modifier.testTag(item.testTag),
                                    )
                                }
                            }
                        }
                    },
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                    ) {
                        if (adaptiveMetrics.useNavigationRail) {
                            NavigationRail(
                                containerColor = ext.navGlassBg,
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .drawBehind {
                                        drawLine(
                                            brush = Brush.verticalGradient(
                                                colors = listOf(
                                                    ext.navGlassBorder.copy(alpha = 0.25f),
                                                    ext.navGlassBorder,
                                                    ext.navGlassBorder.copy(alpha = 0.25f),
                                                ),
                                            ),
                                            start = Offset(size.width, 0f),
                                            end = Offset(size.width, size.height),
                                            strokeWidth = 1.25.dp.toPx(),
                                        )
                                    },
                            ) {
                                NAV_ITEMS.forEach { item ->
                                    val selected = uiState.activeTab == item.tab
                                    val label = stringResource(item.labelRes)
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { viewModel.selectTab(item.tab) },
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.primary,
                                            selectedTextColor = MaterialTheme.colorScheme.primary,
                                            indicatorColor = ext.navIndicatorBg,
                                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        ),
                                        icon = {
                                            NavTabIcon(
                                                item = item,
                                                selected = selected,
                                                label = label,
                                                badgeCount = if (item.tab == CalendarTab.NOTES) todayPendingBadgeCount else 0,
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = label,
                                                maxLines = 1,
                                                softWrap = false,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        },
                                        modifier = Modifier.testTag(item.testTag),
                                    )
                                }
                            }
                        }

                    Box(modifier = Modifier.fillMaxSize()) {
                        when (uiState.activeTab) {
                            CalendarTab.DAILY -> DailyCalendarScreen(
                                today = uiState.today,
                                selectedDate = uiState.selectedDate,
                                showAllHours = uiState.showAllHours,
                                notesByDateKey = notesByDateKey,
                                isSignedIn = signedInUser != null,
                                onSelectDate = { date -> viewModel.selectDate(date) },
                                onGoToToday = { viewModel.goToToday() },
                                onToggleShowAllHours = { viewModel.toggleShowAllHours() },
                                onOpenWidgetSettings = { viewModel.selectTab(CalendarTab.UTILITIES) },
                                onQuickAddNote = { date -> onOpenNewNote(date) },
                                onToggleNoteCompleted = onToggleNoteCompleted,
                                onOpenNotesTab = { viewModel.selectTab(CalendarTab.NOTES) },
                            )

                            CalendarTab.MONTHLY -> MonthlyCalendarScreen(
                                today = uiState.today,
                                selectedDate = uiState.selectedDate,
                                selectedDayInfo = uiState.selectedDayInfo,
                                notesByDateKey = notesByDateKey,
                                buildMonthGrid = viewModel::buildMonthGrid,
                                onSelectDate = { date -> viewModel.selectDate(date) },
                                onOpenDailyDetail = { date ->
                                    viewModel.selectDate(date, switchToDaily = true)
                                },
                                onGoToToday = { viewModel.goToToday() },
                                onQuickAddNote = { date -> onOpenNewNote(date) },
                                onToggleNoteCompleted = onToggleNoteCompleted,
                            )

                            CalendarTab.NOTES -> {
                                if (signedInUser == null || notesUiState == null) {
                                    NotesAuthGateScreen(
                                        isSigningIn = isSigningIn,
                                        authErrorMessage = authErrorMessage,
                                        onSignInClick = onSignInClick,
                                    )
                                } else {
                                    NotesRemindersScreen(
                                        uiState = notesUiState,
                                        userDisplayName = signedInUser.displayName.orEmpty(),
                                        userEmail = signedInUser.email.orEmpty(),
                                        onAddClick = { onOpenNewNote(uiState.selectedDate) },
                                        onEditClick = onOpenEditNote,
                                        onToggleCompleted = onToggleNoteCompleted,
                                        onDeleteNote = onDeleteNote,
                                        onOpenNoteDate = { date ->
                                            viewModel.selectDate(date, switchToDaily = true)
                                        },
                                        onSelectFilter = onSelectNotesFilter,
                                        onSearchQueryChange = onSearchNotesQueryChange,
                                        onSignOutClick = onSignOutClick,
                                    )
                                }
                            }

                            CalendarTab.HOLIDAYS -> HolidaysScreen(
                                today = uiState.today,
                                holidaysYear = uiState.holidaysYear,
                                selectedFilter = uiState.holidayFilter,
                                searchQuery = uiState.holidaySearchQuery,
                                upcomingHoliday = uiState.upcomingHoliday,
                                holidays = uiState.filteredHolidays,
                                onChangeYear = viewModel::setHolidaysYear,
                                onSelectFilter = viewModel::setHolidayFilter,
                                onSearchQueryChange = viewModel::setHolidaySearchQuery,
                                onSelectHolidayDate = { date ->
                                    viewModel.selectDate(date, switchToDaily = true)
                                },
                            )

                            CalendarTab.UTILITIES -> UtilitiesScreen(
                                today = uiState.today,
                                onShowMessage = { msg ->
                                    coroutineScope.launch {
                                        snackbarHostState.showSnackbar(msg)
                                    }
                                },
                            )
                        }
                    }
                    }
                }
            }
        }
    }
}

@Composable
private fun NavTabIcon(
    item: NavItemSpec,
    selected: Boolean,
    label: String,
    badgeCount: Int,
) {
    if (badgeCount > 0) {
        BadgedBox(
            badge = {
                Badge {
                    Text(
                        text = if (badgeCount > 9) "9+" else badgeCount.toString(),
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            },
        ) {
            Icon(
                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                contentDescription = label,
            )
        }
    } else {
        Icon(
            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
            contentDescription = label,
        )
    }
}
