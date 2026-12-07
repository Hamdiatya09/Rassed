package com.example.rassed;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

// =====================================================================
// Écran « Techniciens » (administrateur) : gérer les techniciens.
//  - « Ajouter un technicien » ouvre le formulaire de création de compte ;
//  - un appui LONG sur un technicien le supprime.
// =====================================================================
public class ListeTechniciens extends AppCompatActivity {

    DatabaseHelper db;
    ArrayList<Utilisateur> liste;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_liste_techniciens);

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

        // ----- Bouton « Ajouter un technicien » -----
        Button btnajouter = (Button) findViewById(R.id.btnajouter);
        btnajouter.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(ListeTechniciens.this, AjoutTechnicien.class));
            }
        });

        // ----- Appui long sur une ligne : supprimer ce technicien -----
        // (ses signalements non résolus repassent « En attente », voir DatabaseHelper)
        ListView listview = (ListView) findViewById(R.id.listview);
        listview.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {
                db.supprimerTechnicien(liste.get(position).id);
                Toast.makeText(ListeTechniciens.this, "Technicien supprimé", Toast.LENGTH_SHORT).show();
                afficher();     // recharger la liste
                return true;    // true = l'appui long est traité
            }
        });
    }

    // Au retour sur l'écran (ex : après un ajout), on recharge la liste
    @Override
    protected void onResume() {
        super.onResume();
        afficher();
    }

    // Charge tous les techniciens et les affiche dans la ListView
    private void afficher() {
        liste = db.getTechniciens("", "");   // "" = tous les techniciens
        ArrayList<String> textes = new ArrayList<String>();
        for (int i = 0; i < liste.size(); i++) {
            Utilisateur t = liste.get(i);
            textes.add(t.nom + " (" + t.specialite + ", zone " + t.zone + ")\n" + t.email);
        }
        ListView listview = (ListView) findViewById(R.id.listview);
        listview.setAdapter(new ArrayAdapter<String>(this, R.layout.item_liste, textes));
    }
}
