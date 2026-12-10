package com.nishan.companion.video

import android.graphics.Matrix
import androidx.media3.effect.MatrixTransformation
import androidx.media3.effect.GlShaderProgram
import androidx.media3.effect.GlTextureProcessor
import androidx.media3.transformer.ExportResult
import kotlinx.serialization.Serializable

/**
 * Base interface for all video effects.
 */
sealed interface VideoEffect {
    /**
     * Apply this effect to a Transformer builder.
     */
    fun applyToTransformer(builder: androidx.media3.transformer.Transformer.Builder): androidx.media3.transformer.Transformer.Builder
}

/**
 * Zoom/Pan animation effect using MatrixTransformation.
 * Creates smooth zoom in/out and pan animations over time.
 */
@Serializable
data class ZoomPanEffect(
    val startScale: Float = 1.0f,
    val endScale: Float = 1.0f,
    val startX: Float = 0.0f,  // -1 to 1 (left to right)
    val endX: Float = 0.0f,
    val startY: Float = 0.0f,  // -1 to 1 (top to bottom)
    val endY: Float = 0.0f,
    val durationMs: Long = 1000,
    val easing: EasingType = EasingType.LINEAR,
) : VideoEffect {
    
    override fun applyToTransformer(
        builder: androidx.media3.transformer.Transformer.Builder
    ): androidx.media3.transformer.Transformer.Builder {
        val effect = MatrixTransformation { presentationTimeUs ->
            val progress = (presentationTimeUs / 1000f / durationMs).coerceIn(0f, 1f)
            val easedProgress = easing.apply(progress)
            
            val scale = startScale + (endScale - startScale) * easedProgress
            val tx = startX + (endX - startX) * easedProgress
            val ty = startY + (endY - startY) * easedProgress
            
            val matrix = Matrix()
            matrix.postScale(scale, scale)
            matrix.postTranslate(tx, ty)
            matrix
        }
        
        return builder.addVideoEffect(effect)
    }
    
    companion object {
        fun zoomIn(scale: Float = 2.0f, durationMs: Long = 1000): ZoomPanEffect =
            ZoomPanEffect(startScale = 1.0f, endScale = scale, durationMs = durationMs)
        
        fun zoomOut(scale: Float = 2.0f, durationMs: Long = 1000): ZoomPanEffect =
            ZoomPanEffect(startScale = scale, endScale = 1.0f, durationMs = durationMs)
        
        fun pan(
            fromX: Float, fromY: Float,
            toX: Float, toY: Float,
            durationMs: Long = 1000
        ): ZoomPanEffect =
            ZoomPanEffect(startX = fromX, endX = toX, startY = fromY, endY = toY, durationMs = durationMs)
        
        fun kenBurns(
            startScale: Float = 1.0f, endScale: Float = 1.5f,
            startX: Float = 0f, endX: Float = 0.2f,
            startY: Float = 0f, endY: Float = 0.1f,
            durationMs: Long = 5000
        ): ZoomPanEffect =
            ZoomPanEffect(
                startScale = startScale, endScale = endScale,
                startX = startX, endX = endX,
                startY = startY, endY = endY,
                durationMs = durationMs,
                easing = EasingType.EASE_IN_OUT
            )
    }
}

/**
 * Fade in/out effect.
 */
@Serializable
data class FadeEffect(
    val fadeInMs: Long = 500,
    val fadeOutMs: Long = 500,
) : VideoEffect {
    override fun applyToTransformer(
        builder: androidx.media3.transformer.Transformer.Builder
    ): androidx.media3.transformer.Transformer.Builder {
        // Media3 doesn't have built-in fade, use custom shader
        val fadeInShader = GlShaderProgram(
            """
            varying vec2 texCoord;
            uniform sampler2D tex;
            uniform float progress;
            uniform float fadeInDuration;
            uniform float fadeOutDuration;
            uniform float totalDuration;
            
            void main() {
                float alpha = 1.0;
                if (progress < fadeInDuration) {
                    alpha = progress / fadeInDuration;
                } else if (progress > totalDuration - fadeOutDuration) {
                    alpha = (totalDuration - progress) / fadeOutDuration;
                }
                vec4 color = texture2D(tex, texCoord);
                gl_FragColor = vec4(color.rgb, color.a * alpha);
            }
            """,
            """uniform float progress; uniform float fadeInDuration; uniform float fadeOutDuration; uniform float totalDuration;"""
        )
        
        val processor = GlTextureProcessor(fadeInShader) { _, _, _ -> }
        
        return builder.addVideoEffect(processor)
    }
}

/**
 * Color filter effects.
 */
@Serializable
sealed class ColorFilterEffect : VideoEffect {
    @Serializable
    data class Grayscale() : ColorFilterEffect() {
        override fun applyToTransformer(builder: androidx.media3.transformer.Transformer.Builder) =
            builder.addVideoEffect(androidx.media3.effect.RgbFilter.createGrayscaleFilter())
    }
    
    @Serializable
    data class Sepia(intensity: Float = 1.0f) : ColorFilterEffect() {
        override fun applyToTransformer(builder: androidx.media3.transformer.Transformer.Builder) =
            builder.addVideoEffect(androidx.media3.effect.RgbFilter.createSepiaFilter(intensity))
    }
    
    @Serializable
    data class ColorMatrix(matrix: FloatArray) : ColorFilterEffect() {
        override fun applyToTransformer(builder: androidx.media3.transformer.Transformer.Builder) =
            builder.addVideoEffect(androidx.media3.effect.RgbFilter(matrix))
    }
    
