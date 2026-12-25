# LakeWatch UM — Android Skeleton

WIA2007/WIX3004 Group Project (OCC 2, Group 7 "Team"). SDG 6.6 campus water-body
health monitoring: structured field observations, AI photo screening, health scores,
hotspot map, anomaly flags.

## Open and run
1. Open this folder in Android Studio (Giraffe or newer), let Gradle sync.
2. Run on an emulator or device (minSdk 26). The app seeds three placeholder
   monitoring points on first launch; replace them with the real fieldwork points
   and GPS coordinates in `data/Repository.kt` (`seedIfEmpty`).

## What is implemented in this skeleton
- Room database with the five designed tables (users, monitoring_points,
  observations, ai_labels, anomaly_flags), offline-first, stored on-device (no server sync in this prototype).
- Health-score formula + anomaly rule (`domain/HealthScore.kt`) with unit tests.
- Compose UI: real OpenStreetMap via osmdroid (score markers, tap for detail),
  ranked Points list, Point Detail with trend chart, Record flow (system-camera
  photo via FileProvider or gallery pick, GPS capture via
  FusedLocationProviderClient with nearest-point auto-selection, indicator chips,
  ML Kit on-device AI screening with confirm/reject chips and conflict prompt,
  live score preview, saves to Room incl. confirmed AI labels, auto anomaly flag), Profile with
  observation/anomaly counts. Bottom navigation + record FAB.
- Local login/register with role selection (SHA-256 hashed passwords, session
  persisted; demo account observer@um.edu.my / demo1234), anomaly triage
  (reviewed/actioned/dismissed), and Markdown summary-report export via the
  Android share sheet.

## TODO for the group (mapped to requirements)
- Module 3 evaluation: label the team's field photos, measure ML Kit screening
  precision/recall per category, and report failure examples honestly.
- FR4.2: map filter chips (water body / score band / date range).
- FR4.2: map filter chips; FR1.3: coordinator point management UI.
- Seed data: load the team's real field observations (30+ records) — do not
  present synthetic observations as field data.
- Sync: optional Firebase Firestore layer for multi-device demo; Room stays source of truth.

## AI usage note
This skeleton was drafted with AI assistance. Per the course AI policy (Level 2),
record tools, prompts and verification steps in the report's AI Usage Log appendix,
and make sure every member can explain and modify the code they present.
