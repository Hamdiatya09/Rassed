package com.example.rassed;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

// =====================================================================
// Écran « Nouveau technicien » : seul l'administrateur crée le compte
// d'un technicien (nom, email, mot de passe, spécialité, zone).
// Le technicien se connectera ensuite avec cet email et ce mot de passe.
// =====================================================================
public class AjoutTechnicien extends AppCompatActivity {

    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ajout_technicien);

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

        // ----- Bouton « Enregistrer » -----
        Button btnenregistrer = (Button) findViewById(R.id.btnenregistrer);
        btnenregistrer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // 1) Lire le formulaire
                EditText editnom = (EditText) findViewById(R.id.editnom);
                EditText editemail = (EditText) findViewById(R.id.editemail);
                EditText editmdp = (EditText) findViewById(R.id.editmdp);
                EditText editzone = (EditText) findViewById(R.id.editzone);
                RadioButton radioeau = (RadioButton) findViewById(R.id.radioeau);
                RadioButton radioelec = (RadioButton) findViewById(R.id.radioelec);
                RadioButton radionet = (RadioButton) findViewById(R.id.radionet);
                String nom = editnom.getText().toString();
                String email = editemail.getText().toString();
                String mdp = editmdp.getText().toString();
                String zone = editzone.getText().toString();

                // 2) La spécialité = le RadioButton coché
                String specialite = "";
                if (radioeau.isChecked()) {
                    specialite = "Eau";
                } else if (radioelec.isChecked()) {
                    specialite = "Électricité";
                } else if (radionet.isChecked()) {
                    specialite = "Internet";
                }

                // 3) Vérifier puis enregistrer avec le rôle « technicien »
                if (nom.matches("") || email.matches("") || mdp.matches("") || specialite.matches("") || zone.matches("")) {
                    Toast.makeText(AjoutTechnicien.this, "Remplir tous les champs", Toast.LENGTH_SHORT).show();
                } else if (db.emailExiste(email)) {
                    Toast.makeText(AjoutTechnicien.this, "Cet email existe déjà", Toast.LENGTH_SHORT).show();
                } else {
                    db.ajouterUtilisateur(nom, email, mdp, "technicien", specialite, zone);
                    Toast.makeText(AjoutTechnicien.this, "Technicien ajouté", Toast.LENGTH_SHORT).show();
                    finish();   // retour à la liste, qui se recharge dans onResume()
                }
            }
        });
    }
}
