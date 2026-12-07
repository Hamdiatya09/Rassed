package com.example.rassed;

import android.os.Bundle;
import android.widget.Button;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.RadioButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

// =====================================================================
// Écran « Affectation » (administrateur).
// L'administrateur affecte MANUELLEMENT le signalement à un technicien,
// selon le type de problème et la localisation :
//  - seuls les techniciens du même type sont proposés ;
//  - ceux de la même zone sont en haut de la liste.
// Il peut aussi choisir la gravité (facultatif) avant de toucher un technicien.
// =====================================================================
public class Affectation extends AppCompatActivity {

    DatabaseHelper db;
    ArrayList<Utilisateur> techniciens;   // les techniciens affichés dans la liste
    int idSignalement;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_affectation);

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
        idSignalement = getIntent().getExtras().getInt("id");

        // 1) Afficher le signalement à affecter
        Signalement s = db.getSignalement(idSignalement);
        TextView txtinfo = (TextView) findViewById(R.id.txtinfo);
        txtinfo.setText("Signalement : " + s.type + " – " + s.zone + ", " + s.adresse
                + "\nTechniciens " + s.type + " (zone " + s.zone + " en premier) :");

        // 2) Charger et afficher les techniciens du même type (même zone en premier)
        techniciens = db.getTechniciens(s.type, s.zone);
        ArrayList<String> textes = new ArrayList<String>();
        for (int i = 0; i < techniciens.size(); i++) {
            Utilisateur t = techniciens.get(i);
            textes.add(t.nom + " – zone " + t.zone + "\n" + t.email);
        }
        ListView listview = (ListView) findViewById(R.id.listview);
        listview.setAdapter(new ArrayAdapter<String>(this, R.layout.item_liste, textes));

        // 3) Clic sur un technicien : lire la gravité choisie, puis affecter
        listview.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                RadioButton radiofaible = (RadioButton) findViewById(R.id.radiofaible);
                RadioButton radiomoyenne = (RadioButton) findViewById(R.id.radiomoyenne);
                RadioButton radioelevee = (RadioButton) findViewById(R.id.radioelevee);
                String gravite = "";   // vide = gravité non définie (c'est permis)
                if (radiofaible.isChecked()) {
                    gravite = "Faible";
                } else if (radiomoyenne.isChecked()) {
                    gravite = "Moyenne";
                } else if (radioelevee.isChecked()) {
                    gravite = "Élevée";
                }

                // Le technicien touché = celui à la même position dans la liste
                Utilisateur t = techniciens.get(position);
                db.affecter(idSignalement, t.id, gravite);   // statut → « Affecté »
                Toast.makeText(Affectation.this, "Affecté à " + t.nom, Toast.LENGTH_SHORT).show();
                finish();   // retour au détail, qui se met à jour dans onResume()
            }
        });
    }
}
