package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "translation_history")
data class TranslationRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sourceText: String,
    val translatedText: String,
    val sourceLangCode: String,
    val targetLangCode: String,
    val pronunciation: String = "",
    val alternativePhrasing: String = "",
    val mode: String = MODE_TEXT,
    val isFavorite: Boolean = false,
    val isOffline: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
) {
    companion object {
        const val MODE_TEXT = "TEXT"
        const val MODE_VOICE = "VOICE"
        const val MODE_CONVERSATION = "CONVERSATION"
    }
}

@Entity(tableName = "offline_packs")
data class OfflinePackEntity(
    @PrimaryKey val langCode: String,
    val isDownloaded: Boolean = true,
    val sizeMb: Int = 32,
    val phraseCount: Int = 0,
    val downloadedAt: Long = System.currentTimeMillis()
)

@Dao
interface TranslationDao {
    @Query("SELECT * FROM translation_history ORDER BY timestamp DESC")
    fun getAllHistory(): Flow<List<TranslationRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(record: TranslationRecord): Long

    @Query("UPDATE translation_history SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun setFavorite(id: Long, isFavorite: Boolean)

    @Query("DELETE FROM translation_history WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM translation_history")
    suspend fun clearAllHistory()

    @Query(
        "SELECT * FROM translation_history " +
            "WHERE LOWER(TRIM(sourceText)) = LOWER(TRIM(:sourceText)) " +
            "AND sourceLangCode = :sourceLangCode AND targetLangCode = :targetLangCode " +
            "ORDER BY timestamp DESC LIMIT 1"
    )
    suspend fun findCachedTranslation(
        sourceText: String,
        sourceLangCode: String,
        targetLangCode: String
    ): TranslationRecord?

    @Query("SELECT * FROM offline_packs WHERE isDownloaded = 1 ORDER BY downloadedAt DESC")
    fun getDownloadedPacks(): Flow<List<OfflinePackEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertOfflinePack(pack: OfflinePackEntity)

    @Query("DELETE FROM offline_packs WHERE langCode = :langCode")
    suspend fun deleteOfflinePack(langCode: String)
}

@Database(
    entities = [TranslationRecord::class, OfflinePackEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun translationDao(): TranslationDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "daily_translator.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
