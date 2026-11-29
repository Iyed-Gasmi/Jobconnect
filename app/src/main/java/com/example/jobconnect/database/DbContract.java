package com.example.jobconnect.database;

import android.provider.BaseColumns;

public final class DbContract {
    private DbContract() {}

    public static final class UtilisateurEntry implements BaseColumns {
        public static final String TABLE_NAME = "utilisateur";
        public static final String COLUMN_EMAIL = "email";
        public static final String COLUMN_MOT_DE_PASSE = "mot_de_passe";
        public static final String COLUMN_ROLE = "role";
        public static final String COLUMN_ACTIF = "actif";
        public static final String COLUMN_QUESTION_SECRETE = "question_secrete";
        public static final String COLUMN_REPONSE_HASH = "reponse_hash";
    }

    public static final class EtudiantEntry implements BaseColumns {
        public static final String TABLE_NAME = "etudiant";
        public static final String COLUMN_ID_UTILISATEUR = "id_utilisateur";
        public static final String COLUMN_NOM = "nom";
        public static final String COLUMN_PRENOM = "prenom";
        public static final String COLUMN_UNIVERSITE = "universite";
        public static final String COLUMN_FILIERE = "filiere";
        public static final String COLUMN_NIVEAU = "niveau";
        public static final String COLUMN_BIO = "bio";
        public static final String COLUMN_COMPETENCES = "competences";
        public static final String COLUMN_CV_CHEMIN = "cv_chemin";
    }

    public static final class EntrepriseEntry implements BaseColumns {
        public static final String TABLE_NAME = "entreprise";
        public static final String COLUMN_ID_UTILISATEUR = "id_utilisateur";
        public static final String COLUMN_NOM_ENTREPRISE = "nom_entreprise";
        public static final String COLUMN_SECTEUR = "secteur";
        public static final String COLUMN_DESCRIPTION = "description";
        public static final String COLUMN_SITE_WEB = "site_web";
        public static final String COLUMN_ADRESSE = "adresse";
    }

    public static final class OffreEntry implements BaseColumns {
        public static final String TABLE_NAME = "offre";
        public static final String COLUMN_ID_ENTREPRISE = "id_entreprise";
        public static final String COLUMN_TITRE = "titre";
        public static final String COLUMN_DESCRIPTION = "description";
        public static final String COLUMN_MISSIONS = "missions";
        public static final String COLUMN_CRITERES = "criteres";
        public static final String COLUMN_TYPE = "type";
        public static final String COLUMN_DOMAINE = "domaine";
        public static final String COLUMN_LIEU = "lieu";
        public static final String COLUMN_TELETRAVAIL = "teletravail";
        public static final String COLUMN_DUREE = "duree";
        public static final String COLUMN_REMUNERATION = "remuneration";
        public static final String COLUMN_DATE_PUBLICATION = "date_publication";
        public static final String COLUMN_DATE_LIMITE = "date_limite";
        public static final String COLUMN_STATUT = "statut";
        public static final String COLUMN_ARCHIVEE = "archivee";
        public static final String COLUMN_RETIREE = "retiree";
    }

    public static final class CandidatureEntry implements BaseColumns {
        public static final String TABLE_NAME = "candidature";
        public static final String COLUMN_ID_OFFRE = "id_offre";
        public static final String COLUMN_ID_ETUDIANT = "id_etudiant";
        public static final String COLUMN_DATE_CANDIDATURE = "date_candidature";
        public static final String COLUMN_STATUT = "statut";
        public static final String COLUMN_LETTRE_MOTIVATION = "lettre_motivation";
        public static final String COLUMN_CV_CHEMIN = "cv_chemin";
    }

    public static final class NotificationEntry implements BaseColumns {
        public static final String TABLE_NAME = "notification";
        public static final String COLUMN_ID_UTILISATEUR = "id_utilisateur";
        public static final String COLUMN_MESSAGE = "message";
        public static final String COLUMN_DATE = "date";
        public static final String COLUMN_LUE = "lue";
    }

    public static final class FavoriEntry {
        public static final String TABLE_NAME = "favori";
        public static final String COLUMN_ID_ETUDIANT = "id_etudiant";
        public static final String COLUMN_ID_OFFRE = "id_offre";
    }

    public static final class SignalementEntry implements BaseColumns {
        public static final String TABLE_NAME = "signalement";
        public static final String COLUMN_ID_UTILISATEUR = "id_utilisateur";
        public static final String COLUMN_ID_OFFRE = "id_offre";
        public static final String COLUMN_MOTIF = "motif";
        public static final String COLUMN_COMMENTAIRE = "commentaire";
        public static final String COLUMN_DATE = "date";
    }
}