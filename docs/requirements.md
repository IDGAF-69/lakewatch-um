# LakeWatch UM — Requirements Specification

**Course:** WIA2007/WIX3004 Mobile Application Development, Semester 1, 2026/2027
**Group:** OCC 2, Group 7 "Team"
**SDG:** Goal 6 (Clean Water and Sanitation) — primary Target 6.6, secondary Target 6.b
**Deliverables:** Video Recorded Presentation (10%, due 3 Jan 2027, 12:00 noon) · Final Report (10%, due 10 Jan 2027, 12:00 noon)

> This document is the working requirements baseline for the group. Chapter 2 of the final report (System Requirements) is drawn directly from Sections 3–5 below; the video demonstration script follows the module order in Section 4. Evidence for the user-study and stakeholder-validation criteria comes from the team's own field observations and published sources (Section 3), not from a questionnaire.

---

## 1. Problem Context

Universiti Malaya's campus contains Tasik Varsiti (Varsity Lake) and the Rimba Ilmu stream, and is crossed and bordered by urban rivers — Sungai Pantai flows through campus beside the lake, its tributary Sungai Anak Air Batu joins it near the Faculty of Law, and both eventually drain into Sungai Klang near Mid Valley. These water bodies support campus ecology, moderate the local microclimate and form part of the university's green identity, yet their condition is rarely observed systematically. Litter accumulation, algal growth, discoloured water and odour episodes are noticed only anecdotally, if at all; there is no shared, location-based record of where and when signs of degradation appear, so problems are hard to prioritise and improvement is hard to demonstrate.

**LakeWatch UM** is a citizen-science monitoring app for UM's water bodies. Team members and volunteers record structured observations at fixed monitoring points — a photo, GPS location, and simple visual indicators (water colour, floating litter, algae cover, odour, visible wildlife). An AI image classifier screens each photo for litter and pollution signs. The system aggregates observations into a per-point **water health score**, maps hotspots, tracks trends over time, and flags anomalies for follow-up by the relevant campus unit.

**Alignment with SDG Target 6.6** (protect and restore water-related ecosystems, including rivers, wetlands and lakes): systematic observation is the prerequisite for protection — the app creates the baseline record that makes degradation visible and restoration measurable. **Target 6.b** (support and strengthen the participation of local communities in improving water management): the app is designed for community participation, with a low-barrier observation flow any student can complete in under a minute.

## 2. Stakeholders and Users

| Stakeholder | Interest / role in the system |
|---|---|
| Student / staff volunteers (observers) | Record observations quickly; see the condition of water bodies they pass daily |
| Sustainability Centre / campus sustainability units | Trend data and hotspot evidence for planning clean-ups and reporting |
| JPPHB (Department of Development & Estate Maintenance) | Location-accurate anomaly flags (litter build-up, discolouration) for follow-up |
| Residential college / faculty communities near water bodies | Awareness of the condition of "their" lake or river stretch |
| Researchers / future student cohorts | A reusable baseline dataset for longitudinal comparison |

User roles in the app: **Observer** (record and view observations), **Coordinator** (manage monitoring points, review flagged anomalies, export reports), **Guest viewer** (view map and scores).

## 3. Evidence Plan — Field Observation Instead of a Questionnaire

The assessment rubric expects user-study findings and stakeholder validation. For this project the evidence base is deliberately field-based:

1. **Structured field observation (primary evidence).** The team establishes 6–8 fixed monitoring points (campus lake areas and accessible river stretches) and records observations at each point on at least two occasions using the protocol in the companion field-observation sheet: standardised photos, visual indicator ratings, GPS and timestamp. This yields a real baseline dataset (target: 30+ observation records with photos) that seeds the app's map, scores and demo.
2. **Published sources (secondary evidence).** Visual-indicator selection and health-score design are grounded in published citizen-science water-monitoring practice and SDG 6.6 indicator literature, cited in the report.
3. **Internal user testing (validation).** All seven group members plus, if available, a few peers complete scripted tasks (record an observation, find a hotspot, interpret a score) on the near-final build; completion time, errors and comments are logged honestly as internal testing.

This is presented transparently in the report as an observation-led study. It does not claim survey data that was not collected.

## 4. Functional Requirements

Six modules, three requirements each (18 total). IDs are used for traceability in testing and in the video demonstration.

### Module 1 — Account and Profile
- **FR1.1** The system shall allow users to register and log in with an email address and password, and to select a role (observer or coordinator).
- **FR1.2** The system shall allow users to view their own observation history and contribution count.
- **FR1.3** The system shall allow coordinators to create, edit and retire fixed monitoring points with name, description and coordinates.

### Module 2 — Observation Recording
- **FR2.1** The system shall allow observers to record an observation consisting of a photo, automatically captured GPS coordinates and timestamp, linked to the nearest monitoring point.
- **FR2.2** The system shall allow observers to rate visual indicators: water colour (clear / greenish / brown / grey), floating litter (none / few items / many items), algae cover (none / patches / extensive), odour (none / mild / strong), and optional wildlife sightings.
- **FR2.3** The system shall validate that required fields are complete before submission and confirm receipt with an observation ID.

