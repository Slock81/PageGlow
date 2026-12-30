package com.pageglow.app.domain

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RectF
import androidx.compose.ui.graphics.toArgb
import androidx.core.content.ContextCompat
import com.pageglow.app.model.CardBackdrop
import com.pageglow.app.model.CardStyle
import com.pageglow.app.model.CardTemplate
import com.pageglow.app.model.IconPlacement

/**
 * Draws subtle scenic/editorial vector backdrops and corner icons onto any Android Canvas
 * so that live Compose previews and 1080px PNG exports render identically.
 */
object BackdropRenderer {

    fun draw(context: Context, canvas: Canvas, width: Float, height: Float, style: CardStyle) {
        val template = style.template
        when (template.backdrop) {
            CardBackdrop.NONE -> Unit
            CardBackdrop.DARK_FANTASY -> drawDarkFantasy(canvas, width, height, template)
            CardBackdrop.COSMIC -> drawCosmic(canvas, width, height, template)
            CardBackdrop.BOTANICAL -> drawBotanical(canvas, width, height, template)
            CardBackdrop.ARCH_FRAME -> drawArchFrame(canvas, width, height, template)
        }

        val iconRes = style.icon.drawableRes ?: return
        val drawable = ContextCompat.getDrawable(context, iconRes)?.mutate() ?: return
        drawable.setTint(template.accentColor.toArgb())
        drawable.alpha = 145

        val scale = width / 360f
        val iconSize = (20f * scale).toInt()
        val inset = (16f * scale).toInt()
        val w = width.toInt()
        val h = height.toInt()

        when (style.iconPlacement) {
            IconPlacement.OPPOSITE_CORNERS -> {
                drawable.setBounds(w - inset - iconSize, inset, w - inset, inset + iconSize)
                drawable.draw(canvas)
                drawable.setBounds(inset, h - inset - iconSize, inset + iconSize, h - inset)
                drawable.draw(canvas)
            }
            IconPlacement.TOP_RIGHT -> {
                drawable.setBounds(w - inset - iconSize, inset, w - inset, inset + iconSize)
                drawable.draw(canvas)
            }
            IconPlacement.BOTTOM_RIGHT -> {
                drawable.setBounds(w - inset - iconSize, h - inset - iconSize, w - inset, h - inset)
                drawable.draw(canvas)
            }
        }
    }

    private fun drawDarkFantasy(canvas: Canvas, width: Float, height: Float, template: CardTemplate) {
        val accent = template.accentColor.toArgb()

        // Stars
        val starPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accent
            alpha = 55
        }
        val starCoords = listOf(
            0.16f to 0.14f, 0.28f to 0.09f, 0.44f to 0.16f,
            0.62f to 0.11f, 0.87f to 0.24f, 0.12f to 0.34f,
            0.91f to 0.42f, 0.22f to 0.54f
        )
        starCoords.forEachIndexed { idx, (rx, ry) ->
            val radius = (if (idx % 2 == 0) 2.2f else 1.4f) * (width / 360f)
            canvas.drawCircle(width * rx, height * ry, radius, starPaint)
        }

