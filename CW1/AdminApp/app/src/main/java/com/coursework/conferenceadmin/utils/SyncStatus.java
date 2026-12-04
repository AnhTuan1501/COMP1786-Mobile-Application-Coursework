package com.coursework.conferenceadmin.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class SyncStatus {

    private static final String PREFS_NAME = "sync_status";
    private static final String KEY_PENDING = "pending_changes";
    private static final String KEY_LAST_UPLOAD = "last_upload";

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static void markChanged(Context context) {
        prefs(context).edit().putBoolean(KEY_PENDING, true).apply();
    }

    public static void markUploaded(Context context) {
        prefs(context).edit()
                .putBoolean(KEY_PENDING, false)
                .putLong(KEY_LAST_UPLOAD, System.currentTimeMillis())
                .apply();
    }

    public static boolean hasPendingChanges(Context context) {
        return prefs(context).getBoolean(KEY_PENDING, false);
    }

    public static long getLastUploadTime(Context context) {
        return prefs(context).getLong(KEY_LAST_UPLOAD, 0);
    }
}
