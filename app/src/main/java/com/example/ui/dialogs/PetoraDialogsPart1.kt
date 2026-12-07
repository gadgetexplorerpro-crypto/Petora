package com.example.ui.dialogs

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.*
import com.example.ui.components.*
import com.example.ui.theme.PetoraCorners
import com.example.ui.theme.PetoraSpacing
import com.example.util.PetoraStorageManager
import com.example.viewmodel.ActiveDialog
import com.example.viewmodel.PetoraUiState
import com.example.viewmodel.PetoraViewModel
import kotlinx.coroutines.launch
import java.util.Calendar

@Composable
fun PetoraDialogHost(
    uiState: PetoraUiState,
    viewModel: PetoraViewModel
) {
    when (val dialog = uiState.activeDialog) {
        ActiveDialog.None -> Unit
        is ActiveDialog.AddOrEditPet -> AddOrEditPetDialog(
            existingPet = dialog.existingPet,
            onDismiss = { viewModel.dismissDialog() },
            onSave = { viewModel.saveOrUpdatePet(it) }
        )
        is ActiveDialog.AddHealthRecord -> AddHealthRecordDialog(
            defaultPetId = dialog.petId ?: uiState.selectedPet?.id ?: uiState.activePets.firstOrNull()?.id ?: 1L,
            onDismiss = { viewModel.dismissDialog() },
            onSave = { viewModel.saveHealthRecord(it) }
        )
        is ActiveDialog.AddVaccination -> AddVaccinationDialog(
            defaultPetId = dialog.petId ?: uiState.selectedPet?.id ?: uiState.activePets.firstOrNull()?.id ?: 1L,
            existing = dialog.existing,
            onDismiss = { viewModel.dismissDialog() },
            onSave = { viewModel.saveVaccination(it) }
        )
        is ActiveDialog.AddMedication -> AddMedicationDialog(
            defaultPetId = dialog.petId ?: uiState.selectedPet?.id ?: uiState.activePets.firstOrNull()?.id ?: 1L,
            existing = dialog.existing,
            onDismiss = { viewModel.dismissDialog() },
            onSave = { viewModel.saveMedication(it) }
        )
        is ActiveDialog.AddFeedingSchedule -> AddFeedingScheduleDialog(
            defaultPetId = dialog.petId ?: uiState.selectedPet?.id ?: uiState.activePets.firstOrNull()?.id ?: 1L,
            existing = dialog.existing,
            onDismiss = { viewModel.dismissDialog() },
            onSave = { viewModel.saveFeedingSchedule(it) }
        )
        is ActiveDialog.LogWaterOrMeal -> LogWaterOrMealDialog(
            petId = dialog.petId,
            onDismiss = { viewModel.dismissDialog() },
            onSave = { meal, food, portion, water, notes ->
                viewModel.markMealOrWaterCompleted(dialog.petId, null, meal, food, portion, water, notes)
            }
        )
        is ActiveDialog.AddGrooming -> AddGroomingDialog(
            defaultPetId = dialog.petId ?: uiState.selectedPet?.id ?: uiState.activePets.firstOrNull()?.id ?: 1L,
            existing = dialog.existing,
            onDismiss = { viewModel.dismissDialog() },
            onSave = { viewModel.saveGroomingRecord(it) }
        )
        is ActiveDialog.AddAppointment -> AddAppointmentDialog(
            defaultPetId = dialog.petId ?: uiState.selectedPet?.id ?: uiState.activePets.firstOrNull()?.id ?: 1L,
            existing = dialog.existing,
            onDismiss = { viewModel.dismissDialog() },
            onSave = { viewModel.saveAppointment(it) }
        )
        is ActiveDialog.AddActivity -> AddActivityDialog(
            defaultPetId = dialog.petId ?: uiState.selectedPet?.id ?: uiState.activePets.firstOrNull()?.id ?: 1L,
            onDismiss = { viewModel.dismissDialog() },
            onSave = { viewModel.saveActivityRecord(it) }
        )
        is ActiveDialog.AddTrainingGoal -> AddTrainingGoalDialog(
            defaultPetId = dialog.petId ?: uiState.selectedPet?.id ?: uiState.activePets.firstOrNull()?.id ?: 1L,
            existing = dialog.existing,
            onDismiss = { viewModel.dismissDialog() },
            onSave = { viewModel.saveTrainingGoal(it) }
        )
        is ActiveDialog.LogTrainingSession -> LogTrainingSessionDialog(
            goal = dialog.goal,
            onDismiss = { viewModel.dismissDialog() },
            onSave = { duration, rating, reward, notes ->
                viewModel.logTrainingSession(dialog.goal, duration, rating, reward, notes)
            }
        )
        is ActiveDialog.AddExpense -> AddExpenseDialog(
            defaultPetId = dialog.petId ?: uiState.selectedPet?.id,
            existing = dialog.existing,
            onDismiss = { viewModel.dismissDialog() },
            onSave = { viewModel.saveExpense(it) }
        )
        is ActiveDialog.AddDocument -> AddDocumentDialog(
            defaultPetId = dialog.petId ?: uiState.selectedPet?.id,
            existing = dialog.existing,
            onDismiss = { viewModel.dismissDialog() },
            onSave = { viewModel.saveDocument(it) }
        )
        is ActiveDialog.AddReminder -> AddReminderDialog(
            defaultPetId = dialog.petId ?: uiState.selectedPet?.id,
            existing = dialog.existing,
            onDismiss = { viewModel.dismissDialog() },
            onSave = { viewModel.saveReminder(it) }
        )
        is ActiveDialog.AddShoppingItem -> AddShoppingItemDialog(
            defaultPetId = dialog.petId ?: uiState.selectedPet?.id,
            existing = dialog.existing,
            onDismiss = { viewModel.dismissDialog() },
            onSave = { viewModel.saveShoppingItem(it) }
        )
        is ActiveDialog.AddJournalEntry -> AddJournalDialog(
            defaultPetId = dialog.petId ?: uiState.selectedPet?.id ?: uiState.activePets.firstOrNull()?.id ?: 1L,
            existing = dialog.existing,
            onDismiss = { viewModel.dismissDialog() },
            onSave = { viewModel.saveJournalEntry(it) }
        )
        ActiveDialog.PetoraProSheet -> PetoraProSubscriptionDialog(
            uiState = uiState,
            viewModel = viewModel,
            onDismiss = { viewModel.dismissDialog() }
        )
        is ActiveDialog.ReadCareGuide -> CareGuideReaderDialog(
            article = dialog.article,
            onDismiss = { viewModel.dismissDialog() }
        )
        is ActiveDialog.ShareablePetCard -> ShareablePetIdCardDialog(
            pet = dialog.pet,
            onDismiss = { viewModel.dismissDialog() }
        )
        is ActiveDialog.BackupRestoreModal -> BackupRestoreDialog(
            initialJson = dialog.initialJson,
            viewModel = viewModel,
            onDismiss = { viewModel.dismissDialog() }
        )
    }
}

