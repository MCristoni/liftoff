package io.github.mcristoni.liftoff.core.database.model

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.Instant

/**
 * Local copy of an article. [inFeed] separates articles that belong to the
 * current feed from articles that are only kept around because they are bookmarked.
 */
@Entity(
    tableName = "articles",
    indices = [Index("published_at")],
)
data class ArticleEntity(
    @PrimaryKey val id: Long,
    val title: String,
    val summary: String,
    val url: String,
    @ColumnInfo(name = "image_url") val imageUrl: String?,
    @ColumnInfo(name = "news_site") val newsSite: String,
    @ColumnInfo(name = "published_at") val publishedAt: Instant,
    val authors: List<String>,
    @ColumnInfo(name = "in_feed") val inFeed: Boolean,
)

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey @ColumnInfo(name = "article_id") val articleId: Long,
    @ColumnInfo(name = "saved_at") val savedAt: Instant,
)

/** An article joined with its bookmark state. */
data class PopulatedArticle(
    @Embedded val article: ArticleEntity,
    @ColumnInfo(name = "is_bookmarked") val isBookmarked: Boolean,
)
