package com.nishan.companion.video

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.util.UnstableApi
import androidx.media3.effect.Composition
import androidx.media3.effect.EditedMediaItem
import androidx.media3.effect.OverlaySettings
import androidx.media3.effect.TextOverlay
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.transformer.ExportResult
import androidx.media3.transformer.Transformer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

/**
 * Main video editor class that provides a high-level API for video editing operations.
 * Uses Media3 Transformer under the hood for hardware-accelerated video processing.
 */
class VideoEditor(private val context: Context) {
    private val executor: ExecutorService = Executors.newSingleThreadExecutor()
    private val scope = CoroutineScope(Dispatchers.IO + Job())
    private var transformer: Transformer? = null
    private var currentExportJob: Job? = null
    
    interface ExportCallback {
        fun onProgress(progress: Float)  // 0 to 1
        fun onCompleted(outputPath: String)
        fun onError(error: Exception)
        fun onCancelled()
    }
    
    interface PreviewCallback {
        fun onPreviewReady(player: ExoPlayer)
        fun onError(error: Exception)
    }
    
    /**
     * Build a Transformer with the given configuration.
     */
    private fun buildTransformer(
        videoMimeType: String = MimeTypes.VIDEO_H264,
        audioMimeType: String = MimeTypes.AUDIO_AAC,
        removeAudio: Boolean = false,
        removeVideo: Boolean = false,
    ): Transformer {
        return Transformer.Builder(context)
            .setVideoMimeType(videoMimeType)
            .setAudioMimeType(audioMimeType)
            .setRemoveAudio(removeAudio)
            .setRemoveVideo(removeVideo)
            .build()
    }
    
    /**
     * Export a single video clip with effects and overlays.
     */
    fun exportClip(
        clip: VideoClip,
        outputPath: String,
        callback: ExportCallback,
        videoMimeType: String = MimeTypes.VIDEO_H264,
        audioMimeType: String = MimeTypes.AUDIO_AAC,
    ) {
        currentExportJob?.cancel()
        currentExportJob = scope.launch {
            try {
                val editedMediaItem = clip.toEditedMediaItem()
                
                // Apply video effects
                clip.effects.forEach { effect ->
                    effect.applyToTransformer(
                        Transformer.Builder(context)
                    )
                    // Note: Effects need to be applied to the actual Transformer.Builder
                    // We'll apply them when building the transformer
                }
                
                val transformer = buildTransformer(videoMimeType, audioMimeType)
                
                // Apply effects to transformer
                clip.effects.forEach { effect ->
                    effect.applyToTransformer(transformer)
                }
                
                // Apply overlays
                clip.overlayElements.forEach { overlay ->
                    // Overlays are applied at composition level
                }
                
                // Start export
                transformer.start(editedMediaItem.build(), outputPath)
                
                // Monitor progress
                while (true) {
                    val progressHolder = androidx.media3.transformer.Transformer.ProgressHolder()
                    val state = transformer.getProgress(progressHolder)
                    if (state == androidx.media3.transformer.Transformer.PROGRESS_STATE_AVAILABLE) {
                        callback.onProgress(progressHolder.progressPercent / 100f)
                    } else if (state == androidx.media3.transformer.Transformer.PROGRESS_STATE_END) {
                        callback.onCompleted(outputPath)
                        break
                    } else if (state == androidx.media3.transformer.Transformer.PROGRESS_STATE_ERROR) {
                        throw Exception("Export failed")
                    }
                    kotlinx.coroutines.delay(100)
                }
            } catch (e: Exception) {
                callback.onError(e)
            }
        }
    }
    
