# LakeWatch UM — Android App

WIA2007/WIX3004 Group Project (OCC 2, Group 7 "Team"). SDG 6.6 campus water-body
health monitoring: structured field observations, AI photo screening, health scores,
hotspot map, anomaly flags.

## Open and run
1. Open this folder in Android Studio (Giraffe or newer), let Gradle sync.
2. Run on an emulator or device (minSdk 26). On first launch the app seeds eight
   monitoring points on the verified water bodies in and around UM — Tasik
   Varsiti (North Bank, South Outlet, West Bank), Sungai Anak Air Batu
   (Bridge), the Rimba Ilmu stream, Sungai Pantai (Campus Reach and Jalan
   Pantai Baharu Bridge), and one off-campus downstream point on Sungai Klang
   near Abdullah Hukum. Coordinates come from OpenStreetMap, published sampling
   locations and place records; recalibrate them on site during fieldwork
   (`data/Repository.kt`, `seedIfEmpty`).
3. Gradle wrapper: `gradle/wrapper/gradle-wrapper.properties` (Gradle 8.7),
   `gradlew` and `gradlew.bat` are in the repo, but the binary
   `gradle/wrapper/gradle-wrapper.jar` is not. Opening the project in Android
   Studio generates it, or run `gradle wrapper` once with a local Gradle install
   to create it.

## What is implemented
- Room database with the five designed tables (users, monitoring_points,
  observations, ai_labels, anomaly_flags). Offline-first: observations are
  stored on this device ("stored on device"), with no cloud sync in this
  prototype; the summary report export is the sharing path.
- Health-score formula + anomaly rule (`domain/HealthScore.kt`) with unit tests,
  including `isAnomaly` boundary cases. The formula is shown in the app via the
  "How scoring works" dialog on the Map and Points screens.
- Compose UI with bottom navigation (Map / Points / Trends / Profile) and a
  bottom-end record FAB, hidden on the Record screen itself:
  - **Map**: real OpenStreetMap via osmdroid, small markers colour-coded by
    health-score band with a legend; tap a marker for point detail.
  - **Points**: ranked list with score-band filter chips.
  - **Point detail**: latest photo, latest indicators/score, and observation
    history.
  - **Trends**: per-point score chart with a point selector and axis labels.
  - **Record**: system-camera photo via FileProvider (saved to the app's
    `filesDir`) or gallery pick, GPS capture via FusedLocationProviderClient
    with a timeout message if no fix arrives (point coordinates are used as
    fallback) and nearest-point auto-selection, indicator chips, optional
    wildlife and notes fields, live score preview, saves to Room.
  - **AI screening**: ML Kit on-device image labeling with a 0.30 confidence
    threshold, mapped to LakeWatch litter/pollution categories. Suggested
    labels start **unconfirmed** — the observer must tick each label to confirm
    it before it is stored and counted in the score; a conflict prompt appears
    when confirmed labels disagree with the manual litter rating.
  - **Profile**: observation/anomaly counts and history.
- Local login/register with role selection (SHA-256 hashed passwords, session
  persisted; demo account observer@um.edu.my / demo1234).
- Anomaly flags with de-duplication (at most one open flag per point),
  coordinator triage (reviewed/actioned/dismissed), and Markdown
  summary-report export via the Android share sheet.

## TODO for the group (mapped to requirements)
- Module 3 evaluation: label the team's field photos, measure ML Kit screening
  precision/recall per category, and report failure examples honestly.
- FR1.3: coordinator point management UI (create/edit/retire monitoring points).
- Field data: recalibrate the seed points on site and load the team's real
  field observations (30+ records) — do not present synthetic observations as
  field data.
- Sync: optional Firebase Firestore layer for multi-device demo; Room stays source of truth.

## AI usage note
This prototype was drafted with AI assistance. Per the course AI policy (Level 2),
record tools, prompts and verification steps in the report's AI Usage Log appendix,
and make sure every member can explain and modify the code they present.
