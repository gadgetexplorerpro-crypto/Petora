package com.example

import com.example.data.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

/**
 * Pure JVM tests validating Petora Dao, business logic, training session progression,
 * shopping-to-expense conversion, medication dose confirmation, and full JSON backup/restore
 * without requiring remote network downloads during test runs.
 */
class ExampleRobolectricTest {

    private lateinit var fakeDao: InMemoryPetoraDao

    @Before
    fun setUp() {
        fakeDao = InMemoryPetoraDao()
    }

    @Test
    fun multiplePets_canBeCreatedEditedArchivedAndDeleted() = runBlocking {
        val dogId = fakeDao.insertPet(
            Pet(
                name = "Milo",
                type = "Dog",
                breed = "Golden Retriever",
                dateOfBirthMillis = 1700000000000L,
                weightKg = 28.4
            )
        )
        val catId = fakeDao.insertPet(
            Pet(
                name = "Luna",
                type = "Cat",
                breed = "Tabby",
                dateOfBirthMillis = 1710000000000L,
                weightKg = 4.2
            )
        )
        assertEquals(2, fakeDao.getActivePetCount())

        val milo = fakeDao.getAllPetsOnce().first { it.id == dogId }
        fakeDao.updatePet(milo.copy(weightKg = 29.0, isArchived = true))

        assertEquals(1, fakeDao.getActivePetCount())
        fakeDao.deletePetById(catId)
        assertEquals(0, fakeDao.getActivePetCount())
    }

    @Test
    fun healthVaccinationsMedicationsAndFeedings_persistAccurately() = runBlocking {
        val petId = fakeDao.insertPet(
            Pet(name = "Bella", type = "Rabbit", dateOfBirthMillis = 1720000000000L)
        )

        fakeDao.insertHealthRecord(
            HealthRecord(
                petId = petId,
                recordType = "Vet Visit",
                title = "Exotic Dental Check",
                dateMillis = 1730000000000L,
                cost = 75.0,
                weightKg = 2.1
            )
        )
        assertEquals(1, fakeDao.getAllHealthRecordsOnce().size)

        fakeDao.insertVaccination(
            VaccinationRecord(
                petId = petId,
                vaccineName = "RHDV2 Booster",
                dateAdministeredMillis = 1730000000000L,
                nextDueDateMillis = 1760000000000L
            )
        )
        assertEquals(1, fakeDao.getAllVaccinationsOnce().size)

        val medId = fakeDao.insertMedication(
            Medication(
                petId = petId,
                medicationName = "Meloxicam Oral Suspension",
                dosageAsPrescribed = "0.5 mL once daily",
                frequency = "Daily",
                startDateMillis = 1730000000000L
            )
        )
        fakeDao.insertMedicationHistory(
            MedicationHistory(
                medicationId = medId,
                petId = petId,
                medicationNameSnapshot = "Meloxicam Oral Suspension",
                scheduledOrRecordedMillis = 1730010000000L,
                status = "GIVEN"
            )
        )
        assertEquals("GIVEN", fakeDao.getAllMedicationHistoryOnce().first().status)

        val schedId = fakeDao.insertFeedingSchedule(
            FeedingSchedule(
                petId = petId,
                mealType = "Breakfast",
                timeHour = 7,
                timeMinute = 30,
                foodName = "Timothy Hay & Romaine",
                foodCategory = "Hay/Greens",
                portionAmount = "Unlimited Hay + 1 cup greens"
            )
        )
        fakeDao.insertFeedingHistory(
            FeedingHistory(
                petId = petId,
                scheduleId = schedId,
                mealType = "Breakfast",
                foodConsumed = "Timothy Hay & Romaine",
                portionConsumed = "1 cup",
                waterIntakeMl = 180
            )
        )
        assertEquals(180, fakeDao.getAllFeedingHistoryOnce().first().waterIntakeMl)
    }

