package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PetoraDao {

    // 1. Pets
    @Query("SELECT * FROM pets WHERE isArchived = 0 ORDER BY createdAt ASC")
    fun observeActivePets(): Flow<List<Pet>>

    @Query("SELECT * FROM pets ORDER BY createdAt ASC")
    fun observeAllPets(): Flow<List<Pet>>

    @Query("SELECT * FROM pets ORDER BY createdAt ASC")
    suspend fun getAllPetsOnce(): List<Pet>

    @Query("SELECT COUNT(*) FROM pets WHERE isArchived = 0")
    suspend fun getActivePetCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPet(pet: Pet): Long

    @Update
    suspend fun updatePet(pet: Pet)

    @Delete
    suspend fun deletePet(pet: Pet)

    @Query("DELETE FROM pets WHERE id = :petId")
    suspend fun deletePetById(petId: Long)

    // 2. Health Records
    @Query("SELECT * FROM health_records ORDER BY dateMillis DESC")
    fun observeAllHealthRecords(): Flow<List<HealthRecord>>

    @Query("SELECT * FROM health_records WHERE petId = :petId ORDER BY dateMillis DESC")
    fun observeHealthRecordsForPet(petId: Long): Flow<List<HealthRecord>>

    @Query("SELECT * FROM health_records ORDER BY dateMillis DESC")
    suspend fun getAllHealthRecordsOnce(): List<HealthRecord>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHealthRecord(record: HealthRecord): Long

    @Update
    suspend fun updateHealthRecord(record: HealthRecord)

    @Delete
    suspend fun deleteHealthRecord(record: HealthRecord)

    // 3. Vaccinations
    @Query("SELECT * FROM vaccinations ORDER BY COALESCE(nextDueDateMillis, dateAdministeredMillis) ASC")
    fun observeAllVaccinations(): Flow<List<VaccinationRecord>>

    @Query("SELECT * FROM vaccinations ORDER BY dateAdministeredMillis DESC")
    suspend fun getAllVaccinationsOnce(): List<VaccinationRecord>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVaccination(record: VaccinationRecord): Long

    @Update
    suspend fun updateVaccination(record: VaccinationRecord)

    @Delete
    suspend fun deleteVaccination(record: VaccinationRecord)

    // 4. Medications & Schedules & History
    @Query("SELECT * FROM medications ORDER BY isActive DESC, startDateMillis DESC")
    fun observeAllMedications(): Flow<List<Medication>>

    @Query("SELECT * FROM medications")
    suspend fun getAllMedicationsOnce(): List<Medication>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedication(medication: Medication): Long

    @Update
    suspend fun updateMedication(medication: Medication)

    @Delete
    suspend fun deleteMedication(medication: Medication)

    @Query("SELECT * FROM medication_schedules ORDER BY timeHour ASC, timeMinute ASC")
    fun observeAllMedicationSchedules(): Flow<List<MedicationSchedule>>

    @Query("SELECT * FROM medication_schedules")
    suspend fun getAllMedicationSchedulesOnce(): List<MedicationSchedule>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedicationSchedule(schedule: MedicationSchedule): Long

    @Delete
    suspend fun deleteMedicationSchedule(schedule: MedicationSchedule)

    @Query("SELECT * FROM medication_history ORDER BY scheduledOrRecordedMillis DESC")
    fun observeAllMedicationHistory(): Flow<List<MedicationHistory>>

    @Query("SELECT * FROM medication_history")
    suspend fun getAllMedicationHistoryOnce(): List<MedicationHistory>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedicationHistory(history: MedicationHistory): Long

    // 5. Feeding Schedules & History
    @Query("SELECT * FROM feeding_schedules ORDER BY timeHour ASC, timeMinute ASC")
    fun observeAllFeedingSchedules(): Flow<List<FeedingSchedule>>

    @Query("SELECT * FROM feeding_schedules")
    suspend fun getAllFeedingSchedulesOnce(): List<FeedingSchedule>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFeedingSchedule(schedule: FeedingSchedule): Long

    @Update
    suspend fun updateFeedingSchedule(schedule: FeedingSchedule)

    @Delete
    suspend fun deleteFeedingSchedule(schedule: FeedingSchedule)

    @Query("SELECT * FROM feeding_history ORDER BY timestampMillis DESC")
    fun observeAllFeedingHistory(): Flow<List<FeedingHistory>>

    @Query("SELECT * FROM feeding_history")
    suspend fun getAllFeedingHistoryOnce(): List<FeedingHistory>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFeedingHistory(history: FeedingHistory): Long

    // 6. Grooming Records
    @Query("SELECT * FROM grooming_records ORDER BY COALESCE(nextGroomingDateMillis, lastGroomingDateMillis) ASC")
    fun observeAllGroomingRecords(): Flow<List<GroomingRecord>>

    @Query("SELECT * FROM grooming_records")
    suspend fun getAllGroomingRecordsOnce(): List<GroomingRecord>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGroomingRecord(record: GroomingRecord): Long

    @Update
    suspend fun updateGroomingRecord(record: GroomingRecord)

    @Delete
    suspend fun deleteGroomingRecord(record: GroomingRecord)

    // 7. Veterinary Appointments
    @Query("SELECT * FROM appointments ORDER BY dateTimeMillis ASC")
    fun observeAllAppointments(): Flow<List<Appointment>>

    @Query("SELECT * FROM appointments")
    suspend fun getAllAppointmentsOnce(): List<Appointment>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAppointment(appointment: Appointment): Long

    @Update
    suspend fun updateAppointment(appointment: Appointment)

    @Delete
    suspend fun deleteAppointment(appointment: Appointment)

    // 8. Activity Records
    @Query("SELECT * FROM activity_records ORDER BY dateMillis DESC")
    fun observeAllActivities(): Flow<List<ActivityRecord>>

    @Query("SELECT * FROM activity_records")
    suspend fun getAllActivitiesOnce(): List<ActivityRecord>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivityRecord(record: ActivityRecord): Long

    @Delete
    suspend fun deleteActivityRecord(record: ActivityRecord)

    // 9. Training Goals & Sessions
    @Query("SELECT * FROM training_goals ORDER BY isMastered ASC, id DESC")
    fun observeAllTrainingGoals(): Flow<List<TrainingGoal>>

    @Query("SELECT * FROM training_goals")
    suspend fun getAllTrainingGoalsOnce(): List<TrainingGoal>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrainingGoal(goal: TrainingGoal): Long

    @Update
    suspend fun updateTrainingGoal(goal: TrainingGoal)

    @Delete
    suspend fun deleteTrainingGoal(goal: TrainingGoal)

    @Query("SELECT * FROM training_sessions ORDER BY dateMillis DESC")
    fun observeAllTrainingSessions(): Flow<List<TrainingSession>>

    @Query("SELECT * FROM training_sessions")
    suspend fun getAllTrainingSessionsOnce(): List<TrainingSession>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrainingSession(session: TrainingSession): Long

    // 10. Expenses
    @Query("SELECT * FROM expenses ORDER BY dateMillis DESC")
    fun observeAllExpenses(): Flow<List<Expense>>

    @Query("SELECT * FROM expenses")
    suspend fun getAllExpensesOnce(): List<Expense>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(expense: Expense): Long

    @Update
    suspend fun updateExpense(expense: Expense)

    @Delete
    suspend fun deleteExpense(expense: Expense)

    // 11. Pet Documents
    @Query("SELECT * FROM pet_documents ORDER BY addedDateMillis DESC")
    fun observeAllDocuments(): Flow<List<PetDocument>>

    @Query("SELECT * FROM pet_documents")
    suspend fun getAllDocumentsOnce(): List<PetDocument>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDocument(doc: PetDocument): Long

    @Update
    suspend fun updateDocument(doc: PetDocument)

    @Delete
    suspend fun deleteDocument(doc: PetDocument)

    // 12. Reminders
    @Query("SELECT * FROM reminders ORDER BY isCompleted ASC, scheduledDateTimeMillis ASC")
    fun observeAllReminders(): Flow<List<Reminder>>

    @Query("SELECT * FROM reminders")
    suspend fun getAllRemindersOnce(): List<Reminder>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReminder(reminder: Reminder): Long

    @Update
    suspend fun updateReminder(reminder: Reminder)

    @Delete
    suspend fun deleteReminder(reminder: Reminder)

    // 13. Shopping Items
    @Query("SELECT * FROM shopping_items ORDER BY isPurchased ASC, id DESC")
    fun observeAllShoppingItems(): Flow<List<ShoppingItem>>

    @Query("SELECT * FROM shopping_items")
    suspend fun getAllShoppingItemsOnce(): List<ShoppingItem>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertShoppingItem(item: ShoppingItem): Long

    @Update
    suspend fun updateShoppingItem(item: ShoppingItem)

    @Delete
    suspend fun deleteShoppingItem(item: ShoppingItem)

    // 14. Pet Journals
    @Query("SELECT * FROM pet_journals ORDER BY dateMillis DESC")
    fun observeAllJournals(): Flow<List<PetJournal>>

    @Query("SELECT * FROM pet_journals")
    suspend fun getAllJournalsOnce(): List<PetJournal>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJournal(journal: PetJournal): Long

    @Update
    suspend fun updateJournal(journal: PetJournal)

    @Delete
    suspend fun deleteJournal(journal: PetJournal)

    // 15. Care Guide Bookmarks
    @Query("SELECT * FROM care_guide_bookmarks")
    fun observeGuideBookmarks(): Flow<List<CareGuideBookmark>>

    @Query("SELECT * FROM care_guide_bookmarks")
    suspend fun getAllGuideBookmarksOnce(): List<CareGuideBookmark>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGuideBookmark(bookmark: CareGuideBookmark)

    // 16. User Preferences
    @Query("SELECT * FROM user_preferences WHERE id = 1")
    fun observeUserPreferences(): Flow<UserPreferences?>

    @Query("SELECT * FROM user_preferences WHERE id = 1")
    suspend fun getUserPreferencesOnce(): UserPreferences?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveUserPreferences(prefs: UserPreferences)

    // Destructive Reset
    @Query("DELETE FROM pets")
    suspend fun deleteAllPets()

    @Query("DELETE FROM expenses")
    suspend fun deleteAllExpenses()

    @Query("DELETE FROM pet_documents")
    suspend fun deleteAllDocuments()

    @Query("DELETE FROM reminders")
    suspend fun deleteAllReminders()

    @Query("DELETE FROM shopping_items")
    suspend fun deleteAllShoppingItems()

    @Query("DELETE FROM care_guide_bookmarks")
    suspend fun deleteAllBookmarks()
}
