package com.example.rassed;

import android.os.Bundle;
import android.widget.Button;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

// =====================================================================
// Écran « Tableau de bord » (administrateur). Il affiche 4 indicateurs,
// tous calculés par des requêtes dans DatabaseHelper :
//  1) le nombre de pannes résolues ;
//  2) les zones qui ont le plus de pannes ;
//  3) le temps moyen de réparation ;
//  4) le meilleur technicien de la semaine (Top 1).
// =====================================================================
public class TableauDeBord extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tableau_de_bord);

        // ----- Bouton « Retour » (en haut de l'écran) -----
        // finish() ferme cet écran : on revient à l'écran précédent
        Button btnretour = (Button) findViewById(R.id.btnretour);
        btnretour.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        DatabaseHelper db = new DatabaseHelper(this);

        // 1) Nombre de pannes résolues (COUNT)
        int resolues = db.compter("SELECT COUNT(*) FROM signalement WHERE statut = 'Résolu'");
        // 3) Temps moyen de réparation en heures
        double heures = db.tempsMoyenReparation();

        // On construit un seul texte avec les 4 indicateurs.
        // String.format("%.1f", heures) arrondit à un chiffre après la virgule.
        String texte = "Pannes résolues : " + resolues
                + "\n\nZones qui ont le plus de pannes :" + db.zonesLesPlusTouchees()
                + "\n\nTemps moyen de réparation : " + String.format("%.1f", heures) + " h"
                + "\n\nMeilleur technicien de la semaine (Top 1) :\n" + db.meilleurTechnicien();

        // Afficher le texte dans la carte de l'écran
        TextView txttableau = (TextView) findViewById(R.id.txttableau);
        txttableau.setText(texte);
    }
}
