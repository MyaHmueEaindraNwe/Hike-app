package com.example.hicklogger.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.example.hicklogger.data.db.AppDatabase
import com.example.hicklogger.data.entity.Hike
import com.example.hicklogger.data.entity.Observation
import com.example.hicklogger.data.repository.HikeRepository
import kotlinx.coroutines.launch

class HikeViewModel(application: Application) : AndroidViewModel(application) {

    private val repo: HikeRepository
    val allHikes: LiveData<List<Hike>>

    init {
        val db = AppDatabase.getInstance(application)
        repo = HikeRepository(db.hikeDao(), db.observationDao())
        allHikes = repo.getAllHikes()
    }


    fun insertHike(hike: Hike, onDone: (Long) -> Unit = {}) = viewModelScope.launch {
        val id = repo.insertHike(hike)
        onDone(id)
    }

    fun updateHike(hike: Hike) = viewModelScope.launch {
        repo.updateHike(hike)
    }

    fun deleteHike(hike: Hike) = viewModelScope.launch {
        repo.deleteHike(hike)
    }

    fun deleteAllHikes() = viewModelScope.launch {
        repo.deleteAllHikes()
    }
    fun getObservationsForHike(hikeId: Int): LiveData<List<Observation>> {
        return repo.getObservationsByHike(hikeId)
    }

    fun addObservation(obs: Observation) = viewModelScope.launch {
        repo.addObservation(obs)
    }

    fun updateObservation(obs: Observation) = viewModelScope.launch {
        repo.updateObservation(obs)
    }

    fun deleteObservation(obs: Observation) = viewModelScope.launch {
        repo.deleteObservation(obs)
    }

    fun searchByNamePrefix(prefix: String): LiveData<List<Hike>> {
        return repo.searchByNamePrefix(prefix)
    }

    fun advancedSearch(
        name: String?,
        location: String?,
        lengthMin: Double?,
        lengthMax: Double?,
        dateFrom: Long?,
        dateTo: Long?
    ): LiveData<List<Hike>> {
        return repo.advancedSearch(name, location, lengthMin, lengthMax, dateFrom, dateTo)
    }
}
