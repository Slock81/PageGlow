package com.pageglow.app.domain

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.compose.ui.graphics.toArgb
import androidx.core.content.res.ResourcesCompat
import com.pageglow.app.model.CardAlignment
import com.pageglow.app.model.CardStyle
import com.pageglow.app.model.QuoteDraft

/**
 * Renders a QuoteDraft + CardStyle to a high-resolution Bitmap (1080px wide)
 * matching the live Compose preview proportions.
 */
object CardRenderer {

    fun render(context: Context, draft: QuoteDraft, style: CardStyle): Bitmap {
        val width = style.aspectRatio.widthPx
        val height = style.aspectRatio.heightPx
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val template = style.template
        val scale = width / 360f // 3.0f for 1080px width
        val paddingH = 28f * scale
        val paddingV = 28f * scale
        val contentWidth = (width - paddingH * 2).toInt()

        // Background gradient
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f,
                0f,
                width.toFloat(),
                height.toFloat(),
                template.backgroundTop.toArgb(),
                template.backgroundBottom.toArgb(),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // Subtle inner border frame
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.style = Paint.Style.STROKE
            strokeWidth = 1f * scale
            color = template.borderColor.toArgb()
        }
        val inset = 0.5f * scale
        canvas.drawRect(
            inset,
            inset,
            width - inset,
            height - inset,
            borderPaint
        )

        BackdropRenderer.draw(context, canvas, width.toFloat(), height.toFloat(), style)

        val baseTypeface = style.typography.fontRes?.let { resId ->
            ResourcesCompat.getFont(context, resId)
        } ?: Typeface.SANS_SERIF

        val layoutAlignment = when (style.alignment) {
            CardAlignment.START -> Layout.Alignment.ALIGN_NORMAL
            CardAlignment.CENTER -> Layout.Alignment.ALIGN_CENTER
        }

        // Opening quotation mark
        val quoteMarkPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = baseTypeface
            textSize = 44f * scale
            color = template.accentColor.copy(alpha = 0.78f).toArgb()
            textAlign = when (style.alignment) {
                CardAlignment.START -> Paint.Align.LEFT
                CardAlignment.CENTER -> Paint.Align.CENTER
            }
        }
        val quoteMarkX = when (style.alignment) {
            CardAlignment.START -> paddingH
            CardAlignment.CENTER -> width / 2f
        }
        val quoteMarkY = paddingV - quoteMarkPaint.fontMetrics.ascent
        canvas.drawText("“", quoteMarkX, quoteMarkY, quoteMarkPaint)
        val topSectionBottom = paddingV + (40f * scale)

        // Attribution block (measured from bottom up so quote is centered in remaining space)
        val authorText = draft.author.trim()
        val titleText = draft.bookTitle.trim()
        val hasAuthor = authorText.isNotEmpty()
        val hasTitle = titleText.isNotEmpty()

        val authorPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 14f * scale
            letterSpacing = 0.03f
            color = template.textColor.toArgb()
        }
        val authorLayout = if (hasAuthor) {
            StaticLayout.Builder.obtain(authorText, 0, authorText.length, authorPaint, contentWidth)
                .setAlignment(layoutAlignment)
                .setMaxLines(1)
                .build()
        } else {
            null
        }

        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(baseTypeface, Typeface.ITALIC)
            textSize = 13f * scale
            color = template.mutedTextColor.toArgb()
        }
        val titleLayout = if (hasTitle) {
            StaticLayout.Builder.obtain(titleText, 0, titleText.length, titlePaint, contentWidth)
                .setAlignment(layoutAlignment)
                .setMaxLines(2)
                .build()
        } else {
            null
        }

        val dividerHeight = if (hasAuthor || hasTitle) 2f * scale else 0f
        val dividerGap = if (hasAuthor || hasTitle) 10f * scale else 0f
        val authorToTitleGap = if (hasAuthor && hasTitle) 2f * scale else 0f
        val attributionHeight = dividerHeight +
            dividerGap +
            (authorLayout?.height?.toFloat() ?: 0f) +
            authorToTitleGap +
            (titleLayout?.height?.toFloat() ?: 0f)

        val attributionTop = height - paddingV - attributionHeight

        if (hasAuthor || hasTitle) {
            val dividerWidth = 36f * scale
            val dividerLeft = when (style.alignment) {
                CardAlignment.START -> paddingH
                CardAlignment.CENTER -> (width - dividerWidth) / 2f
            }
            val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = template.accentColor.copy(alpha = 0.75f).toArgb()
            }
            canvas.drawRect(
                RectF(dividerLeft, attributionTop, dividerLeft + dividerWidth, attributionTop + dividerHeight),
                dividerPaint
            )

            var currentY = attributionTop + dividerHeight + dividerGap
            authorLayout?.let { layout ->
                canvas.save()
                canvas.translate(paddingH, currentY)
                layout.draw(canvas)
                canvas.restore()
                currentY += layout.height + authorToTitleGap
            }
            titleLayout?.let { layout ->
                canvas.save()
                canvas.translate(paddingH, currentY)
                layout.draw(canvas)
                canvas.restore()
            }
        }

        // Quote body centered vertically in available space, shrinking font size if needed to prevent clipping
        val displayQuote = draft.quote.trim().ifEmpty { "Your highlighted passage will appear here…" }
        val isSquare = style.aspectRatio == com.pageglow.app.model.CardAspectRatio.SQUARE_1_1
        val baseSp = when {
            displayQuote.length > 340 -> if (isSquare) 13f else 14f
            displayQuote.length > 260 -> if (isSquare) 14f else 15f
            displayQuote.length > 160 -> if (isSquare) 15f else 17f
            displayQuote.length > 90 -> if (isSquare) 17f else 19f
            else -> if (isSquare) 20f else 22f
        }
        val startSp = (baseSp + style.fontSizeOffsetSp).coerceAtLeast(11f)
        val availableTop = topSectionBottom + (8f * scale)
        val availableBottom = attributionTop - (12f * scale)
        val availableHeight = (availableBottom - availableTop).coerceAtLeast(0f)

        val quotePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = baseTypeface
            color = if (draft.quote.isBlank()) {
                template.mutedTextColor.copy(alpha = 0.6f).toArgb()
            } else {
                template.textColor.toArgb()
            }
        }

        var currentSp = startSp
        var quoteLayout: StaticLayout
        while (true) {
            val lineSp = currentSp * 1.42f
            quotePaint.textSize = currentSp * scale
            quoteLayout = StaticLayout.Builder
                .obtain(displayQuote, 0, displayQuote.length, quotePaint, contentWidth)
                .setAlignment(layoutAlignment)
                .setLineSpacing((lineSp - currentSp) * scale, 1f)
                .build()
            if (quoteLayout.height <= availableHeight || currentSp <= 11f) {
                break
            }
            currentSp -= 1f
        }

        val quoteTop = availableTop + ((availableHeight - quoteLayout.height).coerceAtLeast(0f) / 2f)

        canvas.save()
        canvas.translate(paddingH, quoteTop)
        quoteLayout.draw(canvas)
        canvas.restore()

        return bitmap
    }
}
