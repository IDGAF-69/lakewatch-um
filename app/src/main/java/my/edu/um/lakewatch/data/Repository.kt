package my.edu.um.lakewatch.data

import my.edu.um.lakewatch.domain.HealthScore
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class LakeWatchRepository(private val dao: LakeWatchDao,
                          private val prefs: android.content.SharedPreferences? = null) {
    val points = dao.observePoints()
    val observations = dao.observeObservations()
    val openFlags = dao.observeOpenFlags()
    val allFlags = dao.observeAllFlags()

    fun observationsForPoint(pointId: String) = dao.observeObservationsForPoint(pointId)

    suspend fun seedIfEmpty() {
        val now = System.currentTimeMillis()
        if (dao.pointCount() == 0) {
            dao.insertUser(UserEntity("demo-observer", "observer@um.edu.my", "Demo Observer", "coordinator", hash("demo1234"), now))
        }
        // Eight seed points on the verified water bodies in and around UM:
        // Tasik Varsiti (campus lake), Sungai Anak Air Batu and Sungai Pantai
        // (rivers through/beside campus), the Rimba Ilmu stream, and one
        // off-campus downstream point on Sungai Klang near Abdullah Hukum,
        // where Sungai Pantai eventually joins it. Coordinates from
        // OpenStreetMap / published sampling locations / place records;
        // recalibrate each point on site during fieldwork. One-time upsert
        // when the seed version changes (so old installs pick up new points
        // without losing observations), then IGNORE so renames/deactivation/
        // createdAt are never overwritten.
        val seedPoints = listOf(
            MonitoringPointEntity("lake-a-north", "Tasik Varsiti — North Bank", "Tasik Varsiti", "Path-side bank", 3.11945, 101.65780, true, "demo-observer", now),
            MonitoringPointEntity("lake-a-south", "Tasik Varsiti — South Outlet", "Tasik Varsiti", "Outlet near walkway", 3.11875, 101.65860, true, "demo-observer", now),
            MonitoringPointEntity("lake-a-west", "Tasik Varsiti — West Bank", "Tasik Varsiti", "Varsity Lake Park shore", 3.11940, 101.65685, true, "demo-observer", now),
            MonitoringPointEntity("sungai-pantai-bridge", "Sungai Anak Air Batu — Bridge", "Sungai Anak Air Batu", "Viewed from bridge/path only", 3.11990, 101.65520, true, "demo-observer", now),
            MonitoringPointEntity("rimba-ilmu-stream", "Rimba Ilmu Stream — Botanic Garden", "Rimba Ilmu Stream", "Natural stream in Rimba Ilmu; recalibrate on site", 3.13075, 101.65814, true, "demo-observer", now),
            MonitoringPointEntity("sungai-pantai-campus", "Sungai Pantai — Campus Reach", "Sungai Pantai", "Concrete channel beside Tasik Varsiti; bank/path only", 3.11824, 101.66359, true, "demo-observer", now),
            MonitoringPointEntity("sungai-pantai-jalan-bridge", "Sungai Pantai — Jalan Pantai Baharu Bridge", "Sungai Pantai", "Viewed from bridge only", 3.11762, 101.66388, true, "demo-observer", now),
            MonitoringPointEntity("sungai-klang-abdullah-hukum", "Sungai Klang — Abdullah Hukum (off-campus)", "Sungai Klang", "Off-campus downstream point near Abdullah Hukum bridge", 3.11780, 101.67030, true, "demo-observer", now)
        )
        if ((prefs?.getInt("seed_version", 0) ?: 0) < SEED_VERSION) {
            dao.insertPoints(seedPoints)
            prefs?.edit()?.putInt("seed_version", SEED_VERSION)?.apply()
        } else {
            dao.insertPointsIgnore(seedPoints)
        }
    }

    companion object { const val SEED_VERSION = 3 }

    suspend fun recordObservation(
        userId: String,
        point: MonitoringPointEntity, photoUri: String?,
        latitude: Double = point.latitude, longitude: Double = point.longitude,
        waterColour: String, litterLevel: String, algaeLevel: String, odourLevel: String,
        confirmedAiLabels: List<Pair<String, Float>> = emptyList(), previousPointScore: Int?,
        wildlifeNotes: String? = null, notes: String? = null
    ): ObservationEntity {
        val now = System.currentTimeMillis()
        val score = HealthScore.compute(waterColour, litterLevel, algaeLevel, odourLevel, confirmedAiLabels.size)
        val observation = ObservationEntity(
            observationId = UUID.randomUUID().toString(),
            pointId = point.pointId, userId = userId, photoUri = photoUri,
            latitude = latitude, longitude = longitude,
            waterColour = waterColour, litterLevel = litterLevel,
            algaeLevel = algaeLevel, odourLevel = odourLevel,
            wildlifeNotes = wildlifeNotes?.trim()?.ifBlank { null },
            notes = notes?.trim()?.ifBlank { null }, healthScore = score,
            syncStatus = "stored", createdAt = now, updatedAt = now
        )
        dao.insertObservation(observation)
        if (confirmedAiLabels.isNotEmpty()) {
            dao.insertAiLabels(confirmedAiLabels.map { (label, confidence) ->
                AiLabelEntity(UUID.randomUUID().toString(), observation.observationId,
                    label, confidence, "confirmed")
            })
        }
        // Dedup: one open flag per point. Repeated poor observations update
        // the picture via the latest score, not by stacking duplicate flags.
        if (HealthScore.isAnomaly(previousPointScore, score) &&
            dao.openFlagCountForPoint(point.pointId) == 0) {
            dao.insertAnomalyFlag(AnomalyFlagEntity(
                flagId = UUID.randomUUID().toString(), pointId = point.pointId,
                triggeredByObservationId = observation.observationId,
                previousScore = previousPointScore ?: score, newScore = score,
                status = "open", coordinatorNote = null, createdAt = now, resolvedAt = null
            ))
        }
        return observation
    }

    // ---- Local prototype auth (FR1.1). Passwords stored as SHA-256 hashes only.
    // For production this would move to a real identity provider; never ship
    // client-side-only auth for real user data.
    suspend fun register(email: String, displayName: String, role: String, password: String): Result<UserEntity> {
        val cleanEmail = email.trim().lowercase()
        if (cleanEmail.isBlank() || password.length < 6)
            return Result.failure(IllegalArgumentException("Email required; password at least 6 characters."))
        if (dao.userByEmail(cleanEmail) != null)
            return Result.failure(IllegalArgumentException("Email already registered. Please log in."))
        val user = UserEntity(UUID.randomUUID().toString(), cleanEmail,
            displayName.ifBlank { cleanEmail.substringBefore("@") }, role,
            hash(password), System.currentTimeMillis())
        dao.insertUser(user)
        return Result.success(user)
    }

    suspend fun login(email: String, password: String): Result<UserEntity> {
        val user = dao.userByEmail(email.trim().lowercase())
            ?: return Result.failure(IllegalArgumentException("No account for this email."))
        if (user.passwordHash != hash(password))
            return Result.failure(IllegalArgumentException("Incorrect password."))
        return Result.success(user)
    }

    suspend fun userById(userId: String): UserEntity? = dao.userById(userId)

    private fun hash(password: String): String =
        MessageDigest.getInstance("SHA-256").digest(password.toByteArray())
            .joinToString("") { "%02x".format(it) }

    // ---- Anomaly triage (FR6.2)
    suspend fun resolveFlag(flagId: String, status: String, note: String?) {
        dao.updateFlagStatus(flagId, status, note,
            if (status == "open") null else System.currentTimeMillis())
    }

    // ---- Summary report export (FR6.3): plain-text/Markdown, shareable as a file.
    fun buildSummaryReport(
        points: List<MonitoringPointEntity>,
        observations: List<ObservationEntity>,
        flags: List<AnomalyFlagEntity>
    ): String {
        val fmt = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
        val sb = StringBuilder()
        sb.appendLine("# LakeWatch UM — Water Health Summary")
        sb.appendLine("Generated ${fmt.format(Date())} · SDG 6.6 campus water-body monitoring")
        sb.appendLine()
        sb.appendLine("Health score is a visual-indicator index (0–100), not a laboratory water-quality measurement.")
        sb.appendLine()
        sb.appendLine("## Monitoring points (worst first)")
        val latest = points.map { point ->
            point to observations.filter { it.pointId == point.pointId }.maxByOrNull { it.createdAt }
        }.sortedBy { it.second?.healthScore ?: Int.MAX_VALUE }
        for ((point, obs) in latest) {
            val count = observations.count { it.pointId == point.pointId }
            sb.appendLine("- ${point.name} (${point.waterBody}): " +
                (obs?.let { "${HealthScore.band(it.healthScore)} · ${it.healthScore}" } ?: "no data") +
                " · $count observation(s)" +
                (obs?.let { " · last ${fmt.format(Date(it.createdAt))}" } ?: ""))
        }
        sb.appendLine()
        sb.appendLine("## Anomaly flags (${flags.count { it.status == "open" }} open / ${flags.size} total)")
        for (flag in flags) {
            val name = points.firstOrNull { it.pointId == flag.pointId }?.name ?: flag.pointId
            sb.appendLine("- $name: ${flag.previousScore} → ${flag.newScore} · ${flag.status}" +
                (flag.coordinatorNote?.let { " · $it" } ?: ""))
        }
        sb.appendLine()
        sb.appendLine("## Observations (${observations.size} total)")
        for (obs in observations.sortedByDescending { it.createdAt }.take(50)) {
            val name = points.firstOrNull { it.pointId == obs.pointId }?.name ?: obs.pointId
            sb.appendLine("- ${fmt.format(Date(obs.createdAt))} · $name · score ${obs.healthScore} · " +
                "water ${obs.waterColour}, litter ${obs.litterLevel}, algae ${obs.algaeLevel}, odour ${obs.odourLevel}" +
                (obs.wildlifeNotes?.let { " · wildlife: $it" } ?: "") +
                (obs.notes?.let { " · notes: $it" } ?: ""))
        }
        return sb.toString()
    }
}
