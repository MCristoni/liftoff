package io.github.mcristoni.liftoff

import dagger.Module
import dagger.Provides
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import io.github.mcristoni.liftoff.core.data.di.DataModule
import io.github.mcristoni.liftoff.core.data.repository.ArticleRepository
import io.github.mcristoni.liftoff.core.data.repository.BookmarkRepository
import io.github.mcristoni.liftoff.core.testing.FakeNewsRepository
import io.github.mcristoni.liftoff.core.testing.TestNow
import java.time.Clock
import java.time.ZoneOffset
import javax.inject.Singleton

/** Swaps the real data layer for an in-memory fake in every app test. */
@Module
@TestInstallIn(components = [SingletonComponent::class], replaces = [DataModule::class])
object TestDataModule {
    @Provides
    @Singleton
    fun provideFakeRepository(): FakeNewsRepository = FakeNewsRepository()

    @Provides
    fun provideArticleRepository(fake: FakeNewsRepository): ArticleRepository = fake

    @Provides
    fun provideBookmarkRepository(fake: FakeNewsRepository): BookmarkRepository = fake

    @Provides
    fun provideClock(): Clock = Clock.fixed(TestNow, ZoneOffset.UTC)
}
