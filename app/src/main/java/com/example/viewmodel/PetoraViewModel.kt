package com.example.viewmodel

import android.app.Activity
import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.billing.BillingStatusState
import com.example.billing.PetoraBillingManager
import com.example.data.*
import com.example.util.PetoraFormatters
import com.example.util.PetoraNotificationScheduler
import com.example.util.PetoraStorageManager
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

enum class MainNavSection(val route: String, val label: String) {
    HOME("home", "Home"),
    MY_PETS("my_pets", "My Pets"),
    CARE("care", "Care"),
    CALENDAR("calendar", "Calendar"),
    PROFILE("profile", "Profile")
}

enum class CareSubTab(val title: String) {
    HEALTH("Health"),
    VACCINES("Vaccines"),
    MEDS("Meds"),
    FEEDING("Feeding"),
    GROOMING("Grooming"),
    VET_VISITS("Vet Visits"),
    ACTIVITIES("Activity"),
    TRAINING("Training"),
    EXPENSES("Expenses"),
    DOCUMENTS("Vault"),
    SHOPPING("Shopping"),
    GUIDES("Guides"),
    JOURNALS("Journals")
}

sealed class ActiveDialog {
    data object None : ActiveDialog()
    data class AddOrEditPet(val existingPet: Pet? = null) : ActiveDialog()
    data class AddHealthRecord(val petId: Long?) : ActiveDialog()
    data class AddVaccination(val petId: Long?, val existing: VaccinationRecord? = null) : ActiveDialog()
    data class AddMedication(val petId: Long?, val existing: Medication? = null) : ActiveDialog()
    data class AddFeedingSchedule(val petId: Long?, val existing: FeedingSchedule? = null) : ActiveDialog()
    data class LogWaterOrMeal(val petId: Long, val schedule: FeedingSchedule? = null) : ActiveDialog()
    data class AddGrooming(val petId: Long?, val existing: GroomingRecord? = null) : ActiveDialog()
    data class AddAppointment(val petId: Long?, val existing: Appointment? = null) : ActiveDialog()
    data class AddActivity(val petId: Long?) : ActiveDialog()
    data class AddTrainingGoal(val petId: Long?, val existing: TrainingGoal? = null) : ActiveDialog()
    data class LogTrainingSession(val goal: TrainingGoal) : ActiveDialog()
    data class AddExpense(val petId: Long?, val existing: Expense? = null) : ActiveDialog()
    data class AddDocument(val petId: Long?, val existing: PetDocument? = null) : ActiveDialog()
    data class AddReminder(val petId: Long?, val existing: Reminder? = null) : ActiveDialog()
    data class AddShoppingItem(val petId: Long?, val existing: ShoppingItem? = null) : ActiveDialog()
    data class AddJournalEntry(val petId: Long?, val existing: PetJournal? = null) : ActiveDialog()
    data object PetoraProSheet : ActiveDialog()
    data class ReadCareGuide(val article: CareGuideArticle) : ActiveDialog()
    data class ShareablePetCard(val pet: Pet) : ActiveDialog()
    data class BackupRestoreModal(val initialJson: String = "") : ActiveDialog()
}

data class PetoraUiState(
    val isInitialized: Boolean = false,
    val currentSection: MainNavSection = MainNavSection.HOME,
    val currentCareTab: CareSubTab = CareSubTab.HEALTH,
    val activeDialog: ActiveDialog = ActiveDialog.None,
    val isAppLocked: Boolean = false,
    val snackbarMessage: String? = null,
    val activePets: List<Pet> = emptyList(),
    val allPetsIncludingArchived: List<Pet> = emptyList(),
    val selectedPet: Pet? = null,
    val healthRecords: List<HealthRecord> = emptyList(),
    val vaccinations: List<VaccinationRecord> = emptyList(),
    val medications: List<Medication> = emptyList(),
    val medicationSchedules: List<MedicationSchedule> = emptyList(),
    val medicationHistory: List<MedicationHistory> = emptyList(),
    val feedingSchedules: List<FeedingSchedule> = emptyList(),
    val feedingHistory: List<FeedingHistory> = emptyList(),
    val groomingRecords: List<GroomingRecord> = emptyList(),
    val appointments: List<Appointment> = emptyList(),
    val activities: List<ActivityRecord> = emptyList(),
    val trainingGoals: List<TrainingGoal> = emptyList(),
    val trainingSessions: List<TrainingSession> = emptyList(),
    val expenses: List<Expense> = emptyList(),
    val documents: List<PetDocument> = emptyList(),
    val reminders: List<Reminder> = emptyList(),
    val shoppingItems: List<ShoppingItem> = emptyList(),
    val journals: List<PetJournal> = emptyList(),
    val guideBookmarks: Map<String, CareGuideBookmark> = emptyMap(),
    val preferences: UserPreferences = UserPreferences()
)

