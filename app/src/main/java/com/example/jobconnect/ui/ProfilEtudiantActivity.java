package com.example.jobconnect.ui;

import android.net.Uri;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.jobconnect.R;
import com.example.jobconnect.database.ProfilDao;
import com.example.jobconnect.util.SessionManager;
import com.example.jobconnect.util.Validator;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.HashMap;

public class ProfilEtudiantActivity extends AppCompatActivity {
    private long idUtilisateur;
    private TextView tvCv;

    // Ouvre le sélecteur de fichiers, puis appelle enregistrerCv
    private final ActivityResultLauncher<String> choisirCv =
            registerForActivityResult(new ActivityResultContracts.GetContent(),
                    uri -> enregistrerCv(uri));

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profil_etudiant);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets b = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(b.left, b.top, b.right, b.bottom);
            return insets;
        });

        idUtilisateur = new SessionManager(this).getIdUtilisateur();
        tvCv = findViewById(R.id.tvCv);

        // Remplir les champs avec les données de SQLite
        HashMap<String, String> profil = new ProfilDao(this).chargerEtudiant(idUtilisateur);
        remplir(R.id.etNom, profil.get("nom"));
        remplir(R.id.etPrenom, profil.get("prenom"));
        remplir(R.id.etUniversite, profil.get("universite"));
        remplir(R.id.etFiliere, profil.get("filiere"));
        remplir(R.id.etNiveau, profil.get("niveau"));
        remplir(R.id.etCompetences, profil.get("competences"));
        remplir(R.id.etBio, profil.get("bio"));
        tvCv.setText(profil.get("cv_chemin").isEmpty()
                ? R.string.aucun_cv : R.string.cv_ajoute);

        findViewById(R.id.btnChoisirCv).setOnClickListener(v ->
                choisirCv.launch("application/pdf"));
        findViewById(R.id.btnEnregistrer).setOnClickListener(v -> enregistrer());
    }

    private void remplir(int idChamp, String valeur) {
        EditText champ = findViewById(idChamp);
        champ.setText(valeur);
    }

    private String lire(int idChamp) {
        EditText champ = findViewById(idChamp);
        return champ.getText().toString().trim();
    }

    private void enregistrer() {
        if (Validator.estVide(lire(R.id.etNom)) || Validator.estVide(lire(R.id.etPrenom))) {
            Toast.makeText(this, R.string.erreur_nom_prenom, Toast.LENGTH_SHORT).show();
            return;
        }
        boolean ok = new ProfilDao(this).enregistrerEtudiant(idUtilisateur,
                lire(R.id.etNom), lire(R.id.etPrenom), lire(R.id.etUniversite),
                lire(R.id.etFiliere), lire(R.id.etNiveau),
                lire(R.id.etCompetences), lire(R.id.etBio));
        Toast.makeText(this, ok ? R.string.profil_enregistre : R.string.erreur_enregistrement,
                Toast.LENGTH_SHORT).show();
    }

    // Copie le PDF choisi dans le dossier privé de l'application
    private void enregistrerCv(Uri uri) {
        if (uri == null) {
            return; // aucun fichier choisi
        }
        // Un nom différent à chaque fois : les anciennes candidatures gardent leur CV
        File fichier = new File(getFilesDir(),
                "cv_" + idUtilisateur + "_" + System.currentTimeMillis() + ".pdf");

        try (InputStream entree = getContentResolver().openInputStream(uri);
             OutputStream sortie = new FileOutputStream(fichier)) {
            if (entree == null) {
                throw new IOException("Fichier illisible");
            }
            byte[] tampon = new byte[4096];
            int taille;
            while ((taille = entree.read(tampon)) != -1) {
                sortie.write(tampon, 0, taille);
            }
        } catch (IOException | SecurityException e) {
            Toast.makeText(this, R.string.erreur_cv, Toast.LENGTH_LONG).show();
            return;
        }

        // SQLite garde le chemin du fichier, pas le PDF lui-même
        if (new ProfilDao(this).enregistrerCv(idUtilisateur, fichier.getAbsolutePath())) {
            tvCv.setText(R.string.cv_ajoute);
        } else {
            Toast.makeText(this, R.string.erreur_cv, Toast.LENGTH_LONG).show();
        }
    }
}