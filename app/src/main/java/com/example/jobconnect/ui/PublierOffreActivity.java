package com.example.jobconnect.ui;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.jobconnect.R;
import com.example.jobconnect.database.OffreDao;
import com.example.jobconnect.util.SessionManager;
import com.example.jobconnect.util.Validator;

import java.util.Calendar;
import java.util.Locale;

public class PublierOffreActivity extends AppCompatActivity {
    private EditText etEntreprise;
    private EditText etTitre;
    private EditText etDomaine;
    private EditText etLieu;
    private EditText etDescription;
    private RadioGroup rgType;
    private Button btnDate;
    private String dateLimite = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_publier_offre);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets b = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(b.left, b.top, b.right, b.bottom);
            return insets;
        });

        etEntreprise = findViewById(R.id.etEntreprise);
        etTitre = findViewById(R.id.etTitre);
        etDomaine = findViewById(R.id.etDomaine);
        etLieu = findViewById(R.id.etLieu);
        etDescription = findViewById(R.id.etDescription);
        rgType = findViewById(R.id.rgType);
        btnDate = findViewById(R.id.btnDate);

        // Remplit le nom si l'entreprise existe déjà
        long idUtilisateur = new SessionManager(this).getIdUtilisateur();
        etEntreprise.setText(new OffreDao(this).nomEntreprise(idUtilisateur));

        btnDate.setOnClickListener(v -> choisirDate());
        findViewById(R.id.btnPublier).setOnClickListener(v -> publier(idUtilisateur));
    }

    private void choisirDate() {
        Calendar c = Calendar.getInstance();
        DatePickerDialog dialogue = new DatePickerDialog(this,
                (vue, annee, mois, jour) -> {
                    // Les mois commencent à 0, donc on ajoute 1
                    dateLimite = String.format(Locale.US, "%04d-%02d-%02d",
                            annee, mois + 1, jour);
                    btnDate.setText(getString(R.string.date_choisie, dateLimite));
                },
                c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH));
        // Interdit les dates passées
        dialogue.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        dialogue.show();
    }

    // Affiche une erreur si le champ est vide
    private boolean rempli(EditText champ) {
        if (Validator.estVide(champ.getText().toString())) {
            champ.setError(getString(R.string.champ_obligatoire));
            champ.requestFocus();
            return false;
        }
        return true;
    }

    private String texte(EditText champ) {
        return champ.getText().toString().trim();
    }

    private void publier(long idUtilisateur) {
        if (!rempli(etEntreprise) || !rempli(etTitre) || !rempli(etDomaine)
                || !rempli(etLieu) || !rempli(etDescription)) {
            return;
        }

        int choix = rgType.getCheckedRadioButtonId();
        if (choix == -1) {
            Toast.makeText(this, R.string.erreur_type, Toast.LENGTH_SHORT).show();
            return;
        }
        if (dateLimite.isEmpty()) {
            Toast.makeText(this, R.string.erreur_date, Toast.LENGTH_SHORT).show();
            return;
        }

        String type = "EMPLOI";
        if (choix == R.id.rbStage) {
            type = "STAGE";
        } else if (choix == R.id.rbFreelance) {
            type = "FREELANCE";
        }

        boolean ok = new OffreDao(this).publier(idUtilisateur, texte(etEntreprise),
                texte(etTitre), type, texte(etDomaine), texte(etLieu),
                texte(etDescription), dateLimite);

        if (ok) {
            Toast.makeText(this, R.string.offre_publiee, Toast.LENGTH_SHORT).show();
            finish(); // retour à l'accueil
        } else {
            Toast.makeText(this, R.string.erreur_publication, Toast.LENGTH_LONG).show();
        }
    }
}