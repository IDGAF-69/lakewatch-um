# LakeWatch UM: Citizen-Science Monitoring of Campus Water Bodies

**WIA2007/WIX3004 Mobile Application Development — Group Project Final Report**
**Group:** OCC 2, Group 7 "Team" · **SDG 6, Targets 6.6 (primary) and 6.b (secondary)**
**Members:** [TO FILL: names and matric numbers of all members]
**GitHub repository:** https://github.com/IDGAF-69/lakewatch-um

---

## 1. Introduction and Problem Context

Sustainable Development Goal 6 seeks to ensure the availability and sustainable management of water and sanitation for all. Target 6.6 calls for the protection and restoration of water-related ecosystems, including rivers, wetlands and lakes, while Target 6.b emphasises strengthening the participation of local communities in water management (United Nations, n.d.). These targets are usually discussed at national scale, yet the same challenge exists at campus scale. Universiti Malaya (UM) contains Tasik Varsiti and the Rimba Ilmu stream, and is crossed by urban rivers: Sungai Pantai flows through campus beside the lake, joined by its tributary Sungai Anak Air Batu, before both drain into Sungai Klang near Mid Valley. These water bodies support campus ecology, moderate the local microclimate and form part of the university's green identity. However, their condition is rarely observed systematically. Litter accumulation, algal growth, discoloured water and odour episodes are noticed only anecdotally, if at all. Without a shared, location-based record of where and when signs of degradation appear, problems are difficult to prioritise and improvement is difficult to demonstrate.

LakeWatch UM addresses this gap with a citizen-science monitoring application. Students and staff record structured observations at fixed monitoring points — a photograph, GPS location and simple visual indicators of water colour, floating litter, algae cover and odour. An on-device AI image classifier screens each photograph for litter and pollution signs. The system aggregates observations into a transparent water health score per point, displays hotspots on a map, tracks trends over time and flags anomalies for follow-up by the relevant campus unit. The project therefore serves Target 6.6 by creating the baseline record that makes degradation visible and restoration measurable, and Target 6.b by giving the UM community a low-barrier way to participate: one observation takes under a minute.

## 2. System Requirements

### 2.1 Findings from User Study

Our evidence base is deliberately observation-led. Rather than surveying opinions about a hypothetical app, the team established [TO FILL: number] fixed monitoring points at accessible lake and riverbank locations and recorded [TO FILL: number] structured observations across [TO FILL: number] field sessions, following a standard protocol of fixed-point photographs, visual indicator ratings, GPS coordinates and timestamps. [TO FILL: two or three sentences summarising what was actually found — for example, which points showed litter accumulation or algal growth, and any contrast between points near food outlets, drainage inlets and quieter banks. Insert Figure 1: map of monitoring points and representative field photographs.]

Three findings shaped the requirements. First, visible degradation is unevenly distributed: [TO FILL: brief evidence], so the app must compare points rather than report a single campus average. Second, conditions change visibly after rain [TO FILL: evidence if observed; otherwise delete], so repeat observations and trend views matter more than one-off reports. Third, recording must be fast and tolerant of weak lakeside connectivity, which motivated tap-to-select indicator chips and offline queuing. Published citizen-science practice likewise shows that simple visual indicators, consistently recorded, can support meaningful screening-level monitoring when their limits are stated honestly (e.g., Storey et al., 2016).

### 2.2 Functional Requirements

The system comprises six modules, each with three functional requirements.

**Module 1 — Account and Profile.** Users register and log in with email and password and select a role (observer or coordinator); users view their observation history and contribution count; coordinators create, edit and retire monitoring points.

**Module 2 — Observation Recording.** Observers record an observation with a photograph, automatically captured GPS coordinates and timestamp linked to the nearest monitoring point; observers rate water colour, floating litter, algae cover and odour using fixed categories; the system validates required fields and confirms receipt with an observation ID.

**Module 3 — AI-Assisted Photo Screening.** The system analyses the photograph on-device and suggests litter and pollution labels with confidence scores; it prompts the observer to confirm or correct labels that conflict with manual ratings; confirmed labels are stored and incorporated into the health score, with coordinator override after review.

