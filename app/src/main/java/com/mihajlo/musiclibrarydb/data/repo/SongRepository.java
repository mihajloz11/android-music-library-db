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

public class SongRepository {

    private final MusicDbHelper dbHelper;

    public SongRepository(Context ctx) {
        this.dbHelper = new MusicDbHelper(ctx.getApplicationContext());
    }

    // CREATE
    public long insert(Song s) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = toContentValues(s, false);
        try {
            return db.insertOrThrow(MusicContract.SongTable.TABLE, null, cv);
        } catch (SQLiteConstraintException e) {
            return -1; // FK ili druga ograničenja
        }
    }

    // READ
    public Song getById(long id) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String[] cols = {
                MusicContract.SongTable._ID,
                MusicContract.SongTable.COL_TITLE,
                MusicContract.SongTable.COL_ARTIST_ID,
                MusicContract.SongTable.COL_GENRE_ID,
                MusicContract.SongTable.COL_YEAR,
                MusicContract.SongTable.COL_DURATION
        };
        try (Cursor c = db.query(MusicContract.SongTable.TABLE, cols,
                MusicContract.SongTable._ID + "=?",
                new String[]{ String.valueOf(id) }, null, null, null)) {
            if (c.moveToFirst()) return map(c);
            return null;
        }
    }

    public List<Song> getAll(String orderBy) {
        if (orderBy == null) orderBy = MusicContract.SongTable.COL_TITLE + " COLLATE NOCASE ASC";
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        List<Song> list = new ArrayList<>();
        String[] cols = {
                MusicContract.SongTable._ID,
                MusicContract.SongTable.COL_TITLE,
                MusicContract.SongTable.COL_ARTIST_ID,
                MusicContract.SongTable.COL_GENRE_ID,
                MusicContract.SongTable.COL_YEAR,
                MusicContract.SongTable.COL_DURATION
        };
        try (Cursor c = db.query(MusicContract.SongTable.TABLE, cols,
                null, null, null, null, orderBy)) {
            while (c.moveToNext()) list.add(map(c));
        }
        return list;
    }

    // Filtrirana pretraga (title LIKE + opcioni artistId/genreId)
    public List<Song> search(String titleLike, Long artistId, Long genreId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        List<Song> list = new ArrayList<>();

        StringBuilder sel = new StringBuilder("1=1");
        List<String> args = new ArrayList<>();

        if (titleLike != null && !titleLike.isEmpty()) {
            sel.append(" AND ").append(MusicContract.SongTable.COL_TITLE).append(" LIKE ?");
            args.add("%" + titleLike + "%");
        }
        if (artistId != null) {
            sel.append(" AND ").append(MusicContract.SongTable.COL_ARTIST_ID).append("=?");
            args.add(String.valueOf(artistId));
        }
        if (genreId != null) {
            sel.append(" AND ").append(MusicContract.SongTable.COL_GENRE_ID).append("=?");
            args.add(String.valueOf(genreId));
        }

        String[] cols = {
                MusicContract.SongTable._ID,
                MusicContract.SongTable.COL_TITLE,
                MusicContract.SongTable.COL_ARTIST_ID,
                MusicContract.SongTable.COL_GENRE_ID,
                MusicContract.SongTable.COL_YEAR,
                MusicContract.SongTable.COL_DURATION
        };

        try (Cursor c = db.query(MusicContract.SongTable.TABLE, cols,
                sel.toString(), args.toArray(new String[0]),
                null, null,
                MusicContract.SongTable.COL_TITLE + " COLLATE NOCASE ASC")) {
            while (c.moveToNext()) list.add(map(c));
        }
        return list;
    }

    // UPDATE
    public boolean update(Song s) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = toContentValues(s, true);
        try {
            int rows = db.update(MusicContract.SongTable.TABLE, cv,
                    MusicContract.SongTable._ID + "=?",
                    new String[]{ String.valueOf(s.getId()) });
            return rows > 0;
        } catch (SQLiteConstraintException e) {
            return false;
        }
    }

    // DELETE (CASCADE iz playlist_songs će obrisati veze)
    public boolean delete(long id) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        try {
            int rows = db.delete(MusicContract.SongTable.TABLE,
                    MusicContract.SongTable._ID + "=?",
                    new String[]{ String.valueOf(id) });
            return rows > 0;
        } catch (SQLiteConstraintException e) {
            return false;
        }
    }

    private ContentValues toContentValues(Song s, boolean forUpdate) {
        ContentValues cv = new ContentValues();
        cv.put(MusicContract.SongTable.COL_TITLE, s.getTitle());
        cv.put(MusicContract.SongTable.COL_ARTIST_ID, s.getArtistId());
        cv.put(MusicContract.SongTable.COL_GENRE_ID, s.getGenreId());
        if (s.getYear() != null) cv.put(MusicContract.SongTable.COL_YEAR, s.getYear());
        else cv.putNull(MusicContract.SongTable.COL_YEAR);
        if (s.getDuration() != null) cv.put(MusicContract.SongTable.COL_DURATION, s.getDuration());
        else cv.putNull(MusicContract.SongTable.COL_DURATION);
        return cv;
    }

    private Song map(Cursor c) {
        long id = c.getLong(c.getColumnIndexOrThrow(MusicContract.SongTable._ID));
        String title = c.getString(c.getColumnIndexOrThrow(MusicContract.SongTable.COL_TITLE));
        long artistId = c.getLong(c.getColumnIndexOrThrow(MusicContract.SongTable.COL_ARTIST_ID));
        long genreId = c.getLong(c.getColumnIndexOrThrow(MusicContract.SongTable.COL_GENRE_ID));
        Integer year = c.isNull(c.getColumnIndexOrThrow(MusicContract.SongTable.COL_YEAR)) ? null
                : c.getInt(c.getColumnIndexOrThrow(MusicContract.SongTable.COL_YEAR));
        Integer duration = c.isNull(c.getColumnIndexOrThrow(MusicContract.SongTable.COL_DURATION)) ? null
                : c.getInt(c.getColumnIndexOrThrow(MusicContract.SongTable.COL_DURATION));
        return new Song(id, title, artistId, genreId, year, duration);
    }
}
