package com.flashcards.data.db

import android.content.Context
import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase

/*
 * The prepackaged, read-only dictionaries.db (built by dictionaries_and_tools/tools/v.6/build_db.py).
 * Fields and types must equal SCHEMA there, otherwise Room refuses to open the file; raise
 * @Database(version) together with DB_VERSION in build_db.py with every new file.
 */

@Entity(tableName = "dictionary")
data class DictionaryEntity(@PrimaryKey val id: Int, val name: String, val cards: Int)

@Entity(tableName = "part_of_speech")
data class PartOfSpeechEntity(@PrimaryKey val id: Int, val text: String, val category: String) // category: 'noun', 'noun;verb' ...

/**
 * [id] = dictionary id * 1 000 000 + rank (0 = most popular); [several] = 1 if the word has more than one card;
 * [acronym] = 0, or the step (3 = B1, 4 = B2, 5 = C1) below which the card must not be shown.
 */
@Entity(tableName = "card")
data class CardEntity(
    @PrimaryKey val id: Int,
    val word: String,
    val pos1: Int,
    val translation: String,
    val pos2: Int,
    val several: Int,
    val acronym: Int,
    val profane: Int = 0,
)

/** One row per card and list year; [level] 1..5 = A1..C1. No foreign key: the card ids change with every dictionary file. */
@Entity(tableName = "white_list", primaryKeys = ["card_id", "year"])
data class WhiteListEntity(
    @ColumnInfo(name = "card_id") val cardId: Int,
    val year: Int,
    val level: Int,
)

/** Full names of an acronym card or an abbreviation-deck card; [shortRu] null = no own Russian abbreviation (the transliteration is right). */
@Entity(tableName = "expansion")
data class ExpansionEntity(
    @PrimaryKey @ColumnInfo(name = "card_id") val cardId: Int,
    val expansion: String,
    @ColumnInfo(name = "expansion_ru") val expansionRu: String,
    @ColumnInfo(name = "short_ru") val shortRu: String?,
)

/**
 * Identity of the file (tools/special_tools/db_meta.py): format, version, license, credit, content_sha256 and, in a release build,
 * the base64 signature of the release key. Not part of the dictionary content, so the hash does not cover it.
 */
@Entity(tableName = "meta")
data class MetaEntity(@PrimaryKey val name: String, val value: String)

/** Id and level of one white list row (the light index of the extended pick). */
data class WhiteLevel(@ColumnInfo(name = "card_id") val cardId: Int, val level: Int)

/** Only the id, word and translation of a card (for matching saved progress to a new dictionary file). */
data class CardKey(val id: Int, val word: String, val translation: String)

/** Read only on purpose: no @Insert, @Update or @Delete. Call from a background thread. */
@Dao
interface DictionaryDao {
    @Query("SELECT * FROM dictionary")
    fun dictionaries(): List<DictionaryEntity>

    @Query("SELECT * FROM part_of_speech")
    fun partsOfSpeech(): List<PartOfSpeechEntity>

    @Query("SELECT * FROM meta")
    fun meta(): List<MetaEntity>

    @Query("SELECT * FROM card WHERE id BETWEEN :from AND :to ORDER BY id")
    fun cards(from: Int, to: Int): List<CardEntity>

    /** Different words of the cards with an id from [from] up to (not including) [to]: the "words" of the Help text. */
    @Query("SELECT COUNT(DISTINCT word) FROM card WHERE id >= :from AND id < :to")
    fun distinctWords(from: Int, to: Int): Int

    @Query("SELECT id, word, translation FROM card WHERE id BETWEEN :from AND :to")
    fun cardKeys(from: Int, to: Int): List<CardKey>

    @Query("SELECT * FROM white_list WHERE card_id BETWEEN :from AND :to ORDER BY year")
    fun whiteList(from: Int, to: Int): List<WhiteListEntity>

    @Query("SELECT c.* FROM card c JOIN expansion e ON e.card_id = c.id WHERE c.id BETWEEN :from AND :to ORDER BY c.id")
    fun cardsWithExpansion(from: Int, to: Int): List<CardEntity>

    @Query("SELECT * FROM expansion WHERE card_id BETWEEN :from AND :to")
    fun expansions(from: Int, to: Int): List<ExpansionEntity>

    /** Id and level of the white list rows up to [step], oldest year first (the caller lets the newest year win). */
    @Query("SELECT card_id, level FROM white_list WHERE card_id BETWEEN :from AND :to AND level <= :step ORDER BY year")
    fun whiteListUpTo(from: Int, to: Int, step: Int): List<WhiteLevel>

    @Query("SELECT * FROM card WHERE id = :id")
    fun cardById(id: Int): CardEntity?

    @Query("SELECT * FROM expansion WHERE card_id = :id")
    fun expansionById(id: Int): ExpansionEntity?

    /** The cards of a white list level up to [step] (any year); the caller keeps those whose newest level fits. */
    @Query("SELECT * FROM card WHERE id BETWEEN :from AND :to AND id IN (SELECT card_id FROM white_list WHERE level <= :step) ORDER BY id")
    fun cardsOfWhiteList(from: Int, to: Int, step: Int): List<CardEntity>
}

@Database(
    entities = [DictionaryEntity::class, PartOfSpeechEntity::class, CardEntity::class, WhiteListEntity::class, ExpansionEntity::class, MetaEntity::class],
    version = 14,
    exportSchema = false,
)
abstract class DictionaryDb : RoomDatabase() {
    abstract fun dao(): DictionaryDao

    companion object {
        /** A new user_version in the asset makes Room copy the file again; the progress lives in another database. */
        fun open(context: Context): DictionaryDb =
            Room.databaseBuilder(context.applicationContext, DictionaryDb::class.java, "dictionaries.db")
                .createFromAsset("databases/dictionaries.db")
                .fallbackToDestructiveMigration(true)
                .build()
    }
}
