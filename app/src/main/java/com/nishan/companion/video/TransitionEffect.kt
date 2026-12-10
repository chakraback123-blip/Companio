package com.nishan.companion.video

import android.graphics.Matrix
import androidx.media3.effect.GlShaderProgram
import androidx.media3.effect.GlTextureProcessor
import androidx.media3.transformer.EditedMediaItem
import kotlinx.serialization.Serializable

/**
 * Transition effects between video clips.
 * These are applied at the composition level between consecutive clips.
 */
sealed interface TransitionEffect {
    val id: String
    val durationMs: Long
    
    /**
     * Apply this transition between two clips in a composition.
     */
    fun applyTransition(
        firstClip: EditedMediaItem.Builder,
        secondClip: EditedMediaItem.Builder,
        compositionBuilder: androidx.media3.transformer.Composition.Builder
    ): androidx.media3.transformer.Composition.Builder
}

/**
 * Cross dissolve (fade between clips).
 */
@Serializable
data class CrossDissolveTransition(
    override val id: String = java.util.UUID.randomUUID().toString(),
    override val durationMs: Long = 1000,
) : TransitionEffect {
    
    override fun applyTransition(
        firstClip: EditedMediaItem.Builder,
        secondClip: EditedMediaItem.Builder,
        compositionBuilder: androidx.media3.transformer.Composition.Builder
    ): androidx.media3.transformer.Composition.Builder {
        // Media3 handles cross dissolve via overlap in composition
        // This is a placeholder - actual implementation depends on composition structure
        return compositionBuilder
    }
}

/**
 * Slide transition (push, reveal, cover).
 */
@Serializable
data class SlideTransition(
    override val id: String = java.util.UUID.randomUUID().toString(),
    override val durationMs: Long = 800,
    val direction: Direction = Direction.LEFT_TO_RIGHT,
    val easing: EasingType = EasingType.EASE_IN_OUT,
) : TransitionEffect {
    
    override fun applyTransition(
        firstClip: EditedMediaItem.Builder,
        secondClip: EditedMediaItem.Builder,
        compositionBuilder: androidx.media3.transformer.Composition.Builder
    ): androidx.media3.transformer.Composition.Builder {
        // Custom slide transition using shader
        val vertexShader = """
            attribute vec4 position;
            attribute vec2 texCoord;
            varying vec2 vTexCoord;
            uniform mat4 transform;
            void main() {
                vTexCoord = texCoord;
                gl_Position = transform * position;
            }
        """
        
        val fragmentShader = """
            varying vec2 vTexCoord;
            uniform sampler2D tex0;
            uniform sampler2D tex1;
            uniform float progress;
            uniform int direction;
            
            void main() {
                float offset = progress;
                vec2 coord0 = vTexCoord;
                vec2 coord1 = vTexCoord;
                
                if (direction == 0) { // LEFT_TO_RIGHT
                    coord0.x -= offset;
                    coord1.x += 1.0 - offset;
                } else if (direction == 1) { // RIGHT_TO_LEFT
                    coord0.x += offset;
                    coord1.x -= 1.0 - offset;
                } else if (direction == 2) { // TOP_TO_BOTTOM
                    coord0.y -= offset;
                    coord1.y += 1.0 - offset;
                } else { // BOTTOM_TO_TOP
                    coord0.y += offset;
                    coord1.y -= 1.0 - offset;
                }
                
                vec4 color0 = texture2D(tex0, coord0);
                vec4 color1 = texture2D(tex1, coord1);
                
                if (direction == 0 || direction == 1) {
                    if (direction == 0) {
                        gl_FragColor = (vTexCoord.x < offset) ? color1 : color0;
                    } else {
                        gl_FragColor = (vTexCoord.x > 1.0 - offset) ? color1 : color0;
                    }
                } else {
                    if (direction == 2) {
                        gl_FragColor = (vTexCoord.y < offset) ? color1 : color0;
                    } else {
                        gl_FragColor = (vTexCoord.y > 1.0 - offset) ? color1 : color0;
                    }
                }
            }
        """
        
        // Note: Full implementation requires custom Composition
        return compositionBuilder
    }
    
    enum class Direction { LEFT_TO_RIGHT, RIGHT_TO_LEFT, TOP_TO_BOTTOM, BOTTOM_TO_TOP }
}

/**
 * Zoom transition (zoom into first clip, zoom out from second).
 */
