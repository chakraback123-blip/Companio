# Video Editor System for Android

A comprehensive video editing system built with **Android Media3 Transformer** (Jetpack Media3) that provides professional-grade video editing capabilities through a clean Kotlin API.

## Features

### Core Editing Operations
- ✂️ **Trim/Cut** - Precise frame-accurate trimming
- 🔗 **Merge/Concatenate** - Join multiple clips with transitions
- ⚡ **Speed Control** - Slow motion (0.1x) to fast forward (10x)
- 🔄 **Rotate** - 90°, 180°, 270° rotation
- 📐 **Crop/Scale** - Aspect ratio preservation, fit/crop modes

### Visual Effects
- 🎨 **Color Filters** - Grayscale, Sepia, Brightness, Contrast, Saturation, Custom ColorMatrix
- 🌫️ **Blur** - Gaussian blur with configurable radius
- 🎞️ **Fade In/Out** - Smooth opacity transitions
- 📷 **Ken Burns Effect** - Automated zoom+pan for photos

### Animations & Motion
- 🔍 **Zoom/Pan** - Keyframe-based zoom in/out, pan across video
- 📍 **Custom Easing** - Linear, Ease In/Out, Cubic, Quart, Bounce, Elastic
- 🎬 **Keyframe Animation** - Programmatic control over transform matrices

### Overlays & Graphics
- 📝 **Text Overlays** - Styled text with animations (fade, slide, typewriter, bounce)
- 🖼️ **Image Overlays** - Stickers, logos, watermarks with animations
- 📹 **Video Overlays** - Picture-in-picture support
- 🔷 **Shape Overlays** - Rectangles, circles, lines, arrows
- 📊 **Progress Bars** - Loading indicators, timers

### Transitions
- 🌊 **Cross Dissolve** - Smooth fade between clips
- ➡️ **Slide** - Push, reveal, cover from 4 directions
- 🔍 **Zoom** - Zoom into/out of clips
- 📏 **Wipe** - Linear, radial, clockwise, box, diagonal
- 🔄 **Spin** - Rotate with optional blur
- 🔄 **Flip** - 3D horizontal/vertical flip
- 💫 **Morph** - Shape morphing (circle, heart, star)
- 📺 **Glitch** - Digital glitch with color shift/scanlines
- ✨ **Light Leak** - Film burn effects (warm, cool, vintage, rainbow)
- ⚫ **Dip to Color** - Fade through black/white/custom color

### Audio
- 🎵 **Background Music** - Mix audio tracks with volume control
- 🔊 **Volume Control** - Per-clip and global volume
- 🎚️ **Fade In/Out** - Audio crossfades
- 🔁 **Looping** - Background music looping
- 🎤 **Audio Extraction** - Export audio-only from video

### Composition & Presets
- 📱 **Social Media Presets** - Stories (9:16), TikTok/Reels (9:16), YouTube (16:9)
- 🎬 **Cinematic Preset** - Film look with color grading
- 📸 **Slideshow** - Auto-generate from images with transitions
- 🖼️ **Image to Video** - Ken Burns effect on single images

## Architecture

```
VideoEditor (Main API)
├── VideoClip           - Single clip with trims, effects, overlays
├── VideoTrack          - Timeline track with multiple clips
├── VideoComposition    - Multi-track composition with transitions, music
├── VideoEffect         - Visual effects (sealed interface)
│   ├── ZoomPanEffect   - Keyframe zoom/pan animations
│   ├── FadeEffect      - Fade in/out
│   ├── ColorFilterEffect - Grayscale, Sepia, Brightness, Contrast, etc.
│   ├── BlurEffect      - Gaussian blur
│   ├── RotationEffect  - Video rotation
│   ├── ScaleToFitEffect - Crop/fit/stretch
│   └── CustomShaderEffect - Custom GLSL shaders
├── OverlayElement      - Overlays (sealed interface)
│   ├── TextOverlayElement    - Styled text with animations
│   ├── ImageOverlayElement   - Images/stickers/logos
│   ├── VideoOverlayElement   - PiP video
│   ├── ShapeOverlayElement   - Shapes
│   └── ProgressOverlayElement - Progress bars
├── TransitionEffect    - Transitions between clips
│   ├── CrossDissolveTransition
│   ├── SlideTransition
│   ├── ZoomTransition
│   ├── WipeTransition
│   ├── SpinTransition
│   ├── FlipTransition
│   ├── MorphTransition
│   ├── GlitchTransition
│   ├── LightLeakTransition
│   └── DipToColorTransition
└── BackgroundMusic     - Audio track configuration
```

## Quick Start

### 1. Add Dependencies (build.gradle.kts)
```kotlin
dependencies {
    // Media3 Transformer
    implementation("androidx.media3:media3-transformer:1.6.1")
    implementation("androidx.media3:media3-effect:1.6.1")
    implementation("androidx.media3:media3-common:1.6.1")
    implementation("androidx.media3:media3-ui:1.6.1")
    implementation("androidx.media3:media3-exoplayer:1.6.1")
    
    // Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")
}
```

### 2. Basic Usage

