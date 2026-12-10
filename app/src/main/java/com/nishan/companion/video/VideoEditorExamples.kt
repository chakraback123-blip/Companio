package com.nishan.companion.video

import android.content.Context
import android.graphics.Color
import androidx.media3.common.MimeTypes

/**
 * Example usage patterns for the VideoEditor.
 * Copy and adapt these patterns for your own video editing needs.
 */
class VideoEditorExamples(private val context: Context) {
    private val editor = VideoEditor(context)
    
    // ==========================================
    // BASIC OPERATIONS
    // ==========================================
    
    fun exampleTrimVideo(inputPath: String, outputPath: String) {
        editor.trimClip(
            inputPath = inputPath,
            outputPath = outputPath,
            startMs = 5000,  // Start at 5 seconds
            endMs = 15000,   // End at 15 seconds
            callback = object : VideoEditor.ExportCallback {
                override fun onProgress(progress: Float) {
                    println("Trim progress: ${(progress * 100).toInt()}%")
                }
                override fun onCompleted(outputPath: String) {
                    println("Trimmed video saved to: $outputPath")
                }
                override fun onError(error: Exception) {
                    println("Trim failed: ${error.message}")
                }
                override fun onCancelled() {
                    println("Trim cancelled")
                }
            }
        )
    }
    
    fun exampleMergeVideos(inputPaths: List<String>, outputPath: String) {
        val clips = inputPaths.map { path ->
            VideoClip(sourceUri = "file://$path")
        }
        
        editor.mergeClips(
            clips = clips,
            outputPath = outputPath,
            callback = object : VideoEditor.ExportCallback {
                override fun onProgress(progress: Float) {}
                override fun onCompleted(outputPath: String) {
                    println("Merged video: $outputPath")
                }
                override fun onError(error: Exception) {}
                override fun onCancelled() {}
            },
            transition = TransitionFactory.crossDissolve(1000)
        )
    }
    
    fun exampleChangeSpeed(inputPath: String, outputPath: String, speed: Float) {
        editor.changeSpeed(inputPath, outputPath, speed, object : VideoEditor.ExportCallback {
            override fun onProgress(progress: Float) {}
            override fun onCompleted(outputPath: String) {
                println("Speed changed (${speed}x): $outputPath")
            }
            override fun onError(error: Exception) {}
            override fun onCancelled() {}
        })
    }
    
    fun exampleRotateVideo(inputPath: String, outputPath: String, degrees: Float) {
        editor.rotateVideo(inputPath, outputPath, degrees, object : VideoEditor.ExportCallback {
            override fun onProgress(progress: Float) {}
            override fun onCompleted(outputPath: String) {
                println("Rotated ${degrees}°: $outputPath")
            }
            override fun onError(error: Exception) {}
            override fun onCancelled() {}
        })
    }
    
    // ==========================================
    // EFFECTS & FILTERS
    // ==========================================
    
    fun exampleApplyFilters(inputPath: String, outputPath: String) {
        val clip = VideoClip(
            sourceUri = "file://$inputPath",
            effects = listOf(
                // Color grading
                VideoEffect.ColorFilterEffect.Contrast(1.15f),
                VideoEffect.ColorFilterEffect.Saturation(0.85f),
                VideoEffect.ColorFilterEffect.Brightness(0.05f),
                
                // Vignette-like effect via custom shader
                VideoEffect.CustomShaderEffect(
                    vertexShader = """
                        attribute vec4 position;
                        attribute vec2 texCoord;
                        varying vec2 vTexCoord;
                        uniform mat4 transform;
                        void main() {
                            vTexCoord = texCoord;
                            gl_Position = transform * position;
                        }
                    """,
                    fragmentShader = """
                        varying vec2 vTexCoord;
                        uniform sampler2D tex;
                        void main() {
                            vec4 color = texture2D(tex, vTexCoord);
                            float dist = distance(vTexCoord, vec2(0.5));
                            float vignette = smoothstep(0.5, 0.8, dist);
                            gl_FragColor = vec4(color.rgb * (1.0 - vignette * 0.4), color.a);
                        }
                    """
                )
            )
        )
        
        editor.exportClip(clip, outputPath, object : VideoEditor.ExportCallback {
            override fun onProgress(progress: Float) {}
            override fun onCompleted(outputPath: String) {
                println("Filters applied: $outputPath")
            }
            override fun onError(error: Exception) {}
            override fun onCancelled() {}
        })
    }
    
