package io.github.haku47.fuwari.data.repository

import android.content.Context
import io.github.haku47.fuwari.data.model.GradedStoryDto
import io.github.haku47.fuwari.data.model.StoryPackDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

class StoryRepository(
    private val context: Context,
    private val json: Json
) {
    suspend fun loadStories(): List<GradedStoryDto> = withContext(Dispatchers.IO) {
        context.assets.open("stories/folktales_pack.json").bufferedReader().use { reader ->
            json.decodeFromString<StoryPackDto>(reader.readText()).stories
        }
    }
}
