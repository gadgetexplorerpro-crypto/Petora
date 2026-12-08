package com.example.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import java.security.MessageDigest

object PetoraLegalConfig {
    const val PRIVACY_POLICY_GITHUB_URL =
        "https://github.com/gadgetexplorerpro-crypto/Petora/blob/main/PRIVACY_POLICY.md"
    const val TERMS_GITHUB_URL =
        "https://github.com/gadgetexplorerpro-crypto/Petora/blob/main/TERMS_AND_CONDITIONS.md"
    const val DELETE_ACCOUNT_GITHUB_URL =
        "https://github.com/gadgetexplorerpro-crypto/Petora/blob/main/DELETE_ACCOUNT.md"
    const val DELETE_DATA_GITHUB_URL =
        "https://github.com/gadgetexplorerpro-crypto/Petora/blob/main/DELETE_DATA.md"

    fun isPlaceholderGithubUrl(url: String): Boolean =
        url.isBlank() || url.contains("github.com/petora-care/petora-legal", ignoreCase = true)

    /**
     * Converts a user's GitHub repository URL (e.g. https://github.com/user/repo)
     * into all 4 legal document URLs pointing to /blob/main/legal/<FILE>.md.
     */
    fun buildUrlsFromGithubRepo(repoUrl: String, branch: String = "main"): List<String>? {
        val cleaned = repoUrl.trim().removeSuffix("/")
        if (cleaned.isBlank()) return null
        val normalized = if (cleaned.startsWith("http://") || cleaned.startsWith("https://")) {
            cleaned
        } else {
            "https://$cleaned"
        }
        val baseRepo = normalized.substringBefore("/blob/").substringBefore("/tree/").removeSuffix(".git")
        if (!baseRepo.contains("github.com/")) return null
        return listOf(
            "$baseRepo/blob/$branch/legal/PRIVACY_POLICY.md",
            "$baseRepo/blob/$branch/legal/TERMS_AND_CONDITIONS.md",
            "$baseRepo/blob/$branch/legal/DELETE_ACCOUNT.md",
            "$baseRepo/blob/$branch/legal/DELETE_DATA.md"
        )
    }

    fun buildGithubPagesUrlsFromRepo(repoUrl: String): List<String>? {
        val cleaned = repoUrl.trim().removeSuffix("/")
        if (cleaned.isBlank()) return null
        val normalized = if (cleaned.startsWith("http://") || cleaned.startsWith("https://")) {
            cleaned
        } else {
            "https://$cleaned"
        }
        val baseRepo = normalized.substringBefore("/blob/").substringBefore("/tree/").removeSuffix(".git")
        val pathPart = baseRepo.substringAfter("github.com/", missingDelimiterValue = "")
        val segments = pathPart.split("/").filter { it.isNotBlank() }
        if (segments.size < 2) return null
        val owner = segments[0].lowercase()
        val repo = segments[1]
        val pagesBase = "https://$owner.github.io/$repo"
        return listOf(
            "$pagesBase/privacy-policy.html",
            "$pagesBase/terms.html",
            "$pagesBase/delete-account.html",
            "$pagesBase/delete-data.html"
        )
    }

    val privacyPolicySections: List<Pair<String, String>> = listOf(
        "1. Authentication & Offline-First Local Storage" to
            "Petora uses Google Sign-In (Firebase Authentication) when you sign in with Google, or lets you use offline Guest Mode. All pet profiles, health records, vaccination certificates, medications, feeding logs, expenses, journals, and uploaded documents are stored locally on your Android device in a private Room SQLite database and app-private storage.",
        "2. Data We Collect & How It Is Used" to
            "Basic Google account details (display name, email, photo URL) are used solely to verify and personalize your session. Pet records, medical logs, photos, and PDFs stay on your device to power trackers, reminders, and reports. Petora does not sell or upload your pet records to third-party advertisers.",
        "3. Permissions & Device Access" to
            "Petora uses Internet access for Google Sign-In and Play Billing, uses the zero-permission Android Photo Picker and Document Picker for attachments, and requests optional POST_NOTIFICATIONS solely for local WorkManager care reminders.",
        "4. Google Play Billing" to
            "If you choose to subscribe to Petora Pro, payment processing and subscription verification are handled directly by Google Play Billing. Petora does not collect or store your payment card details.",
        "5. Account & Data Deletion Rights" to
            "You can permanently delete your account or wipe all stored pet data at any time inside the Petora app (via the Login screen or Profile & Settings), or contact gadgetexplorerpro@gmail.com for assistance."
    )

    val termsSections: List<Pair<String, String>> = listOf(
        "1. Acceptance of Terms" to
            "By signing in with Google, continuing as Guest, or using Petora ('Everything Your Pet Needs, In One Place.'), you agree to these Terms & Conditions and our Privacy Policy.",
        "2. Recordkeeping & Educational Purpose Only" to
            "Petora is a pet care organization, scheduling, and general educational tool. Petora does NOT provide veterinary diagnosis, clinical advice, or medication prescriptions. Always consult a licensed veterinarian if your pet appears ill, injured, or in distress.",
        "3. User Responsibilities & Local Backups" to
            "Because Petora stores pet records locally on your device, you are responsible for maintaining backups (via Profile & Settings > Backup / Restore) before uninstalling the app or switching devices.",
        "4. Petora Pro Subscriptions" to
            "Petora Free supports up to 2 active pet profiles and 5 Vault documents. Petora Pro subscriptions (Monthly, Annual, or Lifetime) are billed through Google Play and may be managed or canceled anytime in Google Play Store > Subscriptions.",
        "5. Termination & Deletion" to
            "You may stop using Petora and permanently delete your account or data at any time using the in-app deletion controls or the published deletion instructions."
    )

    val deleteAccountSections: List<Pair<String, String>> = listOf(
        "What Happens When You Delete Your Account" to
            "Deleting your Petora account permanently disconnects your Google Sign-In Firebase session and removes your local profile (owner name, email, phone, and App Lock PIN) along with every pet profile, health record, vaccination, medication, feeding plan, expense, reminder, journal, and Vault file stored on this device.",
        "Google Play Subscriptions" to
            "Deleting your app account does not automatically cancel an active Google Play subscription. Please cancel any active Petora Pro subscription directly in Google Play Store > Subscriptions.",
        "External Web Deletion Request" to
            "You can also email gadgetexplorerpro@gmail.com from your Google account email to request deletion of your Firebase Auth record, or publish the included legal/ or docs/ files from your GitHub repository for Play Console."
    )

    val deleteDataSections: List<Pair<String, String>> = listOf(
        "Delete All Stored Pet Data (Keep Account)" to
            "You can clear all stored pets, health timelines, vaccinations, medications, feeding logs, expenses, shopping items, reminders, and local Vault documents while keeping your Petora account signed in so you can start fresh.",
        "Full Wipe & Cache Cleanup" to
            "Temporary image caches and exported files in app-private storage are also cleared immediately with zero external server retention.",
        "Public Data Deletion Policy URL" to
            "Complete Data Deletion instructions are included in this repository (legal/DELETE_DATA.md and docs/delete-data.html) ready for GitHub / GitHub Pages."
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
