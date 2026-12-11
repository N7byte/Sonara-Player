package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        SongEntity::class,
        PlaylistEntity::class,
        PlaylistSongCrossRef::class
    ],
    version = 1,
    exportSchema = false
)
abstract class SonaraDatabase : RoomDatabase() {
    abstract fun sonaraDao(): SonaraDao

    companion object {
        @Volatile
        private var INSTANCE: SonaraDatabase? = null

        fun getInstance(context: Context): SonaraDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SonaraDatabase::class.java,
                    "sonara_music.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
