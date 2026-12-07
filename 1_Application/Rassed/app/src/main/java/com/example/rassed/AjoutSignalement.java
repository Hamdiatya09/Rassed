package com.example.rassed;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

// =====================================================================
// Écran « Signaler un problème » : le citoyen crée un nouveau signalement.
// Il indique le type (eau, électricité, Internet), la portée (maison,
// immeuble, quartier), la localisation (zone, adresse) et une description.
// =====================================================================
public class AjoutSignalement extends AppCompatActivity {

    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ajout_signalement);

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

        // On remplit la zone avec celle du citoyen (il peut la changer)
        EditText editzone = (EditText) findViewById(R.id.editzone);
        editzone.setText(Session.zone);

        // ----- Bouton « Envoyer le signalement » -----
        Button btnenvoyer = (Button) findViewById(R.id.btnenvoyer);
        btnenvoyer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // 1) Récupérer tous les éléments du formulaire
                RadioButton radioeau = (RadioButton) findViewById(R.id.radioeau);
                RadioButton radioelec = (RadioButton) findViewById(R.id.radioelec);
                RadioButton radionet = (RadioButton) findViewById(R.id.radionet);
                RadioButton radiomaison = (RadioButton) findViewById(R.id.radiomaison);
                RadioButton radioimmeuble = (RadioButton) findViewById(R.id.radioimmeuble);
                RadioButton radioquartier = (RadioButton) findViewById(R.id.radioquartier);
                EditText editzone = (EditText) findViewById(R.id.editzone);
                EditText editadresse = (EditText) findViewById(R.id.editadresse);
                EditText editdescription = (EditText) findViewById(R.id.editdescription);

                // 2) Remplir un objet Signalement avec les valeurs choisies
                Signalement s = new Signalement();

                // Type : on regarde quel RadioButton est coché (isChecked)
                s.type = "";
                if (radioeau.isChecked()) {
                    s.type = "Eau";
                } else if (radioelec.isChecked()) {
                    s.type = "Électricité";
                } else if (radionet.isChecked()) {
                    s.type = "Internet";
                }

                // Portée : même principe
                s.portee = "";
                if (radiomaison.isChecked()) {
                    s.portee = "Maison";
                } else if (radioimmeuble.isChecked()) {
                    s.portee = "Immeuble";
                } else if (radioquartier.isChecked()) {
                    s.portee = "Quartier";
                }

                // Localisation et description : texte des champs
                s.zone = editzone.getText().toString();
                s.adresse = editadresse.getText().toString();
                s.description = editdescription.getText().toString();

                // 3) Contrôle de saisie : type, portée, zone et adresse sont obligatoires
                if (s.type.matches("") || s.portee.matches("") || s.zone.matches("") || s.adresse.matches("")) {
                    Toast.makeText(AjoutSignalement.this, "Choisir le type et la portée, et remplir la zone et l'adresse", Toast.LENGTH_SHORT).show();
                    return;
                }

                // 4) Enregistrer : le signalement est créé avec le statut « En attente »
                db.ajouterSignalement(s);
                Toast.makeText(AjoutSignalement.this, "Signalement envoyé", Toast.LENGTH_SHORT).show();
                finish();   // retour à l'accueil
            }
        });
    }
}
