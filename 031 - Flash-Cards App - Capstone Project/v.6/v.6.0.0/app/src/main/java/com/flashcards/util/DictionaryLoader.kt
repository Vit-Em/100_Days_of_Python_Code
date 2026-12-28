package com.flashcards.util

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.util.Log
import com.flashcards.data.db.CardEntity
import com.flashcards.data.db.DictionaryDao
import android.database.Cursor
import com.flashcards.data.db.DictionaryDb
import com.flashcards.data.model.Expansion
import com.flashcards.data.model.Flashcard
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Loads dictionary parts (500 cards each) from the prepackaged dictionaries.db (Room, read only).
 * A part is the id range of its cards: dictionary id * ID_STEP + part * PART_SIZE until the next part.
 * [dir] is a key of Constants.DICTIONARIES ("dict/<dictionary name>").
 */
class DictionaryLoader(context: Context) {
    private val appContext = context.applicationContext
    private val db by lazy { DictionaryDb.open(appContext) }
    private var opened = false

    /**
     * True only on the first start after an update: the file on the phone is older than DB_VERSION. Decided here, in the
     * constructor, before anything can open Room (which replaces the file); every later start skips the whole migration.
     */
    private val migrationNeeded: Boolean = appContext.getDatabasePath("dictionaries.db").let { it.exists() && userVersion(it) < DB_VERSION }

    /** First word of every part in the OLD database file (dictionary id -> part -> word); read before Room replaces the file. */
    @Volatile private var legacyAnchors: Map<Int, Map<Int, String>> = emptyMap()

    private fun dao(): DictionaryDao {
        if (!opened) {
            synchronized(this) {
                if (!opened) {
                    if (migrationNeeded) legacyAnchors = Metrics.time("legacy_read_ms", "old dictionary file read, first start after an update") { readLegacyAnchors() }
                    Metrics.time("db_open_ms", "first start after install copies the file") { db.openHelper.readableDatabase }
                    opened = true
                }
            }
        }
        return db.dao()
    }

    private val dictionaries by lazy {
        dao().dictionaries().associateBy { it.name }.also { map ->
            val file = appContext.getDatabasePath("dictionaries.db")
            val total = map.values.sumOf { it.cards }
            Metrics.log("db_info", total, "version=${userVersion(file)} bytes=${file.length()} demo=${total <= 1000} " +
                map.values.sortedBy { it.id }.joinToString(" ") { "${it.name}=${it.cards}" })
        }
    }

    /**
     * Checks the content hash and the signature of the installed dictionaries.db (About window, on request: the hash reads all
     * rows, which takes seconds on a phone, so it is never done at the start). A missing or broken key counts as damaged.
     */
    suspend fun verify(): DictionaryIntegrity.Status = withContext(Dispatchers.IO) {
        val sqlite = dao().let { db.openHelper.readableDatabase }
        Metrics.time("verify_ms", "content hash and signature of dictionaries.db") {
            try {
                val key = DictionaryIntegrity.publicKey(appContext.assets.open(PUBLIC_KEY_ASSET).bufferedReader().use { it.readText() })
                val digest = DictionaryIntegrity.digest { table, order -> sqlite.query("SELECT * FROM $table ORDER BY $order").rows() }
                DictionaryIntegrity.check(db.dao().meta().associate { it.name to it.value }, digest, key)
            } catch (e: java.io.IOException) {
                DictionaryIntegrity.Status.DAMAGED
            }
        }
    }

    /** The rows of the cursor as lists of text (NULL = null); closes the cursor at the end. */
    private fun Cursor.rows(): Sequence<List<String?>> = sequence {
        use { while (moveToNext()) yield(List(columnCount) { if (isNull(it)) null else getString(it) }) }
    }

    private var countsCache: Map<Int, DictionaryCounts>? = null

    /** Different words and cards of the three dictionaries (ids 0 to 2) of the installed database: the numbers in the Help text (full database or demo). */
    suspend fun counts(): Map<Int, DictionaryCounts> = countsCache ?: withContext(Dispatchers.IO) {
        dictionaries.values.filter { it.id in 0..2 }.associate {
            it.id to DictionaryCounts(dao().distinctWords(it.id * ID_STEP, (it.id + 1) * ID_STEP), it.cards)
        }
    }.also { countsCache = it }

    /** Parts of speech; cards share these strings instead of holding copies. */
    private val partsOfSpeech by lazy { dao().partsOfSpeech() }
    private val speech by lazy { partsOfSpeech.associate { it.id to it.text } }

    /** Parts of speech that name several categories ("preposition, adverb"): such a word has several meanings. */
    private val multiPos by lazy { partsOfSpeech.filter { ';' in it.category }.map { it.id }.toSet() }

