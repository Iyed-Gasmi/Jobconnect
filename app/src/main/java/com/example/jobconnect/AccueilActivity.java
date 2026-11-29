package com.example.jobconnect;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.jobconnect.model.Role;
import com.example.jobconnect.ui.ConnexionActivity;
import com.example.jobconnect.ui.ListeOffresActivity;
import com.example.jobconnect.ui.MesCandidaturesActivity;
import com.example.jobconnect.ui.ProfilEntrepriseActivity;
import com.example.jobconnect.ui.ProfilEtudiantActivity;
import com.example.jobconnect.ui.PublierOffreActivity;
import com.example.jobconnect.util.SessionManager;

public class AccueilActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SessionManager session = new SessionManager(this);
        if (!session.estConnecte()) {
            ouvrirConnexion();
            return;
        }

        setContentView(R.layout.activity_accueil);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets b = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(b.left, b.top, b.right, b.bottom);
            return insets;
        });

        View explorer = findViewById(R.id.btnExplorerOffres);
        View publier = findViewById(R.id.btnPublierOffre);
        View candidatures = findViewById(R.id.btnMesCandidatures);
        View profil = findViewById(R.id.btnProfil);

        // Chaque rôle voit seulement ses boutons
        Role role = session.getRole();
        explorer.setVisibility(role == Role.ETUDIANT ? View.VISIBLE : View.GONE);
        candidatures.setVisibility(role == Role.ETUDIANT ? View.VISIBLE : View.GONE);
        publier.setVisibility(role == Role.RECRUTEUR ? View.VISIBLE : View.GONE);
        profil.setVisibility(role == Role.ADMIN ? View.GONE : View.VISIBLE);

        // Étudiant : voir les offres
        explorer.setOnClickListener(v ->
                startActivity(new Intent(this, ListeOffresActivity.class)));

        // Recruteur : publier une offre
        publier.setOnClickListener(v ->
                startActivity(new Intent(this, PublierOffreActivity.class)));

        // Étudiant : suivre ses candidatures
        candidatures.setOnClickListener(v ->
                startActivity(new Intent(this, MesCandidaturesActivity.class)));

        // Mon profil : un écran différent selon le rôle
        profil.setOnClickListener(v -> {
            Class<?> ecran = role == Role.ETUDIANT
                    ? ProfilEtudiantActivity.class
                    : ProfilEntrepriseActivity.class;
            startActivity(new Intent(this, ecran));
        });

        findViewById(R.id.btnDeconnexion).setOnClickListener(v -> {
            session.deconnecter();
            ouvrirConnexion();
        });
    }

    private void ouvrirConnexion() {
        Intent intent = new Intent(this, ConnexionActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}