@Composable
private fun AddOrEditPetDialog(
    existingPet: Pet?,
    onDismiss: () -> Unit,
    onSave: (Pet) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var name by remember { mutableStateOf(existingPet?.name ?: "") }
    var photoUri by remember { mutableStateOf(existingPet?.photoUri) }
    var type by remember { mutableStateOf(existingPet?.type ?: "Dog") }
    var breed by remember { mutableStateOf(existingPet?.breed ?: "") }
    var gender by remember { mutableStateOf(existingPet?.gender ?: "Male") }
    var ageYearsInput by remember {
        val yrs = if (existingPet != null) {
            ((System.currentTimeMillis() - existingPet.dateOfBirthMillis) / (365L * 24 * 60 * 60 * 1000L)).toString()
        } else "1"
        mutableStateOf(yrs)
    }
    var weightInput by remember { mutableStateOf(existingPet?.weightKg?.toString() ?: "10.0") }
    var color by remember { mutableStateOf(existingPet?.color ?: "") }
    var microchip by remember { mutableStateOf(existingPet?.microchipNumber ?: "") }
    var idNum by remember { mutableStateOf(existingPet?.identificationNumber ?: "") }
    var isNeutered by remember { mutableStateOf(existingPet?.isNeuteredSpayed ?: true) }
    var allergies by remember { mutableStateOf(existingPet?.allergies ?: "") }
    var conditions by remember { mutableStateOf(existingPet?.medicalConditions ?: "") }
    var foodPrefs by remember { mutableStateOf(existingPet?.foodPreferences ?: "") }
    var vetName by remember { mutableStateOf(existingPet?.veterinarianName ?: "") }
    var vetClinic by remember { mutableStateOf(existingPet?.veterinarianClinic ?: "") }
    var vetPhone by remember { mutableStateOf(existingPet?.veterinarianPhone ?: "") }
    var emergencyName by remember { mutableStateOf(existingPet?.emergencyContactName ?: "") }
    var emergencyPhone by remember { mutableStateOf(existingPet?.emergencyContactPhone ?: "") }
    var notes by remember { mutableStateOf(existingPet?.notes ?: "") }
    var nameError by remember { mutableStateOf<String?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                photoUri = PetoraStorageManager.copyAndCompressImageToLocal(context, uri, "pet_avatar")
            }
        }
    }

    val speciesList = listOf(
        "Dog", "Cat", "Bird", "Rabbit", "Hamster", "Guinea Pig",
        "Fish", "Turtle", "Reptile", "Horse", "Other"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(PetoraCorners.sheet),
        title = { Text(if (existingPet == null) "Add Pet Profile" else "Edit ${existingPet.name}") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PetoraSecondaryButton(
                        text = if (photoUri == null) "Choose Photo" else "Change Photo",
                        icon = Icons.Outlined.PhotoCamera,
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                    )
                    if (photoUri != null) {
                        StatusPill(
                            text = "Photo Ready",
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }

                PetoraTextField(
                    value = name,
                    onValueChange = { name = it; nameError = null },
                    label = "Pet Name *",
                    placeholder = "e.g., Milo",
                    leadingIcon = Icons.Outlined.Pets,
                    errorText = nameError,
                    isSuccess = name.isNotBlank() && nameError == null,
                    modifier = Modifier.testTag("pet_dialog_name_input")
                )

                Text("Pet Type / Species", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    speciesList.forEach { sp ->
                        FilterChip(
                            selected = type == sp,
                            onClick = { type = sp },
                            shape = CircleShape,
                            label = { Text(sp) }
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)) {
                    PetoraTextField(
                        value = breed,
                        onValueChange = { breed = it },
                        label = "Breed",
                        modifier = Modifier.weight(1f)
                    )
                    PetoraTextField(
                        value = color,
                        onValueChange = { color = it },
                        label = "Color / Coat",
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)) {
                    PetoraTextField(
                        value = ageYearsInput,
                        onValueChange = { ageYearsInput = it },
                        label = "Age (Yrs)",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    PetoraTextField(
                        value = weightInput,
                        onValueChange = { weightInput = it },
                        label = "Weight (kg)",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)
                ) {
                    listOf("Male", "Female", "Unknown").forEach { g ->
                        FilterChip(
                            selected = gender == g,
                            onClick = { gender = g },
                            shape = CircleShape,
                            label = { Text(g) }
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Neutered / Spayed", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = isNeutered, onCheckedChange = { isNeutered = it })
                }

                Row(horizontalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)) {
                    PetoraTextField(
                        value = microchip,
                        onValueChange = { microchip = it },
                        label = "Microchip #",
                        modifier = Modifier.weight(1f)
                    )
                    PetoraTextField(
                        value = idNum,
                        onValueChange = { idNum = it },
                        label = "ID / Tag #",
                        modifier = Modifier.weight(1f)
                    )
                }

                PetoraTextField(value = allergies, onValueChange = { allergies = it }, label = "Allergies")
                PetoraTextField(value = conditions, onValueChange = { conditions = it }, label = "Known Medical Conditions")
                PetoraTextField(value = foodPrefs, onValueChange = { foodPrefs = it }, label = "Food Preferences")
                PetoraTextField(value = vetName, onValueChange = { vetName = it }, label = "Veterinarian Name")

                Row(horizontalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)) {
                    PetoraTextField(value = vetClinic, onValueChange = { vetClinic = it }, label = "Vet Clinic", modifier = Modifier.weight(1f))
                    PetoraTextField(value = vetPhone, onValueChange = { vetPhone = it }, label = "Vet Phone", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)) {
                    PetoraTextField(value = emergencyName, onValueChange = { emergencyName = it }, label = "Emergency Contact", modifier = Modifier.weight(1f))
                    PetoraTextField(value = emergencyPhone, onValueChange = { emergencyPhone = it }, label = "Emergency Phone", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), modifier = Modifier.weight(1f))
                }
                PetoraTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = "Notes",
                    singleLine = false
                )
            }
        },
        confirmButton = {
            PetoraPrimaryButton(
                text = "Save Pet",
                onClick = {
                    if (name.isBlank()) {
                        nameError = "Please enter your pet's name."
                        return@PetoraPrimaryButton
                    }
                    val years = ageYearsInput.toDoubleOrNull() ?: 1.0
                    val dobMillis = existingPet?.dateOfBirthMillis
                        ?: (System.currentTimeMillis() - (years * 365.25 * 24 * 60 * 60 * 1000L).toLong())
                    val weightVal = weightInput.toDoubleOrNull() ?: 0.0

                    onSave(
                        Pet(
                            id = existingPet?.id ?: 0L,
                            name = name.trim(),
                            photoUri = photoUri,
                            type = type,
                            breed = breed.trim(),
                            gender = gender,
                            dateOfBirthMillis = dobMillis,
                            adoptionDateMillis = existingPet?.adoptionDateMillis ?: System.currentTimeMillis(),
                            weightKg = weightVal,
                            color = color.trim(),
                            identificationNumber = idNum.trim(),
                            microchipNumber = microchip.trim(),
                            isNeuteredSpayed = isNeutered,
                            allergies = allergies.trim(),
                            medicalConditions = conditions.trim(),
                            foodPreferences = foodPrefs.trim(),
                            veterinarianName = vetName.trim(),
                            veterinarianClinic = vetClinic.trim(),
                            veterinarianPhone = vetPhone.trim(),
                            emergencyContactName = emergencyName.trim(),
                            emergencyContactPhone = emergencyPhone.trim(),
                            notes = notes.trim(),
                            isArchived = existingPet?.isArchived ?: false
                        )
                    )
                },
                modifier = Modifier.testTag("pet_dialog_save_btn")
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) { Text("Cancel") }
        }
    )
}

