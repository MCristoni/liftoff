package io.github.mcristoni.liftoff.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import io.github.mcristoni.liftoff.core.database.dao.ArticleDao
import io.github.mcristoni.liftoff.core.database.dao.BookmarkDao
import io.github.mcristoni.liftoff.core.database.model.ArticleEntity
import io.github.mcristoni.liftoff.core.database.model.BookmarkEntity

@Database(
    entities = [ArticleEntity::class, BookmarkEntity::class],
    version = 1,
    exportSchema = true,
)
@TypeConverters(Converters::class)
abstract class LiftoffDatabase : RoomDatabase() {
    abstract fun articleDao(): ArticleDao
    abstract fun bookmarkDao(): BookmarkDao
}
