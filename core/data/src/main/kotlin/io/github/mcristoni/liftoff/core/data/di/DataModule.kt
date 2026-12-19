package io.github.mcristoni.liftoff.core.data.di

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.github.mcristoni.liftoff.core.data.repository.ArticleRepository
import io.github.mcristoni.liftoff.core.data.repository.BookmarkRepository
import io.github.mcristoni.liftoff.core.data.repository.LocalBookmarkRepository
import io.github.mcristoni.liftoff.core.data.repository.OfflineFirstArticleRepository
import java.time.Clock

@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {
    @Binds
    internal abstract fun bindArticleRepository(impl: OfflineFirstArticleRepository): ArticleRepository

    @Binds
    internal abstract fun bindBookmarkRepository(impl: LocalBookmarkRepository): BookmarkRepository

    companion object {
        @Provides
        fun provideClock(): Clock = Clock.systemUTC()
    }
}