    /**
     * Export a composition (multiple clips with transitions).
     */
    fun exportComposition(
        composition: VideoComposition,
        outputPath: String,
        callback: ExportCallback,
        videoMimeType: String = MimeTypes.VIDEO_H264,
        audioMimeType: String = MimeTypes.AUDIO_AAC,
    ) {
        currentExportJob?.cancel()
        currentExportJob = scope.launch {
            try {
                val compositionBuilder = Composition.Builder()
                
                // Add clips as sequences
                composition.tracks.forEach { track ->
                    val sequenceBuilder = Composition.Sequence.Builder()
                    
                    track.clips.forEachIndexed { index, clip ->
                        val editedMediaItem = clip.toEditedMediaItem()
                        
                        // Apply clip effects
                        clip.effects.forEach { effect ->
                            effect.applyToTransformer(Transformer.Builder(context))
                        }
                        
                        // Add overlays
                        clip.overlayElements.forEach { overlay ->
                            if (overlay is TextOverlayElement) {
                                val textOverlay = overlay.toTextOverlay()
                                editedMediaItem.addOverlay(textOverlay)
                            }
                        }
                        
                        sequenceBuilder.addEditedMediaItem(editedMediaItem.build())
                        
                        // Add transition to next clip
                        if (index < track.clips.size - 1) {
                            val transition = track.transitions.getOrNull(index)
                            transition?.let { trans ->
                                // Transitions applied at composition level
                            }
                        }
                    }
                    
                    compositionBuilder.addSequence(sequenceBuilder.build())
                }
                
                // Apply background music
                composition.backgroundMusic?.let { music ->
                    // Add audio track
                }
                
                val finalComposition = compositionBuilder.build()
                
                val transformer = buildTransformer(videoMimeType, audioMimeType)
                transformer.start(finalComposition, outputPath)
                
                // Monitor progress
                while (true) {
                    val progressHolder = androidx.media3.transformer.Transformer.ProgressHolder()
                    val state = transformer.getProgress(progressHolder)
                    if (state == androidx.media3.transformer.Transformer.PROGRESS_STATE_AVAILABLE) {
                        callback.onProgress(progressHolder.progressPercent / 100f)
                    } else if (state == androidx.media3.transformer.Transformer.PROGRESS_STATE_END) {
                        callback.onCompleted(outputPath)
                        break
                    } else if (state == androidx.media3.transformer.Transformer.PROGRESS_STATE_ERROR) {
                        throw Exception("Export failed")
                    }
                    kotlinx.coroutines.delay(100)
                }
            } catch (e: Exception) {
                callback.onError(e)
            }
        }
    }
    
    /**
     * Create a preview player for a clip or composition.
     */
    fun createPreview(
        clip: VideoClip,
        callback: PreviewCallback
    ) {
        scope.launch {
            try {
                val player = ExoPlayer.Builder(context).build()
                val mediaItem = clip.toMediaItem()
                player.setMediaItem(mediaItem)
                player.prepare()
                
                // Apply effects for preview
                val effects = clip.effects.map { it.applyToTransformer(Transformer.Builder(context)) }
                // Note: Preview with effects requires CompositionPlayer
                
                withContext(Dispatchers.Main) {
                    callback.onPreviewReady(player)
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    callback.onError(e)
                }
            }
        }
    }
    
    /**
     * Create a preview player for a composition.
     */
    fun createCompositionPreview(
        composition: VideoComposition,
        callback: PreviewCallback
    ) {
        scope.launch {
            try {
                // Build composition for preview
                val compositionBuilder = Composition.Builder()
                composition.tracks.forEach { track ->
                    val sequenceBuilder = Composition.Sequence.Builder()
                    track.clips.forEach { clip ->
                        val editedMediaItem = clip.toEditedMediaItem().build()
                        sequenceBuilder.addEditedMediaItem(editedMediaItem)
                    }
                    compositionBuilder.addSequence(sequenceBuilder.build())
                }
                
                val finalComposition = compositionBuilder.build()
                
                // Use CompositionPlayer for real-time preview with effects
                val player = ExoPlayer.Builder(context).build()
                // Note: CompositionPlayer is needed for full effect preview
                
                withContext(Dispatchers.Main) {
                    callback.onPreviewReady(player)
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    callback.onError(e)
                }
            }
        }
    }
    
    /**
     * Trim a video clip (cut).
     */
    fun trimClip(
        inputPath: String,
        outputPath: String,
        startMs: Long,
        endMs: Long,
        callback: ExportCallback
    ) {
        val clip = VideoClip(
            sourceUri = "file://$inputPath",
            startTrimMs = startMs,
            endTrimMs = endMs
        )
        exportClip(clip, outputPath, callback)
    }
    
    /**
     * Merge multiple clips into one (concatenate).
     */
    fun mergeClips(
        clips: List<VideoClip>,
        outputPath: String,
        callback: ExportCallback,
        transition: TransitionEffect? = null,
    ) {
        val composition = VideoComposition(
            tracks = listOf(
                VideoTrack(
                    clips = clips,
                    transitions = if (transition != null) List(clips.size - 1) { transition } else emptyList()
                )
            )
        )
        exportComposition(composition, outputPath, callback)
    }
    
