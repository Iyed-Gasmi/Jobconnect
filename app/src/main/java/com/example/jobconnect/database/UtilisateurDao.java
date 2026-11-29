package com.example.jobconnect.database;
import com.example.jobconnect.util.PasswordUtils;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.jobconnect.model.Role;
import com.example.jobconnect.model.Utilisateur;

public class UtilisateurDao {
    private final DatabaseHelper helper;

    public UtilisateurDao(Context context) {
        helper = DatabaseHelper.getInstance(context);
    }

    // Retourne l'id du nouveau compte, ou -1 en cas de refus
    public long inscrire(String email, String motDePasse, Role role,
                         String nom, String prenom) {
        if (role != Role.ETUDIANT && role != Role.RECRUTEUR) {
            return -1;
        }

        SQLiteDatabase db = helper.getWritableDatabase();
        db.beginTransaction();
        try {
            ContentValues compte = new ContentValues();
            compte.put("email", email.trim());
            compte.put("mot_de_passe", PasswordUtils.hacher(motDePasse));
            compte.put("role", role.name());

            long id = db.insert("utilisateur", null, compte);
            if (id == -1) {
                return -1;
            }

            if (role == Role.ETUDIANT) {
                ContentValues profil = new ContentValues();
                profil.put("id_utilisateur", id);
                profil.put("nom", nom);
                profil.put("prenom", prenom);
                if (db.insert("etudiant", null, profil) == -1) {
                    return -1;
                }
            }

            db.setTransactionSuccessful();
            return id;
        } finally {
            db.endTransaction();
        }
    }

    // Retourne l'utilisateur, ou null si la connexion est refusée
    public Utilisateur connecter(String email, String motDePasse) {
        SQLiteDatabase db = helper.getReadableDatabase();

        try (Cursor c = db.rawQuery(
                "SELECT _id, email, mot_de_passe, role FROM utilisateur "
                        + "WHERE email = ? AND actif = 1",
                new String[]{email.trim()})) {

            if (!c.moveToFirst()
                    || !PasswordUtils.verifier(motDePasse, c.getString(2))) {
                return null;
            }

            Utilisateur u = new Utilisateur();
            u.setId(c.getLong(0));
            u.setEmail(c.getString(1));
            u.setRole(Role.valueOf(c.getString(3)));
            u.setActif(true);
            return u;
        }
    }
}