**Module 4 — Monitoring Map.** Monitoring points appear as markers colour-coded by health-score band; users filter by water body, score band and date range; selecting a marker shows the latest photograph, indicators, score and history.

**Module 5 — Health Score and Trends.** The system computes a transparent 0–100 visual-indicator health score per point; it displays per-point score trends over time; it ranks points so the worst-condition locations are immediately visible.

**Module 6 — Anomaly Flags and Reporting.** The system flags a point when its score drops by at least 20 points between rounds or enters the poor band; coordinators review flags and mark them reviewed, actioned or dismissed; the system exports a shareable summary report for campus units.

### 2.3 Non-Functional Requirements

Two non-functional requirements were prioritised because they decide whether the app works in the field. **NFR1, field usability and performance:** recording an observation shall take under 60 seconds for a first-time user outdoors, and the monitoring map shall load within three seconds on a typical campus connection. Citizen-science participation collapses if recording is slow in bright sunlight by a lake. **NFR2, reliability with poor connectivity:** observations shall be stored locally on the device when offline, without data loss, and form state shall survive screen rotation and app restart; server synchronisation is future work, with summary export as the current sharing path. Lakeside signal is often weak, and a lost observation breaks the time series that makes trends meaningful.

## 3. Architecture and Design

LakeWatch UM is a single-activity Android application written in Kotlin with Jetpack Compose and Material 3. A bottom navigation bar provides four destinations — Map, Points, Trends and Profile — with a bottom-end floating action button for the core recording task; the button is hidden on the Record screen itself, where it would be redundant. The recording flow is three steps: photograph, indicator chips, then AI review and submission. [TO FILL: insert Figure 2, screenshots of the map, recording flow and point detail screens.]

The visual identity uses a deep teal primary colour associated with water and ecology, off-white backgrounds to reduce glare, and large touch targets of at least 48dp for outdoor use. Health-score bands (Good 70–100, Moderate 40–69, Poor below 40) always pair colour with a text label, so the map remains readable for colour-blind users and in sunlight. The health score starts at 100 and deducts points per indicator — for example, many litter items deduct 30, extensive algae 20, strong odour 20, and each AI-confirmed label 5 up to a cap of 15. The formula is displayed in the app itself, in a "How scoring works" dialog reachable from both the Map and Points screens; the score is explicitly labelled a visual-indicator index, not a laboratory water-quality measurement.

Data are stored offline-first in a Room (SQLite) database with five tables: users, monitoring_points, observations, ai_labels and anomaly_flags. Observations carry a storage-status field supporting NFR2; in this prototype they remain on the device until exported. The map uses OpenStreetMap tiles via osmdroid, avoiding API-key management. The AI component runs on-device: ML Kit Image Labeling suggests generic labels above a 0.30 confidence threshold, which a mapping layer translates into LakeWatch categories such as plastic_bottle, metal_can and foam. On-device inference keeps screening available offline and avoids sending photographs to a cloud service. Suggested labels are shown unconfirmed by default and only count towards the health score once the observer explicitly ticks them, so the AI assists rather than decides.

## 4. System Implementation

Development followed a modular structure mirroring the requirements: a data layer (Room entities, DAOs and repository), a domain layer (health-score computation, anomaly rule, location helper and photo classifier) and a Compose UI layer driven by a ViewModel exposing state flows. [TO FILL: describe the collaboration environment actually used — repository, branching or task board — and coding conventions agreed by the team.] Representative implementation highlights include the health-score function, whose deduction table is unit-tested; the offline-first store, in which observations are written locally to Room and only leave the device through the exported summary report; and the AI review screen, which surfaces label conflicts between the classifier and the observer's manual ratings. [TO FILL: insert two or three short code segments with UI screenshots, chosen by the members who wrote them.]

