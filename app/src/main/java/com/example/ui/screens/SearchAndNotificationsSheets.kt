package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.CareGuideCatalog
import com.example.ui.components.*
import com.example.ui.theme.LocalPetoraColors
import com.example.ui.theme.PetoraCorners
import com.example.ui.theme.PetoraElevation
import com.example.ui.theme.PetoraSpacing
import com.example.util.PetoraFormatters
import com.example.viewmodel.ActiveDialog
import com.example.viewmodel.CareSubTab
import com.example.viewmodel.MainNavSection
import com.example.viewmodel.PetoraUiState
import com.example.viewmodel.PetoraViewModel

private data class GlobalSearchResult(
    val id: String,
    val category: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val onOpen: () -> Unit
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlobalSearchBottomSheet(
    uiState: PetoraUiState,
    viewModel: PetoraViewModel,
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("All") }
    val filters = listOf("All", "Pets", "Health", "Vaccines", "Meds", "Reminders", "Vault", "Guides")

    val allResults = remember(query, selectedFilter, uiState) {
        val q = query.trim()
        if (q.isBlank() && selectedFilter == "All") emptyList()
        else buildList {
            if (selectedFilter == "All" || selectedFilter == "Pets") {
                uiState.allPetsIncludingArchived
                    .filter { q.isBlank() || it.name.contains(q, true) || it.breed.contains(q, true) || it.type.contains(q, true) }
                    .forEach { pet ->
                        add(GlobalSearchResult("pet_${pet.id}", "Pets", pet.name, "${pet.type} • ${pet.breed.ifBlank { "Companion Pet" }}", Icons.Outlined.Pets) {
                            viewModel.selectPet(pet.id)
                            viewModel.navigateToSection(MainNavSection.MY_PETS)
                            onDismiss()
                        })
                    }
            }
            if (selectedFilter == "All" || selectedFilter == "Health") {
                uiState.healthRecords
                    .filter { q.isBlank() || it.title.contains(q, true) || it.description.contains(q, true) || it.clinicName.contains(q, true) }
                    .forEach { hr ->
                        add(GlobalSearchResult("hr_${hr.id}", "Health", hr.title, "${hr.recordType} • ${PetoraFormatters.formatDate(hr.dateMillis)}", Icons.Outlined.MonitorHeart) {
                            viewModel.selectPet(hr.petId)
                            viewModel.navigateToCareSubTab(CareSubTab.HEALTH)
                            onDismiss()
                        })
                    }
            }
            if (selectedFilter == "All" || selectedFilter == "Vaccines") {
                uiState.vaccinations
                    .filter { q.isBlank() || it.vaccineName.contains(q, true) || it.clinic.contains(q, true) }
                    .forEach { vax ->
                        add(GlobalSearchResult("vax_${vax.id}", "Vaccines", vax.vaccineName, "Due: ${PetoraFormatters.formatDate(vax.nextDueDateMillis)}", Icons.Outlined.Vaccines) {
                            viewModel.selectPet(vax.petId)
                            viewModel.navigateToCareSubTab(CareSubTab.VACCINES)
                            onDismiss()
                        })
                    }
            }
            if (selectedFilter == "All" || selectedFilter == "Meds") {
                uiState.medications
                    .filter { q.isBlank() || it.medicationName.contains(q, true) || it.dosageAsPrescribed.contains(q, true) }
                    .forEach { med ->
                        add(GlobalSearchResult("med_${med.id}", "Meds", med.medicationName, "${med.dosageAsPrescribed} • ${med.frequency}", Icons.Outlined.Medication) {
                            viewModel.selectPet(med.petId)
                            viewModel.navigateToCareSubTab(CareSubTab.MEDS)
                            onDismiss()
                        })
                    }
            }
            if (selectedFilter == "All" || selectedFilter == "Reminders") {
                uiState.reminders
                    .filter { q.isBlank() || it.title.contains(q, true) || it.category.contains(q, true) }
                    .forEach { rem ->
                        add(GlobalSearchResult("rem_${rem.id}", "Reminders", rem.title, "${rem.category} • ${PetoraFormatters.formatDateTime(rem.scheduledDateTimeMillis)}", Icons.Outlined.NotificationsActive) {
                            viewModel.navigateToSection(MainNavSection.CALENDAR)
                            onDismiss()
                        })
                    }
            }
            if (selectedFilter == "All" || selectedFilter == "Vault") {
                uiState.documents
                    .filter { q.isBlank() || it.title.contains(q, true) || it.category.contains(q, true) }
                    .forEach { doc ->
                        add(GlobalSearchResult("doc_${doc.id}", "Vault", doc.title, "${doc.category} • ${PetoraFormatters.formatDate(doc.addedDateMillis)}", Icons.Outlined.FolderSpecial) {
                            viewModel.navigateToCareSubTab(CareSubTab.DOCUMENTS)
                            onDismiss()
                        })
                    }
            }
            if (selectedFilter == "All" || selectedFilter == "Guides") {
                CareGuideCatalog.articles
                    .filter { q.isBlank() || it.title.contains(q, true) || it.summary.contains(q, true) || it.category.contains(q, true) }
                    .forEach { guide ->
                        add(GlobalSearchResult("guide_${guide.id}", "Guides", guide.title, "${guide.category} • ${guide.readTimeMinutes} min read", Icons.AutoMirrored.Outlined.MenuBook) {
                            onDismiss()
                            viewModel.markGuideRead(guide)
                        })
                    }
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(topStart = PetoraCorners.sheet, topEnd = PetoraCorners.sheet),
        modifier = Modifier.testTag("global_search_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 420.dp, max = 680.dp)
                .padding(horizontal = PetoraSpacing.md),
            verticalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Search Petora", style = MaterialTheme.typography.headlineSmall)
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Outlined.Close, contentDescription = "Close Search")
                }
            }

            PetoraSearchBar(
                query = query,
                onQueryChange = { query = it },
                placeholder = "Search pets, vaccines, meds, docs, guides...",
                inputTestTag = "global_search_input"
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)
            ) {
                filters.forEach { filter ->
                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = { selectedFilter = filter },
                        shape = CircleShape,
                        label = { Text(filter) }
                    )
                }
            }

            if (query.isBlank() && selectedFilter == "All") {
                PetoraStateBannerCard(
                    icon = Icons.Outlined.Search,
                    title = "Instant Offline Search",
                    message = "Type any pet name, vaccine, medication, reminder, Vault file, or care guide topic—or pick a filter chip above."
                )
            } else if (allResults.isEmpty()) {
                PetoraStateBannerCard(
                    icon = Icons.Outlined.SearchOff,
                    title = "No Matches Found",
                    message = "No records matched \"$query\" in $selectedFilter."
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(PetoraSpacing.sm),
                    contentPadding = PaddingValues(bottom = PetoraSpacing.lg)
                ) {
                    items(allResults, key = { it.id }) { res ->
                        PetoraCard(
                            elevation = PetoraElevation.small,
                            onClick = res.onOpen
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(res.icon, contentDescription = res.category, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(res.title, style = MaterialTheme.typography.titleSmall)
                                    Text(res.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                StatusPill(
                                    text = res.category,
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class NotificationAlertItem(
    val id: String,
    val badge: String,
    val title: String,
    val subtitle: String,
    val tint: Color,
    val container: Color,
    val icon: ImageVector,
    val actionText: String? = null,
    val onAction: (() -> Unit)? = null,
    val onOpen: () -> Unit
)

fun countPendingNotifications(uiState: PetoraUiState): Int {
    val now = System.currentTimeMillis()
    val twoWeeksMs = 14L * 24L * 60L * 60L * 1000L
    val vaxAlerts = uiState.vaccinations.count { v ->
        val due = v.nextDueDateMillis
        due != null && due <= now + twoWeeksMs
    }
    val apptAlerts = uiState.appointments.count { a ->
        a.status == "UPCOMING" && a.dateTimeMillis <= now + twoWeeksMs
    }
    val remAlerts = uiState.reminders.count { r -> !r.isCompleted }
    return vaxAlerts + apptAlerts + remAlerts
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsCenterBottomSheet(
    uiState: PetoraUiState,
    viewModel: PetoraViewModel,
    onDismiss: () -> Unit
) {
    val ext = LocalPetoraColors.current
    val now = System.currentTimeMillis()
    val twoWeeksMs = 14L * 24L * 60L * 60L * 1000L

    val alerts = buildList {
        uiState.vaccinations.forEach { vax ->
            val due = vax.nextDueDateMillis ?: return@forEach
            if (due < now) {
                add(
                    NotificationAlertItem(
                        id = "vax_over_${vax.id}",
                        badge = "OVERDUE VACCINE",
                        title = vax.vaccineName,
                        subtitle = "Was due ${PetoraFormatters.formatDate(due)}",
                        tint = ext.danger,
                        container = ext.dangerContainer,
                        icon = Icons.Outlined.Vaccines,
                        actionText = "View",
                        onOpen = {
                            viewModel.selectPet(vax.petId)
                            viewModel.navigateToCareSubTab(CareSubTab.VACCINES)
                            onDismiss()
                        }
                    )
                )
            } else if (due <= now + twoWeeksMs) {
                add(
                    NotificationAlertItem(
                        id = "vax_soon_${vax.id}",
                        badge = "DUE SOON",
                        title = vax.vaccineName,
                        subtitle = "Due ${PetoraFormatters.formatDate(due)}",
                        tint = ext.warning,
                        container = ext.warningContainer,
                        icon = Icons.Outlined.Vaccines,
                        actionText = "View",
                        onOpen = {
                            viewModel.selectPet(vax.petId)
                            viewModel.navigateToCareSubTab(CareSubTab.VACCINES)
                            onDismiss()
                        }
                    )
                )
            }
        }

        uiState.appointments
            .filter { it.status == "UPCOMING" && it.dateTimeMillis <= now + twoWeeksMs }
            .sortedBy { it.dateTimeMillis }
            .forEach { appt ->
                add(
                    NotificationAlertItem(
                        id = "appt_${appt.id}",
                        badge = "VET VISIT",
                        title = appt.purpose,
                        subtitle = "${appt.clinicName} • ${PetoraFormatters.formatDateTime(appt.dateTimeMillis)}",
                        tint = ext.info,
                        container = ext.infoContainer,
                        icon = Icons.Outlined.LocalHospital,
                        actionText = "Open",
                        onOpen = {
                            viewModel.selectPet(appt.petId)
                            viewModel.navigateToCareSubTab(CareSubTab.VET_VISITS)
                            onDismiss()
                        }
                    )
                )
            }

        uiState.reminders
            .filter { !it.isCompleted }
            .sortedBy { it.scheduledDateTimeMillis }
            .forEach { rem ->
                val overdue = rem.scheduledDateTimeMillis < now
                add(
                    NotificationAlertItem(
                        id = "rem_${rem.id}",
                        badge = if (overdue) "REMINDER OVERDUE" else "REMINDER",
                        title = rem.title,
                        subtitle = "${rem.category} • ${PetoraFormatters.formatDateTime(rem.scheduledDateTimeMillis)}",
                        tint = if (overdue) ext.danger else ext.success,
                        container = if (overdue) ext.dangerContainer else ext.successContainer,
                        icon = Icons.Outlined.NotificationsActive,
                        actionText = "Done",
                        onAction = { viewModel.toggleReminderCompleted(rem) },
                        onOpen = {
                            viewModel.navigateToSection(MainNavSection.CALENDAR)
                            onDismiss()
                        }
                    )
                )
            }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(topStart = PetoraCorners.sheet, topEnd = PetoraCorners.sheet),
        modifier = Modifier.testTag("notifications_center_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 340.dp, max = 640.dp)
                .padding(horizontal = PetoraSpacing.md),
            verticalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Care Alerts & Reminders", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "${alerts.size} upcoming or pending care items",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row {
                    TextButton(onClick = {
                        onDismiss()
                        viewModel.openDialog(ActiveDialog.AddReminder(uiState.selectedPet?.id))
                    }) {
                        Text("+ Reminder")
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Outlined.Close, contentDescription = "Close Notifications")
                    }
                }
            }

            if (alerts.isEmpty()) {
                PetoraStateBannerCard(
                    icon = Icons.Outlined.NotificationsNone,
                    title = "All Caught Up!",
                    message = "No overdue vaccines, upcoming appointments, or pending care reminders right now."
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(PetoraSpacing.sm),
                    contentPadding = PaddingValues(bottom = PetoraSpacing.lg)
                ) {
                    items(alerts, key = { it.id }) { alert ->
                        PetoraCard(
                            elevation = PetoraElevation.small,
                            onClick = alert.onOpen
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .background(alert.container),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(alert.icon, contentDescription = alert.badge, tint = alert.tint, modifier = Modifier.size(20.dp))
                                }
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    StatusPill(alert.badge, alert.container, alert.tint)
                                    Text(alert.title, style = MaterialTheme.typography.titleSmall)
                                    Text(alert.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                if (alert.onAction != null && alert.actionText != null) {
                                    PetoraSecondaryButton(
                                        text = alert.actionText,
                                        onClick = alert.onAction
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
