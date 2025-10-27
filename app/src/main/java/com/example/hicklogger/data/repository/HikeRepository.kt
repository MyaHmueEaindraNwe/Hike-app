package com.example.hicklogger.data.repository

import androidx.lifecycle.LiveData
import com.example.hicklogger.data.dao.HikeDao
import com.example.hicklogger.data.dao.ObservationDao
import com.example.hicklogger.data.entity.Hike
import com.example.hicklogger.data.entity.Observation


class HikeRepository(
    private val hikeDao: HikeDao,
    private val observationDao: ObservationDao
) {
    fun getAllHikes() = hikeDao.getAllHikes()
    suspend fun insertHike(hike: Hike) = hikeDao.insert(hike)
    suspend fun updateHike(hike: Hike) = hikeDao.update(hike)
    suspend fun deleteHike(hike: Hike) = hikeDao.delete(hike)
    suspend fun deleteAllHikes() = hikeDao.deleteAll()
    fun searchByNamePrefix(prefix: String): LiveData<List<Hike>> {
        return hikeDao.searchByNamePrefix(prefix)
    }
    fun advancedSearch(
        name: String?,
        location: String?,
        lengthMin: Double?,
        lengthMax: Double?,
        dateFrom: Long?,
        dateTo: Long?
    ) = hikeDao.advancedSearch(name, location, lengthMin, lengthMax, dateFrom, dateTo)

    fun getHikeCount() = hikeDao.getHikeCount()

    fun getUpcomingHikes(currentTime: Long) = hikeDao.getUpcomingHikes(currentTime)

    fun getHikesByDifficulty(difficulty: String) = hikeDao.getHikesByDifficulty(difficulty)

    fun getRecentHikes(limit: Int) = hikeDao.getRecentHikes(limit)

    suspend fun deleteHikesInRange(startDate: Long, endDate: Long) =
        hikeDao.deleteHikesInRange(startDate, endDate)

    suspend fun hikeExists(name: String) = hikeDao.hikeExists(name)
    // Observations

    fun getObservationsByHike(hikeId: Int) = observationDao.getObservationsByHike(hikeId)

    suspend fun addObservation(observation: Observation) = observationDao.insert(observation)

    suspend fun updateObservation(observation: Observation) = observationDao.update(observation)

    suspend fun deleteObservation(observation: Observation) = observationDao.delete(observation)

}
