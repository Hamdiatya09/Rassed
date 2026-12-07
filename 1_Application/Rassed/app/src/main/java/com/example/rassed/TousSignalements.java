package com.example.rassed;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

// =====================================================================
// Écran « Signalements reçus » de l'administrateur.
// Il voit tous les signalements, ceux « En attente » (à affecter) en premier.
// =====================================================================
public class TousSignalements extends AppCompatActivity {

    DatabaseHelper db;
    ArrayList<Signalement> liste;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tous_signalements);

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

        // Clic sur un signalement : ouvrir son détail (où se trouve le bouton « Affecter »)
        ListView listview = (ListView) findViewById(R.id.listview);
        listview.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Intent intent = new Intent(TousSignalements.this, DetailSignalement.class);
                intent.putExtra("id", liste.get(position).id);
                startActivity(intent);
            }
        });
    }

    // À chaque retour sur l'écran : recharger la liste (après une affectation par exemple)
    @Override
    protected void onResume() {
        super.onResume();
        liste = db.getTousLesSignalements();
        ArrayList<String> textes = new ArrayList<String>();
        for (int i = 0; i < liste.size(); i++) {
            Signalement s = liste.get(i);
            textes.add(s.type + " – " + s.portee + "\n" + s.zone + ", " + s.adresse + "\nStatut : " + s.statut);
        }
        ListView listview = (ListView) findViewById(R.id.listview);
        listview.setAdapter(new ArrayAdapter<String>(this, R.layout.item_liste, textes));
    }
}
