# Rassed – projet Android (version simple)

Application de signalement des problèmes d'eau, d'électricité et d'Internet en Tunisie.
Java + XML + SQLite, comme dans les TP du cours.

## Ouvrir et lancer

1. Dézipper le dossier `Rassed`.
2. Android Studio → File → Open → choisir le dossier `Rassed`.
3. Attendre la fin de « Gradle Sync » (Internet nécessaire la première fois).
4. Choisir un émulateur (API 24 ou plus) → bouton ▶ Run.

Gradle 9.6.0 est utilisé : il fonctionne avec le Java 25 d'Android Studio.

Si la synchronisation échoue : créer un projet « Empty Views Activity »
(nom Rassed, package `com.example.rassed`, langage Java, API 24),
puis remplacer son dossier `app/src/main` par celui du zip.

## Comptes de test

| Rôle | Email | Mot de passe | Zone |
|---|---|---|---|
| Administrateur (le seul) | admin@rassed.tn | Admin | – |
| Citoyen | citoyen@rassed.tn | 1234 | Ariana |
| Citoyen | sarra@rassed.tn | 1234 | Tunis |
| Technicien Eau | tech.eau@rassed.tn | 1234 | Ariana |
| Technicien Électricité | tech.elec@rassed.tn | 1234 | Tunis |
| Technicien Internet | tech.net@rassed.tn | 1234 | Ariana |

La base est recréée automatiquement si une ancienne version était installée (version 3).
Pour la remettre à zéro : désinstaller l'application de l'émulateur puis relancer.

## Règles de gestion

- Un seul administrateur. Le citoyen crée son compte ; le technicien non (c'est l'administrateur qui le crée).
- Le citoyen consulte les coupures générales sans se connecter (bouton sur la page Login).
- Seul l'administrateur affecte un signalement, selon le type et la localisation
  (techniciens du même type, ceux de la même zone en premier).
- Le technicien ne voit que les signalements qui lui sont affectés.
- Le citoyen donne son avis (note 1 à 5) après la résolution.

## Cycle d'un signalement

En attente → Affecté → En cours → Résolu

- En attente : le citoyen vient de créer le signalement.
- Affecté : l'administrateur a choisi le technicien (et la gravité, facultative).
- En cours : le technicien a cliqué « Commencer l'intervention ».
- Résolu : le technicien a cliqué « Marquer comme résolu ».

## Le design (seulement en XML)

| Fichier | Rôle |
|---|---|
| values/colors.xml | Palette : bleu principal, fond gris clair, rouge doux |
| drawable/entete.xml | En-tête en dégradé bleu, coins arrondis en bas |
| drawable/btnstyle.xml, btnsecondaire.xml, btnrouge.xml | Boutons arrondis (plus foncés quand on appuie) |
| drawable/tuile.xml | Tuiles du menu d'accueil (icône + texte) |
| drawable/inputstyle.xml | Champs arrondis, bordure bleue quand ils sont sélectionnés |
| drawable/chip.xml + color/chip_texte.xml | Choix en pastilles (RadioButton sans rond) |
| drawable/cardstyle.xml | Cartes blanches (détail, listes, tableau de bord) |
| drawable/btnretour.xml | Bouton « ← Retour » dans l'en-tête des écrans |

Chaque écran (sauf le Login et les trois accueils) a un bouton « ← Retour » en haut :
il appelle finish() pour revenir à l'écran précédent.

## Les fichiers Java

| Fichier | Rôle |
|---|---|
| Utilisateur, Signalement, Coupure, Avis | Classes simples (seulement des attributs) |
| Session | L'utilisateur connecté (rôle vide = citoyen non connecté) |
| DatabaseHelper | La base SQLite : 4 tables et toutes les requêtes |
| MainActivity | Login, « Créer un compte citoyen », « Consulter les coupures générales » |
| SignUp | Inscription du citoyen |
| Profil | Le citoyen modifie son nom, son mot de passe et sa zone |
| DashboardCitoyen / DashboardTechnicien / DashboardAdmin | Accueil de chaque rôle |
| AjoutSignalement | Créer un signalement (type, portée, zone, adresse, description) |
| MesSignalements | Suivi (non résolus) ou historique (résolus) du citoyen |
| DetailSignalement | Détail + boutons selon le rôle et le statut |
| TousSignalements | Signalements reçus par l'administrateur |
| Affectation | Choisir la gravité et le technicien |
| ListeTechniciens / AjoutTechnicien | Gérer les techniciens (appui long = supprimer) |
| MesInterventions | Signalements affectés ou historique du technicien |
| Coupures / AjoutCoupure | Voir et publier les coupures générales |
| TableauDeBord | Pannes résolues, zones les plus touchées, temps moyen, Top 1 de la semaine |
| AjoutAvis | Note de 1 à 5 et commentaire après la résolution |

Chaque écran utilise seulement : `findViewById`, `setOnClickListener`, `Intent`,
`putExtra` / `getExtras`, `Toast`, `ListView` + `ArrayAdapter`, `matches("")`.

## Scénario de démonstration

1. Page Login → « Consulter les coupures générales » (sans compte).
2. « Créer un compte citoyen », puis se connecter avec ce compte.
3. Citoyen : Signaler un problème → Internet, Maison, Ariana, « Rue de Marseille ».
4. admin@rassed.tn : Signalements reçus → ouvrir le signalement « En attente » → Affecter
   → choisir la gravité → toucher Walid.
5. tech.net@rassed.tn : Signalements affectés → ouvrir → Commencer l'intervention → Marquer comme résolu.
6. Citoyen : Historique → ouvrir → Donner mon avis → 5 étoiles.
7. admin@rassed.tn : Tableau de bord ; Techniciens → Ajouter ; Coupures générales → Publier.
8. Citoyen : Mon profil → changer la zone → Enregistrer.