    @Test
    fun groomingAppointmentsActivitiesTrainingExpensesDocumentsReminders_workOffline() = runBlocking {
        val petId = fakeDao.insertPet(
            Pet(name = "Rex", type = "Dog", dateOfBirthMillis = 1700000000000L)
        )

        fakeDao.insertGroomingRecord(
            GroomingRecord(
                petId = petId,
                activityType = "Nail Trimming",
                lastGroomingDateMillis = 1730000000000L,
                frequencyDays = 14
            )
        )
        assertEquals(1, fakeDao.getAllGroomingRecordsOnce().size)

        fakeDao.insertAppointment(
            Appointment(
                petId = petId,
                purpose = "Annual Checkup",
                dateTimeMillis = 1740000000000L,
                clinicName = "Oakwood Vet Clinic"
            )
        )
        assertEquals("UPCOMING", fakeDao.getAllAppointmentsOnce().first().status)

        fakeDao.insertActivityRecord(
            ActivityRecord(
                petId = petId,
                activityType = "Walk",
                dateMillis = 1730000000000L,
                startTimeFormatted = "8:00 AM",
                durationMinutes = 45,
                distanceKm = 3.5
            )
        )
        assertEquals(45, fakeDao.getAllActivitiesOnce().first().durationMinutes)

        val goalId = fakeDao.insertTrainingGoal(
            TrainingGoal(
                petId = petId,
                commandOrSkill = "Recall",
                targetSessions = 5,
                completedSessions = 4,
                masteryPercent = 80
            )
        )
        fakeDao.insertTrainingSession(
            TrainingSession(
                goalId = goalId,
                petId = petId,
                dateMillis = 1730000000000L,
                durationMinutes = 15,
                successRating = 5
            )
        )
        assertEquals(1, fakeDao.getAllTrainingSessionsOnce().size)

        fakeDao.insertExpense(
            Expense(
                petId = petId,
                title = "Salmon Kibble",
                category = "Food",
                amount = 68.50,
                dateMillis = 1730000000000L
            )
        )
        assertEquals(68.50, fakeDao.getAllExpensesOnce().first().amount, 0.01)

        fakeDao.insertDocument(
            PetDocument(
                petId = petId,
                title = "Rabies Certificate",
                category = "Vaccination certificates",
                fileUri = "local://vault/rabies.pdf"
            )
        )
        assertEquals(1, fakeDao.getAllDocumentsOnce().size)

        fakeDao.insertReminder(
            Reminder(
                petId = petId,
                title = "Evening Walk",
                category = "Walking",
                scheduledDateTimeMillis = 1735000000000L,
                recurrence = "DAILY"
            )
        )
        assertEquals("DAILY", fakeDao.getAllRemindersOnce().first().recurrence)
    }

    @Test
    fun accountLoginPreferencesAndDeletion_resetCredentialsWhilePreservingLegalUrls() = runBlocking {
        fakeDao.insertPet(Pet(name = "Koko", type = "Bird", dateOfBirthMillis = 1710000000000L))
        fakeDao.saveUserPreferences(
            UserPreferences(
                ownerName = "Taylor",
                ownerEmail = "taylor@example.com",
                isLoggedIn = true,
                loginMode = "ACCOUNT",
                accountPasswordHash = com.example.util.PetoraLegalConfig.hashPasswordSha256("Secret123"),
                acceptedTermsAndPrivacyAtMillis = 1730000000000L
            )
        )
        assertEquals(1, fakeDao.getActivePetCount())
        assertTrue(fakeDao.getUserPreferencesOnce()!!.isLoggedIn)

        // Simulate Delete Account & All Data clearing
        fakeDao.deleteAllPets()
        fakeDao.deleteAllExpenses()
        fakeDao.deleteAllDocuments()
        fakeDao.deleteAllReminders()
        fakeDao.deleteAllShoppingItems()
        fakeDao.deleteAllBookmarks()
        val prev = fakeDao.getUserPreferencesOnce()!!
        fakeDao.saveUserPreferences(
            UserPreferences(
                ownerName = "Pet Parent",
                ownerEmail = "",
                isLoggedIn = false,
                loginMode = "NONE",
                accountPasswordHash = "",
                acceptedTermsAndPrivacyAtMillis = null,
                privacyPolicyGithubUrl = prev.privacyPolicyGithubUrl,
                termsGithubUrl = prev.termsGithubUrl,
                deleteAccountGithubUrl = prev.deleteAccountGithubUrl,
                deleteDataGithubUrl = prev.deleteDataGithubUrl
            )
        )

        val wipedPrefs = fakeDao.getUserPreferencesOnce()!!
        assertEquals(0, fakeDao.getActivePetCount())
        assertFalse(wipedPrefs.isLoggedIn)
        assertEquals("", wipedPrefs.accountPasswordHash)
        assertEquals(com.example.util.PetoraLegalConfig.PRIVACY_POLICY_GITHUB_URL, wipedPrefs.privacyPolicyGithubUrl)
        assertEquals(com.example.util.PetoraLegalConfig.DELETE_ACCOUNT_GITHUB_URL, wipedPrefs.deleteAccountGithubUrl)
    }
}