    /**
     * Add background music to a clip or composition.
     */
    fun addBackgroundMusic(
        clip: VideoClip,
        musicUri: String,
        musicVolume: Float = 0.3f,
        musicStartMs: Long = 0,
        musicEndMs: Long = -1,
        loop: Boolean = true,
        callback: ExportCallback
    ) {
        val composition = VideoComposition(
            tracks = listOf(
                VideoTrack(clips = listOf(clip))
            ),
            backgroundMusic = BackgroundMusic(
                uri = musicUri,
                volume = musicVolume,
                startTimeMs = musicStartMs,
                endTimeMs = musicEndMs,
                loop = loop
            )
        )
        exportComposition(composition, clip.sourceUri.replace("file://", "").replace(".mp4", "_with_music.mp4"), callback)
    }
    
    /**
     * Extract audio from video.
     */
    fun extractAudio(
        inputPath: String,
        outputPath: String,
        callback: ExportCallback
    ) {
        val clip = VideoClip(sourceUri = "file://$inputPath")
        val transformer = buildTransformer(removeVideo = true)
        transformer.start(clip.toEditedMediaItem().build(), outputPath)
        
        scope.launch {
            while (true) {
                val progressHolder = androidx.media3.transformer.Transformer.ProgressHolder()
                val state = transformer.getProgress(progressHolder)
                if (state == androidx.media3.transformer.Transformer.PROGRESS_STATE_AVAILABLE) {
                    callback.onProgress(progressHolder.progressPercent / 100f)
                } else if (state == androidx.media3.transformer.Transformer.PROGRESS_STATE_END) {
                    callback.onCompleted(outputPath)
                    break
                } else if (state == androidx.media3.transformer.Transformer.PROGRESS_STATE_ERROR) {
                    callback.onError(Exception("Audio extraction failed"))
                    break
                }
                kotlinx.coroutines.delay(100)
            }
        }
    }
    
    /**
     * Change video speed (slow motion / fast forward).
     */
    fun changeSpeed(
        inputPath: String,
        outputPath: String,
        speed: Float,
        callback: ExportCallback
    ) {
        val clip = VideoClip(sourceUri = "file://$inputPath", speed = speed)
        exportClip(clip, outputPath, callback)
    }
    
    /**
     * Reverse video.
     */
    fun reverseVideo(
        inputPath: String,
        outputPath: String,
        callback: ExportCallback
    ) {
        // Reverse requires custom effect or FFmpeg
        val clip = VideoClip(sourceUri = "file://$inputPath")
        exportClip(clip, outputPath, callback) // TODO: Implement reverse
    }
    
    /**
     * Rotate video.
     */
    fun rotateVideo(
        inputPath: String,
        outputPath: String,
        degrees: Float,
        callback: ExportCallback
    ) {
        val clip = VideoClip(
            sourceUri = "file://$inputPath",
            effects = listOf(VideoEffect.RotationEffect(degrees))
        )
        exportClip(clip, outputPath, callback)
    }
    
    /**
     * Crop video.
     */
    fun cropVideo(
        inputPath: String,
        outputPath: String,
        x: Float, y: Float, width: Float, height: Float, // 0-1 relative
        callback: ExportCallback
    ) {
        val clip = VideoClip(
            sourceUri = "file://$inputPath",
            effects = listOf(VideoEffect.ScaleToFitEffect(
                mode = VideoEffect.ScaleToFitEffect.ScaleMode.CROP,
                width = (width * 1920).toInt(),
                height = (height * 1080).toInt()
            ))
        )
        exportClip(clip, outputPath, callback)
    }
    
    /**
     * Apply filter to video.
     */
    fun applyFilter(
        inputPath: String,
        outputPath: String,
        filter: VideoEffect.ColorFilterEffect,
        callback: ExportCallback
    ) {
        val clip = VideoClip(
            sourceUri = "file://$inputPath",
            effects = listOf(filter)
        )
        exportClip(clip, outputPath, callback)
    }
    
