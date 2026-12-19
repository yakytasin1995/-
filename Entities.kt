package com.garagepro.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(tableName = "vehicles")
data class Vehicle(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val make: String = "",
    val model: String = "",
    val year: Int? = null,
    val plate: String = "",
    val note: String = "",
    val isMine: Boolean = true
)

@Entity(tableName = "service_records")
data class ServiceRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val vehicleId: Long,
    val date: LocalDate,
    val category: String,
    val description: String,
    val cost: Double = 0.0,
    val mileage: Int? = null
)

@Entity(tableName = "consumables")
data class Consumable(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String,
    val brand: String = "",
    val volume: String = "",
    val quantity: Double = 1.0,
    val purchaseDate: LocalDate,
    val shelfLifeMonths: Int? = null, // null = бессрочно
    val location: String = "",
    val note: String = ""
) {
    fun expiryDate(): LocalDate? = shelfLifeMonths?.let { purchaseDate.plusMonths(it.toLong()) }
}
