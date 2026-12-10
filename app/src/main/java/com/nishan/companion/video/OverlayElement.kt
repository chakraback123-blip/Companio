package com.nishan.companion.video

import android.graphics.Color
import android.graphics.Typeface
import android.net.Uri
import androidx.media3.common.MediaItem
import androidx.media3.effect.OverlaySettings
import androidx.media3.effect.TextOverlay
import androidx.media3.transformer.EditedMediaItem
import kotlinx.serialization.Serializable

/**
 * Base interface for overlay elements (text, images, stickers, etc.).
 */
sealed interface OverlayElement {
    val id: String
    val startTimeMs: Long
    val endTimeMs: Long  // -1 for until end
    val x: Float  // 0 to 1 (left to right)
    val y: Float  // 0 to 1 (top to bottom)
    val width: Float  // 0 to 1 (relative to video width)
    val height: Float  // 0 to 1 (relative to video height)
    val rotation: Float  // degrees
    val opacity: Float  // 0 to 1
    
    fun toOverlaySettings(): OverlaySettings
}

/**
 * Text overlay with styling options.
 */
@Serializable
data class TextOverlayElement(
    override val id: String = java.util.UUID.randomUUID().toString(),
    val text: String,
    override val startTimeMs: Long = 0,
    override val endTimeMs: Long = -1,
    override val x: Float = 0.5f,
    override val y: Float = 0.5f,
    override val width: Float = 0.8f,
    override val height: Float = 0.2f,
    override val rotation: Float = 0f,
    override val opacity: Float = 1f,
    val fontSize: Int = 48,
    val fontColor: Int = Color.WHITE,
    val backgroundColor: Int = Color.TRANSPARENT,
    val strokeWidth: Float = 0f,
    val strokeColor: Int = Color.BLACK,
    val alignment: Alignment = Alignment.CENTER,
    val fontFamily: String = "sans-serif",
    val isBold: Boolean = false,
    val isItalic: Boolean = false,
    val animation: TextAnimation? = null,
) : OverlayElement {
    
    override fun toOverlaySettings(): OverlaySettings {
        val builder = OverlaySettings.Builder()
            .setPosition(x, y, OverlaySettings.ANCHOR_CENTER)
            .setSize(width, height)
            .setRotationDegrees(rotation)
            .setOpacity(opacity)
        
        if (animation != null) {
            // Animation would be handled by custom effect
        }
        
        return builder.build()
    }
    
    fun toTextOverlay(): TextOverlay {
        val spannable = android.text.SpannableString(text)
        // Apply styling...
        return TextOverlay.createStaticTextOverlay(
            spannable,
            toOverlaySettings()
        )
    }
    
    enum class Alignment { LEFT, CENTER, RIGHT }
    
    @Serializable
    sealed class TextAnimation {
        @Serializable data class FadeIn(val durationMs: Long = 500) : TextAnimation()
        @Serializable data class FadeOut(val durationMs: Long = 500) : TextAnimation()
        @Serializable data class Typewriter(val charDelayMs: Long = 50) : TextAnimation()
        @Serializable data class SlideIn(val fromX: Float, val fromY: Float, val durationMs: Long = 500) : TextAnimation()
        @Serializable data class ScaleIn(val durationMs: Long = 500) : TextAnimation()
        @Serializable data class Bounce(val durationMs: Long = 800) : TextAnimation()
    }
}

/**
 * Image overlay (stickers, logos, watermarks).
 */
@Serializable
data class ImageOverlayElement(
    override val id: String = java.util.UUID.randomUUID().toString(),
    val imageUri: String,
    override val startTimeMs: Long = 0,
    override val endTimeMs: Long = -1,
    override val x: Float = 0.5f,
    override val y: Float = 0.5f,
    override val width: Float = 0.3f,
    override val height: Float = 0.3f,
    override val rotation: Float = 0f,
    override val opacity: Float = 1f,
    val scaleType: ScaleType = ScaleType.FIT_CENTER,
    val animation: ImageAnimation? = null,
) : OverlayElement {
    
    override fun toOverlaySettings(): OverlaySettings {
        return OverlaySettings.Builder()
            .setPosition(x, y, OverlaySettings.ANCHOR_CENTER)
            .setSize(width, height)
            .setRotationDegrees(rotation)
            .setOpacity(opacity)
            .build()
    }
    
    fun toMediaItem(): MediaItem = MediaItem.fromUri(imageUri)
    
    enum class ScaleType { FIT_CENTER, CENTER_CROP, CENTER_INSIDE, FIT_XY }
    
    @Serializable
    sealed class ImageAnimation {
        @Serializable data class FadeIn(val durationMs: Long = 500) : ImageAnimation()
        @Serializable data class FadeOut(val durationMs: Long = 500) : ImageAnimation()
        @Serializable data class SlideIn(val fromX: Float, val fromY: Float, val durationMs: Long = 500) : ImageAnimation()
        @Serializable data class ScaleIn(val durationMs: Long = 500) : ImageAnimation()
        @Serializable data class RotateIn(val durationMs: Long = 500) : ImageAnimation()
        @Serializable data class KenBurns(val durationMs: Long = 5000) : ImageAnimation()
        @Serializable data class Pulse(val durationMs: Long = 1000, val repeatCount: Int = -1) : ImageAnimation()
    }
}

/**
 * Video overlay (picture-in-picture).
 */
