package com.mihajlo.musiclibrarydb.data.repo;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.mihajlo.musiclibrarydb.data.db.MusicContract;
import com.mihajlo.musiclibrarydb.data.db.MusicDbHelper;
import com.mihajlo.musiclibrarydb.util.Hashing;

public class UserRepository {

    private final MusicDbHelper dbHelper;

    public UserRepository(Context ctx) {
        this.dbHelper = new MusicDbHelper(ctx.getApplicationContext());
    }

    /** @return userId ili -1 ako korisnik već postoji / greška */
    public long register(String username, String plainPassword) {
        String salt = Hashing.randomSalt();
        String stored = salt + "$" + Hashing.sha256(salt + plainPassword);

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(MusicContract.UserTable.COL_USERNAME, username);
        cv.put(MusicContract.UserTable.COL_PASSWORD_HASH, stored);

        // Prosti UNIQUE check (može i insertOrThrow + hvatanje izuzetka)
        if (exists(username)) return -1;

        return db.insert(MusicContract.UserTable.TABLE, null, cv);
    }

    /** @return userId ako je OK, inače -1 */
    public long login(String username, String plainPassword) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String[] cols = { MusicContract.UserTable._ID, MusicContract.UserTable.COL_PASSWORD_HASH };
        try (Cursor c = db.query(MusicContract.UserTable.TABLE, cols,
                MusicContract.UserTable.COL_USERNAME + "=?",
                new String[]{ username }, null, null, null)) {
            if (!c.moveToFirst()) return -1;

            long id = c.getLong(c.getColumnIndexOrThrow(MusicContract.UserTable._ID));
            String stored = c.getString(c.getColumnIndexOrThrow(MusicContract.UserTable.COL_PASSWORD_HASH));
            String[] parts = stored.split("\\$");
            if (parts.length != 2) return -1;

            String salt = parts[0];
            String hash = parts[1];
            String candidate = Hashing.sha256(salt + plainPassword);

            return hash.equalsIgnoreCase(candidate) ? id : -1;
        }
    }

    public boolean exists(String username) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String[] cols = { MusicContract.UserTable._ID };
        try (Cursor c = db.query(MusicContract.UserTable.TABLE, cols,
                MusicContract.UserTable.COL_USERNAME + "=?",
                new String[]{ username }, null, null, null)) {
            return c.moveToFirst();
        }
    }
}
