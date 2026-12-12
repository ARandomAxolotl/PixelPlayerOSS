package com.lostf1sh.pixelplayeross.data.database

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import com.lostf1sh.pixelplayeross.data.model.Song
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "netease_playlists")
data class NeteasePlaylistEntity(
    @PrimaryKey val id: Long,
    val name: String,
    val coverUrl: String?,
    val songCount: Int,
    val lastSyncTime: Long
)

@Entity(tableName = "netease_songs", indices = [Index(value = ["playlistId"])])
data class NeteaseSongEntity(
    @PrimaryKey val id: String,
    val neteaseId: Long,
    val playlistId: Long,
    val title: String,
    val artist: String,
    val album: String,
    val albumId: Long,
    val duration: Long,
    val albumArtUrl: String?,
    val mimeType: String?,
    val bitrate: Int?,
    val dateAdded: Long
)

fun NeteaseSongEntity.toSong() = Song(
    id = "netease_$neteaseId",
    title = title,
    artist = artist,
    artistId = -1L,
    album = album,
    albumId = albumId,
    path = "",
    contentUriString = "netease://$neteaseId",
    albumArtUriString = albumArtUrl,
    duration = duration,
    dateAdded = dateAdded,
    mimeType = mimeType,
    bitrate = bitrate,
    sampleRate = null,
    neteaseId = neteaseId
)

@Dao
interface NeteaseDao {
    @Query("SELECT * FROM netease_playlists ORDER BY name")
    fun getAllPlaylists(): Flow<List<NeteasePlaylistEntity>>

    @Query("SELECT * FROM netease_playlists ORDER BY name")
    suspend fun getAllPlaylistsList(): List<NeteasePlaylistEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlaylist(playlist: NeteasePlaylistEntity)

    @Query("DELETE FROM netease_playlists WHERE id = :playlistId")
    suspend fun deletePlaylist(playlistId: Long)

    @Query("SELECT * FROM netease_songs WHERE playlistId = :playlistId ORDER BY title")
    fun getSongsByPlaylist(playlistId: Long): Flow<List<NeteaseSongEntity>>

    @Query("SELECT * FROM netease_songs ORDER BY title")
    fun getAllNeteaseSongs(): Flow<List<NeteaseSongEntity>>

    @Query("SELECT * FROM netease_songs ORDER BY title")
    suspend fun getAllNeteaseSongsList(): List<NeteaseSongEntity>

    @Query("SELECT * FROM netease_songs WHERE title LIKE '%' || :query || '%' OR artist LIKE '%' || :query || '%'")
    fun searchSongs(query: String): Flow<List<NeteaseSongEntity>>

    @Query("DELETE FROM netease_songs WHERE playlistId = :playlistId")
    suspend fun deleteSongsByPlaylist(playlistId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSongs(songs: List<NeteaseSongEntity>)
}

@Entity(tableName = "gdrive_folders")
data class GDriveFolderEntity(
    @PrimaryKey val id: String,
    val name: String,
    val songCount: Int,
    val lastSyncTime: Long
)

@Entity(tableName = "gdrive_songs", indices = [Index(value = ["folderId"])])
data class GDriveSongEntity(
    @PrimaryKey val id: String,
    val driveFileId: String,
    val folderId: String,
    val title: String,
    val artist: String,
    val album: String,
    val albumId: Long,
    val duration: Long,
    val albumArtUrl: String?,
    val mimeType: String?,
    val bitrate: Int?,
    val fileSize: Long,
    val dateAdded: Long,
    val dateModified: Long
)

fun GDriveSongEntity.toSong() = Song(
    id = "gdrive_$driveFileId",
    title = title,
    artist = artist,
    artistId = -1L,
    album = album,
    albumId = albumId,
    path = "",
    contentUriString = "gdrive://$driveFileId",
    albumArtUriString = albumArtUrl,
    duration = duration,
    dateAdded = dateAdded,
    dateModified = dateModified,
    mimeType = mimeType,
    bitrate = bitrate,
    sampleRate = null
)

@Dao
interface GDriveDao {
    @Query("SELECT * FROM gdrive_folders ORDER BY name")
    fun getAllFolders(): Flow<List<GDriveFolderEntity>>

    @Query("SELECT * FROM gdrive_folders ORDER BY name")
    suspend fun getAllFoldersList(): List<GDriveFolderEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFolder(folder: GDriveFolderEntity)

    @Query("DELETE FROM gdrive_folders WHERE id = :folderId")
    suspend fun deleteFolder(folderId: String)

    @Query("SELECT * FROM gdrive_songs WHERE folderId = :folderId ORDER BY title")
    fun getSongsByFolder(folderId: String): Flow<List<GDriveSongEntity>>

    @Query("SELECT * FROM gdrive_songs ORDER BY title")
    fun getAllGDriveSongs(): Flow<List<GDriveSongEntity>>

    @Query("SELECT * FROM gdrive_songs ORDER BY title")
    suspend fun getAllGDriveSongsList(): List<GDriveSongEntity>

    @Query("DELETE FROM gdrive_songs WHERE folderId = :folderId")
    suspend fun deleteSongsByFolder(folderId: String)

    @Query("DELETE FROM gdrive_songs")
    suspend fun clearAllSongs()

