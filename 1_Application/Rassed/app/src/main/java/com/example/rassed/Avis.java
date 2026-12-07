package com.example.rassed;

// =====================================================================
// Classe modèle « Avis »
// L'avis du citoyen sur le travail du technicien, donné après la
// résolution du signalement. Correspond à la table « avis ».
// =====================================================================
public class Avis {
    int id;              // numéro unique
    int idSignalement;   // le signalement évalué
    int idTechnicien;    // le technicien qui a fait la réparation
    int note;            // note de 1 à 5 étoiles
    String commentaire;  // commentaire facultatif
}
