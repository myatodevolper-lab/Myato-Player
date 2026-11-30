package com.example.data.repository

import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import com.example.data.db.PlaylistDao
import com.example.data.db.SongDao
import com.example.data.model.Playlist
import com.example.data.model.PlaylistSongCrossRef
import com.example.data.model.Song
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File

class MusicRepository(
    private val songDao: SongDao,
    private val playlistDao: PlaylistDao,
    private val context: Context
) {
    val allSongs: Flow<List<Song>> = songDao.getAllSongs()
    val favoriteSongs: Flow<List<Song>> = songDao.getFavoriteSongs()
    val recentlyAddedSongs: Flow<List<Song>> = songDao.getRecentlyAddedSongs()
    val recentlyPlayedSongs: Flow<List<Song>> = songDao.getRecentlyPlayedSongs()
    val allPlaylists: Flow<List<Playlist>> = playlistDao.getAllPlaylists()
    val totalStorageUsed: Flow<Long?> = songDao.getTotalStorageUsed()

    fun searchSongs(query: String): Flow<List<Song>> = songDao.searchSongs(query)

    fun getSongsForPlaylist(playlistId: Long): Flow<List<Song>> =
        playlistDao.getSongsForPlaylist(playlistId)

    suspend fun getSongById(id: Long): Song? = songDao.getSongById(id)

    suspend fun toggleFavorite(song: Song) = withContext(Dispatchers.IO) {
        songDao.updateFavorite(song.id, !song.isFavorite)
    }

    suspend fun recordPlay(songId: Long) = withContext(Dispatchers.IO) {
        songDao.recordPlay(songId)
    }

    suspend fun deleteSong(song: Song) = withContext(Dispatchers.IO) {
        songDao.deleteSong(song)
    }

    suspend fun updateSong(song: Song) = withContext(Dispatchers.IO) {
        songDao.updateSong(song)
    }

    suspend fun createPlaylist(name: String, description: String, colorHex: String): Long =
        withContext(Dispatchers.IO) {
            playlistDao.insertPlaylist(
                Playlist(
                    name = name,
                    description = description,
                    coverColorHex = colorHex,
                    isSystem = false
                )
            )
        }

    suspend fun updatePlaylist(playlist: Playlist) = withContext(Dispatchers.IO) {
        playlistDao.updatePlaylist(playlist)
    }

    suspend fun deletePlaylist(playlistId: Long) = withContext(Dispatchers.IO) {
        playlistDao.deletePlaylistById(playlistId)
    }

    suspend fun duplicatePlaylist(playlist: Playlist, originalSongs: List<Song>) =
        withContext(Dispatchers.IO) {
            val newId = playlistDao.insertPlaylist(
                playlist.copy(
                    id = 0,
                    name = "${playlist.name} (Cópia)",
                    createdAt = System.currentTimeMillis()
                )
            )
            originalSongs.forEachIndexed { index, song ->
                playlistDao.insertPlaylistSongCrossRef(
                    PlaylistSongCrossRef(
                        playlistId = newId,
                        songId = song.id,
                        orderIndex = index
                    )
                )
            }
        }

    suspend fun addSongToPlaylist(playlistId: Long, songId: Long, orderIndex: Int = 0) =
        withContext(Dispatchers.IO) {
            playlistDao.insertPlaylistSongCrossRef(
                PlaylistSongCrossRef(
                    playlistId = playlistId,
                    songId = songId,
                    orderIndex = orderIndex
                )
            )
        }

    suspend fun removeSongFromPlaylist(playlistId: Long, songId: Long) =
        withContext(Dispatchers.IO) {
            playlistDao.removeSongFromPlaylist(playlistId, songId)
        }

    /**
     * Import local audio files from device via Uri (from DocumentPicker / OpenMultipleDocuments)
     */
    suspend fun importAudioUris(uris: List<Uri>): List<Song> = withContext(Dispatchers.IO) {
        val importedSongs = mutableListOf<Song>()
        val retriever = MediaMetadataRetriever()

        for (uri in uris) {
            try {
                // Try to take persistable URI permission if available
                try {
                    context.contentResolver.takePersistableUriPermission(
                        uri,
                        android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                } catch (_: Exception) {
                    // Not a tree/document URI or already granted
                }

                retriever.setDataSource(context, uri)

                val title = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)
                    ?: getFilenameFromUri(uri)
                val artist = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST)
                    ?: "Artista Desconhecido"
                val album = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUM)
                    ?: "Álbum Desconhecido"
                val durationStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                val durationMs = durationStr?.toLongOrNull() ?: 0L

                val mimeType = context.contentResolver.getType(uri) ?: "audio/mpeg"
                val format = when {
                    mimeType.contains("wav", ignoreCase = true) || uri.toString().endsWith(".wav", true) -> "WAV"
                    mimeType.contains("flac", ignoreCase = true) || uri.toString().endsWith(".flac", true) -> "FLAC"
                    mimeType.contains("ogg", ignoreCase = true) || uri.toString().endsWith(".ogg", true) -> "OGG"
                    mimeType.contains("aac", ignoreCase = true) || uri.toString().endsWith(".aac", true) -> "AAC"
                    mimeType.contains("m4a", ignoreCase = true) || uri.toString().endsWith(".m4a", true) -> "M4A"
                    else -> "MP3"
                }

                var fileSize = 0L
                try {
                    context.contentResolver.openFileDescriptor(uri, "r")?.use { pfd ->
                        fileSize = pfd.statSize
                    }
                } catch (_: Exception) {
                    fileSize = 4000000L // Approx fallback
                }

                val song = Song(
                    title = title,
                    artist = artist,
                    album = album,
                    durationMs = durationMs,
                    sourceUri = uri.toString(),
                    isFavorite = false,
                    fileSizeBytes = fileSize,
                    format = format,
                    isBundled = false
                )

                val id = songDao.insertSong(song)
                importedSongs.add(song.copy(id = id))
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        try {
            retriever.release()
        } catch (_: Exception) {}

        importedSongs
    }

    private fun getFilenameFromUri(uri: Uri): String {
        var result = uri.lastPathSegment ?: "Faixa de Áudio"
        if (result.contains("/")) {
            result = result.substringAfterLast("/")
        }
        return result.substringBeforeLast(".")
    }
}
