package com.mihajlo.musiclibrarydb.util;

import android.content.Context;
import android.content.SharedPreferences;

public final class Prefs {
    private static final String PREFS = "music_prefs";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_USERNAME = "username";
    private Prefs() {}

    private static SharedPreferences sp(Context ctx) {
        return ctx.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static void saveSession(Context ctx, long userId, String username) {
        sp(ctx).edit().putLong(KEY_USER_ID, userId).putString(KEY_USERNAME, username).apply();
    }

    public static boolean isLoggedIn(Context ctx) {
        return getUserId(ctx) > 0 && getUsername(ctx) != null;
    }

    public static long getUserId(Context ctx) { return sp(ctx).getLong(KEY_USER_ID, -1); }
    public static String getUsername(Context ctx) { return sp(ctx).getString(KEY_USERNAME, null); }

    public static void logout(Context ctx) { sp(ctx).edit().clear().apply(); }
}
