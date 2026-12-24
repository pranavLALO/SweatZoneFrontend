# SweatZone — Complete Software Testing, Security & Performance Framework

## 1. Architecture Overview
SweatZone spans three repositories:
- **Mobile App (`SweatZoneFrontend`):** Native Android (Kotlin, Jetpack Compose, Retrofit, Media3 ExoPlayer, ML Kit Pose Detection, EncryptedSharedPreferences).
- **Website (`SweatZoneWeb`):** React 18, TypeScript, Vite 5, Tailwind CSS, Framer Motion, MediaPipe Pose (`@mediapipe/tasks-vision`), Vitest, PWA.
- **Backend API (`SweatZoneBackend`):** PHP 8 REST API + MySQL/MariaDB (`sweatzone`), JWT Bearer auth.

## 2. Directory Layout
```text
testing/
├── mobile/          # Appium config, JUnit/Espresso docs & reports
├── website/         # Playwright POM, config & E2E spec suite
├── security/        # Semgrep rules, ZAP config, Python SAST auditor & reports
├── performance/     # k6 load profiles, scripts & reports
├── test-data/       # Synthetic QA payloads (no real user data)
├── test-cases/      # Complete_Software_Testing_Suite.xlsx (1,200 unique cases)
└── documentation/   # Architecture & non-destructive defect observations
```

## 3. Running Each Suite Locally

### Mobile App (Android)
- **Unit Tests (`FormAnalyzerTest` + `ExampleUnitTest`):**
  ```bash
  ./gradlew testDebugUnitTest --console=plain
  ```
- **Instrumented UI Tests (requires emulator or USB device):**
  ```bash
  ./gradlew connectedDebugAndroidTest
  ```

### Website (`SweatZoneWeb`)
- **Vitest Unit Tests (`formAnalyzer.test.ts` & `dietTargets.test.ts`):**
  ```bash
  cd ../SweatZoneWeb && npm test
  ```
- **Playwright E2E Tests:**
  ```bash
  cd testing/website && npm install && npx playwright install chromium
  WEB_BASE_URL=http://localhost:5173 npx playwright test -c config/playwright.config.ts
  ```

### Security & Vulnerability Scanning
- **Python Static Security Auditor (generates JSON, CSV & HTML):**
  ```bash
  python testing/security/scanners/run_security_audit.py
  ```
- **Optional Semgrep:**
  ```bash
  semgrep --config testing/security/configurations/semgrep-rules.yml .
  ```

### Load & Performance Testing (k6)
- **Controlled Smoke / Baseline Load (local or authorized staging only):**
  ```bash
  K6_VUS=5 K6_DURATION=30s API_BASE_URL=http://localhost/SweatZone/ k6 run testing/performance/scripts/k6_sweatzone_load.js
  ```

## 4. Excel Test Case Workbook
`testing/test-cases/Complete_Software_Testing_Suite.xlsx` contains **1,200 unique test cases** across 5 worksheets:
1. `Mobile Application Testing` (`MOB-001` to `MOB-300`)
2. `Website Testing` (`WEB-001` to `WEB-300`)
3. `Security Testing` (`SEC-001` to `SEC-300`)
4. `Load and Performance Testing` (`PERF-001` to `PERF-300`)
5. `Summary Dashboard` (formula-driven counts, pass %, and category breakdown)

## 5. GitHub Actions Workflows
- `.github/workflows/mobile-tests.yml` — Android unit tests + debug APK build.
- `.github/workflows/website-tests.yml` — `SweatZoneWeb` Vitest + build + Playwright E2E.
- `.github/workflows/security-scan.yml` — Python SAST auditor + optional Trivy scan.
- `.github/workflows/performance-tests.yml` — Manual `workflow_dispatch` k6 load test.

## 6. Known Limitations
- Android instrumented tests (`connectedDebugAndroidTest`) require a connected device or emulator.
- Live API & k6 load tests require an active, authorized PHP/MySQL instance.
