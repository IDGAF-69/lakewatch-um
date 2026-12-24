# LakeWatch UM — UI Design & Database Structure

**Course:** WIA2007/WIX3004 Mobile Application Development, Semester 1, 2026/2027
**Group:** OCC 2, Group 7 "Team"
**Companion to:** Requirements Specification (FR/NFR IDs refer to that document)

> This document feeds Chapter 3 of the final report (Architecture and Design) and the video's Design & Usability segment. Screen names below are the names to use in code, screenshots and the video script, so everything stays consistent.

---

## 1. Design Principles

1. **Outdoor-first.** Observations happen in bright sunlight by a lake. Large touch targets (≥48dp), high-contrast text, minimal typing — indicator ratings are tap-to-select chips, never free text.
2. **One-minute flow.** The core task (record an observation) is three screens: photo → indicators → confirm. Everything else is secondary (NFR1).
3. **Score transparency.** The health score is always shown with its band (Good / Moderate / Poor) and a one-tap explanation of how it was computed — no black box (FR5.1).
4. **Colour + label, never colour alone.** Score bands pair colour with text labels and icons, so the map remains readable for colour-blind users and in sunlight.
5. **Offline-visible.** Sync state (synced / queued) is shown on every observation, so users trust that offline records are safe (NFR2).

## 2. Visual Identity

| Element | Specification | Rationale |
|---|---|---|
| Primary colour | Deep teal `#0E6E6B` | Water/ecology association; strong contrast on white for outdoor readability |
| Secondary colour | Fresh aqua `#2FA8A0` | Highlights, selected states, chart lines |
| Accent (alerts) | Amber `#E8A33D` for moderate, red `#D64541` for poor/anomaly | Conventional severity coding, always paired with labels |
| Good band | Green `#3E9B4F` | Score ≥ 70 |
| Background | Off-white `#F7FAF9`; cards white with 16dp corner radius | Reduces glare vs pure white; card layout matches Material 3 |
| Typography | Material 3 default (Roboto): Headline 24sp bold, Title 18sp, Body 16sp, Caption 13sp | Large body size for outdoor use; no custom font risk |
| Iconography | Material Symbols, filled style for primary actions | Familiar, consistent, free |

Score bands: **Good 70–100** (green), **Moderate 40–69** (amber), **Poor 0–39** (red).

## 3. Navigation Structure

Bottom navigation bar with four destinations, plus a centre floating action button (FAB) for the core task:

```
┌─────────────────────────────────────────────┐
│  [Map]   [Points]   (＋ Record)   [Trends]  [Profile] │
└─────────────────────────────────────────────┘
```

- **Map** (home): monitoring points colour-coded by score; tap marker → Point Detail.
- **Points**: ranked list of monitoring points, worst first (FR5.3); filter chips by water body.
- **＋ Record** (FAB): starts the three-screen observation flow from anywhere.
- **Trends**: per-point score charts and campus overview statistics.
- **Profile**: account, my observations, sync queue, coordinator tools (anomaly list, export) if role = coordinator.

## 4. Screen Inventory

| # | Screen | Purpose | Key elements | FR |
|---|---|---|---|---|
| S1 | Login / Register | Authentication, role selection | Email, password, role toggle (Observer/Coordinator), guest entry | FR1.1 |
| S2 | Map (home) | Overview of all points | Map with score-coloured markers + labels, filter chips (water body, band, date), legend, FAB | FR4.1, FR4.2 |
| S3 | Point Detail | One point in depth | Latest photo, current score + band, indicator summary, observation history list, trend sparkline, "Record here" button | FR4.3, FR5.2 |
| S4 | Points List | Ranked comparison | Cards sorted worst-first: name, water body, score chip, last observed date, thumbnail | FR5.3 |
| S5 | Record — Photo | Capture evidence | Camera view / gallery picker, GPS + nearest point auto-detected and shown, retake button | FR2.1 |
| S6 | Record — Indicators | Structured ratings | Chip groups: water colour (4), litter (3), algae (3), odour (3); wildlife optional text; notes optional | FR2.2 |
| S7 | Record — AI Review & Confirm | AI labels + submission | Photo with AI label chips + confidence, conflict prompt if AI vs manual disagree, summary, Submit button, offline notice if queued | FR2.3, FR3.1, FR3.2 |
| S8 | Trends | Change over time | Point selector, line chart of score vs date, observation dots tappable, campus average line | FR5.2 |
| S9 | Anomaly List (coordinator) | Triage flags | Flagged points with score drop, date, status actions (Reviewed / Actioned / Dismissed + note) | FR6.1, FR6.2 |
| S10 | Report Export (coordinator) | Shareable summary | Preview of summary (points, scores, trends, anomalies, photos), Export/Share button | FR6.3 |
| S11 | Profile / My Observations | Account & sync state | User info, contribution count, my observations with sync badges, queued items, logout | FR1.2, NFR2 |
| S12 | Score Explainer (dialog) | Transparency | Formula breakdown for the selected point: each indicator's contribution | FR5.1 |

### Core flow (record an observation, target < 60 seconds)

```
FAB (＋) → S5 Photo (auto GPS + nearest point) → S6 Indicators (4 chip groups)
        → S7 AI Review (confirm labels) → Submit → success toast + marker updates on S2
```

## 5. Health Score Formula (FR5.1)

Start at 100, deduct per latest observation at the point (recency-weighted: observations older than 14 days contribute at half weight to the point score; the point score is the weighted mean of its observations from the last 30 days):

