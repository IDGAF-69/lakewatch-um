LakeWatch UM — Architecture Overview
LakeWatch UM is an offline-first Android app for recording the condition of
campus water bodies at Universiti Malaya. It is written in Kotlin with
Jetpack Compose (Material 3).
Layers
The code follows a simple three-layer structure under
app/src/main/java/my/edu/um/lakewatch/:
Layer
Package
Responsibility
UI
ui/
Compose screens (Screens.kt), theme (Theme.kt) and LakeWatchViewModel, which holds screen state and exposes data to the UI as flows.
Domain
domain/
Pure logic with no Android UI dependency: HealthScore (0–100 score formula and anomaly rule), PhotoClassifier (ML Kit label mapping) and LocationHelper (GPS access).
Data
data/
Room database (LakeWatchDatabase), entities (Entities.kt), DAOs (Daos.kt) and Repository, the single entry point the ViewModel uses for reads and writes.
MainActivity only sets up the Compose content and navigation; all business
rules live in the domain and data layers, so they can be unit-tested without
an emulator.
Database
Data is stored on the device with Room (SQLite). There are five tables:
Table
Contents
users
Registered observers and coordinators (email, password hash, role).
monitoring_points
The eight fixed monitoring points with name, water body and coordinates.
observations
One row per visit: point, observer, timestamp, photo path, GPS position, the four indicator ratings (water colour, litter, algae, odour), wildlife, notes and the computed health score.
ai_labels
ML Kit labels suggested for an observation photo, with confidence and whether the observer confirmed each label.
anomaly_flags
Warning flags raised automatically when a score drops sharply or falls into the poor band, plus their review status.
Observations reference their point and observer; AI labels and anomaly flags
reference the observation that produced them. Because everything is stored
locally first, recording works in airplane mode and survives an app restart.
External components
•
Map — OpenStreetMap tiles through osmdroid, so no API key is needed.
Markers are colour-coded by the latest health score of each point.
•
Location — Google Play services fused location provider, used to
attach a GPS position and to auto-select the nearest monitoring point.
•
AI screening — ML Kit on-device image labeling. Suggested litter and
pollution labels are shown with a confidence score; the observer confirms
or rejects each one, and a confirmed litter label updates the litter
rating and the score. Photos never leave the device.
Data flow
1,The observer records an observation on the Record screen (photo, GPS,
four indicator ratings).
2.PhotoClassifier suggests labels; confirmed labels feed into
HealthScore, which computes the 0–100 score.
3.The ViewModel asks Repository to save the observation, its labels and,
if the anomaly rule triggers, a warning flag — in one database write.
4.Map, Points, Trends and Profile screens observe Room flows through the
ViewModel, so markers, rankings and charts update immediately after a
submission.
5.Export builds a Markdown summary (points worst-first, open flags, recent
observations) and shares it through the Android share sheet.
