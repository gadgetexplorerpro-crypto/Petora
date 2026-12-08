package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.auth.GoogleSignInButton
import com.example.auth.authStateFlow
import com.example.ui.components.*
import com.example.ui.theme.LocalPetoraColors
import com.example.ui.theme.PetoraCorners
import com.example.ui.theme.PetoraElevation
import com.example.ui.theme.PetoraSpacing
import com.example.util.PetoraLegalConfig
import com.example.util.PetoraStorageManager
import com.example.viewmodel.ActiveDialog
import com.example.viewmodel.MainNavSection
import com.example.viewmodel.PetoraUiState
import com.example.viewmodel.PetoraViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

@Composable
fun ProfileAndSettingsScreen(
    uiState: PetoraUiState,
    viewModel: PetoraViewModel,
    onReplayOnboarding: () -> Unit = {},
    onSignedOut: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val googleUser by remember { Firebase.auth.authStateFlow() }.collectAsStateWithLifecycle(
        initialValue = try { Firebase.auth.currentUser } catch (_: Throwable) { null }
    )
    val ext = LocalPetoraColors.current
    val context = LocalContext.current
    val prefs = uiState.preferences

    var ownerName by remember(prefs.ownerName) { mutableStateOf(prefs.ownerName) }
    var ownerEmail by remember(prefs.ownerEmail) { mutableStateOf(prefs.ownerEmail) }
    var ownerPhone by remember(prefs.ownerPhone) { mutableStateOf(prefs.ownerPhone) }
    var pinInput by remember(prefs.appLockPin) { mutableStateOf(prefs.appLockPin) }

    var privacyUrlInput by remember(prefs.privacyPolicyGithubUrl) { mutableStateOf(prefs.privacyPolicyGithubUrl) }
    var termsUrlInput by remember(prefs.termsGithubUrl) { mutableStateOf(prefs.termsGithubUrl) }
    var deleteAccountUrlInput by remember(prefs.deleteAccountGithubUrl) { mutableStateOf(prefs.deleteAccountGithubUrl) }
    var deleteDataUrlInput by remember(prefs.deleteDataGithubUrl) { mutableStateOf(prefs.deleteDataGithubUrl) }
    var githubRepoInput by remember { mutableStateOf("") }
    var showEditLegalUrls by remember { mutableStateOf(false) }

    var showDeleteAllConfirm by remember { mutableStateOf(false) }
    var showDeleteAccountConfirm by remember { mutableStateOf(false) }
    var showDeleteSelectedPetConfirm by remember { mutableStateOf(false) }
    var showLegalDialogTitle by remember { mutableStateOf<String?>(null) }
    var showLegalDialogBody by remember { mutableStateOf("") }
    var localStorageBytes by remember { mutableLongStateOf(PetoraStorageManager.calculateLocalStorageBytes(context)) }

    if (showDeleteAllConfirm) {
        ConfirmDestructiveDialog(
            title = "Delete All User Data?",
            message = "This will permanently erase all pet profiles, health records, vaccinations, medications, expenses, documents, and reminders stored on this device.",
            confirmButtonText = "Erase All Data",
            onConfirm = { viewModel.deleteAllDataWithConfirmation() },
            onDismiss = { showDeleteAllConfirm = false }
        )
    }

    if (showDeleteAccountConfirm) {
        ConfirmDestructiveDialog(
            title = "Delete Account & All Data?",
            message = "This permanently removes your Petora account credentials (name, email, phone, password, and PIN) along with every pet profile, health log, medication, expense, reminder, and Vault document on this device.",
            confirmButtonText = "Delete Account",
            onConfirm = { viewModel.deleteAccountAndAllDataWithConfirmation() },
            onDismiss = { showDeleteAccountConfirm = false }
        )
    }

    if (showDeleteSelectedPetConfirm && uiState.selectedPet != null) {
        val pet = uiState.selectedPet
        ConfirmDestructiveDialog(
            title = "Delete ${pet.name}'s Profile?",
            message = "Confirming will permanently remove ${pet.name} and all linked health, feeding, and expense records.",
            confirmButtonText = "Delete ${pet.name}",
            onConfirm = { viewModel.deletePetProfile(pet.id, pet.name) },
            onDismiss = { showDeleteSelectedPetConfirm = false }
        )
    }

    if (showLegalDialogTitle != null) {
        AlertDialog(
            onDismissRequest = { showLegalDialogTitle = null },
            shape = RoundedCornerShape(PetoraCorners.sheet),
            title = { Text(showLegalDialogTitle!!, style = MaterialTheme.typography.titleLarge) },
            text = {
                Text(showLegalDialogBody, style = MaterialTheme.typography.bodyMedium)
            },
            confirmButton = {
                TextButton(
                    onClick = { showLegalDialogTitle = null },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text("Close")
                }
            }
        )
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp)
                .testTag("profile_settings_list"),
            contentPadding = PaddingValues(PetoraSpacing.md),
            verticalArrangement = Arrangement.spacedBy(PetoraSpacing.md)
        ) {
            // 1. Petora Pro Banner & Subscription Management
            item {
                PetoraCard(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
                    elevation = PetoraElevation.medium
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                Icons.Outlined.WorkspacePremium,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(28.dp)
                            )
                            Column {
                                Text(
                                    text = if (prefs.isProSubscriber) "Petora Pro Active" else "Petora Pro",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = if (prefs.isProSubscriber) {
                                        "Entitlement: ${prefs.activeSubscriptionSku ?: "Verified"}"
                                    } else {
                                        "Free Plan (${uiState.activePets.size}/2 Pets • ${uiState.documents.size}/5 Vault files)"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                        StatusPill(
                            text = if (prefs.isProSubscriber) "PRO" else "FREE",
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    }

                    Text(
                        text = "Unlock unlimited pet profiles, advanced vaccination & medication scheduling, unlimited document vault, expense analytics, custom palettes, and report exports.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)) {
                        PetoraPrimaryButton(
                            text = if (prefs.isProSubscriber) "Subscription" else "Upgrade Pro",
                            onClick = { viewModel.openDialog(ActiveDialog.PetoraProSheet) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("settings_open_pro_sheet_btn")
                        )
                        PetoraOutlinedButton(
                            text = "Restore",
                            onClick = { viewModel.restoreProPurchases() },
                            modifier = Modifier.testTag("settings_restore_purchases_btn")
                        )
                    }

                    TextButton(
                        onClick = {
                            viewModel.billingManager.openPlayStoreSubscriptionManagement(
                                context,
                                prefs.activeSubscriptionSku
                            )
                        },
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Outlined.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Manage Subscriptions in Google Play Store")
                    }
                }
            }

            // 2. Personal Profile & Pet Management
            item {
                SectionHeader(title = "Personal Profile & Pet Management")
                PetoraCard(elevation = PetoraElevation.small) {
                    if (googleUser != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (googleUser?.photoUrl != null) {
                                AsyncImage(
                                    model = googleUser?.photoUrl,
                                    contentDescription = "Google account photo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Outlined.AccountCircle,
                                    contentDescription = "Google account",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(44.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = googleUser?.displayName?.takeIf { it.isNotBlank() } ?: prefs.ownerName,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = googleUser?.email?.takeIf { it.isNotBlank() } ?: prefs.ownerEmail,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            StatusPill(
                                text = "Google Auth",
                                containerColor = ext.successContainer,
                                contentColor = ext.success
                            )
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    } else if (prefs.loginMode == "GUEST") {
                        GoogleSignInButton(
                            buttonText = "Connect Google Account",
                            onAuthSuccess = { user ->
                                viewModel.completeGoogleSignIn(
                                    displayName = user.displayName,
                                    email = user.email,
                                    showWelcomeMessage = true
                                )
                            },
                            onAuthError = { msg -> viewModel.showMessage(msg) },
                            onAuthCancelled = { viewModel.showMessage("Google Sign-In cancelled.") }
                        )
                    }

                    PetoraTextField(
                        value = ownerName,
                        onValueChange = { ownerName = it },
                        label = "Owner Name",
                        leadingIcon = Icons.Outlined.Person
                    )
                    PetoraTextField(
                        value = ownerEmail,
                        onValueChange = { ownerEmail = it },
                        label = "Email",
                        leadingIcon = Icons.Outlined.Email
                    )
                    PetoraTextField(
                        value = ownerPhone,
                        onValueChange = { ownerPhone = it },
                        label = "Phone Number",
                        leadingIcon = Icons.Outlined.Phone
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPill(
                            text = when {
                                googleUser != null || prefs.loginMode == "GOOGLE" -> "Signed In with Google"
                                prefs.loginMode == "GUEST" -> "Guest Mode (Offline)"
                                else -> "Offline Profile"
                            },
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        PetoraOutlinedButton(
                            text = "Sign Out",
                            icon = Icons.AutoMirrored.Outlined.Logout,
                            onClick = { viewModel.signOut(onComplete = onSignedOut) },
                            modifier = Modifier.testTag("sign_out_btn")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)
                    ) {
                        PetoraOutlinedButton(
                            text = "Pets (${uiState.activePets.size})",
                            icon = Icons.Outlined.Pets,
                            onClick = { viewModel.navigateToSection(MainNavSection.MY_PETS) },
                            modifier = Modifier.weight(1f)
                        )
                        PetoraPrimaryButton(
                            text = "Save Profile",
                            onClick = {
                                viewModel.updatePreferences {
                                    it.copy(
                                        ownerName = ownerName.trim().ifBlank { "Pet Parent" },
                                        ownerEmail = ownerEmail.trim(),
                                        ownerPhone = ownerPhone.trim()
                                    )
                                }
                                viewModel.showMessage("Personal profile saved.")
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("save_personal_profile_btn")
                        )
                    }
                }
            }

            // 3. Appearance, Theme, Language & Currency
            item {
                SectionHeader(title = "Appearance, Language & Currency")
                PetoraCard(elevation = PetoraElevation.small) {
                    Text("Theme Mode", style = MaterialTheme.typography.titleSmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)) {
                        listOf("SYSTEM" to "System", "LIGHT" to "Light", "DARK" to "Dark").forEach { (modeKey, label) ->
                            FilterChip(
                                selected = prefs.themeMode == modeKey,
                                onClick = {
                                    viewModel.updatePreferences { it.copy(themeMode = modeKey) }
                                },
                                shape = CircleShape,
                                label = { Text(label) },
                                modifier = Modifier.testTag("theme_mode_${modeKey.lowercase()}")
                            )
                        }
                    }

                    Text("Brand Color Palette", style = MaterialTheme.typography.titleSmall)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)
                    ) {
                        listOf(
                            "TEAL" to "Warm Teal & Coral",
                            "CORAL" to "Soft Orange",
                            "BOTANICAL" to "Botanical Sage",
                            "OCEAN" to "Ocean Breeze"
                        ).forEach { (palKey, label) ->
                            val isSelected = prefs.accentPalette == palKey ||
                                (palKey == "TEAL" && prefs.accentPalette !in listOf("CORAL", "BOTANICAL", "OCEAN"))
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    viewModel.updatePreferences { it.copy(accentPalette = palKey) }
                                },
                                shape = CircleShape,
                                label = { Text(label) }
                            )
                        }
                    }

                    Text("Local Currency Selection", style = MaterialTheme.typography.titleSmall)
                    val currencies = listOf(
                        Triple("USD", "$", "USD ($)"),
                        Triple("EUR", "€", "EUR (€)"),
                        Triple("GBP", "£", "GBP (£)"),
                        Triple("CAD", "CA$", "CAD (CA$)"),
                        Triple("AUD", "A$", "AUD (A$)"),
                        Triple("INR", "₹", "INR (₹)"),
                        Triple("JPY", "¥", "JPY (¥)")
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        currencies.forEach { (code, sym, label) ->
                            FilterChip(
                                selected = prefs.currencyCode == code,
                                onClick = {
                                    viewModel.updatePreferences { it.copy(currencyCode = code, currencySymbol = sym) }
                                },
                                shape = CircleShape,
                                label = { Text(label) }
                            )
                        }
                    }

                    Text("App Display Language", style = MaterialTheme.typography.titleSmall)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)
                    ) {
                        listOf("en" to "English", "es" to "Español", "fr" to "Français", "de" to "Deutsch").forEach { (code, name) ->
                            FilterChip(
                                selected = prefs.languageCode == code,
                                onClick = {
                                    viewModel.updatePreferences { it.copy(languageCode = code) }
                                    viewModel.showMessage("Language preference set to $name.")
                                },
                                shape = CircleShape,
                                label = { Text(name) }
                            )
                        }
                    }
                }
            }

            // 4. Notifications, Privacy & App Lock
            item {
                SectionHeader(title = "Notifications, Privacy & App Lock")
                PetoraCard(elevation = PetoraElevation.small) {
                    SettingsSwitchRow(
                        title = "Enable All Care Notifications",
                        subtitle = "Master toggle for WorkManager reminder notifications",
                        checked = prefs.notificationsEnabled,
                        onCheckedChange = { enabled ->
                            viewModel.updatePreferences { it.copy(notificationsEnabled = enabled) }
                        }
                    )
                    SettingsSwitchRow(
                        title = "Feeding & Hydration Reminders",
                        subtitle = "Breakfast, lunch, dinner, and water alerts",
                        checked = prefs.feedingNotifications,
                        onCheckedChange = { enabled ->
                            viewModel.updatePreferences { it.copy(feedingNotifications = enabled) }
                        }
                    )
                    SettingsSwitchRow(
                        title = "Medication Dose Reminders",
                        subtitle = "Alerts for prescribed pet medication times",
                        checked = prefs.medicationNotifications,
                        onCheckedChange = { enabled ->
                            viewModel.updatePreferences { it.copy(medicationNotifications = enabled) }
                        }
                    )
                    SettingsSwitchRow(
                        title = "Veterinary Appointment Alerts",
                        subtitle = "Upcoming clinic visit notifications",
                        checked = prefs.appointmentNotifications,
                        onCheckedChange = { enabled ->
                            viewModel.updatePreferences { it.copy(appointmentNotifications = enabled) }
                        }
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))

                    SettingsSwitchRow(
                        title = "App Lock Protection (PIN)",
                        subtitle = "Require PIN authentication when opening Petora",
                        checked = prefs.appLockEnabled,
                        onCheckedChange = { enabled ->
                            viewModel.updatePreferences {
                                it.copy(
                                    appLockEnabled = enabled,
                                    appLockPin = if (pinInput.isBlank() && enabled) "1234" else pinInput
                                )
                            }
                            if (enabled && pinInput.isBlank()) {
                                pinInput = "1234"
                                viewModel.showMessage("App Lock enabled with default PIN 1234.")
                            }
                        }
                    )

                    if (prefs.appLockEnabled) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)
                        ) {
                            PetoraTextField(
                                value = pinInput,
                                onValueChange = { if (it.length <= 6) pinInput = it },
                                label = "4-6 Digit App Lock PIN",
                                leadingIcon = Icons.Outlined.Lock,
                                modifier = Modifier.weight(1f)
                            )
                            PetoraSecondaryButton(
                                text = "Update",
                                onClick = {
                                    if (pinInput.length >= 4) {
                                        viewModel.updatePreferences { it.copy(appLockPin = pinInput) }
                                        viewModel.showMessage("App Lock PIN updated.")
                                    } else {
                                        viewModel.showMessage("PIN must be at least 4 digits.")
                                    }
                                }
                            )
                        }
                    }
                }
            }

            // 5. Data Export, Backup & Restore, Storage Management & Destructive Controls
            item {
                SectionHeader(title = "Backup, Export, Storage & Data Controls")
                PetoraCard(elevation = PetoraElevation.small) {
                    val kb = (localStorageBytes / 1024L).coerceAtLeast(1L)
                    Text(
                        text = "Local Offline Storage Used: $kb KB • 100% On-Device Private SQLite & Vault",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)
                    ) {
                        PetoraPrimaryButton(
                            text = "Backup / Restore",
                            icon = Icons.Outlined.Backup,
                            onClick = { viewModel.openBackupModal() },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("open_backup_restore_btn")
                        )
                        PetoraSecondaryButton(
                            text = "Export Data",
                            icon = Icons.Outlined.IosShare,
                            onClick = {
                                val pet = uiState.selectedPet ?: uiState.activePets.firstOrNull()
                                if (pet != null) {
                                    viewModel.exportPetComprehensiveReport(context, pet)
                                } else {
                                    viewModel.exportFullBackupToShare(context)
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)
                    ) {
                        PetoraOutlinedButton(
                            text = "Clear Cache",
                            icon = Icons.Outlined.CleaningServices,
                            onClick = {
                                PetoraStorageManager.clearAppCache(context)
                                localStorageBytes = PetoraStorageManager.calculateLocalStorageBytes(context)
                                viewModel.showMessage("Temporary cache cleared.")
                            },
                            modifier = Modifier.weight(1f)
                        )

                        if (uiState.selectedPet != null) {
                            PetoraOutlinedButton(
                                text = "Delete ${uiState.selectedPet.name}",
                                isDestructive = true,
                                onClick = { showDeleteSelectedPetConfirm = true },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    PetoraPrimaryButton(
                        text = "Delete All Pet Data (Keep Account)",
                        icon = Icons.Outlined.DeleteSweep,
                        containerColor = ext.danger,
                        onClick = { showDeleteAllConfirm = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("delete_all_user_data_btn")
                    )

                    PetoraOutlinedButton(
                        text = "Delete Account & All Data",
                        icon = Icons.Outlined.DeleteForever,
                        isDestructive = true,
                        onClick = { showDeleteAccountConfirm = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("delete_account_and_data_btn")
                    )
                }
            }

            // 6. Help, Support, Legal Policies, GitHub URLs & About Petora
            item {
                SectionHeader(title = "Help, Legal, GitHub URLs & About Petora")
                PetoraCard(elevation = PetoraElevation.small) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)
                    ) {
                        PetoraOutlinedButton(
                            text = "Help Guide",
                            icon = Icons.Outlined.HelpOutline,
                            onClick = {
                                showLegalDialogTitle = "Help & Support"
                                showLegalDialogBody =
                                    "Petora works completely offline. Use the bottom tabs to switch between Home, My Pets, Care (13 dedicated trackers), Calendar, and Profile.\n\nNeed to move data to a new phone? Tap 'Backup / Restore' above to export a complete JSON backup file."
                            },
                            modifier = Modifier.weight(1f)
                        )
                        PetoraOutlinedButton(
                            text = "Welcome Tour",
                            icon = Icons.Outlined.Slideshow,
                            onClick = onReplayOnboarding,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    SettingsLegalUrlRow(
                        title = "Privacy Policy",
                        url = prefs.privacyPolicyGithubUrl,
                        onReadInApp = {
                            showLegalDialogTitle = "Petora Privacy Policy"
                            showLegalDialogBody = PetoraLegalConfig.privacyPolicySections.joinToString("\n\n") { (h, b) -> "$h\n$b" }
                        },
                        onOpenGithub = {
                            if (!PetoraLegalConfig.openExternalUrl(context, prefs.privacyPolicyGithubUrl)) {
                                viewModel.showMessage("Could not open Privacy Policy GitHub URL.")
                            }
                        },
                        onCopy = {
                            PetoraLegalConfig.copyToClipboard(context, "Privacy Policy GitHub URL", prefs.privacyPolicyGithubUrl)
                            viewModel.showMessage("Privacy Policy GitHub URL copied.")
                        }
                    )

                    SettingsLegalUrlRow(
                        title = "Terms & Conditions",
                        url = prefs.termsGithubUrl,
                        onReadInApp = {
                            showLegalDialogTitle = "Petora Terms & Conditions"
                            showLegalDialogBody = PetoraLegalConfig.termsSections.joinToString("\n\n") { (h, b) -> "$h\n$b" }
                        },
                        onOpenGithub = {
                            if (!PetoraLegalConfig.openExternalUrl(context, prefs.termsGithubUrl)) {
                                viewModel.showMessage("Could not open Terms GitHub URL.")
                            }
                        },
                        onCopy = {
                            PetoraLegalConfig.copyToClipboard(context, "Terms GitHub URL", prefs.termsGithubUrl)
                            viewModel.showMessage("Terms GitHub URL copied.")
                        }
                    )

                    SettingsLegalUrlRow(
                        title = "Delete Account URL",
                        url = prefs.deleteAccountGithubUrl,
                        onReadInApp = {
                            showLegalDialogTitle = "Account Deletion Policy"
                            showLegalDialogBody = PetoraLegalConfig.deleteAccountSections.joinToString("\n\n") { (h, b) -> "$h\n$b" }
                        },
                        onOpenGithub = {
                            if (!PetoraLegalConfig.openExternalUrl(context, prefs.deleteAccountGithubUrl)) {
                                viewModel.showMessage("Could not open Delete Account GitHub URL.")
                            }
                        },
                        onCopy = {
                            PetoraLegalConfig.copyToClipboard(context, "Delete Account GitHub URL", prefs.deleteAccountGithubUrl)
                            viewModel.showMessage("Delete Account GitHub URL copied.")
                        }
                    )

                    SettingsLegalUrlRow(
                        title = "Delete Data URL",
                        url = prefs.deleteDataGithubUrl,
                        onReadInApp = {
                            showLegalDialogTitle = "Data Deletion Policy"
                            showLegalDialogBody = PetoraLegalConfig.deleteDataSections.joinToString("\n\n") { (h, b) -> "$h\n$b" }
                        },
                        onOpenGithub = {
                            if (!PetoraLegalConfig.openExternalUrl(context, prefs.deleteDataGithubUrl)) {
                                viewModel.showMessage("Could not open Delete Data GitHub URL.")
                            }
                        },
                        onCopy = {
                            PetoraLegalConfig.copyToClipboard(context, "Delete Data GitHub URL", prefs.deleteDataGithubUrl)
                            viewModel.showMessage("Delete Data GitHub URL copied.")
                        }
                    )

                    val usingSampleUrls = listOf(
                        prefs.privacyPolicyGithubUrl,
                        prefs.deleteAccountGithubUrl,
                        prefs.deleteDataGithubUrl
                    ).any { PetoraLegalConfig.isPlaceholderGithubUrl(it) }

                    if (usingSampleUrls) {
                        PetoraStateBannerCard(
                            icon = Icons.Outlined.LinkOff,
                            title = "Replace Sample GitHub URLs Before Play Store Release",
                            message = "The default petora-care/petora-legal sample URLs return 404 until hosted. Push this project (containing legal/ and docs/) to your GitHub repo, then tap 'Customize GitHub Legal URLs' below to auto-fill your live URLs."
                        )
                    }

                    PetoraOutlinedButton(
                        text = if (showEditLegalUrls) "Hide GitHub URL Editor" else "Customize GitHub Legal URLs",
                        icon = Icons.Outlined.Edit,
                        onClick = { showEditLegalUrls = !showEditLegalUrls },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("toggle_edit_legal_urls_btn")
                    )

                    if (showEditLegalUrls) {
                        Column(verticalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)) {
                            PetoraTextField(
                                value = githubRepoInput,
                                onValueChange = { githubRepoInput = it },
                                label = "Quick Auto-Fill from Your GitHub Repo URL",
                                placeholder = "https://github.com/username/petora",
                                leadingIcon = Icons.Outlined.Link
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)
                            ) {
                                PetoraSecondaryButton(
                                    text = "Repo (/legal/*.md)",
                                    onClick = {
                                        val generated = PetoraLegalConfig.buildUrlsFromGithubRepo(githubRepoInput)
                                        if (generated != null) {
                                            privacyUrlInput = generated[0]
                                            termsUrlInput = generated[1]
                                            deleteAccountUrlInput = generated[2]
                                            deleteDataUrlInput = generated[3]
                                            viewModel.showMessage("Populated GitHub Repo URLs. Tap Save to apply.")
                                        } else {
                                            viewModel.showMessage("Enter a valid GitHub repo URL like https://github.com/user/repo")
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                                PetoraSecondaryButton(
                                    text = "Pages (HTML)",
                                    onClick = {
                                        val generated = PetoraLegalConfig.buildGithubPagesUrlsFromRepo(githubRepoInput)
                                        if (generated != null) {
                                            privacyUrlInput = generated[0]
                                            termsUrlInput = generated[1]
                                            deleteAccountUrlInput = generated[2]
                                            deleteDataUrlInput = generated[3]
                                            viewModel.showMessage("Populated GitHub Pages HTML URLs. Tap Save to apply.")
                                        } else {
                                            viewModel.showMessage("Enter a valid GitHub repo URL like https://github.com/user/repo")
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            PetoraTextField(
                                value = privacyUrlInput,
                                onValueChange = { privacyUrlInput = it },
                                label = "Privacy Policy GitHub URL"
                            )
                            PetoraTextField(
                                value = termsUrlInput,
                                onValueChange = { termsUrlInput = it },
                                label = "Terms & Conditions GitHub URL"
                            )
                            PetoraTextField(
                                value = deleteAccountUrlInput,
                                onValueChange = { deleteAccountUrlInput = it },
                                label = "Delete Account GitHub URL"
                            )
                            PetoraTextField(
                                value = deleteDataUrlInput,
                                onValueChange = { deleteDataUrlInput = it },
                                label = "Delete Data GitHub URL"
                            )
                            PetoraPrimaryButton(
                                text = "Save GitHub URLs",
                                onClick = {
                                    viewModel.updateLegalUrls(
                                        privacyUrl = privacyUrlInput,
                                        termsUrl = termsUrlInput,
                                        deleteAccountUrl = deleteAccountUrlInput,
                                        deleteDataUrl = deleteDataUrlInput
                                    )
                                    showEditLegalUrls = false
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("save_legal_urls_btn")
                            )
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("About Petora", style = MaterialTheme.typography.labelLarge)
                        Text("Version 1.0 (Offline-First Production)", style = MaterialTheme.typography.labelMedium)
                    }
                }
                Spacer(Modifier.height(PetoraSpacing.lg))
            }
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun SettingsLegalUrlRow(
    title: String,
    url: String,
    onReadInApp: () -> Unit,
    onOpenGithub: () -> Unit,
    onCopy: () -> Unit
) {
    val isPlaceholder = PetoraLegalConfig.isPlaceholderGithubUrl(url)
    Surface(
        shape = RoundedCornerShape(PetoraCorners.input),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(
                text = if (isPlaceholder) "Sample URL not hosted yet — customize below after pushing to GitHub" else url,
                style = MaterialTheme.typography.labelSmall,
                color = if (isPlaceholder) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.primary,
                maxLines = if (isPlaceholder) 2 else 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(PetoraSpacing.sm),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PetoraSecondaryButton(
                    text = "Read",
                    onClick = onReadInApp,
                    modifier = Modifier.weight(1f)
                )
                if (!isPlaceholder) {
                    PetoraOutlinedButton(
                        text = "GitHub",
                        icon = Icons.AutoMirrored.Outlined.OpenInNew,
                        onClick = onOpenGithub
                    )
                    IconButton(
                        onClick = onCopy,
                        modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    ) {
                        Icon(Icons.Outlined.ContentCopy, contentDescription = "Copy $title URL")
                    }
                }
            }
        }
    }
}
