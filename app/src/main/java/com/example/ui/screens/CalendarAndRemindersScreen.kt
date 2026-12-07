package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.components.*
import com.example.ui.theme.LocalPetoraColors
import com.example.ui.theme.PetoraCorners
import com.example.ui.theme.PetoraElevation
import com.example.ui.theme.PetoraSpacing
import com.example.util.PetoraFormatters
import com.example.viewmodel.ActiveDialog
import com.example.viewmodel.PetoraUiState
import com.example.viewmodel.PetoraViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarAndRemindersScreen(
    uiState: PetoraUiState,
    viewModel: PetoraViewModel,
    modifier: Modifier = Modifier
) {
    val ext = LocalPetoraColors.current
    val snackbarHost = LocalSnackbarHostState.current
    val scope = rememberCoroutineScope()

    var calendarMode by remember { mutableStateOf("Monthly") }
    var selectedCategory by remember { mutableStateOf("All") }
    var selectedDayMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var isRefreshing by remember { mutableStateOf(false) }

    val categories = listOf(
        "All", "Feeding", "Medication", "Vaccination", "Grooming",
        "Vet appointments", "Walking", "Training", "Custom"
    )

    val petId = uiState.selectedPet?.id
    val dayMs = 24L * 60 * 60 * 1000L

    val filteredReminders = uiState.reminders.filter { rem ->
        val matchesPet = petId == null || rem.petId == null || rem.petId == petId
        val matchesCategory = selectedCategory == "All" || rem.category.equals(selectedCategory, ignoreCase = true)
        val matchesView = when (calendarMode) {
            "Daily" -> PetoraFormatters.isSameDay(rem.scheduledDateTimeMillis, selectedDayMillis)
            "Weekly" -> kotlin.math.abs(rem.scheduledDateTimeMillis - selectedDayMillis) <= (7 * dayMs)
            else -> true
        }
        matchesPet && matchesCategory && matchesView
    }

    val matchingAppointments = uiState.appointments.filter { appt ->
        val matchesPet = petId == null || appt.petId == petId
        val matchesCategory = selectedCategory == "All" || selectedCategory == "Vet appointments"
        val matchesView = when (calendarMode) {
            "Daily" -> PetoraFormatters.isSameDay(appt.dateTimeMillis, selectedDayMillis)
            "Weekly" -> kotlin.math.abs(appt.dateTimeMillis - selectedDayMillis) <= (7 * dayMs)
            else -> true
        }
        matchesPet && matchesCategory && matchesView
    }

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = {
            scope.launch {
                isRefreshing = true
                delay(400)
                isRefreshing = false
            }
        },
        modifier = modifier.fillMaxSize()
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 840.dp)
                    .testTag("calendar_screen_list"),
                contentPadding = PaddingValues(PetoraSpacing.md),
                verticalArrangement = Arrangement.spacedBy(PetoraSpacing.md)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Care Calendar & Reminders",
                                style = MaterialTheme.typography.headlineSmall
                            )
                            Text(
                                text = SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(Date(selectedDayMillis)),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        PetoraPrimaryButton(
                            text = "Add Reminder",
                            icon = Icons.Outlined.AddAlert,
                            onClick = { viewModel.openDialog(ActiveDialog.AddReminder(petId, null)) },
                            modifier = Modifier.testTag("calendar_add_reminder_btn")
                        )
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)
                    ) {
                        listOf("Daily", "Weekly", "Monthly").forEach { mode ->
                            FilterChip(
                                selected = calendarMode == mode,
                                onClick = { calendarMode = mode },
                                shape = CircleShape,
                                label = { Text("$mode View") },
                                modifier = Modifier.testTag("calendar_mode_${mode.lowercase()}")
                            )
                        }
                    }
                }

                item {
                    PetoraCard(elevation = PetoraElevation.small) {
                        val cal = Calendar.getInstance().apply { timeInMillis = selectedDayMillis }
                        val currentDayOfMonth = cal.get(Calendar.DAY_OF_MONTH)
                        val maxDaysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)

                        val daysToRender = when (calendarMode) {
                            "Daily" -> listOf(currentDayOfMonth)
                            "Weekly" -> {
                                val start = (currentDayOfMonth - 3).coerceAtLeast(1)
                                val end = (start + 6).coerceAtMost(maxDaysInMonth)
                                (start..end).toList()
                            }
                            else -> (1..maxDaysInMonth).toList()
                        }

                        daysToRender.chunked(7).forEach { weekRow ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                weekRow.forEach { dayNum ->
                                    val dayCal = Calendar.getInstance().apply {
                                        timeInMillis = selectedDayMillis
                                        set(Calendar.DAY_OF_MONTH, dayNum)
                                    }
                                    val dayMillis = dayCal.timeInMillis
                                    val isSelectedDay = dayNum == currentDayOfMonth
                                    val hasEventOnDay = uiState.reminders.any {
                                        PetoraFormatters.isSameDay(it.scheduledDateTimeMillis, dayMillis)
                                    } || uiState.appointments.any {
                                        PetoraFormatters.isSameDay(it.dateTimeMillis, dayMillis)
                                    }

                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (isSelectedDay) MaterialTheme.colorScheme.primary
                                                else if (hasEventOnDay) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                                else MaterialTheme.colorScheme.surface
                                            )
                                            .clickable { selectedDayMillis = dayMillis },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = dayNum.toString(),
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = if (isSelectedDay || hasEventOnDay) FontWeight.Bold else FontWeight.Normal,
                                                color = if (isSelectedDay) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                                textAlign = TextAlign.Center
                                            )
                                            if (hasEventOnDay) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(5.dp)
                                                        .clip(CircleShape)
                                                        .background(
                                                            if (isSelectedDay) MaterialTheme.colorScheme.onPrimary
                                                            else MaterialTheme.colorScheme.primary
                                                        )
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)
                    ) {
                        categories.forEach { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat },
                                shape = CircleShape,
                                label = { Text(cat) }
                            )
                        }
                    }
                }

                if (matchingAppointments.isNotEmpty()) {
                    item {
                        SectionHeader(title = "Veterinary Appointments (${matchingAppointments.size})")
                    }
                    items(matchingAppointments, key = { "appt_${it.id}" }) { appt ->
                        PetoraCard(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                            elevation = PetoraElevation.small
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(Icons.Outlined.LocalHospital, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(appt.purpose, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "${appt.clinicName} • ${PetoraFormatters.formatDateTime(appt.dateTimeMillis)}",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                                StatusPill(
                                    text = appt.status,
                                    containerColor = MaterialTheme.colorScheme.secondary,
                                    contentColor = MaterialTheme.colorScheme.onSecondary
                                )
                            }
                        }
                    }
                }

                item {
                    SectionHeader(
                        title = "Reminders & Recurring Tasks (${filteredReminders.size})",
                        subtitle = "Swipe left on a reminder to delete with Undo"
                    )
                }

                if (filteredReminders.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Outlined.EventNote,
                            title = "No Reminders in $calendarMode View",
                            message = "Create one-time or recurring reminders for Feeding, Medication, Vaccination, Grooming, Walking, or Training.",
                            actionText = "Schedule Reminder",
                            onActionClick = { viewModel.openDialog(ActiveDialog.AddReminder(petId, null)) }
                        )
                    }
                } else {
                    items(filteredReminders, key = { it.id }) { rem ->
                        val dismissState = rememberSwipeToDismissBoxState(
                            confirmValueChange = { value ->
                                if (value == SwipeToDismissBoxValue.EndToStart) {
                                    viewModel.deleteReminder(rem)
                                    scope.launch {
                                        val res = snackbarHost?.showSnackbar(
                                            message = "Reminder '${rem.title}' deleted",
                                            actionLabel = "Undo",
                                            duration = SnackbarDuration.Short
                                        )
                                        if (res == SnackbarResult.ActionPerformed) {
                                            viewModel.saveReminder(rem.copy(id = 0))
                                        }
                                    }
                                    true
                                } else false
                            }
                        )

                        SwipeToDismissBox(
                            state = dismissState,
                            enableDismissFromStartToEnd = false,
                            backgroundContent = {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(PetoraCorners.card))
                                        .background(ext.dangerContainer)
                                        .padding(horizontal = PetoraSpacing.lg),
                                    contentAlignment = Alignment.CenterEnd
                                ) {
                                    Icon(
                                        Icons.Outlined.Delete,
                                        contentDescription = "Delete reminder",
                                        tint = ext.danger
                                    )
                                }
                            }
                        ) {
                            PetoraCard(elevation = PetoraElevation.small) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Checkbox(
                                            checked = rem.isCompleted,
                                            onCheckedChange = { viewModel.toggleReminderCompleted(rem) },
                                            modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                        )
                                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                StatusPill(
                                                    text = rem.category,
                                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                                )
                                                if (rem.recurrence != "NONE") {
                                                    StatusPill(
                                                        text = "Repeats ${rem.recurrence}",
                                                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                                    )
                                                }
                                                if (rem.isCompleted) {
                                                    StatusPill(
                                                        text = "DONE",
                                                        containerColor = ext.successContainer,
                                                        contentColor = ext.success
                                                    )
                                                }
                                            }
                                            Text(
                                                text = rem.title,
                                                style = MaterialTheme.typography.titleMedium
                                            )
                                            Text(
                                                text = "${PetoraFormatters.formatDateTime(rem.scheduledDateTimeMillis)} ${if (rem.notes.isNotBlank()) "• ${rem.notes}" else ""}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Row {
                                        IconButton(
                                            onClick = { viewModel.openDialog(ActiveDialog.AddReminder(rem.petId, rem)) },
                                            modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                        ) {
                                            Icon(Icons.Outlined.Edit, contentDescription = "Edit reminder")
                                        }
                                        IconButton(
                                            onClick = { viewModel.deleteReminder(rem) },
                                            modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                        ) {
                                            Icon(Icons.Outlined.Delete, contentDescription = "Delete reminder", tint = ext.danger)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
