package com.example.strangerdirectory

import org.junit.Assert.assertEquals
import org.junit.Test

class DirectorySearchTest {
    private val eleven = StrangerEntity(1, "Одиннадцатая (Оди)", "Объект 011", false)
    private val dustin = StrangerEntity(2, "Дастин Хендерсон", "Гений Сьюзи", false)
    private val entities = listOf(eleven, dustin)

    @Test
    fun matchesWordsFromBothNameAndRoleInAnyOrder() {
        assertEquals(listOf(eleven), searchDirectory(entities, "  011, ОДИ  "))
    }

    @Test
    fun ignoresDifferenceBetweenYoAndYe() {
        val entity = StrangerEntity(3, "Фёдор", "Учёный", false)
        assertEquals(listOf(entity), searchDirectory(listOf(entity), "федор учёный"))
    }

    @Test
    fun returnsAllEntriesForBlankQuery() {
        assertEquals(entities, searchDirectory(entities, "   "))
    }

    @Test
    fun requiresEverySearchWordToMatch() {
        assertEquals(emptyList<StrangerEntity>(), searchDirectory(entities, "Оди Сьюзи"))
    }
}
