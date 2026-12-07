package com.example.ui.dialogs

import android.app.Activity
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.billing.BillingStatusState
import com.example.billing.PetoraBillingManager
import com.example.data.*
import com.example.ui.components.*
import com.example.ui.theme.LocalPetoraColors
import com.example.ui.theme.PetoraCorners
import com.example.ui.theme.PetoraElevation
import com.example.ui.theme.PetoraSpacing
import com.example.util.PetoraFormatters
import com.example.util.PetoraStorageManager
import com.example.viewmodel.PetoraUiState
import com.example.viewmodel.PetoraViewModel
import kotlinx.coroutines.launch

@Composable
fun AddActivityDialog(
    defaultPetId: Long,
    onDismiss: () -> Unit,
    onSave: (ActivityRecord) -> Unit
) {
    var activityType by remember { mutableStateOf("Walk") }
    var startTime by remember { mutableStateOf("8:00 AM") }
    var durationInput by remember { mutableStateOf("30") }
    var distanceInput by remember { mutableStateOf("") }
    var expenseInput by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    val types = listOf("Walk", "Playtime", "Training", "Exercise", "Outdoor Activity", "Indoor Play", "Custom")

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(PetoraCorners.sheet),
        title = { Text("Log Pet Activity") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)
            ) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    types.forEach { t ->
                        FilterChip(selected = activityType == t, onClick = { activityType = t }, shape = CircleShape, label = { Text(t) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)) {
                    PetoraTextField(
                        value = durationInput,
                        onValueChange = { durationInput = it },
                        label = "Duration (mins)",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("activity_dialog_duration_input")
                    )
                    PetoraTextField(
                        value = startTime,
                        onValueChange = { startTime = it },
                        label = "Start Time",
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)) {
                    PetoraTextField(value = distanceInput, onValueChange = { distanceInput = it }, label = "Distance (km)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                    PetoraTextField(value = expenseInput, onValueChange = { expenseInput = it }, label = "Expense (opt)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                }
                PetoraTextField(value = notes, onValueChange = { notes = it }, label = "Activity Notes", singleLine = false)
            }
        },
        confirmButton = {
            PetoraPrimaryButton(
                text = "Save Activity",
                onClick = {
                    onSave(
                        ActivityRecord(
                            petId = defaultPetId,
                            activityType = activityType,
                            dateMillis = System.currentTimeMillis(),
                            startTimeFormatted = startTime.ifBlank { "9:00 AM" },
                            durationMinutes = (durationInput.toIntOrNull() ?: 30).coerceAtLeast(1),
                            distanceKm = distanceInput.toDoubleOrNull(),
                            expenseAmount = expenseInput.toDoubleOrNull() ?: 0.0,
                            notes = notes.trim()
                        )
                    )
                },
                modifier = Modifier.testTag("activity_dialog_save_btn")
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) { Text("Cancel") }
        }
    )
}

