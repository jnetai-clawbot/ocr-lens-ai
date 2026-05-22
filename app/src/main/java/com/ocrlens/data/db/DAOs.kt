package com.ocrlens.data.db

import androidx.room.*

@Dao
interface OCRHistoryDao {
    @Query("SELECT * FROM ocr_history ORDER BY created_at DESC")
    suspend fun getAll(): List<com.ocrlens.data.model.OCRHistory>

    @Query("SELECT * FROM ocr_history WHERE is_favorite = 1 ORDER BY created_at DESC")
    suspend fun getFavorites(): List<com.ocrlens.data.model.OCRHistory>

    @Query("SELECT * FROM ocr_history WHERE raw_text LIKE '%' || :query || '%' OR cleaned_text LIKE '%' || :query || '%' OR tags LIKE '%' || :query || '%' ORDER BY created_at DESC")
    suspend fun search(query: String): List<com.ocrlens.data.model.OCRHistory>

    @Query("SELECT * FROM ocr_history WHERE tags LIKE '%' || :tag || '%' ORDER BY created_at DESC")
    suspend fun getByTag(tag: String): List<com.ocrlens.data.model.OCRHistory>

    @Query("SELECT * FROM ocr_history WHERE id = :id")
    suspend fun getById(id: Long): com.ocrlens.data.model.OCRHistory?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: com.ocrlens.data.model.OCRHistory): Long

    @Update
    suspend fun update(entry: com.ocrlens.data.model.OCRHistory)

    @Query("UPDATE ocr_history SET is_favorite = :isFavorite WHERE id = :id")
    suspend fun toggleFavorite(id: Long, isFavorite: Boolean)

    @Query("UPDATE ocr_history SET tags = :tags WHERE id = :id")
    suspend fun updateTags(id: Long, tags: String)

    @Query("DELETE FROM ocr_history WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("DELETE FROM ocr_history WHERE id IN (:ids)")
    suspend fun deleteSelected(ids: List<Long>)

    @Query("DELETE FROM ocr_history")
    suspend fun deleteAll()

    @Query("SELECT COUNT(*) FROM ocr_history")
    suspend fun getCount(): Int
}

@Dao
interface OCRTagDao {
    @Query("SELECT * FROM ocr_tags ORDER BY name ASC")
    suspend fun getAll(): List<com.ocrlens.data.model.OCRTag>

    @Query("SELECT * FROM ocr_tags WHERE name = :name LIMIT 1")
    suspend fun getByName(name: String): com.ocrlens.data.model.OCRTag?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(tag: com.ocrlens.data.model.OCRTag): Long

    @Delete
    suspend fun delete(tag: com.ocrlens.data.model.OCRTag)

    @Query("DELETE FROM ocr_tags WHERE name = :name")
    suspend fun deleteByName(name: String)
}
