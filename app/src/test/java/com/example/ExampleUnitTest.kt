package com.example

import com.example.data.CareGuideCatalog
import com.example.data.Pet
import com.example.data.ShoppingItem
import com.example.util.PetoraFormatters
import com.example.util.PetoraFullBackupPayload
import com.example.util.PetoraStorageManager
import org.junit.Assert.*
import org.junit.Test
import java.util.Calendar

class ExampleUnitTest {

    @Test
    fun calculateAgeSummary_returnsAccurateYearsAndMonths() {
        val nowCal = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 4, 12, 0, 0)
        }
        val dobCal = Calendar.getInstance().apply {
            set(2024, Calendar.AUGUST, 4, 12, 0, 0)
        }
        val summary = PetoraFormatters.calculateAgeSummary(dobCal.timeInMillis, nowCal.timeInMillis)
        assertEquals("2 yrs 4 mo", summary)
    }

    @Test
    fun formatCurrency_respectsSelectedCurrencySymbol() {
        assertEquals("$84.50", PetoraFormatters.formatCurrency(84.5, "$"))
        assertEquals("€120.00", PetoraFormatters.formatCurrency(120.0, "€"))
        assertEquals("£19.99", PetoraFormatters.formatCurrency(19.99, "£"))
    }

    @Test
    fun careGuideCatalog_containsAllTwelveCategoriesAndSafetyNotices() {
        assertEquals(12, CareGuideCatalog.articles.size)
        CareGuideCatalog.articles.forEach { article ->
            assertTrue("Article ${article.id} must have content", article.contentSections.isNotEmpty())
            assertTrue("Article ${article.id} must have a safety note", article.safetyNote.isNotBlank())
        }
    }

    @Test
    fun backupSerializationAndDeserialization_preservesRecords() {
        val samplePet = Pet(
            id = 7L,
            name = "Biscuit",
            type = "Rabbit",
            breed = "Holland Lop",
            dateOfBirthMillis = 1700000000000L,
            weightKg = 1.8
        )
        val sampleShop = ShoppingItem(
            id = 3L,
            petId = 7L,
            productName = "Organic Timothy Hay",
            category = "Food",
            quantity = 2,
            estimatedPrice = 18.50
        )
        val payload = PetoraFullBackupPayload(
            pets = listOf(samplePet),
            shoppingItems = listOf(sampleShop)
        )

        val json = PetoraStorageManager.serializeBackup(payload)
        assertTrue(json.contains("Biscuit"))
        assertTrue(json.contains("Organic Timothy Hay"))

        val restored = PetoraStorageManager.deserializeBackup(json)
        assertNotNull(restored)
        assertEquals(1, restored!!.pets.size)
        assertEquals("Biscuit", restored.pets.first().name)
        assertEquals("Rabbit", restored.pets.first().type)
        assertEquals(1, restored.shoppingItems.size)
    }

    @Test
    fun legalConfig_providesValidGithubUrlsAndCompletePolicySections() {
        val urls = listOf(
            com.example.util.PetoraLegalConfig.PRIVACY_POLICY_GITHUB_URL,
            com.example.util.PetoraLegalConfig.TERMS_GITHUB_URL,
            com.example.util.PetoraLegalConfig.DELETE_ACCOUNT_GITHUB_URL,
            com.example.util.PetoraLegalConfig.DELETE_DATA_GITHUB_URL
        )
        urls.forEach { url ->
            assertTrue("Expected GitHub HTTPS URL: $url", url.startsWith("https://github.com/"))
        }
        assertTrue(com.example.util.PetoraLegalConfig.privacyPolicySections.size >= 4)
        assertTrue(com.example.util.PetoraLegalConfig.termsSections.size >= 4)
        assertTrue(com.example.util.PetoraLegalConfig.deleteAccountSections.isNotEmpty())
        assertTrue(com.example.util.PetoraLegalConfig.deleteDataSections.isNotEmpty())
    }

    @Test
    fun passwordHashing_isDeterministicAndSalted() {
        val hashA = com.example.util.PetoraLegalConfig.hashPasswordSha256("PetoraPass123")
        val hashB = com.example.util.PetoraLegalConfig.hashPasswordSha256("PetoraPass123")
        val hashOther = com.example.util.PetoraLegalConfig.hashPasswordSha256("DifferentPass")

        assertEquals(64, hashA.length)
        assertEquals(hashA, hashB)
        assertNotEquals(hashA, hashOther)
    }
}
