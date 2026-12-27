LakeWatch UM
WIA2007 / WIX3004 Mobile Application Development — Group Project
OCC 2 · Group 7 "Team" · Universiti Malaya

About the project
Universiti Malaya has several water bodies on and around campus — Tasik
Varsiti, Sungai Anak Air Batu, the Rimba Ilmu stream and Sungai Pantai — but
there is no simple, regular way for students to record their condition.
Problems such as litter, algae growth and murky water are noticed late, and
observations are scattered across chat groups and personal photos.

LakeWatch UM is an Android prototype that turns casual observation into
structured records. A student observer visits a monitoring point, takes a
photo, confirms a few simple indicators, and the app calculates a 0–100
health score. Scores are shown on a colour-coded map, tracked over time, and
unusual drops raise a warning flag for follow-up. A summary report can be
exported and shared with the people who manage the campus environment.

The project supports SDG 6 — Clean Water and Sanitation, mainly target
6.6 (protect and restore water-related ecosystems), with target 6.b
(community participation in water management) as a secondary focus.

Key features
Hotspot map — eight monitoring points on the verified water bodies in
and around UM (Tasik Varsiti ×3, Sungai Anak Air Batu, Rimba Ilmu stream,
Sungai Pantai ×2, and one off-campus downstream point on Sungai Klang near
Abdullah Hukum), shown on a real OpenStreetMap map with markers colour-coded
by health-score band.
Structured recording — photo (camera or gallery), GPS location,
nearest-point auto-selection, and simple indicator chips (litter, water
clarity, algae, odour, wildlife, notes), with a live score preview before
saving.
AI photo screening — on-device ML Kit image labeling suggests litter /
pollution categories from the photo. Suggestions start unconfirmed; the
observer must confirm each label before it affects the score.
Health score — a transparent 0–100 formula combining the indicators,
explained inside the app through the "How scoring works" dialog, with unit
tests covering the scoring and anomaly rules.
Trends and warning flags — per-point score history chart; a sharp drop
raises a flag (at most one open flag per point) that a coordinator can mark
as reviewed, actioned or dismissed.
Report export — one-tap Markdown summary report (point rankings, open
flags, recent observations) shared through the Android share sheet.
Offline-first — all data is stored on the device in a Room database
(users, monitoring points, observations, AI labels, anomaly flags), so the
app works at the water's edge without a connection.
Screenshots
Map	Record & AI screening	Point detail	Trends
screenshot to be added	screenshot to be added	screenshot to be added	screenshot to be added
How to run
Requirements:

Android Studio (Giraffe or newer) with JDK 17 or 21 set as the Gradle
JDK (the bundled JBR 25 is not compatible with Gradle 8.7).
An emulator or Android device running Android 8.0 (API 26) or above.
Steps:

Clone this repository and open the folder in Android Studio.
Let Gradle sync finish. The Gradle wrapper scripts and properties
(Gradle 8.7) are in the repo; the binary gradle-wrapper.jar is not —
Android Studio generates it on first open, or run gradle wrapper once
with a local Gradle install.
Run the app. On first launch it seeds the eight monitoring points listed
above (coordinates from OpenStreetMap, to be recalibrated on site during
fieldwork).
Demo account:

Email: observer@um.edu.my
Password: demo1234
You can also register a new local account on the login screen. Accounts and
observations are stored only on the device; there is no cloud sync in this
prototype, and the exported summary report is the sharing path.

Documentation
docs/requirements.md — functional and non-functional requirements
docs/ui-and-database-design.md — screen and database design
docs/field-observation-protocol.md — how field observations are collected
docs/architecture.md — system architecture overview
Known limitations
The health score is a simple, self-defined formula for prototype
validation, not an official water-quality index.
AI screening uses a general-purpose image-labeling model, so it can miss
pollution or suggest wrong labels — that is why every label needs human
confirmation.
Data stays on one device; multi-device sync is future work.
AI usage note
This prototype was drafted with AI assistance. Per the course AI policy
(Level 2), tools, prompts and verification steps are recorded in the report's
AI Usage Log appendix, and every member can explain and modify the part they
present.
