package com.example.jensenkotlinapp.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.jensenkotlinapp.core.database.entity.ContentEntity

@Dao
interface ContentDao {
    @Query("SELECT * FROM contents ORDER BY updatedAt DESC")
    suspend fun getContentList(): List<ContentEntity>

    @Query("SELECT * FROM contents WHERE id = :id")
    suspend fun getContentById(id: String): ContentEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertContent(entity: ContentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertContents(entities: List<ContentEntity>)

    @Query("DELETE FROM contents")
    suspend fun clearContents()

    @Query(
        """
        SELECT * FROM contents
        WHERE (:keyword = '' OR title LIKE '%' || :keyword || '%' OR summary LIKE '%' || :keyword || '%' OR body LIKE '%' || :keyword || '%')
        ORDER BY updatedAt DESC
        LIMIT :limit OFFSET :offset
    """,
    )
    suspend fun getContentListPaged(
        keyword: String,
        limit: Int,
        offset: Int,
    ): List<ContentEntity>
}
