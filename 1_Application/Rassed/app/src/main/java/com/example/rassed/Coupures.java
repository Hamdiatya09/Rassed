package com.example.rassed;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

// =====================================================================
// Écran « Coupures générales ».
// Le citoyen peut le consulter même SANS être connecté (depuis le Login).
// L'administrateur voit en plus le bouton « Publier une coupure ».
// Consulter une coupure ne crée pas de signalement.
// =====================================================================
public class Coupures extends AppCompatActivity {

    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_coupures);

        // ----- Bouton « Retour » (en haut de l'écran) -----
        // finish() ferme cet écran : on revient à l'écran précédent
        Button btnretour = (Button) findViewById(R.id.btnretour);
        btnretour.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        db = new DatabaseHelper(this);

        // Le bouton « Publier » est visible seulement pour l'administrateur
        Button btnpublier = (Button) findViewById(R.id.btnpublier);
        if (Session.role.equals("admin")) {
            btnpublier.setVisibility(View.VISIBLE);
        } else {
            btnpublier.setVisibility(View.GONE);
        }
        btnpublier.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(Coupures.this, AjoutCoupure.class));
            }
        });
    }

    // À chaque retour sur l'écran (ex : après une publication) : recharger la liste
    @Override
    protected void onResume() {
        super.onResume();
        ArrayList<Coupure> liste = db.getCoupures();
        ArrayList<String> textes = new ArrayList<String>();
        for (int i = 0; i < liste.size(); i++) {
            Coupure c = liste.get(i);
            textes.add("Coupure " + c.type + " – zone " + c.zone + "\n" + c.description + "\nDu " + c.debut + " au " + c.fin);
        }
        ListView listview = (ListView) findViewById(R.id.listview);
        listview.setAdapter(new ArrayAdapter<String>(this, R.layout.item_liste, textes));
    }
}