```kotlin
val editor = VideoEditor(context)

// Trim a video
editor.trimClip(
    inputPath = "/sdcard/video.mp4",
    outputPath = "/sdcard/trimmed.mp4",
    startMs = 2000,
    endMs = 8000,
    callback = object : VideoEditor.ExportCallback {
        override fun onProgress(progress: Float) { /* update UI */ }
        override fun onCompleted(outputPath: String) { /* done */ }
        override fun onError(error: Exception) { /* handle error */ }
        override fun onCancelled() { /* cancelled */ }
    }
)

// Merge clips with transitions
val clips = listOf(
    VideoClip(sourceUri = "file:///sdcard/clip1.mp4"),
    VideoClip(sourceUri = "file:///sdcard/clip2.mp4"),
    VideoClip(sourceUri = "file:///sdcard/clip3.mp4"),
)
editor.mergeClips(clips, "/sdcard/merged.mp4", callback, TransitionFactory.crossDissolve(1000))

// Add background music
editor.addBackgroundMusic(
    clip = VideoClip(sourceUri = "file:///sdcard/video.mp4"),
    musicUri = "file:///sdcard/music.mp3",
    musicVolume = 0.3f,
    callback = callback
)

// Add text overlay
editor.addTextOverlay(
    inputPath = "/sdcard/video.mp4",
    outputPath = "/sdcard/with_text.mp4",
    text = "Hello World!",
    startMs = 1000,
    durationMs = 3000,
    x = 0.5f, y = 0.8f,
    fontSize = 64,
    fontColor = Color.WHITE,
    strokeWidth = 2f,
    strokeColor = Color.BLACK,
    callback = callback
)

// Full composition
val composition = CompositionPresets.youtubeVideo(
    clips = listOf(
        VideoClip(
            sourceUri = "file:///sdcard/intro.mp4",
            effects = listOf(VideoEffect.ZoomPanEffect.kenBurns(3000))
        ),
        VideoClip(
            sourceUri = "file:///sdcard/main.mp4",
            overlayElements = listOf(OverlayFactory.title("Main Content"))
        ),
        VideoClip(
            sourceUri = "file:///sdcard/outro.mp4",
            effects = listOf(VideoEffect.FadeEffect(500, 1000))
        )
    ),
    music = BackgroundMusic(uri = "file:///sdcard/music.mp3", volume = 0.25f)
)

editor.exportComposition(composition, "/sdcard/final.mp4", callback)
```

## Advanced: Custom Effects

### Custom Zoom/Pan Animation
```kotlin
val customZoom = ZoomPanEffect(
    startScale = 1.0f,
    endScale = 2.5f,
    startX = -0.2f, endX = 0.3f,
    startY = 0.1f, endY = -0.1f,
    durationMs = 5000,
    easing = EasingType.EASE_IN_OUT
)

val clip = VideoClip(
    sourceUri = "file:///sdcard/video.mp4",
    effects = listOf(customZoom)
)
```

### Custom GLSL Shader
```kotlin
val customShader = VideoEffect.CustomShaderEffect(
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
        uniform float time;
        void main() {
            vec4 color = texture2D(tex, vTexCoord);
            float wave = sin(vTexCoord.x * 20.0 + time * 5.0) * 0.02;
            gl_FragColor = vec4(color.rgb + wave, color.a);
        }
    """,
    uniforms = mapOf("time" to 0f) // Updated per frame
)
```

### Custom Transition
```kotlin
val customTransition = object : TransitionEffect {
    override val id = "custom_${UUID.randomUUID()}"
    override val durationMs = 1500
    
    override fun applyTransition(firstClip, secondClip, compositionBuilder) {
        // Custom transition logic
        return compositionBuilder
    }
}
```

## Presets

```kotlin
// Social Media
CompositionPresets.socialMediaStory(clips, music)  // 9:16
CompositionPresets.tikTokReel(clips, music)         // 9:16 with whip pans
CompositionPresets.youtubeVideo(clips, music)       // 16:9 cinematic

// Film
CompositionPresets.cinematicFilm(clips, music)      // Film look + color grading

// Slideshow
CompositionPresets.slideshow(imageUrls, music)      // Auto slideshow

// Quick Transitions
TransitionFactory.crossDissolve(1000)
TransitionFactory.slideLeft(800)
TransitionFactory.zoomIn(1000, 2.0f)
TransitionFactory.wipeRadial(1000)
TransitionFactory.spin(800, 1.5f)
TransitionFactory.flipHorizontal(1000)
TransitionFactory.morphHeart(1500)
TransitionFactory.glitch(800, 1.0f)
TransitionFactory.lightLeak(1200, LightLeakTransition.LeakStyle.VINTAGE)
TransitionFactory.dipToBlack(800)
```

## Requirements

- **minSdk 21** (Android 5.0 Lollipop)
- **compileSdk 33+**
- **Kotlin 1.9+**
- Media3 Transformer 1.6.1+
- Hardware acceleration recommended for best performance

## Performance Notes

- Media3 Transformer uses **hardware acceleration** (MediaCodec) when available
- Large exports run on background thread with progress callbacks
- Preview uses ExoPlayer for real-time playback
- CompositionPlayer supports effect preview before export
- Cancel export anytime with `editor.cancelExport()`

## Demo Activity

Run `VideoEditorDemoActivity` for a complete UI demo with buttons for:
- Trim, Merge, Add Music, Add Text, Add Image
- Speed, Rotate, Filter, Slideshow, Ken Burns
- Full Composition with multiple tracks

## License

Built on Android Media3 Transformer (Apache 2.0). This wrapper code is MIT licensed.
