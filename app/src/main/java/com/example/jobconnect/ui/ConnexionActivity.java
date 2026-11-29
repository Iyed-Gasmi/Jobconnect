package com.example.jobconnect.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.jobconnect.AccueilActivity;
import com.example.jobconnect.R;
import com.example.jobconnect.database.UtilisateurDao;
import com.example.jobconnect.model.Utilisateur;
import com.example.jobconnect.util.SessionManager;
import com.example.jobconnect.util.Validator;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ConnexionActivity extends AppCompatActivity {
    private final ExecutorService executeur = Executors.newSingleThreadExecutor();
    private EditText etEmail;
    private EditText etMotDePasse;
    private Button btnConnexion;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_connexion);

        // Évite que l'écran passe sous les barres du téléphone et le clavier
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets b = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(b.left, b.top, b.right, b.bottom);
            return insets;
        });

        etEmail = findViewById(R.id.etEmail);
        etMotDePasse = findViewById(R.id.etMotDePasse);
        btnConnexion = findViewById(R.id.btnConnexion);

        btnConnexion.setOnClickListener(v -> connecter());

        // Connexion -> Inscription
        findViewById(R.id.tvCreerCompte).setOnClickListener(v ->
                startActivity(new Intent(this, InscriptionActivity.class)));
    }

    private void connecter() {
        String email = etEmail.getText().toString().trim();
        String motDePasse = etMotDePasse.getText().toString();

        if (!Validator.emailValide(email)) {
            etEmail.setError(getString(R.string.erreur_email));
            return;
        }
        if (motDePasse.isEmpty()) {
            etMotDePasse.setError(getString(R.string.champ_obligatoire));
            return;
        }

        btnConnexion.setEnabled(false);
        executeur.execute(() -> {
            Utilisateur u = new UtilisateurDao(this).connecter(email, motDePasse);
            runOnUiThread(() -> {
                btnConnexion.setEnabled(true);
                if (u == null) {
                    Toast.makeText(this, R.string.erreur_connexion, Toast.LENGTH_LONG).show();
                    return;
                }
                new SessionManager(this).creerSession(u.getId(), u.getRole());

                // Connexion -> Accueil, sans retour possible vers la connexion
                Intent intent = new Intent(this, AccueilActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
            });
        });
    }

    @Override
    protected void onDestroy() {
        executeur.shutdown();
        super.onDestroy();
    }
}