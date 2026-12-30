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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pageglow.app.model.CardAlignment
import com.pageglow.app.model.CardStyle
import com.pageglow.app.model.CardTypography
import com.pageglow.app.model.QuoteDraft

@Composable
fun QuoteCardPreview(
    draft: QuoteDraft,
    style: CardStyle,
    modifier: Modifier = Modifier
) {
    val template = style.template
    val displayQuote = draft.quote.trim().ifEmpty { "Your highlighted passage will appear here…" }
    val isPlaceholder = draft.quote.isBlank()
    val hasAuthor = draft.author.isNotBlank()
    val hasTitle = draft.bookTitle.isNotBlank()

    val quoteFontFamily = when (style.typography) {
        CardTypography.SERIF -> FontFamily.Serif
        CardTypography.SANS -> FontFamily.SansSerif
        CardTypography.MONO -> FontFamily.Monospace
    }

    val textAlign = when (style.alignment) {
        CardAlignment.START -> TextAlign.Start
        CardAlignment.CENTER -> TextAlign.Center
    }
    val horizontalAlignment = when (style.alignment) {
        CardAlignment.START -> Alignment.Start
        CardAlignment.CENTER -> Alignment.CenterHorizontally
    }

    val isSquare = style.aspectRatio == com.pageglow.app.model.CardAspectRatio.SQUARE_1_1
    val quoteFontSize = when {
        displayQuote.length > 340 -> if (isSquare) 13.sp else 14.sp
        displayQuote.length > 260 -> if (isSquare) 14.sp else 15.sp
        displayQuote.length > 160 -> if (isSquare) 15.sp else 17.sp
        displayQuote.length > 90 -> if (isSquare) 17.sp else 19.sp
        else -> if (isSquare) 20.sp else 22.sp
    }
    val quoteLineHeight = quoteFontSize * 1.42f

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(style.aspectRatio.ratio),
        shape = RoundedCornerShape(16.dp),
        shadowElevation = 6.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(16.dp))
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(template.backgroundTop, template.backgroundBottom),
                        start = Offset(0f, 0f),
                        end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                    )
                )
                .border(
                    width = 1.dp,
                    color = template.borderColor,
                    shape = RoundedCornerShape(16.dp)
                )
                .padding(horizontal = 28.dp, vertical = 28.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = horizontalAlignment
            ) {
                Text(
                    text = "“",
                    fontFamily = quoteFontFamily,
                    fontSize = 44.sp,
                    lineHeight = 36.sp,
                    color = template.accentColor.copy(alpha = 0.78f),
                    textAlign = textAlign,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = displayQuote,
                    fontFamily = quoteFontFamily,
                    fontSize = quoteFontSize,
                    lineHeight = quoteLineHeight,
                    color = if (isPlaceholder) template.mutedTextColor.copy(alpha = 0.6f) else template.textColor,
                    textAlign = textAlign,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .padding(vertical = 8.dp)
                )

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = horizontalAlignment
                ) {
                    if (hasAuthor || hasTitle) {
                        Box(
                            modifier = Modifier
                                .width(36.dp)
                                .height(2.dp)
                                .background(template.accentColor.copy(alpha = 0.75f))
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    if (hasAuthor) {
                        Text(
                            text = draft.author.trim(),
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            letterSpacing = 0.4.sp,
                            color = template.textColor,
                            textAlign = textAlign,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    if (hasTitle) {
                        Text(
                            text = draft.bookTitle.trim(),
                            fontFamily = quoteFontFamily,
                            fontStyle = FontStyle.Italic,
                            fontSize = 13.sp,
                            color = template.mutedTextColor,
                            textAlign = textAlign,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = if (hasAuthor) 2.dp else 0.dp)
                        )
                    }
                }
            }
        }
    }
}
