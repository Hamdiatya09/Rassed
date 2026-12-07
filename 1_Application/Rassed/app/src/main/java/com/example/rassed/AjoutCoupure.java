package com.example.rassed;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

// =====================================================================
// Écran « Publier une coupure » (administrateur) : il publie une coupure
// générale et définit la zone concernée.
// =====================================================================
public class AjoutCoupure extends AppCompatActivity {

    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ajout_coupure);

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

        // ----- Bouton « Publier » -----
        Button btnpublier = (Button) findViewById(R.id.btnpublier);
        btnpublier.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // 1) Lire le formulaire
                RadioButton radioeau = (RadioButton) findViewById(R.id.radioeau);
                RadioButton radioelec = (RadioButton) findViewById(R.id.radioelec);
                RadioButton radionet = (RadioButton) findViewById(R.id.radionet);
                EditText editzone = (EditText) findViewById(R.id.editzone);
                EditText editdescription = (EditText) findViewById(R.id.editdescription);
                EditText editdebut = (EditText) findViewById(R.id.editdebut);
                EditText editfin = (EditText) findViewById(R.id.editfin);

                // 2) Remplir un objet Coupure
                Coupure c = new Coupure();
                c.type = "";
                if (radioeau.isChecked()) {
                    c.type = "Eau";
                } else if (radioelec.isChecked()) {
                    c.type = "Électricité";
                } else if (radionet.isChecked()) {
                    c.type = "Internet";
                }
                c.zone = editzone.getText().toString();
                c.description = editdescription.getText().toString();
                c.debut = editdebut.getText().toString();
                c.fin = editfin.getText().toString();

                // 3) Tous les champs sont obligatoires, puis on enregistre
                if (c.type.matches("") || c.zone.matches("") || c.description.matches("") || c.debut.matches("") || c.fin.matches("")) {
                    Toast.makeText(AjoutCoupure.this, "Remplir tous les champs", Toast.LENGTH_SHORT).show();
                } else {
                    db.ajouterCoupure(c);
                    Toast.makeText(AjoutCoupure.this, "Coupure publiée", Toast.LENGTH_SHORT).show();
                    finish();   // retour à la liste des coupures
                }
            }
        });
    }
}
