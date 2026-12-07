package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.DirectionsWalk
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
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
import coil.compose.AsyncImage
import com.example.data.Pet
import com.example.ui.components.*
import com.example.ui.theme.LocalPetoraColors
import com.example.ui.theme.PetoraCorners
import com.example.ui.theme.PetoraElevation
import com.example.ui.theme.PetoraSpacing
import com.example.util.PetoraFormatters
import com.example.viewmodel.ActiveDialog
import com.example.viewmodel.CareSubTab
import com.example.viewmodel.PetoraUiState
import com.example.viewmodel.PetoraViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyPetsScreen(
    uiState: PetoraUiState,
    viewModel: PetoraViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showArchived by remember { mutableStateOf(false) }
    var petPendingDelete by remember { mutableStateOf<Pet?>(null) }
    var inspectedPet by remember { mutableStateOf<Pet?>(null) }
    var isRefreshing by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val displayedPets = if (showArchived) {
        uiState.allPetsIncludingArchived
    } else {
        uiState.activePets
    }

    if (inspectedPet != null) {
        val freshPet = uiState.allPetsIncludingArchived.firstOrNull { it.id == inspectedPet?.id } ?: inspectedPet!!
        BackHandler { inspectedPet = null }
        PetProfileDetailModal(
            pet = freshPet,
            uiState = uiState,
            viewModel = viewModel,
            onDismiss = { inspectedPet = null }
        )
    }

    if (petPendingDelete != null) {
        val pet = petPendingDelete!!
        ConfirmDestructiveDialog(
            title = "Delete ${pet.name}'s Profile?",
            message = "This will permanently delete ${pet.name}'s profile and all associated health records, vaccinations, medications, feeding schedules, and memories.",
            confirmButtonText = "Delete Pet",
            onConfirm = { viewModel.deletePetProfile(pet.id, pet.name) },
            onDismiss = { petPendingDelete = null }
        )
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
                    .testTag("my_pets_list"),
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
                                text = "My Pets (${uiState.activePets.size})",
                                style = MaterialTheme.typography.headlineMedium
                            )
                            Text(
                                text = if (uiState.preferences.isProSubscriber) {
                                    "Petora Pro • Unlimited Pet Profiles Active"
                                } else {
                                    "Free Plan • ${uiState.activePets.size}/2 Active Pet Profiles"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(PetoraSpacing.sm), verticalAlignment = Alignment.CenterVertically) {
                            FilterChip(
                                selected = showArchived,
                                onClick = { showArchived = !showArchived },
                                label = { Text("Archived") },
                                shape = CircleShape,
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                            )
                            PetoraPrimaryButton(
                                text = "Add Pet",
                                icon = Icons.Outlined.Add,
                                onClick = { viewModel.openDialog(ActiveDialog.AddOrEditPet(null)) },
                                modifier = Modifier.testTag("my_pets_add_pet_btn")
                            )
                        }
                    }
                }

                if (displayedPets.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Outlined.Pets,
                            title = "No Pet Profiles Found",
                            message = "Add dogs, cats, birds, rabbits, hamsters, guinea pigs, fish, turtles, reptiles, horses, or other domestic pets.",
                            actionText = "Create Pet Profile",
                            onActionClick = { viewModel.openDialog(ActiveDialog.AddOrEditPet(null)) }
                        )
                    }
                } else {
                    items(displayedPets, key = { it.id }) { pet ->
                        val isSelected = uiState.selectedPet?.id == pet.id
                        PetDetailProfileCard(
                            pet = pet,
                            isSelected = isSelected,
                            onOpenDetails = { inspectedPet = pet },
                            onSelectAsActive = { viewModel.selectPet(pet.id) },
                            onEdit = { viewModel.openDialog(ActiveDialog.AddOrEditPet(pet)) },
                            onShareCard = { viewModel.openDialog(ActiveDialog.ShareablePetCard(pet)) },
                            onExportReport = { viewModel.exportPetComprehensiveReport(context, pet) },
                            onToggleArchive = { viewModel.toggleArchivePet(pet) },
                            onDelete = { petPendingDelete = pet }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PetDetailProfileCard(
    pet: Pet,
    isSelected: Boolean,
    onOpenDetails: () -> Unit,
    onSelectAsActive: () -> Unit,
    onEdit: () -> Unit,
    onShareCard: () -> Unit,
    onExportReport: () -> Unit,
    onToggleArchive: () -> Unit,
    onDelete: () -> Unit
) {
    val ext = LocalPetoraColors.current
    Card(
        shape = RoundedCornerShape(PetoraCorners.card),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.24f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) PetoraElevation.medium else PetoraElevation.small),
        border = if (isSelected) {
            BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
        } else {
            BorderStroke(1.dp, ext.cardBorder.copy(alpha = 0.7f))
        },
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(PetoraCorners.card))
            .clickable { onOpenDetails() }
            .testTag("pet_profile_card_${pet.id}")
    ) {
        Column(
            modifier = Modifier.padding(PetoraSpacing.md),
            verticalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                PetAvatar(pet = pet, size = 70.dp)
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = pet.name,
                            style = MaterialTheme.typography.headlineSmall
                        )
                        StatusPill(
                            text = pet.type,
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        if (pet.isArchived) {
                            StatusPill(
                                text = "ARCHIVED",
                                containerColor = ext.dangerContainer,
                                contentColor = ext.danger
                            )
                        }
                    }
                    Text(
                        text = "${pet.breed.ifBlank { "Domestic Pet" }} • ${pet.gender} • ${if (pet.isNeuteredSpayed) "Neutered/Spayed" else "Intact"}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Age: ${PetoraFormatters.calculateAgeSummary(pet.dateOfBirthMillis)} (DOB: ${PetoraFormatters.formatDate(pet.dateOfBirthMillis)})",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                if (!pet.isArchived) {
                    FilledTonalButton(
                        onClick = onSelectAsActive,
                        enabled = !isSelected,
                        shape = RoundedCornerShape(PetoraCorners.button),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("select_active_pet_btn_${pet.id}")
                    ) {
                        Text(if (isSelected) "Active" else "Switch")
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ProfileAttributeItem("Weight", "${pet.weightKg} kg", Modifier.weight(1f))
                ProfileAttributeItem("Color/Coat", pet.color.ifBlank { "Standard" }, Modifier.weight(1f))
                ProfileAttributeItem(
                    "Adopted",
                    if (pet.adoptionDateMillis != null) PetoraFormatters.formatDate(pet.adoptionDateMillis) else "N/A",
                    Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ProfileAttributeItem("Microchip #", pet.microchipNumber.ifBlank { "Not registered" }, Modifier.weight(1f))
                ProfileAttributeItem("ID / License #", pet.identificationNumber.ifBlank { "None" }, Modifier.weight(1f))
            }

            if (pet.allergies.isNotBlank() || pet.medicalConditions.isNotBlank() || pet.foodPreferences.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(PetoraCorners.input),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (pet.allergies.isNotBlank()) {
                            Text("Allergies: ${pet.allergies}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                        }
                        if (pet.medicalConditions.isNotBlank()) {
                            Text("Medical Conditions: ${pet.medicalConditions}", style = MaterialTheme.typography.bodySmall)
                        }
                        if (pet.foodPreferences.isNotBlank()) {
                            Text("Food Preferences: ${pet.foodPreferences}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            if (pet.veterinarianName.isNotBlank() || pet.veterinarianClinic.isNotBlank() || pet.emergencyContactName.isNotBlank()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Primary Veterinarian", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(pet.veterinarianName.ifBlank { "Vet Clinic" }, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                        if (pet.veterinarianClinic.isNotBlank()) {
                            Text(pet.veterinarianClinic, style = MaterialTheme.typography.bodySmall)
                        }
                        if (pet.veterinarianPhone.isNotBlank()) {
                            Text(pet.veterinarianPhone, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Emergency Contact", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(pet.emergencyContactName.ifBlank { "Not set" }, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                        if (pet.emergencyContactPhone.isNotBlank()) {
                            Text(pet.emergencyContactPhone, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }

            if (pet.notes.isNotBlank()) {
                Text(
                    text = "Notes: ${pet.notes}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Bottom Action Bar + Open Profile Detail cue
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    TextButton(
                        onClick = onOpenDetails,
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    ) {
                        Icon(Icons.Outlined.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Profile")
                    }
                    TextButton(
                        onClick = onEdit,
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("edit_pet_btn_${pet.id}")
                    ) {
                        Icon(Icons.Outlined.Edit, contentDescription = "Edit Pet", modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Edit")
                    }
                    TextButton(
                        onClick = onShareCard,
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    ) {
                        Icon(Icons.Outlined.Badge, contentDescription = "ID Card", modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("ID")
                    }
                }
                Row {
                    IconButton(
                        onClick = onExportReport,
                        modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    ) {
                        Icon(Icons.Outlined.IosShare, contentDescription = "Export Report")
                    }
                    IconButton(
                        onClick = onToggleArchive,
                        modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    ) {
                        Icon(
                            imageVector = if (pet.isArchived) Icons.Outlined.Unarchive else Icons.Outlined.Archive,
                            contentDescription = if (pet.isArchived) "Unarchive Pet" else "Archive Pet"
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .testTag("delete_pet_btn_${pet.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Delete,
                            contentDescription = "Delete Pet",
                            tint = ext.danger
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PetProfileDetailModal(
    pet: Pet,
    uiState: PetoraUiState,
    viewModel: PetoraViewModel,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val ext = LocalPetoraColors.current
    val now = System.currentTimeMillis()
    val twoWeeksMs = 14L * 24L * 60L * 60L * 1000L

    val petHealth = uiState.healthRecords.filter { it.petId == pet.id }
    val petVaccines = uiState.vaccinations.filter { it.petId == pet.id }
    val petMeds = uiState.medications.filter { it.petId == pet.id }
    val petDocs = uiState.documents.filter { it.petId == pet.id }
    val petActivities = uiState.activities.filter { it.petId == pet.id }
    val petJournals = uiState.journals.filter { it.petId == pet.id }
    val photoUris = remember(pet, petDocs) {
        buildList {
            if (!pet.photoUri.isNullOrBlank()) add(pet.photoUri to "${pet.name}'s Portrait")
            petDocs.filter { it.mimeType.startsWith("image") && it.fileUri.isNotBlank() }
                .forEach { add(it.fileUri to it.title) }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(topStart = PetoraCorners.sheet, topEnd = PetoraCorners.sheet),
        modifier = Modifier.testTag("pet_profile_detail_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = PetoraSpacing.md, vertical = PetoraSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(PetoraSpacing.md)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(PetoraSpacing.md)
            ) {
                PetAvatar(pet = pet, size = 76.dp)
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(pet.name, style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "${pet.type} • ${pet.breed.ifBlank { "Domestic Pet" }} • ${PetoraFormatters.calculateAgeSummary(pet.dateOfBirthMillis)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        StatusPill("${pet.weightKg} kg", MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer)
                        StatusPill(pet.gender, MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer)
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Outlined.Close, contentDescription = "Close Profile")
                }
            }

            // Quick Profile Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)
            ) {
                PetoraSecondaryButton(
                    text = "Edit",
                    icon = Icons.Outlined.Edit,
                    onClick = { viewModel.openDialog(ActiveDialog.AddOrEditPet(pet)) },
                    modifier = Modifier.weight(1f)
                )
                PetoraOutlinedButton(
                    text = "ID Card",
                    icon = Icons.Outlined.Badge,
                    onClick = { viewModel.openDialog(ActiveDialog.ShareablePetCard(pet)) },
                    modifier = Modifier.weight(1f)
                )
                PetoraOutlinedButton(
                    text = "Report",
                    icon = Icons.Outlined.IosShare,
                    onClick = { viewModel.exportPetComprehensiveReport(context, pet) },
                    modifier = Modifier.weight(1f)
                )
            }

            // Health Summary Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)
            ) {
                PetSummaryStatChip("Health Logs", "${petHealth.size}", Modifier.weight(1f))
                PetSummaryStatChip("Vaccines", "${petVaccines.size}", Modifier.weight(1f))
                PetSummaryStatChip("Active Meds", "${petMeds.count { it.isActive }}", Modifier.weight(1f))
                PetSummaryStatChip("Vault Files", "${petDocs.size}", Modifier.weight(1f))
            }

            // Weight Trend Chart
            PetWeightTrendChart(
                petName = pet.name,
                currentWeightKg = pet.weightKg,
                healthRecords = petHealth
            )

            // Vaccinations Status Section
            PetoraCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Vaccinations (${petVaccines.size})", style = MaterialTheme.typography.titleMedium)
                    TextButton(onClick = { viewModel.openDialog(ActiveDialog.AddVaccination(pet.id, null)) }) {
                        Text("+ Add Vaccine")
                    }
                }
                if (petVaccines.isEmpty()) {
                    Text("No vaccination records yet.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    petVaccines.take(5).forEach { vax ->
                        val due = vax.nextDueDateMillis
                        val isOverdue = due != null && due < now
                        val isSoon = due != null && !isOverdue && (due - now) <= twoWeeksMs
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(vax.vaccineName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                Text(
                                    "Next due: ${PetoraFormatters.formatDate(due)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            StatusPill(
                                text = when {
                                    isOverdue -> "OVERDUE"
                                    isSoon -> "DUE SOON"
                                    else -> "DONE"
                                },
                                containerColor = when {
                                    isOverdue -> ext.dangerContainer
                                    isSoon -> ext.warningContainer
                                    else -> ext.successContainer
                                },
                                contentColor = when {
                                    isOverdue -> ext.danger
                                    isSoon -> ext.warning
                                    else -> ext.success
                                }
                            )
                        }
                    }
                }
            }

            // Medical History Section
            PetoraCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Medical History (${petHealth.size})", style = MaterialTheme.typography.titleMedium)
                    TextButton(onClick = { viewModel.openDialog(ActiveDialog.AddHealthRecord(pet.id)) }) {
                        Text("+ Add Log")
                    }
                }
                if (petHealth.isEmpty()) {
                    Text("No medical logs recorded yet.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    petHealth.take(4).forEach { hr ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(hr.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                Text(
                                    "${hr.recordType} • ${PetoraFormatters.formatDate(hr.dateMillis)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (hr.weightKg != null) {
                                Text("${hr.weightKg} kg", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }

            // Photo Gallery
            PetoraCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Photo Gallery (${photoUris.size})", style = MaterialTheme.typography.titleMedium)
                    TextButton(onClick = { viewModel.openDialog(ActiveDialog.AddDocument(pet.id, null)) }) {
                        Text("+ Add Photo")
                    }
                }
                if (photoUris.isEmpty()) {
                    Text("Upload a portrait or image records in Vault to build ${pet.name}'s gallery.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)
                    ) {
                        photoUris.forEach { (uri, label) ->
                            val model: Any = if (uri.startsWith("/")) File(uri) else uri
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.width(88.dp)
                            ) {
                                AsyncImage(
                                    model = model,
                                    contentDescription = label,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(84.dp)
                                        .clip(RoundedCornerShape(PetoraCorners.input))
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(label, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }

            // Documents & Activity Timeline
            PetoraCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Activity & Memory Timeline", style = MaterialTheme.typography.titleMedium)
                    TextButton(onClick = {
                        viewModel.selectPet(pet.id)
                        onDismiss()
                        viewModel.navigateToCareSubTab(CareSubTab.ACTIVITIES)
                    }) {
                        Text("Open Care")
                    }
                }
                if (petActivities.isEmpty() && petJournals.isEmpty()) {
                    Text("No activities or journal memories logged yet.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    petActivities.take(3).forEach { act ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Outlined.DirectionsWalk, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
                            Text(
                                "${act.activityType} (${act.durationMinutes} min) • ${PetoraFormatters.formatDate(act.dateMillis)}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                    petJournals.take(3).forEach { j ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Outlined.AutoStories, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Text(
                                "${j.title} • ${PetoraFormatters.formatDate(j.dateMillis)}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(PetoraSpacing.lg))
        }
    }
}

@Composable
private fun PetSummaryStatChip(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(PetoraCorners.input),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun ProfileAttributeItem(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}