    fun exampleKenBurnsEffect(imagePath: String, outputPath: String) {
        editor.imageToVideo(
            imageUri = "file://$imagePath",
            outputPath = outputPath,
            durationMs = 8000,
            kenBurns = true,
            callback = object : VideoEditor.ExportCallback {
                override fun onProgress(progress: Float) {}
                override fun onCompleted(outputPath: String) {
                    println("Ken Burns video: $outputPath")
                }
                override fun onError(error: Exception) {}
                override fun onCancelled() {}
            }
        )
    }
    
    fun exampleCustomZoomPan(inputPath: String, outputPath: String) {
        val clip = VideoClip(
            sourceUri = "file://$inputPath",
            effects = listOf(
                // Zoom from 1x to 2x while panning from top-left to bottom-right
                VideoEffect.ZoomPanEffect(
                    startScale = 1.0f,
                    endScale = 2.0f,
                    startX = -0.3f,
                    endX = 0.3f,
                    startY = -0.2f,
                    endY = 0.2f,
                    durationMs = 5000,
                    easing = VideoEffect.EasingType.EASE_IN_OUT
                )
            )
        )
        
        editor.exportClip(clip, outputPath, object : VideoEditor.ExportCallback {
            override fun onProgress(progress: Float) {}
            override fun onCompleted(outputPath: String) {
                println("Custom zoom/pan: $outputPath")
            }
            override fun onError(error: Exception) {}
            override fun onCancelled() {}
        })
    }
    
    // ==========================================
    // OVERLAYS
    // ==========================================
    
    fun exampleAddTextOverlay(inputPath: String, outputPath: String) {
        val overlay = TextOverlayElement(
            text = "Follow @MyChannel",
            startTimeMs = 1000,
            endTimeMs = 6000,
            x = 0.5f,
            y = 0.9f,
            fontSize = 48,
            fontColor = Color.WHITE,
            backgroundColor = Color.parseColor("#80000000"),
            strokeWidth = 2f,
            strokeColor = Color.BLACK,
            alignment = TextOverlayElement.Alignment.CENTER,
            animation = TextOverlayElement.TextAnimation.FadeIn(500)
        )
        
        val clip = VideoClip(
            sourceUri = "file://$inputPath",
            overlayElements = listOf(overlay)
        )
        
        editor.exportClip(clip, outputPath, object : VideoEditor.ExportCallback {
            override fun onProgress(progress: Float) {}
            override fun onCompleted(outputPath: String) {
                println("Text overlay added: $outputPath")
            }
            override fun onError(error: Exception) {}
            override fun onCancelled() {}
        })
    }
    
    fun exampleAddWatermark(inputPath: String, outputPath: String, logoPath: String) {
        val watermark = OverlayFactory.watermark("file://$logoPath", 0.4f)
        
        val clip = VideoClip(
            sourceUri = "file://$inputPath",
            overlayElements = listOf(watermark)
        )
        
        editor.exportClip(clip, outputPath, object : VideoEditor.ExportCallback {
            override fun onProgress(progress: Float) {}
            override fun onCompleted(outputPath: String) {
                println("Watermark added: $outputPath")
            }
            override fun onError(error: Exception) {}
            override fun onCancelled() {}
        })
    }
    
    fun exampleAddLowerThird(inputPath: String, outputPath: String) {
        val lowerThird = OverlayFactory.lowerThird(
            name = "Jane Smith",
            title = "Senior Developer",
            startMs = 2000,
            durationMs = 5000
        )
        
        val clip = VideoClip(
            sourceUri = "file://$inputPath",
            overlayElements = lowerThird
        )
        
        editor.exportClip(clip, outputPath, object : VideoEditor.ExportCallback {
            override fun onProgress(progress: Float) {}
            override fun onCompleted(outputPath: String) {
                println("Lower third added: $outputPath")
            }
            override fun onError(error: Exception) {}
            override fun onCancelled() {}
        })
    }
    
