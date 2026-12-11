package com.example.data.repository

import android.content.Context
import android.content.Intent
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.OpenableColumns
import com.example.R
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
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

class MusicRepository(
    private val context: Context,
    private val dao: SonaraDao
) {
    val allSongs: Flow<List<Song>> = dao.observeAllSongs().map { entities ->
        if (entities.isEmpty()) SonaraCatalog.initialSongs(context)
        else entities.map { it.toDomain() }
    }

    val recentlyPlayed: Flow<List<Song>> = dao.observeRecentlyPlayed().map { entities ->
        if (entities.isEmpty()) SonaraCatalog.initialSongs(context).take(5)
        else entities.map { it.toDomain() }
    }

    val playlists: Flow<List<Playlist>> = dao.observePlaylistsWithSongs().map { list ->
        if (list.isEmpty()) {
            SonaraCatalog.initialPlaylists()
        } else {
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

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        if (dao.countSongs() == 0) {
            val songs = SonaraCatalog.initialSongs(context)
            dao.insertSongs(songs.map { it.toEntity() })
            val playlists = SonaraCatalog.initialPlaylists()
            playlists.forEach { pl ->
                dao.insertPlaylist(
                    PlaylistEntity(
                        id = pl.id,
                        name = pl.name,
                        description = pl.description,
                        coverResId = pl.coverResId,
                        coverUri = pl.coverUri,
                        createdAt = pl.createdAt
                    )
                )
                dao.insertCrossRefs(
                    pl.songIds.mapIndexed { idx, songId ->
                        PlaylistSongCrossRef(
                            playlistId = pl.id,
                            songId = songId,
                            sortOrder = idx
                        )
                    }
                )
            }
        }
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
                coverResId = if (songIds.isEmpty()) R.drawable.img_cover_velvet_orbit_1796965740442 else null,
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
            var artist = "Local Artist"
            var album = "Device Audio"
            var durationMs = 180_000L
            val songId = "local_${UUID.randomUUID().toString().take(8)}"
            var savedArtUri: String? = null
            try {
                retriever.setDataSource(context, uri)
                rawTitle = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)
                artist = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST)
                    ?.takeIf { it.isNotBlank() } ?: "Local Artist"
                album = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUM)
                    ?.takeIf { it.isNotBlank() } ?: "Device Audio"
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

            val seed = abs(title.hashCode())
            val waveform = List(56) { idx ->
                val base = 0.35f + 0.55f * abs(sin((idx + seed % 17) * PI / 7.5)).toFloat()
                base.coerceIn(0.22f, 1.0f)
            }

            val song = Song(
                id = songId,
                title = title,
                artist = artist,
                album = album,
                category = SongCategory.CHILL,
                durationMs = durationMs,
                bpm = 100,
                audioUri = uri.toString(),
                artworkResId = if (savedArtUri == null) R.drawable.img_cover_midnight_echo_1796965742091 else null,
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
        val category = runCatching { SongCategory.valueOf(categoryName) }.getOrDefault(SongCategory.CHILL)
        val peaks = waveformCsv.split(",").mapNotNull { it.toFloatOrNull() }
            .ifEmpty { List(56) { 0.5f } }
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
