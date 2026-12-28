# RepCraft — Native Android Material You 3D Exercise App

A native Android (Kotlin + Jetpack Compose + Material You + OpenGL ES 3) 3D exercise demonstration and form-coaching app featuring **all 680 interactive 3D exercises** (male & female anatomical models, muscle isolation, and common-mistake vs. good-form comparisons) powered by the MIT-licensed [talktofit-3d-exercises](https://github.com/cihataykas/talktofit-3d-exercises) motion engine.

## Highlights

- **Interactive Front / Back Body Map**: Flip the stylized anatomy silhouette with a 3D elastic spring rotation and tap any body zone to browse its demos.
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
  - Custom spring-driven interactive cards, sliding segmented capsules, morphing Play/Pause FAB, celebratory favorite heart bursts, and inertial turntable fling + double-tap reset in the 3D camera.
- **Full 3D Form Coach Studio**:
  - 360° orbit with momentum, pinch-to-zoom, tap-on-body muscle isolation, common-mistake vs. correct-form camera zoom comparison, Male/Female switcher, `0.25×`–`1.5×` speed control, timeline scrubbing, and `±1` frame stepping.

## Building & Testing

Requires Android 12+ (`minSdk = 31`, `compileSdk = 36`, OpenGL ES 3.0).

```bash
./gradlew :app:testDebugUnitTest :player:testDebugUnitTest :app:assembleDebug
```

The debug APK is generated at `app/build/outputs/apk/debug/app-debug.apk`.

## Licenses

- 3D player engine, body rigs, and 680 motion clips: MIT License (`talktofit-3d-exercises` by Cihat Aykaş).
- 3D gym machine and bench models (`data/equipment/gym-*`): MIT License (`gym3d` by devteamdrew — included in-app under **Studio & Appearance → Open Source Licenses**).
