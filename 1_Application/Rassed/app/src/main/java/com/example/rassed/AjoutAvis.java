package com.example.rassed;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RatingBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

// =====================================================================
// Écran « Votre avis » : après la résolution, le citoyen note le travail
// du technicien de 1 à 5 étoiles (RatingBar) et peut écrire un commentaire.
// =====================================================================
public class AjoutAvis extends AppCompatActivity {

    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ajout_avis);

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
        // « final » pour pouvoir l'utiliser dans onClick()
        final int idSignalement = getIntent().getExtras().getInt("id");

        // ----- Bouton « Envoyer mon avis » -----
        Button btnenvoyer = (Button) findViewById(R.id.btnenvoyer);
        btnenvoyer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                RatingBar ratingnote = (RatingBar) findViewById(R.id.ratingnote);
                EditText editcommentaire = (EditText) findViewById(R.id.editcommentaire);
                int note = (int) ratingnote.getRating();   // nombre d'étoiles choisies (0 à 5)

                // La note est obligatoire (au moins 1 étoile)
                if (note == 0) {
                    Toast.makeText(AjoutAvis.this, "Choisir une note de 1 à 5", Toast.LENGTH_SHORT).show();
                    return;
                }

                // On garde aussi le technicien qui a fait la réparation
                Signalement s = db.getSignalement(idSignalement);
                Avis a = new Avis();
                a.idSignalement = idSignalement;
                a.idTechnicien = s.idTechnicien;
                a.note = note;
                a.commentaire = editcommentaire.getText().toString();   // facultatif
                db.ajouterAvis(a);

                Toast.makeText(AjoutAvis.this, "Merci pour votre avis", Toast.LENGTH_SHORT).show();
                finish();   // au retour, le bouton « Donner mon avis » disparaît
            }
        });
    }
}
