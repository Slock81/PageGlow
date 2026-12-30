package com.pageglow.app.domain

import com.pageglow.app.model.BookGenre
import com.pageglow.app.model.BookGenreMatcher
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

object GenreLookupService {

    private const val CONNECT_TIMEOUT_MS = 6000
    private const val READ_TIMEOUT_MS = 6000

    fun lookupGenre(bookTitle: String, author: String): BookGenre? {
        val cleanTitle = BookGenreMatcher.cleanTitleForSearch(bookTitle)
        if (cleanTitle.isEmpty()) return null

        val cleanAuthor = author.trim()
        if (cleanAuthor.isNotEmpty()) {
            queryOpenLibrary(cleanTitle, cleanAuthor)?.let { return it }
        }
        return queryOpenLibrary(cleanTitle, "")
    }

    private fun queryOpenLibrary(title: String, author: String): BookGenre? {
        val encodedTitle = URLEncoder.encode(title, "UTF-8")
        val urlBuilder = StringBuilder("https://openlibrary.org/search.json?title=$encodedTitle")
        if (author.isNotEmpty()) {
            val encodedAuthor = URLEncoder.encode(author, "UTF-8")
            urlBuilder.append("&author=$encodedAuthor")
        }
        urlBuilder.append("&fields=title,subject&limit=3")

        val connection = (URL(urlBuilder.toString()).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = READ_TIMEOUT_MS
            setRequestProperty("User-Agent", "PageGlow/0.1 (Android)")
        }

        return try {
            if (connection.responseCode !in 200..299) return null
            val body = connection.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(body)
            val docs = json.optJSONArray("docs") ?: return null
            val subjects = mutableListOf<String>()
            for (i in 0 until docs.length()) {
                val doc = docs.optJSONObject(i) ?: continue
                val subjectArray = doc.optJSONArray("subject") ?: continue
                for (j in 0 until minOf(subjectArray.length(), 25)) {
                    subjectArray.optString(j).takeIf { it.isNotBlank() }?.let { subjects.add(it) }
                }
                if (subjects.isNotEmpty()) break
            }
            BookGenreMatcher.fromSubjects(subjects)
        } finally {
            connection.disconnect()
        }
    }
}
