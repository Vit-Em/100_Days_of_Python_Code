package com.flashcards.util

import java.security.KeyFactory
import java.security.MessageDigest
import java.security.PublicKey
import java.security.Signature
import java.security.spec.X509EncodedKeySpec
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi

/**
 * Checks the identity of dictionaries.db: the content hash and the signature of the release key stored in the table `meta`.
 * The format is the one of dictionaries_and_tools/tools/special_tools/db_meta.py (the same hash, the same signed message);
 * DictionaryIntegrityTest holds a hash made by that Python code, so the two cannot drift apart unnoticed.
 *
 * Pure Kotlin on purpose (no Android classes): the caller supplies the rows and the public key, so it runs in a plain unit test.
 */
@OptIn(ExperimentalEncodingApi::class)
object DictionaryIntegrity {
    /** [SIGNED] hash and signature are right; [UNSIGNED] hash is right, no signature; [DAMAGED] hash or signature does not fit. */
    enum class Status { SIGNED, UNSIGNED, DAMAGED }

    /** Table and the columns that give its order (equal to CONTENT_TABLES in db_meta.py); `meta` itself is not hashed. */
    val CONTENT_TABLES = listOf(
        "dictionary" to "id",
        "part_of_speech" to "id",
        "card" to "id",
        "white_list" to "card_id, year",
        "expansion" to "card_id",
    )

    private const val FIELD = "\u001f"
    private const val ROW = "\u001e"
    private const val NULL = "\\N"

    /** SHA-256 (hex) over all rows of the content tables; [rows] returns the rows of a table in the given order, NULL as null. */
    fun digest(rows: (table: String, order: String) -> Sequence<List<String?>>): String {
        val sha = MessageDigest.getInstance("SHA-256")
        for ((table, order) in CONTENT_TABLES) {
            sha.update("#$table\n".toByteArray())
            for (row in rows(table, order)) sha.update((row.joinToString(FIELD) { it ?: NULL } + ROW).toByteArray())
        }
        return sha.digest().joinToString("") { "%02x".format(it) }
    }

    /** The text that is signed (message() in db_meta.py). */
    fun message(meta: Map<String, String>): ByteArray =
        listOf(meta.getValue("format"), "version=${meta.getValue("version")}", "license=${meta.getValue("license")}",
            "credit=${meta.getValue("credit")}", "sha256=${meta.getValue("content_sha256")}").joinToString("\n").toByteArray()

    /** The public key from a PEM text ("BEGIN PUBLIC KEY", as made by openssl x509 -pubkey). */
    fun publicKey(pem: String): PublicKey {
        val der = Base64.Mime.decode(pem.lines().filterNot { it.startsWith("-----") }.joinToString(""))
        return KeyFactory.getInstance("RSA").generatePublic(X509EncodedKeySpec(der))
    }

    /** [actualDigest] is the hash computed from the file now; [meta] are the rows of the table `meta`. */
    fun check(meta: Map<String, String>, actualDigest: String, key: PublicKey): Status = try {
        when {
            actualDigest != meta["content_sha256"] -> Status.DAMAGED
            meta["signature"] == null -> Status.UNSIGNED
            verifies(meta, key) -> Status.SIGNED
            else -> Status.DAMAGED
        }
    } catch (e: Exception) { // a missing field, broken base64 or a broken key: the file is not what the build wrote
        Status.DAMAGED
    }

    private fun verifies(meta: Map<String, String>, key: PublicKey): Boolean =
        Signature.getInstance("SHA256withRSA").run {
            initVerify(key)
            update(message(meta))
            verify(Base64.Default.decode(meta.getValue("signature").trim()))
        }
}
