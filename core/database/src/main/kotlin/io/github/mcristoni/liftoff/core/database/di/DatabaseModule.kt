package io.github.mcristoni.liftoff.core.database.di

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import io.github.mcristoni.liftoff.core.database.LiftoffDatabase
import io.github.mcristoni.liftoff.core.database.dao.ArticleDao
import io.github.mcristoni.liftoff.core.database.dao.BookmarkDao
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object DatabaseModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): LiftoffDatabase =
        Room.databaseBuilder(context, LiftoffDatabase::class.java, "liftoff.db").build()

    @Provides
    fun provideArticleDao(database: LiftoffDatabase): ArticleDao = database.articleDao()

    @Provides
    fun provideBookmarkDao(database: LiftoffDatabase): BookmarkDao = database.bookmarkDao()
}
