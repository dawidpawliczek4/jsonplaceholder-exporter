package com.dawidpawliczek4

interface PostApiService {
    suspend fun fetchPosts(): List<Post>
}