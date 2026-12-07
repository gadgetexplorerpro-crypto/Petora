package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.data.*
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.max

@JsonClass(generateAdapter = true)
data class PetoraFullBackupPayload(
    val exportedAtMillis: Long = System.currentTimeMillis(),
    val appVersion: String = "1.0",
    val pets: List<Pet> = emptyList(),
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
    val bookmarks: List<CareGuideBookmark> = emptyList(),
    val userPreferences: UserPreferences? = null
)

object PetoraFormatters {

    fun calculateAgeSummary(dateOfBirthMillis: Long, currentMillis: Long = System.currentTimeMillis()): String {
        if (dateOfBirthMillis <= 0L || dateOfBirthMillis > currentMillis) return "Newborn"
        val dobCal = Calendar.getInstance().apply { timeInMillis = dateOfBirthMillis }
        val nowCal = Calendar.getInstance().apply { timeInMillis = currentMillis }

        var years = nowCal.get(Calendar.YEAR) - dobCal.get(Calendar.YEAR)
        var months = nowCal.get(Calendar.MONTH) - dobCal.get(Calendar.MONTH)
        val days = nowCal.get(Calendar.DAY_OF_MONTH) - dobCal.get(Calendar.DAY_OF_MONTH)

        if (days < 0) {
            months -= 1
        }
        if (months < 0) {
            years -= 1
            months += 12
        }
        years = max(0, years)
        months = max(0, months)

        return when {
            years == 0 && months == 0 -> {
                val totalDays = max(1L, (currentMillis - dateOfBirthMillis) / (1000L * 60 * 60 * 24))
                "$totalDays day${if (totalDays == 1L) "" else "s"}"
            }
            years == 0 -> "$months mo${if (months == 1) "" else "s"}"
            months == 0 -> "$years yr${if (years == 1) "" else "s"}"
            else -> "$years yr${if (years == 1) "" else "s"} $months mo"
        }
    }

    fun formatDate(millis: Long?): String {
        if (millis == null || millis <= 0L) return "Not set"
        val sdf = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())
        return sdf.format(Date(millis))
    }

    fun formatDateTime(millis: Long?): String {
        if (millis == null || millis <= 0L) return "Not set"
        val sdf = SimpleDateFormat("MMM d, yyyy • h:mm a", Locale.getDefault())
        return sdf.format(Date(millis))
    }

    fun formatTime(hour: Int, minute: Int): String {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
        }
        val sdf = SimpleDateFormat("h:mm a", Locale.getDefault())
        return sdf.format(cal.time)
    }

    fun formatCurrency(amount: Double, symbol: String = "$"): String {
        return "$symbol${String.format(Locale.US, "%.2f", amount)}"
    }

    fun isSameDay(millis1: Long, millis2: Long): Boolean {
        val c1 = Calendar.getInstance().apply { timeInMillis = millis1 }
        val c2 = Calendar.getInstance().apply { timeInMillis = millis2 }
        return c1.get(Calendar.YEAR) == c2.get(Calendar.YEAR) &&
                c1.get(Calendar.DAY_OF_YEAR) == c2.get(Calendar.DAY_OF_YEAR)
    }

    fun isSameMonth(millis1: Long, millis2: Long): Boolean {
        val c1 = Calendar.getInstance().apply { timeInMillis = millis1 }
        val c2 = Calendar.getInstance().apply { timeInMillis = millis2 }
        return c1.get(Calendar.YEAR) == c2.get(Calendar.YEAR) &&
                c1.get(Calendar.MONTH) == c2.get(Calendar.MONTH)
    }
}

object PetoraStorageManager {

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val backupAdapter = moshi.adapter(PetoraFullBackupPayload::class.java).indent("  ")

    fun serializeBackup(payload: PetoraFullBackupPayload): String {
        return backupAdapter.toJson(payload)
    }

    fun deserializeBackup(json: String): PetoraFullBackupPayload? {
        return try {
            backupAdapter.fromJson(json)
        } catch (e: Exception) {
            null
        }
    }

    suspend fun copyAndCompressImageToLocal(context: Context, sourceUri: Uri, prefix: String = "pet_img"): String? =
        withContext(Dispatchers.IO) {
            try {
                val mediaDir = File(context.filesDir, "petora_media").apply { mkdirs() }
                val destFile = File(mediaDir, "${prefix}_${System.currentTimeMillis()}.jpg")
                context.contentResolver.openInputStream(sourceUri)?.use { input ->
                    val options = BitmapFactory.Options().apply { inSampleSize = 2 }
                    val bitmap = BitmapFactory.decodeStream(input, null, options)
                    if (bitmap != null) {
                        FileOutputStream(destFile).use { out ->
                            bitmap.compress(Bitmap.CompressFormat.JPEG, 82, out)
                        }
                        bitmap.recycle()
                        return@withContext destFile.absolutePath
                    }
                }
                // Fallback direct stream copy
                context.contentResolver.openInputStream(sourceUri)?.use { input ->
                    FileOutputStream(destFile).use { output ->
                        input.copyTo(output)
                    }
                }
                destFile.absolutePath
            } catch (e: Exception) {
                sourceUri.toString()
            }
        }

    suspend fun copyDocumentToVault(context: Context, sourceUri: Uri, extension: String = "pdf"): String? =
        withContext(Dispatchers.IO) {
            try {
                val vaultDir = File(context.filesDir, "petora_vault").apply { mkdirs() }
                val destFile = File(vaultDir, "doc_${System.currentTimeMillis()}.$extension")
                context.contentResolver.openInputStream(sourceUri)?.use { input ->
                    FileOutputStream(destFile).use { output ->
                        input.copyTo(output)
                    }
                }
                destFile.absolutePath
            } catch (e: Exception) {
                sourceUri.toString()
            }
        }

    fun calculateLocalStorageBytes(context: Context): Long {
        fun dirSize(dir: File?): Long {
            if (dir == null || !dir.exists()) return 0L
            return dir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
        }
        return dirSize(context.filesDir) + dirSize(context.cacheDir)
    }

    fun clearAppCache(context: Context): Boolean {
        return try {
            context.cacheDir?.deleteRecursively() ?: true
        } catch (e: Exception) {
            false
        }
    }

    fun clearLocalMediaAndVaultFiles(context: Context) {
        try {
            File(context.filesDir, "petora_media").deleteRecursively()
            File(context.filesDir, "petora_vault").deleteRecursively()
            context.cacheDir?.deleteRecursively()
        } catch (_: Exception) {
        }
    }

    fun shareTextOrReport(context: Context, title: String, content: String) {
        try {
            val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val safeName = title.replace(Regex("[^a-zA-Z0-9_-]"), "_").lowercase(Locale.US)
            val file = File(exportDir, "${safeName}_${System.currentTimeMillis()}.txt")
            file.writeText(content)

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )

            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, title)
                putExtra(Intent.EXTRA_TEXT, content)
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, title).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (e: Exception) {
            val fallback = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, title)
                putExtra(Intent.EXTRA_TEXT, content)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(Intent.createChooser(fallback, title).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
    }
}
