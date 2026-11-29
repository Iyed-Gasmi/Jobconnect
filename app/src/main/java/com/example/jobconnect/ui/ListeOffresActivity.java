package com.example.jobconnect.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ListView;
import android.widget.SimpleAdapter;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.jobconnect.R;
import com.example.jobconnect.database.OffreDao;

import java.util.ArrayList;
import java.util.HashMap;

public class ListeOffresActivity extends AppCompatActivity {
    private ListView lvOffres;
    private ArrayList<HashMap<String, String>> offres;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_liste_offres);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets b = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(b.left, b.top, b.right, b.bottom);
            return insets;
        });

        lvOffres = findViewById(R.id.lvOffres);
        // Message affiché quand la liste est vide
        lvOffres.setEmptyView(findViewById(R.id.tvVide));

        // Clic sur une offre : ouvrir son détail
        lvOffres.setOnItemClickListener((parent, vue, position, id) -> {
            Intent intent = new Intent(this, DetailOffresActivity.class);
            intent.putExtra("id_offre", Long.parseLong(offres.get(position).get("id")));
            startActivity(intent);
        });
    }

    // Appelée à chaque affichage de l'écran : la liste est actualisée
    @Override
    protected void onResume() {
        super.onResume();
        offres = new OffreDao(this).listerOuvertes();
        SimpleAdapter adaptateur = new SimpleAdapter(this, offres, R.layout.item_offre,
                new String[]{"titre", "infos"},
                new int[]{R.id.tvItemTitre, R.id.tvItemInfos});
        lvOffres.setAdapter(adaptateur);
    }
}