package com.fastfood.app.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {

    private static final String PREF_NAME = "FastFoodSession";
    private static final String KEY_IS_LOGGED_IN = "isLoggedIn";
    private static final String KEY_ID_CLIENT = "idClient";
    private static final String KEY_FIREBASE_UID = "firebaseUid";
    private static final String KEY_NOM = "nom";
    private static final String KEY_PRENOM = "prenom";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_IS_ADMIN = "isAdmin";

    private final SharedPreferences prefs;
    private final SharedPreferences.Editor editor;

    public SessionManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = prefs.edit();
    }

    public void saveUserSession(Long idClient, String firebaseUid,
                                 String nom, String prenom, String email, boolean isAdmin) {
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.putLong(KEY_ID_CLIENT, idClient);
        editor.putString(KEY_FIREBASE_UID, firebaseUid);
        editor.putString(KEY_NOM, nom);
        editor.putString(KEY_PRENOM, prenom);
        editor.putString(KEY_EMAIL, email);
        editor.putBoolean(KEY_IS_ADMIN, isAdmin);
        editor.apply();
    }

    public boolean isLoggedIn() {
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    public Long getUserId() {
        long id = prefs.getLong(KEY_ID_CLIENT, -1);
        return id == -1 ? null : id;
    }

    public String getFirebaseUid() {
        return prefs.getString(KEY_FIREBASE_UID, null);
    }

    public String getNom() {
        return prefs.getString(KEY_NOM, "");
    }

    public String getPrenom() {
        return prefs.getString(KEY_PRENOM, "");
    }

    public String getEmail() {
        return prefs.getString(KEY_EMAIL, "");
    }

    public String getNomComplet() {
        return getPrenom() + " " + getNom();
    }

    public boolean isAdmin() {
        return prefs.getBoolean(KEY_IS_ADMIN, false);
    }

    public void logout() {
        editor.clear();
        editor.apply();
    }
}
