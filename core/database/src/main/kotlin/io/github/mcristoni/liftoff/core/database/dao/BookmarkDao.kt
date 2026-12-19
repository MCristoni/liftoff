package io.github.mcristoni.liftoff.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import io.github.mcristoni.liftoff.core.database.model.BookmarkEntity

@Dao
interface BookmarkDao {
    @Upsert
    suspend fun upsert(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE article_id = :articleId")
    suspend fun delete(articleId: Long)

    // An article that is no longer in the feed is kept after its bookmark is removed,
    // so an open detail screen does not suddenly lose its content. The next feed
    // refresh cleans it up (see ArticleDao.deleteOrphans).
}
