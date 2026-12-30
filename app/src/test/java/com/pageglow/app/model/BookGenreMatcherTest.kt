package com.pageglow.app.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BookGenreMatcherTest {

    @Test
    fun cleansKindleSeriesParentheticalFromTitle() {
        assertEquals(
            "The Blade Itself",
            BookGenreMatcher.cleanTitleForSearch("The Blade Itself (The First Law Trilogy Book 1)")
        )
    }

    @Test
    fun matchesDarkFantasyFromSubjects() {
        val genre = BookGenreMatcher.fromSubjects(
            listOf("Fiction", "Dark fantasy", "Grimdark", "War")
        )
        assertEquals(BookGenre.DARK_FANTASY, genre)
    }

    @Test
    fun matchesSciFiFromSubjects() {
        val genre = BookGenreMatcher.fromSubjects(
            listOf("Science fiction", "Space opera", "Dune")
        )
        assertEquals(BookGenre.SCI_FI, genre)
    }

    @Test
    fun matchesNonFictionFromSubjects() {
        val genre = BookGenreMatcher.fromSubjects(
            listOf("Self-help", "Psychology", "Habit")
        )
        assertEquals(BookGenre.NON_FICTION, genre)
    }

    @Test
    fun returnsNullWhenSubjectsAreEmptyOrUnrecognized() {
        assertNull(BookGenreMatcher.fromSubjects(emptyList()))
        assertNull(BookGenreMatcher.fromSubjects(listOf("Unclassified Misc")))
    }
}
