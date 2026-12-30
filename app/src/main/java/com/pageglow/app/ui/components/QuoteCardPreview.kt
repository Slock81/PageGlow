package com.pageglow.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pageglow.app.model.QuoteDraft

private val WarmPaperTop = Color(0xFFFBF8F1)
private val WarmPaperBottom = Color(0xFFF2EBDC)
private val EditorialInk = Color(0xFF1F1D1A)
private val EditorialMuted = Color(0xFF6B6257)
private val EditorialAccent = Color(0xFFB38B59)
private val CardBorder = Color(0xFFE4DAC6)

@Composable
fun QuoteCardPreview(
    draft: QuoteDraft,
    modifier: Modifier = Modifier
) {
    val displayQuote = draft.quote.trim().ifEmpty { "Your highlighted passage will appear here…" }
    val isPlaceholder = draft.quote.isBlank()
    val hasAuthor = draft.author.isNotBlank()
    val hasTitle = draft.bookTitle.isNotBlank()

    // Scale font size gently based on quote length so both short and long passages breathe well.
    val quoteFontSize = when {
        displayQuote.length > 260 -> 15.sp
        displayQuote.length > 160 -> 17.sp
        displayQuote.length > 90 -> 19.sp
        else -> 22.sp
    }
    val quoteLineHeight = when {
        displayQuote.length > 260 -> 22.sp
        displayQuote.length > 160 -> 25.sp
        displayQuote.length > 90 -> 28.sp
        else -> 31.sp
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(0.8f),
        shape = RoundedCornerShape(16.dp),
        shadowElevation = 6.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(16.dp))
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(WarmPaperTop, WarmPaperBottom)
                    )
                )
                .border(
                    width = 1.dp,
                    color = CardBorder,
                    shape = RoundedCornerShape(16.dp)
                )
                .padding(horizontal = 28.dp, vertical = 32.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "“",
                    fontFamily = FontFamily.Serif,
                    fontSize = 48.sp,
                    lineHeight = 40.sp,
                    color = EditorialAccent.copy(alpha = 0.7f)
                )

                Text(
                    text = displayQuote,
                    fontFamily = FontFamily.Serif,
                    fontSize = quoteFontSize,
                    lineHeight = quoteLineHeight,
                    color = if (isPlaceholder) EditorialMuted.copy(alpha = 0.6f) else EditorialInk,
                    textAlign = TextAlign.Start,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .padding(vertical = 8.dp)
                )

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.Start
                ) {
                    if (hasAuthor || hasTitle) {
                        Box(
                            modifier = Modifier
                                .width(36.dp)
                                .height(2.dp)
                                .background(EditorialAccent.copy(alpha = 0.65f))
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    if (hasAuthor) {
                        Text(
                            text = draft.author.trim(),
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            letterSpacing = 0.4.sp,
                            color = EditorialInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (hasTitle) {
                        Text(
                            text = draft.bookTitle.trim(),
                            fontFamily = FontFamily.Serif,
                            fontStyle = FontStyle.Italic,
                            fontSize = 13.sp,
                            color = EditorialMuted,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = if (hasAuthor) 2.dp else 0.dp)
                        )
                    }
                }
            }
        }
    }
}
