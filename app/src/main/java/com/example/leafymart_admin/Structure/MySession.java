package com.example.leafymart_admin.Structure;

import android.content.Context;
import android.content.SharedPreferences;

public class MySession {
    private static final String PREF_NAME = "user_session";
    private static final String KEY_USER_ID = "user_id";
    private SharedPreferences prefs;
    private SharedPreferences.Editor editor;

    public MySession(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = prefs.edit();
    }

    public void saveUserId(int userId) {
        editor.putInt(KEY_USER_ID, userId);
        editor.apply();
    }

    public int getUserId() {
        return prefs.getInt(KEY_USER_ID, -1); // -1 means not logged in
    }

    public void clearSession() {
        editor.clear();
        editor.apply();
    }
}
