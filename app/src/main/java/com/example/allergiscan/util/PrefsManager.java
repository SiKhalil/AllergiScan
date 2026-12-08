package com.example.allergiscan.util;

import android.content.Context;
import android.content.SharedPreferences;

public class PrefsManager {

    private static final String NOM_FICHIER = "allergiscan_prefs";
    private static final String CLE_PRENOM = "prenom";
    private static final String CLE_URGENCE_NUMERO = "urgence_numero";
    private static final String CLE_CONTACT_NOM = "contact_nom";
    private static final String CLE_CONTACT_NUMERO = "contact_numero";
    private static final String CLE_MODE_STRICT = "mode_strict";
    private static final String CLE_DERNIERE_SOURCE = "derniere_source";
    private static final String URGENCE_PAR_DEFAUT = "190";

    private final SharedPreferences preferences;

    public PrefsManager(Context context) {
        preferences = context.getSharedPreferences(NOM_FICHIER, Context.MODE_PRIVATE);
    }

    public String getPrenom() {
        return preferences.getString(CLE_PRENOM, "");
    }

    public String getUrgenceNumero() {
        return preferences.getString(CLE_URGENCE_NUMERO, URGENCE_PAR_DEFAUT);
    }

    public String getContactNom() {
        return preferences.getString(CLE_CONTACT_NOM, "");
    }

    public String getContactNumero() {
        return preferences.getString(CLE_CONTACT_NUMERO, "");
    }

    public boolean isModeStrict() {
        return preferences.getBoolean(CLE_MODE_STRICT, false);
    }

    public int getDerniereSource() {
        return preferences.getInt(CLE_DERNIERE_SOURCE, 0);
    }

    public void enregistrerProfil(String prenom, String urgenceNumero, String contactNom,
                                  String contactNumero, boolean modeStrict) {
        SharedPreferences.Editor editor = preferences.edit();
        editor.putString(CLE_PRENOM, prenom);
        editor.putString(CLE_URGENCE_NUMERO, urgenceNumero);
        editor.putString(CLE_CONTACT_NOM, contactNom);
        editor.putString(CLE_CONTACT_NUMERO, contactNumero);
        editor.putBoolean(CLE_MODE_STRICT, modeStrict);
        editor.apply();
    }

    public void enregistrerDerniereSource(int index) {
        preferences.edit().putInt(CLE_DERNIERE_SOURCE, index).apply();
    }
}
