package com.mihajlo.musiclibrarydb.data.db;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class MusicDbHelper extends SQLiteOpenHelper {

    public MusicDbHelper(Context context) {
        super(context, MusicContract.DB_NAME, null, MusicContract.DB_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        // radi boljeg integriteta veza:
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // redoslijed je bitan zbog FK:
        db.execSQL(MusicContract.UserTable.SQL_CREATE);
        db.execSQL(MusicContract.ArtistTable.SQL_CREATE);
        db.execSQL(MusicContract.GenreTable.SQL_CREATE);
        db.execSQL(MusicContract.SongTable.SQL_CREATE);
        db.execSQL(MusicContract.SongTable.SQL_INDEX_TITLE);
        db.execSQL(MusicContract.PlaylistTable.SQL_CREATE);
        db.execSQL(MusicContract.PlaylistSongTable.SQL_CREATE);

        seed(db);
    }

    private void seed(SQLiteDatabase db) {
        // Minimalni seed da imamo podatke za listanje/pretragu:
        db.execSQL("INSERT INTO " + MusicContract.ArtistTable.TABLE + " (" + MusicContract.ArtistTable.COL_NAME + ") VALUES ('Daft Punk'),('Hans Zimmer'),('Imagine Dragons');");
        db.execSQL("INSERT INTO " + MusicContract.GenreTable.TABLE + " (" + MusicContract.GenreTable.COL_NAME + ") VALUES ('Electronic'),('Soundtrack'),('Rock');");
        db.execSQL("INSERT INTO " + MusicContract.SongTable.TABLE + " (" +
                MusicContract.SongTable.COL_TITLE + "," +
                MusicContract.SongTable.COL_ARTIST_ID + "," +
                MusicContract.SongTable.COL_GENRE_ID + "," +
                MusicContract.SongTable.COL_YEAR + "," +
                MusicContract.SongTable.COL_DURATION +
                ") VALUES " +
                "('Get Lucky', 1, 1, 2013, 248)," +
                "('Time', 2, 2, 2010, 270)," +
                "('Believer', 3, 3, 2017, 204);");

        db.execSQL("INSERT INTO " + MusicContract.PlaylistTable.TABLE + " (" + MusicContract.PlaylistTable.COL_NAME + "," + MusicContract.PlaylistTable.COL_DESC + ") " +
                "VALUES ('Favorites','Initial demo playlist');");

        // mapiramo pjesme u playlistu #1
        db.execSQL("INSERT INTO " + MusicContract.PlaylistSongTable.TABLE + " (" +
                MusicContract.PlaylistSongTable.COL_PLAYLIST_ID + "," +
                MusicContract.PlaylistSongTable.COL_SONG_ID + ") VALUES (1,1),(1,2);");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Za sada najjednostavnije (zadak 2, bez migracija):
        db.execSQL(MusicContract.PlaylistSongTable.SQL_DROP);
        db.execSQL(MusicContract.PlaylistTable.SQL_DROP);
        db.execSQL(MusicContract.SongTable.SQL_DROP);
        db.execSQL(MusicContract.GenreTable.SQL_DROP);
        db.execSQL(MusicContract.ArtistTable.SQL_DROP);
        db.execSQL(MusicContract.UserTable.SQL_DROP);
        onCreate(db);
    }
}
