package com.mihajlo.musiclibrarydb.data.repo;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteConstraintException;
import android.database.sqlite.SQLiteDatabase;

import com.mihajlo.musiclibrarydb.data.db.MusicContract;
import com.mihajlo.musiclibrarydb.data.db.MusicDbHelper;
import com.mihajlo.musiclibrarydb.data.model.Song;

import java.util.ArrayList;
import java.util.List;

public class PlaylistRepository {

    private final MusicDbHelper dbHelper;

    public PlaylistRepository(Context ctx) {
        this.dbHelper = new MusicDbHelper(ctx.getApplicationContext());
    }

    // --- PLAYLIST CRUD ---

    public long insert(String name, String description) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(MusicContract.PlaylistTable.COL_NAME, name);
        cv.put(MusicContract.PlaylistTable.COL_DESC, description);
        try {
            return db.insertOrThrow(MusicContract.PlaylistTable.TABLE, null, cv);
        } catch (SQLiteConstraintException e) {
            return -1; // UNIQUE name
        }
    }

    public boolean update(long id, String name, String description) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(MusicContract.PlaylistTable.COL_NAME, name);
        cv.put(MusicContract.PlaylistTable.COL_DESC, description);
        try {
            int rows = db.update(MusicContract.PlaylistTable.TABLE, cv,
                    MusicContract.PlaylistTable._ID + "=?",
                    new String[]{ String.valueOf(id) });
            return rows > 0;
        } catch (SQLiteConstraintException e) {
            return false;
        }
    }

    public boolean delete(long id) {
        // ON DELETE CASCADE u playlist_songs briše veze
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int rows = db.delete(MusicContract.PlaylistTable.TABLE,
                MusicContract.PlaylistTable._ID + "=?",
                new String[]{ String.valueOf(id) });
        return rows > 0;
    }

    public Cursor getAllCursor() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String[] cols = {
                MusicContract.PlaylistTable._ID,
                MusicContract.PlaylistTable.COL_NAME,
                MusicContract.PlaylistTable.COL_DESC
        };
        return db.query(MusicContract.PlaylistTable.TABLE, cols,
                null, null, null, null,
                MusicContract.PlaylistTable.COL_NAME + " COLLATE NOCASE ASC");
    }

    // --- SONG <-> PLAYLIST relacije ---

    public boolean addSong(long playlistId, long songId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(MusicContract.PlaylistSongTable.COL_PLAYLIST_ID, playlistId);
        cv.put(MusicContract.PlaylistSongTable.COL_SONG_ID, songId);
        try {
            long r = db.insertOrThrow(MusicContract.PlaylistSongTable.TABLE, null, cv);
            return r != -1;
        } catch (SQLiteConstraintException e) {
            return false; // već postoji ili FK problem
        }
    }

    public boolean removeSong(long playlistId, long songId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int rows = db.delete(MusicContract.PlaylistSongTable.TABLE,
                MusicContract.PlaylistSongTable.COL_PLAYLIST_ID + "=? AND " +
                        MusicContract.PlaylistSongTable.COL_SONG_ID + "=?",
                new String[]{ String.valueOf(playlistId), String.valueOf(songId) });
        return rows > 0;
    }

    /** Sve pjesme u konkretnoj playlisti (JOIN). */
    public List<Song> getSongsInPlaylist(long playlistId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        List<Song> out = new ArrayList<>();

        String S = MusicContract.SongTable.TABLE;
        String PS = MusicContract.PlaylistSongTable.TABLE;

        String sql = "SELECT " +
                S + "." + MusicContract.SongTable._ID + "," +
                S + "." + MusicContract.SongTable.COL_TITLE + "," +
                S + "." + MusicContract.SongTable.COL_ARTIST_ID + "," +
                S + "." + MusicContract.SongTable.COL_GENRE_ID + "," +
                S + "." + MusicContract.SongTable.COL_YEAR + "," +
                S + "." + MusicContract.SongTable.COL_DURATION +
                " FROM " + S +
                " INNER JOIN " + PS +
                " ON " + PS + "." + MusicContract.PlaylistSongTable.COL_SONG_ID +
                " = " + S + "." + MusicContract.SongTable._ID +
                " WHERE " + PS + "." + MusicContract.PlaylistSongTable.COL_PLAYLIST_ID + "=? " +
                " ORDER BY " + S + "." + MusicContract.SongTable.COL_TITLE + " COLLATE NOCASE ASC";

        try (Cursor c = db.rawQuery(sql, new String[]{ String.valueOf(playlistId) })) {
            int iId = c.getColumnIndexOrThrow(MusicContract.SongTable._ID);
            int iT  = c.getColumnIndexOrThrow(MusicContract.SongTable.COL_TITLE);
            int iA  = c.getColumnIndexOrThrow(MusicContract.SongTable.COL_ARTIST_ID);
            int iG  = c.getColumnIndexOrThrow(MusicContract.SongTable.COL_GENRE_ID);
            int iY  = c.getColumnIndexOrThrow(MusicContract.SongTable.COL_YEAR);
            int iD  = c.getColumnIndexOrThrow(MusicContract.SongTable.COL_DURATION);

            while (c.moveToNext()) {
                // ✔ ispravno: držimo kao Integer (može biti null)
                Integer year = c.isNull(iY) ? null : c.getInt(iY);
                Integer dur  = c.isNull(iD) ? null : c.getInt(iD);

                out.add(new Song(
                        c.getLong(iId),
                        c.getString(iT),
                        c.getLong(iA),
                        c.getLong(iG),
                        year,
                        dur
                ));
            }
        }
        return out;
    }
}
