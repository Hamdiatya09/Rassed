package com.example.rassed;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

// =====================================================================
// Accueil de l'administrateur (il n'y en a qu'un) : un bouton par fonction.
// =====================================================================
public class DashboardAdmin extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard_admin);

        // ----- « Signalements reçus » : pour les consulter et les affecter -----
        Button btnsignalements = (Button) findViewById(R.id.btnsignalements);
        btnsignalements.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(DashboardAdmin.this, TousSignalements.class));
            }
        });

        // ----- « Techniciens » : liste, ajout et suppression -----
        Button btntechniciens = (Button) findViewById(R.id.btntechniciens);
        btntechniciens.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(DashboardAdmin.this, ListeTechniciens.class));
            }
        });

        // ----- « Coupures » : liste + bouton « Publier » (visible seulement pour l'admin) -----
        Button btncoupures = (Button) findViewById(R.id.btncoupures);
        btncoupures.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(DashboardAdmin.this, Coupures.class));
            }
        });

        // ----- « Tableau de bord » : les indicateurs -----
        Button btntableau = (Button) findViewById(R.id.btntableau);
        btntableau.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(DashboardAdmin.this, TableauDeBord.class));
            }
        });

        // ----- « Déconnexion » -----
        Button btndeconnexion = (Button) findViewById(R.id.btndeconnexion);
        btndeconnexion.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(DashboardAdmin.this, MainActivity.class));
                finish();
            }
        });
    }
}
