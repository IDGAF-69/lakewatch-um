package my.edu.um.lakewatch.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import my.edu.um.lakewatch.data.UserEntity
import my.edu.um.lakewatch.data.LakeWatchDatabase
import my.edu.um.lakewatch.data.LakeWatchRepository
import my.edu.um.lakewatch.data.MonitoringPointEntity
import my.edu.um.lakewatch.data.ObservationEntity

class LakeWatchViewModel(app: Application) : AndroidViewModel(app) {
    private val repository = LakeWatchRepository(
        LakeWatchDatabase.get(app).dao(),
        app.getSharedPreferences("lakewatch_seed", android.content.Context.MODE_PRIVATE))

    val points: StateFlow<List<MonitoringPointEntity>> =
        repository.points.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val observations: StateFlow<List<ObservationEntity>> =
        repository.observations.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val openFlags = repository.openFlags
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allFlags = repository.allFlags
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val prefs = app.getSharedPreferences("lakewatch_session", android.content.Context.MODE_PRIVATE)
    val currentUser = MutableStateFlow<UserEntity?>(null)
    val authError = MutableStateFlow<String?>(null)

    init {
        viewModelScope.launch {
            repository.seedIfEmpty()
            prefs.getString("user_id", null)?.let { currentUser.value = repository.userById(it) }
        }
    }

    fun login(email: String, password: String) = viewModelScope.launch {
        repository.login(email, password)
            .onSuccess { user -> currentUser.value = user; authError.value = null
                prefs.edit().putString("user_id", user.userId).apply() }
            .onFailure { authError.value = it.message }
    }

    fun register(email: String, name: String, role: String, password: String) = viewModelScope.launch {
        repository.register(email, name, role, password)
            .onSuccess { user -> currentUser.value = user; authError.value = null
                prefs.edit().putString("user_id", user.userId).apply() }
            .onFailure { authError.value = it.message }
    }

    fun logout() {
        currentUser.value = null
        prefs.edit().remove("user_id").apply()
    }

    fun resolveFlag(flagId: String, status: String) = viewModelScope.launch {
        repository.resolveFlag(flagId, status, null)
    }

    fun summaryReport(): String = repository.buildSummaryReport(
        points.value, observations.value, allFlags.value)

    /** Latest score per point (null = no observations yet). */
    fun latestScore(pointId: String, observations: List<ObservationEntity>): Int? =
        observations.filter { it.pointId == pointId }.maxByOrNull { it.createdAt }?.healthScore

    /** Suspends until the row is written; caller shows success/failure UI. */
    suspend fun record(point: MonitoringPointEntity, waterColour: String, litter: String,
               algae: String, odour: String, previousScore: Int?,
               photoUri: String? = null, latitude: Double? = null, longitude: Double? = null,
               confirmedAiLabels: List<Pair<String, Float>> = emptyList(),
               wildlifeNotes: String? = null, notes: String? = null): Result<ObservationEntity> {
        val userId = currentUser.value?.userId
            ?: return Result.failure(IllegalStateException("Please log in first."))
        return try {
            Result.success(repository.recordObservation(
                userId, point, photoUri,
                latitude ?: point.latitude, longitude ?: point.longitude,
                waterColour, litter, algae, odour, confirmedAiLabels, previousScore,
                wildlifeNotes, notes))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