        // Crescent moon in top-right (drawn using saveLayer + DST_OUT cutout)
        val moonRadius = width * 0.075f
        val moonCx = width * 0.82f
        val moonCy = height * 0.15f
        val layerId = canvas.saveLayer(
            moonCx - moonRadius * 1.5f,
            moonCy - moonRadius * 1.5f,
            moonCx + moonRadius * 1.5f,
            moonCy + moonRadius * 1.5f,
            null
        )
        val moonPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accent
            alpha = 65
        }
        canvas.drawCircle(moonCx, moonCy, moonRadius, moonPaint)
        val cutoutPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            xfermode = PorterDuffXfermode(PorterDuff.Mode.DST_OUT)
        }
        canvas.drawCircle(
            moonCx + moonRadius * 0.42f,
            moonCy - moonRadius * 0.22f,
            moonRadius * 0.88f,
            cutoutPaint
        )
        canvas.restoreToCount(layerId)

        // Distant castle & mountain silhouette along the bottom edge
        val silhouettePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF070810.toInt()
            alpha = 140
        }
        val base = height
        val castle = Path().apply {
            moveTo(0f, base)
            lineTo(0f, base * 0.89f)
            lineTo(width * 0.18f, base * 0.84f)
            lineTo(width * 0.34f, base * 0.88f)
            // Left tower
            lineTo(width * 0.40f, base * 0.88f)
            lineTo(width * 0.40f, base * 0.79f)
            lineTo(width * 0.425f, base * 0.74f) // spire
            lineTo(width * 0.45f, base * 0.79f)
            lineTo(width * 0.45f, base * 0.85f)
            // Central keep
            lineTo(width * 0.49f, base * 0.85f)
            lineTo(width * 0.49f, base * 0.76f)
            lineTo(width * 0.525f, base * 0.70f) // tall spire
            lineTo(width * 0.56f, base * 0.76f)
            lineTo(width * 0.56f, base * 0.84f)
            // Right tower
            lineTo(width * 0.60f, base * 0.84f)
            lineTo(width * 0.60f, base * 0.80f)
            lineTo(width * 0.625f, base * 0.75f)
            lineTo(width * 0.65f, base * 0.80f)
            lineTo(width * 0.65f, base * 0.87f)
            // Ridge to right
            lineTo(width * 0.82f, base * 0.83f)
            lineTo(width, base * 0.88f)
            lineTo(width, base)
            close()
        }
        canvas.drawPath(castle, silhouettePaint)
    }

    private fun drawCosmic(canvas: Canvas, width: Float, height: Float, template: CardTemplate) {
        val accent = template.accentColor.toArgb()
        val scale = width / 360f
        val starPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accent
            alpha = 65
        }
        val points = listOf(
            0.14f to 0.12f, 0.84f to 0.14f, 0.74f to 0.22f,
            0.22f to 0.28f, 0.89f to 0.52f, 0.11f to 0.68f,
            0.78f to 0.84f, 0.26f to 0.88f
        )
        points.forEachIndexed { idx, (rx, ry) ->
            val cx = width * rx
            val cy = height * ry
            val r = (if (idx % 3 == 0) 6f else 3f) * scale
            if (idx % 3 == 0) {
                // Four-point sparkle
                val sparkle = Path().apply {
                    moveTo(cx, cy - r)
                    quadTo(cx, cy, cx + r, cy)
                    quadTo(cx, cy, cx, cy + r)
                    quadTo(cx, cy, cx - r, cy)
                    quadTo(cx, cy, cx, cy - r)
                    close()
                }
                canvas.drawPath(sparkle, starPaint)
            } else {
                canvas.drawCircle(cx, cy, r * 0.55f, starPaint)
            }
        }
    }

    private fun drawBotanical(canvas: Canvas, width: Float, height: Float, template: CardTemplate) {
        val leafPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = template.accentColor.toArgb()
            alpha = 38
            style = Paint.Style.FILL
        }
        val stemPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = template.accentColor.toArgb()
            alpha = 48
            style = Paint.Style.STROKE
            strokeWidth = 1.5f * (width / 360f)
        }

        // Top-right gentle botanical sprig
        val stem = Path().apply {
            moveTo(width * 0.96f, height * 0.03f)
            quadTo(width * 0.82f, height * 0.12f, width * 0.76f, height * 0.24f)
        }
        canvas.drawPath(stem, stemPaint)

        val leaves = listOf(
            Triple(0.87f, 0.09f, -25f),
            Triple(0.82f, 0.14f, 30f),
            Triple(0.79f, 0.19f, -20f)
        )
        leaves.forEach { (rx, ry, deg) ->
            canvas.save()
            canvas.translate(width * rx, height * ry)
            canvas.rotate(deg)
            val oval = RectF(-width * 0.025f, -width * 0.055f, width * 0.025f, width * 0.055f)
            canvas.drawOval(oval, leafPaint)
            canvas.restore()
        }
    }

    private fun drawArchFrame(canvas: Canvas, width: Float, height: Float, template: CardTemplate) {
        val scale = width / 360f
        val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = template.accentColor.toArgb()
            alpha = 70
            style = Paint.Style.STROKE
            strokeWidth = 1.25f * scale
        }
        val inset = 14f * scale
        val archRadius = (width - inset * 2) / 2f
        val path = Path().apply {
            moveTo(inset, height - inset)
            lineTo(inset, inset + archRadius)
            arcTo(
                RectF(inset, inset, width - inset, inset + archRadius * 2),
                180f,
                180f,
                false
            )
            lineTo(width - inset, height - inset)
            close()
        }
        canvas.drawPath(path, framePaint)
    }
}