@Composable
private fun AddHealthRecordDialog(
    defaultPetId: Long,
    onDismiss: () -> Unit,
    onSave: (HealthRecord) -> Unit
) {
    var recordType by remember { mutableStateOf("Vet Visit") }
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var clinic by remember { mutableStateOf("") }
    var vetName by remember { mutableStateOf("") }
    var costInput by remember { mutableStateOf("") }
    var weightInput by remember { mutableStateOf("") }
    var tempInput by remember { mutableStateOf("") }
    var dateMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var titleError by remember { mutableStateOf<String?>(null) }

    val types = listOf("Vet Visit", "Medical", "Illness", "Injury", "Allergy", "Weight", "Temperature", "Prescription", "Note")

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(PetoraCorners.sheet),
        title = { Text("Add Health Record") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)
            ) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    types.forEach { t ->
                        FilterChip(selected = recordType == t, onClick = { recordType = t }, shape = CircleShape, label = { Text(t) })
                    }
                }
                PetoraTextField(
                    value = title,
                    onValueChange = { title = it; titleError = null },
                    label = "Record Title *",
                    errorText = titleError,
                    isSuccess = title.isNotBlank(),
                    modifier = Modifier.testTag("health_dialog_title_input")
                )
                PetoraDatePickerField(
                    label = "Record Date",
                    selectedMillis = dateMillis,
                    onDateSelected = { dateMillis = it }
                )
                PetoraTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = "Description / Notes",
                    singleLine = false
                )
                Row(horizontalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)) {
                    PetoraTextField(value = clinic, onValueChange = { clinic = it }, label = "Clinic Name", modifier = Modifier.weight(1f))
                    PetoraTextField(value = vetName, onValueChange = { vetName = it }, label = "Veterinarian", modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)) {
                    PetoraTextField(value = weightInput, onValueChange = { weightInput = it }, label = "Weight (kg)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                    PetoraTextField(value = tempInput, onValueChange = { tempInput = it }, label = "Temp (°C)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                    PetoraTextField(value = costInput, onValueChange = { costInput = it }, label = "Cost", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                }
            }
        },
        confirmButton = {
            PetoraPrimaryButton(
                text = "Save Record",
                onClick = {
                    if (title.isBlank()) {
                        titleError = "Please enter a record title."
                        return@PetoraPrimaryButton
                    }
                    onSave(
                        HealthRecord(
                            petId = defaultPetId,
                            recordType = recordType,
                            title = title.trim(),
                            description = description.trim(),
                            dateMillis = dateMillis,
                            clinicName = clinic.trim(),
                            veterinarianName = vetName.trim(),
                            cost = costInput.toDoubleOrNull() ?: 0.0,
                            weightKg = weightInput.toDoubleOrNull(),
                            temperatureCelsius = tempInput.toDoubleOrNull()
                        )
                    )
                },
                modifier = Modifier.testTag("health_dialog_save_btn")
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) { Text("Cancel") }
        }
    )
}

