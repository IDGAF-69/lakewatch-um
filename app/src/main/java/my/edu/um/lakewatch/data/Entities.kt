package my.edu.um.lakewatch.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val userId: String,
    val email: String,
    val displayName: String,
    val role: String, // observer / coordinator
    val passwordHash: String? = null, // SHA-256 hex; local prototype auth only
    val createdAt: Long
)

@Entity(tableName = "monitoring_points")
data class MonitoringPointEntity(
    @PrimaryKey val pointId: String,
    val name: String,
    val waterBody: String,
    val description: String,
    val latitude: Double,
    val longitude: Double,
    val isActive: Boolean = true,
    val createdBy: String,
    val createdAt: Long
)

@Entity(
    tableName = "observations",
    foreignKeys = [
        ForeignKey(MonitoringPointEntity::class, ["pointId"], ["pointId"]),
        ForeignKey(UserEntity::class, ["userId"], ["userId"])
    ],
    indices = [Index("pointId"), Index("userId"), Index("syncStatus")]
)
data class ObservationEntity(
    @PrimaryKey val observationId: String,
    val pointId: String,
    val userId: String,
    val photoUri: String?,
    val latitude: Double,
    val longitude: Double,
    val waterColour: String,   // clear/greenish/brown/grey
    val litterLevel: String,   // none/few/many
    val algaeLevel: String,    // none/patches/extensive
    val odourLevel: String,    // none/mild/strong
    val wildlifeNotes: String?,
    val notes: String?,
    val healthScore: Int,
    val syncStatus: String = "stored", // stored on this device; no server sync in prototype
    val createdAt: Long,
    val updatedAt: Long
)

@Entity(
    tableName = "ai_labels",
    foreignKeys = [ForeignKey(ObservationEntity::class, ["observationId"], ["observationId"])],
    indices = [Index("observationId")]
)
data class AiLabelEntity(
    @PrimaryKey val labelId: String,
    val observationId: String,
    val label: String,
    val confidence: Float,
    val status: String // suggested/confirmed/corrected/overridden
)

@Entity(
    tableName = "anomaly_flags",
    foreignKeys = [ForeignKey(MonitoringPointEntity::class, ["pointId"], ["pointId"])],
    indices = [Index("pointId")]
)
data class AnomalyFlagEntity(
    @PrimaryKey val flagId: String,
    val pointId: String,
    val triggeredByObservationId: String,
    val previousScore: Int,
    val newScore: Int,
    val status: String = "open", // open/reviewed/actioned/dismissed
    val coordinatorNote: String?,
    val createdAt: Long,
    val resolvedAt: Long?
)
