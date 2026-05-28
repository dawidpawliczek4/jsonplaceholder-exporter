package com.dawidpawliczek4

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.Url
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import io.ktor.utils.io.ByteReadChannel
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Path
import kotlin.io.path.exists
import kotlin.io.path.readText
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ExportTest {

    private val json = Json { ignoreUnknownKeys = true; prettyPrint = true }
    private val baseUrl = Url("https://example.com/")

    @Test
    fun `writes one file per post named by id`(@TempDir tempDir: Path) = runTest {
        val posts = listOf(
            Post(userId = 1, id = 1, title = "first", body = "hello"),
            Post(userId = 2, id = 7, title = "second", body = "world"),
        )

        val exitCode = mockedClient(respondingWith = posts).use { http ->
            runExport(http, baseUrl, tempDir, json)
        }

        assertEquals(0, exitCode)
        posts.forEach { post ->
            val file = tempDir.resolve("${post.id}.json")
            assertTrue(file.exists(), "expected $file to exist")
            assertEquals(post, json.decodeFromString<Post>(file.readText()))
        }
    }

    private fun mockedClient(respondingWith: List<Post>): HttpClient {
        val payload = json.encodeToString(respondingWith)
        val engine = MockEngine {
            respond(
                content = ByteReadChannel(payload),
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        }
        return HttpClient(engine) { install(ContentNegotiation) { json(json) } }
    }
}
