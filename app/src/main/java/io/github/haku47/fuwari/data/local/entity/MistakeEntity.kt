package io.github.haku47.fuwari.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "mistakes")
data class MistakeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val exerciseId: String,
    val lessonId: String,
    val jlptLevel: String,
    val prompt: String,
    val correctAnswer: String,
    val exerciseType: String,
    val payloadJson: String,
    val timestampMillis: Long
)
