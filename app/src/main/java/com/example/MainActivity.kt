package com.example

import android.Manifest
import android.content.Context
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.DirectionsWalk
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.auth.authStateFlow
import com.example.data.PetoraDatabase
import com.example.data.PetoraRepository
import com.example.ui.components.LocalSnackbarHostState
import com.example.ui.components.PetoraCard
import com.example.ui.components.PetoraPrimaryButton
import com.example.ui.components.PetoraTextField
import com.example.ui.dialogs.PetoraDialogHost
import com.example.ui.screens.*
import com.example.ui.theme.LocalPetoraColors
import com.example.ui.theme.PetoraCorners
import com.example.ui.theme.PetoraElevation
import com.example.ui.theme.PetoraSpacing
import com.example.ui.theme.PetoraTheme
import com.example.util.PetoraNotificationScheduler
import com.example.viewmodel.*
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        PetoraNotificationScheduler.ensureNotificationChannel(this)

        val database = PetoraDatabase.getDatabase(applicationContext)
        val repository = PetoraRepository(database)
        val factory = PetoraViewModelFactory(application, repository)

        setContent {
            val petoraViewModel: PetoraViewModel = viewModel(factory = factory)
            val uiState by petoraViewModel.uiState.collectAsStateWithLifecycle()

            PetoraTheme(
                themeMode = uiState.preferences.themeMode,
                accentPalette = uiState.preferences.accentPalette
            ) {
                PetoraAppRoot(
                    uiState = uiState,
                    viewModel = petoraViewModel
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PetoraAppRoot(
    uiState: PetoraUiState,
    viewModel: PetoraViewModel
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val uiPrefs = remember(context) {
        context.getSharedPreferences("petora_ui_prefs", Context.MODE_PRIVATE)
    }

    var splashFinished by remember { mutableStateOf(false) }
    var hasSeenOnboarding by remember {
        mutableStateOf(uiPrefs.getBoolean("has_seen_onboarding", false))
    }
    var replayOnboarding by remember { mutableStateOf(false) }
    var explicitSignOutInSession by remember { mutableStateOf(false) }
    var showGlobalSearch by remember { mutableStateOf(false) }
    var showNotificationsSheet by remember { mutableStateOf(false) }

    val currentUser by remember { Firebase.auth.authStateFlow() }.collectAsStateWithLifecycle(
        initialValue = try { Firebase.auth.currentUser } catch (_: Throwable) { null }
    )

    LaunchedEffect(currentUser?.uid, uiState.isInitialized) {
        val fbUser = currentUser
        if (uiState.isInitialized && fbUser != null &&
            (!uiState.preferences.isLoggedIn || uiState.preferences.loginMode != "GOOGLE")
        ) {
            explicitSignOutInSession = false
            viewModel.completeGoogleSignIn(
                displayName = fbUser.displayName,
                email = fbUser.email,
                showWelcomeMessage = false
            )
        }
    }

    // Request Android 13+ POST_NOTIFICATIONS gracefully
    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        // App works offline regardless of whether user grants or denies notifications
    }

    LaunchedEffect(Unit) {
        delay(550L)
        splashFinished = true
    }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    LaunchedEffect(uiState.snackbarMessage) {
        val msg = uiState.snackbarMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessage()
        }
    }

    CompositionLocalProvider(LocalSnackbarHostState provides snackbarHostState) {
        if (!uiState.isInitialized || !splashFinished) {
            PetoraAnimatedSplashScreen()
            return@CompositionLocalProvider
        }

        val hasActiveSession = currentUser != null ||
            (uiState.preferences.isLoggedIn && uiState.preferences.loginMode == "GUEST")

        if (replayOnboarding || (!hasSeenOnboarding && !hasActiveSession)) {
            if (replayOnboarding) {
                BackHandler { replayOnboarding = false }
            }
            PetoraOnboardingScreen(
                onFinished = {
                    uiPrefs.edit().putBoolean("has_seen_onboarding", true).apply()
                    hasSeenOnboarding = true
                    replayOnboarding = false
                }
            )
            return@CompositionLocalProvider
        }

        if (!hasActiveSession) {
            LoginScreen(
                uiState = uiState,
                viewModel = viewModel,
                snackbarHostState = snackbarHostState,
                allowAutoSignIn = !explicitSignOutInSession,
                onSignedInSuccess = { explicitSignOutInSession = false }
            )
            return@CompositionLocalProvider
        }

        if (uiState.isAppLocked) {
            AppLockPinGateScreen(
                onUnlock = { enteredPin -> viewModel.unlockAppWithPin(enteredPin) }
            )
            return@CompositionLocalProvider
        }

        // Back navigation handler to return to HOME from secondary bottom tabs
        if (uiState.currentSection != MainNavSection.HOME && !showGlobalSearch && !showNotificationsSheet) {
            BackHandler {
                viewModel.navigateToSection(MainNavSection.HOME)
            }
        }

        val pendingNotifCount = remember(
            uiState.vaccinations,
            uiState.appointments,
            uiState.reminders
        ) {
            countPendingNotifications(uiState)
        }

        val navItems = remember {
            listOf(
                MainNavSection.HOME to Icons.Outlined.Home,
                MainNavSection.MY_PETS to Icons.Outlined.Pets,
                MainNavSection.CARE to Icons.Outlined.FavoriteBorder,
                MainNavSection.CALENDAR to Icons.Outlined.CalendarMonth,
                MainNavSection.PROFILE to Icons.Outlined.Person
            )
        }

        key(currentUser?.uid ?: "guest") {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isExpandedLayout = maxWidth >= 600.dp

            Scaffold(
                modifier = Modifier.fillMaxSize(),
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                topBar = {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.background
                        ),
                        title = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Pets,
                                        contentDescription = "Petora emblem",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = "Petora",
                                        style = MaterialTheme.typography.titleLarge,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = uiState.selectedPet?.let { "${it.name} • ${it.type}" }
                                            ?: "Everything Your Pet Needs",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        },
                        actions = {
                            IconButton(
                                onClick = { showGlobalSearch = true },
                                modifier = Modifier
                                    .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                                    .testTag("top_bar_search_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Search,
                                    contentDescription = "Search Petora"
                                )
                            }
                            IconButton(
                                onClick = { showNotificationsSheet = true },
                                modifier = Modifier
                                    .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                                    .testTag("top_bar_notifications_btn")
                            ) {
                                BadgedBox(
                                    badge = {
                                        if (pendingNotifCount > 0) {
                                            Badge(
                                                containerColor = MaterialTheme.colorScheme.secondary,
                                                contentColor = MaterialTheme.colorScheme.onSecondary
                                            ) {
                                                Text(
                                                    text = if (pendingNotifCount > 99) "99+" else pendingNotifCount.toString()
                                                )
                                            }
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Notifications,
                                        contentDescription = "Notifications & Reminders"
                                    )
                                }
                            }
                            IconButton(
                                onClick = { viewModel.openDialog(ActiveDialog.PetoraProSheet) },
                                modifier = Modifier
                                    .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                                    .testTag("top_bar_pro_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.WorkspacePremium,
                                    contentDescription = "Petora Pro",
                                    tint = if (uiState.preferences.isProSubscriber) {
                                        LocalPetoraColors.current.accentHoney
                                    } else {
                                        MaterialTheme.colorScheme.primary
                                    }
                                )
                            }
                        }
                    )
                },
                floatingActionButton = {
                    ContextualPetoraFab(uiState = uiState, viewModel = viewModel)
                },
                bottomBar = {
                    if (!isExpandedLayout) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = PetoraElevation.small,
                            modifier = Modifier.testTag("petora_bottom_nav")
                        ) {
                            navItems.forEach { (section, icon) ->
                                val isSelected = uiState.currentSection == section
                                NavigationBarItem(
                                    selected = isSelected,
                                    onClick = { viewModel.navigateToSection(section) },
                                    icon = {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = section.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = section.label,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                    ),
                                    modifier = Modifier.testTag("nav_tab_${section.route}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (isExpandedLayout) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.testTag("petora_nav_rail")
                        ) {
                            Spacer(Modifier.height(PetoraSpacing.sm))
                            navItems.forEach { (section, icon) ->
                                val isSelected = uiState.currentSection == section
                                NavigationRailItem(
                                    selected = isSelected,
                                    onClick = { viewModel.navigateToSection(section) },
                                    icon = {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = section.label
                                        )
                                    },
                                    label = { Text(section.label) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                    ),
                                    modifier = Modifier.testTag("rail_tab_${section.route}")
                                )
                            }
                        }
                        VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }

                    Crossfade(
                        targetState = uiState.currentSection,
                        label = "main_nav_crossfade",
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    ) { section ->
                        when (section) {
                            MainNavSection.HOME -> HomeDashboardScreen(uiState = uiState, viewModel = viewModel)
                            MainNavSection.MY_PETS -> MyPetsScreen(uiState = uiState, viewModel = viewModel)
                            MainNavSection.CARE -> CareHubScreen(uiState = uiState, viewModel = viewModel)
                            MainNavSection.CALENDAR -> CalendarAndRemindersScreen(uiState = uiState, viewModel = viewModel)
                            MainNavSection.PROFILE -> ProfileAndSettingsScreen(
                                uiState = uiState,
                                viewModel = viewModel,
                                onReplayOnboarding = { replayOnboarding = true },
                                onSignedOut = { explicitSignOutInSession = true }
                            )
                        }
                    }
                }

                PetoraDialogHost(uiState = uiState, viewModel = viewModel)

                if (showGlobalSearch) {
                    GlobalSearchBottomSheet(
                        uiState = uiState,
                        viewModel = viewModel,
                        onDismiss = { showGlobalSearch = false }
                    )
                }

                if (showNotificationsSheet) {
                    NotificationsCenterBottomSheet(
                        uiState = uiState,
                        viewModel = viewModel,
                        onDismiss = { showNotificationsSheet = false }
                    )
                }
            }
        }
        }
    }
}

