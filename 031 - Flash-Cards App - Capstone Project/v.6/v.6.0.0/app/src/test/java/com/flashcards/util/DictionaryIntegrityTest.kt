package com.flashcards.util

import java.security.KeyPairGenerator
import java.security.Signature
import java.util.Base64
import org.junit.Assert.assertEquals
import org.junit.Test

/** The hash and the signature format of dictionaries.db (db_meta.py is the other side of the contract). */
class DictionaryIntegrityTest {
    /** The rows of the fixture that expected_digest.py gave to db_meta.content_digest (card rows NOT in the order of the ids on purpose: the caller orders). */
    private val rows = mapOf(
        "dictionary" to listOf(listOf("0", "De_Ru", "2")),
        "part_of_speech" to listOf(listOf("1", "noun", "noun")),
        "card" to listOf(listOf("1", "x", "1", "я", "0", "0", "0", "0"), listOf("2", "Ärger", "1", "гнев", "0", "0", "0", "0")),
        "white_list" to listOf(listOf("1", "2020", "3")),
        "expansion" to listOf(listOf("1", "Full", "Полн", null)),
    )
    private val pythonDigest = "a57342b6e5edb4ee0ae1cca20c3ee318929ffb00d30d73a64c53ccf06ed65dab"
    private val keys = KeyPairGenerator.getInstance("RSA").apply { initialize(2048) }.generateKeyPair()

    private fun digest() = DictionaryIntegrity.digest { table, _ -> rows.getValue(table).asSequence() }

    private fun meta(digest: String, signed: Boolean): Map<String, String> {
        val m = mutableMapOf("format" to "flashcards-db-v1", "version" to "14", "license" to "CC-BY-SA-4.0",
            "credit" to "FlashCards dictionaries, Vitaly Emeliyanov", "content_sha256" to digest)
        if (signed) m["signature"] = Base64.getEncoder().encodeToString(
            Signature.getInstance("SHA256withRSA").run { initSign(keys.private); update(DictionaryIntegrity.message(m)); sign() })
        return m
    }

    @Test
    fun hashEqualsThePythonHash() = assertEquals(pythonDigest, digest())

    @Test
    fun goodSignatureIsSigned() = assertEquals(DictionaryIntegrity.Status.SIGNED, DictionaryIntegrity.check(meta(pythonDigest, true), digest(), keys.public))

    @Test
    fun noSignatureIsUnsigned() = assertEquals(DictionaryIntegrity.Status.UNSIGNED, DictionaryIntegrity.check(meta(pythonDigest, false), digest(), keys.public))

    @Test
    fun changedContentIsDamaged() {
        val changed = DictionaryIntegrity.digest { table, _ -> rows.getValue(table).map { r -> r.map { it?.replace("x", "y") } }.asSequence() }
        assertEquals(DictionaryIntegrity.Status.DAMAGED, DictionaryIntegrity.check(meta(pythonDigest, true), changed, keys.public))
    }

    @Test
    fun changedMetaIsDamaged() {
        val m = meta(pythonDigest, true).toMutableMap().apply { put("license", "CC0-1.0") }
        assertEquals(DictionaryIntegrity.Status.DAMAGED, DictionaryIntegrity.check(m, digest(), keys.public))
    }

    @Test
    fun otherKeyIsDamaged() {
        val other = KeyPairGenerator.getInstance("RSA").apply { initialize(2048) }.generateKeyPair().public
        assertEquals(DictionaryIntegrity.Status.DAMAGED, DictionaryIntegrity.check(meta(pythonDigest, true), digest(), other))
    }
}
