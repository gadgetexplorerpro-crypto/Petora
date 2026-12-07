package com.example.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
@Entity(tableName = "pets")
data class Pet(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val photoUri: String? = null,
    val type: String, // Dog, Cat, Bird, Rabbit, Hamster, Guinea Pig, Fish, Turtle, Reptile, Horse, Other
    val breed: String = "",
    val gender: String = "Unknown", // Male, Female, Unknown
    val dateOfBirthMillis: Long,
    val adoptionDateMillis: Long? = null,
    val weightKg: Double = 0.0,
    val color: String = "",
    val identificationNumber: String = "",
    val microchipNumber: String = "",
    val isNeuteredSpayed: Boolean = false,
    val allergies: String = "",
    val medicalConditions: String = "",
    val foodPreferences: String = "",
    val veterinarianName: String = "",
    val veterinarianClinic: String = "",
    val veterinarianPhone: String = "",
    val emergencyContactName: String = "",
    val emergencyContactPhone: String = "",
    val notes: String = "",
    val isArchived: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
@Entity(
    tableName = "health_records",
    foreignKeys = [
        ForeignKey(
            entity = Pet::class,
            parentColumns = ["id"],
            childColumns = ["petId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("petId")]
)
data class HealthRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val petId: Long,
    val recordType: String, // Medical, Illness, Injury, Allergy, Weight, Temperature, Vet Visit, Prescription, Note
    val title: String,
    val description: String = "",
    val dateMillis: Long,
    val clinicName: String = "",
    val veterinarianName: String = "",
    val cost: Double = 0.0,
    val weightKg: Double? = null,
    val temperatureCelsius: Double? = null,
    val attachmentUri: String? = null,
    val notes: String = ""
)

@JsonClass(generateAdapter = true)
@Entity(
    tableName = "vaccinations",
    foreignKeys = [
        ForeignKey(
            entity = Pet::class,
            parentColumns = ["id"],
            childColumns = ["petId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("petId")]
)
data class VaccinationRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val petId: Long,
    val vaccineName: String,
    val dateAdministeredMillis: Long,
    val nextDueDateMillis: Long? = null,
    val veterinarian: String = "",
    val clinic: String = "",
    val batchNumber: String = "",
    val cost: Double = 0.0,
    val notes: String = "",
    val attachmentUri: String? = null,
    val isCompleted: Boolean = true
)

@JsonClass(generateAdapter = true)
@Entity(
    tableName = "medications",
    foreignKeys = [
        ForeignKey(
            entity = Pet::class,
            parentColumns = ["id"],
            childColumns = ["petId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("petId")]
)
data class Medication(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val petId: Long,
    val medicationName: String,
    val dosageAsPrescribed: String,
    val frequency: String, // Daily, Twice Daily, Every 8 Hours, Weekly, Custom
    val startDateMillis: Long,
    val endDateMillis: Long? = null,
    val administrationInstructions: String = "",
    val prescribingVeterinarian: String = "",
    val reminderTimeHour: Int = 9,
    val reminderTimeMinute: Int = 0,
    val isActive: Boolean = true,
    val notes: String = ""
)

@JsonClass(generateAdapter = true)
@Entity(
    tableName = "medication_schedules",
    foreignKeys = [
        ForeignKey(
            entity = Medication::class,
            parentColumns = ["id"],
            childColumns = ["medicationId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("medicationId")]
)
data class MedicationSchedule(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val medicationId: Long,
    val petId: Long,
    val timeHour: Int,
    val timeMinute: Int,
    val label: String = "Morning Dose",
    val isEnabled: Boolean = true
)

@JsonClass(generateAdapter = true)
@Entity(
    tableName = "medication_history",
    foreignKeys = [
        ForeignKey(
            entity = Medication::class,
            parentColumns = ["id"],
            childColumns = ["medicationId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("medicationId"), Index("petId")]
)
data class MedicationHistory(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val medicationId: Long,
    val petId: Long,
    val medicationNameSnapshot: String,
    val scheduledOrRecordedMillis: Long,
    val status: String, // GIVEN, MISSED, SKIPPED
    val notes: String = ""
)

@JsonClass(generateAdapter = true)
@Entity(
    tableName = "feeding_schedules",
    foreignKeys = [
        ForeignKey(
            entity = Pet::class,
            parentColumns = ["id"],
            childColumns = ["petId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("petId")]
)
data class FeedingSchedule(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val petId: Long,
    val mealType: String, // Breakfast, Lunch, Dinner, Snacks, Custom
    val timeHour: Int,
    val timeMinute: Int,
    val foodName: String,
    val foodCategory: String, // Dry Kibble, Wet Food, Fresh/Raw, Hay/Greens, Seeds/Pellets, Treats, Other
    val portionAmount: String, // e.g., "120g" or "1 cup"
    val frequency: String = "Daily",
    val foodBrand: String = "",
    val reminderEnabled: Boolean = true,
    val notes: String = ""
)

@JsonClass(generateAdapter = true)
@Entity(
    tableName = "feeding_history",
    foreignKeys = [
        ForeignKey(
            entity = Pet::class,
            parentColumns = ["id"],
            childColumns = ["petId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("petId")]
)
data class FeedingHistory(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val petId: Long,
    val scheduleId: Long? = null,
    val mealType: String,
    val foodConsumed: String,
    val portionConsumed: String,
    val waterIntakeMl: Int = 0,
    val timestampMillis: Long = System.currentTimeMillis(),
    val notes: String = ""
)

@JsonClass(generateAdapter = true)
@Entity(
    tableName = "grooming_records",
    foreignKeys = [
        ForeignKey(
            entity = Pet::class,
            parentColumns = ["id"],
            childColumns = ["petId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("petId")]
)
data class GroomingRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val petId: Long,
    val activityType: String, // Bathing, Brushing, Nail Trimming, Haircut, Ear Cleaning, Dental Care, Coat Maintenance, Custom
    val lastGroomingDateMillis: Long,
    val nextGroomingDateMillis: Long? = null,
    val frequencyDays: Int = 14,
    val cost: Double = 0.0,
    val groomerOrSalon: String = "",
    val reminderEnabled: Boolean = true,
    val notes: String = ""
)

@JsonClass(generateAdapter = true)
@Entity(
    tableName = "appointments",
    foreignKeys = [
        ForeignKey(
            entity = Pet::class,
            parentColumns = ["id"],
            childColumns = ["petId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("petId")]
)
data class Appointment(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val petId: Long,
    val purpose: String,
    val dateTimeMillis: Long,
    val clinicName: String,
    val clinicAddress: String = "",
    val clinicPhone: String = "",
    val veterinarianName: String = "",
    val status: String = "UPCOMING", // UPCOMING, COMPLETED, CANCELLED, RESCHEDULED
    val cost: Double = 0.0,
    val notes: String = "",
    val reportAttachmentUri: String? = null
)

@JsonClass(generateAdapter = true)
@Entity(
    tableName = "activity_records",
    foreignKeys = [
        ForeignKey(
            entity = Pet::class,
            parentColumns = ["id"],
            childColumns = ["petId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("petId")]
)
data class ActivityRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val petId: Long,
    val activityType: String, // Walk, Playtime, Training, Exercise, Outdoor Activity, Indoor Play, Custom
    val dateMillis: Long,
    val startTimeFormatted: String,
    val durationMinutes: Int,
    val distanceKm: Double? = null,
    val expenseAmount: Double = 0.0,
    val notes: String = ""
)

@JsonClass(generateAdapter = true)
@Entity(
    tableName = "training_goals",
    foreignKeys = [
        ForeignKey(
            entity = Pet::class,
            parentColumns = ["id"],
            childColumns = ["petId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("petId")]
)
data class TrainingGoal(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val petId: Long,
    val commandOrSkill: String, // Sit, Stay, Come, Down, Leave It, Recall, Litter Box, Step Up, Custom
    val category: String = "Obedience",
    val targetSessions: Int = 10,
    val completedSessions: Int = 0,
    val masteryPercent: Int = 0, // 0..100
    val isMastered: Boolean = false,
    val preferredReward: String = "",
    val scheduleText: String = "Daily 10 mins",
    val behaviorNotes: String = ""
)

@JsonClass(generateAdapter = true)
@Entity(
    tableName = "training_sessions",
    foreignKeys = [
        ForeignKey(
            entity = TrainingGoal::class,
            parentColumns = ["id"],
            childColumns = ["goalId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("goalId"), Index("petId")]
)
data class TrainingSession(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val goalId: Long,
    val petId: Long,
    val dateMillis: Long,
    val durationMinutes: Int,
    val successRating: Int, // 1..5
    val rewardUsed: String = "",
    val notes: String = ""
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "expenses", indices = [Index("petId")])
data class Expense(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val petId: Long? = null, // null means shared/general pet expense
    val title: String,
    val category: String, // Food, Veterinary visits, Medication, Vaccination, Grooming, Toys, Accessories, Training, Boarding, Insurance, Other
    val amount: Double,
    val dateMillis: Long,
    val paymentMethod: String = "Card",
    val receiptPhotoUri: String? = null,
    val notes: String = ""
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "pet_documents", indices = [Index("petId")])
data class PetDocument(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val petId: Long? = null,
    val title: String,
    val category: String, // Vaccination certificates, Medical reports, Prescriptions, Adoption documents, Registration certificates, Insurance documents, Purchase records, Other
    val fileUri: String,
    val mimeType: String = "image/jpeg", // image/jpeg, application/pdf
    val addedDateMillis: Long = System.currentTimeMillis(),
    val notes: String = ""
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "reminders", indices = [Index("petId")])
data class Reminder(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val petId: Long? = null,
    val title: String,
    val category: String, // Feeding, Medication, Vaccination, Grooming, Vet appointments, Walking, Training, Custom
    val scheduledDateTimeMillis: Long,
    val recurrence: String = "NONE", // NONE, DAILY, WEEKLY, MONTHLY
    val isCompleted: Boolean = false,
    val completedAtMillis: Long? = null,
    val notes: String = ""
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "shopping_items")
data class ShoppingItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val petId: Long? = null,
    val productName: String,
    val category: String, // Food, Treats, Toys, Grooming products, Bedding, Accessories, Medication supplies, Other
    val quantity: Int = 1,
    val estimatedPrice: Double = 0.0,
    val priority: String = "Normal", // High, Normal, Low
    val isPurchased: Boolean = false,
    val purchasedAtMillis: Long? = null,
    val movedToExpense: Boolean = false,
    val notes: String = ""
)

@JsonClass(generateAdapter = true)
@Entity(
    tableName = "pet_journals",
    foreignKeys = [
        ForeignKey(
            entity = Pet::class,
            parentColumns = ["id"],
            childColumns = ["petId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("petId")]
)
data class PetJournal(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val petId: Long,
    val title: String,
    val entryType: String, // Milestone, Birthday, Adoption Anniversary, Memory, Photo Album, Journal
    val content: String,
    val dateMillis: Long = System.currentTimeMillis(),
    val photoUri: String? = null,
    val isFavorite: Boolean = false
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "care_guide_bookmarks")
data class CareGuideBookmark(
    @PrimaryKey val guideId: String,
    val isBookmarked: Boolean = false,
    val isFavorite: Boolean = false,
    val lastReadMillis: Long? = null
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "user_preferences")
data class UserPreferences(
    @PrimaryKey val id: Int = 1,
    val ownerName: String = "Pet Parent",
    val ownerEmail: String = "",
    val ownerPhone: String = "",
    val selectedPetId: Long? = null,
    val themeMode: String = "SYSTEM", // SYSTEM, LIGHT, DARK
    val accentPalette: String = "LAVENDER", // LAVENDER, BOTANICAL, OCEAN
    val languageCode: String = "en",
    val currencySymbol: String = "$",
    val currencyCode: String = "USD",
    val notificationsEnabled: Boolean = true,
    val feedingNotifications: Boolean = true,
    val medicationNotifications: Boolean = true,
    val appointmentNotifications: Boolean = true,
    val appLockEnabled: Boolean = false,
    val appLockPin: String = "",
    val isProSubscriber: Boolean = false,
    val activeSubscriptionSku: String? = null,
    val subscriptionPurchaseToken: String? = null,
    val subscriptionExpiryMillis: Long? = null,
    val isLoggedIn: Boolean = false,
    val loginMode: String = "NONE", // NONE, ACCOUNT, GUEST
    val accountPasswordHash: String = "",
    val acceptedTermsAndPrivacyAtMillis: Long? = null,
    val privacyPolicyGithubUrl: String = com.example.util.PetoraLegalConfig.PRIVACY_POLICY_GITHUB_URL,
    val termsGithubUrl: String = com.example.util.PetoraLegalConfig.TERMS_GITHUB_URL,
    val deleteAccountGithubUrl: String = com.example.util.PetoraLegalConfig.DELETE_ACCOUNT_GITHUB_URL,
    val deleteDataGithubUrl: String = com.example.util.PetoraLegalConfig.DELETE_DATA_GITHUB_URL
)