@Composable
private fun AddVaccinationDialog(
    defaultPetId: Long,
    existing: VaccinationRecord?,
    onDismiss: () -> Unit,
    onSave: (VaccinationRecord) -> Unit
) {
    var vaccineName by remember { mutableStateOf(existing?.vaccineName ?: "") }
    var vet by remember { mutableStateOf(existing?.veterinarian ?: "") }
    var clinic by remember { mutableStateOf(existing?.clinic ?: "") }
    var batch by remember { mutableStateOf(existing?.batchNumber ?: "") }
    var nextDueDateMillis by remember {
        mutableLongStateOf(
            existing?.nextDueDateMillis ?: (System.currentTimeMillis() + (365L * 24 * 60 * 60 * 1000L))
        )
    }
    var costInput by remember { mutableStateOf(existing?.cost?.toString() ?: "") }
    var notes by remember { mutableStateOf(existing?.notes ?: "") }
    var nameError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(PetoraCorners.sheet),
        title = { Text(if (existing == null) "Add Vaccination Record" else "Edit Vaccination") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)
            ) {
                PetoraTextField(
                    value = vaccineName,
                    onValueChange = { vaccineName = it; nameError = null },
                    label = "Vaccine Name *",
                    errorText = nameError,
                    isSuccess = vaccineName.isNotBlank(),
                    modifier = Modifier.testTag("vaccine_dialog_name_input")
                )
                PetoraDatePickerField(
                    label = "Next Booster Due Date",
                    selectedMillis = nextDueDateMillis,
                    onDateSelected = { nextDueDateMillis = it }
                )
                Row(horizontalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)) {
                    PetoraTextField(value = vet, onValueChange = { vet = it }, label = "Veterinarian", modifier = Modifier.weight(1f))
                    PetoraTextField(value = clinic, onValueChange = { clinic = it }, label = "Clinic", modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)) {
                    PetoraTextField(value = batch, onValueChange = { batch = it }, label = "Batch # (Opt)", modifier = Modifier.weight(1f))
                    PetoraTextField(value = costInput, onValueChange = { costInput = it }, label = "Cost", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                }
                PetoraTextField(value = notes, onValueChange = { notes = it }, label = "Notes", singleLine = false)
            }
        },
        confirmButton = {
            PetoraPrimaryButton(
                text = "Save Vaccine",
                onClick = {
                    if (vaccineName.isBlank()) {
                        nameError = "Vaccine name is required."
                        return@PetoraPrimaryButton
                    }
                    onSave(
                        VaccinationRecord(
                            id = existing?.id ?: 0L,
                            petId = existing?.petId ?: defaultPetId,
                            vaccineName = vaccineName.trim(),
                            dateAdministeredMillis = existing?.dateAdministeredMillis ?: System.currentTimeMillis(),
                            nextDueDateMillis = nextDueDateMillis,
                            veterinarian = vet.trim(),
                            clinic = clinic.trim(),
                            batchNumber = batch.trim(),
                            cost = costInput.toDoubleOrNull() ?: 0.0,
                            notes = notes.trim()
                        )
                    )
                },
                modifier = Modifier.testTag("vaccine_dialog_save_btn")
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) { Text("Cancel") }
        }
    )
}

