package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "songs")
data class Song(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val artist: String,
    val album: String,
    val durationMs: Long,
    val sourceUri: String,
    val albumArtUri: String? = null,
    val isFavorite: Boolean = false,
    val dateAdded: Long = System.currentTimeMillis(),
    val fileSizeBytes: Long = 0L,
    val format: String = "MP3",
    val playCount: Int = 0,
    val lastPlayed: Long = 0L,
    val isBundled: Boolean = false
)
