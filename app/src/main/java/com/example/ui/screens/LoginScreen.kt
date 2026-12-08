package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.auth.GoogleSignInButton
import com.example.auth.attemptAutoSignIn
import com.example.ui.components.*
import com.example.ui.theme.LocalPetoraColors
import com.example.ui.theme.PetoraCorners
import com.example.ui.theme.PetoraElevation
import com.example.ui.theme.PetoraSpacing
import com.example.util.PetoraLegalConfig
import com.example.viewmodel.PetoraUiState
import com.example.viewmodel.PetoraViewModel

enum class LoginSubPage {
    LOGIN_FORM,
    PRIVACY_POLICY,
    TERMS,
    DELETE_ACCOUNT,
    DELETE_DATA
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    uiState: PetoraUiState,
    viewModel: PetoraViewModel,
    snackbarHostState: SnackbarHostState,
    allowAutoSignIn: Boolean = true,
    onSignedInSuccess: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val prefs = uiState.preferences
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var subPage by remember { mutableStateOf(LoginSubPage.LOGIN_FORM) }
    var acceptedLegal by remember(prefs.acceptedTermsAndPrivacyAtMillis) {
        mutableStateOf(prefs.acceptedTermsAndPrivacyAtMillis != null)
    }
    var legalError by remember { mutableStateOf(false) }
    var googleAuthError by remember { mutableStateOf<String?>(null) }

    var showDeleteAccountConfirm by remember { mutableStateOf(false) }
    var showDeleteDataConfirm by remember { mutableStateOf(false) }

