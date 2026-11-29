package com.example.jobconnect.ui;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.jobconnect.R;
import com.example.jobconnect.database.OffreDao;

import java.util.HashMap;

public class DetailOffresActivity extends AppCompatActivity {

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

        // La candidature sera codée à la partie suivante
        findViewById(R.id.btnPostuler).setOnClickListener(v ->
                Toast.makeText(this, R.string.bientot, Toast.LENGTH_SHORT).show());
    }

    private void afficher(int idTexte, String valeur) {
        TextView vue = findViewById(idTexte);
        vue.setText(valeur);
    }
}