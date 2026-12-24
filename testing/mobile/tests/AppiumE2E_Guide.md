# Mobile UI & Instrumentation Automation Guide

- **Unit & Logic Automation:** Executed via Gradle (`./gradlew testDebugUnitTest`) covering `FormAnalyzer` (Squat/Push-Up/Plank biomechanics) and `ExampleUnitTest`.
- **Instrumented UI Automation (AndroidJUnit4 / ComposeTestRule / Appium):**
  - Requires a connected physical Android device (`adb devices`) or Android Emulator (API 28+).
  - Appium capabilities are configured in `testing/mobile/config/appium.config.json`.
  - To run Compose / AndroidJUnit4 instrumented tests locally:
    ```bash
    ./gradlew connectedDebugAndroidTest
    ```