    // Silent Google Auto-Sign-In on startup when user previously consented and did not explicitly sign out
    LaunchedEffect(allowAutoSignIn, prefs.acceptedTermsAndPrivacyAtMillis) {
        if (allowAutoSignIn && prefs.acceptedTermsAndPrivacyAtMillis != null) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = { user ->
                    viewModel.completeGoogleSignIn(
                        displayName = user.displayName,
                        email = user.email,
                        showWelcomeMessage = true
                    )
                    onSignedInSuccess()
                },
                onUnauthenticated = { /* Leave user on interactive Google Sign-In screen */ },
                scope = this
            )
        }
    }

    if (subPage != LoginSubPage.LOGIN_FORM) {
        BackHandler {
            subPage = LoginSubPage.LOGIN_FORM
        }
    }

    if (showDeleteAccountConfirm) {
        ConfirmDestructiveDialog(
            title = "Delete Account & All Data?",
            message = "This permanently removes your Petora account credentials, all pet records, medications, expenses, reminders, and Vault files on this device.",
            confirmButtonText = "Delete Account",
            onConfirm = {
                viewModel.deleteAccountAndAllDataWithConfirmation()
                subPage = LoginSubPage.LOGIN_FORM
            },
            onDismiss = { showDeleteAccountConfirm = false }
        )
    }

    if (showDeleteDataConfirm) {
        ConfirmDestructiveDialog(
            title = "Delete All Stored Pet Data?",
            message = "This permanently removes all pets, health logs, vaccines, medications, expenses, reminders, and local Vault documents while keeping your app settings.",
            confirmButtonText = "Delete All Data",
            onConfirm = {
                viewModel.deleteAllDataWithConfirmation()
                subPage = LoginSubPage.LOGIN_FORM
            },
            onDismiss = { showDeleteDataConfirm = false }
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            if (subPage != LoginSubPage.LOGIN_FORM) {
                val subPageTitle = when (subPage) {
                    LoginSubPage.PRIVACY_POLICY -> "Privacy Policy"
                    LoginSubPage.TERMS -> "Terms & Conditions"
                    LoginSubPage.DELETE_ACCOUNT -> "Delete Account"
                    LoginSubPage.DELETE_DATA -> "Delete Data"
                    LoginSubPage.LOGIN_FORM -> "Sign In"
                }
                TopAppBar(
                    title = {
                        Text(
                            text = subPageTitle,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = { subPage = LoginSubPage.LOGIN_FORM },
                            modifier = Modifier.testTag("legal_subpage_back_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                                contentDescription = "Back to Login"
                            )
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        Crossfade(
            targetState = subPage,
            label = "login_subpage_crossfade",
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) { currentSubPage ->
            when (currentSubPage) {
                LoginSubPage.LOGIN_FORM -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f),
                                        MaterialTheme.colorScheme.background
                                    )
                                )
                            )
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = PetoraSpacing.lg, vertical = PetoraSpacing.md),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 500.dp),
                            verticalArrangement = Arrangement.spacedBy(PetoraSpacing.md)
                        ) {
                            // Branded Petora Header Card
                            PetoraCard(
                                containerColor = MaterialTheme.colorScheme.surface,
                                elevation = PetoraElevation.medium
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(PetoraSpacing.md)
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.img_petora_logo),
                                        contentDescription = "Petora emblem",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(64.dp)
                                            .clip(RoundedCornerShape(18.dp))
                                    )
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)
                                        ) {
                                            Text(
                                                text = "Petora",
                                                style = MaterialTheme.typography.headlineMedium,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            StatusPill(
                                                text = "Google Auth",
                                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                        }
                                        Text(
                                            text = "Everything Your Pet Needs, In One Place.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }

                            // Google Sign-In Primary Card
                            PetoraCard(elevation = PetoraElevation.small) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.secondaryContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.VerifiedUser,
                                            contentDescription = "Secure Google Authentication",
                                            tint = MaterialTheme.colorScheme.secondary,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Welcome Pet Parent",
                                            style = MaterialTheme.typography.titleLarge
                                        )
                                        Text(
                                            text = "Sign in quickly with Google. All your pet health records, vaccines, and reminders also remain fast and available offline.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                // Feature Highlights Pills
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    LoginHighlightRow(Icons.Outlined.Pets, "Multi-pet profiles, weight charts & daily care")
                                    LoginHighlightRow(Icons.Outlined.Vaccines, "Vaccines, medications & smart reminders")
                                    LoginHighlightRow(Icons.Outlined.Shield, "Private local Vault & offline access anytime")
                                }

                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                                // Short "Agree to Privacy & Terms" checkbox row (strictly short words only!)
                                Column {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Checkbox(
                                            checked = acceptedLegal,
                                            onCheckedChange = {
                                                acceptedLegal = it
                                                if (it) legalError = false
                                            },
                                            modifier = Modifier
                                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                                .testTag("login_terms_checkbox")
                                        )
                                        Row(
                                            modifier = Modifier.weight(1f),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = "Agree to",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = "Privacy",
                                                style = MaterialTheme.typography.labelLarge.copy(
                                                    textDecoration = TextDecoration.Underline
                                                ),
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .clickable { subPage = LoginSubPage.PRIVACY_POLICY }
                                                    .padding(horizontal = 4.dp, vertical = 10.dp)
                                                    .testTag("login_inline_privacy_link")
                                            )
                                            Text(
                                                text = "&",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Text(
                                                text = "Terms",
                                                style = MaterialTheme.typography.labelLarge.copy(
                                                    textDecoration = TextDecoration.Underline
                                                ),
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .clickable { subPage = LoginSubPage.TERMS }
                                                    .padding(horizontal = 4.dp, vertical = 10.dp)
                                                    .testTag("login_inline_terms_link")
                                            )
                                        }
                                    }
                                    if (legalError) {
                                        Text(
                                            text = "Please agree to Privacy & Terms before continuing.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = LocalPetoraColors.current.danger,
                                            modifier = Modifier.padding(start = 12.dp)
                                        )
                                    }
                                }

                                if (googleAuthError != null) {
                                    PetoraStateBannerCard(
                                        icon = Icons.Outlined.ErrorOutline,
                                        title = "Sign-In Notice",
                                        message = googleAuthError!!,
                                        isError = true
                                    )
                                }

                                // Interactive Google Sign-In Button (GetSignInWithGoogleOption)
                                GoogleSignInButton(
                                    buttonText = "Sign in with Google",
                                    onBeforeLaunch = {
                                        googleAuthError = null
                                        if (!acceptedLegal) {
                                            legalError = true
                                            viewModel.showMessage("Please agree to Privacy & Terms first.")
                                            false
                                        } else {
                                            true
                                        }
                                    },
                                    onAuthSuccess = { user ->
                                        googleAuthError = null
                                        viewModel.completeGoogleSignIn(
                                            displayName = user.displayName,
                                            email = user.email,
                                            showWelcomeMessage = true
                                        )
                                        onSignedInSuccess()
                                    },
                                    onAuthError = { err ->
                                        googleAuthError = err
                                    },
                                    onAuthCancelled = {
                                        viewModel.showMessage("Sign-in cancelled. Select a Google account to continue.")
                                    }
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)
                                ) {
                                    HorizontalDivider(modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.outlineVariant)
                                    Text(
                                        text = "or",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    HorizontalDivider(modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.outlineVariant)
                                }

                                PetoraOutlinedButton(
                                    text = "Continue Offline as Guest",
                                    icon = Icons.Outlined.OfflineBolt,
                                    onClick = {
                                        googleAuthError = null
                                        if (!acceptedLegal) {
                                            legalError = true
                                            viewModel.showMessage("Please agree to Privacy & Terms first.")
                                            return@PetoraOutlinedButton
                                        }
                                        viewModel.continueOfflineAsGuest()
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("login_guest_button")
                                )
                            }

                            // Minimal footer with ONLY Privacy and Terms words
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .testTag("login_legal_card"),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TextButton(
                                    onClick = { subPage = LoginSubPage.PRIVACY_POLICY },
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("open_privacy_page_btn")
                                ) {
                                    Text("Privacy", style = MaterialTheme.typography.labelLarge)
                                }
                                Text(
                                    text = "•",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                TextButton(
                                    onClick = { subPage = LoginSubPage.TERMS },
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("open_terms_page_btn")
                                ) {
                                    Text("Terms", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                            Spacer(Modifier.height(PetoraSpacing.md))
                        }
                    }
                }

                LoginSubPage.PRIVACY_POLICY -> {
                    EmbeddedLegalSubPageView(
                        badgeText = "LEGAL POLICY",
                        headline = "Petora Privacy Policy",
                        introText = "Effective Date: December 2026 • Everything Your Pet Needs, In One Place.",
                        sections = PetoraLegalConfig.privacyPolicySections,
                        githubUrlLabel = "Privacy Policy GitHub URL",
                        githubUrl = prefs.privacyPolicyGithubUrl,
                        primaryActionLabel = "Accept Privacy Policy & Return to Login",
                        isDestructiveAction = false,
                        actionButtonTestTag = "accept_privacy_return_btn",
                        onPrimaryAction = {
                            acceptedLegal = true
                            legalError = false
                            subPage = LoginSubPage.LOGIN_FORM
                        },
                        onOpenGithubUrl = {
                            if (!PetoraLegalConfig.openExternalUrl(context, prefs.privacyPolicyGithubUrl)) {
                                viewModel.showMessage("Could not open Privacy Policy GitHub URL.")
                            }
                        },
                        onCopyGithubUrl = {
                            PetoraLegalConfig.copyToClipboard(context, "Privacy Policy GitHub URL", prefs.privacyPolicyGithubUrl)
                            viewModel.showMessage("Privacy Policy GitHub URL copied.")
                        },
                        onNavigateDeleteAccount = { subPage = LoginSubPage.DELETE_ACCOUNT },
                        onNavigateDeleteData = { subPage = LoginSubPage.DELETE_DATA }
                    )
                }

                LoginSubPage.TERMS -> {
                    EmbeddedLegalSubPageView(
                        badgeText = "TERMS OF USE",
                        headline = "Petora Terms & Conditions",
                        introText = "Please review these terms and our veterinary recordkeeping notice before using Petora.",
                        sections = PetoraLegalConfig.termsSections,
                        githubUrlLabel = "Terms & Conditions GitHub URL",
                        githubUrl = prefs.termsGithubUrl,
                        primaryActionLabel = "Accept Terms & Return to Login",
                        isDestructiveAction = false,
                        actionButtonTestTag = "accept_terms_return_btn",
                        onPrimaryAction = {
                            acceptedLegal = true
                            legalError = false
                            subPage = LoginSubPage.LOGIN_FORM
                        },
                        onOpenGithubUrl = {
                            if (!PetoraLegalConfig.openExternalUrl(context, prefs.termsGithubUrl)) {
                                viewModel.showMessage("Could not open Terms GitHub URL.")
                            }
                        },
                        onCopyGithubUrl = {
                            PetoraLegalConfig.copyToClipboard(context, "Terms GitHub URL", prefs.termsGithubUrl)
                            viewModel.showMessage("Terms GitHub URL copied.")
                        },
                        onNavigateDeleteAccount = { subPage = LoginSubPage.DELETE_ACCOUNT },
                        onNavigateDeleteData = { subPage = LoginSubPage.DELETE_DATA }
                    )
                }

                LoginSubPage.DELETE_ACCOUNT -> {
                    EmbeddedLegalSubPageView(
                        badgeText = "ACCOUNT DELETION",
                        headline = "Delete Petora Account",
                        introText = "You can permanently delete your Petora account and all stored records immediately on this device, or review our public deletion documentation on GitHub.",
                        sections = PetoraLegalConfig.deleteAccountSections,
                        githubUrlLabel = "Delete Account GitHub URL",
                        githubUrl = prefs.deleteAccountGithubUrl,
                        primaryActionLabel = "Delete Account & All Data Now",
                        isDestructiveAction = true,
                        actionButtonTestTag = "subpage_delete_account_btn",
                        onPrimaryAction = { showDeleteAccountConfirm = true },
                        onOpenGithubUrl = {
                            if (!PetoraLegalConfig.openExternalUrl(context, prefs.deleteAccountGithubUrl)) {
                                viewModel.showMessage("Could not open Delete Account GitHub URL.")
                            }
                        },
                        onCopyGithubUrl = {
                            PetoraLegalConfig.copyToClipboard(context, "Delete Account GitHub URL", prefs.deleteAccountGithubUrl)
                            viewModel.showMessage("Delete Account GitHub URL copied.")
                        }
                    )
                }

                LoginSubPage.DELETE_DATA -> {
                    EmbeddedLegalSubPageView(
                        badgeText = "DATA DELETION",
                        headline = "Delete Stored Pet Data",
                        introText = "Clear all pet profiles, health records, vaccines, medications, expenses, reminders, and local Vault documents stored in Petora.",
                        sections = PetoraLegalConfig.deleteDataSections,
                        githubUrlLabel = "Delete Data GitHub URL",
                        githubUrl = prefs.deleteDataGithubUrl,
                        primaryActionLabel = "Delete All Stored Pet Data Now",
                        isDestructiveAction = true,
                        actionButtonTestTag = "subpage_delete_data_btn",
                        onPrimaryAction = { showDeleteDataConfirm = true },
                        onOpenGithubUrl = {
                            if (!PetoraLegalConfig.openExternalUrl(context, prefs.deleteDataGithubUrl)) {
                                viewModel.showMessage("Could not open Delete Data GitHub URL.")
                            }
                        },
                        onCopyGithubUrl = {
                            PetoraLegalConfig.copyToClipboard(context, "Delete Data GitHub URL", prefs.deleteDataGithubUrl)
                            viewModel.showMessage("Delete Data GitHub URL copied.")
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun LoginHighlightRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun EmbeddedLegalSubPageView(
    badgeText: String,
    headline: String,
    introText: String,
    sections: List<Pair<String, String>>,
    githubUrlLabel: String,
    githubUrl: String,
    primaryActionLabel: String,
    isDestructiveAction: Boolean,
    actionButtonTestTag: String,
    onPrimaryAction: () -> Unit,
    onOpenGithubUrl: () -> Unit,
    onCopyGithubUrl: () -> Unit,
    onNavigateDeleteAccount: (() -> Unit)? = null,
    onNavigateDeleteData: (() -> Unit)? = null
) {
    val ext = LocalPetoraColors.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = PetoraSpacing.lg, vertical = PetoraSpacing.md),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp),
            verticalArrangement = Arrangement.spacedBy(PetoraSpacing.md)
        ) {
            StatusPill(
                text = badgeText,
                containerColor = if (isDestructiveAction) ext.dangerContainer else MaterialTheme.colorScheme.primaryContainer,
                contentColor = if (isDestructiveAction) ext.danger else MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(
                text = headline,
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                text = introText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            sections.forEach { (heading, body) ->
                PetoraCard(elevation = PetoraElevation.small) {
                    Text(
                        text = heading,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = body,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // GitHub URL Card
            val isPlaceholderUrl = PetoraLegalConfig.isPlaceholderGithubUrl(githubUrl)
            PetoraCard(
                containerColor = if (isPlaceholderUrl) {
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                } else {
                    MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                },
                elevation = PetoraElevation.small
            ) {
                Text(
                    text = githubUrlLabel,
                    style = MaterialTheme.typography.labelLarge
                )
                if (isPlaceholderUrl) {
                    Text(
                        text = "The complete policy above is always available offline in-app. Once this repository is published to GitHub, set your live GitHub repo URL in Profile & Settings > Customize GitHub Legal URLs.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Text(
                        text = githubUrl,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)
                    ) {
                        PetoraSecondaryButton(
                            text = "Open on GitHub",
                            icon = Icons.AutoMirrored.Outlined.OpenInNew,
                            onClick = onOpenGithubUrl,
                            modifier = Modifier.weight(1f)
                        )
                        PetoraOutlinedButton(
                            text = "Copy URL",
                            icon = Icons.Outlined.ContentCopy,
                            onClick = onCopyGithubUrl
                        )
                    }
                }
            }

            PetoraPrimaryButton(
                text = primaryActionLabel,
                onClick = onPrimaryAction,
                containerColor = if (isDestructiveAction) ext.danger else MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(actionButtonTestTag)
            )

            if (onNavigateDeleteAccount != null || onNavigateDeleteData != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)
                ) {
                    if (onNavigateDeleteAccount != null) {
                        PetoraOutlinedButton(
                            text = "Delete Account",
                            isDestructive = true,
                            onClick = onNavigateDeleteAccount,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("open_delete_account_page_btn")
                        )
                    }
                    if (onNavigateDeleteData != null) {
                        PetoraOutlinedButton(
                            text = "Delete Data",
                            isDestructive = true,
                            onClick = onNavigateDeleteData,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("open_delete_data_page_btn")
                        )
                    }
                }
            }
            Spacer(Modifier.height(PetoraSpacing.md))
        }
    }
}
