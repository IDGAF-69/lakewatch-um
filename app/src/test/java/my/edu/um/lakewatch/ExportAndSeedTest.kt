package my.edu.um.lakewatch

import android.content.SharedPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import my.edu.um.lakewatch.data.AiLabelEntity
import my.edu.um.lakewatch.data.AnomalyFlagEntity
import my.edu.um.lakewatch.data.LakeWatchDao
import my.edu.um.lakewatch.data.LakeWatchRepository
import my.edu.um.lakewatch.data.MonitoringPointEntity
import my.edu.um.lakewatch.data.ObservationEntity
import my.edu.um.lakewatch.data.UserEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.lang.reflect.Proxy

/**
 * Export (FR6.3) and first-launch seeding tests against an in-memory fake DAO.
 * Pure JVM: no Android runtime needed (SharedPreferences is faked with a
 * dynamic proxy, see [fakePrefs]).
 */
class ExportAndSeedTest {

    // ---- Summary report export ----

    @Test fun summaryReportCountsAndWorstFirst() {
        val repo = LakeWatchRepository(FakeDao())
        val points = listOf(
            point("good", "Good Point"),
            point("worst", "Worst Point"),
            point("empty", "Empty Point")
        )
        val observations = listOf(
            obs("o1", "worst", score = 50, createdAt = 1_000),
            obs("o2", "worst", score = 30, createdAt = 2_000), // latest for worst
            obs("o3", "good", score = 85, createdAt = 1_500)
        )
        val flags = listOf(
            flag("f1", "worst", status = "open"),
            flag("f2", "good", status = "reviewed")
        )

        val report = repo.buildSummaryReport(points, observations, flags)

        // Open / total flag counts and total observation count.
        assertTrue(report.contains("## Anomaly flags (1 open / 2 total)"))
        assertTrue(report.contains("## Observations (3 total)"))
        // Worst first, no-data point last; latest score and count are shown.
        val worstAt = report.indexOf("Worst Point")
        val goodAt = report.indexOf("Good Point")
        val emptyAt = report.indexOf("Empty Point")
        assertTrue(worstAt in 0 until goodAt)
        assertTrue(goodAt < emptyAt)
        assertTrue(report.contains("Poor · 30"))
        assertTrue(report.contains("2 observation(s)"))
        assertTrue(report.contains("Empty Point (Test Water): no data · 0 observation(s)"))
    }

    // ---- Seeding ----

    @Test fun seedIfEmptyIsIdempotent() = runBlocking {
        val dao = FakeDao()
        val repo = LakeWatchRepository(dao, fakePrefs())

        repo.seedIfEmpty()
        assertEquals(8, dao.pointCount())
        val createdAtAfterFirst = dao.points.mapValues { it.value.createdAt }

        // Second launch: seed_version already recorded, so seeding must go
        // through insertPointsIgnore and leave existing rows untouched
        // (same three points, createdAt unchanged, no duplicate demo user).
        repo.seedIfEmpty()
        assertEquals(8, dao.pointCount())
        assertEquals(createdAtAfterFirst, dao.points.mapValues { it.value.createdAt })
        assertEquals(1, dao.users.size)
        assertEquals(
            setOf(
                "lake-a-north", "lake-a-south", "lake-a-west",
                "sungai-pantai-bridge", "rimba-ilmu-stream",
                "sungai-pantai-campus", "sungai-pantai-jalan-bridge",
                "sungai-klang-abdullah-hukum"
            ),
            dao.points.keys
        )
    }

    @Test fun insertPointsIgnoreKeepsExistingRow() = runBlocking {
        // The IGNORE semantics seedIfEmpty relies on after the first launch:
        // a re-seed must never overwrite renames or createdAt. (The REPLACE
        // path, insertPoints, is only for the one-time seed-version upgrade;
        // with null prefs it would run on every launch and refresh createdAt,
        // which is why the repository is always given real prefs in the app.)
        val dao = FakeDao()
        dao.insertPointsIgnore(listOf(point("p1", "Original Name", createdAt = 111)))
        dao.insertPointsIgnore(listOf(point("p1", "Seed Name", createdAt = 999)))
        assertEquals(1, dao.pointCount())
        assertEquals("Original Name", dao.points.getValue("p1").name)
        assertEquals(111L, dao.points.getValue("p1").createdAt)
    }

    // ---- Fixtures ----

    private fun point(id: String, name: String, createdAt: Long = 1_000) =
        MonitoringPointEntity(
            pointId = id, name = name, waterBody = "Test Water",
            description = "test", latitude = 3.12, longitude = 101.65,
            isActive = true, createdBy = "tester", createdAt = createdAt
        )

    private fun obs(id: String, pointId: String, score: Int, createdAt: Long) =
        ObservationEntity(
            observationId = id, pointId = pointId, userId = "tester",
            photoUri = null, latitude = 3.12, longitude = 101.65,
            waterColour = "clear", litterLevel = "none",
            algaeLevel = "none", odourLevel = "none",
            wildlifeNotes = null, notes = null, healthScore = score,
            createdAt = createdAt, updatedAt = createdAt
        )

