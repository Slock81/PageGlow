package com.pageglow.app.model

import androidx.compose.ui.graphics.Color

enum class CardTypography(val label: String) {
    SERIF("Editorial Serif"),
    SANS("Modern Sans"),
    MONO("Typewriter")
}

enum class CardAlignment(val label: String) {
    START("Left"),
    CENTER("Center")
}

enum class CardAspectRatio(val label: String, val ratio: Float, val widthPx: Int, val heightPx: Int) {
    PORTRAIT_4_5("4:5 Portrait", 0.8f, 1080, 1350),
    SQUARE_1_1("1:1 Square", 1.0f, 1080, 1080)
}

enum class CardTemplate(
    val displayName: String,
    val backgroundTop: Color,
    val backgroundBottom: Color,
    val textColor: Color,
    val mutedTextColor: Color,
    val accentColor: Color,
    val borderColor: Color,
    val defaultTypography: CardTypography,
    val defaultAlignment: CardAlignment
) {
    WARM_PAPER(
        displayName = "Warm Paper",
        backgroundTop = Color(0xFFFBF8F1),
        backgroundBottom = Color(0xFFF1E8D6),
        textColor = Color(0xFF1F1D1A),
        mutedTextColor = Color(0xFF6B6257),
        accentColor = Color(0xFFB38B59),
        borderColor = Color(0xFFE4DAC6),
        defaultTypography = CardTypography.SERIF,
        defaultAlignment = CardAlignment.START
    ),
    NOCTURNE(
        displayName = "Nocturne",
        backgroundTop = Color(0xFF151922),
        backgroundBottom = Color(0xFF1F2633),
        textColor = Color(0xFFF2EFE9),
        mutedTextColor = Color(0xFFA7B0C0),
        accentColor = Color(0xFFD4AF7A),
        borderColor = Color(0xFF2E3748),
        defaultTypography = CardTypography.SERIF,
        defaultAlignment = CardAlignment.START
    ),
    SAGE(
        displayName = "Sage",
        backgroundTop = Color(0xFFF0F4EE),
        backgroundBottom = Color(0xFFDEE7DA),
        textColor = Color(0xFF1B2A22),
        mutedTextColor = Color(0xFF566B5E),
        accentColor = Color(0xFF6A8D73),
        borderColor = Color(0xFFCBD8C7),
        defaultTypography = CardTypography.SERIF,
        defaultAlignment = CardAlignment.CENTER
    ),
    SWISS(
        displayName = "Swiss",
        backgroundTop = Color(0xFFFAFAFA),
        backgroundBottom = Color(0xFFF0F0EE),
        textColor = Color(0xFF111111),
        mutedTextColor = Color(0xFF595959),
        accentColor = Color(0xFFC84B31),
        borderColor = Color(0xFFE0E0DC),
        defaultTypography = CardTypography.SANS,
        defaultAlignment = CardAlignment.START
    ),
    DUSK(
        displayName = "Dusk",
        backgroundTop = Color(0xFF2B1E38),
        backgroundBottom = Color(0xFF1B2440),
        textColor = Color(0xFFF7F2F9),
        mutedTextColor = Color(0xFFC3B5D1),
        accentColor = Color(0xFFE29578),
        borderColor = Color(0xFF3E3050),
        defaultTypography = CardTypography.SERIF,
        defaultAlignment = CardAlignment.CENTER
    )
}

data class CardStyle(
    val template: CardTemplate = CardTemplate.WARM_PAPER,
    val typography: CardTypography = template.defaultTypography,
    val alignment: CardAlignment = template.defaultAlignment,
    val aspectRatio: CardAspectRatio = CardAspectRatio.PORTRAIT_4_5
)
