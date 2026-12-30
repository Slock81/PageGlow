package com.pageglow.app.domain

import android.content.Context
import com.pageglow.app.model.BookGenre

class BookGenreCache(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun get(bookTitle: String, author: String): BookGenre? {
        val key = buildKey(bookTitle, author) ?: return null
        val stored = prefs.getString(key, null) ?: return null
        return BookGenre.entries.firstOrNull { it.name == stored }
    }

    fun put(bookTitle: String, author: String, genre: BookGenre) {
        val key = buildKey(bookTitle, author) ?: return
        prefs.edit().putString(key, genre.name).apply()
    }

    private fun buildKey(bookTitle: String, author: String): String? {
        val cleanTitle = BookGenreMatcherKey(bookTitle)
        if (cleanTitle.isEmpty()) return null
        val cleanAuthor = author.trim().lowercase()
        return "$cleanTitle|$cleanAuthor"
    }

    private fun BookGenreMatcherKey(title: String): String {
        return title.trim().lowercase()
    }

    companion object {
        private const val PREFS_NAME = "pageglow_book_genres"
    }
}
