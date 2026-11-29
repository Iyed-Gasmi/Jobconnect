package com.example.jobconnect.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.HashMap;

public class ProfilDao {
    private final DatabaseHelper helper;

    public ProfilDao(Context context) {
        helper = DatabaseHelper.getInstance(context);
    }

    // Lit une ligne : chaque colonne vide devient ""
    private HashMap<String, String> lire(String requete, long idUtilisateur, String[] cles) {
        HashMap<String, String> profil = new HashMap<>();
        SQLiteDatabase db = helper.getReadableDatabase();

        try (Cursor c = db.rawQuery(requete,
                new String[]{String.valueOf(idUtilisateur)})) {
            boolean trouve = c.moveToFirst();
            for (int i = 0; i < cles.length; i++) {
                String valeur = trouve ? c.getString(i) : null;
                profil.put(cles[i], valeur == null ? "" : valeur);
            }
        }
        return profil;
    }

    // ---------- Étudiant ----------

    public HashMap<String, String> chargerEtudiant(long idUtilisateur) {
        return lire("SELECT nom, prenom, universite, filiere, niveau, competences, "
                        + "bio, cv_chemin FROM etudiant WHERE id_utilisateur = ?",
                idUtilisateur,
                new String[]{"nom", "prenom", "universite", "filiere", "niveau",
                        "competences", "bio", "cv_chemin"});
    }

    public boolean enregistrerEtudiant(long idUtilisateur, String nom, String prenom,
                                       String universite, String filiere, String niveau,
                                       String competences, String bio) {
        ContentValues valeurs = new ContentValues();
        valeurs.put("nom", nom);
        valeurs.put("prenom", prenom);
        valeurs.put("universite", universite);
        valeurs.put("filiere", filiere);
        valeurs.put("niveau", niveau);
        valeurs.put("competences", competences);
        valeurs.put("bio", bio);
        return modifierEtudiant(idUtilisateur, valeurs);
    }

    public boolean enregistrerCv(long idUtilisateur, String chemin) {
        ContentValues valeurs = new ContentValues();
        valeurs.put("cv_chemin", chemin);
        return modifierEtudiant(idUtilisateur, valeurs);
    }

    private boolean modifierEtudiant(long idUtilisateur, ContentValues valeurs) {
        SQLiteDatabase db = helper.getWritableDatabase();
        // update retourne le nombre de lignes modifiées
        return db.update("etudiant", valeurs, "id_utilisateur = ?",
                new String[]{String.valueOf(idUtilisateur)}) == 1;
    }

    // ---------- Entreprise ----------

    public HashMap<String, String> chargerEntreprise(long idUtilisateur) {
        return lire("SELECT nom_entreprise, secteur, adresse, site_web, description "
                        + "FROM entreprise WHERE id_utilisateur = ?",
                idUtilisateur,
                new String[]{"nom_entreprise", "secteur", "adresse", "site_web",
                        "description"});
    }

    public boolean enregistrerEntreprise(long idUtilisateur, String nom, String secteur,
                                         String adresse, String siteWeb,
                                         String description) {
        ContentValues valeurs = new ContentValues();
        valeurs.put("nom_entreprise", nom);
        valeurs.put("secteur", secteur);
        valeurs.put("adresse", adresse);
        valeurs.put("site_web", siteWeb);
        valeurs.put("description", description);

        SQLiteDatabase db = helper.getWritableDatabase();
        int modifiees = db.update("entreprise", valeurs, "id_utilisateur = ?",
                new String[]{String.valueOf(idUtilisateur)});
        if (modifiees == 1) {
            return true;
        }
        // Premier enregistrement : on crée la ligne
        valeurs.put("id_utilisateur", idUtilisateur);
        return db.insert("entreprise", null, valeurs) != -1;
    }
}