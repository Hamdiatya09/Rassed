package com.example.rassed;

// =====================================================================
// Classe modèle « Signalement »
// Un problème signalé par un citoyen. Chaque attribut correspond à une
// colonne de la table « signalement ».
// =====================================================================
public class Signalement {
    int id;               // numéro unique du signalement
    String type;          // type de problème : Eau, Électricité ou Internet
    String portee;        // portée : Maison, Immeuble ou Quartier
    String zone;          // localisation : la zone (ex : Ariana)
    String adresse;       // localisation : l'adresse précise
    String description;   // ce que le citoyen a écrit
    String gravite;       // Faible, Moyenne, Élevée ("" = pas encore définie par l'administrateur)
    String statut;        // En attente, Affecté, En cours, Résolu
    long dateCreation;    // date de création, en millisecondes
    long dateDebut;       // date où le technicien a commencé (0 = pas encore)
    long dateResolution;  // date où le problème a été résolu (0 = pas encore)
    int idCitoyen;        // le citoyen qui a créé le signalement
    int idTechnicien;     // le technicien affecté (0 = pas encore affecté)
}
