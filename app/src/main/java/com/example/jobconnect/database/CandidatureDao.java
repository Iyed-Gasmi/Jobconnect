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

public class CandidatureDao {
    // Résultats possibles de postuler()
    public static final int REUSSIE = 0;
    public static final int SANS_CV = 1;
    public static final int DEJA_POSTULE = 2;
    public static final int OFFRE_FERMEE = 3;
    public static final int ERREUR = 4;

    private final DatabaseHelper helper;

    public CandidatureDao(Context context) {
        helper = DatabaseHelper.getInstance(context);
    }

    public int postuler(long idUtilisateur, long idOffre) {
        SQLiteDatabase db = helper.getWritableDatabase();
        db.beginTransaction();
        try {
            // 1. Trouver l'étudiant et son CV
            long idEtudiant;
            String cv;
            try (Cursor c = db.rawQuery(
                    "SELECT et._id, et.cv_chemin FROM etudiant et "
                            + "JOIN utilisateur u ON u._id = et.id_utilisateur "
                            + "WHERE u._id = ? AND u.role = 'ETUDIANT' AND u.actif = 1",
                    new String[]{String.valueOf(idUtilisateur)})) {
                if (!c.moveToFirst()) {
                    return ERREUR;
                }
                idEtudiant = c.getLong(0);
                cv = c.getString(1);
            }

            // 2. Une seule candidature par offre
            try (Cursor c = db.rawQuery(
                    "SELECT _id FROM candidature WHERE id_offre = ? AND id_etudiant = ?",
                    new String[]{String.valueOf(idOffre), String.valueOf(idEtudiant)})) {
                if (c.moveToFirst()) {
                    return DEJA_POSTULE;
                }
            }

            // 3. L'offre doit être encore ouverte
            try (Cursor c = db.rawQuery(
                    "SELECT o._id FROM offre o "
                            + "JOIN entreprise e ON e._id = o.id_entreprise "
                            + "JOIN utilisateur u ON u._id = e.id_utilisateur "
                            + "WHERE o._id = ? AND o.statut = 'OUVERTE' "
                            + "AND o.archivee = 0 AND o.retiree = 0 AND u.actif = 1 "
                            + "AND o.date_limite >= date('now', 'localtime')",
                    new String[]{String.valueOf(idOffre)})) {
                if (!c.moveToFirst()) {
                    return OFFRE_FERMEE;
                }
            }

            // 4. Le CV est obligatoire
            if (cv == null || cv.isEmpty()) {
                return SANS_CV;
            }

            // 5. Enregistrer la candidature (statut ENVOYEE par défaut)
            ContentValues valeurs = new ContentValues();
            valeurs.put("id_offre", idOffre);
            valeurs.put("id_etudiant", idEtudiant);
            valeurs.put("date_candidature",
                    new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date()));
            valeurs.put("cv_chemin", cv);
            if (db.insert("candidature", null, valeurs) == -1) {
                return ERREUR;
            }

            db.setTransactionSuccessful();
            return REUSSIE;
        } finally {
            db.endTransaction();
        }
    }

    public ArrayList<HashMap<String, String>> mesCandidatures(long idUtilisateur) {
        SQLiteDatabase db = helper.getReadableDatabase();
        ArrayList<HashMap<String, String>> liste = new ArrayList<>();

        try (Cursor c = db.rawQuery(
                "SELECT o._id, o.titre, e.nom_entreprise, ca.statut, ca.date_candidature "
                        + "FROM candidature ca "
                        + "JOIN offre o ON o._id = ca.id_offre "
                        + "JOIN entreprise e ON e._id = o.id_entreprise "
                        + "JOIN etudiant et ON et._id = ca.id_etudiant "
                        + "WHERE et.id_utilisateur = ? "
                        + "ORDER BY ca._id DESC",
                new String[]{String.valueOf(idUtilisateur)})) {

            while (c.moveToNext()) {
                HashMap<String, String> candidature = new HashMap<>();
                candidature.put("id_offre", c.getString(0));
                candidature.put("titre", c.getString(1));
                candidature.put("infos", c.getString(2)
                        + "\nStatut : " + libelle(c.getString(3))
                        + "\nDate d'envoi : " + c.getString(4));
                liste.add(candidature);
            }
        }
        return liste;
    }

    // Transforme le statut de la base en texte français
    private String libelle(String statut) {
        switch (statut) {
            case "ENVOYEE":
                return "Envoyée";
            case "EN_COURS_EXAMEN":
                return "En cours d'examen";
            case "ENTRETIEN":
                return "Entretien";
            case "ACCEPTEE":
                return "Acceptée";
            case "REFUSEE":
                return "Refusée";
            default:
                return statut;
        }
    }
}