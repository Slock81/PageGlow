package com.pageglow.app.model

enum class BookGenre(
    val displayName: String,
    val template: CardTemplate,
    val typography: CardTypography,
    val icon: CardIcon
) {
    DARK_FANTASY(
        displayName = "Dark Fantasy",
        template = CardTemplate.DARK_FANTASY,
        typography = CardTypography.DRAMATIC,
        icon = CardIcon.SWORD
    ),
    FANTASY(
        displayName = "Fantasy",
        template = CardTemplate.DUSK,
        typography = CardTypography.FANCY,
        icon = CardIcon.WAND
    ),
    SCI_FI(
        displayName = "Sci-Fi",
        template = CardTemplate.MIDNIGHT_OCEAN,
        typography = CardTypography.MONO,
        icon = CardIcon.SPARKLES
    ),
    ROMANCE(
        displayName = "Romance",
        template = CardTemplate.ROSEWOOD,
        typography = CardTypography.SCRIPT,
        icon = CardIcon.FEATHER
    ),
    MYSTERY_THRILLER(
        displayName = "Mystery",
        template = CardTemplate.NOCTURNE,
        typography = CardTypography.SERIF,
        icon = CardIcon.MOON
    ),
    HUMOR(
        displayName = "Humor",
        template = CardTemplate.WHIMSY,
        typography = CardTypography.PLAYFUL,
        icon = CardIcon.LIGHTNING
    ),
    NATURE_HISTORY(
        displayName = "Nature / History",
        template = CardTemplate.SAGE,
        typography = CardTypography.SERIF,
        icon = CardIcon.LEAF
    ),
    NON_FICTION(
        displayName = "Non-Fiction",
        template = CardTemplate.SWISS,
        typography = CardTypography.SANS,
        icon = CardIcon.BOOK
    ),
    CLASSIC_LITERARY(
        displayName = "Literary",
        template = CardTemplate.WARM_PAPER,
        typography = CardTypography.SERIF,
        icon = CardIcon.FEATHER
    )
}

object BookGenreMatcher {

    private val seriesSuffixRegex = Regex("""\s*\([^)]*\)\s*$""")

    fun cleanTitleForSearch(title: String): String {
        return title.trim().replace(seriesSuffixRegex, "").trim()
    }

    fun fromSubjects(subjects: List<String>): BookGenre? {
        if (subjects.isEmpty()) return null
        val normalized = subjects.joinToString(" | ").lowercase()

        return when {
            containsAny(normalized, "dark fantasy", "grimdark", "horror", "gothic", "vampire", "occult") ->
                BookGenre.DARK_FANTASY
            containsAny(normalized, "fantasy", "magic", "wizards", "dragons", "epic fantasy", "sword and sorcery") ->
                BookGenre.FANTASY
            containsAny(normalized, "science fiction", "sci-fi", "space opera", "cyberpunk", "dystopia", "time travel") ->
                BookGenre.SCI_FI
            containsAny(normalized, "romance", "love stories", "romantic") ->
                BookGenre.ROMANCE
            containsAny(normalized, "mystery", "thriller", "detective", "crime", "suspense", "noir") ->
                BookGenre.MYSTERY_THRILLER
            containsAny(normalized, "humor", "humorous", "comedy", "satire") ->
                BookGenre.HUMOR
            containsAny(normalized, "nature", "botany", "history", "historical", "biography", "memoir") ->
                BookGenre.NATURE_HISTORY
            containsAny(
                normalized,
                "self-help", "psychology", "business", "philosophy", "science", "technology", "essays", "nonfiction", "non-fiction"
            ) -> BookGenre.NON_FICTION
            containsAny(normalized, "fiction", "literature", "classics", "poetry") ->
                BookGenre.CLASSIC_LITERARY
            else -> null
        }
    }

    private fun containsAny(haystack: String, vararg needles: String): Boolean {
        return needles.any { haystack.contains(it) }
    }
}
