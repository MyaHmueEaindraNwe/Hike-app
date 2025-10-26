package com.example.hikingobservation.data

import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.hicklogger.data.entity.Observation

@Dao
interface ObservationDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(observation: Observation)

    @Update
    suspend fun update(observation: Observation)

    @Delete
    suspend fun delete(observation: Observation)

    // ✅ Renamed to match ObservationListFragment
    @Query("SELECT * FROM observations WHERE hikeId = :hikeId ORDER BY id DESC")
    fun getObservationsByHike(hikeId: Int): LiveData<List<Observation>>

    @Query("SELECT * FROM observations WHERE id = :id LIMIT 1")
    suspend fun getObservationById(id: Int): Observation?
}


