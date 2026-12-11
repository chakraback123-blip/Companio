# 🎬 Companio Video Editor — Official Promotional Brief

*One high-quality pitch for the complete Android video editing suite.*

---

## 🎯 Headline

**Turn raw clips into cinematic stories — trim, cut, add motion graphics, transitions, subtitles and music — all with code.**

---

## ✨ What You Get (Feature Matrix)

| Category | Capabilities |
|---|---|
| **Cutting / Trimming** | Frame-accurate trim, clip splitting, merge, slide/trim between clips |
| **Motion Graphics** | Zoom/pan animations, Ken Burns effect, keyframed transforms, custom GLSL shaders |
| **Titles & Subtitles** | Styled text overlays, lower-thirds, animated titles (fade, slide, typewriter, bounce, scale-in) |
| **Transitions** | Cross dissolve, slide (4 directions), zoom, wipe (5 types), spin, flip, morph (6 shapes), glitch, light leak, dip to color |
| **Effects & Filters** | Grayscale, sepia, brightness, contrast, saturation, custom color matrix, blur |
| **Overlays** | Images, stickers, watermarks, picture-in-picture, shape overlays, progress bars |
| **Audio** | Background music with volume, fade in/out, looping; audio extraction; per-clip volume |
| **Presets** | Social story (9:16), TikTok/Reels, YouTube (16:9), cinematic film — with automatic transitions and color grading |

---

## 🎥 The Workflow (30-Second Pitch)

1. **Cut** → `trimClip()` — slice exactly where you need.
2. **Style** → `VideoEffect.ZoomPanEffect.kenBurns()`, color filters, blur, fade.
3. **Decorate** → `addTextOverlay()`, `addImageOverlay()`, shape overlays, subtitles.
4. **Join** → `mergeClips()` with any transition preset.
5. **Compose** → multi-track `VideoComposition` with background music.
6. **Export** → hardware-accelerated export to MP4/AAC with progress callbacks.

---

## 🖊️ Titles & Subtitles (Showcase)

```kotlin
// Animated title
TextOverlayElement(
    text = "My Channel Presents",
    x = 0.5f, y = 0.2f, fontSize = 64,
    animation = TextOverlayElement.TextAnimation.Bounce(800)
)

// Lower-third (name + role)
OverlayFactory.lowerThird("Jane Doe", "Senior Editor", startMs = 2000, durationMs = 5000)

// Subtitle overlay with slide-in animation
OverlayFactory.subtitle("Voice is coming in Phase 3", 500, 2500)
```

---

## 🎞️ All Transitions (Gallery)

```kotlin
TransitionFactory.crossDissolve(1000)     // 🌊
TransitionFactory.slideLeft(800)         // ➡️
TransitionFactory.zoomIn(1000, 2.0f)     // 🔍
TransitionFactory.wipeRadial(1000)       // 📏
TransitionFactory.spin(800, 1.5f)        // 🔄
TransitionFactory.flipHorizontal(1000)   // 🔄
TransitionFactory.morphHeart(1500)      // 💫
TransitionFactory.glitch(800, 1.0f)     // 📺
TransitionFactory.lightLeak(1200, LightLeakTransition.LeakStyle.VINTAGE) // ✨
TransitionFactory.dipToBlack(800)       // ⚫
```

---

## 🔊 Audio

```kotlin
editor.addBackgroundMusic(
    clip = VideoClip(sourceUri = "file:///video.mp4"),
    musicUri = "file:///music.mp3",
    musicVolume = 0.25f,
    loop = true
)
```

---

## 🚀 Get Started

1. Clone the repo
2. Add the Media3 dependencies (see README)
3. Drop a video into `filesDir` or `/sdcard/Download`
4. Run the **Video Editor Demo** activity

**URL:** https://github.com/chakraback123-blip/Companio

---

*Companio — code-powered video editing. Trim it. Style it. Transition it. Ship it.* 🎬
