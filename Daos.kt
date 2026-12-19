package com.garagepro.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface VehicleDao {
    @Query("SELECT * FROM vehicles ORDER BY isMine DESC, name")
    fun observeAll(): Flow<List<Vehicle>>

    @Query("SELECT * FROM vehicles WHERE id = :id")
    fun observeById(id: Long): Flow<Vehicle?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(vehicle: Vehicle): Long

    @Delete
    suspend fun delete(vehicle: Vehicle)
}

@Dao
interface ServiceRecordDao {
    @Query("SELECT * FROM service_records WHERE vehicleId = :vehicleId ORDER BY date DESC")
    fun observeForVehicle(vehicleId: Long): Flow<List<ServiceRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(record: ServiceRecord): Long

    @Delete
    suspend fun delete(record: ServiceRecord)
}

@Dao
interface ConsumableDao {
    @Query("SELECT * FROM consumables ORDER BY name")
    fun observeAll(): Flow<List<Consumable>>

    @Query("SELECT * FROM consumables WHERE id = :id")
    suspend fun getById(id: Long): Consumable?

    @Query("SELECT * FROM consumables WHERE name LIKE '%' || :query || '%' ORDER BY name")
    fun search(query: String): Flow<List<Consumable>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: Consumable): Long

    @Delete
    suspend fun delete(item: Consumable)
}