    @Query("DELETE FROM gdrive_folders")
    suspend fun clearAllFolders()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSongs(songs: List<GDriveSongEntity>)
}

@Entity(tableName = "qqmusic_playlists")
data class QqMusicPlaylistEntity(
    @PrimaryKey val id: Long,
    val name: String,
    val coverUrl: String?,
    val songCount: Int,
    val lastSyncTime: Long
)

@Entity(tableName = "qqmusic_songs", indices = [Index(value = ["playlistId"])])
data class QqMusicSongEntity(
    @PrimaryKey val id: String,
    val songMid: String,
    val playlistId: Long,
    val title: String,
    val artist: String,
    val album: String,
    val albumMid: String?,
    val duration: Long,
    val albumArtUrl: String?,
    val mimeType: String?,
    val bitrate: Int?,
    val dateAdded: Long
)

fun QqMusicSongEntity.toSong() = Song(
    id = "qqmusic_$songMid",
    title = title,
    artist = artist,
    artistId = -1L,
    album = album,
    albumId = albumMid?.hashCode()?.toLong() ?: -1L,
    path = "",
    contentUriString = "qqmusic://$songMid",
    albumArtUriString = albumArtUrl,
    duration = duration,
    dateAdded = dateAdded,
    mimeType = mimeType,
    bitrate = bitrate,
    sampleRate = null
)

@Dao
interface QqMusicDao {
    @Query("SELECT * FROM qqmusic_playlists ORDER BY name")
    fun getAllPlaylists(): Flow<List<QqMusicPlaylistEntity>>

    @Query("SELECT * FROM qqmusic_playlists ORDER BY name")
    suspend fun getAllPlaylistsList(): List<QqMusicPlaylistEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlaylist(playlist: QqMusicPlaylistEntity)

    @Query("DELETE FROM qqmusic_playlists WHERE id = :playlistId")
    suspend fun deletePlaylist(playlistId: Long)

    @Query("SELECT * FROM qqmusic_songs WHERE playlistId = :playlistId ORDER BY title")
    fun getSongsByPlaylist(playlistId: Long): Flow<List<QqMusicSongEntity>>

    @Query("SELECT * FROM qqmusic_songs ORDER BY title")
    suspend fun getAllQqMusicSongsList(): List<QqMusicSongEntity>

    @Query("SELECT * FROM qqmusic_songs ORDER BY title")
    fun getAllQqMusicSongs(): Flow<List<QqMusicSongEntity>>

    @Query("DELETE FROM qqmusic_songs WHERE playlistId = :playlistId")
    suspend fun deleteSongsByPlaylist(playlistId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSongs(songs: List<QqMusicSongEntity>)
}

@Entity(
    tableName = "telegram_songs",
    indices = [Index(value = ["fileId"])]
)
data class TelegramSongEntity(
    @PrimaryKey val id: String,
    val chatId: Long,
    val messageId: Long,
    val fileId: Int,
    val filePath: String?,
    val threadId: Long? = null
)

@Entity(tableName = "telegram_channels")
data class TelegramChannelEntity(
    @PrimaryKey val chatId: Long,
    val title: String,
    val username: String?,
    val songCount: Int,
    val lastSyncTime: Long,
    val photoPath: String?
)

@Entity(tableName = "telegram_topics", indices = [Index(value = ["chatId"])])
data class TelegramTopicEntity(
    @PrimaryKey val id: String,
    val chatId: Long,
    val threadId: Long,
    val name: String,
    val iconEmoji: String?,
    @ColumnInfo(defaultValue = "0") val songCount: Int = 0,
    @ColumnInfo(defaultValue = "0") val lastSyncTime: Long = 0L
)

@Dao
interface TelegramDao {
    @Query("SELECT * FROM telegram_channels ORDER BY title COLLATE NOCASE")
    fun getAllChannels(): Flow<List<TelegramChannelEntity>>

    @Query("SELECT * FROM telegram_topics ORDER BY name COLLATE NOCASE")
    fun getAllTopics(): Flow<List<TelegramTopicEntity>>

    @Query("SELECT * FROM telegram_topics WHERE chatId = :chatId")
    suspend fun getTopicsForChannel(chatId: Long): List<TelegramTopicEntity>

    @Query("SELECT * FROM telegram_songs WHERE chatId = :chatId AND threadId IS :threadId")
    suspend fun getSongs(chatId: Long, threadId: Long?): List<TelegramSongEntity>

    @Query("SELECT * FROM telegram_songs WHERE chatId = :chatId")
    suspend fun getSongsForChannel(chatId: Long): List<TelegramSongEntity>

    @Query("SELECT * FROM telegram_songs WHERE id = :songId")
    suspend fun getSongById(songId: String): TelegramSongEntity?

    @Query("SELECT * FROM telegram_songs WHERE fileId = :fileId LIMIT 1")
    suspend fun getSongByFileId(fileId: Int): TelegramSongEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChannel(channel: TelegramChannelEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChannels(channels: List<TelegramChannelEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTopics(topics: List<TelegramTopicEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSongs(songs: List<TelegramSongEntity>)

    @Query("DELETE FROM telegram_channels WHERE chatId = :chatId")
    suspend fun deleteChannel(chatId: Long)

    @Query("DELETE FROM telegram_topics WHERE chatId = :chatId")
    suspend fun deleteTopicsForChannel(chatId: Long)

    @Query("DELETE FROM telegram_songs WHERE chatId = :chatId")
    suspend fun deleteSongsForChannel(chatId: Long)

    @Query("DELETE FROM telegram_songs WHERE chatId = :chatId AND threadId IS NULL")
    suspend fun deleteFlatSongsForChannel(chatId: Long)

    @Query("DELETE FROM telegram_songs WHERE chatId = :chatId AND threadId = :threadId")
    suspend fun deleteSongsForTopic(chatId: Long, threadId: Long)

    @Query("DELETE FROM telegram_channels")
    suspend fun clearChannels()

    @Query("DELETE FROM telegram_topics")
    suspend fun clearTopics()

    @Query("DELETE FROM telegram_songs")
    suspend fun clearSongs()
}