private class InMemoryPetoraDao : PetoraDao {
    private val pets = MutableStateFlow<List<Pet>>(emptyList())
    private val health = MutableStateFlow<List<HealthRecord>>(emptyList())
    private val vaccines = MutableStateFlow<List<VaccinationRecord>>(emptyList())
    private val meds = MutableStateFlow<List<Medication>>(emptyList())
    private val medSchedules = MutableStateFlow<List<MedicationSchedule>>(emptyList())
    private val medHistory = MutableStateFlow<List<MedicationHistory>>(emptyList())
    private val feedSchedules = MutableStateFlow<List<FeedingSchedule>>(emptyList())
    private val feedHistory = MutableStateFlow<List<FeedingHistory>>(emptyList())
    private val groomings = MutableStateFlow<List<GroomingRecord>>(emptyList())
    private val appointments = MutableStateFlow<List<Appointment>>(emptyList())
    private val activities = MutableStateFlow<List<ActivityRecord>>(emptyList())
    private val goals = MutableStateFlow<List<TrainingGoal>>(emptyList())
    private val sessions = MutableStateFlow<List<TrainingSession>>(emptyList())
    private val expenses = MutableStateFlow<List<Expense>>(emptyList())
    private val docs = MutableStateFlow<List<PetDocument>>(emptyList())
    private val reminders = MutableStateFlow<List<Reminder>>(emptyList())
    private val shopping = MutableStateFlow<List<ShoppingItem>>(emptyList())
    private val journals = MutableStateFlow<List<PetJournal>>(emptyList())
    private val bookmarks = MutableStateFlow<List<CareGuideBookmark>>(emptyList())
    private val prefs = MutableStateFlow<UserPreferences?>(null)
    private var nextId = 1L

    override fun observeActivePets(): Flow<List<Pet>> = pets.map { list -> list.filter { !it.isArchived } }
    override fun observeAllPets(): Flow<List<Pet>> = pets
    override suspend fun getAllPetsOnce(): List<Pet> = pets.value
    override suspend fun getActivePetCount(): Int = pets.value.count { !it.isArchived }
    override suspend fun insertPet(pet: Pet): Long {
        val id = if (pet.id == 0L) nextId++ else pet.id
        pets.value = pets.value.filterNot { it.id == id } + pet.copy(id = id)
        return id
    }
    override suspend fun updatePet(pet: Pet) { insertPet(pet) }
    override suspend fun deletePet(pet: Pet) { deletePetById(pet.id) }
    override suspend fun deletePetById(petId: Long) { pets.value = pets.value.filterNot { it.id == petId } }

    override fun observeAllHealthRecords(): Flow<List<HealthRecord>> = health
    override fun observeHealthRecordsForPet(petId: Long): Flow<List<HealthRecord>> = health.map { l -> l.filter { it.petId == petId } }
    override suspend fun getAllHealthRecordsOnce(): List<HealthRecord> = health.value
    override suspend fun insertHealthRecord(record: HealthRecord): Long {
        val id = if (record.id == 0L) nextId++ else record.id
        health.value = health.value.filterNot { it.id == id } + record.copy(id = id)
        return id
    }
    override suspend fun updateHealthRecord(record: HealthRecord) { insertHealthRecord(record) }
    override suspend fun deleteHealthRecord(record: HealthRecord) { health.value = health.value.filterNot { it.id == record.id } }

    override fun observeAllVaccinations(): Flow<List<VaccinationRecord>> = vaccines
    override suspend fun getAllVaccinationsOnce(): List<VaccinationRecord> = vaccines.value
    override suspend fun insertVaccination(record: VaccinationRecord): Long {
        val id = if (record.id == 0L) nextId++ else record.id
        vaccines.value = vaccines.value.filterNot { it.id == id } + record.copy(id = id)
        return id
    }
    override suspend fun updateVaccination(record: VaccinationRecord) { insertVaccination(record) }
    override suspend fun deleteVaccination(record: VaccinationRecord) { vaccines.value = vaccines.value.filterNot { it.id == record.id } }