@Composable
private fun ContextualPetoraFab(
    uiState: PetoraUiState,
    viewModel: PetoraViewModel
) {
    val petId = uiState.selectedPet?.id
    val (label, icon, onClick) = when (uiState.currentSection) {
        MainNavSection.HOME -> Triple("Reminder", Icons.Outlined.AddAlert) {
            viewModel.openDialog(ActiveDialog.AddReminder(petId))
        }
        MainNavSection.MY_PETS -> Triple("Add Pet", Icons.Outlined.Pets) {
            viewModel.openDialog(ActiveDialog.AddOrEditPet(null))
        }
        MainNavSection.CALENDAR -> Triple("Reminder", Icons.Outlined.AddAlert) {
            viewModel.openDialog(ActiveDialog.AddReminder(petId))
        }
        MainNavSection.PROFILE -> return
        MainNavSection.CARE -> {
            when (uiState.currentCareTab) {
                CareSubTab.HEALTH -> Triple("Health Log", Icons.Outlined.MonitorHeart) {
                    viewModel.openDialog(ActiveDialog.AddHealthRecord(petId))
                }
                CareSubTab.VACCINES -> Triple("Vaccine", Icons.Outlined.Vaccines) {
                    viewModel.openDialog(ActiveDialog.AddVaccination(petId))
                }
                CareSubTab.MEDS -> Triple("Medication", Icons.Outlined.Medication) {
                    viewModel.openDialog(ActiveDialog.AddMedication(petId))
                }
                CareSubTab.FEEDING -> Triple("Meal Plan", Icons.Outlined.Restaurant) {
                    viewModel.openDialog(ActiveDialog.AddFeedingSchedule(petId))
                }
                CareSubTab.GROOMING -> Triple("Grooming", Icons.Outlined.ContentCut) {
                    viewModel.openDialog(ActiveDialog.AddGrooming(petId))
                }
                CareSubTab.VET_VISITS -> Triple("Vet Visit", Icons.Outlined.LocalHospital) {
                    viewModel.openDialog(ActiveDialog.AddAppointment(petId))
                }
                CareSubTab.ACTIVITIES -> Triple("Activity", Icons.AutoMirrored.Outlined.DirectionsWalk) {
                    viewModel.openDialog(ActiveDialog.AddActivity(petId))
                }
                CareSubTab.TRAINING -> Triple("Training", Icons.Outlined.EmojiEvents) {
                    viewModel.openDialog(ActiveDialog.AddTrainingGoal(petId))
                }
                CareSubTab.EXPENSES -> Triple("Expense", Icons.Outlined.Payments) {
                    viewModel.openDialog(ActiveDialog.AddExpense(petId))
                }
                CareSubTab.DOCUMENTS -> Triple("Vault File", Icons.Outlined.UploadFile) {
                    viewModel.openDialog(ActiveDialog.AddDocument(petId))
                }
                CareSubTab.SHOPPING -> Triple("Shop Item", Icons.Outlined.AddShoppingCart) {
                    viewModel.openDialog(ActiveDialog.AddShoppingItem(petId))
                }
                CareSubTab.GUIDES -> return
                CareSubTab.JOURNALS -> Triple("Memory", Icons.AutoMirrored.Outlined.MenuBook) {
                    viewModel.openDialog(ActiveDialog.AddJournalEntry(petId))
                }
            }
        }
    }

    ExtendedFloatingActionButton(
        onClick = onClick,
        shape = RoundedCornerShape(PetoraCorners.card),
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        icon = { Icon(icon, contentDescription = label) },
        text = { Text(label, style = MaterialTheme.typography.labelLarge) },
        modifier = Modifier.testTag("contextual_fab")
    )
}

