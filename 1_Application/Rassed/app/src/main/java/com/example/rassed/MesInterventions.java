package com.example.rassed;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

// =====================================================================
// Écran des signalements du technicien. Il ne voit QUE ceux qui lui
// sont affectés (règle de gestion). Deux modes, comme pour le citoyen :
//  - historique = false : signalements à traiter (Affecté, En cours) ;
//  - historique = true  : signalements résolus.
// =====================================================================
public class MesInterventions extends AppCompatActivity {

    DatabaseHelper db;
    ArrayList<Signalement> liste;
    boolean historique;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mes_interventions);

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

        // Mode envoyé par l'accueil du technicien
        historique = getIntent().getExtras().getBoolean("historique");

        TextView txttitre = (TextView) findViewById(R.id.txttitre);
        if (historique) {
            txttitre.setText("Historique des interventions");
        } else {
            txttitre.setText("Signalements affectés");
        }

        // Clic sur un signalement : ouvrir son détail pour changer le statut
        ListView listview = (ListView) findViewById(R.id.listview);
        listview.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Intent intent = new Intent(MesInterventions.this, DetailSignalement.class);
                intent.putExtra("id", liste.get(position).id);
                startActivity(intent);
            }
        });
    }

    // À chaque retour sur l'écran : recharger la liste (le statut a pu changer)
    @Override
    protected void onResume() {
        super.onResume();
        liste = db.getSignalementsTechnicien(Session.id, historique);
        ArrayList<String> textes = new ArrayList<String>();
        for (int i = 0; i < liste.size(); i++) {
            Signalement s = liste.get(i);
            // La gravité peut être vide si l'administrateur ne l'a pas définie
            String gravite = s.gravite;
            if (gravite.equals("")) {
                gravite = "non définie";
            }
            textes.add(s.type + " – " + s.zone + ", " + s.adresse + "\nGravité : " + gravite + "\nStatut : " + s.statut);
        }
        ListView listview = (ListView) findViewById(R.id.listview);
        listview.setAdapter(new ArrayAdapter<String>(this, R.layout.item_liste, textes));
    }
}