@Composable
private fun AddMedicationDialog(
    defaultPetId: Long,
    existing: Medication?,
    onDismiss: () -> Unit,
    onSave: (Medication) -> Unit
) {
    var medName by remember { mutableStateOf(existing?.medicationName ?: "") }
    var dosage by remember { mutableStateOf(existing?.dosageAsPrescribed ?: "") }
    var frequency by remember { mutableStateOf(existing?.frequency ?: "Daily") }
    var instructions by remember { mutableStateOf(existing?.administrationInstructions ?: "") }
    var vet by remember { mutableStateOf(existing?.prescribingVeterinarian ?: "") }
    var reminderHour by remember { mutableIntStateOf(existing?.reminderTimeHour ?: 9) }
    var reminderMinute by remember { mutableIntStateOf(existing?.reminderTimeMinute ?: 0) }
    var nameError by remember { mutableStateOf<String?>(null) }
    var dosageError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(PetoraCorners.sheet),
        title = { Text(if (existing == null) "Add Prescribed Medication" else "Edit Medication") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)
            ) {
                PetoraTextField(
                    value = medName,
                    onValueChange = { medName = it; nameError = null },
                    label = "Medication Name *",
                    errorText = nameError,
                    isSuccess = medName.isNotBlank(),
                    modifier = Modifier.testTag("med_dialog_name_input")
                )
                PetoraTextField(
                    value = dosage,
                    onValueChange = { dosage = it; dosageError = null },
                    label = "Dosage as Prescribed by Vet *",
                    errorText = dosageError,
                    isSuccess = dosage.isNotBlank(),
                    modifier = Modifier.testTag("med_dialog_dosage_input")
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("Daily", "Twice Daily", "Every 8 Hours", "Weekly", "Monthly").forEach { f ->
                        FilterChip(selected = frequency == f, onClick = { frequency = f }, shape = CircleShape, label = { Text(f) })
                    }
                }
                PetoraTimePickerField(
                    label = "Reminder Time",
                    hour = reminderHour,
                    minute = reminderMinute,
                    onTimeSelected = { h, m -> reminderHour = h; reminderMinute = m }
                )
                PetoraTextField(value = vet, onValueChange = { vet = it }, label = "Prescribing Vet")
                PetoraTextField(value = instructions, onValueChange = { instructions = it }, label = "Administration Instructions", singleLine = false)
            }
        },
        confirmButton = {
            PetoraPrimaryButton(
                text = "Save Medication",
                onClick = {
                    if (medName.isBlank()) {
                        nameError = "Medication name is required."
                        return@PetoraPrimaryButton
                    }
                    if (dosage.isBlank()) {
                        dosageError = "Prescribed dosage is required."
                        return@PetoraPrimaryButton
                    }
                    onSave(
                        Medication(
                            id = existing?.id ?: 0L,
                            petId = existing?.petId ?: defaultPetId,
                            medicationName = medName.trim(),
                            dosageAsPrescribed = dosage.trim(),
                            frequency = frequency,
                            startDateMillis = existing?.startDateMillis ?: System.currentTimeMillis(),
                            administrationInstructions = instructions.trim(),
                            prescribingVeterinarian = vet.trim(),
                            reminderTimeHour = reminderHour,
                            reminderTimeMinute = reminderMinute,
                            isActive = true
                        )
                    )
                },
                modifier = Modifier.testTag("med_dialog_save_btn")
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) { Text("Cancel") }
        }
    )
}

