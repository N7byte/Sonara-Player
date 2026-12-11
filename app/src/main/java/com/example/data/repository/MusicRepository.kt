package com.example.data.repository

import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.MediaStore
import android.provider.OpenableColumns
import com.example.data.local.PlaylistEntity
import com.example.data.local.PlaylistSongCrossRef
import com.example.data.local.SonaraCatalog
import com.example.data.local.SonaraDao
import com.example.data.local.SongEntity
import com.example.domain.model.Album
import com.example.domain.model.Artist
import com.example.domain.model.Playlist
import com.example.domain.model.Song
import com.example.domain.model.SongCategory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

class MusicRepository(
    private val context: Context,
    private val dao: SonaraDao
) {
    val allSongs: Flow<List<Song>> = dao.observeAllSongs().map { entities ->
        entities.map { it.toDomain() }
    }

    val recentlyPlayed: Flow<List<Song>> = dao.observeRecentlyPlayed().map { entities ->
        entities.map { it.toDomain() }
    }

    val playlists: Flow<List<Playlist>> = dao.observePlaylistsWithSongs().map { list ->
        list.map { item ->
            Playlist(
                id = item.playlist.id,
                name = item.playlist.name,
                description = item.playlist.description,
                songIds = item.songs.map { it.id },
                coverResId = item.playlist.coverResId ?: item.songs.firstOrNull()?.artworkResId,
                coverUri = item.playlist.coverUri ?: item.songs.firstOrNull()?.artworkUri,
                createdAt = item.playlist.createdAt
            )
        }
    }

    val albums: Flow<List<Album>> = allSongs.map { songs ->
        songs.groupBy { it.album }.map { (albumName, albumSongs) ->
            Album(
                name = albumName,
                artist = albumSongs.firstOrNull()?.artist.orEmpty(),
                artworkResId = albumSongs.firstOrNull { it.artworkResId != null }?.artworkResId,
                artworkUri = albumSongs.firstOrNull { it.artworkUri != null }?.artworkUri,
                songs = albumSongs
            )
        }
    }

    val artists: Flow<List<Artist>> = allSongs.map { songs ->
        songs.groupBy { it.artist }.map { (artistName, artistSongs) ->
            Artist(
                name = artistName,
                songCount = artistSongs.size,
                artworkResId = artistSongs.firstOrNull { it.artworkResId != null }?.artworkResId,
                artworkUri = artistSongs.firstOrNull { it.artworkUri != null }?.artworkUri,
                songs = artistSongs
            )
        }
    }

    suspend fun removeDemoData() = withContext(Dispatchers.IO) {
        dao.deleteLegacyDemoCrossRefs()
        dao.deleteLegacyDemoSongs()
        dao.deleteLegacyDemoPlaylists()
    }

    suspend fun syncDeviceAudioLibrary(): List<Song> = withContext(Dispatchers.IO) {
        val existingById = dao.getAllSongsOnce().associateBy { it.id }
        val discovered = mutableListOf<Song>()

        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.ALBUM_ID,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.DISPLAY_NAME
        )

        val selection = "(${MediaStore.Audio.Media.IS_MUSIC} != 0 OR ${MediaStore.Audio.Media.MIME_TYPE} = ? OR ${MediaStore.Audio.Media.DISPLAY_NAME} LIKE ?) AND ${MediaStore.Audio.Media.DURATION} >= ?"
        val selectionArgs = arrayOf("audio/mpeg", "%.mp3", "5000")
        val sortOrder = "${MediaStore.Audio.Media.DATE_ADDED} DESC"

        runCatching {
            context.contentResolver.query(
                MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                projection,
                selection,
                selectionArgs,
                sortOrder
            )?.use { cursor ->
                val idCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
                val titleCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
                val artistCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
                val albumCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
                val albumIdCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
                val durationCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
                val nameCol = cursor.getColumnIndex(MediaStore.Audio.Media.DISPLAY_NAME)

                val albumArtBaseUri = Uri.parse("content://media/external/audio/albumart")

                while (cursor.moveToNext()) {
                    val mediaId = cursor.getLong(idCol)
                    val songId = "device_$mediaId"
                    val displayName = if (nameCol >= 0) cursor.getString(nameCol).orEmpty() else ""
                    val rawTitle = cursor.getString(titleCol).orEmpty().trim()
                    val title = rawTitle.ifBlank {
                        displayName.substringBeforeLast('.').ifBlank { "Track $mediaId" }
                    }
                    val rawArtist = cursor.getString(artistCol).orEmpty().trim()
                    val artist = if (rawArtist.isBlank() || rawArtist.equals("<unknown>", ignoreCase = true)) {
                        "Unknown Artist"
                    } else rawArtist
                    val rawAlbum = cursor.getString(albumCol).orEmpty().trim()
                    val album = if (rawAlbum.isBlank() || rawAlbum.equals("<unknown>", ignoreCase = true)) {
                        "Phone Music"
                    } else rawAlbum
                    val albumId = cursor.getLong(albumIdCol)
                    val durationMs = cursor.getLong(durationCol).coerceAtLeast(5_000L)

                    val audioUri = ContentUris.withAppendedId(
                        MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                        mediaId
                    ).toString()
                    val artworkUri = if (albumId > 0L) {
                        ContentUris.withAppendedId(albumArtBaseUri, albumId).toString()
                    } else null

                    val previous = existingById[songId]
                    val category = previous?.categoryName?.let {
                        runCatching { SongCategory.valueOf(it) }.getOrNull()
                    } ?: SonaraCatalog.inferCategory(title, artist, album)

                    discovered.add(
                        Song(
                            id = songId,
                            title = title,
                            artist = artist,
                            album = album,
                            category = category,
                            durationMs = durationMs,
                            bpm = previous?.bpm ?: (88 + kotlin.math.abs(title.hashCode()) % 42),
                            audioUri = audioUri,
                            artworkResId = null,
                            artworkUri = artworkUri,
                            waveformPeaks = SonaraCatalog.generateWaveformPeaks(songId + title),
                            isLiked = previous?.isLiked ?: false,
                            lastPlayedAt = previous?.lastPlayedAt ?: 0L,
                            playCount = previous?.playCount ?: 0
                        )
                    )
                }
            }
        }

        val discoveredIds = discovered.map { it.id }.toSet()
        val staleDeviceIds = existingById.keys.filter { it.startsWith("device_") && it !in discoveredIds }
        if (staleDeviceIds.isNotEmpty()) {
            dao.deleteRefsForSongs(staleDeviceIds)
            dao.deleteSongsByIds(staleDeviceIds)
        }
        if (discovered.isNotEmpty()) {
            dao.insertSongs(discovered.map { it.toEntity() })
        }

        discovered
    }

    suspend fun toggleLike(songId: String, currentlyLiked: Boolean) {
        dao.updateLiked(songId, !currentlyLiked)
    }

    suspend fun recordPlay(songId: String) {
        dao.recordPlay(songId, System.currentTimeMillis())
    }

    suspend fun createPlaylist(
        name: String,
        description: String,
        songIds: List<String>
    ) {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return
        val id = "pl_${UUID.randomUUID().toString().take(8)}"
        val now = System.currentTimeMillis()
        dao.insertPlaylist(
            PlaylistEntity(
                id = id,
                name = cleanName,
                description = description.ifBlank { "Custom Sonara playlist" },
                coverResId = null,
                coverUri = null,
                createdAt = now
            )
        )
        if (songIds.isNotEmpty()) {
            dao.insertCrossRefs(
                songIds.mapIndexed { index, sId ->
                    PlaylistSongCrossRef(playlistId = id, songId = sId, sortOrder = index)
                }
            )
        }
    }

    suspend fun addSongToPlaylist(playlistId: String, songId: String) {
        dao.insertCrossRef(
            PlaylistSongCrossRef(
                playlistId = playlistId,
                songId = songId,
                sortOrder = (System.currentTimeMillis() % 10_000).toInt()
            )
        )
    }

    suspend fun deletePlaylist(playlistId: String) {
        dao.deleteRefsForPlaylist(playlistId)
        dao.deletePlaylistById(playlistId)
    }

    suspend fun importLocalAudio(uri: Uri): Song? = withContext(Dispatchers.IO) {
        runCatching {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            val retriever = MediaMetadataRetriever()
            var rawTitle: String? = null
            var artist = "Unknown Artist"
            var album = "Phone Music"
            var durationMs = 180_000L
            val songId = "local_${UUID.randomUUID().toString().take(8)}"
            var savedArtUri: String? = null
            try {
                retriever.setDataSource(context, uri)
                rawTitle = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)
                artist = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST)
                    ?.takeIf { it.isNotBlank() } ?: "Unknown Artist"
                album = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUM)
                    ?.takeIf { it.isNotBlank() } ?: "Phone Music"
                durationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                    ?.toLongOrNull()?.coerceAtLeast(1_000L) ?: 180_000L

                val embeddedPic = retriever.embeddedPicture
                if (embeddedPic != null && embeddedPic.isNotEmpty()) {
                    val artFile = File(context.cacheDir, "art_$songId.jpg")
                    artFile.writeBytes(embeddedPic)
                    savedArtUri = Uri.fromFile(artFile).toString()
                }
            } finally {
                runCatching { retriever.release() }
            }

            val fileName = resolveDisplayName(uri)
            val title = rawTitle?.takeIf { it.isNotBlank() }
                ?: fileName.substringBeforeLast('.').ifBlank { "Imported Track" }

            val waveform = SonaraCatalog.generateWaveformPeaks(songId + title)

            val song = Song(
                id = songId,
                title = title,
                artist = artist,
                album = album,
                category = SonaraCatalog.inferCategory(title, artist, album),
                durationMs = durationMs,
                bpm = 100,
                audioUri = uri.toString(),
                artworkResId = null,
                artworkUri = savedArtUri,
                waveformPeaks = waveform,
                isLiked = false,
                lastPlayedAt = System.currentTimeMillis(),
                playCount = 0
            )
            dao.insertSong(song.toEntity())
            song
        }.getOrNull()
    }

    private fun resolveDisplayName(uri: Uri): String {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) return cursor.getString(idx) ?: "Audio Track"
                }
            }
        return "Audio Track"
    }

    private fun SongEntity.toDomain(): Song {
        val category = runCatching { SongCategory.valueOf(categoryName) }.getOrDefault(SongCategory.POP)
        val peaks = waveformCsv.split(",").mapNotNull { it.toFloatOrNull() }
            .ifEmpty { SonaraCatalog.generateWaveformPeaks(id + title) }
        return Song(
            id = id,
            title = title,
            artist = artist,
            album = album,
            category = category,
            durationMs = durationMs,
            bpm = bpm,
            audioUri = audioUri,
            artworkResId = artworkResId,
            artworkUri = artworkUri,
            waveformPeaks = peaks,
            isLiked = isLiked,
            lastPlayedAt = lastPlayedAt,
            playCount = playCount
        )
    }

    private fun Song.toEntity(): SongEntity = SongEntity(
        id = id,
        title = title,
        artist = artist,
        album = album,
        categoryName = category.name,
        durationMs = durationMs,
        bpm = bpm,
        audioUri = audioUri,
        artworkResId = artworkResId,
        artworkUri = artworkUri,
        waveformCsv = waveformPeaks.joinToString(","),
        isLiked = isLiked,
        lastPlayedAt = lastPlayedAt,
        playCount = playCount
    )
}
