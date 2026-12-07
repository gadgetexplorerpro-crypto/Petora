package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        Pet::class,
        HealthRecord::class,
        VaccinationRecord::class,
        Medication::class,
        MedicationSchedule::class,
        MedicationHistory::class,
        FeedingSchedule::class,
        FeedingHistory::class,
        GroomingRecord::class,
        Appointment::class,
        ActivityRecord::class,
        TrainingGoal::class,
        TrainingSession::class,
        Expense::class,
        PetDocument::class,
        Reminder::class,
        ShoppingItem::class,
        PetJournal::class,
        CareGuideBookmark::class,
        UserPreferences::class
    ],
    version = 2,
    exportSchema = false
)
abstract class PetoraDatabase : RoomDatabase() {
    abstract fun petoraDao(): PetoraDao

    companion object {
        @Volatile
        private var INSTANCE: PetoraDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE user_preferences ADD COLUMN isLoggedIn INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE user_preferences ADD COLUMN loginMode TEXT NOT NULL DEFAULT 'NONE'")
                db.execSQL("ALTER TABLE user_preferences ADD COLUMN accountPasswordHash TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE user_preferences ADD COLUMN acceptedTermsAndPrivacyAtMillis INTEGER")
                db.execSQL(
                    "ALTER TABLE user_preferences ADD COLUMN privacyPolicyGithubUrl TEXT NOT NULL DEFAULT '${com.example.util.PetoraLegalConfig.PRIVACY_POLICY_GITHUB_URL}'"
                )
                db.execSQL(
                    "ALTER TABLE user_preferences ADD COLUMN termsGithubUrl TEXT NOT NULL DEFAULT '${com.example.util.PetoraLegalConfig.TERMS_GITHUB_URL}'"
                )
                db.execSQL(
                    "ALTER TABLE user_preferences ADD COLUMN deleteAccountGithubUrl TEXT NOT NULL DEFAULT '${com.example.util.PetoraLegalConfig.DELETE_ACCOUNT_GITHUB_URL}'"
                )
                db.execSQL(
                    "ALTER TABLE user_preferences ADD COLUMN deleteDataGithubUrl TEXT NOT NULL DEFAULT '${com.example.util.PetoraLegalConfig.DELETE_DATA_GITHUB_URL}'"
                )
            }
        }

        fun getDatabase(context: Context): PetoraDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    PetoraDatabase::class.java,
                    "petora_offline.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
