package com.example.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import java.security.MessageDigest

object PetoraLegalConfig {
    const val PRIVACY_POLICY_GITHUB_URL =
        "https://github.com/petora-care/petora-legal/blob/main/PRIVACY_POLICY.md"
    const val TERMS_GITHUB_URL =
        "https://github.com/petora-care/petora-legal/blob/main/TERMS_AND_CONDITIONS.md"
    const val DELETE_ACCOUNT_GITHUB_URL =
        "https://github.com/petora-care/petora-legal/blob/main/DELETE_ACCOUNT.md"
    const val DELETE_DATA_GITHUB_URL =
        "https://github.com/petora-care/petora-legal/blob/main/DELETE_DATA.md"

    val privacyPolicySections: List<Pair<String, String>> = listOf(
        "1. Offline-First & Local Data Storage" to
            "Petora stores your personal profile details, pet profiles, health records, vaccination certificates, medications, feeding logs, expenses, journals, and uploaded documents locally on your Android device using a private Room SQLite database and app-private file storage.",
        "2. Data We Collect & How It Is Used" to
            "Information you enter (such as pet parent name, local email, phone number, pet names, breed, medical history, and photos/PDFs) is used strictly to power Petora's in-app care trackers, reminders, and reports. Petora does not sell, rent, or upload your private pet records to third-party servers.",
        "3. Permissions & Device Access" to
            "Petora uses the zero-permission Android Photo Picker and Document Picker for attaching pet photos and PDFs, and requests POST_NOTIFICATIONS (optional) solely to deliver local WorkManager care reminders for feeding, medications, and veterinary appointments.",
        "4. Google Play Billing" to
            "If you choose to subscribe to Petora Pro, payment processing and subscription verification are handled directly by Google Play Billing. Petora does not collect or store your payment card details.",
        "5. Account & Data Deletion Rights" to
            "You can permanently delete your local account or wipe all stored pet data at any time inside the Petora app (via the Login screen or Profile & Settings) or by following the published deletion guide at our Delete Account / Delete Data URLs on GitHub."
    )

    val termsSections: List<Pair<String, String>> = listOf(
        "1. Acceptance of Terms" to
            "By creating a local profile, signing in, or using Petora ('Everything Your Pet Needs, In One Place.'), you agree to these Terms & Conditions and our Privacy Policy.",
        "2. Recordkeeping & Educational Purpose Only" to
            "Petora is a pet care organization, scheduling, and general educational tool. Petora does NOT provide veterinary diagnosis, clinical advice, or medication prescriptions. Always consult a licensed veterinarian if your pet appears ill, injured, or in distress.",
        "3. User Responsibilities & Local Backups" to
            "Because Petora operates offline-first on your device, you are responsible for maintaining backups (via Settings > Backup / Restore) before uninstalling the app or switching devices.",
        "4. Petora Pro Subscriptions" to
            "Petora Free supports up to 2 active pet profiles and 5 Vault documents. Petora Pro subscriptions (Monthly, Annual, or Lifetime) are billed through Google Play and may be managed or canceled anytime in your Google Play Store account settings.",
        "5. Termination & Deletion" to
            "You may stop using Petora and permanently delete your local account or data at any time using the in-app deletion controls or the instructions linked on GitHub."
    )

    val deleteAccountSections: List<Pair<String, String>> = listOf(
        "What Happens When You Delete Your Account" to
            "Deleting your Petora account permanently removes your local account credentials (name, email, phone, password hash, and App Lock PIN) along with all pet profiles, health records, vaccinations, medications, feeding plans, expenses, reminders, journals, and Vault files stored on this device.",
        "Google Play Subscriptions" to
            "Deleting your local app account does not automatically cancel an active Google Play subscription. Please cancel any active Petora Pro subscription directly in Google Play Store > Subscriptions.",
        "External Web Deletion Request" to
            "In compliance with Google Play Data Safety requirements, our public Account Deletion guide and request instructions are also published at the GitHub URL below."
    )

    val deleteDataSections: List<Pair<String, String>> = listOf(
        "Delete All Stored Pet Data (Keep Account)" to
            "You can clear all stored pets, health timelines, vaccinations, medications, feeding logs, expenses, shopping items, reminders, and local Vault documents while keeping your Petora account signed in so you can start fresh.",
        "Full Wipe & Cache Cleanup" to
            "Temporary image caches and exported files in app-private storage are also cleared when performing a data wipe.",
        "Public Data Deletion Policy URL" to
            "Our complete Data Deletion instructions and retention policy are hosted publicly at the GitHub URL below."
    )

    fun hashPasswordSha256(rawPassword: String): String {
        val bytes = MessageDigest.getInstance("SHA-256")
            .digest(("petora_local_salt_v1:$rawPassword").toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun openExternalUrl(context: Context, url: String): Boolean {
        return try {
            val trimmed = url.trim()
            if (trimmed.isBlank()) return false
            val normalized = if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
                trimmed
            } else {
                "https://$trimmed"
            }
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(normalized)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun copyToClipboard(context: Context, label: String, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
    }
}
