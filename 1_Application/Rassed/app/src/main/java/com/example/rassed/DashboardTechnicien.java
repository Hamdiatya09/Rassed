package com.example.rassed;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

// =====================================================================
// Accueil du technicien : ses signalements affectés, son historique,
// et la déconnexion.
// =====================================================================
public class DashboardTechnicien extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard_technicien);

        // Message d'accueil avec la spécialité et la zone du technicien (lues dans la Session)
        TextView txtbonjour = (TextView) findViewById(R.id.txtbonjour);
        txtbonjour.setText("Bonjour " + Session.nom + "\nSpécialité : " + Session.specialite + " – Zone : " + Session.zone);

        // ----- « Signalements affectés » : ceux à traiter (historique = false) -----
        Button btninterventions = (Button) findViewById(R.id.btninterventions);
        btninterventions.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(DashboardTechnicien.this, MesInterventions.class);
                intent.putExtra("historique", false);
                startActivity(intent);
            }
        });

        // ----- « Historique » : ceux déjà résolus (historique = true) -----
        Button btnhistorique = (Button) findViewById(R.id.btnhistorique);
        btnhistorique.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(DashboardTechnicien.this, MesInterventions.class);
                intent.putExtra("historique", true);
                startActivity(intent);
            }
        });

        // ----- « Déconnexion » -----
        Button btndeconnexion = (Button) findViewById(R.id.btndeconnexion);
        btndeconnexion.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(DashboardTechnicien.this, MainActivity.class));
                finish();
            }
        });
    }
}