@Serializable
data class VideoOverlayElement(
    override val id: String = java.util.UUID.randomUUID().toString(),
    val videoUri: String,
    override val startTimeMs: Long = 0,
    override val endTimeMs: Long = -1,
    override val x: Float = 0.7f,
    override val y: Float = 0.7f,
    override val width: Float = 0.3f,
    override val height: Float = 0.3f,
    override val rotation: Float = 0f,
    override val opacity: Float = 1f,
    val volume: Float = 0.5f,
) : OverlayElement {
    override fun toOverlaySettings(): OverlaySettings {
        return OverlaySettings.Builder()
            .setPosition(x, y, OverlaySettings.ANCHOR_CENTER)
            .setSize(width, height)
            .setRotationDegrees(rotation)
            .setOpacity(opacity)
            .build()
    }
}

/**
 * Shape overlay (rectangles, circles, lines for highlighting).
 */
@Serializable
data class ShapeOverlayElement(
    override val id: String = java.util.UUID.randomUUID().toString(),
    val shapeType: ShapeType,
    override val startTimeMs: Long = 0,
    override val endTimeMs: Long = -1,
    override val x: Float = 0.5f,
    override val y: Float = 0.5f,
    override val width: Float = 0.5f,
    override val height: Float = 0.5f,
    override val rotation: Float = 0f,
    override val opacity: Float = 1f,
    val fillColor: Int = Color.TRANSPARENT,
    val strokeColor: Int = Color.WHITE,
    val strokeWidth: Float = 4f,
    val cornerRadius: Float = 0f,
) : OverlayElement {
    override fun toOverlaySettings(): OverlaySettings {
        return OverlaySettings.Builder()
            .setPosition(x, y, OverlaySettings.ANCHOR_CENTER)
            .setSize(width, height)
            .setRotationDegrees(rotation)
            .setOpacity(opacity)
            .build()
    }
    
    enum class ShapeType { RECTANGLE, CIRCLE, ROUNDED_RECT, LINE, ARROW }
}

/**
 * Progress bar overlay (for loading, timers, etc.).
 */
@Serializable
data class ProgressOverlayElement(
    override val id: String = java.util.UUID.randomUUID().toString(),
    override val startTimeMs: Long = 0,
    override val endTimeMs: Long = -1,
    override val x: Float = 0.5f,
    override val y: Float = 0.9f,
    override val width: Float = 0.9f,
    override val height: Float = 0.02f,
    override val rotation: Float = 0f,
    override val opacity: Float = 1f,
    val progress: Float = 0f,  // 0 to 1
    val trackColor: Int = Color.parseColor("#80FFFFFF"),
    val progressColor: Int = Color.WHITE,
    val cornerRadius: Float = 4f,
) : OverlayElement {
    override fun toOverlaySettings(): OverlaySettings {
        return OverlaySettings.Builder()
            .setPosition(x, y, OverlaySettings.ANCHOR_CENTER)
            .setSize(width, height)
            .setRotationDegrees(rotation)
            .setOpacity(opacity)
            .build()
    }
}

/**
 * Helper functions for creating common overlays.
 */
object OverlayFactory {
    fun title(text: String, startMs: Long = 0, durationMs: Long = 3000): TextOverlayElement =
        TextOverlayElement(
            text = text,
            startTimeMs = startMs,
            endTimeMs = startMs + durationMs,
            x = 0.5f, y = 0.15f,
            fontSize = 64,
            fontColor = Color.WHITE,
            strokeWidth = 2f,
            strokeColor = Color.BLACK,
            animation = TextOverlayElement.TextAnimation.FadeIn(500)
        )
    
    fun subtitle(text: String, startMs: Long = 0, durationMs: Long = 3000): TextOverlayElement =
        TextOverlayElement(
            text = text,
            startTimeMs = startMs,
            endTimeMs = startMs + durationMs,
            x = 0.5f, y = 0.85f,
            fontSize = 36,
            fontColor = Color.WHITE,
            strokeWidth = 1f,
            strokeColor = Color.BLACK,
            animation = TextOverlayElement.TextAnimation.FadeIn(500)
        )
    
    fun watermark(imageUri: String, opacity: Float = 0.3f): ImageOverlayElement =
        ImageOverlayElement(
            imageUri = imageUri,
            x = 0.95f, y = 0.95f,
            width = 0.15f, height = 0.15f,
            opacity = opacity
        )
    
    fun logo(imageUri: String, startMs: Long = 0, durationMs: Long = 2000): ImageOverlayElement =
        ImageOverlayElement(
            imageUri = imageUri,
            startTimeMs = startMs,
            endTimeMs = startMs + durationMs,
            x = 0.5f, y = 0.5f,
            width = 0.4f, height = 0.4f,
            animation = ImageOverlayElement.ImageAnimation.ScaleIn(800)
        )
    
    fun lowerThird(name: String, title: String, startMs: Long = 0, durationMs: Long = 5000): List<TextOverlayElement> =
        listOf(
            TextOverlayElement(
                text = name,
                startTimeMs = startMs,
                endTimeMs = startMs + durationMs,
                x = 0.15f, y = 0.8f,
                width = 0.7f, height = 0.1f,
                fontSize = 40,
                fontColor = Color.WHITE,
                alignment = TextOverlayElement.Alignment.LEFT,
                animation = TextOverlayElement.TextAnimation.SlideIn(-0.2f, 0f, 400)
            ),
            TextOverlayElement(
                text = title,
                startTimeMs = startMs + 200,
                endTimeMs = startMs + durationMs,
                x = 0.15f, y = 0.88f,
                width = 0.7f, height = 0.08f,
                fontSize = 28,
                fontColor = Color.parseColor("#CCFFFFFF"),
                alignment = TextOverlayElement.Alignment.LEFT,
                animation = TextOverlayElement.TextAnimation.SlideIn(-0.2f, 0f, 400)
            )
        )
}
