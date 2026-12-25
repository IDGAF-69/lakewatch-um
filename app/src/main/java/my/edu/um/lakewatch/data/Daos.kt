package my.edu.um.lakewatch.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface LakeWatchDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPoints(points: List<MonitoringPointEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertPointsIgnore(points: List<MonitoringPointEntity>)

    @Query("SELECT * FROM monitoring_points WHERE isActive = 1 ORDER BY name")
    fun observePoints(): Flow<List<MonitoringPointEntity>>

    @Insert
    suspend fun insertObservation(observation: ObservationEntity)

    @Query("SELECT * FROM observations ORDER BY createdAt DESC")
    fun observeObservations(): Flow<List<ObservationEntity>>

    @Query("SELECT * FROM observations WHERE pointId = :pointId ORDER BY createdAt ASC")
    fun observeObservationsForPoint(pointId: String): Flow<List<ObservationEntity>>

    @Query("SELECT * FROM observations WHERE syncStatus = 'stored' ORDER BY createdAt ASC")
    suspend fun storedObservations(): List<ObservationEntity>

    @Insert
    suspend fun insertAiLabels(labels: List<AiLabelEntity>)

    @Insert
    suspend fun insertAnomalyFlag(flag: AnomalyFlagEntity)

    @Query("SELECT * FROM anomaly_flags WHERE status = 'open' ORDER BY createdAt DESC")
    fun observeOpenFlags(): Flow<List<AnomalyFlagEntity>>

    @Query("SELECT COUNT(*) FROM anomaly_flags WHERE pointId = :pointId AND status = 'open'")
    suspend fun openFlagCountForPoint(pointId: String): Int

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun userByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users WHERE userId = :userId LIMIT 1")
    suspend fun userById(userId: String): UserEntity?

    @Query("UPDATE anomaly_flags SET status = :status, coordinatorNote = :note, resolvedAt = :resolvedAt WHERE flagId = :flagId")
    suspend fun updateFlagStatus(flagId: String, status: String, note: String?, resolvedAt: Long?)

    @Query("SELECT * FROM anomaly_flags ORDER BY createdAt DESC")
    fun observeAllFlags(): Flow<List<AnomalyFlagEntity>>

    @Query("SELECT COUNT(*) FROM monitoring_points")
    suspend fun pointCount(): Int
}