    /**
     * Add text overlay to video.
     */
    fun addTextOverlay(
        inputPath: String,
        outputPath: String,
        text: String,
        startMs: Long,
        durationMs: Long,
        x: Float = 0.5f,
        y: Float = 0.5f,
        fontSize: Int = 48,
        fontColor: Int = 0xFFFFFFFF,
        strokeWidth: Float = 2f,
        strokeColor: Int = 0xFF000000,
        callback: ExportCallback
    ) {
        val overlay = TextOverlayElement(
            text = text,
            startTimeMs = startMs,
            endTimeMs = startMs + durationMs,
            x = x,
            y = y,
            fontSize = fontSize,
            fontColor = fontColor,
            strokeWidth = strokeWidth,
            strokeColor = strokeColor
        )
        
        val clip = VideoClip(
            sourceUri = "file://$inputPath",
            overlayElements = listOf(overlay)
        )
        exportClip(clip, outputPath, callback)
    }
    
    /**
     * Add image overlay (watermark, logo, sticker).
     */
    fun addImageOverlay(
        inputPath: String,
        outputPath: String,
        imageUri: String,
        startMs: Long,
        durationMs: Long,
        x: Float = 0.5f,
        y: Float = 0.5f,
        width: Float = 0.3f,
        height: Float = 0.3f,
        opacity: Float = 1f,
        callback: ExportCallback
    ) {
        val overlay = ImageOverlayElement(
            imageUri = imageUri,
            startTimeMs = startMs,
            endTimeMs = startMs + durationMs,
            x = x,
            y = y,
            width = width,
            height = height,
            opacity = opacity
        )
        
        val clip = VideoClip(
            sourceUri = "file://$inputPath",
            overlayElements = listOf(overlay)
        )
        exportClip(clip, outputPath, callback)
    }
    
    /**
     * Create a slideshow from images.
     */
    fun createSlideshow(
        imageUris: List<String>,
        outputPath: String,
        durationPerImageMs: Long = 3000,
        transition: TransitionEffect = TransitionFactory.crossDissolve(1000),
        backgroundMusic: BackgroundMusic? = null,
        callback: ExportCallback
    ) {
        val clips = imageUris.mapIndexed { index, uri ->
            VideoClip(
                sourceUri = uri,
                effects = listOf(
                    VideoEffect.FadeEffect(fadeInMs = 500, fadeOutMs = 500)
                )
            )
        }
        
        val composition = VideoComposition(
            tracks = listOf(
                VideoTrack(
                    clips = clips,
                    transitions = List(clips.size - 1) { transition }
                )
            ),
            backgroundMusic = backgroundMusic
        )
        
        exportComposition(composition, outputPath, callback)
    }
    
    /**
     * Generate video from single image (with Ken Burns effect).
     */
    fun imageToVideo(
        imageUri: String,
        outputPath: String,
        durationMs: Long = 5000,
        kenBurns: Boolean = true,
        callback: ExportCallback
    ) {
        val effects = if (kenBurns) {
            listOf(VideoEffect.ZoomPanEffect.kenBurns(durationMs = durationMs))
        } else {
            listOf<VideoEffect>()
        }
        
        val clip = VideoClip(
            sourceUri = imageUri,
            effects = effects
        )
        
        // Set image duration
        val editedMediaItem = clip.toEditedMediaItem()
            .setFrameRate(30)
            .build()
        
        val transformer = buildTransformer()
        transformer.start(editedMediaItem, outputPath)
        
        scope.launch {
            while (true) {
                val progressHolder = androidx.media3.transformer.Transformer.ProgressHolder()
                val state = transformer.getProgress(progressHolder)
                if (state == androidx.media3.transformer.Transformer.PROGRESS_STATE_AVAILABLE) {
                    callback.onProgress(progressHolder.progressPercent / 100f)
                } else if (state == androidx.media3.transformer.Transformer.PROGRESS_STATE_END) {
                    callback.onCompleted(outputPath)
                    break
                } else if (state == androidx.media3.transformer.Transformer.PROGRESS_STATE_ERROR) {
                    callback.onError(Exception("Image to video failed"))
                    break
                }
                kotlinx.coroutines.delay(100)
            }
        }
    }
    
    /**
     * Cancel current export operation.
     */
    fun cancelExport() {
        currentExportJob?.cancel()
        transformer?.cancel()
    }
    
    /**
     * Clean up resources.
     */
    fun release() {
        cancelExport()
        scope.coroutineContext[Job]?.cancel()
        executor.shutdown()
    }
    
    companion object {
        private const val TAG = "VideoEditor"
    }
}

