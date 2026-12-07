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
// Écran des signalements du citoyen. Il sert à deux choses :
//  - « Suivi »      (historique = false) : signalements pas encore résolus ;
//  - « Historique » (historique = true)  : signalements résolus.
// La valeur « historique » est envoyée par l'accueil avec putExtra.
// =====================================================================
public class MesSignalements extends AppCompatActivity {

    DatabaseHelper db;
    ArrayList<Signalement> liste;   // les signalements affichés (même ordre que la ListView)
    boolean historique;             // true = historique, false = suivi

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mes_signalements);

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

        // Lire l'information envoyée par l'écran précédent
        historique = getIntent().getExtras().getBoolean("historique");

        // Changer le titre selon le mode
        TextView txttitre = (TextView) findViewById(R.id.txttitre);
        if (historique) {
            txttitre.setText("Historique de mes signalements");
        } else {
            txttitre.setText("Suivi de mes signalements");
        }

        // Clic sur une ligne de la liste : ouvrir le détail de ce signalement.
        // « position » = numéro de la ligne touchée, on retrouve le signalement dans « liste ».
        ListView listview = (ListView) findViewById(R.id.listview);
        listview.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Intent intent = new Intent(MesSignalements.this, DetailSignalement.class);
                intent.putExtra("id", liste.get(position).id);   // on envoie l'id du signalement
                startActivity(intent);
            }
        });
    }

    // onResume() : appelée à chaque retour sur l'écran, donc la liste est toujours à jour
    // (par exemple si le statut a changé ou si un avis a été donné).
    @Override
    protected void onResume() {
        super.onResume();
        // 1) Charger les signalements depuis la base
        liste = db.getSignalementsCitoyen(Session.id, historique);

        // 2) Préparer un texte par signalement
        ArrayList<String> textes = new ArrayList<String>();
        for (int i = 0; i < liste.size(); i++) {
            Signalement s = liste.get(i);
            textes.add(s.type + " – " + s.portee + "\n" + s.zone + ", " + s.adresse + "\nStatut : " + s.statut);
        }

        // 3) Afficher les textes dans la ListView avec un ArrayAdapter
        //    (item_liste = le style d'une ligne : une carte blanche)
        ListView listview = (ListView) findViewById(R.id.listview);
        listview.setAdapter(new ArrayAdapter<String>(this, R.layout.item_liste, textes));
    }
}
