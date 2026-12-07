package com.example.rassed;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

// =====================================================================
// Écran « Mon profil » : le citoyen modifie ses informations personnelles
// (nom, mot de passe, zone). L'email ne change pas : il sert d'identifiant.
// =====================================================================
public class Profil extends AppCompatActivity {

    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profil);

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

        // 1) Charger les informations actuelles du citoyen connecté
        Utilisateur u = db.getUtilisateur(Session.id);
        TextView txtemail = (TextView) findViewById(R.id.txtemail);
        // « final » : obligatoire pour utiliser ces variables dans onClick() plus bas
        final EditText editnom = (EditText) findViewById(R.id.editnom);
        final EditText editmdp = (EditText) findViewById(R.id.editmdp);
        final EditText editzone = (EditText) findViewById(R.id.editzone);

        // 2) Remplir le formulaire avec ces informations
        txtemail.setText("Email : " + u.email);
        editnom.setText(u.nom);
        editmdp.setText(u.motdepasse);
        editzone.setText(u.zone);

        // ----- Bouton « Enregistrer » -----
        Button btnenregistrer = (Button) findViewById(R.id.btnenregistrer);
        btnenregistrer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String nom = editnom.getText().toString();
                String mdp = editmdp.getText().toString();
                String zone = editzone.getText().toString();
                if (nom.matches("") || mdp.matches("") || zone.matches("")) {
                    Toast.makeText(Profil.this, "Remplir tous les champs", Toast.LENGTH_SHORT).show();
                } else {
                    // Enregistrer dans la base
                    db.modifierProfil(Session.id, nom, mdp, zone);
                    // Mettre aussi à jour la Session (l'accueil affiche le nom et la zone)
                    Session.nom = nom;
                    Session.zone = zone;
                    Toast.makeText(Profil.this, "Profil enregistré", Toast.LENGTH_SHORT).show();
                    finish();   // retour à l'accueil
                }
            }
        });
    }
}
