package com.mihajlo.musiclibrarydb.data.repo;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteConstraintException;
import android.database.sqlite.SQLiteDatabase;

import com.mihajlo.musiclibrarydb.data.db.MusicContract;
import com.mihajlo.musiclibrarydb.data.db.MusicDbHelper;
import com.mihajlo.musiclibrarydb.data.model.Genre;

import java.util.ArrayList;
import java.util.List;

public class GenreRepository {

    private final MusicDbHelper dbHelper;

    public GenreRepository(Context ctx) {
        this.dbHelper = new MusicDbHelper(ctx.getApplicationContext());
    }

    public long insert(Genre g) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(MusicContract.GenreTable.COL_NAME, g.getName());
        try {
            return db.insertOrThrow(MusicContract.GenreTable.TABLE, null, cv);
        } catch (SQLiteConstraintException e) {
            return -1;
        }
    }

    public Genre getById(long id) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String[] cols = { MusicContract.GenreTable._ID, MusicContract.GenreTable.COL_NAME };
        try (Cursor c = db.query(MusicContract.GenreTable.TABLE, cols,
                MusicContract.GenreTable._ID + "=?",
                new String[]{ String.valueOf(id) }, null, null, null)) {
            if (c.moveToFirst()) return map(c);
            return null;
        }
    }

    public List<Genre> getAll() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        List<Genre> list = new ArrayList<>();
        String[] cols = { MusicContract.GenreTable._ID, MusicContract.GenreTable.COL_NAME };
        try (Cursor c = db.query(MusicContract.GenreTable.TABLE, cols,
                null, null, null, null,
                MusicContract.GenreTable.COL_NAME + " COLLATE NOCASE ASC")) {
            while (c.moveToNext()) list.add(map(c));
        }
        return list;
    }

    public List<Genre> findByNameLike(String q) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        List<Genre> list = new ArrayList<>();
        String[] cols = { MusicContract.GenreTable._ID, MusicContract.GenreTable.COL_NAME };
        try (Cursor c = db.query(MusicContract.GenreTable.TABLE, cols,
                MusicContract.GenreTable.COL_NAME + " LIKE ?",
                new String[]{ "%" + q + "%" }, null, null,
                MusicContract.GenreTable.COL_NAME + " COLLATE NOCASE ASC")) {
            while (c.moveToNext()) list.add(map(c));
        }
        return list;
    }

    public boolean update(Genre g) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(MusicContract.GenreTable.COL_NAME, g.getName());
        try {
            int rows = db.update(MusicContract.GenreTable.TABLE, cv,
                    MusicContract.GenreTable._ID + "=?",
                    new String[]{ String.valueOf(g.getId()) });
            return rows > 0;
        } catch (SQLiteConstraintException e) {
            return false;
        }
    }

    // DELETE (RESTRICT ako postoje Song zapisi s ovim žanrom)
    public boolean delete(long id) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        try {
            int rows = db.delete(MusicContract.GenreTable.TABLE,
                    MusicContract.GenreTable._ID + "=?",
                    new String[]{ String.valueOf(id) });
            return rows > 0;
        } catch (SQLiteConstraintException e) {
            return false;
        }
    }

    private Genre map(Cursor c) {
        long id = c.getLong(c.getColumnIndexOrThrow(MusicContract.GenreTable._ID));
        String name = c.getString(c.getColumnIndexOrThrow(MusicContract.GenreTable.COL_NAME));
        return new Genre(id, name);
    }
}