@Composable
private fun AddFeedingScheduleDialog(
    defaultPetId: Long,
    existing: FeedingSchedule?,
    onDismiss: () -> Unit,
    onSave: (FeedingSchedule) -> Unit
) {
    var mealType by remember { mutableStateOf(existing?.mealType ?: "Breakfast") }
    var foodName by remember { mutableStateOf(existing?.foodName ?: "") }
    var foodCategory by remember { mutableStateOf(existing?.foodCategory ?: "Dry Kibble") }
    var portion by remember { mutableStateOf(existing?.portionAmount ?: "") }
    var brand by remember { mutableStateOf(existing?.foodBrand ?: "") }
    var timeHour by remember { mutableIntStateOf(existing?.timeHour ?: 8) }
    var timeMinute by remember { mutableIntStateOf(existing?.timeMinute ?: 0) }
    var notes by remember { mutableStateOf(existing?.notes ?: "") }
    var foodError by remember { mutableStateOf<String?>(null) }
    var portionError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(PetoraCorners.sheet),
        title = { Text(if (existing == null) "Create Feeding Schedule" else "Edit Feeding Schedule") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)
            ) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("Breakfast", "Lunch", "Dinner", "Snacks", "Custom").forEach { m ->
                        FilterChip(selected = mealType == m, onClick = { mealType = m }, shape = CircleShape, label = { Text(m) })
                    }
                }
                PetoraTextField(
                    value = foodName,
                    onValueChange = { foodName = it; foodError = null },
                    label = "Food Name *",
                    errorText = foodError,
                    isSuccess = foodName.isNotBlank(),
                    modifier = Modifier.testTag("feeding_dialog_food_input")
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("Dry Kibble", "Wet Food", "Fresh/Raw", "Hay/Greens", "Seeds/Pellets", "Treats").forEach { c ->
                        FilterChip(selected = foodCategory == c, onClick = { foodCategory = c }, shape = CircleShape, label = { Text(c) })
                    }
                }
                PetoraTextField(
                    value = portion,
                    onValueChange = { portion = it; portionError = null },
                    label = "Portion (e.g. 150g) *",
                    errorText = portionError,
                    isSuccess = portion.isNotBlank(),
                    modifier = Modifier.testTag("feeding_dialog_portion_input")
                )
                PetoraTimePickerField(
                    label = "Meal Time",
                    hour = timeHour,
                    minute = timeMinute,
                    onTimeSelected = { h, m -> timeHour = h; timeMinute = m }
                )
                PetoraTextField(value = brand, onValueChange = { brand = it }, label = "Food Brand")
                PetoraTextField(value = notes, onValueChange = { notes = it }, label = "Vet / Manufacturer Feeding Notes", singleLine = false)
            }
        },
        confirmButton = {
            PetoraPrimaryButton(
                text = "Save Schedule",
                onClick = {
                    if (foodName.isBlank()) {
                        foodError = "Food name is required."
                        return@PetoraPrimaryButton
                    }
                    if (portion.isBlank()) {
                        portionError = "Portion amount is required."
                        return@PetoraPrimaryButton
                    }
                    onSave(
                        FeedingSchedule(
                            id = existing?.id ?: 0L,
                            petId = existing?.petId ?: defaultPetId,
                            mealType = mealType,
                            timeHour = timeHour,
                            timeMinute = timeMinute,
                            foodName = foodName.trim(),
                            foodCategory = foodCategory,
                            portionAmount = portion.trim(),
                            foodBrand = brand.trim(),
                            notes = notes.trim()
                        )
                    )
                },
                modifier = Modifier.testTag("feeding_dialog_save_btn")
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) { Text("Cancel") }
        }
    )
}