@Serializable
data class ZoomTransition(
    override val id: String = java.util.UUID.randomUUID().toString(),
    override val durationMs: Long = 1000,
    val zoomFactor: Float = 2.0f,
    val easing: EasingType = EasingType.EASE_IN_OUT,
) : TransitionEffect {
    
    override fun applyTransition(
        firstClip: EditedMediaItem.Builder,
        secondClip: EditedMediaItem.Builder,
        compositionBuilder: androidx.media3.transformer.Composition.Builder
    ): androidx.media3.transformer.Composition.Builder {
        return compositionBuilder
    }
}

/**
 * Wipe transition (reveal with moving line/shape).
 */
@Serializable
data class WipeTransition(
    override val id: String = java.util.UUID.randomUUID().toString(),
    override val durationMs: Long = 1000,
    val wipeType: WipeType = WipeType.LINEAR,
    val angleDegrees: Float = 0f,
    val easing: EasingType = EasingType.LINEAR,
) : TransitionEffect {
    
    override fun applyTransition(
        firstClip: EditedMediaItem.Builder,
        secondClip: EditedMediaItem.Builder,
        compositionBuilder: androidx.media3.transformer.Composition.Builder
    ): androidx.media3.transformer.Composition.Builder {
        return compositionBuilder
    }
    
    enum class WipeType { LINEAR, RADIAL, CLOCKWISE, COUNTER_CLOCKWISE, BOX, DIAGONAL }
}

/**
 * Spin/rotate transition.
 */
@Serializable
data class SpinTransition(
    override val id: String = java.util.UUID.randomUUID().toString(),
    override val durationMs: Long = 800,
    val rotations: Float = 1.0f,
    val blurAmount: Float = 0.0f,
    val easing: EasingType = EasingType.EASE_IN_OUT,
) : TransitionEffect {
    
    override fun applyTransition(
        firstClip: EditedMediaItem.Builder,
        secondClip: EditedMediaItem.Builder,
        compositionBuilder: androidx.media3.transformer.Composition.Builder
    ): androidx.media3.transformer.Composition.Builder {
        return compositionBuilder
    }
}

/**
 * Flip transition (3D flip effect).
 */
@Serializable
data class FlipTransition(
    override val id: String = java.util.UUID.randomUUID().toString(),
    override val durationMs: Long = 1000,
    val axis: Axis = Axis.HORIZONTAL,
    val easing: EasingType = EasingType.EASE_IN_OUT,
) : TransitionEffect {
    
    override fun applyTransition(
        firstClip: EditedMediaItem.Builder,
        secondClip: EditedMediaItem.Builder,
        compositionBuilder: androidx.media3.transformer.Composition.Builder
    ): androidx.media3.transformer.Composition.Builder {
        return compositionBuilder
    }
    
    enum class Axis { HORIZONTAL, VERTICAL }
}

/**
 * Morph transition (shape morphing).
 */
@Serializable
data class MorphTransition(
    override val id: String = java.util.UUID.randomUUID().toString(),
    override val durationMs: Long = 1500,
    val morphShape: MorphShape = MorphShape.CIRCLE,
    val easing: EasingType = EasingType.EASE_IN_OUT,
) : TransitionEffect {
    
    override fun applyTransition(
        firstClip: EditedMediaItem.Builder,
        secondClip: EditedMediaItem.Builder,
        compositionBuilder: androidx.media3.transformer.Composition.Builder
    ): androidx.media3.transformer.Composition.Builder {
        return compositionBuilder
    }
    
    enum class MorphShape { CIRCLE, SQUARE, TRIANGLE, HEXAGON, HEART, STAR }
}

/**
 * Glitch transition (digital glitch effect).
 */
@Serializable
data class GlitchTransition(
    override val id: String = java.util.UUID.randomUUID().toString(),
    override val durationMs: Long = 800,
    val intensity: Float = 1.0f,
    val colorShift: Boolean = true,
    val scanlines: Boolean = true,
) : TransitionEffect {
    
    override fun applyTransition(
        firstClip: EditedMediaItem.Builder,
        secondClip: EditedMediaItem.Builder,
        compositionBuilder: androidx.media3.transformer.Composition.Builder
    ): androidx.media3.transformer.Composition.Builder {
        return compositionBuilder
    }
}

/**
 * Light leak / film burn transition.
 */
@Serializable
data class LightLeakTransition(
    override val id: String = java.util.UUID.randomUUID().toString(),
    override val durationMs: Long = 1200,
    val leakStyle: LeakStyle = LeakStyle.WARM,
    val intensity: Float = 1.0f,
) : TransitionEffect {
    
    override fun applyTransition(
        firstClip: EditedMediaItem.Builder,
        secondClip: EditedMediaItem.Builder,
        compositionBuilder: androidx.media3.transformer.Composition.Builder
    ): androidx.media3.transformer.Composition.Builder {
        return compositionBuilder
    }
    
    enum class LeakStyle { WARM, COOL, RED, BLUE, GREEN, VINTAGE, RAINBOW }
}

