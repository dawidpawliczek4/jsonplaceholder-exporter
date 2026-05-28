package com.dawidpawliczek4

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.http.Url
import io.ktor.http.appendPathSegments
import io.ktor.http.takeFrom

class PostApiServiceImpl(
    private val httpClient: HttpClient,
    private val baseUrl: Url
) : PostApiService {

    override suspend fun fetchPosts(): List<Post> = httpClient.get {
        url {
            takeFrom(baseUrl)
            appendPathSegments("posts")
        }
    }.body<List<Post>>()
}