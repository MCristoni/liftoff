package io.github.mcristoni.liftoff.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import io.github.mcristoni.liftoff.core.database.model.ArticleEntity
import io.github.mcristoni.liftoff.core.database.model.PopulatedArticle
import java.time.Instant
import kotlinx.coroutines.flow.Flow

@Dao
interface ArticleDao {

    @Query(
        """
        SELECT articles.*, (bookmarks.article_id IS NOT NULL) AS is_bookmarked
        FROM articles
        LEFT JOIN bookmarks ON bookmarks.article_id = articles.id
        WHERE in_feed = 1
        ORDER BY published_at DESC
        """,
    )
    fun observeFeed(): Flow<List<PopulatedArticle>>

    @Query(
        """
        SELECT articles.*, (bookmarks.article_id IS NOT NULL) AS is_bookmarked
        FROM articles
        LEFT JOIN bookmarks ON bookmarks.article_id = articles.id
        WHERE articles.id = :id
        """,
    )
    fun observeArticle(id: Long): Flow<PopulatedArticle?>

    @Query(
        """
        SELECT articles.*, 1 AS is_bookmarked
        FROM articles
        INNER JOIN bookmarks ON bookmarks.article_id = articles.id
        ORDER BY bookmarks.saved_at DESC
        """,
    )
    fun observeBookmarked(): Flow<List<PopulatedArticle>>

    @Query("SELECT MIN(published_at) FROM articles WHERE in_feed = 1")
    suspend fun oldestFeedPublishedAt(): Instant?

    @Upsert
    suspend fun upsert(articles: List<ArticleEntity>)

    @Query("UPDATE articles SET in_feed = 0")
    suspend fun clearFeedMembership()

    /** Drops articles that left the feed, unless the user bookmarked them. */
    @Query(
        """
        DELETE FROM articles
        WHERE in_feed = 0 AND id NOT IN (SELECT article_id FROM bookmarks)
        """,
    )
    suspend fun deleteOrphans()

    /**
     * Replaces the feed with [firstPage] in a single transaction, so the UI never
     * observes an empty list between the delete and the insert.
     */
    @Transaction
    suspend fun replaceFeed(firstPage: List<ArticleEntity>) {
        clearFeedMembership()
        upsert(firstPage)
        deleteOrphans()
    }
}
