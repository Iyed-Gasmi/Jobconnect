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
import com.example.jobconnect.database.CandidatureDao;
import com.example.jobconnect.util.SessionManager;

import java.util.ArrayList;
import java.util.HashMap;

public class MesCandidaturesActivity extends AppCompatActivity {
    private ListView lvCandidatures;
    private ArrayList<HashMap<String, String>> candidatures;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mes_candidatures);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets b = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(b.left, b.top, b.right, b.bottom);
            return insets;
        });

        lvCandidatures = findViewById(R.id.lvCandidatures);
        lvCandidatures.setEmptyView(findViewById(R.id.tvVide));

        // Clic : revoir le détail de l'offre
        lvCandidatures.setOnItemClickListener((parent, vue, position, id) -> {
            Intent intent = new Intent(this, DetailOffresActivity.class);
            intent.putExtra("id_offre",
                    Long.parseLong(candidatures.get(position).get("id_offre")));
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        long idUtilisateur = new SessionManager(this).getIdUtilisateur();
        candidatures = new CandidatureDao(this).mesCandidatures(idUtilisateur);
        // On réutilise le design item_offre
        SimpleAdapter adaptateur = new SimpleAdapter(this, candidatures, R.layout.item_offre,
                new String[]{"titre", "infos"},
                new int[]{R.id.tvItemTitre, R.id.tvItemInfos});
        lvCandidatures.setAdapter(adaptateur);
    }
}