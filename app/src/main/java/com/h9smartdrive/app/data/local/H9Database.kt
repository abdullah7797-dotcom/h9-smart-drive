package com.h9smartdrive.app.data.local

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "trips")
data class TripEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val startedAt: Long,
    val endedAt: Long?,
    val distanceKm: Double,
    val averageSpeedKph: Double?,
    val averageConsumption: Double?,
)

@Entity(tableName = "maintenance")
data class MaintenanceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val category: String = "OTHER",
    val dueOdometerKm: Int?,
    val dueAt: Long?,
    val triggerMode: String = "FIRST",
    val remindBeforeDays: Int? = 7,
    val remindBeforeKm: Int? = 500,
    val hideAfterDays: Int? = 30,
    val completed: Boolean = false,
    val completedAt: Long? = null,
    val notifiedAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
)

@Dao
interface H9Dao {
    @Query("SELECT * FROM trips ORDER BY startedAt DESC")
    fun observeTrips(): Flow<List<TripEntity>>

    @Insert
    suspend fun insertTrip(trip: TripEntity)

    @Query(
        """SELECT * FROM maintenance
        ORDER BY completed ASC,
        CASE WHEN dueAt IS NULL THEN 1 ELSE 0 END ASC,
        dueAt ASC,
        CASE WHEN dueOdometerKm IS NULL THEN 1 ELSE 0 END ASC,
        dueOdometerKm ASC""",
    )
    fun observeMaintenance(): Flow<List<MaintenanceEntity>>

    @Insert
    suspend fun insertMaintenance(item: MaintenanceEntity): Long

    @Update
    suspend fun updateMaintenance(item: MaintenanceEntity)

    @Query("UPDATE maintenance SET completed = 1, completedAt = :completedAt WHERE id = :id")
    suspend fun completeMaintenance(id: Long, completedAt: Long)

    @Query("UPDATE maintenance SET completed = 0, completedAt = NULL, notifiedAt = NULL WHERE id = :id")
    suspend fun reopenMaintenance(id: Long)

    @Query("UPDATE maintenance SET notifiedAt = :notifiedAt WHERE id = :id")
    suspend fun markMaintenanceNotified(id: Long, notifiedAt: Long)

    @Query("DELETE FROM maintenance WHERE id = :id")
    suspend fun deleteMaintenance(id: Long)
}

@Database(
    entities = [TripEntity::class, MaintenanceEntity::class],
    version = 2,
    exportSchema = true,
)
abstract class H9Database : RoomDatabase() {
    abstract fun dao(): H9Dao
}
