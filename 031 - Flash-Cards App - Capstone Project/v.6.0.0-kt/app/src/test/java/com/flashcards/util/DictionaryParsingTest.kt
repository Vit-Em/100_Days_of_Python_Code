package com.flashcards.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DictionaryParsingTest {

    @Test
    fun `plain line is split and trimmed`() {
        assertEquals(listOf("1", "Ich", "я"), parseCsvLine("1, Ich ,я"))
    }

    @Test
    fun `quoted field keeps its comma`() {
        // Real row from De_Ru.csv that the old split(",") parser dropped.
        assertEquals(
            listOf("1389", "Jawohl", "Partikel", "Да, действительно", "частица"),
            parseCsvLine("1389,Jawohl,Partikel,\"Да, действительно\",частица"),
        )
    }

    @Test
    fun `escaped quote and trailing CR`() {
        assertEquals(listOf("say \"hi\"", "x"), parseCsvLine("\"say \"\"hi\"\"\",x\r"))
    }

    @Test
    fun `cards start with neutral weight, frequency column ignored`() {
        val cards = parseDictionary(
            sequenceOf(
                "Weight,Word_1,Part_1,Word_2,Part_2",
                "489637,Ich,Pronomen,я,местоимение",
                "450,Ausweis,Substantiv,\"Пасспорт, Идентификатор\",существительное",
                "broken,row",
                "1,,Verb,,глагол",
            ),
            "German",
        )
        assertEquals(listOf("Ich", "Ausweis"), cards.map { it.word })
        assertTrue(cards.all { it.weight == 1.0 && it.sourceId == "German" })
    }
}