@Composable
fun AddTrainingGoalDialog(
    defaultPetId: Long,
    existing: TrainingGoal?,
    onDismiss: () -> Unit,
    onSave: (TrainingGoal) -> Unit
) {
    var command by remember { mutableStateOf(existing?.commandOrSkill ?: "Sit") }
    var targetSessionsInput by remember { mutableStateOf((existing?.targetSessions ?: 10).toString()) }
    var reward by remember { mutableStateOf(existing?.preferredReward ?: "Freeze-dried treats") }
    var schedule by remember { mutableStateOf(existing?.scheduleText ?: "Daily 10 mins") }
    var notes by remember { mutableStateOf(existing?.behaviorNotes ?: "") }
    var cmdError by remember { mutableStateOf<String?>(null) }

    val exampleCommands = listOf("Sit", "Stay", "Come", "Down", "Leave it", "Recall", "Custom")

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(PetoraCorners.sheet),
        title = { Text("Create Training Goal") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)
            ) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    exampleCommands.forEach { cmd ->
                        FilterChip(selected = command == cmd, onClick = { command = cmd; cmdError = null }, shape = CircleShape, label = { Text(cmd) })
                    }
                }
                PetoraTextField(
                    value = command,
                    onValueChange = { command = it; cmdError = null },
                    label = "Command or Behavior Goal *",
                    errorText = cmdError,
                    isSuccess = command.isNotBlank(),
                    modifier = Modifier.testTag("training_dialog_command_input")
                )
                Row(horizontalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)) {
                    PetoraTextField(value = targetSessionsInput, onValueChange = { targetSessionsInput = it }, label = "Target Sessions", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                    PetoraTextField(value = reward, onValueChange = { reward = it }, label = "Preferred Reward", modifier = Modifier.weight(1f))
                }
                PetoraTextField(value = schedule, onValueChange = { schedule = it }, label = "Training Schedule")
                PetoraTextField(value = notes, onValueChange = { notes = it }, label = "Behavior Notes", singleLine = false)
            }
        },
        confirmButton = {
            PetoraPrimaryButton(
                text = "Save Goal",
                onClick = {
                    if (command.isBlank()) {
                        cmdError = "Command or behavior goal is required."
                        return@PetoraPrimaryButton
                    }
                    onSave(
                        TrainingGoal(
                            id = existing?.id ?: 0L,
                            petId = existing?.petId ?: defaultPetId,
                            commandOrSkill = command.trim(),
                            targetSessions = (targetSessionsInput.toIntOrNull() ?: 10).coerceAtLeast(1),
                            preferredReward = reward.trim(),
                            scheduleText = schedule.trim(),
                            behaviorNotes = notes.trim()
                        )
                    )
                },
                modifier = Modifier.testTag("training_dialog_save_btn")
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) { Text("Cancel") }
        }
    )
}

@Composable
fun LogTrainingSessionDialog(
    goal: TrainingGoal,
    onDismiss: () -> Unit,
    onSave: (Int, Int, String, String) -> Unit
) {
    var durationInput by remember { mutableStateOf("15") }
    var rating by remember { mutableIntStateOf(5) }
    var reward by remember { mutableStateOf(goal.preferredReward) }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(PetoraCorners.sheet),
        title = { Text("Log Session: ${goal.commandOrSkill}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)) {
                PetoraTextField(
                    value = durationInput,
                    onValueChange = { durationInput = it },
                    label = "Session Duration (mins)",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                Text("Success Rating ($rating / 5)", style = MaterialTheme.typography.labelLarge)
                PetoraRatingStars(
                    rating = rating,
                    onRatingChange = { rating = it }
                )
                PetoraTextField(value = reward, onValueChange = { reward = it }, label = "Reward Used")
                PetoraTextField(value = notes, onValueChange = { notes = it }, label = "Session Progress Notes", singleLine = false)
            }
        },
        confirmButton = {
            PetoraPrimaryButton(
                text = "Complete Session",
                onClick = {
                    onSave(durationInput.toIntOrNull() ?: 15, rating, reward, notes)
                }
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) { Text("Cancel") }
        }
    )
}

