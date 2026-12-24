package my.edu.um.lakewatch.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [UserEntity::class, MonitoringPointEntity::class, ObservationEntity::class,
        AiLabelEntity::class, AnomalyFlagEntity::class],
    version = 2, exportSchema = false
)
abstract class LakeWatchDatabase : RoomDatabase() {
    abstract fun dao(): LakeWatchDao

    companion object {
        @Volatile private var instance: LakeWatchDatabase? = null
        fun get(context: Context): LakeWatchDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext,
                LakeWatchDatabase::class.java, "lakewatch.db")
                .fallbackToDestructiveMigration() // prototype: schema still evolving
                .build().also { instance = it }
        }
    }
}
