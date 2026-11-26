package com.kedua.litera.data.local;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;

import com.google.gson.Gson;
import com.kedua.litera.model.User;

import java.io.IOException;
import java.security.GeneralSecurityException;

public class EncryptedSharedPrefManager {
    private static final String PREF_NAME = "litera_secure_prefs";
    private static final String KEY_JWT_TOKEN = "jwt_token";
    private static final String KEY_USER_DATA = "user_data";

    private static EncryptedSharedPrefManager instance;
    private SharedPreferences sharedPreferences;
    private final Gson gson = new Gson();

    private EncryptedSharedPrefManager(Context context) {
        try {
            MasterKey masterKey = new MasterKey.Builder(context)
                    .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                    .build();

            sharedPreferences = EncryptedSharedPreferences.create(
                    context,
                    PREF_NAME,
                    masterKey,
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            );
        } catch (GeneralSecurityException | IOException e) {
            e.printStackTrace();
            // Fallback for edge cases
            sharedPreferences = context.getSharedPreferences(PREF_NAME + "_fallback", Context.MODE_PRIVATE);
        }
    }

    public static synchronized EncryptedSharedPrefManager getInstance(Context context) {
        if (instance == null) {
            instance = new EncryptedSharedPrefManager(context.getApplicationContext());
        }
        return instance;
    }

    public void saveAuthToken(String token) {
        sharedPreferences.edit().putString(KEY_JWT_TOKEN, token).apply();
    }

    public String getAuthToken() {
        return sharedPreferences.getString(KEY_JWT_TOKEN, null);
    }

    public void saveUser(User user) {
        String json = gson.toJson(user);
        sharedPreferences.edit().putString(KEY_USER_DATA, json).apply();
    }

    public User getUser() {
        String json = sharedPreferences.getString(KEY_USER_DATA, null);
        if (json == null) return null;
        return gson.fromJson(json, User.class);
    }

    public boolean isLoggedIn() {
        return getAuthToken() != null && getUser() != null;
    }

    public void clearSession() {
        sharedPreferences.edit().clear().apply();
    }
}