@Composable
fun AddExpenseDialog(
    defaultPetId: Long?,
    existing: Expense?,
    onDismiss: () -> Unit,
    onSave: (Expense) -> Unit
) {
    var title by remember { mutableStateOf(existing?.title ?: "") }
    var category by remember { mutableStateOf(existing?.category ?: "Food") }
    var amountInput by remember { mutableStateOf(existing?.amount?.toString() ?: "") }
    var paymentMethod by remember { mutableStateOf(existing?.paymentMethod ?: "Credit Card") }
    var notes by remember { mutableStateOf(existing?.notes ?: "") }
    var titleError by remember { mutableStateOf<String?>(null) }
    var amountError by remember { mutableStateOf<String?>(null) }

    val categories = listOf(
        "Food", "Veterinary visits", "Medication", "Vaccination",
        "Grooming", "Toys", "Accessories", "Training", "Boarding", "Insurance", "Other"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(PetoraCorners.sheet),
        title = { Text(if (existing == null) "Record Pet Expense" else "Edit Expense") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)
            ) {
                PetoraTextField(
                    value = title,
                    onValueChange = { title = it; titleError = null },
                    label = "Expense Description *",
                    errorText = titleError,
                    isSuccess = title.isNotBlank(),
                    modifier = Modifier.testTag("expense_dialog_title_input")
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    categories.forEach { c ->
                        FilterChip(selected = category == c, onClick = { category = c }, shape = CircleShape, label = { Text(c) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)) {
                    PetoraTextField(
                        value = amountInput,
                        onValueChange = { amountInput = it; amountError = null },
                        label = "Amount *",
                        errorText = amountError,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("expense_dialog_amount_input")
                    )
                    PetoraTextField(
                        value = paymentMethod,
                        onValueChange = { paymentMethod = it },
                        label = "Payment",
                        modifier = Modifier.weight(1f)
                    )
                }
                PetoraTextField(value = notes, onValueChange = { notes = it }, label = "Notes", singleLine = false)
            }
        },
        confirmButton = {
            PetoraPrimaryButton(
                text = "Save Expense",
                onClick = {
                    val amt = amountInput.toDoubleOrNull()
                    if (title.isBlank()) {
                        titleError = "Description is required."
                        return@PetoraPrimaryButton
                    }
                    if (amt == null || amt <= 0.0) {
                        amountError = "Enter positive amount."
                        return@PetoraPrimaryButton
                    }
                    onSave(
                        Expense(
                            id = existing?.id ?: 0L,
                            petId = existing?.petId ?: defaultPetId,
                            title = title.trim(),
                            category = category,
                            amount = amt,
                            dateMillis = existing?.dateMillis ?: System.currentTimeMillis(),
                            paymentMethod = paymentMethod.trim().ifBlank { "Card" },
                            notes = notes.trim()
                        )
                    )
                },
                modifier = Modifier.testTag("expense_dialog_save_btn")
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) { Text("Cancel") }
        }
    )
}

@Composable
fun AddDocumentDialog(
    defaultPetId: Long?,
    existing: PetDocument?,
    onDismiss: () -> Unit,
    onSave: (PetDocument) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var title by remember { mutableStateOf(existing?.title ?: "") }
    var category by remember { mutableStateOf(existing?.category ?: "Vaccination certificates") }
    var fileUri by remember { mutableStateOf(existing?.fileUri ?: "local://vault/document_${System.currentTimeMillis()}.pdf") }
    var mimeType by remember { mutableStateOf(existing?.mimeType ?: "application/pdf") }
    var notes by remember { mutableStateOf(existing?.notes ?: "") }
    var titleError by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val savedPath = PetoraStorageManager.copyAndCompressImageToLocal(context, uri, "vault_img")
                if (savedPath != null) {
                    fileUri = savedPath
                    mimeType = "image/jpeg"
                }
            }
        }
    }

    val pdfPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val savedPath = PetoraStorageManager.copyDocumentToVault(context, uri, "pdf")
                if (savedPath != null) {
                    fileUri = savedPath
                    mimeType = "application/pdf"
                }
            }
        }
    }

    val docCategories = listOf(
        "Vaccination certificates",
        "Medical reports",
        "Prescriptions",
        "Adoption documents",
        "Registration certificates",
        "Insurance documents",
        "Purchase records",
        "Other"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(PetoraCorners.sheet),
        title = { Text(if (existing == null) "Store Document in Vault" else "Edit Document Metadata") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)) {
                    PetoraSecondaryButton(
                        text = "Pick Photo",
                        icon = Icons.Outlined.Image,
                        onClick = {
                            photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        modifier = Modifier.weight(1f)
                    )
                    PetoraSecondaryButton(
                        text = "Pick PDF",
                        icon = Icons.Outlined.PictureAsPdf,
                        onClick = {
                            pdfPicker.launch(arrayOf("application/pdf", "image/*"))
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
                PetoraTextField(
                    value = title,
                    onValueChange = { title = it; titleError = null },
                    label = "Document Title *",
                    errorText = titleError,
                    isSuccess = title.isNotBlank(),
                    modifier = Modifier.testTag("doc_dialog_title_input")
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    docCategories.forEach { c ->
                        FilterChip(selected = category == c, onClick = { category = c }, shape = CircleShape, label = { Text(c) })
                    }
                }
                PetoraTextField(value = notes, onValueChange = { notes = it }, label = "Notes / Certificate #", singleLine = false)
            }
        },
        confirmButton = {
            PetoraPrimaryButton(
                text = "Save to Vault",
                onClick = {
                    if (title.isBlank()) {
                        titleError = "Document title is required."
                        return@PetoraPrimaryButton
                    }
                    onSave(
                        PetDocument(
                            id = existing?.id ?: 0L,
                            petId = existing?.petId ?: defaultPetId,
                            title = title.trim(),
                            category = category,
                            fileUri = fileUri,
                            mimeType = mimeType,
                            notes = notes.trim()
                        )
                    )
                },
                modifier = Modifier.testTag("doc_dialog_save_btn")
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) { Text("Cancel") }
        }
    )
}

