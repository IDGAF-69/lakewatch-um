# Testing and Fieldwork

## Unit tests

The project has 11 JVM unit tests in `app/src/test`, run with
`./gradlew testDebugUnitTest`. They cover the parts where a silent bug
would corrupt results rather than just break a screen:

**HealthScoreTest (8 tests)** — the scoring formula and anomaly rule:

- pristine water scores 100;
- deductions stack and the score floors at 0;
- the AI-label deduction is capped at −15;
- band boundaries at 70 and 40;
- the anomaly rule, including its exact boundaries: a drop of exactly 20
  flags, a score of exactly 40 does not flag on its own, and a first
  observation with no previous score only flags if it lands in Poor.

**ExportAndSeedTest (3 tests)** — the summary report and database seeding:

- the summary report counts observations correctly and lists points
  worst-first;
- seeding the eight monitoring points is idempotent — running it again
  does not duplicate points or wipe observations;
- insert-ignore keeps the existing row, which is what seeding relies on
  after first launch so renames and history survive app updates.

## Manual / device testing

Beyond unit tests, the prototype was installed and exercised on a real
phone (APK v0.4-test): login, map markers changing colour after a
submission, recording an observation with photo, and the score updating
were all verified end to end. Two issues found this way are worth noting:

- Photo capture crashed once because of a camera permission declaration;
  fixing the declaration resolved it.
- The AI photo screening missed one clearly polluted photo. It uses a
  general-purpose image-labeling model, so misses and wrong labels are
  expected — that is why every AI label needs human confirmation before
  it affects the score.

Build note: use JDK 17 or 21 as the Gradle JDK. The bundled JBR 25 is not
compatible with Gradle 8.7 and the build fails with it.

## Fieldwork status and plan

Field data collection is not finished yet. The plan (see
`docs/field-observation-protocol.md`) is:

- 7 members in 2–3 teams, each team covering 2–3 of the eight points;
- each point visited at least twice on different days, ideally once in
  dry weather and once after rain;
- 30+ real observations in total, each with photo, GPS position and the
  four indicators, recorded from paths and bridges only — no entering
  the water or climbing railings;
- point coordinates recalibrated on site during the first visit,
  especially the Rimba Ilmu stream point.

Until that data is in, scores shown in demos come from test observations
and should not be read as the actual condition of the water bodies.

## Known limitations

- The health score is a simple, self-defined formula for prototype
  validation, not an official water-quality index.
- AI screening can miss pollution or suggest wrong labels; human
  confirmation is mandatory.
- Data stays on one device; multi-device sync is future work.
