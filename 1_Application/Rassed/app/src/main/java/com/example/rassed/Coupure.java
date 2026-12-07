package com.example.rassed;

// =====================================================================
// Classe modèle « Coupure »
// Une coupure générale publiée par l'administrateur (ex : coupure d'eau
// dans toute une zone). Correspond à la table « coupure ».
// =====================================================================
public class Coupure {
    int id;               // numéro unique
    String type;          // Eau, Électricité ou Internet
    String zone;          // zone concernée par la coupure
    String description;   // explication (ex : travaux sur la conduite)
    String debut;         // date et heure de début (texte)
    String fin;           // date et heure de fin prévue (texte)
}