    /**
     * A phone that updates from an older dictionaries.db still has the old file: Room is about to replace it, so the first
     * word of each part is read from it now. Together with [migrateProgress] this keeps the reading position.
     */
    private fun readLegacyAnchors(): Map<Int, Map<Int, String>> {
        val file = appContext.getDatabasePath("dictionaries.db")
        if (!file.exists()) return emptyMap()
        return try {
            SQLiteDatabase.openDatabase(file.path, null, SQLiteDatabase.OPEN_READONLY).use { old ->
                val out = HashMap<Int, HashMap<Int, String>>()
                if (old.version < DB_VERSION) {
                    old.rawQuery("SELECT id, word FROM card WHERE id % ${Constants.PART_SIZE} = 0 AND id < ${ID_STEP * 3}", null).use { c ->
                        while (c.moveToNext()) {
                            val id = c.getInt(0)
                            out.getOrPut(id / ID_STEP) { HashMap() }[(id % ID_STEP) / Constants.PART_SIZE] = c.getString(1)
                        }
                    }
                }
                out
            }
        } catch (e: Exception) {
            Log.w("DictionaryLoader", "The old dictionary file could not be read; the saved part numbers stay as they are", e)
            emptyMap()
        }
    }

    /** user_version is stored in bytes 60..63 of an SQLite file; reading it is free, opening the database is not. 0 = unreadable. */
    private fun userVersion(file: java.io.File): Int =
        try { java.io.RandomAccessFile(file, "r").use { it.seek(60); it.readInt() } } catch (e: Exception) { 0 }

    /**
     * After a dictionary update: saved weights follow corrected translations and the saved part follows its first word
     * (see ProgressStore.remapWords and PartAnchor). Returns true if the progress changed. Needs the progress loaded.
     */
    suspend fun migrateProgress(progress: ProgressStore): Boolean = withContext(Dispatchers.IO) {
        if (!migrationNeeded) return@withContext false // no database is touched on a normal start
        guarded("migrateProgress", false) {
            dao() // the old file is read in here, before Room replaces it
            val anchors = legacyAnchors
            if (anchors.isEmpty()) return@guarded false
            var changed = false
            for ((dict, dir) in Constants.DICTIONARIES) {
                if (Constants.isAbbr(dict)) continue
                if (progress.part(dict) == 0 && !progress.hasWords(dict)) continue // nothing saved: nothing to move
                val d = dictionaries[dir.substringAfter('/')] ?: continue
                val cards = dao().cardKeys(d.id * ID_STEP, d.id * ID_STEP + ID_STEP - 1)
                val translations = cards.groupBy({ it.word }, { it.translation })
                val moved = progress.remapWords(dict) { translations[it].orEmpty().distinct() }
                val firstRank = HashMap<String, Int>()
                for (c in cards) firstRank.putIfAbsent(c.word, c.id % ID_STEP)
                val part = progress.part(dict)
                val newPart = anchors[d.id]?.let { PartAnchor.newPart(part, it, firstRank::get) }
                if (newPart != null && newPart != part) progress.setPart(dict, newPart)
                Metrics.log("progress_migrated", moved, "$dict part $part -> ${newPart ?: part}")
                changed = changed || moved > 0 || (newPart != null && newPart != part)
            }
            changed
        }
    }

    suspend fun partCount(dir: String): Int = withContext(Dispatchers.IO) {
        guarded("partCount $dir", 0) {
            val cards = dictionaries[dir.substringAfter('/')]?.cards ?: 0
            (cards + Constants.PART_SIZE - 1) / Constants.PART_SIZE
        }
    }

    /** The part count and the part nearest to [wantedPart] in ONE switch to the IO thread (startup: nothing waits for the main thread in between). */
    suspend fun firstPart(dir: String, wantedPart: Int, sourceId: String): Pair<Int, List<Flashcard>> = withContext(Dispatchers.IO) {
        val count = partCount(dir)
        count to loadPart(dir, wantedPart.coerceIn(0, (count - 1).coerceAtLeast(0)), sourceId)
    }

    /** [background] = not on the way to the first card (neighbours, decks, next part): logged as bg_load_part_ms, so load_part_ms is the KPI of the first part only. */
    suspend fun loadPart(dir: String, part: Int, sourceId: String, background: Boolean = false): List<Flashcard> = withContext(Dispatchers.IO) {
        guarded("loadPart $dir $part", emptyList()) {
            Metrics.time(if (background) "bg_load_part_ms" else "load_part_ms", "$dir/$part") {
                val dictionary = dictionaries[dir.substringAfter('/')]
                if (dictionary == null) {
                    emptyList()
                } else {
                    val from = dictionary.id * ID_STEP + part * Constants.PART_SIZE
                    val to = from + Constants.PART_SIZE - 1
                    // rows come ordered by year: the newest list wins
                    val levels = dao().whiteList(from, to).associate { it.cardId to it.level }
                    val expansions = dao().expansions(from, to).associate { it.cardId to Expansion(it.expansion, it.expansionRu, it.shortRu) }
                    dao().cards(from, to).map { it.toFlashcard(sourceId, speech, multiPos, levels[it.id] ?: 0, expansions[it.id]) }
                }
            }
        }
    }

