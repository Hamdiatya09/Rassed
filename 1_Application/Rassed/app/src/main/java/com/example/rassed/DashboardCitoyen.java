package com.example.rassed;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

// =====================================================================
// Accueil du citoyen : un bouton par fonctionnalité.
// Chaque bouton ouvre un autre écran avec un Intent.
// =====================================================================
public class DashboardCitoyen extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard_citoyen);

        // ----- « Signaler un problème » : ouvre le formulaire -----
        Button btnsignaler = (Button) findViewById(R.id.btnsignaler);
        btnsignaler.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(DashboardCitoyen.this, AjoutSignalement.class));
            }
        });

        // ----- « Suivi » : les signalements pas encore résolus -----
        // putExtra envoie une information à l'écran suivant (ici historique = false)
        Button btnsuivi = (Button) findViewById(R.id.btnsuivi);
        btnsuivi.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(DashboardCitoyen.this, MesSignalements.class);
                intent.putExtra("historique", false);
                startActivity(intent);
            }
        });

        // ----- « Historique » : les signalements résolus (même écran, historique = true) -----
        Button btnhistorique = (Button) findViewById(R.id.btnhistorique);
        btnhistorique.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(DashboardCitoyen.this, MesSignalements.class);
                intent.putExtra("historique", true);
                startActivity(intent);
            }
        });

        // ----- « Coupures » : les coupures générales publiées -----
        Button btncoupures = (Button) findViewById(R.id.btncoupures);
        btncoupures.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(DashboardCitoyen.this, Coupures.class));
            }
        });

        // ----- « Mon profil » -----
        Button btnprofil = (Button) findViewById(R.id.btnprofil);
        btnprofil.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(DashboardCitoyen.this, Profil.class));
            }
        });

        // ----- « Déconnexion » : retour au Login (qui vide la Session) -----
        Button btndeconnexion = (Button) findViewById(R.id.btndeconnexion);
        btndeconnexion.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(DashboardCitoyen.this, MainActivity.class));
                finish();
            }
        });
    }

    // onResume() est appelée à chaque fois que l'écran redevient visible
    // (par exemple au retour de « Mon profil ») : on remet à jour le message,
    // car le nom ou la zone ont pu changer.
    @Override
    protected void onResume() {
        super.onResume();
        TextView txtbonjour = (TextView) findViewById(R.id.txtbonjour);
        txtbonjour.setText("Bonjour " + Session.nom + " (zone " + Session.zone + ")");
    }
}