/**
 * Dip to color transition.
 */
@Serializable
data class DipToColorTransition(
    override val id: String = java.util.UUID.randomUUID().toString(),
    override val durationMs: Long = 800,
    val color: Int = 0xFF000000,  // ARGB
    val holdDurationMs: Long = 100,
) : TransitionEffect {
    
    override fun applyTransition(
        firstClip: EditedMediaItem.Builder,
        secondClip: EditedMediaItem.Builder,
        compositionBuilder: androidx.media3.transformer.Composition.Builder
    ): androidx.media3.transformer.Composition.Builder {
        return compositionBuilder
    }
}

/**
 * Transition factory for common presets.
 */
object TransitionFactory {
    fun crossDissolve(durationMs: Long = 1000) = CrossDissolveTransition(durationMs = durationMs)
    
    fun slideLeft(durationMs: Long = 800) = SlideTransition(durationMs = durationMs, direction = SlideTransition.Direction.RIGHT_TO_LEFT)
    fun slideRight(durationMs: Long = 800) = SlideTransition(durationMs = durationMs, direction = SlideTransition.Direction.LEFT_TO_RIGHT)
    fun slideUp(durationMs: Long = 800) = SlideTransition(durationMs = durationMs, direction = SlideTransition.Direction.BOTTOM_TO_TOP)
    fun slideDown(durationMs: Long = 800) = SlideTransition(durationMs = durationMs, direction = SlideTransition.Direction.TOP_TO_BOTTOM)
    
    fun zoomIn(durationMs: Long = 1000, zoom: Float = 2.0f) = ZoomTransition(durationMs = durationMs, zoomFactor = zoom)
    fun zoomOut(durationMs: Long = 1000, zoom: Float = 2.0f) = ZoomTransition(durationMs = durationMs, zoomFactor = zoom)
    
    fun wipeLinear(durationMs: Long = 1000) = WipeTransition(durationMs = durationMs, wipeType = WipeTransition.WipeType.LINEAR)
    fun wipeRadial(durationMs: Long = 1000) = WipeTransition(durationMs = durationMs, wipeType = WipeTransition.WipeType.RADIAL)
    fun wipeClockwise(durationMs: Long = 1000) = WipeTransition(durationMs = durationMs, wipeType = WipeTransition.WipeType.CLOCKWISE)
    
    fun spin(durationMs: Long = 800, rotations: Float = 1.0f) = SpinTransition(durationMs = durationMs, rotations = rotations)
    
    fun flipHorizontal(durationMs: Long = 1000) = FlipTransition(durationMs = durationMs, axis = FlipTransition.Axis.HORIZONTAL)
    fun flipVertical(durationMs: Long = 1000) = FlipTransition(durationMs = durationMs, axis = FlipTransition.Axis.VERTICAL)
    
    fun morphCircle(durationMs: Long = 1500) = MorphTransition(durationMs = durationMs, morphShape = MorphTransition.MorphShape.CIRCLE)
    fun morphHeart(durationMs: Long = 1500) = MorphTransition(durationMs = durationMs, morphShape = MorphTransition.MorphShape.HEART)
    
    fun glitch(durationMs: Long = 800, intensity: Float = 1.0f) = GlitchTransition(durationMs = durationMs, intensity = intensity)
    
    fun lightLeak(durationMs: Long = 1200, style: LightLeakTransition.LeakStyle = LightLeakTransition.LeakStyle.WARM) =
        LightLeakTransition(durationMs = durationMs, leakStyle = style)
    
    fun dipToBlack(durationMs: Long = 800) = DipToColorTransition(durationMs = durationMs, color = 0xFF000000)
    fun dipToWhite(durationMs: Long = 800) = DipToColorTransition(durationMs = durationMs, color = 0xFFFFFFFF)
    
    // Cinematic presets
    fun cinematicCut() = CrossDissolveTransition(durationMs = 500)
    fun fastCut() = CrossDissolveTransition(durationMs = 150)
    fun slowFade() = CrossDissolveTransition(durationMs = 2000)
    fun dramaticZoom() = ZoomTransition(durationMs = 1500, zoomFactor = 3.0f)
    fun whipPan() = SlideTransition(durationMs = 300, direction = SlideTransition.Direction.LEFT_TO_RIGHT, easing = EasingType.EASE_OUT)
}

/**
 * Easing functions (re-exported for convenience).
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