@Composable
private fun AppLockPinGateScreen(
    onUnlock: (String) -> Boolean
) {
    var pin by remember { mutableStateOf("") }
    var pinVisible by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .testTag("app_lock_gate_screen"),
        color = MaterialTheme.colorScheme.background
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(PetoraSpacing.lg),
            contentAlignment = Alignment.Center
        ) {
            PetoraCard(
                elevation = PetoraElevation.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 440.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(PetoraSpacing.md)
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Lock,
                            contentDescription = "App Lock",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(32.dp)
                        )
                    }

                    Text(
                        text = "Petora Private Lock",
                        style = MaterialTheme.typography.headlineSmall,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Enter your Petora App Lock PIN to access your pet records.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    PetoraTextField(
                        value = pin,
                        onValueChange = {
                            pin = it
                            errorText = null
                        },
                        label = "PIN Code",
                        placeholder = "Enter PIN",
                        leadingIcon = Icons.Outlined.Key,
                        trailingContent = {
                            IconButton(onClick = { pinVisible = !pinVisible }) {
                                Icon(
                                    imageVector = if (pinVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                    contentDescription = if (pinVisible) "Hide PIN" else "Show PIN"
                                )
                            }
                        },
                        visualTransformation = if (pinVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        errorText = errorText,
                        modifier = Modifier.testTag("app_lock_pin_input")
                    )

                    PetoraPrimaryButton(
                        text = "Unlock Petora",
                        icon = Icons.Outlined.LockOpen,
                        onClick = {
                            if (pin.isBlank()) {
                                errorText = "Please enter your PIN."
                            } else if (!onUnlock(pin)) {
                                errorText = "Incorrect PIN. Try again."
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("app_lock_unlock_btn")
                    )
                }
            }
        }
    }
}