@Composable
fun AddReminderDialog(
    defaultPetId: Long?,
    existing: Reminder?,
    onDismiss: () -> Unit,
    onSave: (Reminder) -> Unit
) {
    var title by remember { mutableStateOf(existing?.title ?: "") }
    var category by remember { mutableStateOf(existing?.category ?: "Feeding") }
    var recurrence by remember { mutableStateOf(existing?.recurrence ?: "DAILY") }
    var hoursAheadInput by remember { mutableStateOf("2") }
    var notes by remember { mutableStateOf(existing?.notes ?: "") }
    var titleError by remember { mutableStateOf<String?>(null) }

    val categories = listOf("Feeding", "Medication", "Vaccination", "Grooming", "Vet appointments", "Walking", "Training", "Custom")

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(PetoraCorners.sheet),
        title = { Text(if (existing == null) "Schedule Care Reminder" else "Edit Reminder") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)
            ) {
                PetoraTextField(
                    value = title,
                    onValueChange = { title = it; titleError = null },
                    label = "Reminder Title *",
                    errorText = titleError,
                    isSuccess = title.isNotBlank(),
                    modifier = Modifier.testTag("reminder_dialog_title_input")
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    categories.forEach { c ->
                        FilterChip(selected = category == c, onClick = { category = c }, shape = CircleShape, label = { Text(c) })
                    }
                }
                Text("Recurrence", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("NONE", "DAILY", "WEEKLY", "MONTHLY").forEach { r ->
                        FilterChip(selected = recurrence == r, onClick = { recurrence = r }, shape = CircleShape, label = { Text(r) })
                    }
                }
                PetoraTextField(
                    value = hoursAheadInput,
                    onValueChange = { hoursAheadInput = it },
                    label = "Notify In (Hours from now)",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                PetoraTextField(value = notes, onValueChange = { notes = it }, label = "Notes", singleLine = false)
            }
        },
        confirmButton = {
            PetoraPrimaryButton(
                text = "Save Reminder",
                onClick = {
                    if (title.isBlank()) {
                        titleError = "Reminder title is required."
                        return@PetoraPrimaryButton
                    }
                    val hours = (hoursAheadInput.toIntOrNull() ?: 2).coerceAtLeast(0)
                    onSave(
                        Reminder(
                            id = existing?.id ?: 0L,
                            petId = existing?.petId ?: defaultPetId,
                            title = title.trim(),
                            category = category,
                            scheduledDateTimeMillis = System.currentTimeMillis() + (hours * 60L * 60 * 1000L),
                            recurrence = recurrence,
                            isCompleted = existing?.isCompleted ?: false,
                            notes = notes.trim()
                        )
                    )
                },
                modifier = Modifier.testTag("reminder_dialog_save_btn")
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) { Text("Cancel") }
        }
    )
}

