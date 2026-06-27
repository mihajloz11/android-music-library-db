package com.mihajlo.musiclibrarydb.data.repo;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteConstraintException;
import android.database.sqlite.SQLiteDatabase;

import com.mihajlo.musiclibrarydb.data.db.MusicContract;
import com.mihajlo.musiclibrarydb.data.db.MusicDbHelper;
import com.mihajlo.musiclibrarydb.data.model.Artist;

import java.util.ArrayList;
import java.util.List;

public class ArtistRepository {

    private final MusicDbHelper dbHelper;

    public ArtistRepository(Context ctx) {
        this.dbHelper = new MusicDbHelper(ctx.getApplicationContext());
    }

    // CREATE
    public long insert(Artist a) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(MusicContract.ArtistTable.COL_NAME, a.getName());
        try {
            return db.insertOrThrow(MusicContract.ArtistTable.TABLE, null, cv);
        } catch (SQLiteConstraintException e) {
            return -1; // npr. UNIQUE name prekršen
        }
    }

    // READ
    public Artist getById(long id) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String[] cols = { MusicContract.ArtistTable._ID, MusicContract.ArtistTable.COL_NAME };
        try (Cursor c = db.query(MusicContract.ArtistTable.TABLE, cols,
                MusicContract.ArtistTable._ID + "=?",
                new String[]{ String.valueOf(id) }, null, null, null)) {
            if (c.moveToFirst()) return map(c);
            return null;
        }
    }

    public List<Artist> getAll(String orderBy) {
        if (orderBy == null) orderBy = MusicContract.ArtistTable.COL_NAME + " COLLATE NOCASE ASC";
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        List<Artist> list = new ArrayList<>();
        String[] cols = { MusicContract.ArtistTable._ID, MusicContract.ArtistTable.COL_NAME };
        try (Cursor c = db.query(MusicContract.ArtistTable.TABLE, cols,
                null, null, null, null, orderBy)) {
            while (c.moveToNext()) list.add(map(c));
        }
        return list;
    }

    public List<Artist> findByNameLike(String q) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        List<Artist> list = new ArrayList<>();
        String[] cols = { MusicContract.ArtistTable._ID, MusicContract.ArtistTable.COL_NAME };
        try (Cursor c = db.query(MusicContract.ArtistTable.TABLE, cols,
                MusicContract.ArtistTable.COL_NAME + " LIKE ?",
                new String[]{ "%" + q + "%" }, null, null,
                MusicContract.ArtistTable.COL_NAME + " COLLATE NOCASE ASC")) {
            while (c.moveToNext()) list.add(map(c));
        }
        return list;
    }

    // UPDATE
    public boolean update(Artist a) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(MusicContract.ArtistTable.COL_NAME, a.getName());
        try {
            int rows = db.update(MusicContract.ArtistTable.TABLE, cv,
                    MusicContract.ArtistTable._ID + "=?",
                    new String[]{ String.valueOf(a.getId()) });
            return rows > 0;
        } catch (SQLiteConstraintException e) {
            return false; // npr. UNIQUE name konflikt
        }
    }

    // DELETE (RESTRICT zbog FK u SongTable)
    public boolean delete(long id) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        try {
            int rows = db.delete(MusicContract.ArtistTable.TABLE,
                    MusicContract.ArtistTable._ID + "=?",
                    new String[]{ String.valueOf(id) });
            return rows > 0;
        } catch (SQLiteConstraintException e) {
            return false; // postoji Song koji referencira ovog izvođača
        }
    }

    private Artist map(Cursor c) {
        long id = c.getLong(c.getColumnIndexOrThrow(MusicContract.ArtistTable._ID));
        String name = c.getString(c.getColumnIndexOrThrow(MusicContract.ArtistTable.COL_NAME));
        return new Artist(id, name);
    }
}