@Composable
private fun LogWaterOrMealDialog(
    petId: Long,
    onDismiss: () -> Unit,
    onSave: (String, String, String, Int, String) -> Unit
) {
    var mealType by remember { mutableStateOf("Hydration & Snack") }
    var foodConsumed by remember { mutableStateOf("Fresh Water & Treat") }
    var portion by remember { mutableStateOf("1 serving") }
    var waterMlInput by remember { mutableStateOf("250") }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(PetoraCorners.sheet),
        title = { Text("Log Meal & Water Intake") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)) {
                PetoraTextField(value = mealType, onValueChange = { mealType = it }, label = "Meal / Hydration Type")
                PetoraTextField(value = foodConsumed, onValueChange = { foodConsumed = it }, label = "Food Consumed")
                PetoraTextField(value = portion, onValueChange = { portion = it }, label = "Portion Amount")
                PetoraTextField(value = waterMlInput, onValueChange = { waterMlInput = it }, label = "Water Intake (mL)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                PetoraTextField(value = notes, onValueChange = { notes = it }, label = "Notes", singleLine = false)
            }
        },
        confirmButton = {
            PetoraPrimaryButton(
                text = "Log Intake",
                onClick = {
                    onSave(mealType, foodConsumed, portion, waterMlInput.toIntOrNull() ?: 0, notes)
                }
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) { Text("Cancel") }
        }
    )
}

@Composable
private fun AddGroomingDialog(
    defaultPetId: Long,
    existing: GroomingRecord?,
    onDismiss: () -> Unit,
    onSave: (GroomingRecord) -> Unit
) {
    var activityType by remember { mutableStateOf(existing?.activityType ?: "Bathing") }
    var freqDays by remember { mutableStateOf((existing?.frequencyDays ?: 14).toString()) }
    var costInput by remember { mutableStateOf(existing?.cost?.toString() ?: "") }
    var salon by remember { mutableStateOf(existing?.groomerOrSalon ?: "") }
    var notes by remember { mutableStateOf(existing?.notes ?: "") }

    val groomingTypes = listOf("Bathing", "Brushing", "Nail Trimming", "Haircut", "Ear Cleaning", "Dental Care", "Coat Maintenance", "Custom")

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(PetoraCorners.sheet),
        title = { Text(if (existing == null) "Add Grooming Schedule" else "Edit Grooming") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)
            ) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    groomingTypes.forEach { g ->
                        FilterChip(selected = activityType == g, onClick = { activityType = g }, shape = CircleShape, label = { Text(g) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)) {
                    PetoraTextField(value = freqDays, onValueChange = { freqDays = it }, label = "Repeat (Days)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                    PetoraTextField(value = costInput, onValueChange = { costInput = it }, label = "Cost", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                }
                PetoraTextField(value = salon, onValueChange = { salon = it }, label = "Salon or Groomer")
                PetoraTextField(value = notes, onValueChange = { notes = it }, label = "Grooming Notes", singleLine = false)
            }
        },
        confirmButton = {
            PetoraPrimaryButton(
                text = "Save Grooming",
                onClick = {
                    val days = (freqDays.toIntOrNull() ?: 14).coerceAtLeast(1)
                    val now = System.currentTimeMillis()
                    onSave(
                        GroomingRecord(
                            id = existing?.id ?: 0L,
                            petId = existing?.petId ?: defaultPetId,
                            activityType = activityType,
                            lastGroomingDateMillis = existing?.lastGroomingDateMillis ?: now,
                            nextGroomingDateMillis = now + (days * 24L * 60 * 60 * 1000L),
                            frequencyDays = days,
                            cost = costInput.toDoubleOrNull() ?: 0.0,
                            groomerOrSalon = salon.trim(),
                            notes = notes.trim()
                        )
                    )
                },
                modifier = Modifier.testTag("grooming_dialog_save_btn")
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) { Text("Cancel") }
        }
    )
}

