package com.example.jobconnect.ui;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.jobconnect.R;
import com.example.jobconnect.database.ProfilDao;
import com.example.jobconnect.util.SessionManager;
import com.example.jobconnect.util.Validator;

import java.util.HashMap;

public class ProfilEntrepriseActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profil_entreprise);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets b = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(b.left, b.top, b.right, b.bottom);
            return insets;
        });

        long idUtilisateur = new SessionManager(this).getIdUtilisateur();

        HashMap<String, String> profil = new ProfilDao(this).chargerEntreprise(idUtilisateur);
        remplir(R.id.etEntreprise, profil.get("nom_entreprise"));
        remplir(R.id.etSecteur, profil.get("secteur"));
        remplir(R.id.etAdresse, profil.get("adresse"));
        remplir(R.id.etSiteWeb, profil.get("site_web"));
        remplir(R.id.etDescription, profil.get("description"));

        findViewById(R.id.btnEnregistrer).setOnClickListener(v -> enregistrer(idUtilisateur));
    }

    private void remplir(int idChamp, String valeur) {
        EditText champ = findViewById(idChamp);
        champ.setText(valeur);
    }

    private String lire(int idChamp) {
        EditText champ = findViewById(idChamp);
        return champ.getText().toString().trim();
    }

    private void enregistrer(long idUtilisateur) {
        if (Validator.estVide(lire(R.id.etEntreprise))) {
            Toast.makeText(this, R.string.erreur_nom_entreprise, Toast.LENGTH_SHORT).show();
            return;
        }
        boolean ok = new ProfilDao(this).enregistrerEntreprise(idUtilisateur,
                lire(R.id.etEntreprise), lire(R.id.etSecteur), lire(R.id.etAdresse),
                lire(R.id.etSiteWeb), lire(R.id.etDescription));
        Toast.makeText(this, ok ? R.string.profil_enregistre : R.string.erreur_enregistrement,
                Toast.LENGTH_SHORT).show();
    }
}