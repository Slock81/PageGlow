package com.pageglow.app.model

import androidx.annotation.DrawableRes
import androidx.annotation.FontRes
import androidx.compose.ui.graphics.Color
import com.pageglow.app.R

enum class CardTypography(
    val label: String,
    @param:FontRes val fontRes: Int?
) {
    SERIF("Classic Serif", R.font.lora),
    FANCY("Fancy", R.font.playfair_display),
    DRAMATIC("Dramatic", R.font.cinzel),
    SCRIPT("Script", R.font.dancing_script),
    PLAYFUL("Lighthearted", R.font.fredoka),
    SANS("Modern Sans", null),
    MONO("Typewriter", R.font.jetbrains_mono)
}

enum class CardAlignment(val label: String) {
    START("Left"),
    CENTER("Center")
}

enum class CardAspectRatio(val label: String, val ratio: Float, val widthPx: Int, val heightPx: Int) {
    PORTRAIT_4_5("4:5 Portrait", 0.8f, 1080, 1350),
    SQUARE_1_1("1:1 Square", 1.0f, 1080, 1080)
}

enum class CardBackdrop {
    NONE,
    DARK_FANTASY,
    COSMIC,
    BOTANICAL,
    ARCH_FRAME
}

enum class CardTemplate(
    val displayName: String,
    val backgroundTop: Color,
    val backgroundBottom: Color,
    val textColor: Color,
    val mutedTextColor: Color,
    val accentColor: Color,
    val borderColor: Color,
    val backdrop: CardBackdrop,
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
        backdrop = CardBackdrop.NONE,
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
        backdrop = CardBackdrop.NONE,
        defaultTypography = CardTypography.SERIF,
        defaultAlignment = CardAlignment.START
    ),
    DARK_FANTASY(
        displayName = "Dark Fantasy",
        backgroundTop = Color(0xFF0E101A),
        backgroundBottom = Color(0xFF1D1B30),
        textColor = Color(0xFFF0ECE4),
        mutedTextColor = Color(0xFFB2ABC2),
        accentColor = Color(0xFFC8B4E3),
        borderColor = Color(0xFF332E4D),
        backdrop = CardBackdrop.DARK_FANTASY,
        defaultTypography = CardTypography.DRAMATIC,
        defaultAlignment = CardAlignment.CENTER
    ),
    SAGE(
        displayName = "Sage",
        backgroundTop = Color(0xFFF0F4EE),
        backgroundBottom = Color(0xFFDEE7DA),
        textColor = Color(0xFF1B2A22),
        mutedTextColor = Color(0xFF566B5E),
        accentColor = Color(0xFF6A8D73),
        borderColor = Color(0xFFCBD8C7),
        backdrop = CardBackdrop.BOTANICAL,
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
        backdrop = CardBackdrop.NONE,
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
        backdrop = CardBackdrop.COSMIC,
        defaultTypography = CardTypography.FANCY,
        defaultAlignment = CardAlignment.CENTER
    ),
    MIDNIGHT_OCEAN(
        displayName = "Midnight",
        backgroundTop = Color(0xFF0A1D2B),
        backgroundBottom = Color(0xFF133A4B),
        textColor = Color(0xFFF0F7F9),
        mutedTextColor = Color(0xFFA3C4D1),
        accentColor = Color(0xFF7FD1B9),
        borderColor = Color(0xFF214E61),
        backdrop = CardBackdrop.NONE,
        defaultTypography = CardTypography.SERIF,
        defaultAlignment = CardAlignment.START
    ),
    TERRACOTTA(
        displayName = "Terracotta",
        backgroundTop = Color(0xFFF9EFE6),
        backgroundBottom = Color(0xFFEBD4C0),
        textColor = Color(0xFF2B1B14),
        mutedTextColor = Color(0xFF7A5646),
        accentColor = Color(0xFFB85D3B),
        borderColor = Color(0xFFD9BCA4),
        backdrop = CardBackdrop.ARCH_FRAME,
        defaultTypography = CardTypography.FANCY,
        defaultAlignment = CardAlignment.CENTER
    ),
    ROSEWOOD(
        displayName = "Rosewood",
        backgroundTop = Color(0xFFFBF2F4),
        backgroundBottom = Color(0xFFF0DCE1),
        textColor = Color(0xFF2E141D),
        mutedTextColor = Color(0xFF7A4E5B),
        accentColor = Color(0xFFA84A67),
        borderColor = Color(0xFFE2C3CC),
        backdrop = CardBackdrop.NONE,
        defaultTypography = CardTypography.SCRIPT,
        defaultAlignment = CardAlignment.CENTER
    ),
    WHIMSY(
        displayName = "Whimsy",
        backgroundTop = Color(0xFFEEF3FF),
        backgroundBottom = Color(0xFFE3DCFA),
        textColor = Color(0xFF201E38),
        mutedTextColor = Color(0xFF5D5982),
        accentColor = Color(0xFF7F6DF2),
        borderColor = Color(0xFFCEC6EE),
        backdrop = CardBackdrop.COSMIC,
        defaultTypography = CardTypography.PLAYFUL,
        defaultAlignment = CardAlignment.CENTER
    )
}

enum class CardIcon(
    val label: String,
    @param:DrawableRes val drawableRes: Int?
) {
    NONE("None", null),
    WAND("Wand", R.drawable.ic_card_wand),
    LIGHTNING("Lightning", R.drawable.ic_card_lightning),
    MOON("Moon", R.drawable.ic_card_moon),
    SWORD("Sword", R.drawable.ic_card_sword),
    FEATHER("Feather", R.drawable.ic_card_feather),
    BOOK("Book", R.drawable.ic_card_book),
    LEAF("Leaf", R.drawable.ic_card_leaf),
    SPARKLES("Sparkles", R.drawable.ic_card_sparkles)
}

enum class IconPlacement(val label: String) {
    OPPOSITE_CORNERS("Opposite"),
    TOP_RIGHT("Top"),
    BOTTOM_RIGHT("Bottom")
}

data class CardStyle(
    val template: CardTemplate = CardTemplate.WARM_PAPER,
    val typography: CardTypography = template.defaultTypography,
    val alignment: CardAlignment = template.defaultAlignment,
    val aspectRatio: CardAspectRatio = CardAspectRatio.PORTRAIT_4_5,
    val fontSizeOffsetSp: Float = 0f,
    val icon: CardIcon = CardIcon.NONE,
    val iconPlacement: IconPlacement = IconPlacement.OPPOSITE_CORNERS
) {
    companion object {
        const val MIN_FONT_OFFSET_SP = -4f
        const val MAX_FONT_OFFSET_SP = 14f
        const val FONT_STEP_SP = 2f
    }
}
