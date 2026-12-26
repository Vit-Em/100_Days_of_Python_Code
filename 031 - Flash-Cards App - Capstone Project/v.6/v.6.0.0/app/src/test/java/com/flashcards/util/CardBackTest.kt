package com.flashcards.util

import com.flashcards.data.model.Expansion
import org.junit.Assert.assertEquals
import org.junit.Test

class CardBackTest {
    private val rp = Expansion("Rheinland-Pfalz", "Рейнланд-Пфальц", null)

    @Test
    fun `the back of an acronym shows the full name and then the full Russian translation`() {
        assertEquals(listOf("Landkreis Weilheim-Schongau", "Вайльхайм-Шонгау (район)"),
            CardBack.lines("SOG", "Вайльхайм-Шонгау", Expansion("Landkreis Weilheim-Schongau", "Вайльхайм-Шонгау (район)", null), foreignSide = false))
    }

    @Test
    fun `a Russian text that is empty falls back to the card translation`() {
        assertEquals(listOf("Rheinland-Pfalz", "Рейнланд-Пфальц"), CardBack.lines("RP", "Рейнланд-Пфальц", Expansion("Rheinland-Pfalz", "", null), false))
    }

    @Test
    fun `the same text is shown only once`() {
        assertEquals(listOf("Hamburg"), CardBack.lines("Hamburg", "Гамбург", Expansion("Hamburg", "Hamburg", null), foreignSide = false))
        assertEquals(listOf("Hamburg", "Гамбург"), CardBack.lines("HH", "Гамбург", Expansion("Hamburg", "Гамбург", null), false))
    }

    @Test
    fun `when Russian is first the back shows the word and its full name`() {
        assertEquals(listOf("RP", "Rheinland-Pfalz"), CardBack.lines("RP", "Рейнланд-Пфальц", rp, foreignSide = true))
    }

    @Test
    fun `a card without a full name is not changed`() {
        assertEquals(listOf("дом"), CardBack.lines("Haus", "дом", null, foreignSide = false))
        assertEquals(listOf("Haus"), CardBack.lines("Haus", "дом", null, foreignSide = true))
    }
}
