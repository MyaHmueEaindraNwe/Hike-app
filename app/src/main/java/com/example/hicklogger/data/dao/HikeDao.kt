package com.example.hicklogger.data.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.hicklogger.data.entity.Hike

@Dao
interface HikeDao {
    @Insert
    suspend fun insert(hike: Hike): Long
    @Update
    suspend fun update(hike: Hike)
    @Delete
    suspend fun delete(hike: Hike)

    @Query("SELECT * FROM hikes ORDER BY dateMillis DESC")
    fun getAllHikes(): LiveData<List<Hike>>

    @Query("SELECT * FROM hikes WHERE id = :id")
    suspend fun getById(id: Long): Hike?

    @Query("DELETE FROM hikes")
    suspend fun deleteAll()

    // search by name prefix
    @Query("SELECT * FROM hikes WHERE name LIKE :prefix || '%' ORDER BY dateMillis DESC")
    fun searchByNamePrefix(prefix: String): LiveData<List<Hike>>

    // advanced search example (some parameters optional)
    @Query("""
       SELECT * FROM hikes
       WHERE (:name IS NULL OR name LIKE :name || '%')
         AND (:location IS NULL OR location LIKE :location || '%')
         AND (:lengthMin IS NULL OR lengthKm >= :lengthMin)
         AND (:lengthMax IS NULL OR lengthKm <= :lengthMax)
         AND (:dateFrom IS NULL OR dateMillis >= :dateFrom)
         AND (:dateTo IS NULL OR dateMillis <= :dateTo)
    """)
    fun advancedSearch(
        name: String?,
        location: String?,
        lengthMin: Double?,
        lengthMax: Double?,
        dateFrom: Long?,
        dateTo: Long?
    ): LiveData<List<Hike>>

    // Get count of hikes
    @Query("SELECT COUNT(*) FROM hikes")
    fun getHikeCount(): LiveData<Int>

    // Get upcoming hikes after a given time
    @Query("SELECT * FROM hikes WHERE dateMillis > :currentTime ORDER BY dateMillis ASC")
    fun getUpcomingHikes(currentTime: Long): LiveData<List<Hike>>

    // Get hikes by difficulty
    @Query("SELECT * FROM hikes WHERE difficulty = :difficulty ORDER BY dateMillis DESC")
    fun getHikesByDifficulty(difficulty: String): LiveData<List<Hike>>

    // Get recent hikes with limit
    @Query("SELECT * FROM hikes ORDER BY dateMillis DESC LIMIT :limit")
    fun getRecentHikes(limit: Int): LiveData<List<Hike>>

    // Delete hikes in a date range
    @Query("DELETE FROM hikes WHERE dateMillis BETWEEN :startDate AND :endDate")
    suspend fun deleteHikesInRange(startDate: Long, endDate: Long)

    // Check if a hike with the given name exists
    @Query("SELECT EXISTS(SELECT 1 FROM hikes WHERE name = :name)")
    suspend fun hikeExists(name: String): Boolean

}