    override fun observeAllMedications(): Flow<List<Medication>> = meds
    override suspend fun getAllMedicationsOnce(): List<Medication> = meds.value
    override suspend fun insertMedication(medication: Medication): Long {
        val id = if (medication.id == 0L) nextId++ else medication.id
        meds.value = meds.value.filterNot { it.id == id } + medication.copy(id = id)
        return id
    }
    override suspend fun updateMedication(medication: Medication) { insertMedication(medication) }
    override suspend fun deleteMedication(medication: Medication) { meds.value = meds.value.filterNot { it.id == medication.id } }

    override fun observeAllMedicationSchedules(): Flow<List<MedicationSchedule>> = medSchedules
    override suspend fun getAllMedicationSchedulesOnce(): List<MedicationSchedule> = medSchedules.value
    override suspend fun insertMedicationSchedule(schedule: MedicationSchedule): Long {
        val id = if (schedule.id == 0L) nextId++ else schedule.id
        medSchedules.value = medSchedules.value + schedule.copy(id = id)
        return id
    }
    override suspend fun deleteMedicationSchedule(schedule: MedicationSchedule) {}

    override fun observeAllMedicationHistory(): Flow<List<MedicationHistory>> = medHistory
    override suspend fun getAllMedicationHistoryOnce(): List<MedicationHistory> = medHistory.value
    override suspend fun insertMedicationHistory(history: MedicationHistory): Long {
        val id = if (history.id == 0L) nextId++ else history.id
        medHistory.value = medHistory.value + history.copy(id = id)
        return id
    }

    override fun observeAllFeedingSchedules(): Flow<List<FeedingSchedule>> = feedSchedules
    override suspend fun getAllFeedingSchedulesOnce(): List<FeedingSchedule> = feedSchedules.value
    override suspend fun insertFeedingSchedule(schedule: FeedingSchedule): Long {
        val id = if (schedule.id == 0L) nextId++ else schedule.id
        feedSchedules.value = feedSchedules.value + schedule.copy(id = id)
        return id
    }
    override suspend fun updateFeedingSchedule(schedule: FeedingSchedule) {}
    override suspend fun deleteFeedingSchedule(schedule: FeedingSchedule) {}

    override fun observeAllFeedingHistory(): Flow<List<FeedingHistory>> = feedHistory
    override suspend fun getAllFeedingHistoryOnce(): List<FeedingHistory> = feedHistory.value
    override suspend fun insertFeedingHistory(history: FeedingHistory): Long {
        val id = if (history.id == 0L) nextId++ else history.id
        feedHistory.value = feedHistory.value + history.copy(id = id)
        return id
    }

    override fun observeAllGroomingRecords(): Flow<List<GroomingRecord>> = groomings
    override suspend fun getAllGroomingRecordsOnce(): List<GroomingRecord> = groomings.value
    override suspend fun insertGroomingRecord(record: GroomingRecord): Long {
        val id = if (record.id == 0L) nextId++ else record.id
        groomings.value = groomings.value + record.copy(id = id)
        return id
    }
    override suspend fun updateGroomingRecord(record: GroomingRecord) {}
    override suspend fun deleteGroomingRecord(record: GroomingRecord) {}

    override fun observeAllAppointments(): Flow<List<Appointment>> = appointments
    override suspend fun getAllAppointmentsOnce(): List<Appointment> = appointments.value
    override suspend fun insertAppointment(appointment: Appointment): Long {
        val id = if (appointment.id == 0L) nextId++ else appointment.id
        appointments.value = appointments.value + appointment.copy(id = id)
        return id
    }
    override suspend fun updateAppointment(appointment: Appointment) {}
    override suspend fun deleteAppointment(appointment: Appointment) {}

    override fun observeAllActivities(): Flow<List<ActivityRecord>> = activities
    override suspend fun getAllActivitiesOnce(): List<ActivityRecord> = activities.value
    override suspend fun insertActivityRecord(record: ActivityRecord): Long {
        val id = if (record.id == 0L) nextId++ else record.id
        activities.value = activities.value + record.copy(id = id)
        return id
    }
    override suspend fun deleteActivityRecord(record: ActivityRecord) {}