| Indicator | Values → deduction |
|---|---|
| Water colour | clear 0 · greenish −10 · brown −20 · grey −25 |
| Floating litter | none 0 · few items −15 · many items −30 |
| Algae cover | none 0 · patches −10 · extensive −20 |
| Odour | none 0 · mild −10 · strong −20 |
| AI-confirmed litter/pollution labels | each confirmed label −5, capped at −15 |

Floor at 0. The formula is shown verbatim in the Score Explainer (S12) and the report, and is labelled a **visual-indicator index, not a laboratory water-quality measurement**.

**Anomaly rule (FR6.1):** flag when a point's score drops ≥ 20 points between consecutive observation rounds, or enters the Poor band (< 40).

## 6. Database Structure

Recommended stack for the prototype: **Room (SQLite) on-device** as the source of truth for offline-first behaviour (NFR2), with an optional sync layer (e.g., Firebase Firestore) if the group wants multi-device sharing for the demo. The schema below is identical either way; sync fields are marked †.

### 6.1 Tables

**users**
| Column | Type | Notes |
|---|---|---|
| user_id | TEXT PK | UUID |
| email | TEXT UNIQUE | |
| display_name | TEXT | |
| role | TEXT | `observer` / `coordinator` |
| created_at | INTEGER | epoch ms |

**monitoring_points**
| Column | Type | Notes |
|---|---|---|
| point_id | TEXT PK | UUID |
| name | TEXT | e.g. "Lake A — North Bank" |
| water_body | TEXT | e.g. "Campus Lake", "Sungai Pantai" |
| description | TEXT | surroundings, access notes |
| latitude / longitude | REAL | fixed point coordinates |
| is_active | INTEGER | 1/0, retired points kept for history (FR1.3) |
| created_by | TEXT FK → users | coordinator |
| created_at | INTEGER | |

**observations**
| Column | Type | Notes |
|---|---|---|
| observation_id | TEXT PK | UUID, shown to user on confirmation (FR2.3) |
| point_id | TEXT FK → monitoring_points | nearest point, user-confirmable |
| user_id | TEXT FK → users | observer |
| photo_uri | TEXT | local file path † / remote URL after sync |
| latitude / longitude | REAL | captured at recording |
| water_colour | TEXT | `clear`/`greenish`/`brown`/`grey` |
| litter_level | TEXT | `none`/`few`/`many` |
| algae_level | TEXT | `none`/`patches`/`extensive` |
| odour_level | TEXT | `none`/`mild`/`strong` |
| wildlife_notes | TEXT NULL | optional |
| notes | TEXT NULL | optional |
| health_score | INTEGER | computed at submission (Section 5), stored for trend queries |
| sync_status † | TEXT | `synced`/`queued`/`failed` |
| created_at | INTEGER | observation time |
| updated_at † | INTEGER | last sync/modification |

**ai_labels**
| Column | Type | Notes |
|---|---|---|
| label_id | TEXT PK | UUID |
| observation_id | TEXT FK → observations | |
| label | TEXT | e.g. `plastic_bottle`, `foam`, `discolouration` |
| confidence | REAL | 0.0–1.0 from the classifier |
| status | TEXT | `suggested`/`confirmed`/`corrected`/`overridden` (FR3.2, FR3.3) |

**anomaly_flags**
| Column | Type | Notes |
|---|---|---|
| flag_id | TEXT PK | UUID |
| point_id | TEXT FK → monitoring_points | |
| triggered_by | TEXT FK → observations | observation that caused the drop |
| previous_score / new_score | INTEGER | evidence for the flag |
| status | TEXT | `open`/`reviewed`/`actioned`/`dismissed` |
| coordinator_note | TEXT NULL | |
| created_at / resolved_at | INTEGER | |

### 6.2 Relationships

```
users 1───∞ observations ∞───1 monitoring_points
observations 1───∞ ai_labels
monitoring_points 1───∞ anomaly_flags
users (coordinator) 1───∞ monitoring_points (created_by)
```

### 6.3 Key queries the app must support

- Latest score per point for map markers: group observations by point, recency-weighted mean of `health_score` (last 30 days).
- Ranked points list: order points by current score ascending (FR5.3).
- Trend chart: `health_score` vs `created_at` for one point (FR5.2).
- Sync queue: observations where `sync_status = 'queued'`, oldest first (NFR2).
- Anomaly check on insert: compare new point score with previous; insert into `anomaly_flags` if rule in Section 5 fires (FR6.1).

### 6.4 Seed data

The team's field observations (6–8 points, 30+ observations with photos) are loaded as seed data so the demo map, trends and rankings are populated with real campus data from first launch. Seed records are marked with the recording member's user_id — no synthetic observations are presented as field data.

## 7. AI Integration Architecture (Module 3)

```
Photo (S5) → on-device classifier (ML Kit Image Labeling / TFLite model)
           → labels + confidence → S7 review screen
           → user confirms/corrects → stored in ai_labels (status tracked)
           → confirmed labels feed health score (−5 each, cap −15)
```

- On-device inference keeps the flow working offline (NFR2) and avoids API keys in the repository.
- Accuracy is evaluated on the team's labelled field photos; precision/recall per label reported in the report's Testing chapter, with failure examples shown honestly.
- The classifier assists; it never silently overrides the observer (FR3.2) or the coordinator (FR3.3).

## 8. Accessibility & Usability Notes (for the video's Design segment)

- Touch targets ≥ 48dp; indicator chips are full-width rows on small screens.
- Score bands always show text labels ("Poor · 32") beside colour.
- All icon-only buttons carry content descriptions for TalkBack.
- Outdoor contrast: body text #14312F on #F7FAF9 exceeds WCAG AA; severity colours are darkened variants for text use.
- Language: English UI (course medium), with indicator labels kept short for international students and staff.
