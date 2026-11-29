package com.example.jobconnect.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "jobconnect.db";
    private static final int DATABASE_VERSION = 1;
    private static DatabaseHelper instance;

    private DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE utilisateur (_id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "email TEXT NOT NULL UNIQUE COLLATE NOCASE, "
                + "mot_de_passe TEXT NOT NULL, "
                + "role TEXT NOT NULL CHECK(role IN ('ETUDIANT','RECRUTEUR','ADMIN')), "
                + "actif INTEGER NOT NULL DEFAULT 1, question_secrete TEXT, "
                + "reponse_hash TEXT)");

        db.execSQL("CREATE TABLE etudiant (_id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "id_utilisateur INTEGER NOT NULL UNIQUE REFERENCES utilisateur(_id), "
                + "nom TEXT, prenom TEXT, universite TEXT, filiere TEXT, niveau TEXT, "
                + "bio TEXT, competences TEXT, cv_chemin TEXT)");

        db.execSQL("CREATE TABLE entreprise (_id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "id_utilisateur INTEGER NOT NULL UNIQUE REFERENCES utilisateur(_id), "
                + "nom_entreprise TEXT NOT NULL, secteur TEXT, description TEXT, "
                + "site_web TEXT, adresse TEXT)");

        db.execSQL("CREATE TABLE offre (_id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "id_entreprise INTEGER NOT NULL REFERENCES entreprise(_id), "
                + "titre TEXT NOT NULL, description TEXT, missions TEXT, "
                + "criteres TEXT, type TEXT NOT NULL CHECK(type IN ('STAGE',"
                + "'FREELANCE','EMPLOI')), domaine TEXT, lieu TEXT, "
                + "teletravail INTEGER NOT NULL DEFAULT 0, duree TEXT, "
                + "remuneration TEXT, date_publication TEXT NOT NULL, "
                + "date_limite TEXT NOT NULL, "
                + "statut TEXT NOT NULL DEFAULT 'OUVERTE' CHECK(statut IN ('OUVERTE',"
                + "'CLOTUREE','EXPIREE')), archivee INTEGER NOT NULL DEFAULT 0, "
                + "retiree INTEGER NOT NULL DEFAULT 0)");

        db.execSQL("CREATE TABLE candidature (_id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "id_offre INTEGER NOT NULL REFERENCES offre(_id), "
                + "id_etudiant INTEGER NOT NULL REFERENCES etudiant(_id), "
                + "date_candidature TEXT NOT NULL, "
                + "statut TEXT NOT NULL DEFAULT 'ENVOYEE' CHECK(statut IN ('ENVOYEE',"
                + "'EN_COURS_EXAMEN','ENTRETIEN','ACCEPTEE','REFUSEE')), "
                + "lettre_motivation TEXT, cv_chemin TEXT NOT NULL, UNIQUE(id_offre,"
                + "id_etudiant))");

        db.execSQL("CREATE TABLE notification (_id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "id_utilisateur INTEGER NOT NULL REFERENCES utilisateur(_id), "
                + "message TEXT NOT NULL, date TEXT NOT NULL, "
                + "lue INTEGER NOT NULL DEFAULT 0)");

        db.execSQL("CREATE TABLE favori (id_etudiant INTEGER NOT NULL REFERENCES etudiant(_id), "
                + "id_offre INTEGER NOT NULL REFERENCES offre(_id), "
                + "PRIMARY KEY(id_etudiant,id_offre))");

        db.execSQL("CREATE TABLE signalement (_id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "id_utilisateur INTEGER NOT NULL REFERENCES utilisateur(_id), "
                + "id_offre INTEGER NOT NULL REFERENCES offre(_id), "
                + "motif TEXT NOT NULL, commentaire TEXT, date TEXT NOT NULL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Pendant le développement seulement : efface toutes les données
        String[] tables = {"signalement", "favori", "notification", "candidature",
                "offre", "entreprise", "etudiant", "utilisateur"};
        for (String table : tables) {
            db.execSQL("DROP TABLE IF EXISTS " + table);
        }
        onCreate(db);
    }
}