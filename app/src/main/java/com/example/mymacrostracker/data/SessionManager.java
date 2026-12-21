package com.example.mymacrostracker.data;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {

    private static final String PREFS_NAME = "macros_session_prefs";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_KEEP_LOGGED_IN = "keep_logged_in";

    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        this.prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public void saveSession(String username, boolean keepLoggedIn) {
        if (keepLoggedIn) {
            prefs.edit()
                    .putString(KEY_USERNAME, username)
                    .putBoolean(KEY_KEEP_LOGGED_IN, true)
                    .apply();
        } else {
            prefs.edit()
                    .remove(KEY_USERNAME)
                    .putBoolean(KEY_KEEP_LOGGED_IN, false)
                    .apply();
        }
    }

    public boolean isKeepLoggedIn() {
        return prefs.getBoolean(KEY_KEEP_LOGGED_IN, false) && !getUsername().isEmpty();
    }

    public String getUsername() {
        return prefs.getString(KEY_USERNAME, "");
    }

    public void logout() {
        prefs.edit().clear().apply();
    }
}