class PetoraViewModel(
    application: Application,
    val repository: PetoraRepository
) : AndroidViewModel(application) {

    private val _currentSection = MutableStateFlow(MainNavSection.HOME)
    private val _currentCareTab = MutableStateFlow(CareSubTab.HEALTH)
    private val _activeDialog = MutableStateFlow<ActiveDialog>(ActiveDialog.None)
    private val _isAppLocked = MutableStateFlow(false)
    private val _snackbarMessage = MutableStateFlow<String?>(null)
    private val _isInitialized = MutableStateFlow(false)

    val billingManager = PetoraBillingManager(
        context = application.applicationContext,
        scope = viewModelScope,
        onEntitlementVerified = { isActivePro, sku, token ->
            viewModelScope.launch {
                val prefs = repository.getUserPreferencesOnce()
                repository.saveUserPreferences(
                    prefs.copy(
                        isProSubscriber = isActivePro,
                        activeSubscriptionSku = sku,
                        subscriptionPurchaseToken = token
                    )
                )
            }
        }
    )

    val billingState: StateFlow<BillingStatusState> = billingManager.billingState
    val billingBannerMessage: StateFlow<String?> = billingManager.statusBannerMessage

    private val _uiState = MutableStateFlow(PetoraUiState())
    val uiState: StateFlow<PetoraUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureInitialized()
            val prefs = repository.getUserPreferencesOnce()
            if (prefs.appLockEnabled && prefs.appLockPin.isNotBlank()) {
                _isAppLocked.value = true
            }
            _isInitialized.value = true
            _uiState.update { it.copy(isInitialized = true) }
            billingManager.startConnection()
        }

        // Reactive collection of all repository streams into _uiState
        viewModelScope.launch {
            repository.activePets.collect { active ->
                val currentPrefs = _uiState.value.preferences
                val selected = active.firstOrNull { it.id == currentPrefs.selectedPetId } ?: active.firstOrNull()
                _uiState.update { it.copy(activePets = active, selectedPet = selected) }
            }
        }
        viewModelScope.launch {
            repository.allPets.collect { all ->
                _uiState.update { it.copy(allPetsIncludingArchived = all) }
            }
        }
        viewModelScope.launch {
            repository.userPreferences.filterNotNull().collect { prefs ->
                val active = _uiState.value.activePets
                val selected = active.firstOrNull { it.id == prefs.selectedPetId } ?: active.firstOrNull()
                _uiState.update { it.copy(preferences = prefs, selectedPet = selected) }
            }
        }
        viewModelScope.launch {
            repository.allHealthRecords.collect { list -> _uiState.update { it.copy(healthRecords = list) } }
        }
        viewModelScope.launch {
            repository.allVaccinations.collect { list -> _uiState.update { it.copy(vaccinations = list) } }
        }
        viewModelScope.launch {
            repository.allMedications.collect { list -> _uiState.update { it.copy(medications = list) } }
        }
        viewModelScope.launch {
            repository.allMedicationSchedules.collect { list -> _uiState.update { it.copy(medicationSchedules = list) } }
        }
        viewModelScope.launch {
            repository.allMedicationHistory.collect { list -> _uiState.update { it.copy(medicationHistory = list) } }
        }
        viewModelScope.launch {
            repository.allFeedingSchedules.collect { list -> _uiState.update { it.copy(feedingSchedules = list) } }
        }
        viewModelScope.launch {
            repository.allFeedingHistory.collect { list -> _uiState.update { it.copy(feedingHistory = list) } }
        }
        viewModelScope.launch {
            repository.allGroomingRecords.collect { list -> _uiState.update { it.copy(groomingRecords = list) } }
        }
        viewModelScope.launch {
            repository.allAppointments.collect { list -> _uiState.update { it.copy(appointments = list) } }
        }
        viewModelScope.launch {
            repository.allActivities.collect { list -> _uiState.update { it.copy(activities = list) } }
        }
        viewModelScope.launch {
            repository.allTrainingGoals.collect { list -> _uiState.update { it.copy(trainingGoals = list) } }
        }
        viewModelScope.launch {
            repository.allTrainingSessions.collect { list -> _uiState.update { it.copy(trainingSessions = list) } }
        }
        viewModelScope.launch {
            repository.allExpenses.collect { list -> _uiState.update { it.copy(expenses = list) } }
        }
        viewModelScope.launch {
            repository.allDocuments.collect { list -> _uiState.update { it.copy(documents = list) } }
        }
        viewModelScope.launch {
            repository.allReminders.collect { list -> _uiState.update { it.copy(reminders = list) } }
        }
        viewModelScope.launch {
            repository.allShoppingItems.collect { list -> _uiState.update { it.copy(shoppingItems = list) } }
        }
        viewModelScope.launch {
            repository.allJournals.collect { list -> _uiState.update { it.copy(journals = list) } }
        }
        viewModelScope.launch {
            repository.guideBookmarks.collect { list ->
                _uiState.update { it.copy(guideBookmarks = list.associateBy { b -> b.guideId }) }
            }
        }
        viewModelScope.launch {
            combine(
                _currentSection,
                _currentCareTab,
                _activeDialog,
                _isAppLocked,
                _snackbarMessage
            ) { section, careTab, dialog, locked, msg ->
                 Tuple5(section, careTab, dialog, locked, msg)
            }.collect { (section, careTab, dialog, locked, msg) ->
                _uiState.update {
                    it.copy(
                        isInitialized = _isInitialized.value,
                        currentSection = section,
                        currentCareTab = careTab,
                        activeDialog = dialog,
                        isAppLocked = locked,
                        snackbarMessage = msg
                    )
                }
            }
        }
    }

    private data class Tuple5<A, B, C, D, E>(val a: A, val b: B, val c: C, val d: D, val e: E)

    // Navigation & UI state controls
    fun navigateToSection(section: MainNavSection) {
        _currentSection.value = section
    }

    fun navigateToCareSubTab(tab: CareSubTab) {
        _currentCareTab.value = tab
        _currentSection.value = MainNavSection.CARE
    }

    fun openDialog(dialog: ActiveDialog) {
        if (dialog is ActiveDialog.AddOrEditPet && dialog.existingPet == null) {
            val activeCount = _uiState.value.activePets.size
            val isPro = _uiState.value.preferences.isProSubscriber
            if (!isPro && activeCount >= 2) {
                _snackbarMessage.value = "Free plan supports up to 2 active pet profiles. Upgrade to Petora Pro for unlimited pets!"
                _activeDialog.value = ActiveDialog.PetoraProSheet
                return
            }
        }
        _activeDialog.value = dialog
    }

    fun dismissDialog() {
        _activeDialog.value = ActiveDialog.None
    }

    fun showMessage(msg: String) {
        _snackbarMessage.value = msg
    }

    fun clearMessage() {
        _snackbarMessage.value = null
    }

    fun unlockAppWithPin(enteredPin: String): Boolean {
        val actualPin = _uiState.value.preferences.appLockPin
        return if (enteredPin == actualPin) {
            _isAppLocked.value = false
            true
        } else {
            _snackbarMessage.value = "Incorrect PIN code."
            false
        }
    }

    fun selectPet(petId: Long) {
        viewModelScope.launch {
            val prefs = repository.getUserPreferencesOnce()
            repository.saveUserPreferences(prefs.copy(selectedPetId = petId))
        }
    }

    // Pet CRUD with Free Tier limit check (2 pets max on Free)
    fun saveOrUpdatePet(pet: Pet) {
        viewModelScope.launch {
            val isNew = pet.id == 0L
            if (isNew) {
                val activeCount = repository.getActivePetCount()
                val prefs = repository.getUserPreferencesOnce()
                if (!prefs.isProSubscriber && activeCount >= 2) {
                    _snackbarMessage.value = "Petora Free includes up to 2 pet profiles. Upgrade to Petora Pro for more pets."
                    _activeDialog.value = ActiveDialog.PetoraProSheet
                    return@launch
                }
            }
            val id = repository.savePet(pet)
            val prefs = repository.getUserPreferencesOnce()
            if (prefs.selectedPetId == null || isNew) {
                repository.saveUserPreferences(prefs.copy(selectedPetId = id))
            }
            _activeDialog.value = ActiveDialog.None
            _snackbarMessage.value = if (isNew) "${pet.name}'s profile created!" else "${pet.name}'s profile updated!"
        }
    }

    fun toggleArchivePet(pet: Pet) {
        viewModelScope.launch {
            repository.updatePet(pet.copy(isArchived = !pet.isArchived))
            _snackbarMessage.value = if (!pet.isArchived) "${pet.name} archived." else "${pet.name} restored to active pets."
        }
    }

    fun deletePetProfile(petId: Long, petName: String) {
        viewModelScope.launch {
            repository.deletePet(petId)
            _snackbarMessage.value = "$petName's profile and records were deleted."
        }
    }

    // Health Records
    fun saveHealthRecord(record: HealthRecord) {
        viewModelScope.launch {
            repository.saveHealthRecord(record)
            // If weight is recorded, also update the pet's current weight
            if (record.weightKg != null && record.weightKg > 0.0) {
                val pet = _uiState.value.allPetsIncludingArchived.firstOrNull { it.id == record.petId }
                if (pet != null) {
                    repository.updatePet(pet.copy(weightKg = record.weightKg))
                }
            }
            // If cost > 0, optionally record in expenses automatically
            if (record.cost > 0.0) {
                repository.saveExpense(
                    Expense(
                        petId = record.petId,
                        title = "Health: ${record.title}",
                        category = "Veterinary visits",
                        amount = record.cost,
                        dateMillis = record.dateMillis,
                        paymentMethod = "Clinic",
                        notes = record.clinicName
                    )
                )
            }
            _activeDialog.value = ActiveDialog.None
            _snackbarMessage.value = "Health record saved."
        }
    }

    fun deleteHealthRecord(record: HealthRecord) {
        viewModelScope.launch {
            repository.deleteHealthRecord(record)
            _snackbarMessage.value = "Health record removed."
        }
    }

    // Vaccinations
    fun saveVaccination(record: VaccinationRecord) {
        viewModelScope.launch {
            val savedId = repository.saveVaccination(record)
            if (record.cost > 0.0 && record.id == 0L) {
                repository.saveExpense(
                    Expense(
                        petId = record.petId,
                        title = "Vaccine: ${record.vaccineName}",
                        category = "Vaccination",
                        amount = record.cost,
                        dateMillis = record.dateAdministeredMillis,
                        paymentMethod = "Clinic",
                        notes = record.clinic
                    )
                )
            }
            if (record.nextDueDateMillis != null && _uiState.value.preferences.notificationsEnabled) {
                PetoraNotificationScheduler.scheduleReminderWork(
                    context = getApplication(),
                    uniqueWorkKey = "vaccine_$savedId",
                    title = "Vaccination Due: ${record.vaccineName}",
                    message = "Scheduled vaccination due on ${PetoraFormatters.formatDate(record.nextDueDateMillis)}",
                    triggerAtMillis = record.nextDueDateMillis,
                    notificationId = (2000 + savedId).toInt()
                )
            }
            _activeDialog.value = ActiveDialog.None
            _snackbarMessage.value = "Vaccination record saved."
        }
    }

    fun deleteVaccination(record: VaccinationRecord) {
        viewModelScope.launch {
            repository.deleteVaccination(record)
            PetoraNotificationScheduler.cancelReminderWork(getApplication(), "vaccine_${record.id}")
            _snackbarMessage.value = "Vaccination record deleted."
        }
    }

    // Medications (never auto-claims a dose was given unless user explicitly confirms)
    fun saveMedication(medication: Medication) {
        viewModelScope.launch {
            val id = repository.saveMedication(medication)
            if (medication.isActive && _uiState.value.preferences.medicationNotifications) {
                val cal = java.util.Calendar.getInstance().apply {
                    set(java.util.Calendar.HOUR_OF_DAY, medication.reminderTimeHour)
                    set(java.util.Calendar.MINUTE, medication.reminderTimeMinute)
                    set(java.util.Calendar.SECOND, 0)
                    if (timeInMillis <= System.currentTimeMillis()) {
                        add(java.util.Calendar.DAY_OF_YEAR, 1)
                    }
                }
                PetoraNotificationScheduler.scheduleReminderWork(
                    context = getApplication(),
                    uniqueWorkKey = "med_$id",
                    title = "Medication Reminder: ${medication.medicationName}",
                    message = "Prescribed dosage: ${medication.dosageAsPrescribed}. Tap to confirm once given.",
                    triggerAtMillis = cal.timeInMillis,
                    notificationId = (3000 + id).toInt()
                )
            }
            _activeDialog.value = ActiveDialog.None
            _snackbarMessage.value = "Medication schedule saved."
        }
    }

    fun recordMedicationDoseStatus(medication: Medication, status: String, notes: String = "") {
        viewModelScope.launch {
            repository.logMedicationDose(
                MedicationHistory(
                    medicationId = medication.id,
                    petId = medication.petId,
                    medicationNameSnapshot = medication.medicationName,
                    scheduledOrRecordedMillis = System.currentTimeMillis(),
                    status = status, // GIVEN or MISSED
                    notes = notes
                )
            )
            _snackbarMessage.value = if (status == "GIVEN") {
                "Confirmed: ${medication.medicationName} marked as GIVEN."
            } else {
                "Logged missed dose for ${medication.medicationName}."
            }
        }
    }

    fun toggleMedicationActive(medication: Medication) {
        viewModelScope.launch {
            repository.updateMedication(medication.copy(isActive = !medication.isActive))
        }
    }

    fun deleteMedication(medication: Medication) {
        viewModelScope.launch {
            repository.deleteMedication(medication)
            PetoraNotificationScheduler.cancelReminderWork(getApplication(), "med_${medication.id}")
            _snackbarMessage.value = "Medication removed."
        }
    }

    // Feeding & Hydration
    fun saveFeedingSchedule(schedule: FeedingSchedule) {
        viewModelScope.launch {
            val id = repository.saveFeedingSchedule(schedule)
            if (schedule.reminderEnabled && _uiState.value.preferences.feedingNotifications) {
                val cal = java.util.Calendar.getInstance().apply {
                    set(java.util.Calendar.HOUR_OF_DAY, schedule.timeHour)
                    set(java.util.Calendar.MINUTE, schedule.timeMinute)
                    set(java.util.Calendar.SECOND, 0)
                    if (timeInMillis <= System.currentTimeMillis()) {
                        add(java.util.Calendar.DAY_OF_YEAR, 1)
                    }
                }
                PetoraNotificationScheduler.scheduleReminderWork(
                    context = getApplication(),
                    uniqueWorkKey = "feed_$id",
                    title = "${schedule.mealType}: ${schedule.foodName}",
                    message = "Portion: ${schedule.portionAmount}",
                    triggerAtMillis = cal.timeInMillis,
                    notificationId = (4000 + id).toInt()
                )
            }
            _activeDialog.value = ActiveDialog.None
            _snackbarMessage.value = "Feeding schedule saved."
        }
    }

    fun deleteFeedingSchedule(schedule: FeedingSchedule) {
        viewModelScope.launch {
            repository.deleteFeedingSchedule(schedule)
            PetoraNotificationScheduler.cancelReminderWork(getApplication(), "feed_${schedule.id}")
            _snackbarMessage.value = "Feeding schedule deleted."
        }
    }

    fun markMealOrWaterCompleted(
        petId: Long,
        scheduleId: Long? = null,
        mealType: String,
        foodConsumed: String,
        portionConsumed: String,
        waterIntakeMl: Int,
        notes: String = ""
    ) {
        viewModelScope.launch {
            repository.logFeedingHistory(
                FeedingHistory(
                    petId = petId,
                    scheduleId = scheduleId,
                    mealType = mealType,
                    foodConsumed = foodConsumed,
                    portionConsumed = portionConsumed,
                    waterIntakeMl = waterIntakeMl,
                    timestampMillis = System.currentTimeMillis(),
                    notes = notes
                )
            )
            _activeDialog.value = ActiveDialog.None
            _snackbarMessage.value = "Meal & water intake logged!"
        }
    }

    // Grooming
    fun saveGroomingRecord(record: GroomingRecord) {
        viewModelScope.launch {
            val id = repository.saveGroomingRecord(record)
            if (record.cost > 0.0 && record.id == 0L) {
                repository.saveExpense(
                    Expense(
                        petId = record.petId,
                        title = "Grooming: ${record.activityType}",
                        category = "Grooming",
                        amount = record.cost,
                        dateMillis = record.lastGroomingDateMillis,
                        paymentMethod = "Salon/Card",
                        notes = record.groomerOrSalon
                    )
                )
            }
            if (record.reminderEnabled && record.nextGroomingDateMillis != null) {
                PetoraNotificationScheduler.scheduleReminderWork(
                    context = getApplication(),
                    uniqueWorkKey = "groom_$id",
                    title = "Grooming Reminder: ${record.activityType}",
                    message = "Next session scheduled for ${PetoraFormatters.formatDate(record.nextGroomingDateMillis)}",
                    triggerAtMillis = record.nextGroomingDateMillis,
                    notificationId = (5000 + id).toInt()
                )
            }
            _activeDialog.value = ActiveDialog.None
            _snackbarMessage.value = "Grooming record saved."
        }
    }

    fun completeGroomingTodayAndRollNext(record: GroomingRecord) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val nextMillis = now + (record.frequencyDays.coerceAtLeast(1) * 24L * 60 * 60 * 1000L)
            repository.updateGroomingRecord(
                record.copy(
                    lastGroomingDateMillis = now,
                    nextGroomingDateMillis = nextMillis
                )
            )
            _snackbarMessage.value = "${record.activityType} completed today! Next scheduled in ${record.frequencyDays} days."
        }
    }

    fun deleteGroomingRecord(record: GroomingRecord) {
        viewModelScope.launch {
            repository.deleteGroomingRecord(record)
            _snackbarMessage.value = "Grooming record deleted."
        }
    }

    // Veterinary Appointments
    fun saveAppointment(appointment: Appointment) {
        viewModelScope.launch {
            val id = repository.saveAppointment(appointment)
            if (appointment.status == "UPCOMING" && _uiState.value.preferences.appointmentNotifications) {
                PetoraNotificationScheduler.scheduleReminderWork(
                    context = getApplication(),
                    uniqueWorkKey = "appt_$id",
                    title = "Vet Appointment: ${appointment.purpose}",
                    message = "At ${appointment.clinicName} (${PetoraFormatters.formatDateTime(appointment.dateTimeMillis)})",
                    triggerAtMillis = appointment.dateTimeMillis,
                    notificationId = (6000 + id).toInt()
                )
            }
            _activeDialog.value = ActiveDialog.None
            _snackbarMessage.value = "Appointment saved."
        }
    }

    fun updateAppointmentStatus(appointment: Appointment, newStatus: String) {
        viewModelScope.launch {
            repository.updateAppointment(appointment.copy(status = newStatus))
            if (newStatus == "COMPLETED" && appointment.cost > 0.0) {
                repository.saveExpense(
                    Expense(
                        petId = appointment.petId,
                        title = "Vet Visit: ${appointment.purpose}",
                        category = "Veterinary visits",
                        amount = appointment.cost,
                        dateMillis = System.currentTimeMillis(),
                        paymentMethod = "Clinic",
                        notes = appointment.clinicName
                    )
                )
            }
            _snackbarMessage.value = "Appointment marked as $newStatus."
        }
    }

    fun deleteAppointment(appointment: Appointment) {
        viewModelScope.launch {
            repository.deleteAppointment(appointment)
            PetoraNotificationScheduler.cancelReminderWork(getApplication(), "appt_${appointment.id}")
            _snackbarMessage.value = "Appointment removed."
        }
    }

    // Activities
    fun saveActivityRecord(record: ActivityRecord) {
        viewModelScope.launch {
            repository.saveActivityRecord(record)
            if (record.expenseAmount > 0.0) {
                repository.saveExpense(
                    Expense(
                        petId = record.petId,
                        title = "Activity: ${record.activityType}",
                        category = "Other",
                        amount = record.expenseAmount,
                        dateMillis = record.dateMillis,
                        notes = record.notes
                    )
                )
            }
            _activeDialog.value = ActiveDialog.None
            _snackbarMessage.value = "${record.activityType} logged (${record.durationMinutes} min)!"
        }
    }

    fun deleteActivityRecord(record: ActivityRecord) {
        viewModelScope.launch {
            repository.deleteActivityRecord(record)
            _snackbarMessage.value = "Activity record deleted."
        }
    }

    // Training
    fun saveTrainingGoal(goal: TrainingGoal) {
        viewModelScope.launch {
            repository.saveTrainingGoal(goal)
            _activeDialog.value = ActiveDialog.None
            _snackbarMessage.value = "Training goal '${goal.commandOrSkill}' saved."
        }
    }

    fun logTrainingSession(goal: TrainingGoal, durationMinutes: Int, rating: Int, rewardUsed: String, notes: String) {
        viewModelScope.launch {
            repository.logTrainingSessionAndAdvanceGoal(goal, durationMinutes, rating, rewardUsed, notes)
            _activeDialog.value = ActiveDialog.None
            _snackbarMessage.value = "Training session recorded for '${goal.commandOrSkill}'!"
        }
    }

    fun deleteTrainingGoal(goal: TrainingGoal) {
        viewModelScope.launch {
            repository.deleteTrainingGoal(goal)
            _snackbarMessage.value = "Training goal deleted."
        }
    }

    // Expenses
    fun saveExpense(expense: Expense) {
        viewModelScope.launch {
            repository.saveExpense(expense)
            _activeDialog.value = ActiveDialog.None
            _snackbarMessage.value = "Expense recorded."
        }
    }

    fun deleteExpense(expense: Expense) {
        viewModelScope.launch {
            repository.deleteExpense(expense)
            _snackbarMessage.value = "Expense deleted."
        }
    }

    // Document Vault (Free plan up to 5 documents; Pro unlimited)
    fun saveDocument(doc: PetDocument) {
        viewModelScope.launch {
            val isNew = doc.id == 0L
            val currentDocsCount = _uiState.value.documents.size
            val isPro = _uiState.value.preferences.isProSubscriber
            if (isNew && !isPro && currentDocsCount >= 5) {
                _snackbarMessage.value = "Free plan includes up to 5 documents in the Vault. Upgrade to Petora Pro for unlimited document storage."
                _activeDialog.value = ActiveDialog.PetoraProSheet
                return@launch
            }
            repository.saveDocument(doc)
            _activeDialog.value = ActiveDialog.None
            _snackbarMessage.value = "Document saved to private Vault."
        }
    }

    fun deleteDocument(doc: PetDocument) {
        viewModelScope.launch {
            repository.deleteDocument(doc)
            _snackbarMessage.value = "Document removed from Vault."
        }
    }

    // Reminders & Calendar
    fun saveReminder(reminder: Reminder) {
        viewModelScope.launch {
            val id = repository.saveReminder(reminder)
            if (!reminder.isCompleted && _uiState.value.preferences.notificationsEnabled) {
                PetoraNotificationScheduler.scheduleReminderWork(
                    context = getApplication(),
                    uniqueWorkKey = "rem_$id",
                    title = "Petora Reminder: ${reminder.title}",
                    message = "${reminder.category} • ${reminder.notes.ifBlank { "Tap to view checklist" }}",
                    triggerAtMillis = reminder.scheduledDateTimeMillis,
                    notificationId = (7000 + id).toInt()
                )
            }
            _activeDialog.value = ActiveDialog.None
            _snackbarMessage.value = "Reminder scheduled."
        }
    }

    fun toggleReminderCompleted(reminder: Reminder) {
        viewModelScope.launch {
            val nowCompleted = !reminder.isCompleted
            repository.updateReminder(
                reminder.copy(
                    isCompleted = nowCompleted,
                    completedAtMillis = if (nowCompleted) System.currentTimeMillis() else null
                )
            )
            // If recurring and completed, automatically create next occurrence
            if (nowCompleted && reminder.recurrence != "NONE") {
                val dayMs = 24L * 60 * 60 * 1000L
                val nextTime = when (reminder.recurrence) {
                    "DAILY" -> reminder.scheduledDateTimeMillis + dayMs
                    "WEEKLY" -> reminder.scheduledDateTimeMillis + (7 * dayMs)
                    "MONTHLY" -> reminder.scheduledDateTimeMillis + (30 * dayMs)
                    else -> null
                }
                if (nextTime != null) {
                    repository.saveReminder(
                        reminder.copy(
                            id = 0,
                            scheduledDateTimeMillis = nextTime,
                            isCompleted = false,
                            completedAtMillis = null
                        )
                    )
                }
            }
        }
    }

    fun deleteReminder(reminder: Reminder) {
        viewModelScope.launch {
            repository.deleteReminder(reminder)
            PetoraNotificationScheduler.cancelReminderWork(getApplication(), "rem_${reminder.id}")
            _snackbarMessage.value = "Reminder deleted."
        }
    }

    // Shopping List
    fun saveShoppingItem(item: ShoppingItem) {
        viewModelScope.launch {
            repository.saveShoppingItem(item)
            _activeDialog.value = ActiveDialog.None
            _snackbarMessage.value = "Shopping item saved."
        }
    }

    fun toggleShoppingItemPurchased(item: ShoppingItem) {
        viewModelScope.launch {
            val nowPurchased = !item.isPurchased
            repository.updateShoppingItem(
                item.copy(
                    isPurchased = nowPurchased,
                    purchasedAtMillis = if (nowPurchased) System.currentTimeMillis() else null
                )
            )
        }
    }

    fun moveShoppingItemToExpense(item: ShoppingItem) {
        viewModelScope.launch {
            repository.moveShoppingItemToExpense(item)
            _snackbarMessage.value = "'${item.productName}' moved to Expense Records!"
        }
    }

    fun deleteShoppingItem(item: ShoppingItem) {
        viewModelScope.launch {
            repository.deleteShoppingItem(item)
            _snackbarMessage.value = "Shopping item deleted."
        }
    }

    // Pet Journals & Milestones
    fun saveJournalEntry(journal: PetJournal) {
        viewModelScope.launch {
            repository.saveJournal(journal)
            _activeDialog.value = ActiveDialog.None
            _snackbarMessage.value = "Memory saved to Pet Journal."
        }
    }

    fun toggleJournalFavorite(journal: PetJournal) {
        viewModelScope.launch {
            repository.updateJournal(journal.copy(isFavorite = !journal.isFavorite))
        }
    }

    fun deleteJournalEntry(journal: PetJournal) {
        viewModelScope.launch {
            repository.deleteJournal(journal)
            _snackbarMessage.value = "Journal entry deleted."
        }
    }

    // Care Guides Bookmarks & Reading History
    fun markGuideRead(article: CareGuideArticle) {
        viewModelScope.launch {
            val existing = _uiState.value.guideBookmarks[article.id] ?: CareGuideBookmark(guideId = article.id)
            repository.upsertGuideBookmark(existing.copy(lastReadMillis = System.currentTimeMillis()))
            _activeDialog.value = ActiveDialog.ReadCareGuide(article)
        }
    }

    fun toggleGuideBookmark(guideId: String) {
        viewModelScope.launch {
            val existing = _uiState.value.guideBookmarks[guideId] ?: CareGuideBookmark(guideId = guideId)
            repository.upsertGuideBookmark(existing.copy(isBookmarked = !existing.isBookmarked))
        }
    }

    fun toggleGuideFavorite(guideId: String) {
        viewModelScope.launch {
            val existing = _uiState.value.guideBookmarks[guideId] ?: CareGuideBookmark(guideId = guideId)
            repository.upsertGuideBookmark(existing.copy(isFavorite = !existing.isFavorite))
        }
    }

    // User Preferences & Settings
    fun updatePreferences(transform: (UserPreferences) -> UserPreferences) {
        viewModelScope.launch {
            val current = repository.getUserPreferencesOnce()
            repository.saveUserPreferences(transform(current))
        }
    }

    // Backup & Restore & Export
    fun openBackupModal() {
        viewModelScope.launch {
            val json = repository.exportFullBackupJson()
            _activeDialog.value = ActiveDialog.BackupRestoreModal(initialJson = json)
        }
    }

    fun exportFullBackupToShare(context: Context) {
        viewModelScope.launch {
            val json = repository.exportFullBackupJson()
            PetoraStorageManager.shareTextOrReport(
                context = context,
                title = "Petora_Full_Backup_JSON",
                content = json
            )
        }
    }

    fun restoreBackupFromJsonString(json: String) {
        viewModelScope.launch {
            val ok = repository.restoreFromBackupJson(json)
            if (ok) {
                _activeDialog.value = ActiveDialog.None
                _snackbarMessage.value = "Backup successfully restored!"
            } else {
                _snackbarMessage.value = "Invalid backup JSON format. No records were modified."
            }
        }
    }

    fun exportPetComprehensiveReport(context: Context, pet: Pet) {
        val state = _uiState.value
        val cur = state.preferences.currencySymbol
        val petHealth = state.healthRecords.filter { it.petId == pet.id }
        val petVaccines = state.vaccinations.filter { it.petId == pet.id }
        val petMeds = state.medications.filter { it.petId == pet.id }
        val petExpenses = state.expenses.filter { it.petId == pet.id }
        val totalSpent = petExpenses.sumOf { it.amount }

        val report = buildString {
            appendLine("==========================================")
            appendLine("PETORA COMPREHENSIVE PET CARE REPORT")
            appendLine("Everything Your Pet Needs, In One Place.")
            appendLine("==========================================")
            appendLine("Pet Name: ${pet.name}")
            appendLine("Species / Breed: ${pet.type} • ${pet.breed.ifBlank { "Mixed/Standard" }}")
            appendLine("Gender: ${pet.gender} | Neutered/Spayed: ${if (pet.isNeuteredSpayed) "Yes" else "No"}")
            appendLine("Age: ${PetoraFormatters.calculateAgeSummary(pet.dateOfBirthMillis)} (DOB: ${PetoraFormatters.formatDate(pet.dateOfBirthMillis)})")
            appendLine("Current Weight: ${pet.weightKg} kg | Color: ${pet.color}")
            appendLine("Microchip #: ${pet.microchipNumber.ifBlank { "N/A" }} | ID #: ${pet.identificationNumber.ifBlank { "N/A" }}")
            appendLine("Allergies: ${pet.allergies.ifBlank { "None recorded" }}")
            appendLine("Medical Conditions: ${pet.medicalConditions.ifBlank { "None recorded" }}")
            appendLine("Primary Vet: ${pet.veterinarianName} (${pet.veterinarianClinic}) ${pet.veterinarianPhone}")
            appendLine("Emergency Contact: ${pet.emergencyContactName} ${pet.emergencyContactPhone}")
            appendLine()
            appendLine("--- VACCINATIONS (${petVaccines.size}) ---")
            petVaccines.forEach { v ->
                appendLine("• ${v.vaccineName} | Given: ${PetoraFormatters.formatDate(v.dateAdministeredMillis)} | Next Due: ${PetoraFormatters.formatDate(v.nextDueDateMillis)}")
            }
            appendLine()
            appendLine("--- ACTIVE & PAST MEDICATIONS (${petMeds.size}) ---")
            petMeds.forEach { m ->
                appendLine("• ${m.medicationName} (${m.dosageAsPrescribed}, ${m.frequency}) [${if (m.isActive) "Active" else "Completed"}]")
            }
            appendLine()
            appendLine("--- HEALTH RECORDS (${petHealth.size}) ---")
            petHealth.forEach { h ->
                appendLine("• [${PetoraFormatters.formatDate(h.dateMillis)}] ${h.recordType}: ${h.title} (${h.clinicName})")
            }
            appendLine()
            appendLine("--- EXPENSE SUMMARY ---")
            appendLine("Total Recorded Expenses for ${pet.name}: ${PetoraFormatters.formatCurrency(totalSpent, cur)} across ${petExpenses.size} transactions.")
        }

        PetoraStorageManager.shareTextOrReport(
            context = context,
            title = "${pet.name}_Petora_Health_Report",
            content = report
        )
    }

    fun signInWithAccount(email: String, password: String): Boolean {
        val cleanEmail = email.trim()
        if (cleanEmail.isBlank() || !cleanEmail.contains("@")) {
            _snackbarMessage.value = "Please enter a valid email address."
            return false
        }
        if (password.length < 6) {
            _snackbarMessage.value = "Password must be at least 6 characters."
            return false
        }
        val currentPrefs = _uiState.value.preferences
        val inputHash = com.example.util.PetoraLegalConfig.hashPasswordSha256(password)
        if (currentPrefs.accountPasswordHash.isNotBlank() &&
            currentPrefs.ownerEmail.equals(cleanEmail, ignoreCase = true) &&
            currentPrefs.accountPasswordHash != inputHash
        ) {
            _snackbarMessage.value = "Incorrect password for $cleanEmail."
            return false
        }

        viewModelScope.launch {
            val prefs = repository.getUserPreferencesOnce()
            repository.saveUserPreferences(
                prefs.copy(
                    ownerEmail = cleanEmail,
                    ownerName = if (prefs.ownerName == "Pet Parent" || prefs.ownerName.isBlank()) {
                        cleanEmail.substringBefore("@").replaceFirstChar { it.uppercase() }
                    } else {
                        prefs.ownerName
                    },
                    accountPasswordHash = if (prefs.accountPasswordHash.isBlank()) inputHash else prefs.accountPasswordHash,
                    isLoggedIn = true,
                    loginMode = "ACCOUNT",
                    acceptedTermsAndPrivacyAtMillis = System.currentTimeMillis()
                )
            )
            _snackbarMessage.value = "Signed in as $cleanEmail."
        }
        return true
    }

    fun createLocalAccount(name: String, email: String, password: String): Boolean {
        val cleanName = name.trim()
        val cleanEmail = email.trim()
        if (cleanName.isBlank()) {
            _snackbarMessage.value = "Please enter your name."
            return false
        }
        if (cleanEmail.isBlank() || !cleanEmail.contains("@")) {
            _snackbarMessage.value = "Please enter a valid email address."
            return false
        }
        if (password.length < 6) {
            _snackbarMessage.value = "Password must be at least 6 characters."
            return false
        }
        val hash = com.example.util.PetoraLegalConfig.hashPasswordSha256(password)
        viewModelScope.launch {
            val prefs = repository.getUserPreferencesOnce()
            repository.saveUserPreferences(
                prefs.copy(
                    ownerName = cleanName,
                    ownerEmail = cleanEmail,
                    accountPasswordHash = hash,
                    isLoggedIn = true,
                    loginMode = "ACCOUNT",
                    acceptedTermsAndPrivacyAtMillis = System.currentTimeMillis()
                )
            )
            _snackbarMessage.value = "Welcome to Petora, $cleanName!"
        }
        return true
    }

    fun completeGoogleSignIn(
        displayName: String?,
        email: String?,
        showWelcomeMessage: Boolean = true
    ) {
        viewModelScope.launch {
            val prefs = repository.getUserPreferencesOnce()
            val cleanEmail = email?.trim().orEmpty()
            val resolvedName = displayName?.trim()?.takeIf { it.isNotBlank() }
                ?: cleanEmail.substringBefore("@").takeIf { it.isNotBlank() }?.replaceFirstChar { it.uppercase() }
                ?: prefs.ownerName.ifBlank { "Pet Parent" }
            val resolvedEmail = cleanEmail.ifBlank { prefs.ownerEmail }
            repository.saveUserPreferences(
                prefs.copy(
                    ownerName = resolvedName,
                    ownerEmail = resolvedEmail,
                    isLoggedIn = true,
                    loginMode = "GOOGLE",
                    acceptedTermsAndPrivacyAtMillis = prefs.acceptedTermsAndPrivacyAtMillis ?: System.currentTimeMillis()
                )
            )
            if (showWelcomeMessage) {
                val target = resolvedEmail.ifBlank { resolvedName }
                _snackbarMessage.value = "Signed in with Google as $target"
            }
        }
    }

    fun continueOfflineAsGuest() {
        viewModelScope.launch {
            val prefs = repository.getUserPreferencesOnce()
            repository.saveUserPreferences(
                prefs.copy(
                    isLoggedIn = true,
                    loginMode = "GUEST",
                    acceptedTermsAndPrivacyAtMillis = prefs.acceptedTermsAndPrivacyAtMillis ?: System.currentTimeMillis()
                )
            )
        }
    }

    fun resetLocalPassword(email: String, newPassword: String): Boolean {
        val cleanEmail = email.trim()
        if (cleanEmail.isBlank() || !cleanEmail.contains("@")) {
            _snackbarMessage.value = "Please enter a valid registered email address."
            return false
        }
        if (newPassword.length < 6) {
            _snackbarMessage.value = "New password must be at least 6 characters."
            return false
        }
        val prefs = _uiState.value.preferences
        if (prefs.ownerEmail.isNotBlank() && !prefs.ownerEmail.equals(cleanEmail, ignoreCase = true)) {
            _snackbarMessage.value = "No local account found matching $cleanEmail on this device."
            return false
        }
        val hash = com.example.util.PetoraLegalConfig.hashPasswordSha256(newPassword)
        viewModelScope.launch {
            val current = repository.getUserPreferencesOnce()
            repository.saveUserPreferences(
                current.copy(
                    ownerEmail = cleanEmail,
                    accountPasswordHash = hash
                )
            )
            _snackbarMessage.value = "Local password updated for $cleanEmail. You can now sign in."
        }
        return true
    }

    fun signOut(onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            withContext(NonCancellable) {
                try {
                    val credentialManager = CredentialManager.create(getApplication())
                    credentialManager.clearCredentialState(ClearCredentialStateRequest())
                } catch (_: Throwable) {
                } finally {
                    try {
                        Firebase.auth.signOut()
                    } catch (_: Throwable) {
                    }
                }
                val prefs = repository.getUserPreferencesOnce()
                repository.saveUserPreferences(
                    prefs.copy(isLoggedIn = false, loginMode = "NONE")
                )
                _currentSection.value = MainNavSection.HOME
                _snackbarMessage.value = "Signed out safely. Local records remain saved on this device."
                onComplete()
            }
        }
    }

    fun updateLegalUrls(
        privacyUrl: String,
        termsUrl: String,
        deleteAccountUrl: String,
        deleteDataUrl: String
    ) {
        viewModelScope.launch {
            val prefs = repository.getUserPreferencesOnce()
            repository.saveUserPreferences(
                prefs.copy(
                    privacyPolicyGithubUrl = privacyUrl.trim().ifBlank { com.example.util.PetoraLegalConfig.PRIVACY_POLICY_GITHUB_URL },
                    termsGithubUrl = termsUrl.trim().ifBlank { com.example.util.PetoraLegalConfig.TERMS_GITHUB_URL },
                    deleteAccountGithubUrl = deleteAccountUrl.trim().ifBlank { com.example.util.PetoraLegalConfig.DELETE_ACCOUNT_GITHUB_URL },
                    deleteDataGithubUrl = deleteDataUrl.trim().ifBlank { com.example.util.PetoraLegalConfig.DELETE_DATA_GITHUB_URL }
                )
            )
            _snackbarMessage.value = "GitHub legal & deletion URLs updated."
        }
    }

    fun deleteAllDataWithConfirmation() {
        viewModelScope.launch {
            repository.deleteAllUserData()
            PetoraStorageManager.clearLocalMediaAndVaultFiles(getApplication())
            _snackbarMessage.value = "All pet records, documents, and cached media have been permanently deleted."
        }
    }

    fun deleteAccountAndAllDataWithConfirmation() {
        viewModelScope.launch {
            withContext(NonCancellable) {
                try {
                    CredentialManager.create(getApplication()).clearCredentialState(ClearCredentialStateRequest())
                } catch (_: Throwable) {
                }
                try {
                    val user = Firebase.auth.currentUser
                    if (user != null) {
                        try {
                            user.delete().await()
                        } catch (_: Throwable) {
                            Firebase.auth.signOut()
                        }
                    }
                } catch (_: Throwable) {
                }
                repository.deleteAccountAndAllData()
                PetoraStorageManager.clearLocalMediaAndVaultFiles(getApplication())
                _currentSection.value = MainNavSection.HOME
                _snackbarMessage.value = "Your Petora account and all stored data have been permanently deleted."
            }
        }
    }

    // Google Play Billing actions
    fun purchaseProPlan(activity: Activity, productId: String) {
        billingManager.launchPurchaseFlow(activity, productId)
    }

    fun restoreProPurchases() {
        billingManager.restoreAndVerifyPurchases(silent = false)
    }
}

class PetoraViewModelFactory(
    private val application: Application,
    private val repository: PetoraRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PetoraViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return PetoraViewModel(application, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