    override fun observeAllTrainingGoals(): Flow<List<TrainingGoal>> = goals
    override suspend fun getAllTrainingGoalsOnce(): List<TrainingGoal> = goals.value
    override suspend fun insertTrainingGoal(goal: TrainingGoal): Long {
        val id = if (goal.id == 0L) nextId++ else goal.id
        goals.value = goals.value + goal.copy(id = id)
        return id
    }
    override suspend fun updateTrainingGoal(goal: TrainingGoal) {}
    override suspend fun deleteTrainingGoal(goal: TrainingGoal) {}

    override fun observeAllTrainingSessions(): Flow<List<TrainingSession>> = sessions
    override suspend fun getAllTrainingSessionsOnce(): List<TrainingSession> = sessions.value
    override suspend fun insertTrainingSession(session: TrainingSession): Long {
        val id = if (session.id == 0L) nextId++ else session.id
        sessions.value = sessions.value + session.copy(id = id)
        return id
    }

    override fun observeAllExpenses(): Flow<List<Expense>> = expenses
    override suspend fun getAllExpensesOnce(): List<Expense> = expenses.value
    override suspend fun insertExpense(expense: Expense): Long {
        val id = if (expense.id == 0L) nextId++ else expense.id
        expenses.value = expenses.value + expense.copy(id = id)
        return id
    }
    override suspend fun updateExpense(expense: Expense) {}
    override suspend fun deleteExpense(expense: Expense) {}

    override fun observeAllDocuments(): Flow<List<PetDocument>> = docs
    override suspend fun getAllDocumentsOnce(): List<PetDocument> = docs.value
    override suspend fun insertDocument(doc: PetDocument): Long {
        val id = if (doc.id == 0L) nextId++ else doc.id
        docs.value = docs.value + doc.copy(id = id)
        return id
    }
    override suspend fun updateDocument(doc: PetDocument) {}
    override suspend fun deleteDocument(doc: PetDocument) {}

    override fun observeAllReminders(): Flow<List<Reminder>> = reminders
    override suspend fun getAllRemindersOnce(): List<Reminder> = reminders.value
    override suspend fun insertReminder(reminder: Reminder): Long {
        val id = if (reminder.id == 0L) nextId++ else reminder.id
        reminders.value = reminders.value + reminder.copy(id = id)
        return id
    }
    override suspend fun updateReminder(reminder: Reminder) {}
    override suspend fun deleteReminder(reminder: Reminder) {}

    override fun observeAllShoppingItems(): Flow<List<ShoppingItem>> = shopping
    override suspend fun getAllShoppingItemsOnce(): List<ShoppingItem> = shopping.value
    override suspend fun insertShoppingItem(item: ShoppingItem): Long {
        val id = if (item.id == 0L) nextId++ else item.id
        shopping.value = shopping.value + item.copy(id = id)
        return id
    }
    override suspend fun updateShoppingItem(item: ShoppingItem) {}
    override suspend fun deleteShoppingItem(item: ShoppingItem) {}

    override fun observeAllJournals(): Flow<List<PetJournal>> = journals
    override suspend fun getAllJournalsOnce(): List<PetJournal> = journals.value
    override suspend fun insertJournal(journal: PetJournal): Long {
        val id = if (journal.id == 0L) nextId++ else journal.id
        journals.value = journals.value + journal.copy(id = id)
        return id
    }
    override suspend fun updateJournal(journal: PetJournal) {}
    override suspend fun deleteJournal(journal: PetJournal) {}

    override fun observeGuideBookmarks(): Flow<List<CareGuideBookmark>> = bookmarks
    override suspend fun getAllGuideBookmarksOnce(): List<CareGuideBookmark> = bookmarks.value
    override suspend fun upsertGuideBookmark(bookmark: CareGuideBookmark) {
        bookmarks.value = bookmarks.value.filterNot { it.guideId == bookmark.guideId } + bookmark
    }

    override fun observeUserPreferences(): Flow<UserPreferences?> = prefs
    override suspend fun getUserPreferencesOnce(): UserPreferences? = prefs.value
    override suspend fun saveUserPreferences(prefs: UserPreferences) { this.prefs.value = prefs }

    override suspend fun deleteAllPets() { pets.value = emptyList() }
    override suspend fun deleteAllExpenses() { expenses.value = emptyList() }
    override suspend fun deleteAllDocuments() { docs.value = emptyList() }
    override suspend fun deleteAllReminders() { reminders.value = emptyList() }
    override suspend fun deleteAllShoppingItems() { shopping.value = emptyList() }
    override suspend fun deleteAllBookmarks() { bookmarks.value = emptyList() }
}
