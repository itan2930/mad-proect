package com.example.ethiopiadestinations;

import android.content.Context;
import android.content.SharedPreferences;

public class UserSession {
    private static UserSession instance;
    private SharedPreferences prefs;

    private static final String PREF_NAME = "EthiopiaDestinationsPrefs";
    private static final String KEY_IS_LOGGED_IN = "isLoggedIn";
    private static final String KEY_IS_GUEST = "isGuest";
    private static final String KEY_USER_ID = "userId";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_EMAIL = "email";

    private UserSession(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public static synchronized void init(Context context) {
        if (instance == null) {
            instance = new UserSession(context);
        }
    }

    public static synchronized UserSession getInstance() {
        if (instance == null) {
            throw new IllegalStateException("UserSession is not initialized. Initialize inside Application or first launcher.");
        }
        return instance;
    }

    public void startUserSession(int userId, String username, String email) {
        prefs.edit()
                .putBoolean(KEY_IS_LOGGED_IN, true)
                .putBoolean(KEY_IS_GUEST, false)
                .putInt(KEY_USER_ID, userId)
                .putString(KEY_USERNAME, username)
                .putString(KEY_EMAIL, email)
                .apply();
    }

    public void startGuestSession() {
        prefs.edit()
                .putBoolean(KEY_IS_LOGGED_IN, false)
                .putBoolean(KEY_IS_GUEST, true)
                .putInt(KEY_USER_ID, -1)
                .putString(KEY_USERNAME, "Guest Explorer")
                .putString(KEY_EMAIL, "guest@ethiopiadestinations.com")
                .apply();
    }

    public boolean isLoggedIn() { return prefs.getBoolean(KEY_IS_LOGGED_IN, false); }
    public boolean isGuest() { return prefs.getBoolean(KEY_IS_GUEST, false); }
    public int getUserId() { return prefs.getInt(KEY_USER_ID, -1); }
    public String getUsername() { return prefs.getString(KEY_USERNAME, "Guest Explorer"); }
    public String getEmail() { return prefs.getString(KEY_EMAIL, ""); }

    // Your excellent existing logout function wipes the SharedPreferences file completely clean!
    public void logout() {
        prefs.edit().clear().apply();
    }
}