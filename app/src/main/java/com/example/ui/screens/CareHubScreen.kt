package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.DirectionsWalk
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.*
import com.example.ui.components.*
import com.example.ui.theme.LocalPetoraColors
import com.example.ui.theme.PetoraElevation
import com.example.ui.theme.PetoraSpacing
import com.example.util.PetoraFormatters
import com.example.viewmodel.ActiveDialog
import com.example.viewmodel.CareSubTab
import com.example.viewmodel.PetoraUiState
import com.example.viewmodel.PetoraViewModel

@Composable
fun CareHubScreen(
    uiState: PetoraUiState,
    viewModel: PetoraViewModel,
    modifier: Modifier = Modifier
) {
    val selectedPet = uiState.selectedPet

    Column(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = PetoraSpacing.md, vertical = PetoraSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)
        ) {
            PetSelectorRow(
                pets = uiState.activePets,
                selectedPet = selectedPet,
                onSelectPet = { viewModel.selectPet(it) },
                onAddPetClick = { viewModel.openDialog(ActiveDialog.AddOrEditPet(null)) }
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)
            ) {
                CareSubTab.entries.forEach { tab ->
                    val isSelected = uiState.currentCareTab == tab
                    FilterChip(
                        selected = isSelected,
                        onClick = { viewModel.navigateToCareSubTab(tab) },
                        shape = CircleShape,
                        label = {
                            Text(
                                text = tab.title,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        modifier = Modifier
                            .defaultMinSize(minHeight = 40.dp)
                            .testTag("care_subtab_${tab.name.lowercase()}")
                    )
                }
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 840.dp)
            ) {
                when (uiState.currentCareTab) {
                    CareSubTab.HEALTH -> HealthTimelineTab(uiState, viewModel)
                    CareSubTab.VACCINES -> VaccinationTrackerTab(uiState, viewModel)
                    CareSubTab.MEDS -> MedicationTrackerTab(uiState, viewModel)
                    CareSubTab.FEEDING -> FeedingPlannerTab(uiState, viewModel)
                    CareSubTab.GROOMING -> GroomingTrackerTab(uiState, viewModel)
                    CareSubTab.VET_VISITS -> VetAppointmentsTab(uiState, viewModel)
                    CareSubTab.ACTIVITIES -> ActivityTrackerTab(uiState, viewModel)
                    CareSubTab.TRAINING -> TrainingTrackerTab(uiState, viewModel)
                    CareSubTab.EXPENSES -> ExpenseManagerTab(uiState, viewModel)
                    CareSubTab.DOCUMENTS -> DocumentVaultTab(uiState, viewModel)
                    CareSubTab.SHOPPING -> ShoppingListTab(uiState, viewModel)
                    CareSubTab.GUIDES -> KnowledgeLibraryTab(uiState, viewModel)
                    CareSubTab.JOURNALS -> PetJournalsTab(uiState, viewModel)
                }
            }
        }
    }
}

