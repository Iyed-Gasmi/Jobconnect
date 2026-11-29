package com.example.jobconnect.util;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.jobconnect.model.Role;

public class SessionManager {
    private static final String NOM_FICHIER = "session";
    private static final String CLE_ID = "id_utilisateur";
    private static final String CLE_ROLE = "role";

    private final SharedPreferences preferences;

    public SessionManager(Context context) {
        preferences = context.getSharedPreferences(NOM_FICHIER, Context.MODE_PRIVATE);
    }

    public void creerSession(long idUtilisateur, Role role) {
        preferences.edit()
                .putLong(CLE_ID, idUtilisateur)
                .putString(CLE_ROLE, role.name())
                .apply();
    }

    public boolean estConnecte() {
        return getIdUtilisateur() != -1;
    }

    public long getIdUtilisateur() {
        return preferences.getLong(CLE_ID, -1);
    }

    public Role getRole() {
        String role = preferences.getString(CLE_ROLE, null);
        return role == null ? null : Role.valueOf(role);
    }

    public void deconnecter() {
        preferences.edit().clear().apply();
    }
}