### Module 3 — AI-Assisted Photo Screening
- **FR3.1** The system shall analyse the observation photo and suggest labels for visible litter and pollution signs (e.g., plastic items, foam, discolouration) with confidence scores.
- **FR3.2** The system shall prompt the observer to confirm or correct AI labels that conflict with the manually entered indicator ratings.
- **FR3.3** The system shall store confirmed labels with the observation and incorporate them into the point's health score, while allowing coordinators to override labels after review.

### Module 4 — Monitoring Map
- **FR4.1** The system shall display monitoring points and recent observations as map markers colour-coded by current health score (good / moderate / poor).
- **FR4.2** The system shall allow filtering by water body, score band and observation date range.
- **FR4.3** The system shall show point details on selection: latest photo, indicator ratings, health score and observation history.

### Module 5 — Health Score and Trends
- **FR5.1** The system shall compute a transparent 0–100 water health score per monitoring point from indicator ratings and confirmed AI labels, with the scoring formula documented in the app and report.
- **FR5.2** The system shall display score trends per point over time as charts, with individual observations inspectable.
- **FR5.3** The system shall compare points in a ranked list so the worst-condition locations are immediately visible.

### Module 6 — Anomaly Flags and Reporting
- **FR6.1** The system shall automatically flag a point when its score drops by more than a configurable threshold or falls into the poor band.
- **FR6.2** The system shall present coordinators with a flagged-anomaly list and allow marking each as reviewed, actioned or dismissed with a note.
- **FR6.3** The system shall export a summary report (points, scores, trends, flagged anomalies, representative photos) in a shareable format for campus units.

## 5. Non-Functional Requirements

- **NFR1 — Field usability and performance.** Recording an observation (photo to confirmed submission) shall take under 60 seconds for a first-time user in outdoor conditions, and the monitoring map shall load within 3 seconds on a typical campus 4G/Wi-Fi connection. *Justification:* citizen-science participation collapses if recording is slow or fiddly in bright sunlight by a lake. *Verification:* timed task tests with all group members outdoors; map load timing on a mid-range Android device; results shown in the video's NFR segment.
- **NFR2 — Reliability with poor connectivity.** Observations shall be queued locally when offline and synchronised automatically when connectivity returns, without data loss; drafts shall survive app restart. *Justification:* lake and riverbank locations often have weak signal, and a lost observation breaks the time series. *Verification:* airplane-mode recording test, restart-recovery test, sync confirmation check.

Privacy is handled as a design constraint: location is captured only when recording an observation, never tracked continuously; photos are of water and banks, and observers are prompted to avoid photographing people.

## 6. Constraints and Assumptions

- **Platform:** Android (Kotlin), consistent with course content; suggested minimum API 26+.
- **Data:** observations stored in a cloud/local database chosen by the group, schema documented in the report; the seed dataset is the team's own field observations (Section 3).
- **AI component:** on-device or cloud image classification for litter/pollution signs; accuracy must be reported on the team's labelled field photos, with manual confirmation as the fallback (FR3.2). The health score is a visual-indicator index, **not** a laboratory water-quality measurement, and is labelled as such in the app and report.
- **Scope guardrails:** no chemical testing, no integration with official UM systems, no continuous tracking, no public ranking of individuals.
- **Assumptions:** monitoring points are safely and legally accessible from paths/banks; observers do not enter the water; repeat visits are feasible within the project window.

## 7. Traceability to Assessment Criteria

| Requirement area | Video rubric | Report rubric |
|---|---|---|
| Problem context & SDG alignment (§1) | Project Overview (10) | Introduction & Problem Context (10) |
| Field observation evidence (§3) | Stakeholder Validation (10) | User Study Findings (10) |
| FR Modules 1–6 (§4) | System Demonstration (30) | Functional Requirements (15) |
| NFR1–NFR2 (§5) | Verification of NFRs (10) | Non-Functional Requirements (5) |
| AI module (Module 3) | Technical Implementation (10) | System Implementation (20, incl. AI) |
| Anomaly reporting (FR6.3) | Closing Summary (10) | Impact, Limitations & Future Work (5) |

## 8. Acceptance Criteria (definition of done for the video)

1. An observer can register, record a complete observation with photo and GPS at a monitoring point in under 60 seconds (FR1.1, FR2.1–FR2.3).
2. AI screening returns litter/pollution labels with confidence for the demo photos, and the confirm/correct prompt appears on conflict (FR3.1–FR3.2).
3. The map shows all monitoring points colour-coded by health score, with filtering and point details working on the real field dataset (FR4.1–FR4.3).
4. Health scores, per-point trend charts and the ranked comparison list render from the seed observations, with the formula explainable on screen (FR5.1–FR5.3).
5. A seeded score drop triggers an anomaly flag; a coordinator reviews it and exports the summary report (FR6.1–FR6.3).
6. Offline recording queues and syncs on reconnection; observation-flow and map-load timings are measured and shown (NFR1–NFR2).
