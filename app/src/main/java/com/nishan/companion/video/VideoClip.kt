package com.nishan.companion.video

import android.net.Uri
import androidx.media3.common.MediaItem
import androidx.media3.transformer.EditedMediaItem
import kotlinx.serialization.Serializable

/**
 * Represents a single video clip in the timeline.
 * Contains source URI, trim points, and applied effects.
 */
@Serializable
data class VideoClip(
    val id: String = java.util.UUID.randomUUID().toString(),
    val sourceUri: String,
    val startTrimMs: Long = 0,
    val endTrimMs: Long = -1, // -1 means no end trim (use full duration)
    val volume: Float = 1.0f,
    val speed: Float = 1.0f,
    val effects: List<VideoEffect> = emptyList(),
    val overlayElements: List<OverlayElement> = emptyList(),
) {
    fun toMediaItem(): MediaItem {
        return MediaItem.fromUri(sourceUri)
    }

    fun toEditedMediaItem(): EditedMediaItem.Builder {
        val builder = EditedMediaItem.Builder(toMediaItem())
        
        if (startTrimMs > 0 || endTrimMs >= 0) {
            builder.setClippingConfiguration(
                androidx.media3.transformer.ClippingConfiguration.Builder()
                    .setStartPositionMs(startTrimMs)
                    .setEndPositionMs(if (endTrimMs >= 0) endTrimMs else Long.MAX_VALUE)
                    .build()
            )
        }
        
        if (speed != 1.0f) {
            builder.setSpeed(speed)
        }
        
        if (volume != 1.0f) {
            builder.setVolume(volume)
        }
        
        return builder
    }
    
    companion object {
        fun fromUri(uri: Uri): VideoClip = VideoClip(sourceUri = uri.toString())
        fun fromPath(path: String): VideoClip = VideoClip(sourceUri = "file://$path")
    }
}
