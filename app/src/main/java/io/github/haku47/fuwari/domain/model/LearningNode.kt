package io.github.haku47.fuwari.domain.model

import androidx.compose.runtime.Immutable
import kotlinx.collections.immutable.ImmutableList

enum class LessonNodeStatus {
    LOCKED,
    CURRENT,
    COMPLETED,
    LEGENDARY
}

@Immutable
data class LessonNode(
    val id: String,
    val unitId: String,
    val jlptLevel: String,
    val orderIndex: Int,
    val titleEn: String,
    val titleId: String,
    val xpReward: Int,
    val status: LessonNodeStatus
)

@Immutable
data class UnitItem(
    val id: String,
    val jlptLevel: String,
    val orderIndex: Int,
    val titleEn: String,
    val titleId: String,
    val descriptionEn: String,
    val descriptionId: String,
    val guidebookEn: String,
    val guidebookId: String,
    val bannerColorHex: String,
    val lessons: ImmutableList<LessonNode>
)
