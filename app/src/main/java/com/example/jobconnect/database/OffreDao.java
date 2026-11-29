package com.example.jobconnect.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;

public class OffreDao {
    private final DatabaseHelper helper;

    public OffreDao(Context context) {
        helper = DatabaseHelper.getInstance(context);
    }

    // Retourne le nom de l'entreprise du recruteur, ou "" s'il n'existe pas encore
    public String nomEntreprise(long idUtilisateur) {
        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor c = db.rawQuery(
                "SELECT nom_entreprise FROM entreprise WHERE id_utilisateur = ?",
                new String[]{String.valueOf(idUtilisateur)})) {
            return c.moveToFirst() ? c.getString(0) : "";
        }
    }

    // Enregistre l'entreprise puis l'offre. Retourne false en cas d'échec.
    public boolean publier(long idUtilisateur, String entreprise, String titre,
                           String type, String domaine, String lieu,
                           String description, String dateLimite) {
        SQLiteDatabase db = helper.getWritableDatabase();
        String id = String.valueOf(idUtilisateur);

        db.beginTransaction();
        try {
            // 1. Seul un recruteur actif peut publier
            try (Cursor c = db.rawQuery(
                    "SELECT _id FROM utilisateur "
                            + "WHERE _id = ? AND role = 'RECRUTEUR' AND actif = 1",
                    new String[]{id})) {
                if (!c.moveToFirst()) {
                    return false;
                }
            }

            // 2. Modifier l'entreprise, ou la créer à la première publication
            ContentValues valeurs = new ContentValues();
            valeurs.put("nom_entreprise", entreprise);

            long idEntreprise;
            try (Cursor c = db.rawQuery(
                    "SELECT _id FROM entreprise WHERE id_utilisateur = ?",
                    new String[]{id})) {
                if (c.moveToFirst()) {
                    idEntreprise = c.getLong(0);
                    db.update("entreprise", valeurs, "_id = ?",
                            new String[]{String.valueOf(idEntreprise)});
                } else {
                    valeurs.put("id_utilisateur", idUtilisateur);
                    idEntreprise = db.insert("entreprise", null, valeurs);
                }
            }
            if (idEntreprise == -1) {
                return false;
            }

            // 3. Ajouter l'offre
            ContentValues offre = new ContentValues();
            offre.put("id_entreprise", idEntreprise);
            offre.put("titre", titre);
            offre.put("type", type);
            offre.put("domaine", domaine);
            offre.put("lieu", lieu);
            offre.put("description", description);
            offre.put("date_publication",
                    new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date()));
            offre.put("date_limite", dateLimite);
            if (db.insert("offre", null, offre) == -1) {
                return false;
            }

            db.setTransactionSuccessful();
            return true;
        } finally {
            db.endTransaction();
        }
    }

    // Toutes les offres ouvertes, la plus récente en premier
    public ArrayList<HashMap<String, String>> listerOuvertes() {
        SQLiteDatabase db = helper.getReadableDatabase();
        ArrayList<HashMap<String, String>> liste = new ArrayList<>();

        try (Cursor c = db.rawQuery(
                "SELECT o._id, o.titre, e.nom_entreprise, o.type, o.lieu "
                        + "FROM offre o "
                        + "JOIN entreprise e ON e._id = o.id_entreprise "
                        + "JOIN utilisateur u ON u._id = e.id_utilisateur "
                        + "WHERE o.statut = 'OUVERTE' AND o.archivee = 0 "
                        + "AND o.retiree = 0 AND u.actif = 1 "
                        + "AND o.date_limite >= date('now', 'localtime') "
                        + "ORDER BY o._id DESC", null)) {

            while (c.moveToNext()) {
                HashMap<String, String> offre = new HashMap<>();
                offre.put("id", c.getString(0));
                offre.put("titre", c.getString(1));
                offre.put("infos", c.getString(2) + " • " + c.getString(3)
                        + " • " + c.getString(4));
                liste.add(offre);
            }
        }
        return liste;
    }

    // Le détail d'une offre, ou null si elle n'existe pas
    public HashMap<String, String> trouver(long idOffre) {
        SQLiteDatabase db = helper.getReadableDatabase();

        try (Cursor c = db.rawQuery(
                "SELECT o.titre, e.nom_entreprise, o.type, o.domaine, o.lieu, "
                        + "o.date_limite, o.description "
                        + "FROM offre o "
                        + "JOIN entreprise e ON e._id = o.id_entreprise "
                        + "WHERE o._id = ?",
                new String[]{String.valueOf(idOffre)})) {

            if (!c.moveToFirst()) {
                return null;
            }
            HashMap<String, String> offre = new HashMap<>();
            String[] cles = {"titre", "entreprise", "type", "domaine", "lieu",
                    "date_limite", "description"};
            for (int i = 0; i < cles.length; i++) {
                offre.put(cles[i], c.getString(i));
            }
            return offre;
        }
    }
}