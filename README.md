# Companio - Android Video Editor

A professional Android video editing system built with **Jetpack Media3 Transformer** that provides comprehensive video editing capabilities through a clean, intuitive Kotlin API.

## ✨ Features

### Core Editing
- ✂️ **Trim/Cut** - Frame-accurate video trimming
- 🔗 **Merge** - Concatenate clips with transitions
- ⚡ **Speed Control** - Slow motion to fast forward
- 🔄 **Rotate** - 90°, 180°, 270° rotation
- 📐 **Crop/Scale** - Aspect ratio handling

### Visual Effects
- 🎨 **Color Filters** - Grayscale, Sepia, Brightness, Contrast, Saturation
- 🌫️ **Blur** - Gaussian blur
- 🎞️ **Fade** - Smooth opacity transitions
- 📷 **Ken Burns** - Automated zoom+pan for photos

### Animations & Motion
- 🔍 **Zoom/Pan** - Keyframe-based with 11 easing functions
- 🎬 **Custom Easing** - Linear, Cubic, Quart, Bounce, Elastic, etc.
- 🎯 **Keyframe Animation** - Programmatic transform control

### Overlays & Graphics
- 📝 **Text Overlays** - Styled text with animations (fade, slide, typewriter, bounce)
- 🖼️ **Image Overlays** - Stickers, logos, watermarks
- 📹 **Video Overlays** - Picture-in-picture
- 🔷 **Shapes** - Rectangles, circles, lines, arrows
- 📊 **Progress Bars** - Loading indicators, timers

### Transitions (10 Types)
- 🌊 Cross Dissolve
- ➡️ Slide (4 directions)
- 🔍 Zoom (in/out)
- 📏 Wipe (linear, radial, clockwise, box, diagonal)
- 🔄 Spin (with blur)
- 🔄 Flip (3D horizontal/vertical)
- 💫 Morph (circle, heart, star)
- 📺 Glitch (color shift, scanlines)
- ✨ Light Leak (warm, cool, vintage, rainbow)
- ⚫ Dip to Color (black, white, custom)

### Audio
- 🎵 Background Music (volume, fade, looping)
- 🔊 Per-clip volume control
- 🎤 Audio extraction from video

### Composition Presets
- 📱 Social Media Story (9:16)
- 📱 TikTok/Reels (9:16) with whip pans
- 📺 YouTube (16:9) cinematic
- 🎬 Cinematic Film (with color grading)
- 📸 Slideshow (from images)

## 🏗️ Architecture

```
VideoEditor (Main API)
├── VideoClip           - Single clip with trims, effects, overlays
├── VideoTrack          - Timeline track
├── VideoComposition    - Multi-track composition
├── VideoEffect         - Visual effects (sealed interface)
├── OverlayElement      - Overlays (sealed interface)
├── TransitionEffect    - Transitions (sealed interface)
└── BackgroundMusic     - Audio track configuration
```

## 🚀 Quick Start

### 1. Add Dependencies

```kotlin
dependencies {
    implementation("androidx.media3:media3-transformer:1.6.1")
    implementation("androidx.media3:media3-effect:1.6.1")
    implementation("androidx.media3:media3-common:1.6.1")
    implementation("androidx.media3:media3-exoplayer:1.6.1")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")
}
```

### 2. Use the API

```kotlin
val editor = VideoEditor(context)

// Trim a video
editor.trimClip(input, output, 2000, 8000, callback)

// Merge with transitions
editor.mergeClips(clips, output, callback, TransitionFactory.crossDissolve(1000))

// Full composition
val composition = CompositionPresets.youtubeVideo(clips, music)
editor.exportComposition(composition, output, callback)
```

## 📱 Demo App

Run `VideoEditorDemoActivity` for a complete UI with buttons for all operations.

## 📋 Requirements

- minSdk 21 (Android 5.0)
- compileSdk 33+
- Kotlin 1.9+
- Media3 Transformer 1.6.1+

## 📄 License

MIT License - See [LICENSE](LICENSE) for details.

## 📚 Documentation

See [VIDEO_EDITOR_README.md](VIDEO_EDITOR_README.md) for comprehensive API documentation with examples.
