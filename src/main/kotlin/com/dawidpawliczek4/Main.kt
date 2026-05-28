package com.dawidpawliczek4

import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.Url
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import java.nio.file.Path
import kotlin.system.exitProcess

private const val DEFAULT_BASE_URL = "https://jsonplaceholder.typicode.com/"
private const val DEFAULT_OUTPUT_DIR = "output"

suspend fun main(args: Array<String>) {
    val outputDir = Path.of(args.getOrNull(0) ?: DEFAULT_OUTPUT_DIR)
    val baseUrl = Url(args.getOrNull(1) ?: DEFAULT_BASE_URL)
    val json = buildJson()
    val httpClient = buildHttpClient(json)

    val exitCode = httpClient.use {
        runExport(it, baseUrl, outputDir, json)
    }

    if (exitCode != 0) exitProcess(exitCode)
}

internal suspend fun runExport(
    httpClient: HttpClient,
    baseUrl: Url,
    outputDir: Path,
    json: Json,
): Int {
    val client = PostApiServiceImpl(httpClient, baseUrl)
    val storage = PostStorageServiceImpl(outputDir, json)

    val posts = runCatching { client.fetchPosts() }
        .getOrElse {
            System.err.println("Failed to fetch posts: ${it.message}")
            return 1
        }

    val failed = posts.count { post ->
        runCatching { storage.save(post) }
            .onFailure { System.err.println("Failed post ${post.id}: ${it.message}") }
            .isFailure
    }

    println("Saved: ${posts.size - failed} posts")
    return if (failed > 0) 1 else 0
}

private fun buildJson() = Json {
    ignoreUnknownKeys = true
    prettyPrint = true
}

private fun buildHttpClient(json: Json) = HttpClient(CIO) {
    install(ContentNegotiation) {
        json(json)
    }
}