**AI usage statement.** Generative AI tools were used during development in accordance with the university's Level 2 policy. [TO FILL: list the tools actually used, the purposes — for example brainstorming topic options, drafting the requirements baseline, generating the initial code skeleton and refining report language — and what the team verified, tested and modified itself. The full AI Usage Log is attached as Appendix A.] The core design decisions — choice of SDG target, monitoring-point selection, indicator set, scoring weights and anomaly thresholds — were made and justified by the team, and every member can explain and modify the code they present.

## 5. Testing and Validation

Testing combined unit tests, functional walkthroughs and field validation. Unit tests cover the health-score deductions, band boundaries, the AI-label deduction cap, the anomaly rule including its exact boundaries (a drop of exactly 20 points, a score of exactly 40 versus 39, and first observations with no previous score), the summary-report export (open/total flag counts, worst-first ordering and points with no data), and the idempotence of first-launch seed data. Functional testing followed six acceptance criteria derived from the requirements: recording an observation in under a minute; AI labels returning with confidence and conflict prompts appearing; map markers, filtering and point details rendering from real field data; scores, trends and rankings computing correctly; anomaly flags triggering and exporting; and offline recording persisting on the device and appearing in the exported summary. [TO FILL: report actual results, including any failures found and fixed.]

For the AI component, the team labelled its field photographs and measured screening performance per category. [TO FILL: report precision and recall per label, the confidence threshold used, and at least one failure example with a photograph.] We expect a generic on-device model to be weakest exactly where the scene is cluttered; the confirm-or-reject step exists for this reason, and manual ratings remain authoritative. Non-functional verification measured the recording flow and map load on [TO FILL: device model]: [TO FILL: measured times against the 60-second and three-second targets]. Internal user testing with all seven members completing scripted tasks found [TO FILL: completion times, errors and the changes made in response].

## 6. Impact, Limitations and Future Work

The immediate impact of LakeWatch UM is a reusable baseline: [TO FILL: number] points and [TO FILL: number] observations that future cohorts can extend, plus an exportable summary that a campus unit could act on. Longer term, routine observation normalises community participation in water management (Target 6.b) and produces the trend evidence that restoration claims require (Target 6.6).

Limitations are significant and stated plainly. The health score reflects visible indicators only; it cannot detect dissolved pollutants, pathogens or heavy metals, and must never be presented as water-quality certification. Observation coverage is biased toward accessible banks and daytime hours. The AI screening uses a generic model whose categories only approximate litter and pollution signs. Authentication is a local prototype, unsuitable for real user data at scale. Location is captured only at recording time and photographs avoid identifiable people, but a production deployment would still need a formal privacy notice and data-retention policy. Future work includes a custom-trained litter classifier, scheduled repeat-observation reminders, integration with campus maintenance workflows, and seasonal analysis across wet and dry periods.

## 7. Team Roles and Contributions

[TO FILL: table of all members with role, modules owned, and concrete tasks completed. Every member must show a development contribution, not documentation alone. Attach evidence such as Git commit history or task-board exports as Appendix B.]

## 8. References

Storey, R. G., et al. (2016). *Citizen science and water quality monitoring.* [TO FILL: verify full citation before submission.]

United Nations. (n.d.). *Goal 6: Ensure availability and sustainable management of water and sanitation for all.* https://sdgs.un.org/goals/goal6

[TO FILL: add the sources actually cited for SDG targets, citizen-science monitoring practice, ML Kit and osmdroid documentation, in a consistent academic style.]

---

## Appendix A — AI Usage Log

[TO FILL using the Appendix 2(b) template: for each AI tool, the purpose, representative prompts, and how outputs were used, tested and modified. Declare the usage level honestly.]

## Appendix B — Contribution Evidence

[TO FILL: Git commit log summary and/or task-board report.]

---

*Drafting note for the group (delete before submission): body text is approximately 1,910 words excluding appendices and this note, leaving roughly 500 words of headroom for the [TO FILL] content within the 2,500-word limit. Format in 12-point Times New Roman, double spacing except tables, maximum 15 pages excluding appendices. Every [TO FILL] must be replaced with real field data, measured results and team information — do not submit placeholder or invented values.*
