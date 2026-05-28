package com.dawidpawliczek4

import kotlinx.serialization.json.Json
import java.nio.file.Path
import kotlin.io.path.createDirectories
import kotlin.io.path.writeText

class PostStorageServiceImpl(
    private val outputDir: Path, private val json: Json
) : PostStorageService {

    override fun save(post: Post) {
        outputDir.createDirectories()
        val file = outputDir.resolve("${post.id}.json")
        file.writeText(json.encodeToString(post))
    }
}