    fun exampleAddAnimatedSticker(inputPath: String, outputPath: String, stickerPath: String) {
        val sticker = ImageOverlayElement(
            imageUri = "file://$stickerPath",
            startTimeMs = 0,
            endTimeMs = 4000,
            x = 0.8f,
            y = 0.2f,
            width = 0.25f,
            height = 0.25f,
            opacity = 1f,
            animation = ImageOverlayElement.ImageAnimation.Bounce(800)
        )
        
        val clip = VideoClip(
            sourceUri = "file://$inputPath",
            overlayElements = listOf(sticker)
        )
        
        editor.exportClip(clip, outputPath, object : VideoEditor.ExportCallback {
            override fun onProgress(progress: Float) {}
            override fun onCompleted(outputPath: String) {
                println("Animated sticker added: $outputPath")
            }
            override fun onError(error: Exception) {}
            override fun onCancelled() {}
        })
    }
    
    // ==========================================
    // AUDIO & MUSIC
    // ==========================================
    
    fun exampleAddBackgroundMusic(inputPath: String, outputPath: String, musicPath: String) {
        editor.addBackgroundMusic(
            clip = VideoClip(sourceUri = "file://$inputPath"),
            musicUri = "file://$musicPath",
            musicVolume = 0.25f,
            musicStartMs = 0,
            musicEndMs = -1, // Full duration
            loop = true,
            callback = object : VideoEditor.ExportCallback {
                override fun onProgress(progress: Float) {}
                override fun onCompleted(outputPath: String) {
                    println("Music added: $outputPath")
                }
                override fun onError(error: Exception) {}
                override fun onCancelled() {}
            }
        )
    }
    
    fun exampleExtractAudio(inputPath: String, outputPath: String) {
        editor.extractAudio(inputPath, outputPath, object : VideoEditor.ExportCallback {
            override fun onProgress(progress: Float) {}
            override fun onCompleted(outputPath: String) {
                println("Audio extracted: $outputPath")
            }
            override fun onError(error: Exception) {}
            override fun onCancelled() {}
        })
    }
    
    // ==========================================
    // COMPOSITIONS & PRESETS
    // ==========================================
    
    fun exampleSocialMediaStory(videoPaths: List<String>, musicPath: String?, outputPath: String) {
        val clips = videoPaths.map { path ->
            VideoClip(
                sourceUri = "file://$path",
                effects = listOf(VideoEffect.FadeEffect(300, 300))
            )
        }
        
        val composition = CompositionPresets.socialMediaStory(
            clips = clips,
            music = musicPath?.let { BackgroundMusic(uri = "file://$it", volume = 0.3f) }
        )
        
        editor.exportComposition(composition, outputPath, object : VideoEditor.ExportCallback {
            override fun onProgress(progress: Float) {}
            override fun onCompleted(outputPath: String) {
                println("Story video: $outputPath")
            }
            override fun onError(error: Exception) {}
            override fun onCancelled() {}
        })
    }
    
    fun exampleTikTokReel(videoPaths: List<String>, musicPath: String?, outputPath: String) {
        val clips = videoPaths.map { path ->
            VideoClip(
                sourceUri = "file://$path",
                effects = listOf(
                    VideoEffect.ColorFilterEffect.Contrast(1.1f),
                    VideoEffect.ColorFilterEffect.Saturation(1.2f)
                )
            )
        }
        
        val composition = CompositionPresets.tikTokReel(
            clips = clips,
            music = musicPath?.let { BackgroundMusic(uri = "file://$it", volume = 0.4f) }
        )
        
        editor.exportComposition(composition, outputPath, object : VideoEditor.ExportCallback {
            override fun onProgress(progress: Float) {}
            override fun onCompleted(outputPath: String) {
                println("TikTok/Reel: $outputPath")
            }
            override fun onError(error: Exception) {}
            override fun onCancelled() {}
        })
    }
    
    fun exampleCinematicFilm(videoPaths: List<String>, musicPath: String?, outputPath: String) {
        val clips = videoPaths.mapIndexed { index, path ->
            VideoClip(
                sourceUri = "file://$path",
                effects = if (index == 0) {
                    listOf(VideoEffect.ZoomPanEffect.kenBurns(4000))
                } else if (index == videoPaths.size - 1) {
                    listOf(VideoEffect.FadeEffect(500, 2000))
                } else {
                    listOf(VideoEffect.ColorFilterEffect.Contrast(1.05f))
                }
            )
        }
        
        val composition = CompositionPresets.cinematicFilm(
            clips = clips,
            music = musicPath?.let { BackgroundMusic(uri = "file://$it", volume = 0.2f) }
        )
        
        editor.exportComposition(composition, outputPath, object : VideoEditor.ExportCallback {
            override fun onProgress(progress: Float) {}
            override fun onCompleted(outputPath: String) {
                println("Cinematic film: $outputPath")
            }
            override fun onError(error: Exception) {}
            override fun onCancelled() {}
        })
    }
    