@Composable
fun AddShoppingItemDialog(
    defaultPetId: Long?,
    existing: ShoppingItem?,
    onDismiss: () -> Unit,
    onSave: (ShoppingItem) -> Unit
) {
    var productName by remember { mutableStateOf(existing?.productName ?: "") }
    var category by remember { mutableStateOf(existing?.category ?: "Food") }
    var quantityInput by remember { mutableStateOf((existing?.quantity ?: 1).toString()) }
    var priceInput by remember { mutableStateOf(existing?.estimatedPrice?.toString() ?: "") }
    var priority by remember { mutableStateOf(existing?.priority ?: "Normal") }
    var notes by remember { mutableStateOf(existing?.notes ?: "") }
    var nameError by remember { mutableStateOf<String?>(null) }

    val categories = listOf("Food", "Treats", "Toys", "Grooming products", "Bedding", "Accessories", "Medication supplies", "Other")

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(PetoraCorners.sheet),
        title = { Text("Add Shopping Item") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)
            ) {
                PetoraTextField(
                    value = productName,
                    onValueChange = { productName = it; nameError = null },
                    label = "Product Name *",
                    errorText = nameError,
                    isSuccess = productName.isNotBlank(),
                    modifier = Modifier.testTag("shopping_dialog_name_input")
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    categories.forEach { c ->
                        FilterChip(selected = category == c, onClick = { category = c }, shape = CircleShape, label = { Text(c) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)) {
                    PetoraTextField(value = quantityInput, onValueChange = { quantityInput = it }, label = "Qty", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                    PetoraTextField(
                        value = priceInput,
                        onValueChange = { priceInput = it },
                        label = "Est. Price",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("shopping_dialog_price_input")
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("High", "Normal", "Low").forEach { p ->
                        FilterChip(selected = priority == p, onClick = { priority = p }, shape = CircleShape, label = { Text("$p Priority") })
                    }
                }
                PetoraTextField(value = notes, onValueChange = { notes = it }, label = "Shopping Notes", singleLine = false)
            }
        },
        confirmButton = {
            PetoraPrimaryButton(
                text = "Save Item",
                onClick = {
                    if (productName.isBlank()) {
                        nameError = "Product name is required."
                        return@PetoraPrimaryButton
                    }
                    onSave(
                        ShoppingItem(
                            id = existing?.id ?: 0L,
                            petId = existing?.petId ?: defaultPetId,
                            productName = productName.trim(),
                            category = category,
                            quantity = (quantityInput.toIntOrNull() ?: 1).coerceAtLeast(1),
                            estimatedPrice = priceInput.toDoubleOrNull() ?: 0.0,
                            priority = priority,
                            notes = notes.trim()
                        )
                    )
                },
                modifier = Modifier.testTag("shopping_dialog_save_btn")
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) { Text("Cancel") }
        }
    )
}

@Composable
fun AddJournalDialog(
    defaultPetId: Long,
    existing: PetJournal?,
    onDismiss: () -> Unit,
    onSave: (PetJournal) -> Unit
) {
    var title by remember { mutableStateOf(existing?.title ?: "") }
    var entryType by remember { mutableStateOf(existing?.entryType ?: "Favorite Memory") }
    var content by remember { mutableStateOf(existing?.content ?: "") }
    var titleError by remember { mutableStateOf<String?>(null) }

    val types = listOf("Favorite Memory", "Milestone", "Birthday", "Adoption Anniversary", "Photo Album", "Journal")

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(PetoraCorners.sheet),
        title = { Text("Add Pet Memory or Milestone") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    types.forEach { t ->
                        FilterChip(selected = entryType == t, onClick = { entryType = t }, shape = CircleShape, label = { Text(t) })
                    }
                }
                PetoraTextField(
                    value = title,
                    onValueChange = { title = it; titleError = null },
                    label = "Title *",
                    errorText = titleError,
                    isSuccess = title.isNotBlank()
                )
                PetoraTextField(value = content, onValueChange = { content = it }, label = "Story / Milestone Details", singleLine = false)
            }
        },
        confirmButton = {
            PetoraPrimaryButton(
                text = "Save Memory",
                onClick = {
                    if (title.isBlank()) {
                        titleError = "Title is required."
                        return@PetoraPrimaryButton
                    }
                    onSave(
                        PetJournal(
                            id = existing?.id ?: 0L,
                            petId = existing?.petId ?: defaultPetId,
                            title = title.trim(),
                            entryType = entryType,
                            content = content.trim(),
                            isFavorite = true
                        )
                    )
                }
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) { Text("Cancel") }
        }
    )
}

