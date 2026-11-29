package com.example.jobconnect.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.jobconnect.R;
import com.example.jobconnect.database.UtilisateurDao;
import com.example.jobconnect.model.Role;
import com.example.jobconnect.util.Validator;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class InscriptionActivity extends AppCompatActivity {
    private final ExecutorService executeur = Executors.newSingleThreadExecutor();
    private EditText etNom;
    private EditText etPrenom;
    private EditText etEmail;
    private EditText etMotDePasse;
    private EditText etConfirmation;
    private RadioGroup rgRole;
    private Button btnInscription;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inscription);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets b = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(b.left, b.top, b.right, b.bottom);
            return insets;
        });

        etNom = findViewById(R.id.etNom);
        etPrenom = findViewById(R.id.etPrenom);
        etEmail = findViewById(R.id.etEmail);
        etMotDePasse = findViewById(R.id.etMotDePasse);
        etConfirmation = findViewById(R.id.etConfirmation);
        rgRole = findViewById(R.id.rgRole);
        btnInscription = findViewById(R.id.btnInscription);

        // Nom et prénom : seulement pour l'étudiant
        rgRole.setOnCheckedChangeListener((groupe, id) -> {
            int visibilite = id == R.id.rbRecruteur ? View.GONE : View.VISIBLE;
            etNom.setVisibility(visibilite);
            etPrenom.setVisibility(visibilite);
        });

        btnInscription.setOnClickListener(v -> inscrire());
    }

    private void inscrire() {
        String nom = etNom.getText().toString().trim();
        String prenom = etPrenom.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String motDePasse = etMotDePasse.getText().toString();
        String confirmation = etConfirmation.getText().toString();

        int choix = rgRole.getCheckedRadioButtonId();
        if (choix == -1) {
            Toast.makeText(this, R.string.erreur_role, Toast.LENGTH_SHORT).show();
            return;
        }
        Role role = choix == R.id.rbEtudiant ? Role.ETUDIANT : Role.RECRUTEUR;

        if (role == Role.ETUDIANT && Validator.estVide(nom)) {
            etNom.setError(getString(R.string.champ_obligatoire));
            return;
        }
        if (role == Role.ETUDIANT && Validator.estVide(prenom)) {
            etPrenom.setError(getString(R.string.champ_obligatoire));
            return;
        }
        if (!Validator.emailValide(email)) {
            etEmail.setError(getString(R.string.erreur_email));
            return;
        }
        if (!Validator.motDePasseValide(motDePasse)) {
            etMotDePasse.setError(getString(R.string.erreur_mdp));
            return;
        }
        if (!motDePasse.equals(confirmation)) {
            etConfirmation.setError(getString(R.string.erreur_confirmation));
            return;
        }

        btnInscription.setEnabled(false);
        executeur.execute(() -> {
            long id = new UtilisateurDao(this).inscrire(email, motDePasse, role, nom, prenom);
            runOnUiThread(() -> {
                btnInscription.setEnabled(true);
                if (id == -1) {
                    Toast.makeText(this, R.string.erreur_inscription, Toast.LENGTH_LONG).show();
                    return;
                }
                Toast.makeText(this, R.string.inscription_reussie, Toast.LENGTH_SHORT).show();
                finish(); // Inscription -> retour à la connexion
            });
        });
    }

    @Override
    protected void onDestroy() {
        executeur.shutdown();
        super.onDestroy();
    }
}