    fun exampleSlideshow(imagePaths: List<String>, musicPath: String?, outputPath: String) {
        val composition = CompositionPresets.slideshow(
            images = imagePaths.map { "file://$it" },
            music = musicPath?.let { BackgroundMusic(uri = "file://$it", volume = 0.3f, fadeInMs = 2000, fadeOutMs = 2000) }
        )
        
        editor.exportComposition(composition, outputPath, object : VideoEditor.ExportCallback {
            override fun onProgress(progress: Float) {}
            override fun onCompleted(outputPath: String) {
                println("Slideshow: $outputPath")
            }
            override fun onError(error: Exception) {}
            override fun onCancelled() {}
        })
    }
    
    // ==========================================
    // ADVANCED COMPOSITION
    // ==========================================
    
    fun exampleMultiTrackComposition(outputPath: String) {
        // Main video track
        val mainTrack = VideoTrack(
            clips = listOf(
                VideoClip(
                    sourceUri = "file:///sdcard/intro.mp4",
                    startTrimMs = 0,
                    endTrimMs = 5000,
                    effects = listOf(VideoEffect.ZoomPanEffect.kenBurns(5000)),
                    overlayElements = listOf(OverlayFactory.title("My Documentary", 0, 5000))
                ),
                VideoClip(
                    sourceUri = "file:///sdcard/main.mp4",
                    startTrimMs = 1000,
                    endTrimMs = 30000,
                    overlayElements = listOf(
                        TextOverlayElement(
                            text = "Chapter 1: The Beginning",
                            startTimeMs = 0,
                            endTimeMs = 4000,
                            x = 0.1f, y = 0.1f,
                            fontSize = 36,
                            fontColor = Color.WHITE,
                            strokeWidth = 1f,
                            strokeColor = Color.BLACK
                        )
                    )
                ),
                VideoClip(
                    sourceUri = "file:///sdcard/outro.mp4",
                    effects = listOf(VideoEffect.FadeEffect(500, 2000)),
                    overlayElements = listOf(OverlayFactory.subtitle("Thanks for watching!", 1000, 4000))
                )
            ),
            transitions = listOf(
                TransitionFactory.crossDissolve(1500),
                TransitionFactory.dipToBlack(1000)
            )
        )
        
        // B-roll track (picture-in-picture)
        val bRollTrack = VideoTrack(
            clips = listOf(
                VideoClip(
                    sourceUri = "file:///sdcard/broll1.mp4",
                    startTrimMs = 0,
                    endTrimMs = 8000
                ),
                VideoClip(
                    sourceUri = "file:///sdcard/broll2.mp4",
                    startTrimMs = 2000,
                    endTrimMs = 10000
                )
            ),
            volume = 0.3f
        )
        
        val composition = VideoComposition(
            tracks = listOf(mainTrack, bRollTrack),
            backgroundMusic = BackgroundMusic(
                uri = "file:///sdcard/soundtrack.mp3",
                volume = 0.2f,
                fadeInMs = 3000,
                fadeOutMs = 3000
            ),
            globalEffects = listOf(
                VideoEffect.ColorFilterEffect.Contrast(1.1f),
                VideoEffect.ColorFilterEffect.Saturation(0.95f)
            ),
            outputWidth = 1920,
            outputHeight = 1080,
            frameRate = 30
        )
        
        editor.exportComposition(composition, outputPath, object : VideoEditor.ExportCallback {
            override fun onProgress(progress: Float) {
                println("Multi-track export: ${(progress * 100).toInt()}%")
            }
            override fun onCompleted(outputPath: String) {
                println("Multi-track composition complete: $outputPath")
            }
            override fun onError(error: Exception) {
                println("Export failed: ${error.message}")
            }
            override fun onCancelled() {}
        })
    }
    
    // ==========================================
    // CLEANUP
    // ==========================================
    
    fun release() {
        editor.release()
    }
}
