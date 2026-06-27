package com.mihajlo.musiclibrarydb.data.db;

import android.provider.BaseColumns;

/** Definiše shemu (imena tabela/kolona) na jednom mjestu. */
public final class MusicContract {

    private MusicContract() {}

    public static final String DB_NAME = "music_library.db";
    public static final int DB_VERSION = 1;

    public static final class UserTable implements BaseColumns {
        public static final String TABLE = "users";
        public static final String COL_USERNAME = "username";
        public static final String COL_PASSWORD_HASH = "password_hash";

        public static final String SQL_CREATE =
                "CREATE TABLE " + TABLE + " (" +
                        _ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        COL_USERNAME + " TEXT UNIQUE NOT NULL, " +
                        COL_PASSWORD_HASH + " TEXT NOT NULL" +
                        ");";

        public static final String SQL_DROP = "DROP TABLE IF EXISTS " + TABLE;
    }

    public static final class ArtistTable implements BaseColumns {
        public static final String TABLE = "artists";
        public static final String COL_NAME = "name";

        public static final String SQL_CREATE =
                "CREATE TABLE " + TABLE + " (" +
                        _ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        COL_NAME + " TEXT UNIQUE NOT NULL" +
                        ");";

        public static final String SQL_DROP = "DROP TABLE IF EXISTS " + TABLE;
    }

    public static final class GenreTable implements BaseColumns {
        public static final String TABLE = "genres";
        public static final String COL_NAME = "name";

        public static final String SQL_CREATE =
                "CREATE TABLE " + TABLE + " (" +
                        _ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        COL_NAME + " TEXT UNIQUE NOT NULL" +
                        ");";

        public static final String SQL_DROP = "DROP TABLE IF EXISTS " + TABLE;
    }

    public static final class SongTable implements BaseColumns {
        public static final String TABLE = "songs";
        public static final String COL_TITLE = "title";
        public static final String COL_ARTIST_ID = "artist_id";
        public static final String COL_GENRE_ID = "genre_id";
        public static final String COL_YEAR = "year";         // opcionalno
        public static final String COL_DURATION = "duration"; // sekunde, opcionalno

        public static final String SQL_CREATE =
                "CREATE TABLE " + TABLE + " (" +
                        _ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        COL_TITLE + " TEXT NOT NULL, " +
                        COL_ARTIST_ID + " INTEGER NOT NULL, " +
                        COL_GENRE_ID + " INTEGER NOT NULL, " +
                        COL_YEAR + " INTEGER, " +
                        COL_DURATION + " INTEGER, " +
                        "FOREIGN KEY(" + COL_ARTIST_ID + ") REFERENCES " + ArtistTable.TABLE + "(" + ArtistTable._ID + ") ON DELETE RESTRICT, " +
                        "FOREIGN KEY(" + COL_GENRE_ID + ") REFERENCES " + GenreTable.TABLE + "(" + GenreTable._ID + ") ON DELETE RESTRICT" +
                        ");";

        public static final String SQL_INDEX_TITLE =
                "CREATE INDEX IF NOT EXISTS idx_songs_title ON " + TABLE + "(" + COL_TITLE + ");";

        public static final String SQL_DROP = "DROP TABLE IF EXISTS " + TABLE;
    }

    public static final class PlaylistTable implements BaseColumns {
        public static final String TABLE = "playlists";
        public static final String COL_NAME = "name";
        public static final String COL_DESC = "description";

        public static final String SQL_CREATE =
                "CREATE TABLE " + TABLE + " (" +
                        _ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        COL_NAME + " TEXT UNIQUE NOT NULL, " +
                        COL_DESC + " TEXT" +
                        ");";

        public static final String SQL_DROP = "DROP TABLE IF EXISTS " + TABLE;
    }

    public static final class PlaylistSongTable {
        public static final String TABLE = "playlist_songs";
        public static final String COL_PLAYLIST_ID = "playlist_id";
        public static final String COL_SONG_ID = "song_id";

        public static final String SQL_CREATE =
                "CREATE TABLE " + TABLE + " (" +
                        COL_PLAYLIST_ID + " INTEGER NOT NULL, " +
                        COL_SONG_ID + " INTEGER NOT NULL, " +
                        "PRIMARY KEY (" + COL_PLAYLIST_ID + ", " + COL_SONG_ID + "), " +
                        "FOREIGN KEY(" + COL_PLAYLIST_ID + ") REFERENCES " + PlaylistTable.TABLE + "(" + PlaylistTable._ID + ") ON DELETE CASCADE, " +
                        "FOREIGN KEY(" + COL_SONG_ID + ") REFERENCES " + SongTable.TABLE + "(" + SongTable._ID + ") ON DELETE CASCADE" +
                        ");";

        public static final String SQL_DROP = "DROP TABLE IF EXISTS " + TABLE;
    }
}
