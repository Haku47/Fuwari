package io.github.haku47.fuwari.data.model

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable

@Immutable
@Serializable
data class KeigoLabPackDto(
    val version: Int = 1,
    val entries: List<KeigoLabEntryDto> = emptyList()
)

@Immutable
@Serializable
data class KeigoLabEntryDto(
    val id: String,
    val baseVerb: String,
    val meaningEn: String = "",
    val meaningId: String = "",
    val teineigo: String = "",
    val sonkeigo: String = "",
    val kenjougo: String = "",
    val exampleJp: String = "",
    val exampleEn: String = "",
    val exampleId: String = ""
)
