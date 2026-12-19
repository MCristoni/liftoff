package io.github.mcristoni.liftoff.core.network.di

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.github.mcristoni.liftoff.core.network.ArticleNetworkDataSource
import io.github.mcristoni.liftoff.core.network.BuildConfig
import io.github.mcristoni.liftoff.core.network.retrofit.RetrofitArticleNetworkDataSource
import io.github.mcristoni.liftoff.core.network.retrofit.SpaceflightNewsApi
import io.github.mcristoni.liftoff.core.network.retrofit.createSpaceflightNewsApi
import java.util.concurrent.TimeUnit
import javax.inject.Singleton
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor

@Module
@InstallIn(SingletonComponent::class)
internal object NetworkModule {

    private const val TIMEOUT_SECONDS = 15L

    @Provides
    @Singleton
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
    }

    /** Shared by Retrofit and by Coil, so images and API calls use one connection pool. */
    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .apply {
            if (BuildConfig.DEBUG) {
                addInterceptor(HttpLoggingInterceptor().setLevel(HttpLoggingInterceptor.Level.BASIC))
            }
        }
        .build()

    @Provides
    @Singleton
    fun provideSpaceflightNewsApi(json: Json, client: OkHttpClient): SpaceflightNewsApi =
        createSpaceflightNewsApi(BuildConfig.API_BASE_URL, json, client)
}

@Module
@InstallIn(SingletonComponent::class)
internal interface NetworkBindingsModule {
    @Binds
    fun bindArticleNetworkDataSource(impl: RetrofitArticleNetworkDataSource): ArticleNetworkDataSource
}
