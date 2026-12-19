package com.garagepro.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.garagepro.app.data.AppDatabase
import com.garagepro.app.data.Consumable
import com.garagepro.app.data.ServiceRecord
import com.garagepro.app.data.Vehicle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class Vm(app: Application) : AndroidViewModel(app) {
    private val db = AppDatabase.get(app)

    val vehicles: StateFlow<List<Vehicle>> = db.vehicleDao().observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val consumables: StateFlow<List<Consumable>> = db.consumableDao().observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun vehicle(id: Long) = db.vehicleDao().observeById(id)

    fun recordsFor(vehicleId: Long) = db.serviceRecordDao().observeForVehicle(vehicleId)

    suspend fun getConsumable(id: Long): Consumable? = db.consumableDao().getById(id)

    fun saveVehicle(vehicle: Vehicle) {
        viewModelScope.launch(Dispatchers.IO) { db.vehicleDao().upsert(vehicle) }
    }

    fun saveRecord(record: ServiceRecord) {
        viewModelScope.launch(Dispatchers.IO) { db.serviceRecordDao().upsert(record) }
    }

    fun deleteRecord(record: ServiceRecord) {
        viewModelScope.launch(Dispatchers.IO) { db.serviceRecordDao().delete(record) }
    }

    fun saveConsumable(item: Consumable) {
        viewModelScope.launch(Dispatchers.IO) { db.consumableDao().upsert(item) }
    }

    fun deleteConsumable(item: Consumable) {
        viewModelScope.launch(Dispatchers.IO) { db.consumableDao().delete(item) }
    }
}
