<div align="center">

# RepCraft

**Native Android Material You 3D Exercise & Form-Coaching App (`v1.0.1`)**

680 interactive 3D exercise demos on male and female anatomical models—organized by body part, with live 3D pose thumbnails on every workout card, muscle isolation, and common-mistake vs. correct-form comparisons.

[![Release](https://img.shields.io/github/v/release/darpal1707/RepCraft?label=version&color=006B5B)](https://github.com/darpal1707/RepCraft/releases/latest)
[![Android 12+](https://img.shields.io/badge/Android-12%2B%20(API%2031)-3DDC84?logo=android&logoColor=white)](https://github.com/darpal1707/RepCraft/releases/latest)
[![Material You](https://img.shields.io/badge/Design-Material%20You%20(M3)-006B5B)](#highlights)
[![OpenGL ES 3](https://img.shields.io/badge/3D%20Engine-OpenGL%20ES%203-E05D44)](#highlights)

</div>

---

## Screenshots

| Home & Interactive Body Map | Body-Part Explorer (Live 3D Previews) | 3D Exercise Demo Studio | Dark Mode Form Coach |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/home.png" alt="RepCraft Home screen with interactive Front/Back Body Map and Body Part Bento Grid" width="210" /> | <img src="docs/screenshots/explorer.png" alt="RepCraft Body Part Explorer showing live 3D thumbnails and muscle activation bars on every workout card" width="210" /> | <img src="docs/screenshots/studio_3d.png" alt="RepCraft 3D Demo Studio showing Barbell Bench Press with highlighted chest, triceps, and front delts" width="210" /> | <img src="docs/screenshots/form_coach_dark.png" alt="RepCraft Dark Mode Form Coach comparing Common Mistake vs Correct Form on Barbell Squat" width="210" /> |

### Real-Time 3D Workout Card Thumbnails

Every one of the **680 exercises** renders its own posed 3D preview thumbnail (with equipment and working-muscle heat-map highlights) directly from the bundled 3D motion clips on-device—cached in memory + WebP disk cache with zero extra APK bloat:

<div align="center">
<img src="docs/screenshots/live_3d_thumbnails.png" alt="Actual output from RepCraft ExerciseThumbnailRenderer: Barbell Bench Press, Barbell Squat, Pull Ups, Dumbbell Lateral Raise, Barbell Deadlift, and Treadmill Run" width="540" />
</div>

---

## Highlights

- **Interactive Front / Back Body Map**: Flip the stylized anatomy silhouette with a 3D elastic spring rotation and tap any body zone to browse its 3D demos.
- **Live 3D Thumbnails on Every Workout List**: Instantly see how *Barbell Bench Press*, *Pull Ups*, *Squats*, *Deadlifts*, or any of the 680 exercises look before opening the 3D player—automatically matching your Male/Female selection and Material You theme.
- **7 Body-Part Divisions** covering 100% of all 680 exercises and 22 anatomical muscles:
  - **Chest** (60)
  - **Back** (109 — Lats, Upper Back, Traps, Lower Back)
  - **Shoulders & Neck** (97 — Front, Side, Rear Delts, Neck)
  - **Arms** (87 — Biceps, Triceps, Forearms)
  - **Core & Abs** (67 — Core, Obliques)
  - **Glutes & Hips** (87 — Glutes, Adductors, Abductors, Hip Flexors)
  - **Legs & Calves** (173 — Quads, Hamstrings, Calves, Tibialis)
- **Material You (Material 3 Expressive)**:
  - Android 12+ dynamic wallpaper color theming with System / Light / Dark modes.
  - Adaptive **Material You 3D Studio Backdrop** that harmonizes OpenGL ES 3 stage lighting and radial gradients with your active wallpaper palette (plus 5 built-in studio themes).
- **Elastic Spring Physics & Tactile Haptics**:
  - Spring-driven interactive cards, sliding segmented capsules, morphing Play/Pause FAB, celebratory favorite heart bursts, and inertial turntable fling + double-tap reset in the 3D camera.
- **Full 3D Form Coach Studio**:
  - 360° orbit with momentum, pinch-to-zoom, tap-on-body muscle isolation, common-mistake vs. correct-form zoomed comparison, Male/Female switcher, `0.25×`–`1.5×` speed control, timeline scrubbing, and `±1` frame stepping.

---

## Download & Install

Grab the latest compressed Android build from **[Releases](https://github.com/darpal1707/RepCraft/releases/latest)**:

1. Download `RepCraft-v1.0.1-android.apk.zip` (~163 MB compressed; includes all 680 offline 3D clips, rigs, skins, and gym equipment).
2. Unzip to extract `RepCraft-v1.0.1-android.apk`.
3. Install on any **Android 12+ (API 31+)** device with OpenGL ES 3.0.

## Building & Testing from Source

Requires JDK 21 and Android SDK 36 (`minSdk = 31`, `compileSdk = 36`).

```bash
./gradlew :app:testDebugUnitTest :player:testDebugUnitTest :app:assembleDebug
```

The debug APK is generated at `app/build/outputs/apk/debug/app-debug.apk`.

## Licenses

- 3D player engine, body rigs, and 680 motion clips: MIT License ([`talktofit-3d-exercises`](https://github.com/cihataykas/talktofit-3d-exercises) by Cihat Aykaş).
- 3D gym machine and bench models (`data/equipment/gym-*`): MIT License ([`gym3d`](https://github.com/devteamdrew/gym3d) by devteamdrew — included in-app under **Studio & Appearance → Open Source Licenses**).
