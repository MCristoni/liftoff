package io.github.mcristoni.liftoff.core.network.retrofit

import io.github.mcristoni.liftoff.core.network.ArticleNetworkDataSource
import io.github.mcristoni.liftoff.core.network.model.NetworkArticlePage
import java.time.Instant
import javax.inject.Inject
import kotlinx.serialization.json.Json
import okhttp3.Call
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

internal interface SpaceflightNewsApi {
    @GET("v4/articles/")
    suspend fun getArticles(
        @Query("limit") limit: Int,
        @Query("published_at_lt") publishedBefore: String?,
        @Query("ordering") ordering: String = "-published_at",
    ): NetworkArticlePage
}

internal fun createSpaceflightNewsApi(baseUrl: String, json: Json, callFactory: Call.Factory): SpaceflightNewsApi =
    Retrofit.Builder()
        .baseUrl(baseUrl)
        .callFactory(callFactory)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(SpaceflightNewsApi::class.java)

internal class RetrofitArticleNetworkDataSource @Inject constructor(
    private val api: SpaceflightNewsApi,
) : ArticleNetworkDataSource {
    override suspend fun getArticles(limit: Int, publishedBefore: Instant?): NetworkArticlePage =
        api.getArticles(limit = limit, publishedBefore = publishedBefore?.toString())
}