@Composable
fun PetoraProSubscriptionDialog(
    uiState: PetoraUiState,
    viewModel: PetoraViewModel,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val billingState by viewModel.billingState.collectAsState()
    val bannerMessage by viewModel.billingBannerMessage.collectAsState()

    val offers = when (val st = billingState) {
        is BillingStatusState.Connected -> st.offers
        else -> PetoraBillingManager.defaultCatalogCatalogDisplay
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(PetoraCorners.sheet),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Outlined.WorkspacePremium, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("Petora Pro Subscription", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)
            ) {
                Text(
                    text = "Everything Your Pet Needs, In One Place.",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Upgrade to Petora Pro for unlimited pet profiles, advanced vaccination & medication scheduling, unlimited document vault, expense analytics, custom palettes, and report exports.",
                    style = MaterialTheme.typography.bodySmall
                )

                if (!bannerMessage.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(PetoraCorners.input),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = bannerMessage!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                offers.forEach { offer ->
                    PetoraCard(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        elevation = PetoraElevation.small
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(offer.title, style = MaterialTheme.typography.titleSmall)
                            StatusPill(
                                text = offer.formattedPrice,
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                        Text(offer.periodLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        Text(offer.description, style = MaterialTheme.typography.bodySmall)
                        PetoraPrimaryButton(
                            text = "Continue with Google Play",
                            onClick = {
                                if (activity != null) {
                                    viewModel.purchaseProPlan(activity, offer.productId)
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("purchase_btn_${offer.productId}")
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TextButton(onClick = { viewModel.restoreProPurchases() }) {
                        Text("Restore Purchases")
                    }
                    TextButton(
                        onClick = {
                            viewModel.billingManager.openPlayStoreSubscriptionManagement(
                                context,
                                uiState.preferences.activeSubscriptionSku
                            )
                        }
                    ) {
                        Text("Manage in Play Store")
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) { Text("Close") }
        }
    )
}

@Composable
fun CareGuideReaderDialog(
    article: CareGuideArticle,
    onDismiss: () -> Unit
) {
    val ext = LocalPetoraColors.current
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(PetoraCorners.sheet),
        title = { Text(article.title, style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatusPill(
                        text = article.category,
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    StatusPill(
                        text = "${article.readTimeMinutes} min read",
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                article.contentSections.forEach { (heading, body) ->
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(heading, style = MaterialTheme.typography.titleSmall)
                        Text(body, style = MaterialTheme.typography.bodyMedium)
                    }
                }

                Surface(
                    shape = RoundedCornerShape(PetoraCorners.card),
                    color = ext.dangerContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "When to Seek Immediate Veterinary Care",
                            style = MaterialTheme.typography.labelLarge,
                            color = ext.danger
                        )
                        Text(
                            text = article.safetyNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                VeterinaryDisclaimerBanner()

                Text(
                    text = "Reference: ${article.referenceSource}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            PetoraPrimaryButton(text = "Done Reading", onClick = onDismiss)
        }
    )
}

@Composable
fun ShareablePetIdCardDialog(
    pet: Pet,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(PetoraCorners.sheet),
        title = { Text("${pet.name}'s Shareable Pet ID Card") },
        text = {
            PetoraCard(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
                elevation = PetoraElevation.medium
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PetAvatar(pet = pet, size = 56.dp)
                    Column {
                        Text(pet.name, style = MaterialTheme.typography.headlineSmall)
                        Text("${pet.type} • ${pet.breed.ifBlank { "Companion" }}", style = MaterialTheme.typography.bodyMedium)
                    }
                }
                HorizontalDivider()
                Text("Age: ${PetoraFormatters.calculateAgeSummary(pet.dateOfBirthMillis)} • Weight: ${pet.weightKg} kg", style = MaterialTheme.typography.bodySmall)
                Text("Microchip #: ${pet.microchipNumber.ifBlank { "Not listed" }}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                Text("Allergies: ${pet.allergies.ifBlank { "None known" }}", style = MaterialTheme.typography.bodySmall)
                Text("Primary Vet: ${pet.veterinarianName} (${pet.veterinarianClinic}) ${pet.veterinarianPhone}", style = MaterialTheme.typography.bodySmall)
                Text("Emergency Contact: ${pet.emergencyContactName} ${pet.emergencyContactPhone}", style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            PetoraPrimaryButton(
                text = "Share Card",
                icon = Icons.Outlined.Share,
                onClick = {
                    val shareSummary = buildString {
                        appendLine("PETORA EMERGENCY & SITTER ID CARD")
                        appendLine("Pet Name: ${pet.name} (${pet.type} - ${pet.breed})")
                        appendLine("Weight: ${pet.weightKg} kg | Gender: ${pet.gender}")
                        appendLine("Microchip #: ${pet.microchipNumber.ifBlank { "N/A" }}")
                        appendLine("Allergies: ${pet.allergies.ifBlank { "None" }}")
                        appendLine("Medical Conditions: ${pet.medicalConditions.ifBlank { "None" }}")
                        appendLine("Food Preferences: ${pet.foodPreferences.ifBlank { "Standard schedule" }}")
                        appendLine("Primary Vet: ${pet.veterinarianName} (${pet.veterinarianClinic}) ${pet.veterinarianPhone}")
                        appendLine("Emergency Contact: ${pet.emergencyContactName} ${pet.emergencyContactPhone}")
                    }
                    PetoraStorageManager.shareTextOrReport(context, "${pet.name}_Petora_ID_Card", shareSummary)
                }
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) { Text("Close") }
        }
    )
}

@Composable
fun BackupRestoreDialog(
    initialJson: String,
    viewModel: PetoraViewModel,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var jsonContent by remember(initialJson) { mutableStateOf(initialJson) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(PetoraCorners.sheet),
        title = { Text("Local Offline Backup & Restore") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)
            ) {
                Text(
                    text = "Export your complete Petora database to a JSON file or paste a previously exported JSON payload below to restore all pets and records.",
                    style = MaterialTheme.typography.bodySmall
                )
                OutlinedTextField(
                    value = jsonContent,
                    onValueChange = { jsonContent = it },
                    label = { Text("Petora Backup JSON Payload") },
                    maxLines = 10,
                    shape = RoundedCornerShape(PetoraCorners.input),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                )
                PetoraSecondaryButton(
                    text = "Export Backup JSON File",
                    icon = Icons.Outlined.IosShare,
                    onClick = { viewModel.exportFullBackupToShare(context) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            PetoraPrimaryButton(
                text = "Restore From JSON",
                onClick = { viewModel.restoreBackupFromJsonString(jsonContent) },
                modifier = Modifier.testTag("restore_backup_confirm_btn")
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) { Text("Close") }
        }
    )
}
