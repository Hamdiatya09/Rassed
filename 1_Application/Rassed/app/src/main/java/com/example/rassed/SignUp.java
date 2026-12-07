package com.example.rassed;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

// =====================================================================
// Écran « Créer un compte » : inscription d'un CITOYEN.
// (Le technicien n'a pas d'inscription : c'est l'administrateur qui crée son compte.)
// =====================================================================
public class SignUp extends AppCompatActivity {

    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_up);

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

        // ----- Bouton « Créer mon compte » -----
        Button btncreer = (Button) findViewById(R.id.btncreer);
        btncreer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // 1) Lire les champs du formulaire
                EditText editnom = (EditText) findViewById(R.id.editnom);
                EditText editemail = (EditText) findViewById(R.id.editemail);
                EditText editmdp = (EditText) findViewById(R.id.editmdp);
                EditText editzone = (EditText) findViewById(R.id.editzone);
                String nom = editnom.getText().toString();
                String email = editemail.getText().toString();
                String mdp = editmdp.getText().toString();
                String zone = editzone.getText().toString();

                // 2) Vérifier les champs, puis 3) enregistrer
                if (nom.matches("") || email.matches("") || mdp.matches("") || zone.matches("")) {
                    // un champ est vide
                    Toast.makeText(SignUp.this, "Remplir tous les champs", Toast.LENGTH_SHORT).show();
                } else if (db.emailExiste(email)) {
                    // l'email doit être unique
                    Toast.makeText(SignUp.this, "Cet email existe déjà", Toast.LENGTH_SHORT).show();
                } else {
                    // tout est bon : on crée le compte avec le rôle « citoyen »
                    db.ajouterUtilisateur(nom, email, mdp, "citoyen", "", zone);
                    Toast.makeText(SignUp.this, "Compte créé, connectez-vous", Toast.LENGTH_SHORT).show();
                    finish();   // retour à la page de connexion
                }
            }
        });
    }
}
