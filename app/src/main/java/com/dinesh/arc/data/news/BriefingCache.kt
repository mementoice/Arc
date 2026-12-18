package com.dinesh.arc.data.news

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.TypeConverter
import kotlinx.coroutines.flow.Flow
import org.json.JSONArray

/** One saved news summary, so Home opens instantly and works offline. */
@Entity(tableName = "briefing_cache")
data class BriefingCacheEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val prompt: String,
    val text: String,
    val sources: List<String>,
    val timestamp: Long
)

@Dao
interface BriefingCacheDao {
    @Query("SELECT * FROM briefing_cache ORDER BY timestamp DESC LIMIT 1")
    fun getLatestFlow(): Flow<BriefingCacheEntity?>

    @Query("SELECT * FROM briefing_cache ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLatest(): BriefingCacheEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(cache: BriefingCacheEntity): Long

    @Query("DELETE FROM briefing_cache")
    suspend fun clearAll()

    @Query("DELETE FROM briefing_cache WHERE id NOT IN (SELECT id FROM briefing_cache ORDER BY timestamp DESC LIMIT 3)")
    suspend fun trimOldHistory()
}

class BriefingConverters {
    @TypeConverter
    fun fromStringList(value: List<String>?): String {
        val array = JSONArray()
        value.orEmpty().forEach { array.put(it) }
        return array.toString()
    }

    @TypeConverter
    fun toStringList(value: String?): List<String> {
        if (value.isNullOrBlank()) return emptyList()
        return try {
            val array = JSONArray(value)
            List(array.length()) { array.optString(it) }
        } catch (e: Exception) {
            emptyList()
        }
    }
}
