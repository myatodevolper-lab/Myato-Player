package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.R
import com.example.data.model.Playlist
import com.example.data.model.PlaylistSongCrossRef
import com.example.data.model.Song
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [Song::class, Playlist::class, PlaylistSongCrossRef::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun songDao(): SongDao
    abstract fun playlistDao(): PlaylistDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "myatomusic_database"
                )
                    .addCallback(DatabaseCallback(context.applicationContext, scope))
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback(
            private val context: Context,
            private val scope: CoroutineScope
        ) : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    scope.launch(Dispatchers.IO) {
                        populateInitialData(database, context)
                    }
                }
            }

            private suspend fun populateInitialData(database: AppDatabase, context: Context) {
                val playlistDao = database.playlistDao()
                val songDao = database.songDao()

                // 1. Create default smart playlist "Músicas Curtidas"
                playlistDao.insertPlaylist(
                    Playlist(
                        name = "Músicas Curtidas",
                        description = "Todas as suas faixas favoritas em um só lugar.",
                        coverColorHex = "#E50914",
                        coverIconName = "favorite",
                        isSystem = true
                    )
                )

                // 2. Create sample anime themes playlist
                val boxerPlaylistId = playlistDao.insertPlaylist(
                    Playlist(
                        name = "The Boxer — Sound Experience",
                        description = "Trilha sonora sombria e intensa inspirada em Yu.",
                        coverColorHex = "#E50914",
                        coverIconName = "boxing",
                        isSystem = false
                    )
                )

                // 3. Pre-populate bundled high-quality tracks
                val pkgName = context.packageName
                val sampleSongs = listOf(
                    Song(
                        title = "Yu's Awakening (Ring of Shadows)",
                        artist = "Myato Boxer Beats",
                        album = "The Boxer: Champion's Requiem",
                        durationMs = 29500L,
                        sourceUri = "android.resource://$pkgName/${R.raw.track_the_boxer_theme}",
                        isFavorite = true,
                        fileSizeBytes = 5200000L,
                        format = "WAV",
                        isBundled = true
                    ),
                    Song(
                        title = "Shadow Monarch Arise",
                        artist = "Sung Jin-Woo Domain",
                        album = "Solo Leveling Vibes Vol. 1",
                        durationMs = 31000L,
                        sourceUri = "android.resource://$pkgName/${R.raw.track_shadow_monarch}",
                        isFavorite = true,
                        fileSizeBytes = 5460000L,
                        format = "WAV",
                        isBundled = true
                    ),
                    Song(
                        title = "Infinite Void (Gojo Domain)",
                        artist = "Jujutsu Sorcerers",
                        album = "Cursed Energy Session",
                        durationMs = 27800L,
                        sourceUri = "android.resource://$pkgName/${R.raw.track_jujutsu_domain}",
                        isFavorite = false,
                        fileSizeBytes = 4900000L,
                        format = "WAV",
                        isBundled = true
                    ),
                    Song(
                        title = "Elven Journey Beyond Time",
                        artist = "Frieren Mage Ensemble",
                        album = "Aura of Magic",
                        durationMs = 40000L,
                        sourceUri = "android.resource://$pkgName/${R.raw.track_frieren_journey}",
                        isFavorite = false,
                        fileSizeBytes = 7050000L,
                        format = "WAV",
                        isBundled = true
                    )
                )

                val insertedIds = songDao.insertSongs(sampleSongs)
                insertedIds.forEachIndexed { index, songId ->
                    playlistDao.insertPlaylistSongCrossRef(
                        PlaylistSongCrossRef(
                            playlistId = boxerPlaylistId,
                            songId = songId,
                            orderIndex = index
                        )
                    )
                }
            }
        }
    }
}
