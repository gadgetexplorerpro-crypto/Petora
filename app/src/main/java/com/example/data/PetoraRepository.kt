package com.example.data

import androidx.room.withTransaction
import com.example.util.PetoraFullBackupPayload
import com.example.util.PetoraStorageManager
import kotlinx.coroutines.flow.Flow
import java.util.Calendar

class PetoraRepository(
    private val database: PetoraDatabase,
    private val dao: PetoraDao = database.petoraDao()
) {
    val activePets: Flow<List<Pet>> = dao.observeActivePets()
    val allPets: Flow<List<Pet>> = dao.observeAllPets()
    val allHealthRecords: Flow<List<HealthRecord>> = dao.observeAllHealthRecords()
    val allVaccinations: Flow<List<VaccinationRecord>> = dao.observeAllVaccinations()
    val allMedications: Flow<List<Medication>> = dao.observeAllMedications()
    val allMedicationSchedules: Flow<List<MedicationSchedule>> = dao.observeAllMedicationSchedules()
    val allMedicationHistory: Flow<List<MedicationHistory>> = dao.observeAllMedicationHistory()
    val allFeedingSchedules: Flow<List<FeedingSchedule>> = dao.observeAllFeedingSchedules()
    val allFeedingHistory: Flow<List<FeedingHistory>> = dao.observeAllFeedingHistory()
    val allGroomingRecords: Flow<List<GroomingRecord>> = dao.observeAllGroomingRecords()
    val allAppointments: Flow<List<Appointment>> = dao.observeAllAppointments()
    val allActivities: Flow<List<ActivityRecord>> = dao.observeAllActivities()
    val allTrainingGoals: Flow<List<TrainingGoal>> = dao.observeAllTrainingGoals()
    val allTrainingSessions: Flow<List<TrainingSession>> = dao.observeAllTrainingSessions()
    val allExpenses: Flow<List<Expense>> = dao.observeAllExpenses()
    val allDocuments: Flow<List<PetDocument>> = dao.observeAllDocuments()
    val allReminders: Flow<List<Reminder>> = dao.observeAllReminders()
    val allShoppingItems: Flow<List<ShoppingItem>> = dao.observeAllShoppingItems()
    val allJournals: Flow<List<PetJournal>> = dao.observeAllJournals()
    val guideBookmarks: Flow<List<CareGuideBookmark>> = dao.observeGuideBookmarks()
    val userPreferences: Flow<UserPreferences?> = dao.observeUserPreferences()

    // Ensure initial preferences exist and seed starter data only on a brand-new database
    suspend fun ensureInitialized() {
        val currentPrefs = dao.getUserPreferencesOnce()
        if (currentPrefs == null) {
            val defaultPrefs = UserPreferences(
                id = 1,
                ownerName = "Alex Rivera",
                ownerEmail = "alex.rivera@petora.local",
                currencySymbol = "$",
                currencyCode = "USD"
            )
            dao.saveUserPreferences(defaultPrefs)

            val existingPets = dao.getAllPetsOnce()
            if (existingPets.isEmpty()) {
                seedInitialRealisticRecords()
            }
        } else if (
            com.example.util.PetoraLegalConfig.isPlaceholderGithubUrl(currentPrefs.privacyPolicyGithubUrl) ||
            com.example.util.PetoraLegalConfig.isPlaceholderGithubUrl(currentPrefs.termsGithubUrl) ||
            com.example.util.PetoraLegalConfig.isPlaceholderGithubUrl(currentPrefs.deleteAccountGithubUrl) ||
            com.example.util.PetoraLegalConfig.isPlaceholderGithubUrl(currentPrefs.deleteDataGithubUrl)
        ) {
            dao.saveUserPreferences(
                currentPrefs.copy(
                    privacyPolicyGithubUrl = if (com.example.util.PetoraLegalConfig.isPlaceholderGithubUrl(currentPrefs.privacyPolicyGithubUrl)) {
                        com.example.util.PetoraLegalConfig.PRIVACY_POLICY_GITHUB_URL
                    } else currentPrefs.privacyPolicyGithubUrl,
                    termsGithubUrl = if (com.example.util.PetoraLegalConfig.isPlaceholderGithubUrl(currentPrefs.termsGithubUrl)) {
                        com.example.util.PetoraLegalConfig.TERMS_GITHUB_URL
                    } else currentPrefs.termsGithubUrl,
                    deleteAccountGithubUrl = if (com.example.util.PetoraLegalConfig.isPlaceholderGithubUrl(currentPrefs.deleteAccountGithubUrl)) {
                        com.example.util.PetoraLegalConfig.DELETE_ACCOUNT_GITHUB_URL
                    } else currentPrefs.deleteAccountGithubUrl,
                    deleteDataGithubUrl = if (com.example.util.PetoraLegalConfig.isPlaceholderGithubUrl(currentPrefs.deleteDataGithubUrl)) {
                        com.example.util.PetoraLegalConfig.DELETE_DATA_GITHUB_URL
                    } else currentPrefs.deleteDataGithubUrl
                )
            )
        }
    }

    private suspend fun seedInitialRealisticRecords() = database.withTransaction {
        val now = System.currentTimeMillis()
        val dayMs = 24L * 60 * 60 * 1000L

        val miloDob = Calendar.getInstance().apply {
            add(Calendar.YEAR, -2)
            add(Calendar.MONTH, -4)
        }.timeInMillis

        val lunaDob = Calendar.getInstance().apply {
            add(Calendar.YEAR, -1)
            add(Calendar.MONTH, -7)
        }.timeInMillis

        val miloId = dao.insertPet(
            Pet(
                name = "Milo",
                type = "Dog",
                breed = "Golden Retriever",
                gender = "Male",
                dateOfBirthMillis = miloDob,
                adoptionDateMillis = miloDob + (60 * dayMs),
                weightKg = 28.4,
                color = "Warm Golden",
                identificationNumber = "PET-2024-8841",
                microchipNumber = "985141002394812",
                isNeuteredSpayed = true,
                allergies = "Chicken by-product meal",
                medicalConditions = "Mild seasonal pollen sensitivity",
                foodPreferences = "Salmon & Sweet Potato Kibble, freeze-dried beef liver",
                veterinarianName = "Dr. Elena Vance, DVM",
                veterinarianClinic = "Oakwood Companion Animal Hospital",
                veterinarianPhone = "(555) 234-8910",
                emergencyContactName = "Jordan Rivera",
                emergencyContactPhone = "(555) 982-3314",
                notes = "Loves morning park sniff-walks and gentle brushing behind his ears."
            )
        )

        val lunaId = dao.insertPet(
            Pet(
                name = "Luna",
                type = "Cat",
                breed = "Domestic Shorthair Tabby",
                gender = "Female",
                dateOfBirthMillis = lunaDob,
                adoptionDateMillis = lunaDob + (45 * dayMs),
                weightKg = 4.2,
                color = "Silver & Cinnamon Tabby",
                identificationNumber = "PET-2025-1029",
                microchipNumber = "985141008712309",
                isNeuteredSpayed = true,
                allergies = "None known",
                medicalConditions = "Healthy indoor cat",
                foodPreferences = "Grain-free duck pate & running fountain water",
                veterinarianName = "Dr. Marcus Chen, DVM",
                veterinarianClinic = "Harbor Feline & Exotic Clinic",
                veterinarianPhone = "(555) 441-7720",
                emergencyContactName = "Jordan Rivera",
                emergencyContactPhone = "(555) 982-3314",
                notes = "Enjoys feather wand play sessions before dinner and sunny window perches."
            )
        )

        val prefs = dao.getUserPreferencesOnce() ?: UserPreferences()
        dao.saveUserPreferences(prefs.copy(selectedPetId = miloId))

        // Health Records
        dao.insertHealthRecord(
            HealthRecord(
                petId = miloId,
                recordType = "Vet Visit",
                title = "Annual Comprehensive Wellness & Weight Check",
                description = "Heart, lungs, joints, and dental check all normal. Coat healthy.",
                dateMillis = now - (18 * dayMs),
                clinicName = "Oakwood Companion Animal Hospital",
                veterinarianName = "Dr. Elena Vance, DVM",
                cost = 95.0,
                weightKg = 28.4,
                temperatureCelsius = 38.5,
                notes = "Continue monthly heartworm and tick prevention."
            )
        )
        dao.insertHealthRecord(
            HealthRecord(
                petId = miloId,
                recordType = "Weight",
                title = "Quarterly Weight Check",
                description = "Steady lean muscle mass.",
                dateMillis = now - (75 * dayMs),
                clinicName = "Home Scale",
                veterinarianName = "",
                cost = 0.0,
                weightKg = 27.9,
                notes = "Ideal body condition score 5/9."
            )
        )
        dao.insertHealthRecord(
            HealthRecord(
                petId = lunaId,
                recordType = "Vet Visit",
                title = "Indoor Feline Wellness & Dental Exam",
                description = "Clean teeth, clear eyes, healthy weight.",
                dateMillis = now - (25 * dayMs),
                clinicName = "Harbor Feline & Exotic Clinic",
                veterinarianName = "Dr. Marcus Chen, DVM",
                cost = 82.0,
                weightKg = 4.2,
                temperatureCelsius = 38.4,
                notes = "Great hydration habits."
            )
        )

        // Vaccinations
        dao.insertVaccination(
            VaccinationRecord(
                petId = miloId,
                vaccineName = "DHPP (Distemper, Adenovirus, Parainfluenza, Parvo)",
                dateAdministeredMillis = now - (330 * dayMs),
                nextDueDateMillis = now + (35 * dayMs),
                veterinarian = "Dr. Elena Vance, DVM",
                clinic = "Oakwood Companion Animal Hospital",
                batchNumber = "VAX-9924A",
                cost = 48.0,
                notes = "Due next month for annual booster."
            )
        )
        dao.insertVaccination(
            VaccinationRecord(
                petId = miloId,
                vaccineName = "Bordetella Bronchiseptica",
                dateAdministeredMillis = now - (370 * dayMs),
                nextDueDateMillis = now - (5 * dayMs),
                veterinarian = "Dr. Elena Vance, DVM",
                clinic = "Oakwood Companion Animal Hospital",
                batchNumber = "BRD-4102",
                cost = 35.0,
                notes = "Overdue by 5 days - schedule booster before boarding."
            )
        )
        dao.insertVaccination(
            VaccinationRecord(
                petId = lunaId,
                vaccineName = "FVRCP (Feline Viral Rhinotracheitis, Calicivirus, Panleukopenia)",
                dateAdministeredMillis = now - (200 * dayMs),
                nextDueDateMillis = now + (165 * dayMs),
                veterinarian = "Dr. Marcus Chen, DVM",
                clinic = "Harbor Feline & Exotic Clinic",
                batchNumber = "FEL-7721",
                cost = 44.0,
                notes = "No adverse reaction."
            )
        )

        // Medications
        val medId = dao.insertMedication(
            Medication(
                petId = miloId,
                medicationName = "Heartgard Plus Chewable",
                dosageAsPrescribed = "1 chewable tablet (51-100 lbs)",
                frequency = "Monthly",
                startDateMillis = now - (60 * dayMs),
                endDateMillis = now + (300 * dayMs),
                administrationInstructions = "Give with morning meal; ensure Milo chews completely.",
                prescribingVeterinarian = "Dr. Elena Vance, DVM",
                reminderTimeHour = 8,
                reminderTimeMinute = 30,
                isActive = true,
                notes = "Heartworm preventive prescribed by Dr. Vance."
            )
        )
        dao.insertMedicationSchedule(
            MedicationSchedule(
                medicationId = medId,
                petId = miloId,
                timeHour = 8,
                timeMinute = 30,
                label = "Morning Preventive Dose"
            )
        )
        dao.insertMedicationHistory(
            MedicationHistory(
                medicationId = medId,
                petId = miloId,
                medicationNameSnapshot = "Heartgard Plus Chewable",
                scheduledOrRecordedMillis = now - (30 * dayMs),
                status = "GIVEN",
                notes = "Taken happily with breakfast."
            )
        )

        // Feeding Schedules
        val bfastId = dao.insertFeedingSchedule(
            FeedingSchedule(
                petId = miloId,
                mealType = "Breakfast",
                timeHour = 7,
                timeMinute = 30,
                foodName = "Wild Salmon & Ancient Grains",
                foodCategory = "Dry Kibble",
                portionAmount = "180g (1.5 cups)",
                frequency = "Daily",
                foodBrand = "Acana Wholesome",
                notes = "Add 2 tbsp warm water and salmon oil."
            )
        )
        dao.insertFeedingSchedule(
            FeedingSchedule(
                petId = miloId,
                mealType = "Dinner",
                timeHour = 18,
                timeMinute = 0,
                foodName = "Wild Salmon & Ancient Grains",
                foodCategory = "Dry Kibble",
                portionAmount = "180g (1.5 cups)",
                frequency = "Daily",
                foodBrand = "Acana Wholesome",
                notes = "Serve in slow-feeder puzzle bowl."
            )
        )
        dao.insertFeedingSchedule(
            FeedingSchedule(
                petId = lunaId,
                mealType = "Breakfast",
                timeHour = 8,
                timeMinute = 0,
                foodName = "Roasted Duck & Pumpkin Pate",
                foodCategory = "Wet Food",
                portionAmount = "85g (1 can)",
                frequency = "Daily",
                foodBrand = "Tiki Cat Velvet",
                notes = "Warm slightly to room temperature."
            )
        )
        dao.insertFeedingHistory(
            FeedingHistory(
                petId = miloId,
                scheduleId = bfastId,
                mealType = "Breakfast",
                foodConsumed = "Wild Salmon & Ancient Grains",
                portionConsumed = "180g",
                waterIntakeMl = 450,
                timestampMillis = now - (3 * 60 * 60 * 1000L),
                notes = "Finished entire bowl."
            )
        )

        // Grooming
        dao.insertGroomingRecord(
            GroomingRecord(
                petId = miloId,
                activityType = "Brushing",
                lastGroomingDateMillis = now - (4 * dayMs),
                nextGroomingDateMillis = now + (3 * dayMs),
                frequencyDays = 7,
                cost = 0.0,
                groomerOrSalon = "At Home",
                notes = "Undercoat rake + slicker brush."
            )
        )
        dao.insertGroomingRecord(
            GroomingRecord(
                petId = miloId,
                activityType = "Bathing",
                lastGroomingDateMillis = now - (22 * dayMs),
                nextGroomingDateMillis = now + (8 * dayMs),
                frequencyDays = 30,
                cost = 65.0,
                groomerOrSalon = "Velvet Paws Grooming Studio",
                notes = "Oatmeal soothing shampoo + nail dremel."
            )
        )

        // Appointments
        dao.insertAppointment(
            Appointment(
                petId = miloId,
                purpose = "Bordetella Booster & Nail Check",
                dateTimeMillis = now + (3 * dayMs),
                clinicName = "Oakwood Companion Animal Hospital",
                clinicAddress = "420 Maple Avenue, Suite 100",
                clinicPhone = "(555) 234-8910",
                veterinarianName = "Dr. Elena Vance, DVM",
                status = "UPCOMING",
                cost = 55.0,
                notes = "Bring prior vaccination card."
            )
        )

        // Activities
        dao.insertActivityRecord(
            ActivityRecord(
                petId = miloId,
                activityType = "Walk",
                dateMillis = now - (4 * 60 * 60 * 1000L),
                startTimeFormatted = "8:15 AM",
                durationMinutes = 45,
                distanceKm = 3.2,
                expenseAmount = 0.0,
                notes = "Morning meadow trail walk, great loose-leash walking."
            )
        )
        dao.insertActivityRecord(
            ActivityRecord(
                petId = lunaId,
                activityType = "Playtime",
                dateMillis = now - (12 * 60 * 60 * 1000L),
                startTimeFormatted = "7:00 PM",
                durationMinutes = 25,
                distanceKm = null,
                expenseAmount = 0.0,
                notes = "Feather wand hunting session in living room."
            )
        )

        // Training Goals & Sessions
        val goalId = dao.insertTrainingGoal(
            TrainingGoal(
                petId = miloId,
                commandOrSkill = "Recall",
                category = "Off-Leash Safety",
                targetSessions = 10,
                completedSessions = 7,
                masteryPercent = 70,
                isMastered = false,
                preferredReward = "Freeze-dried beef liver cubes",
                scheduleText = "Daily 10 mins on long line",
                behaviorNotes = "Responds immediately at 15 meters; practicing with mild park distractions."
            )
        )
        dao.insertTrainingGoal(
            TrainingGoal(
                petId = miloId,
                commandOrSkill = "Stay",
                category = "Impulse Control",
                targetSessions = 8,
                completedSessions = 8,
                masteryPercent = 100,
                isMastered = true,
                preferredReward = "Freeze-dried salmon",
                scheduleText = "Completed Milestone",
                behaviorNotes = "Holds 2-minute stay when doorbell rings."
            )
        )
        dao.insertTrainingSession(
            TrainingSession(
                goalId = goalId,
                petId = miloId,
                dateMillis = now - dayMs,
                durationMinutes = 15,
                successRating = 5,
                rewardUsed = "Beef liver cubes",
                notes = "5/5 immediate turn and sprint back on whistle cue."
            )
        )

        // Expenses
        dao.insertExpense(
            Expense(
                petId = miloId,
                title = "Acana Wild Salmon Kibble (11kg bag)",
                category = "Food",
                amount = 84.50,
                dateMillis = now - (6 * dayMs),
                paymentMethod = "Credit Card",
                notes = "Monthly dry food bag"
            )
        )
        dao.insertExpense(
            Expense(
                petId = miloId,
                title = "Annual Wellness Exam",
                category = "Veterinary visits",
                amount = 95.00,
                dateMillis = now - (18 * dayMs),
                paymentMethod = "Credit Card",
                notes = "Oakwood Companion Animal Hospital"
            )
        )
        dao.insertExpense(
            Expense(
                petId = miloId,
                title = "Velvet Paws Full Bath & Brush",
                category = "Grooming",
                amount = 65.00,
                dateMillis = now - (22 * dayMs),
                paymentMethod = "Debit Card",
                notes = "Oatmeal bath"
            )
        )
        dao.insertExpense(
            Expense(
                petId = lunaId,
                title = "Tiki Cat Pate Variety Case (24 cans)",
                category = "Food",
                amount = 46.80,
                dateMillis = now - (10 * dayMs),
                paymentMethod = "Credit Card",
                notes = "Duck & chicken formula"
            )
        )

        // Documents
        dao.insertDocument(
            PetDocument(
                petId = miloId,
                title = "Milo Rabies & DHPP Certificate 2026",
                category = "Vaccination certificates",
                fileUri = "local://vault/milo_dhpp_certificate_2026.pdf",
                mimeType = "application/pdf",
                addedDateMillis = now - (30 * dayMs),
                notes = "Signed by Dr. Elena Vance, License #CA-49201"
            )
        )
        dao.insertDocument(
            PetDocument(
                petId = miloId,
                title = "HomeAgain Microchip Registration Certificate",
                category = "Registration certificates",
                fileUri = "local://vault/milo_microchip_985141002394812.pdf",
                mimeType = "application/pdf",
                addedDateMillis = now - (120 * dayMs),
                notes = "Chip #985141002394812"
            )
        )

        // Reminders
        dao.insertReminder(
            Reminder(
                petId = miloId,
                title = "Evening Dinner & Slow Feeder Puzzle",
                category = "Feeding",
                scheduledDateTimeMillis = now + (4 * 60 * 60 * 1000L),
                recurrence = "DAILY",
                isCompleted = false,
                notes = "180g Wild Salmon Kibble"
            )
        )
        dao.insertReminder(
            Reminder(
                petId = miloId,
                title = "Brush Coat & Check Ears",
                category = "Grooming",
                scheduledDateTimeMillis = now + (2 * dayMs),
                recurrence = "WEEKLY",
                isCompleted = false,
                notes = "Use slicker brush"
            )
        )
        dao.insertReminder(
            Reminder(
                petId = lunaId,
                title = "Replace Carbon Filter in Water Fountain",
                category = "Custom",
                scheduledDateTimeMillis = now + (5 * dayMs),
                recurrence = "MONTHLY",
                isCompleted = false,
                notes = "Rinse pump impeller too"
            )
        )

        // Shopping Items
        dao.insertShoppingItem(
            ShoppingItem(
                petId = miloId,
                productName = "Enzymatic Canine Toothpaste (Poultry Flavor)",
                category = "Grooming products",
                quantity = 1,
                estimatedPrice = 14.50,
                priority = "High",
                isPurchased = false,
                notes = "Vet-recommended VOHC accepted"
            )
        )
        dao.insertShoppingItem(
            ShoppingItem(
                petId = lunaId,
                productName = "Organic Catnip & Silvervine Refill Sticks",
                category = "Toys",
                quantity = 2,
                estimatedPrice = 9.99,
                priority = "Normal",
                isPurchased = false,
                notes = "For evening play session"
            )
        )

        // Pet Journals & Milestones
        dao.insertJournal(
            PetJournal(
                petId = miloId,
                title = "First Beach Swim at Carmel Dog Beach",
                entryType = "Favorite Memory",
                content = "Milo chased gentle waves for an hour, made three golden retriever friends, and fell asleep in the car before we even left the parking lot.",
                dateMillis = now - (14 * dayMs),
                isFavorite = true
            )
        )
        dao.insertJournal(
            PetJournal(
                petId = lunaId,
                title = "Luna's 1st Gotcha Day Anniversary",
                entryType = "Adoption Anniversary",
                content = "Celebrated one full year since bringing Luna home from the shelter with a new tall sisal cat tree and roasted duck pate.",
                dateMillis = now - (40 * dayMs),
                isFavorite = true
            )
        )
    }

    // CRUD Operations
    suspend fun savePet(pet: Pet): Long = dao.insertPet(pet)
    suspend fun updatePet(pet: Pet) = dao.updatePet(pet)
    suspend fun deletePet(petId: Long) = dao.deletePetById(petId)
    suspend fun getActivePetCount(): Int = dao.getActivePetCount()

    suspend fun saveHealthRecord(record: HealthRecord): Long = dao.insertHealthRecord(record)
    suspend fun deleteHealthRecord(record: HealthRecord) = dao.deleteHealthRecord(record)

    suspend fun saveVaccination(record: VaccinationRecord): Long = dao.insertVaccination(record)
    suspend fun updateVaccination(record: VaccinationRecord) = dao.updateVaccination(record)
    suspend fun deleteVaccination(record: VaccinationRecord) = dao.deleteVaccination(record)

    suspend fun saveMedication(medication: Medication): Long = dao.insertMedication(medication)
    suspend fun updateMedication(medication: Medication) = dao.updateMedication(medication)
    suspend fun deleteMedication(medication: Medication) = dao.deleteMedication(medication)
    suspend fun logMedicationDose(history: MedicationHistory): Long = dao.insertMedicationHistory(history)

    suspend fun saveFeedingSchedule(schedule: FeedingSchedule): Long = dao.insertFeedingSchedule(schedule)
    suspend fun deleteFeedingSchedule(schedule: FeedingSchedule) = dao.deleteFeedingSchedule(schedule)
    suspend fun logFeedingHistory(history: FeedingHistory): Long = dao.insertFeedingHistory(history)

    suspend fun saveGroomingRecord(record: GroomingRecord): Long = dao.insertGroomingRecord(record)
    suspend fun updateGroomingRecord(record: GroomingRecord) = dao.updateGroomingRecord(record)
    suspend fun deleteGroomingRecord(record: GroomingRecord) = dao.deleteGroomingRecord(record)

    suspend fun saveAppointment(appointment: Appointment): Long = dao.insertAppointment(appointment)
    suspend fun updateAppointment(appointment: Appointment) = dao.updateAppointment(appointment)
    suspend fun deleteAppointment(appointment: Appointment) = dao.deleteAppointment(appointment)

    suspend fun saveActivityRecord(record: ActivityRecord): Long = dao.insertActivityRecord(record)
    suspend fun deleteActivityRecord(record: ActivityRecord) = dao.deleteActivityRecord(record)

    suspend fun saveTrainingGoal(goal: TrainingGoal): Long = dao.insertTrainingGoal(goal)
    suspend fun updateTrainingGoal(goal: TrainingGoal) = dao.updateTrainingGoal(goal)
    suspend fun deleteTrainingGoal(goal: TrainingGoal) = dao.deleteTrainingGoal(goal)

    suspend fun logTrainingSessionAndAdvanceGoal(
        goal: TrainingGoal,
        durationMinutes: Int,
        rating: Int,
        rewardUsed: String,
        notes: String
    ) = database.withTransaction {
        dao.insertTrainingSession(
            TrainingSession(
                goalId = goal.id,
                petId = goal.petId,
                dateMillis = System.currentTimeMillis(),
                durationMinutes = durationMinutes,
                successRating = rating,
                rewardUsed = rewardUsed,
                notes = notes
            )
        )
        val newCompleted = goal.completedSessions + 1
        val target = goal.targetSessions.coerceAtLeast(1)
        val newPercent = ((newCompleted.toDouble() / target.toDouble()) * 100.0).toInt().coerceIn(0, 100)
        dao.updateTrainingGoal(
            goal.copy(
                completedSessions = newCompleted,
                masteryPercent = newPercent,
                isMastered = newPercent >= 100
            )
        )
    }

    suspend fun saveExpense(expense: Expense): Long = dao.insertExpense(expense)
    suspend fun updateExpense(expense: Expense) = dao.updateExpense(expense)
    suspend fun deleteExpense(expense: Expense) = dao.deleteExpense(expense)

    suspend fun saveDocument(doc: PetDocument): Long = dao.insertDocument(doc)
    suspend fun updateDocument(doc: PetDocument) = dao.updateDocument(doc)
    suspend fun deleteDocument(doc: PetDocument) = dao.deleteDocument(doc)

    suspend fun saveReminder(reminder: Reminder): Long = dao.insertReminder(reminder)
    suspend fun updateReminder(reminder: Reminder) = dao.updateReminder(reminder)
    suspend fun deleteReminder(reminder: Reminder) = dao.deleteReminder(reminder)

    suspend fun saveShoppingItem(item: ShoppingItem): Long = dao.insertShoppingItem(item)
    suspend fun updateShoppingItem(item: ShoppingItem) = dao.updateShoppingItem(item)
    suspend fun deleteShoppingItem(item: ShoppingItem) = dao.deleteShoppingItem(item)

    suspend fun moveShoppingItemToExpense(item: ShoppingItem) = database.withTransaction {
        val totalCost = (item.estimatedPrice * item.quantity).coerceAtLeast(0.0)
        val mappedExpenseCategory = when (item.category) {
            "Food", "Treats" -> "Food"
            "Toys" -> "Toys"
            "Grooming products" -> "Grooming"
            "Medication supplies" -> "Medication"
            "Bedding", "Accessories" -> "Accessories"
            else -> "Other"
        }
        dao.insertExpense(
            Expense(
                petId = item.petId,
                title = "${item.productName} (x${item.quantity})",
                category = mappedExpenseCategory,
                amount = totalCost,
                dateMillis = System.currentTimeMillis(),
                paymentMethod = "Shopping List",
                notes = item.notes.ifBlank { "Converted from Petora Shopping List" }
            )
        )
        dao.updateShoppingItem(
            item.copy(
                isPurchased = true,
                purchasedAtMillis = System.currentTimeMillis(),
                movedToExpense = true
            )
        )
    }

    suspend fun saveJournal(journal: PetJournal): Long = dao.insertJournal(journal)
    suspend fun updateJournal(journal: PetJournal) = dao.updateJournal(journal)
    suspend fun deleteJournal(journal: PetJournal) = dao.deleteJournal(journal)

    suspend fun upsertGuideBookmark(bookmark: CareGuideBookmark) = dao.upsertGuideBookmark(bookmark)

    suspend fun saveUserPreferences(prefs: UserPreferences) = dao.saveUserPreferences(prefs)
    suspend fun getUserPreferencesOnce(): UserPreferences = dao.getUserPreferencesOnce() ?: UserPreferences()

    // Full Backup & Restore
    suspend fun exportFullBackupJson(): String {
        val payload = PetoraFullBackupPayload(
            pets = dao.getAllPetsOnce(),
            healthRecords = dao.getAllHealthRecordsOnce(),
            vaccinations = dao.getAllVaccinationsOnce(),
            medications = dao.getAllMedicationsOnce(),
            medicationSchedules = dao.getAllMedicationSchedulesOnce(),
            medicationHistory = dao.getAllMedicationHistoryOnce(),
            feedingSchedules = dao.getAllFeedingSchedulesOnce(),
            feedingHistory = dao.getAllFeedingHistoryOnce(),
            groomingRecords = dao.getAllGroomingRecordsOnce(),
            appointments = dao.getAllAppointmentsOnce(),
            activities = dao.getAllActivitiesOnce(),
            trainingGoals = dao.getAllTrainingGoalsOnce(),
            trainingSessions = dao.getAllTrainingSessionsOnce(),
            expenses = dao.getAllExpensesOnce(),
            documents = dao.getAllDocumentsOnce(),
            reminders = dao.getAllRemindersOnce(),
            shoppingItems = dao.getAllShoppingItemsOnce(),
            journals = dao.getAllJournalsOnce(),
            bookmarks = dao.getAllGuideBookmarksOnce(),
            userPreferences = dao.getUserPreferencesOnce()
        )
        return PetoraStorageManager.serializeBackup(payload)
    }

    suspend fun restoreFromBackupJson(json: String): Boolean {
        val payload = PetoraStorageManager.deserializeBackup(json) ?: return false
        database.withTransaction {
            dao.deleteAllPets()
            dao.deleteAllExpenses()
            dao.deleteAllDocuments()
            dao.deleteAllReminders()
            dao.deleteAllShoppingItems()
            dao.deleteAllBookmarks()

            payload.pets.forEach { dao.insertPet(it) }
            payload.healthRecords.forEach { dao.insertHealthRecord(it) }
            payload.vaccinations.forEach { dao.insertVaccination(it) }
            payload.medications.forEach { dao.insertMedication(it) }
            payload.medicationSchedules.forEach { dao.insertMedicationSchedule(it) }
            payload.medicationHistory.forEach { dao.insertMedicationHistory(it) }
            payload.feedingSchedules.forEach { dao.insertFeedingSchedule(it) }
            payload.feedingHistory.forEach { dao.insertFeedingHistory(it) }
            payload.groomingRecords.forEach { dao.insertGroomingRecord(it) }
            payload.appointments.forEach { dao.insertAppointment(it) }
            payload.activities.forEach { dao.insertActivityRecord(it) }
            payload.trainingGoals.forEach { dao.insertTrainingGoal(it) }
            payload.trainingSessions.forEach { dao.insertTrainingSession(it) }
            payload.expenses.forEach { dao.insertExpense(it) }
            payload.documents.forEach { dao.insertDocument(it) }
            payload.reminders.forEach { dao.insertReminder(it) }
            payload.shoppingItems.forEach { dao.insertShoppingItem(it) }
            payload.journals.forEach { dao.insertJournal(it) }
            payload.bookmarks.forEach { dao.upsertGuideBookmark(it) }
            payload.userPreferences?.let { dao.saveUserPreferences(it) }
        }
        return true
    }

    suspend fun deleteAllUserData() = database.withTransaction {
        dao.deleteAllPets()
        dao.deleteAllExpenses()
        dao.deleteAllDocuments()
        dao.deleteAllReminders()
        dao.deleteAllShoppingItems()
        dao.deleteAllBookmarks()
        val currentPrefs = dao.getUserPreferencesOnce() ?: UserPreferences()
        dao.saveUserPreferences(currentPrefs.copy(selectedPetId = null))
    }

    suspend fun deleteAccountAndAllData() = database.withTransaction {
        dao.deleteAllPets()
        dao.deleteAllExpenses()
        dao.deleteAllDocuments()
        dao.deleteAllReminders()
        dao.deleteAllShoppingItems()
        dao.deleteAllBookmarks()
        val currentPrefs = dao.getUserPreferencesOnce() ?: UserPreferences()
        dao.saveUserPreferences(
            UserPreferences(
                id = 1,
                ownerName = "Pet Parent",
                ownerEmail = "",
                ownerPhone = "",
                selectedPetId = null,
                themeMode = currentPrefs.themeMode,
                accentPalette = currentPrefs.accentPalette,
                languageCode = currentPrefs.languageCode,
                currencySymbol = currentPrefs.currencySymbol,
                currencyCode = currentPrefs.currencyCode,
                isLoggedIn = false,
                loginMode = "NONE",
                accountPasswordHash = "",
                acceptedTermsAndPrivacyAtMillis = null,
                privacyPolicyGithubUrl = currentPrefs.privacyPolicyGithubUrl,
                termsGithubUrl = currentPrefs.termsGithubUrl,
                deleteAccountGithubUrl = currentPrefs.deleteAccountGithubUrl,
                deleteDataGithubUrl = currentPrefs.deleteDataGithubUrl
            )
        )
    }
}
