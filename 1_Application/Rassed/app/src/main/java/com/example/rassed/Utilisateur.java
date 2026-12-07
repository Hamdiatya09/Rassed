package com.example.rassed;

// =====================================================================
// Classe modèle « Utilisateur »
// Elle sert seulement à transporter les données d'une ligne de la table
// « utilisateur » (pas de méthodes). Le rôle dit si c'est un citoyen,
// un technicien ou l'administrateur.
// =====================================================================
public class Utilisateur {
    int id;             // numéro unique (clé primaire dans la base)
    String nom;         // nom et prénom
    String email;       // sert d'identifiant pour se connecter (unique)
    String motdepasse;  // mot de passe
    String role;        // "citoyen", "technicien" ou "admin" (un seul administrateur)
    String specialite;  // pour le technicien : Eau, Électricité ou Internet
    String zone;        // zone du citoyen, ou zone d'intervention du technicien
}
