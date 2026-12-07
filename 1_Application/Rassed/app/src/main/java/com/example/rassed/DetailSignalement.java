package com.example.rassed;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

// =====================================================================
// Écran « Détail du signalement », commun aux trois rôles.
// Il affiche toutes les informations du signalement, puis SEULEMENT
// les boutons autorisés selon le rôle et le statut :
//  - administrateur + « En attente »      → « Affecter à un technicien »
//  - son technicien + « Affecté »         → « Commencer l'intervention »
//  - son technicien + « En cours »        → « Marquer comme résolu »
//  - le citoyen auteur + « Résolu » sans avis → « Donner mon avis »
// =====================================================================
public class DetailSignalement extends AppCompatActivity {

    DatabaseHelper db;
    int idSignalement;   // l'id reçu de l'écran précédent

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail_signalement);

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

        // Lire l'id du signalement envoyé avec putExtra("id", ...)
        idSignalement = getIntent().getExtras().getInt("id");

        // ----- Administrateur : ouvrir l'écran d'affectation -----
        Button btnaffecter = (Button) findViewById(R.id.btnaffecter);
        btnaffecter.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(DetailSignalement.this, Affectation.class);
                intent.putExtra("id", idSignalement);
                startActivity(intent);
            }
        });

        // ----- Technicien : commencer l'intervention (statut « En cours ») -----
        Button btncommencer = (Button) findViewById(R.id.btncommencer);
        btncommencer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                db.commencer(idSignalement);
                Toast.makeText(DetailSignalement.this, "Intervention commencée", Toast.LENGTH_SHORT).show();
                afficher();   // réafficher pour voir le nouveau statut et les bons boutons
            }
        });

        // ----- Technicien : la réparation est terminée (statut « Résolu ») -----
        Button btnresolu = (Button) findViewById(R.id.btnresolu);
        btnresolu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                db.resoudre(idSignalement);
                Toast.makeText(DetailSignalement.this, "Signalement résolu", Toast.LENGTH_SHORT).show();
                afficher();
            }
        });

        // ----- Citoyen : donner son avis après la résolution -----
        Button btnavis = (Button) findViewById(R.id.btnavis);
        btnavis.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(DetailSignalement.this, AjoutAvis.class);
                intent.putExtra("id", idSignalement);
                startActivity(intent);
            }
        });
    }

    // À chaque retour sur l'écran (ex : après l'affectation ou l'avis) : réafficher
    @Override
    protected void onResume() {
        super.onResume();
        afficher();
    }

    // Affiche le signalement et montre seulement les boutons autorisés
    private void afficher() {
        // 1) Charger le signalement depuis la base
        Signalement s = db.getSignalement(idSignalement);
        if (s == null) {          // il n'existe plus : on ferme l'écran
            finish();
            return;
        }

        // 2) Préparer les textes à afficher
        String gravite = s.gravite;
        if (gravite.equals("")) {
            gravite = "non définie";
        }
        String technicien = "pas encore affecté";
        if (s.idTechnicien != 0) {
            Utilisateur t = db.getUtilisateur(s.idTechnicien);
            if (t != null) {      // t peut être null si le technicien a été supprimé
                technicien = t.nom;
            }
        }

        // 3) Afficher toutes les informations dans la carte
        TextView txtdetail = (TextView) findViewById(R.id.txtdetail);
        txtdetail.setText("Type : " + s.type + " (" + s.portee + ")"
                + "\nLocalisation : " + s.zone + ", " + s.adresse
                + "\nDescription : " + s.description
                + "\nGravité : " + gravite
                + "\nStatut : " + s.statut
                + "\nTechnicien : " + technicien
                + "\n\nCréé le : " + DatabaseHelper.date(s.dateCreation)
                + "\nIntervention commencée le : " + DatabaseHelper.date(s.dateDebut)
                + "\nRésolu le : " + DatabaseHelper.date(s.dateResolution));

        // 4) Qui regarde l'écran ?
        boolean auteur = Session.role.equals("citoyen") && s.idCitoyen == Session.id;           // le citoyen qui l'a créé
        boolean sonTechnicien = Session.role.equals("technicien") && s.idTechnicien == Session.id; // le technicien affecté

        // 5) Montrer ou cacher chaque bouton selon le rôle et le statut
        montrer(R.id.btnaffecter, Session.role.equals("admin") && s.statut.equals("En attente"));
        montrer(R.id.btncommencer, sonTechnicien && s.statut.equals("Affecté"));
        montrer(R.id.btnresolu, sonTechnicien && s.statut.equals("En cours"));
        montrer(R.id.btnavis, auteur && s.statut.equals("Résolu") && !db.avisExiste(s.id));
    }

    // Montre (VISIBLE) ou cache (GONE) un élément de l'écran
    private void montrer(int id, boolean visible) {
        View vue = findViewById(id);
        if (visible) {
            vue.setVisibility(View.VISIBLE);
        } else {
            vue.setVisibility(View.GONE);
        }
    }
}