    @Serializable
    data class Brightness(value: Float) : ColorFilterEffect() {
        override fun applyToTransformer(builder: androidx.media3.transformer.Transformer.Builder) {
            val matrix = FloatArray(20).apply {
                this[0] = 1f; this[6] = 1f; this[12] = 1f; this[18] = 1f
                this[4] = value; this[9] = value; this[14] = value
            }
            builder.addVideoEffect(androidx.media3.effect.RgbFilter(matrix))
        }
    }
    
    @Serializable
    data class Contrast(value: Float) : ColorFilterEffect() {
        override fun applyToTransformer(builder: androidx.media3.transformer.Transformer.Builder) {
            val matrix = FloatArray(20).apply {
                this[0] = value; this[6] = value; this[12] = value; this[18] = 1f
                this[4] = 128f * (1f - value); this[9] = 128f * (1f - value); this[14] = 128f * (1f - value)
            }
            builder.addVideoEffect(androidx.media3.effect.RgbFilter(matrix))
        }
    }
    
    @Serializable
    data class Saturation(value: Float) : ColorFilterEffect() {
        override fun applyToTransformer(builder: androidx.media3.transformer.Transformer.Builder) {
            val inv = 1f - value
            val r = 0.213f * inv
            val g = 0.715f * inv
            val b = 0.072f * inv
            val matrix = floatArrayOf(
                r + value, g, b, 0f, 0f,
                r, g + value, b, 0f, 0f,
                r, g, b + value, 0f, 0f,
                0f, 0f, 0f, 1f, 0f
            )
            builder.addVideoEffect(androidx.media3.effect.RgbFilter(matrix))
        }
    }
}

/**
 * Blur effect.
 */
@Serializable
data class BlurEffect(val radius: Float = 10f) : VideoEffect {
    override fun applyToTransformer(builder: androidx.media3.transformer.Transformer.Builder) =
        builder.addVideoEffect(androidx.media3.effect.BlurEffect(radius))
}

/**
 * Rotation effect.
 */
@Serializable
data class RotationEffect(val degrees: Float) : VideoEffect {
    override fun applyToTransformer(builder: androidx.media3.transformer.Transformer.Builder) =
        builder.addVideoEffect(
            androidx.media3.effect.ScaleToFitTransformation.Builder()
                .setRotationDegrees(degrees)
                .build()
        )
}

/**
 * Scale to fit effect (crop/fit).
 */
@Serializable
data class ScaleToFitEffect(
    val mode: ScaleMode = ScaleMode.FIT,
    val width: Int = -1,
    val height: Int = -1,
) : VideoEffect {
    override fun applyToTransformer(builder: androidx.media3.transformer.Transformer.Builder) {
        val effectBuilder = androidx.media3.effect.ScaleToFitTransformation.Builder()
        if (width > 0 && height > 0) {
            effectBuilder.setTargetAspectRatio(width.toFloat() / height.toFloat())
        }
        builder.addVideoEffect(effectBuilder.build())
    }
    
    enum class ScaleMode { FIT, CROP, STRETCH }
}

/**
 * Custom OpenGL shader effect.
 */
@Serializable
data class CustomShaderEffect(
    val vertexShader: String,
    val fragmentShader: String,
    val uniforms: Map<String, Any> = emptyMap(),
) : VideoEffect {
    override fun applyToTransformer(builder: androidx.media3.transformer.Transformer.Builder) {
        val program = GlShaderProgram(vertexShader, fragmentShader)
        val processor = GlTextureProcessor(program) { gl, program, _ ->
            uniforms.forEach { (name, value) ->
                when (value) {
                    is Float -> program.setUniformFloat(name, value)
                    is Int -> program.setUniformInt(name, value)
                    is FloatArray -> program.setUniformFloatArray(name, value)
                    is IntArray -> program.setUniformIntArray(name, value)
                }
            }
        }
        builder.addVideoEffect(processor)
    }
}

/**
 * Easing functions for animations.
 */
enum class EasingType {
    LINEAR { override fun apply(t: Float) = t },
    EASE_IN { override fun apply(t: Float) = t * t },
    EASE_OUT { override fun apply(t: Float) = 1f - (1f - t) * (1f - t) },
    EASE_IN_OUT { override fun apply(t: Float) = if (t < 0.5f) 2f * t * t else 1f - 2f * (1f - t) * (1f - t) },
    EASE_IN_CUBIC { override fun apply(t: Float) = t * t * t },
    EASE_OUT_CUBIC { override fun apply(t: Float) = 1f - (1f - t).pow(3) },
    EASE_IN_QUART { override fun apply(t: Float) = t * t * t * t },
    EASE_OUT_QUART { override fun apply(t: Float) = 1f - (1f - t).pow(4) },
    BOUNCE_OUT { override fun apply(t: Float) = when {
        t < 1/2.75f -> 7.5625f * t * t
        t < 2/2.75f -> 7.5625f * (t - 1.5f/2.75f).pow(2) + 0.75f
        t < 2.5/2.75f -> 7.5625f * (t - 2.25f/2.75f).pow(2) + 0.9375f
        else -> 7.5625f * (t - 2.625f/2.75f).pow(2) + 0.984375f
    }},
    ELASTIC_OUT { override fun apply(t: Float) = (2f.pow(-10f * t) * (t - 0.075f) * (2f * 3.14159f / 0.3f).sin() + 1f) },
    
    abstract fun apply(t: Float): Float
}