@Composable
private fun AddAppointmentDialog(
    defaultPetId: Long,
    existing: Appointment?,
    onDismiss: () -> Unit,
    onSave: (Appointment) -> Unit
) {
    val defaultTime = existing?.dateTimeMillis ?: (System.currentTimeMillis() + (3L * 24 * 60 * 60 * 1000L))
    val initCal = remember(defaultTime) { Calendar.getInstance().apply { timeInMillis = defaultTime } }

    var purpose by remember { mutableStateOf(existing?.purpose ?: "") }
    var clinicName by remember { mutableStateOf(existing?.clinicName ?: "") }
    var vetName by remember { mutableStateOf(existing?.veterinarianName ?: "") }
    var dateMillis by remember { mutableLongStateOf(defaultTime) }
    var timeHour by remember { mutableIntStateOf(initCal.get(Calendar.HOUR_OF_DAY)) }
    var timeMinute by remember { mutableIntStateOf(initCal.get(Calendar.MINUTE)) }
    var costInput by remember { mutableStateOf(existing?.cost?.toString() ?: "") }
    var notes by remember { mutableStateOf(existing?.notes ?: "") }
    var purposeError by remember { mutableStateOf<String?>(null) }
    var clinicError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(PetoraCorners.sheet),
        title = { Text(if (existing == null) "Schedule Vet Appointment" else "Edit / Reschedule Appointment") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)
            ) {
                PetoraTextField(
                    value = purpose,
                    onValueChange = { purpose = it; purposeError = null },
                    label = "Appointment Purpose *",
                    errorText = purposeError,
                    isSuccess = purpose.isNotBlank(),
                    modifier = Modifier.testTag("appt_dialog_purpose_input")
                )
                PetoraTextField(
                    value = clinicName,
                    onValueChange = { clinicName = it; clinicError = null },
                    label = "Clinic Name *",
                    errorText = clinicError,
                    isSuccess = clinicName.isNotBlank(),
                    modifier = Modifier.testTag("appt_dialog_clinic_input")
                )
                PetoraDatePickerField(
                    label = "Appointment Date",
                    selectedMillis = dateMillis,
                    onDateSelected = { dateMillis = it }
                )
                PetoraTimePickerField(
                    label = "Appointment Time",
                    hour = timeHour,
                    minute = timeMinute,
                    onTimeSelected = { h, m -> timeHour = h; timeMinute = m }
                )
                Row(horizontalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)) {
                    PetoraTextField(value = vetName, onValueChange = { vetName = it }, label = "Veterinarian", modifier = Modifier.weight(1f))
                    PetoraTextField(value = costInput, onValueChange = { costInput = it }, label = "Est. Cost", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                }
                PetoraTextField(value = notes, onValueChange = { notes = it }, label = "Appointment Notes", singleLine = false)
            }
        },
        confirmButton = {
            PetoraPrimaryButton(
                text = "Save Appointment",
                onClick = {
                    if (purpose.isBlank()) {
                        purposeError = "Appointment purpose is required."
                        return@PetoraPrimaryButton
                    }
                    if (clinicName.isBlank()) {
                        clinicError = "Clinic name is required."
                        return@PetoraPrimaryButton
                    }
                    val scheduledTime = Calendar.getInstance().apply {
                        timeInMillis = dateMillis
                        set(Calendar.HOUR_OF_DAY, timeHour)
                        set(Calendar.MINUTE, timeMinute)
                        set(Calendar.SECOND, 0)
                    }.timeInMillis

                    onSave(
                        Appointment(
                            id = existing?.id ?: 0L,
                            petId = existing?.petId ?: defaultPetId,
                            purpose = purpose.trim(),
                            dateTimeMillis = scheduledTime,
                            clinicName = clinicName.trim(),
                            veterinarianName = vetName.trim(),
                            status = if (existing != null) "RESCHEDULED" else "UPCOMING",
                            cost = costInput.toDoubleOrNull() ?: 0.0,
                            notes = notes.trim()
                        )
                    )
                },
                modifier = Modifier.testTag("appt_dialog_save_btn")
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) { Text("Cancel") }
        }
    )
}
