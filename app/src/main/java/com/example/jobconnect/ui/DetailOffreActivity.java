package com.example.jobconnect.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.jobconnect.R;
import com.example.jobconnect.database.CandidatureDao;
import com.example.jobconnect.database.OffreDao;
import com.example.jobconnect.model.Role;
import com.example.jobconnect.util.SessionManager;

import java.util.HashMap;

public class DetailOffreActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail_offre);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets b = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(b.left, b.top, b.right, b.bottom);
            return insets;
        });

        // Récupère l'identifiant envoyé par la liste
        long idOffre = getIntent().getLongExtra("id_offre", -1);
        HashMap<String, String> offre = new OffreDao(this).trouver(idOffre);
        if (offre == null) {
            finish();
            return;
        }

        afficher(R.id.tvDetailTitre, offre.get("titre"));
        afficher(R.id.tvDetailEntreprise, offre.get("entreprise"));
        afficher(R.id.tvDetailInfos, getString(R.string.detail_infos,
                offre.get("type"), offre.get("domaine"),
                offre.get("lieu"), offre.get("date_limite")));
        afficher(R.id.tvDetailDescription, offre.get("description"));

        // Seul l'étudiant peut postuler
        SessionManager session = new SessionManager(this);
        View btnPostuler = findViewById(R.id.btnPostuler);
        btnPostuler.setVisibility(
                session.getRole() == Role.ETUDIANT ? View.VISIBLE : View.GONE);
        btnPostuler.setOnClickListener(v ->
                postuler(session.getIdUtilisateur(), idOffre));
    }

    private void postuler(long idUtilisateur, long idOffre) {
        int resultat = new CandidatureDao(this).postuler(idUtilisateur, idOffre);

        int message;
        if (resultat == CandidatureDao.REUSSIE) {
            message = R.string.candidature_envoyee;
        } else if (resultat == CandidatureDao.DEJA_POSTULE) {
            message = R.string.deja_postule;
        } else if (resultat == CandidatureDao.OFFRE_FERMEE) {
            message = R.string.offre_fermee;
        } else if (resultat == CandidatureDao.SANS_CV) {
            message = R.string.cv_obligatoire;
        } else {
            message = R.string.erreur_candidature;
        }
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();

        // Sans CV : on ouvre le profil pour l'ajouter
        if (resultat == CandidatureDao.SANS_CV) {
            startActivity(new Intent(this, ProfilEtudiantActivity.class));
        }
    }

    private void afficher(int idTexte, String valeur) {
        TextView vue = findViewById(idTexte);
        vue.setText(valeur);
    }
}