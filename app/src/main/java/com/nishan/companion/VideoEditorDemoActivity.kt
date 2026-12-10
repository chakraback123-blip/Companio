package com.nishan.companion

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.media3.common.MimeTypes
import com.nishan.companion.video.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File

class VideoEditorDemoActivity : AppCompatActivity() {
    private lateinit var editor: VideoEditor
    private var currentExportPath: String? = null
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_video_editor_demo)
        
        editor = VideoEditor(this)
        
        setupButtons()
    }
    
    private fun setupButtons() {
        findViewById<Button>(R.id.btnTrim).setOnClickListener { demoTrim() }
        findViewById<Button>(R.id.btnMerge).setOnClickListener { demoMerge() }
        findViewById<Button>(R.id.btnAddMusic).setOnClickListener { demoAddMusic() }
        findViewById<Button>(R.id.btnAddText).setOnClickListener { demoAddText() }
        findViewById<Button>(R.id.btnAddImage).setOnClickListener { demoAddImage() }
        findViewById<Button>(R.id.btnSpeed).setOnClickListener { demoSpeed() }
        findViewById<Button>(R.id.btnRotate).setOnClickListener { demoRotate() }
        findViewById<Button>(R.id.btnFilter).setOnClickListener { demoFilter() }
        findViewById<Button>(R.id.btnSlideshow).setOnClickListener { demoSlideshow() }
        findViewById<Button>(R.id.btnKenBurns).setOnClickListener { demoKenBurns() }
        findViewById<Button>(R.id.btnComposition).setOnClickListener { demoFullComposition() }
        findViewById<Button>(R.id.btnCancel).setOnClickListener { editor.cancelExport() }
    }
    
    private fun getInputPath(): String {
        val input = findViewById<EditText>(R.id.etInputPath).text.toString()
        return if (input.isNotBlank()) input else "/sdcard/Download/sample.mp4"
    }
    
    private fun getOutputPath(suffix: String): String {
        val dir = File(filesDir, "exports")
        dir.mkdirs()
        return File(dir, "output_${suffix}_${System.currentTimeMillis()}.mp4").absolutePath
    }
    
    private fun showProgress() {
        findViewById<ProgressBar>(R.id.progressBar).visibility = android.view.View.VISIBLE
        findViewById<TextView>(R.id.tvStatus).text = "Processing..."
    }
    
    private fun hideProgress() {
        findViewById<ProgressBar>(R.id.progressBar).visibility = android.view.View.GONE
    }
    
    private fun updateStatus(message: String) {
        findViewById<TextView>(R.id.tvStatus).text = message
    }
    
    private fun demoTrim() {
        val input = getInputPath()
        val output = getOutputPath("trim")
        showProgress()
        
        editor.trimClip(input, output, 2000, 8000, object : VideoEditor.ExportCallback {
            override fun onProgress(progress: Float) {
                runOnUiThread { updateStatus("Trimming: ${(progress * 100).toInt()}%") }
            }
            override fun onCompleted(outputPath: String) {
                runOnUiThread {
                    hideProgress()
                    updateStatus("Trim complete: $outputPath")
                    currentExportPath = outputPath
                    Toast.makeText(this@VideoEditorDemoActivity, "Saved to $outputPath", Toast.LENGTH_LONG).show()
                }
            }
            override fun onError(error: Exception) {
                runOnUiThread {
                    hideProgress()
                    updateStatus("Error: ${error.message}")
                    Toast.makeText(this@VideoEditorDemoActivity, "Error: ${error.message}", Toast.LENGTH_LONG).show()
                }
            }
            override fun onCancelled() {
                runOnUiThread { hideProgress(); updateStatus("Cancelled") }
            }
        })
    }
    
    private fun demoMerge() {
        val input = getInputPath()
        val output = getOutputPath("merge")
        showProgress()
        
        val clips = listOf(
            VideoClip(sourceUri = "file://$input", startTrimMs = 0, endTrimMs = 3000),
            VideoClip(sourceUri = "file://$input", startTrimMs = 5000, endTrimMs = 8000),
            VideoClip(sourceUri = "file://$input", startTrimMs = 10000, endTrimMs = 13000),
        )
        
        editor.mergeClips(clips, output, object : VideoEditor.ExportCallback {
            override fun onProgress(progress: Float) {
                runOnUiThread { updateStatus("Merging: ${(progress * 100).toInt()}%") }
            }
            override fun onCompleted(outputPath: String) {
                runOnUiThread {
                    hideProgress()
                    updateStatus("Merge complete: $outputPath")
                    currentExportPath = outputPath
                }
            }
            override fun onError(error: Exception) {
                runOnUiThread { hideProgress(); updateStatus("Error: ${error.message}") }
            }
            override fun onCancelled() {
                runOnUiThread { hideProgress(); updateStatus("Cancelled") }
            }
        }, TransitionFactory.crossDissolve(800))
    }
    
    private fun demoAddMusic() {
        val input = getInputPath()
        val output = getOutputPath("music")
        val musicPath = findViewById<EditText>(R.id.etMusicPath).text.toString()
            .ifBlank { "/sdcard/Download/background_music.mp3" }
        
        showProgress()
        
        val clip = VideoClip(sourceUri = "file://$input")
        editor.addBackgroundMusic(clip, "file://$musicPath", 0.3f, callback = object : VideoEditor.ExportCallback {
            override fun onProgress(progress: Float) {
                runOnUiThread { updateStatus("Adding music: ${(progress * 100).toInt()}%") }
            }
            override fun onCompleted(outputPath: String) {
                runOnUiThread { hideProgress(); updateStatus("Music added: $outputPath"); currentExportPath = outputPath }
            }
            override fun onError(error: Exception) {
                runOnUiThread { hideProgress(); updateStatus("Error: ${error.message}") }
            }
            override fun onCancelled() {
                runOnUiThread { hideProgress(); updateStatus("Cancelled") }
            }
        })
    }
    
    private fun demoAddText() {
        val input = getInputPath()
        val output = getOutputPath("text")
        showProgress()
        
        editor.addTextOverlay(
            input, output,
            "Hello Video Editor!",
            1000, 4000,
            0.5f, 0.8f,
            64, 0xFFFFFFFF,
            3f, 0xFF000000,
            object : VideoEditor.ExportCallback {
                override fun onProgress(progress: Float) {
                    runOnUiThread { updateStatus("Adding text: ${(progress * 100).toInt()}%") }
                }
                override fun onCompleted(outputPath: String) {
                    runOnUiThread { hideProgress(); updateStatus("Text added: $outputPath"); currentExportPath = outputPath }
                }
                override fun onError(error: Exception) {
                    runOnUiThread { hideProgress(); updateStatus("Error: ${error.message}") }
                }
                override fun onCancelled() {
                    runOnUiThread { hideProgress(); updateStatus("Cancelled") }
                }
            }
        )
    }
    
    private fun demoAddImage() {
        val input = getInputPath()
        val output = getOutputPath("image")
        val imagePath = findViewById<EditText>(R.id.etImagePath).text.toString()
            .ifBlank { "/sdcard/Download/logo.png" }
        
        showProgress()
        
        editor.addImageOverlay(
            input, output,
            "file://$imagePath",
            0, 5000,
            0.85f, 0.1f,
            0.2f, 0.2f,
            0.8f,
            object : VideoEditor.ExportCallback {
                override fun onProgress(progress: Float) {
                    runOnUiThread { updateStatus("Adding image: ${(progress * 100).toInt()}%") }
                }
                override fun onCompleted(outputPath: String) {
                    runOnUiThread { hideProgress(); updateStatus("Image added: $outputPath"); currentExportPath = outputPath }
                }
                override fun onError(error: Exception) {
                    runOnUiThread { hideProgress(); updateStatus("Error: ${error.message}") }
                }
                override fun onCancelled() {
                    runOnUiThread { hideProgress(); updateStatus("Cancelled") }
                }
            }
        )
    }
    
    private fun demoSpeed() {
        val input = getInputPath()
        val output = getOutputPath("speed")
        showProgress()
        
        editor.changeSpeed(input, output, 2.0f, object : VideoEditor.ExportCallback {
            override fun onProgress(progress: Float) {
                runOnUiThread { updateStatus("Speed 2x: ${(progress * 100).toInt()}%") }
            }
            override fun onCompleted(outputPath: String) {
                runOnUiThread { hideProgress(); updateStatus("Speed changed: $outputPath"); currentExportPath = outputPath }
            }
            override fun onError(error: Exception) {
                runOnUiThread { hideProgress(); updateStatus("Error: ${error.message}") }
            }
            override fun onCancelled() {
                runOnUiThread { hideProgress(); updateStatus("Cancelled") }
            }
        })
    }
    
    private fun demoRotate() {
        val input = getInputPath()
        val output = getOutputPath("rotate")
        showProgress()
        
        editor.rotateVideo(input, output, 90f, object : VideoEditor.ExportCallback {
            override fun onProgress(progress: Float) {
                runOnUiThread { updateStatus("Rotating: ${(progress * 100).toInt()}%") }
            }
            override fun onCompleted(outputPath: String) {
                runOnUiThread { hideProgress(); updateStatus("Rotated: $outputPath"); currentExportPath = outputPath }
            }
            override fun onError(error: Exception) {
                runOnUiThread { hideProgress(); updateStatus("Error: ${error.message}") }
            }
            override fun onCancelled() {
                runOnUiThread { hideProgress(); updateStatus("Cancelled") }
            }
        })
    }
    
    private fun demoFilter() {
        val input = getInputPath()
        val output = getOutputPath("filter")
        showProgress()
        
        editor.applyFilter(input, output, VideoEffect.ColorFilterEffect.Sepia(0.8f), object : VideoEditor.ExportCallback {
            override fun onProgress(progress: Float) {
                runOnUiThread { updateStatus("Applying filter: ${(progress * 100).toInt()}%") }
            }
            override fun onCompleted(outputPath: String) {
                runOnUiThread { hideProgress(); updateStatus("Filter applied: $outputPath"); currentExportPath = outputPath }
            }
            override fun onError(error: Exception) {
                runOnUiThread { hideProgress(); updateStatus("Error: ${error.message}") }
            }
            override fun onCancelled() {
                runOnUiThread { hideProgress(); updateStatus("Cancelled") }
            }
        })
    }
    
    private fun demoSlideshow() {
        val output = getOutputPath("slideshow")
        val imagePaths = listOf(
            "/sdcard/Download/img1.jpg",
            "/sdcard/Download/img2.jpg",
            "/sdcard/Download/img3.jpg",
            "/sdcard/Download/img4.jpg",
        ).map { "file://$it" }
        
        showProgress()
        
        editor.createSlideshow(
            imagePaths,
            output,
            3000,
            TransitionFactory.crossDissolve(1500),
            null,
            object : VideoEditor.ExportCallback {
                override fun onProgress(progress: Float) {
                    runOnUiThread { updateStatus("Creating slideshow: ${(progress * 100).toInt()}%") }
                }
                override fun onCompleted(outputPath: String) {
                    runOnUiThread { hideProgress(); updateStatus("Slideshow: $outputPath"); currentExportPath = outputPath }
                }
                override fun onError(error: Exception) {
                    runOnUiThread { hideProgress(); updateStatus("Error: ${error.message}") }
                }
                override fun onCancelled() {
                    runOnUiThread { hideProgress(); updateStatus("Cancelled") }
                }
            }
        )
    }
    
    private fun demoKenBurns() {
        val imagePath = findViewById<EditText>(R.id.etImagePath).text.toString()
            .ifBlank { "/sdcard/Download/photo.jpg" }
        val output = getOutputPath("kenburns")
        
        showProgress()
        
        editor.imageToVideo(
            "file://$imagePath",
            output,
            8000,
            true,
            object : VideoEditor.ExportCallback {
                override fun onProgress(progress: Float) {
                    runOnUiThread { updateStatus("Ken Burns: ${(progress * 100).toInt()}%") }
                }
                override fun onCompleted(outputPath: String) {
                    runOnUiThread { hideProgress(); updateStatus("Ken Burns: $outputPath"); currentExportPath = outputPath }
                }
                override fun onError(error: Exception) {
                    runOnUiThread { hideProgress(); updateStatus("Error: ${error.message}") }
                }
                override fun onCancelled() {
                    runOnUiThread { hideProgress(); updateStatus("Cancelled") }
                }
            }
        )
    }
    
    private fun demoFullComposition() {
        val input = getInputPath()
        val output = getOutputPath("composition")
        val musicPath = findViewById<EditText>(R.id.etMusicPath).text.toString()
            .ifBlank { "/sdcard/Download/music.mp3" }
        
        showProgress()
        
        // Build a full composition with multiple clips, transitions, effects, and music
        val clips = listOf(
            VideoClip(
                sourceUri = "file://$input",
                startTrimMs = 0, endTrimMs = 3000,
                effects = listOf(
                    VideoEffect.ZoomPanEffect.kenBurns(durationMs = 3000),
                    VideoEffect.ColorFilterEffect.Contrast(1.1f)
                ),
                overlayElements = listOf(
                    OverlayFactory.title("My Video", 0, 3000),
                    OverlayFactory.subtitle("Created with VideoEditor", 500, 2500)
                )
            ),
            VideoClip(
                sourceUri = "file://$input",
                startTrimMs = 5000, endTrimMs = 8000,
                effects = listOf(
                    VideoEffect.ZoomPanEffect.zoomIn(1.5f, 3000),
                    VideoEffect.ColorFilterEffect.Sepia(0.5f)
                ),
                overlayElements = listOf(
                    TextOverlayElement(
                        text = "Amazing Moment!",
                        startTimeMs = 0, endTimeMs = 3000,
                        x = 0.5f, y = 0.2f,
                        fontSize = 56, fontColor = 0xFFFFD700,
                        strokeWidth = 2f, strokeColor = 0xFF000000,
                        animation = TextOverlayElement.TextAnimation.Bounce(800)
                    )
                )
            ),
            VideoClip(
                sourceUri = "file://$input",
                startTrimMs = 10000, endTrimMs = 13000,
                effects = listOf(
                    VideoEffect.ZoomPanEffect.zoomOut(1.5f, 3000),
                    VideoEffect.FadeEffect(500, 500)
                ),
                overlayElements = listOf(
                    OverlayFactory.lowerThird("John Doe", "Video Creator", 0, 3000)
                )
            ),
        )
        
        val composition = CompositionPresets.youtubeVideo(clips, BackgroundMusic(
            uri = "file://$musicPath",
            volume = 0.25f,
            fadeInMs = 2000,
            fadeOutMs = 2000
        ))
        
        editor.exportComposition(composition, output, object : VideoEditor.ExportCallback {
            override fun onProgress(progress: Float) {
                runOnUiThread { updateStatus("Full composition: ${(progress * 100).toInt()}%") }
            }
            override fun onCompleted(outputPath: String) {
                runOnUiThread { hideProgress(); updateStatus("Composition complete: $outputPath"); currentExportPath = outputPath }
            }
            override fun onError(error: Exception) {
                runOnUiThread { hideProgress(); updateStatus("Error: ${error.message}") }
            }
            override fun onCancelled() {
                runOnUiThread { hideProgress(); updateStatus("Cancelled") }
            }
        })
    }
    
    override fun onDestroy() {
        super.onDestroy()
        editor.release()
    }
}