@Composable
private fun HealthTimelineTab(uiState: PetoraUiState, viewModel: PetoraViewModel) {
    val ext = LocalPetoraColors.current
    val petId = uiState.selectedPet?.id
    var selectedTypeFilter by remember { mutableStateOf("All") }
    val filterTypes = listOf("All", "Vet Visit", "Medical", "Illness", "Injury", "Allergy", "Weight", "Temperature", "Prescription", "Note")

    val allPetHealth = uiState.healthRecords.filter { petId == null || it.petId == petId }
    val petRecords = allPetHealth.filter {
        selectedTypeFilter == "All" || it.recordType.equals(selectedTypeFilter, ignoreCase = true)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(PetoraSpacing.md),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            VeterinaryDisclaimerBanner()
        }

        if (uiState.selectedPet != null) {
            item {
                PetWeightTrendChart(
                    petName = uiState.selectedPet.name,
                    currentWeightKg = uiState.selectedPet.weightKg,
                    healthRecords = allPetHealth
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${uiState.selectedPet?.name ?: "All Pets"} Health Timeline",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "${petRecords.size} medical, weight, temperature & vet records",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                PetoraPrimaryButton(
                    text = "Add Record",
                    icon = Icons.Outlined.Add,
                    onClick = { viewModel.openDialog(ActiveDialog.AddHealthRecord(petId)) },
                    modifier = Modifier.testTag("add_health_record_btn")
                )
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)
            ) {
                filterTypes.forEach { t ->
                    FilterChip(
                        selected = selectedTypeFilter == t,
                        onClick = { selectedTypeFilter = t },
                        shape = CircleShape,
                        label = { Text(t) }
                    )
                }
            }
        }

        if (petRecords.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Outlined.MonitorHeart,
                    title = "No Health Records Yet",
                    message = "Record vet exams, illnesses, injuries, allergies, weights, temperatures, and prescriptions.",
                    actionText = "Add Health Record",
                    onActionClick = { viewModel.openDialog(ActiveDialog.AddHealthRecord(petId)) }
                )
            }
        } else {
            items(petRecords, key = { it.id }) { rec ->
                PetoraCard(elevation = PetoraElevation.small) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Outlined.MedicalInformation,
                                contentDescription = rec.recordType,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StatusPill(
                                    text = rec.recordType,
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = PetoraFormatters.formatDate(rec.dateMillis),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = rec.title,
                                style = MaterialTheme.typography.titleMedium
                            )
                            if (rec.description.isNotBlank()) {
                                Text(text = rec.description, style = MaterialTheme.typography.bodyMedium)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (rec.weightKg != null) {
                                    StatusPill(
                                        text = "Weight: ${rec.weightKg} kg",
                                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }
                                if (rec.temperatureCelsius != null) {
                                    StatusPill(
                                        text = "Temp: ${rec.temperatureCelsius} °C",
                                        containerColor = ext.infoContainer,
                                        contentColor = ext.info
                                    )
                                }
                                if (rec.cost > 0.0) {
                                    StatusPill(
                                        text = PetoraFormatters.formatCurrency(rec.cost, uiState.preferences.currencySymbol),
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            if (rec.clinicName.isNotBlank() || rec.veterinarianName.isNotBlank()) {
                                Text(
                                    text = "Clinic: ${rec.clinicName} ${if (rec.veterinarianName.isNotBlank()) "• ${rec.veterinarianName}" else ""}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            if (!rec.attachmentUri.isNullOrBlank()) {
                                Text(
                                    text = "Attached file: ${rec.attachmentUri.substringAfterLast("/")}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }

                        IconButton(
                            onClick = { viewModel.deleteHealthRecord(rec) },
                            modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        ) {
                            Icon(
                                Icons.Outlined.Delete,
                                contentDescription = "Delete health record",
                                tint = ext.danger
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VaccinationTrackerTab(uiState: PetoraUiState, viewModel: PetoraViewModel) {
    val ext = LocalPetoraColors.current
    val petId = uiState.selectedPet?.id
    val now = System.currentTimeMillis()
    val twoWeeksMs = 14L * 24L * 60L * 60L * 1000L
    val petVaccines = uiState.vaccinations.filter { petId == null || it.petId == petId }
    val overdue = petVaccines.filter { it.nextDueDateMillis != null && it.nextDueDateMillis < now }
    val upcoming = petVaccines.filter { it.nextDueDateMillis != null && it.nextDueDateMillis >= now }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(PetoraSpacing.md),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Vaccination Tracker", style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = "${overdue.size} overdue • ${upcoming.size} upcoming • Custom owner/vet schedules",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                PetoraPrimaryButton(
                    text = "Add Vaccine",
                    icon = Icons.Outlined.Add,
                    onClick = { viewModel.openDialog(ActiveDialog.AddVaccination(petId, null)) },
                    modifier = Modifier.testTag("add_vaccination_btn")
                )
            }
        }

        if (petVaccines.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Outlined.Vaccines,
                    title = "No Vaccinations Logged",
                    message = "Enter customizable vaccination records and next due dates provided by your veterinarian.",
                    actionText = "Add Vaccination",
                    onActionClick = { viewModel.openDialog(ActiveDialog.AddVaccination(petId, null)) }
                )
            }
        } else {
            items(petVaccines, key = { it.id }) { vax ->
                val due = vax.nextDueDateMillis
                val isOverdue = due != null && due < now
                val isDueSoon = due != null && !isOverdue && (due - now) <= twoWeeksMs
                PetoraCard(elevation = PetoraElevation.small) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPill(
                            text = when {
                                isOverdue -> "OVERDUE"
                                isDueSoon -> "DUE SOON"
                                due != null -> "UPCOMING BOOSTER"
                                else -> "COMPLETED"
                            },
                            containerColor = when {
                                isOverdue -> ext.dangerContainer
                                isDueSoon -> ext.warningContainer
                                else -> ext.successContainer
                            },
                            contentColor = when {
                                isOverdue -> ext.danger
                                isDueSoon -> ext.warning
                                else -> ext.success
                            }
                        )
                        Row {
                            IconButton(
                                onClick = { viewModel.openDialog(ActiveDialog.AddVaccination(vax.petId, vax)) },
                                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            ) {
                                Icon(Icons.Outlined.Edit, contentDescription = "Edit vaccine")
                            }
                            IconButton(
                                onClick = { viewModel.deleteVaccination(vax) },
                                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            ) {
                                Icon(Icons.Outlined.Delete, contentDescription = "Delete vaccine", tint = ext.danger)
                            }
                        }
                    }
                    Text(
                        text = vax.vaccineName,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Administered: ${PetoraFormatters.formatDate(vax.dateAdministeredMillis)} • Next Due: ${PetoraFormatters.formatDate(due)}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    if (vax.veterinarian.isNotBlank() || vax.clinic.isNotBlank()) {
                        Text(
                            text = "Vet: ${vax.veterinarian} (${vax.clinic}) ${if (vax.batchNumber.isNotBlank()) "• Batch #${vax.batchNumber}" else ""}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    if (vax.notes.isNotBlank()) {
                        Text(
                            text = vax.notes,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MedicationTrackerTab(uiState: PetoraUiState, viewModel: PetoraViewModel) {
    val ext = LocalPetoraColors.current
    val petId = uiState.selectedPet?.id
    val petMeds = uiState.medications.filter { petId == null || it.petId == petId }
    val petHistory = uiState.medicationHistory.filter { petId == null || it.petId == petId }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(PetoraSpacing.md),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Medication Tracker", style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = "Follow veterinary instructions strictly. Confirm doses manually.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                PetoraPrimaryButton(
                    text = "Add Med",
                    icon = Icons.Outlined.Add,
                    onClick = { viewModel.openDialog(ActiveDialog.AddMedication(petId, null)) },
                    modifier = Modifier.testTag("add_medication_btn")
                )
            }
        }

        if (petMeds.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Outlined.Medication,
                    title = "No Active Medications",
                    message = "Enter medications, prescribed dosages, frequencies, and reminder times from your veterinarian.",
                    actionText = "Add Medication",
                    onActionClick = { viewModel.openDialog(ActiveDialog.AddMedication(petId, null)) }
                )
            }
        } else {
            items(petMeds, key = { it.id }) { med ->
                PetoraCard(elevation = PetoraElevation.small) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPill(
                            text = if (med.isActive) "ACTIVE • ${med.frequency}" else "COMPLETED",
                            containerColor = if (med.isActive) MaterialTheme.colorScheme.primaryContainer else ext.successContainer,
                            contentColor = if (med.isActive) MaterialTheme.colorScheme.onPrimaryContainer else ext.success
                        )
                        Row {
                            IconButton(
                                onClick = { viewModel.openDialog(ActiveDialog.AddMedication(med.petId, med)) },
                                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            ) {
                                Icon(Icons.Outlined.Edit, contentDescription = "Edit medication")
                            }
                            IconButton(
                                onClick = { viewModel.deleteMedication(med) },
                                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            ) {
                                Icon(Icons.Outlined.Delete, contentDescription = "Delete medication", tint = ext.danger)
                            }
                        }
                    }
                    Text(
                        text = med.medicationName,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Prescribed Dosage: ${med.dosageAsPrescribed} • Reminder: ${PetoraFormatters.formatTime(med.reminderTimeHour, med.reminderTimeMinute)}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    if (med.administrationInstructions.isNotBlank()) {
                        Text(
                            text = "Instructions: ${med.administrationInstructions}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (med.prescribingVeterinarian.isNotBlank()) {
                        Text(
                            text = "Prescribed by: ${med.prescribingVeterinarian}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(PetoraSpacing.sm),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PetoraPrimaryButton(
                            text = "Given",
                            icon = Icons.Outlined.Check,
                            onClick = { viewModel.recordMedicationDoseStatus(med, "GIVEN") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("med_mark_given_btn_${med.id}")
                        )
                        PetoraOutlinedButton(
                            text = "Missed",
                            onClick = { viewModel.recordMedicationDoseStatus(med, "MISSED") },
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(
                            onClick = { viewModel.toggleMedicationActive(med) },
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                        ) {
                            Text(if (med.isActive) "Complete" else "Reactivate")
                        }
                    }
                }
            }
        }

        if (petHistory.isNotEmpty()) {
            item {
                SectionHeader(title = "Confirmed & Missed Dose History")
            }
            items(petHistory.take(10), key = { it.id }) { hist ->
                PetoraCard(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    elevation = 0.dp
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(hist.medicationNameSnapshot, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            Text(
                                PetoraFormatters.formatDateTime(hist.scheduledOrRecordedMillis),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        StatusPill(
                            text = hist.status,
                            containerColor = if (hist.status == "GIVEN") ext.successContainer else ext.dangerContainer,
                            contentColor = if (hist.status == "GIVEN") ext.success else ext.danger
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FeedingPlannerTab(uiState: PetoraUiState, viewModel: PetoraViewModel) {
    val ext = LocalPetoraColors.current
    val petId = uiState.selectedPet?.id
    val schedules = uiState.feedingSchedules.filter { petId == null || it.petId == petId }
    val history = uiState.feedingHistory.filter { petId == null || it.petId == petId }
    val todayWaterMl = history
        .filter { PetoraFormatters.isSameDay(it.timestampMillis, System.currentTimeMillis()) }
        .sumOf { it.waterIntakeMl }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(PetoraSpacing.md),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Daily Feeding & Hydration", style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = "Today's water intake: $todayWaterMl mL",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)) {
                    PetoraSecondaryButton(
                        text = "Water/Meal",
                        icon = Icons.Outlined.WaterDrop,
                        onClick = {
                            val targetPet = petId ?: uiState.activePets.firstOrNull()?.id
                            if (targetPet != null) {
                                viewModel.openDialog(ActiveDialog.LogWaterOrMeal(targetPet, null))
                            }
                        }
                    )
                    PetoraPrimaryButton(
                        text = "Schedule",
                        icon = Icons.Outlined.Add,
                        onClick = { viewModel.openDialog(ActiveDialog.AddFeedingSchedule(petId, null)) },
                        modifier = Modifier.testTag("add_feeding_schedule_btn")
                    )
                }
            }
        }

        if (schedules.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Outlined.Restaurant,
                    title = "No Feeding Schedules",
                    message = "Create Breakfast, Lunch, Dinner, Snack, or custom meal schedules with brand and portion amounts.",
                    actionText = "Add Feeding Schedule",
                    onActionClick = { viewModel.openDialog(ActiveDialog.AddFeedingSchedule(petId, null)) }
                )
            }
        } else {
            items(schedules, key = { it.id }) { sched ->
                PetoraCard(elevation = PetoraElevation.small) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)
                            ) {
                                StatusPill(
                                    text = "${sched.mealType} • ${PetoraFormatters.formatTime(sched.timeHour, sched.timeMinute)}",
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                StatusPill(
                                    text = sched.foodCategory,
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = sched.foodName,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Portion: ${sched.portionAmount} ${if (sched.foodBrand.isNotBlank()) "• Brand: ${sched.foodBrand}" else ""}",
                                style = MaterialTheme.typography.bodySmall
                            )
                            if (sched.notes.isNotBlank()) {
                                Text(
                                    text = sched.notes,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            PetoraSecondaryButton(
                                text = "Complete",
                                icon = Icons.Outlined.Check,
                                onClick = {
                                    viewModel.markMealOrWaterCompleted(
                                        petId = sched.petId,
                                        scheduleId = sched.id,
                                        mealType = sched.mealType,
                                        foodConsumed = sched.foodName,
                                        portionConsumed = sched.portionAmount,
                                        waterIntakeMl = 200
                                    )
                                }
                            )
                            Row {
                                IconButton(
                                    onClick = { viewModel.openDialog(ActiveDialog.AddFeedingSchedule(sched.petId, sched)) },
                                    modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                ) {
                                    Icon(Icons.Outlined.Edit, contentDescription = "Edit meal")
                                }
                                IconButton(
                                    onClick = { viewModel.deleteFeedingSchedule(sched) },
                                    modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                ) {
                                    Icon(Icons.Outlined.Delete, contentDescription = "Delete meal", tint = ext.danger)
                                }
                            }
                        }
                    }
                }
            }
        }

        if (history.isNotEmpty()) {
            item {
                SectionHeader(title = "Feeding & Water Intake History")
            }
            items(history.take(12), key = { it.id }) { item ->
                PetoraCard(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    elevation = 0.dp
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${item.mealType}: ${item.foodConsumed} (${item.portionConsumed})",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = PetoraFormatters.formatDateTime(item.timestampMillis),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (item.waterIntakeMl > 0) {
                            StatusPill(
                                text = "+${item.waterIntakeMl} mL water",
                                containerColor = ext.infoContainer,
                                contentColor = ext.info
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GroomingTrackerTab(uiState: PetoraUiState, viewModel: PetoraViewModel) {
    val ext = LocalPetoraColors.current
    val petId = uiState.selectedPet?.id
    val groomings = uiState.groomingRecords.filter { petId == null || it.petId == petId }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(PetoraSpacing.md),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Grooming & Hygiene Tracker", style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = "Bathing, brushing, nail trimming, dental care & coat maintenance",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                PetoraPrimaryButton(
                    text = "Add Grooming",
                    icon = Icons.Outlined.Add,
                    onClick = { viewModel.openDialog(ActiveDialog.AddGrooming(petId, null)) },
                    modifier = Modifier.testTag("add_grooming_btn")
                )
            }
        }

        if (groomings.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Outlined.ContentCut,
                    title = "No Grooming Routines Yet",
                    message = "Track bathing, brushing, nail trimming, ear cleaning, dental care, and salon expenses.",
                    actionText = "Add Grooming Activity",
                    onActionClick = { viewModel.openDialog(ActiveDialog.AddGrooming(petId, null)) }
                )
            }
        } else {
            items(groomings, key = { it.id }) { groom ->
                PetoraCard(elevation = PetoraElevation.small) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = groom.activityType,
                            style = MaterialTheme.typography.titleMedium
                        )
                        StatusPill(
                            text = "Every ${groom.frequencyDays} days",
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Text(
                        text = "Last: ${PetoraFormatters.formatDate(groom.lastGroomingDateMillis)} • Next Due: ${PetoraFormatters.formatDate(groom.nextGroomingDateMillis)}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    if (groom.groomerOrSalon.isNotBlank() || groom.cost > 0.0) {
                        Text(
                            text = "${groom.groomerOrSalon.ifBlank { "Grooming" }} • Cost: ${PetoraFormatters.formatCurrency(groom.cost, uiState.preferences.currencySymbol)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    if (groom.notes.isNotBlank()) {
                        Text(
                            text = groom.notes,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PetoraSecondaryButton(
                            text = "Done Today",
                            icon = Icons.Outlined.Check,
                            onClick = { viewModel.completeGroomingTodayAndRollNext(groom) }
                        )
                        Row {
                            IconButton(
                                onClick = { viewModel.openDialog(ActiveDialog.AddGrooming(groom.petId, groom)) },
                                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            ) {
                                Icon(Icons.Outlined.Edit, contentDescription = "Edit grooming")
                            }
                            IconButton(
                                onClick = { viewModel.deleteGroomingRecord(groom) },
                                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            ) {
                                Icon(Icons.Outlined.Delete, contentDescription = "Delete grooming", tint = ext.danger)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VetAppointmentsTab(uiState: PetoraUiState, viewModel: PetoraViewModel) {
    val ext = LocalPetoraColors.current
    val petId = uiState.selectedPet?.id
    val appointments = uiState.appointments.filter { petId == null || it.petId == petId }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(PetoraSpacing.md),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Veterinary Appointments", style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = "Schedule, reschedule, complete, or attach reports",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                PetoraPrimaryButton(
                    text = "Schedule",
                    icon = Icons.Outlined.Add,
                    onClick = { viewModel.openDialog(ActiveDialog.AddAppointment(petId, null)) },
                    modifier = Modifier.testTag("add_appointment_btn")
                )
            }
        }

        if (appointments.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Outlined.EventAvailable,
                    title = "No Vet Appointments",
                    message = "Schedule upcoming veterinary visits with clinic details, cost, and automatic Android reminders.",
                    actionText = "Schedule Appointment",
                    onActionClick = { viewModel.openDialog(ActiveDialog.AddAppointment(petId, null)) }
                )
            }
        } else {
            items(appointments, key = { it.id }) { appt ->
                PetoraCard(elevation = PetoraElevation.small) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPill(
                            text = appt.status,
                            containerColor = when (appt.status) {
                                "COMPLETED" -> ext.successContainer
                                "CANCELLED" -> ext.dangerContainer
                                else -> ext.infoContainer
                            },
                            contentColor = when (appt.status) {
                                "COMPLETED" -> ext.success
                                "CANCELLED" -> ext.danger
                                else -> ext.info
                            }
                        )
                        Text(
                            text = PetoraFormatters.formatDateTime(appt.dateTimeMillis),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Text(
                        text = appt.purpose,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "${appt.clinicName} ${if (appt.veterinarianName.isNotBlank()) "• ${appt.veterinarianName}" else ""}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    if (appt.cost > 0.0) {
                        Text(
                            text = "Estimated/Billed Cost: ${PetoraFormatters.formatCurrency(appt.cost, uiState.preferences.currencySymbol)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    if (appt.notes.isNotBlank()) {
                        Text(
                            text = appt.notes,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)) {
                            if (appt.status == "UPCOMING" || appt.status == "RESCHEDULED") {
                                PetoraSecondaryButton(
                                    text = "Complete",
                                    icon = Icons.Outlined.Check,
                                    onClick = { viewModel.updateAppointmentStatus(appt, "COMPLETED") }
                                )
                                PetoraOutlinedButton(
                                    text = "Cancel",
                                    isDestructive = true,
                                    onClick = { viewModel.updateAppointmentStatus(appt, "CANCELLED") }
                                )
                            }
                        }
                        Row {
                            IconButton(
                                onClick = { viewModel.openDialog(ActiveDialog.AddAppointment(appt.petId, appt)) },
                                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            ) {
                                Icon(Icons.Outlined.Edit, contentDescription = "Reschedule/Edit")
                            }
                            IconButton(
                                onClick = { viewModel.deleteAppointment(appt) },
                                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            ) {
                                Icon(Icons.Outlined.Delete, contentDescription = "Delete appointment", tint = ext.danger)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ActivityTrackerTab(uiState: PetoraUiState, viewModel: PetoraViewModel) {
    val ext = LocalPetoraColors.current
    val petId = uiState.selectedPet?.id
    var periodFilter by remember { mutableStateOf("Monthly") }
    val now = System.currentTimeMillis()
    val dayMs = 24L * 60 * 60 * 1000L

    val activities = uiState.activities.filter { act ->
        val matchesPet = petId == null || act.petId == petId
        val matchesRange = when (periodFilter) {
            "Daily" -> PetoraFormatters.isSameDay(act.dateMillis, now)
            "Weekly" -> (now - act.dateMillis) <= (7 * dayMs)
            else -> (now - act.dateMillis) <= (30 * dayMs)
        }
        matchesPet && matchesRange
    }

    val totalMinutes = activities.sumOf { it.durationMinutes }
    val totalDistance = activities.sumOf { it.distanceKm ?: 0.0 }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(PetoraSpacing.md),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Pet Activity Tracker", style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = "$periodFilter total: $totalMinutes mins • ${String.format("%.1f", totalDistance)} km (100% offline)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                PetoraPrimaryButton(
                    text = "Log Activity",
                    icon = Icons.Outlined.Add,
                    onClick = { viewModel.openDialog(ActiveDialog.AddActivity(petId)) },
                    modifier = Modifier.testTag("add_activity_btn")
                )
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)) {
                listOf("Daily", "Weekly", "Monthly").forEach { period ->
                    FilterChip(
                        selected = periodFilter == period,
                        onClick = { periodFilter = period },
                        shape = CircleShape,
                        label = { Text(period) }
                    )
                }
            }
        }

        if (activities.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.AutoMirrored.Outlined.DirectionsWalk,
                    title = "No Activities in $periodFilter View",
                    message = "Log walks, playtime, training, indoor exercise, or species-specific activities without needing GPS or internet.",
                    actionText = "Log Activity",
                    onActionClick = { viewModel.openDialog(ActiveDialog.AddActivity(petId)) }
                )
            }
        } else {
            items(activities, key = { it.id }) { act ->
                PetoraCard(elevation = PetoraElevation.small) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)) {
                                StatusPill(
                                    text = "${act.activityType} • ${act.durationMinutes} min",
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                if (act.distanceKm != null) {
                                    StatusPill(
                                        text = "${act.distanceKm} km",
                                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                            Text(
                                text = "${PetoraFormatters.formatDate(act.dateMillis)} at ${act.startTimeFormatted}",
                                style = MaterialTheme.typography.labelMedium
                            )
                            if (act.notes.isNotBlank()) {
                                Text(
                                    text = act.notes,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        IconButton(
                            onClick = { viewModel.deleteActivityRecord(act) },
                            modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        ) {
                            Icon(Icons.Outlined.Delete, contentDescription = "Delete activity", tint = ext.danger)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TrainingTrackerTab(uiState: PetoraUiState, viewModel: PetoraViewModel) {
    val ext = LocalPetoraColors.current
    val petId = uiState.selectedPet?.id
    val goals = uiState.trainingGoals.filter { petId == null || it.petId == petId }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(PetoraSpacing.md),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Training & Behavior Tracker", style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = "Commands, sessions, positive rewards & milestones",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                PetoraPrimaryButton(
                    text = "New Goal",
                    icon = Icons.Outlined.Add,
                    onClick = { viewModel.openDialog(ActiveDialog.AddTrainingGoal(petId, null)) },
                    modifier = Modifier.testTag("add_training_goal_btn")
                )
            }
        }

        if (goals.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Outlined.EmojiEvents,
                    title = "No Training Goals Yet",
                    message = "Track Sit, Stay, Come, Down, Leave It, Recall, or custom enrichment goals for any pet species.",
                    actionText = "Create Training Goal",
                    onActionClick = { viewModel.openDialog(ActiveDialog.AddTrainingGoal(petId, null)) }
                )
            }
        } else {
            items(goals, key = { it.id }) { goal ->
                PetoraCard(elevation = PetoraElevation.small) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)
                        ) {
                            Text(
                                text = goal.commandOrSkill,
                                style = MaterialTheme.typography.titleMedium
                            )
                            StatusPill(
                                text = if (goal.isMastered) "MASTERED" else "${goal.masteryPercent}%",
                                containerColor = if (goal.isMastered) ext.successContainer else MaterialTheme.colorScheme.primaryContainer,
                                contentColor = if (goal.isMastered) ext.success else MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        IconButton(
                            onClick = { viewModel.deleteTrainingGoal(goal) },
                            modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        ) {
                            Icon(Icons.Outlined.Delete, contentDescription = "Delete goal", tint = ext.danger)
                        }
                    }

                    LinearProgressIndicator(
                        progress = { (goal.masteryPercent / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape)
                    )

                    Text(
                        text = "Sessions: ${goal.completedSessions}/${goal.targetSessions} • Schedule: ${goal.scheduleText} • Reward: ${goal.preferredReward.ifBlank { "Treats" }}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    if (goal.behaviorNotes.isNotBlank()) {
                        Text(
                            text = "Behavior Notes: ${goal.behaviorNotes}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    PetoraSecondaryButton(
                        text = "Log Practice Session",
                        icon = Icons.Outlined.AddTask,
                        onClick = { viewModel.openDialog(ActiveDialog.LogTrainingSession(goal)) },
                        modifier = Modifier.testTag("log_training_session_btn_${goal.id}")
                    )
                }
            }
        }
    }
}