    /** All cards of [dir] that have a full name (acronyms): the game "What is it about?" asks them wherever they stand in the ranking. */
    suspend fun loadAcronyms(dir: String, sourceId: String): List<Flashcard> = withContext(Dispatchers.IO) {
        guarded("loadAcronyms $dir", emptyList()) {
            val dictionary = dictionaries[dir.substringAfter('/')]
            if (dictionary == null) {
                emptyList()
            } else {
                val from = dictionary.id * ID_STEP
                val to = from + ID_STEP - 1
                val expansions = dao().expansions(from, to).associate { it.cardId to Expansion(it.expansion, it.expansionRu, it.shortRu) }
                dao().cardsWithExpansion(from, to).map { it.toFlashcard(sourceId, speech, multiPos, 0, expansions[it.id]) }
            }
        }
    }

    /** The cards of [dir] whose white list level (newest list) is 1..[step], wherever they stand in the ranking: the extended pick layer of the draw. */
    suspend fun loadWhiteList(dir: String, sourceId: String, step: Int): List<Flashcard> = withContext(Dispatchers.IO) {
        guarded("loadWhiteList $dir", emptyList()) {
            val dictionary = dictionaries[dir.substringAfter('/')]
            if (dictionary == null) {
                emptyList()
            } else {
                val from = dictionary.id * ID_STEP
                val to = from + ID_STEP - 1
                val levels = dao().whiteList(from, to).associate { it.cardId to it.level } // rows come ordered by year: the newest list wins
                dao().cardsOfWhiteList(from, to, step).filter { levels[it.id] in 1..step }.map { it.toFlashcard(sourceId, speech, multiPos, levels.getValue(it.id)) }
            }
        }
    }

    /** Only the ranks and levels (1..[step]) of the white list cards of [dir]: the light index of the extended pick, no card objects. */
    suspend fun whiteListIndex(dir: String, step: Int): ExtendedPickIndex = withContext(Dispatchers.IO) {
        guarded("whiteListIndex $dir", ExtendedPickIndex.EMPTY) {
            val dictionary = dictionaries[dir.substringAfter('/')]
            if (dictionary == null) {
                ExtendedPickIndex.EMPTY
            } else {
                val from = dictionary.id * ID_STEP
                val levels = java.util.TreeMap<Int, Int>() // sorted by rank; rows come ordered by year: the newest list wins
                for (row in dao().whiteListUpTo(from, from + ID_STEP - 1, step)) levels[row.cardId - from] = row.level
                val ranks = levels.keys.toIntArray()
                ExtendedPickIndex(ranks, ByteArray(ranks.size) { levels.getValue(ranks[it]).toByte() })
            }
        }
    }

    /** One card by its rank (read when the extended pick has drawn it); null if the dictionary or the card is not there. */
    suspend fun loadCardAt(dir: String, sourceId: String, rank: Int, level: Int): Flashcard? = withContext(Dispatchers.IO) {
        guarded("loadCardAt $dir $rank", null) {
            val dictionary = dictionaries[dir.substringAfter('/')]
            dictionary?.let {
                val id = it.id * ID_STEP + rank
                val expansion = dao().expansionById(id)?.let { e -> Expansion(e.expansion, e.expansionRu, e.shortRu) } // the full name for the back of the card
                dao().cardById(id)?.toFlashcard(sourceId, speech, multiPos, level, expansion)
            }
        }
    }

    /** The part-of-speech categories for the game "Guess the part of speech": the column part_of_speech.category of the database. */
    suspend fun posCategories(): PosCategories = withContext(Dispatchers.IO) {
        guarded("posCategories", PosCategories(emptyMap())) {
            PosCategories(dao().partsOfSpeech().associate { it.text to it.category.split(';').filter(String::isNotBlank).toSet() })
        }
    }

    private inline fun <T> guarded(what: String, fallback: T, block: () -> T): T =
        try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("DictionaryLoader", "Error in $what", e)
            fallback
        }

    companion object {
        /** Ids of one dictionary: dictionary id * ID_STEP + rank; keep in sync with ID_STEP in build_db.py. */
        const val ID_STEP = 1_000_000

        /** user_version of the database built by build_db.py; keep equal to @Database(version) in DictionaryDb.kt. */
        const val PUBLIC_KEY_ASSET = "dictionary_public_key.pem"

        const val DB_VERSION = 14
    }
}

/**
 * A card row -> card; the rank (position in the dictionary) is the index. A word with several meanings gets '*': it has several
 * cards, or its part of speech names several categories, or its translation lists several senses (separated by ';').
 */
fun CardEntity.toFlashcard(sourceId: String, speech: Map<Int, String>, multiPos: Set<Int> = emptySet(), level: Int = 0, expansion: Expansion? = null): Flashcard =
    Flashcard(
        if (several != 0 || pos1 in multiPos || ';' in translation) "$word*" else word, translation, sourceId, id % DictionaryLoader.ID_STEP,
        wordPart = speech[pos1].orEmpty(),
        defPart = speech[pos2].orEmpty(),
        acronym = acronym,
        level = level,
        expansion = expansion,
        profane = profane,
    )

/** Different words and cards of one dictionary. */
data class DictionaryCounts(val words: Int, val cards: Int)
