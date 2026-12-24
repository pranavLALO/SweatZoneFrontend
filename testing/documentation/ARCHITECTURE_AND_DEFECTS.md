# SweatZone Architecture Summary & Documented Observations

## 1. Inspected Multi-Repo Project Architecture
- **Mobile App (`SweatZoneFrontend` — `master`):** Native Android (Kotlin `2.0.21`, Jetpack Compose Material 3, Navigation Compose, Retrofit + OkHttp + Gson, Media3 ExoPlayer with `SimpleCache`, ML Kit Pose Detection `17.0.0`, `EncryptedSharedPreferences`, `LocalCacheManager`, `profileinstaller`, `coil-compose`).
- **Website (`SweatZoneWeb` — `main`):** React 18 + TypeScript + Vite 5 + Tailwind CSS + Framer Motion + Axios + `@mediapipe/tasks-vision` (self-hosted WASM + `pose_landmarker_lite.task`) + PWA (`manifest.webmanifest` + `sw.js`) + Vitest.
- **Backend API (`SweatZoneBackend` — `main`):** PHP 8 REST API + MariaDB/MySQL (`sweatzone` schema) via XAMPP, JWT Bearer authentication (`helpers/jwt_helper.php`), PHPMailer OTP reset.

## 2. Documented Observations (Non-Destructive QA Findings)
1. **Android Instrumented Tests Require Device/Emulator:** `ExampleInstrumentedTest` cannot run in headless CI without an Android Emulator (`reactive-circus/android-emulator-runner`).
2. **PHP Backend Rate Limiting:** Standard PHP endpoints (`auth/login.php`, `auth/forgot_password.php`) should enforce rate-limiting / brute-force throttling at the reverse proxy (Nginx/Cloudflare) or PHP layer before public launch.
3. **Production HTTPS Endpoint Placeholder:** `app/build.gradle.kts` (`release` buildType) uses `https://api.sweatzone.fit/SweatZone/` and must be updated to the live production domain before Google Play submission.
4. **Database Availability:** Local PHP/MySQL integration tests require XAMPP Apache and MySQL (`port 3306`) to be running.