    private fun flag(id: String, pointId: String, status: String) =
        AnomalyFlagEntity(
            flagId = id, pointId = pointId, triggeredByObservationId = "o1",
            previousScore = 80, newScore = 30, status = status,
            coordinatorNote = null, createdAt = 2_000, resolvedAt = null
        )

    /**
     * Minimal in-memory SharedPreferences. It is an Android interface and unit
     * tests run against the android stub jar (no Robolectric), so a dynamic
     * proxy avoids hand-implementing the whole interface; only the int
     * get/put path used for "seed_version" is backed by a real map.
     */
    private fun fakePrefs(): SharedPreferences {
        val store = mutableMapOf<String, Any?>()
        lateinit var editor: SharedPreferences.Editor
        editor = Proxy.newProxyInstance(
            SharedPreferences::class.java.classLoader,
            arrayOf(SharedPreferences.Editor::class.java)
        ) { _, method, args ->
            val a: Array<out Any?> = args ?: emptyArray()
            when (method.name) {
                "putInt", "putLong", "putFloat", "putBoolean",
                "putString", "putStringSet" -> { store[a[0] as String] = a[1]; editor }
                "remove" -> { store.remove(a[0]); editor }
                "clear" -> { store.clear(); editor }
                "commit" -> true
                else -> null // apply() and anything unused
            }
        } as SharedPreferences.Editor
        return Proxy.newProxyInstance(
            SharedPreferences::class.java.classLoader,
            arrayOf(SharedPreferences::class.java)
        ) { _, method, args ->
            val a: Array<out Any?> = args ?: emptyArray()
            when (method.name) {
                "getInt" -> store[a[0] as String] as? Int ?: a[1]
                "contains" -> store.containsKey(a[0])
                "edit" -> editor
                else -> null
            }
        } as SharedPreferences
    }

    /** In-memory [LakeWatchDao] honouring Room's REPLACE / IGNORE semantics. */
    private class FakeDao : LakeWatchDao {
        val users = linkedMapOf<String, UserEntity>()
        val points = linkedMapOf<String, MonitoringPointEntity>()
        val observations = mutableListOf<ObservationEntity>()
        val aiLabels = mutableListOf<AiLabelEntity>()
        val flags = mutableListOf<AnomalyFlagEntity>()

        override suspend fun insertUser(user: UserEntity) { users[user.userId] = user }

        override suspend fun insertPoints(points: List<MonitoringPointEntity>) {
            points.forEach { this.points[it.pointId] = it } // REPLACE
        }

        override suspend fun insertPointsIgnore(points: List<MonitoringPointEntity>) {
            points.forEach { if (!this.points.containsKey(it.pointId)) this.points[it.pointId] = it }
        }

        override fun observePoints(): Flow<List<MonitoringPointEntity>> =
            flowOf(points.values.filter { it.isActive }.sortedBy { it.name })

        override suspend fun insertObservation(observation: ObservationEntity) {
            observations += observation
        }

        override fun observeObservations(): Flow<List<ObservationEntity>> =
            flowOf(observations.sortedByDescending { it.createdAt })

        override fun observeObservationsForPoint(pointId: String): Flow<List<ObservationEntity>> =
            flowOf(observations.filter { it.pointId == pointId }.sortedBy { it.createdAt })

        override suspend fun storedObservations(): List<ObservationEntity> =
            observations.filter { it.syncStatus == "stored" }.sortedBy { it.createdAt }

        override suspend fun insertAiLabels(labels: List<AiLabelEntity>) { aiLabels += labels }

        override suspend fun insertAnomalyFlag(flag: AnomalyFlagEntity) { flags += flag }

        override fun observeOpenFlags(): Flow<List<AnomalyFlagEntity>> =
            flowOf(flags.filter { it.status == "open" }.sortedByDescending { it.createdAt })

        override suspend fun openFlagCountForPoint(pointId: String): Int =
            flags.count { it.pointId == pointId && it.status == "open" }

        override suspend fun userByEmail(email: String): UserEntity? =
            users.values.firstOrNull { it.email == email }

        override suspend fun userById(userId: String): UserEntity? = users[userId]

        override suspend fun updateFlagStatus(
            flagId: String, status: String, note: String?, resolvedAt: Long?
        ) {
            val i = flags.indexOfFirst { it.flagId == flagId }
            if (i >= 0) flags[i] = flags[i].copy(
                status = status, coordinatorNote = note, resolvedAt = resolvedAt
            )
        }

        override fun observeAllFlags(): Flow<List<AnomalyFlagEntity>> =
            flowOf(flags.sortedByDescending { it.createdAt })

        override suspend fun pointCount(): Int = points.size
    }
}
