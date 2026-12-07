package com.example.rassed;

// =====================================================================
// Classe « Session »
// Garde en mémoire l'utilisateur connecté pendant que l'application est
// ouverte. Les attributs sont « static » : on peut les lire depuis
// n'importe quel écran, par exemple Session.id ou Session.role.
// Si role est vide (""), personne n'est connecté (citoyen sans compte).
// =====================================================================
public class Session {
    static int id = 0;             // id de l'utilisateur connecté (0 = personne)
    static String nom = "";        // son nom, pour afficher « Bonjour ... »
    static String role = "";       // "citoyen", "technicien", "admin" ou ""
    static String specialite = ""; // spécialité si c'est un technicien
    static String zone = "";       // sa zone
}
