package io.github.mcristoni.liftoff.core.network

import io.github.mcristoni.liftoff.core.network.retrofit.RetrofitArticleNetworkDataSource
import io.github.mcristoni.liftoff.core.network.retrofit.createSpaceflightNewsApi
import java.time.Instant
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.OkHttpClient
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException

class RetrofitArticleNetworkDataSourceTest {

    private val server = MockWebServer()
    private lateinit var dataSource: ArticleNetworkDataSource

    @Before
    fun setUp() {
        server.start()
        val api = createSpaceflightNewsApi(
            baseUrl = server.url("/").toString(),
            json = Json { ignoreUnknownKeys = true },
            callFactory = OkHttpClient(),
        )
        dataSource = RetrofitArticleNetworkDataSource(api)
    }

    @After
    fun tearDown() {
        server.close()
    }

    @Test
    fun `parses the article page and ignores unknown fields`() = runTest {
        server.enqueue(jsonResponse(readResource("articles_page.json")))

        val page = dataSource.getArticles(limit = 2)

        assertEquals(37306, page.count)
        assertEquals(2, page.results.size)
        with(page.results.first()) {
            assertEquals(41505L, id)
            assertEquals("Example Space", newsSite)
            assertEquals(listOf("Jane Doe", "John Roe"), authors.map { it.name })
            assertEquals("2026-12-18T19:22:10Z", publishedAt)
        }
        assertNull(page.results[1].imageUrl)
    }

    @Test
    fun `first page asks for the newest articles`() = runTest {
        server.enqueue(jsonResponse(EMPTY_PAGE))

        dataSource.getArticles(limit = 20)

        val url = server.takeRequest().url
        assertEquals("/v4/articles/", url.encodedPath)
        assertEquals("20", url.queryParameter("limit"))
        assertEquals("-published_at", url.queryParameter("ordering"))
        assertNull(url.queryParameter("published_at_lt"))
    }

    @Test
    fun `next pages are requested by publish date cursor`() = runTest {
        server.enqueue(jsonResponse(EMPTY_PAGE))

        dataSource.getArticles(limit = 20, publishedBefore = Instant.parse("2026-12-18T17:02:00Z"))

        val url = server.takeRequest().url
        assertEquals("2026-12-18T17:02:00Z", url.queryParameter("published_at_lt"))
    }

    @Test(expected = HttpException::class)
    fun `server errors surface as HttpException`() = runTest {
        server.enqueue(MockResponse.Builder().code(503).build())

        dataSource.getArticles(limit = 20)
    }

    private fun jsonResponse(body: String) = MockResponse.Builder()
        .code(200)
        .addHeader("Content-Type", "application/json")
        .body(body)
        .build()

    private fun readResource(name: String): String =
        requireNotNull(javaClass.classLoader?.getResource(name)).readText()

    private companion object {
        const val EMPTY_PAGE = """{"count":0,"next":null,"results":[]}"""
    }
}
