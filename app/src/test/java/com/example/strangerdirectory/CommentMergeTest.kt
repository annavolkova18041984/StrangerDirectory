package com.example.strangerdirectory

import org.junit.Assert.assertEquals
import org.junit.Test

class CommentMergeTest {
    private val note = Comment(id = "note-id", userId = "agent", text = "Запись", timestamp = 123L)

    @Test
    fun mergesLocalNoteWithItsCloudCopyUsingTheSharedId() {
        assertEquals(listOf(note), mergeComments(listOf(note), listOf(note.copy())))
    }

    @Test
    fun mergesLegacyCopiesWithDifferentIdsWithoutMergingOtherNotes() {
        val legacy = note.copy(id = "local_122")
        val cloudCopy = legacy.copy(id = "old-cloud-id")
        val otherAuthor = legacy.copy(id = "other-cloud-id", userId = "another-agent")
        val newerNote = legacy.copy(id = "newer-cloud-id", timestamp = 124L)

        assertEquals(
            listOf(newerNote, legacy, otherAuthor),
            mergeComments(listOf(legacy), listOf(otherAuthor, cloudCopy, newerNote))
        )
    }

    @Test
    fun keepsSeparateNewNotesEvenWithIdenticalTextAndTimestamps() {
        val secondNote = note.copy(id = "second-id")
        assertEquals(
            listOf(note, secondNote),
            mergeComments(listOf(note), listOf(note, secondNote))
        )
    }
}
