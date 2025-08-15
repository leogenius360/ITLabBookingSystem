package com.testlab.itlabbookingsystem.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class SharedPreferencesManager {

    private static final String PREF_NAME = "lab_booking_prefs";
    private static SharedPreferencesManager instance;
    private SharedPreferences sharedPreferences;

    private SharedPreferencesManager(Context context) {
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public static synchronized SharedPreferencesManager getInstance(Context context) {
        if (instance == null) {
            instance = new SharedPreferencesManager(context.getApplicationContext());
        }
        return instance;
    }

    public void saveUserId(String userId) {
        sharedPreferences.edit().putString(Constants.PREF_USER_ID, userId).apply();
    }

    public String getUserId() {
        return sharedPreferences.getString(Constants.PREF_USER_ID, null);
    }

    public void saveUserRole(String role) {
        sharedPreferences.edit().putString(Constants.PREF_USER_ROLE, role).apply();
    }

    public String getUserRole() {
        return sharedPreferences.getString(Constants.PREF_USER_ROLE, null);
    }

    public void saveFCMToken(String token) {
        sharedPreferences.edit().putString(Constants.PREF_FCM_TOKEN, token).apply();
    }

    public String getFCMToken() {
        return sharedPreferences.getString(Constants.PREF_FCM_TOKEN, null);
    }

    public void saveBoolean(String key, boolean value) {
        sharedPreferences.edit().putBoolean(key, value).apply();
    }

    public boolean getBoolean(String key, boolean defaultValue) {
        return sharedPreferences.getBoolean(key, defaultValue);
    }

    public void saveString(String key, String value) {
        sharedPreferences.edit().putString(key, value).apply();
    }

    public String getString(String key, String defaultValue) {
        return sharedPreferences.getString(key, defaultValue);
    }

    public void saveInt(String key, int value) {
        sharedPreferences.edit().putInt(key, value).apply();
    }

    public int getInt(String key, int defaultValue) {
        return sharedPreferences.getInt(key, defaultValue);
    }

    public void saveLong(String key, long value) {
        sharedPreferences.edit().putLong(key, value).apply();
    }

    public long getLong(String key, long defaultValue) {
        return sharedPreferences.getLong(key, defaultValue);
    }

    public void clearAll() {
        sharedPreferences.edit().clear().apply();
    }

    public void remove(String key) {
        sharedPreferences.edit().remove(key).apply();
    }

    public boolean contains(String key) {
        return sharedPreferences.contains(key);
    }
}