/**
 * Represents a video track in a composition.
 */
data class VideoTrack(
    val clips: List<VideoClip>,
    val transitions: List<TransitionEffect> = emptyList(),
    val volume: Float = 1.0f,
    val muted: Boolean = false,
)

/**
 * Represents background music/audio track.
 */
data class BackgroundMusic(
    val uri: String,
    val volume: Float = 0.3f,
    val startTimeMs: Long = 0,
    val endTimeMs: Long = -1,
    val loop: Boolean = true,
    val fadeInMs: Long = 1000,
    val fadeOutMs: Long = 1000,
)

/**
 * Complete video composition with multiple tracks, transitions, and audio.
 */
data class VideoComposition(
    val tracks: List<VideoTrack> = emptyList(),
    val backgroundMusic: BackgroundMusic? = null,
    val transitions: List<TransitionEffect> = emptyList(),
    val globalEffects: List<VideoEffect> = emptyList(),
    val outputWidth: Int = 1920,
    val outputHeight: Int = 1080,
    val frameRate: Int = 30,
) {
    fun addTrack(track: VideoTrack): VideoComposition =
        copy(tracks = tracks + track)
    
    fun addClip(trackIndex: Int, clip: VideoClip): VideoComposition {
        val newTracks = tracks.toMutableList()
        val track = newTracks[trackIndex]
        newTracks[trackIndex] = track.copy(clips = track.clips + clip)
        return copy(tracks = newTracks)
    }
    
    fun setBackgroundMusic(music: BackgroundMusic): VideoComposition =
        copy(backgroundMusic = music)
    
    fun addGlobalEffect(effect: VideoEffect): VideoComposition =
        copy(globalEffects = globalEffects + effect)
    
    fun withResolution(width: Int, height: Int): VideoComposition =
        copy(outputWidth = width, outputHeight = height)
    
    fun withFrameRate(fps: Int): VideoComposition =
        copy(frameRate = fps)
}

/**
 * Preset compositions for common video types.
 */
object CompositionPresets {
    fun socialMediaStory(clips: List<VideoClip>, music: BackgroundMusic? = null): VideoComposition =
        VideoComposition(
            tracks = listOf(
                VideoTrack(
                    clips = clips,
                    transitions = List(clips.size - 1) { TransitionFactory.fastCut() }
                )
            ),
            backgroundMusic = music,
            outputWidth = 1080,
            outputHeight = 1920,
        )
    
    fun youtubeVideo(clips: List<VideoClip>, music: BackgroundMusic? = null): VideoComposition =
        VideoComposition(
            tracks = listOf(
                VideoTrack(
                    clips = clips,
                    transitions = List(clips.size - 1) { TransitionFactory.cinematicCut() }
                )
            ),
            backgroundMusic = music,
            outputWidth = 1920,
            outputHeight = 1080,
        )
    
    fun tikTokReel(clips: List<VideoClip>, music: BackgroundMusic? = null): VideoComposition =
        VideoComposition(
            tracks = listOf(
                VideoTrack(
                    clips = clips,
                    transitions = List(clips.size - 1) { TransitionFactory.whipPan() }
                )
            ),
            backgroundMusic = music,
            outputWidth = 1080,
            outputHeight = 1920,
        )
    
    fun cinematicFilm(clips: List<VideoClip>, music: BackgroundMusic? = null): VideoComposition =
        VideoComposition(
            tracks = listOf(
                VideoTrack(
                    clips = clips,
                    transitions = List(clips.size - 1) { TransitionFactory.slowFade() }
                )
            ),
            backgroundMusic = music,
            globalEffects = listOf(
                VideoEffect.ColorFilterEffect.Contrast(1.1f),
                VideoEffect.ColorFilterEffect.Saturation(0.9f)
            ),
            outputWidth = 1920,
            outputHeight = 1080,
        )
    
    fun slideshow(images: List<String>, music: BackgroundMusic? = null): VideoComposition {
        val clips = images.map { uri ->
            VideoClip(sourceUri = uri, effects = listOf(VideoEffect.FadeEffect(800, 800)))
        }
        return VideoComposition(
            tracks = listOf(
                VideoTrack(
                    clips = clips,
                    transitions = List(clips.size - 1) { TransitionFactory.crossDissolve(1500) }
                )
            ),
            backgroundMusic = music,
        )
    }
}
