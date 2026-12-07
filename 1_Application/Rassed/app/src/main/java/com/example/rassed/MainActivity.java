package com.example.rassed;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

// =====================================================================
// Écran 1 : page de connexion (Login). C'est le premier écran (voir le Manifest).
// - « Se connecter » : vérifie l'email et le mot de passe, puis ouvre l'espace du rôle.
// - « Créer un compte citoyen » : ouvre l'inscription (le technicien ne peut pas s'inscrire).
// - « Consulter les coupures générales » : accessible SANS connexion.
// =====================================================================
public class MainActivity extends AppCompatActivity {

    DatabaseHelper db;   // pour accéder à la base de données

    // onCreate() est appelée à l'ouverture de l'écran
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);   // affiche le layout XML de cet écran
        db = new DatabaseHelper(this);

        // On revient sur le Login = personne n'est connecté
        Session.id = 0;
        Session.role = "";

        // ----- Bouton « Se connecter » -----
        Button btnconnexion = (Button) findViewById(R.id.btnconnexion);
        btnconnexion.setOnClickListener(new View.OnClickListener() {
            // onClick() est exécutée quand on appuie sur le bouton
            @Override
            public void onClick(View v) {
                // 1) Lire ce que l'utilisateur a tapé
                EditText editemail = (EditText) findViewById(R.id.editemail);
                EditText editmdp = (EditText) findViewById(R.id.editmdp);
                String email = editemail.getText().toString();
                String mdp = editmdp.getText().toString();

                // 2) Contrôle de saisie : les deux champs sont obligatoires
                if (email.matches("") || mdp.matches("")) {
                    Toast.makeText(MainActivity.this, "Remplir l'email et le mot de passe", Toast.LENGTH_SHORT).show();
                    return;   // on arrête ici
                }

                // 3) Chercher le compte dans la base
                Utilisateur u = db.connecter(email, mdp);
                if (u == null) {
                    Toast.makeText(MainActivity.this, "Email ou mot de passe incorrect", Toast.LENGTH_SHORT).show();
                    return;
                }

                // 4) Garder l'utilisateur connecté dans la Session (lisible par tous les écrans)
                Session.id = u.id;
                Session.nom = u.nom;
                Session.role = u.role;
                Session.specialite = u.specialite;
                Session.zone = u.zone;

                // 5) Ouvrir l'accueil qui correspond au rôle avec un Intent
                Intent intent;
                if (u.role.equals("admin")) {
                    intent = new Intent(MainActivity.this, DashboardAdmin.class);
                } else if (u.role.equals("technicien")) {
                    intent = new Intent(MainActivity.this, DashboardTechnicien.class);
                } else {
                    intent = new Intent(MainActivity.this, DashboardCitoyen.class);
                }
                startActivity(intent);
                finish();   // ferme le Login : le bouton retour ne revient pas ici
            }
        });

        // ----- Bouton « Créer un compte citoyen » -----
        Button btninscription = (Button) findViewById(R.id.btninscription);
        btninscription.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, SignUp.class));
            }
        });

        // ----- Bouton « Consulter les coupures générales » (sans connexion) -----
        Button btncoupures = (Button) findViewById(R.id.btncoupures);
        btncoupures.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, Coupures.class));
            }
        });
    }
}
