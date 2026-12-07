package com.example.rassed;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

// =====================================================================
// DatabaseHelper : toute la partie « base de données » de l'application.
// Il hérite de SQLiteOpenHelper (comme au cours) :
//  - onCreate()  crée les 4 tables au premier lancement ;
//  - onUpgrade() recrée les tables quand on change la version ;
//  - les autres méthodes font les requêtes (ajouter, chercher, modifier).
// Les écrans (Activities) n'écrivent jamais de SQL : ils appellent ces méthodes.
// =====================================================================
public class DatabaseHelper extends SQLiteOpenHelper {

    // Durées en millisecondes, utiles pour les calculs de dates
    static final long HEURE = 60 * 60 * 1000;   // une heure
    static final long JOUR = 24 * HEURE;        // un jour

    // Constructeur : nom du fichier de la base « rassed.db » et numéro de version.
    // Si on augmente la version (ici 3), Android appelle onUpgrade().
    public DatabaseHelper(Context context) {
        super(context, "rassed.db", null, 3);
    }

    // Appelée UNE SEULE FOIS, quand la base n'existe pas encore :
    // on crée les tables puis on ajoute des données de démonstration.
    @Override
    public void onCreate(SQLiteDatabase db) {
        // 1) Création des 4 tables
        db.execSQL("CREATE TABLE utilisateur (id INTEGER PRIMARY KEY AUTOINCREMENT, nom TEXT, email TEXT UNIQUE, motdepasse TEXT, role TEXT, specialite TEXT, zone TEXT)");
        db.execSQL("CREATE TABLE signalement (id INTEGER PRIMARY KEY AUTOINCREMENT, type TEXT, portee TEXT, zone TEXT, adresse TEXT, description TEXT, gravite TEXT, statut TEXT, date_creation INTEGER, date_debut INTEGER, date_resolution INTEGER, id_citoyen INTEGER, id_technicien INTEGER)");
        db.execSQL("CREATE TABLE coupure (id INTEGER PRIMARY KEY AUTOINCREMENT, type TEXT, zone TEXT, description TEXT, debut TEXT, fin TEXT)");
        db.execSQL("CREATE TABLE avis (id INTEGER PRIMARY KEY AUTOINCREMENT, id_signalement INTEGER, id_technicien INTEGER, note INTEGER, commentaire TEXT)");

        // 2) Le seul administrateur, et des comptes pour tester
        //    (ordre d'insertion = id : admin=1, Ali=2, Sarra=3, Hichem=4, Nadia=5, Walid=6)
        db.execSQL("INSERT INTO utilisateur (nom, email, motdepasse, role, specialite, zone) VALUES ('Administrateur', 'admin@rassed.tn', 'Admin', 'admin', '', '')");
        db.execSQL("INSERT INTO utilisateur (nom, email, motdepasse, role, specialite, zone) VALUES ('Ali Ben Salah', 'citoyen@rassed.tn', '1234', 'citoyen', '', 'Ariana')");
        db.execSQL("INSERT INTO utilisateur (nom, email, motdepasse, role, specialite, zone) VALUES ('Sarra Trabelsi', 'sarra@rassed.tn', '1234', 'citoyen', '', 'Tunis')");
        db.execSQL("INSERT INTO utilisateur (nom, email, motdepasse, role, specialite, zone) VALUES ('Hichem', 'tech.eau@rassed.tn', '1234', 'technicien', 'Eau', 'Ariana')");
        db.execSQL("INSERT INTO utilisateur (nom, email, motdepasse, role, specialite, zone) VALUES ('Nadia', 'tech.elec@rassed.tn', '1234', 'technicien', 'Électricité', 'Tunis')");
        db.execSQL("INSERT INTO utilisateur (nom, email, motdepasse, role, specialite, zone) VALUES ('Walid', 'tech.net@rassed.tn', '1234', 'technicien', 'Internet', 'Ariana')");

        // 3) Des signalements d'exemple. Les dates sont calculées à partir
        //    de maintenant (t) pour que le tableau de bord ait des chiffres.
        long t = System.currentTimeMillis();
        exemple(db, "Eau", "Immeuble", "Ariana", "Rue de la Liberté", "Fuite d'eau dans l'escalier", "Moyenne", "Résolu", t - 3 * JOUR, t - 2 * JOUR - 20 * HEURE, t - 2 * JOUR - 17 * HEURE, 2, 4);
        exemple(db, "Électricité", "Quartier", "Tunis", "Avenue Habib Bourguiba", "Plus d'électricité dans le quartier", "Élevée", "Résolu", t - 2 * JOUR, t - 2 * JOUR + 2 * HEURE, t - 2 * JOUR + 7 * HEURE, 3, 5);
        exemple(db, "Eau", "Maison", "Ariana", "Rue Ibn Khaldoun", "Pas d'eau au robinet", "Faible", "En cours", t - 1 * JOUR, t - 20 * HEURE, 0, 2, 4);
        exemple(db, "Internet", "Maison", "Ariana", "Cité El Ghazela", "Connexion coupée depuis ce matin", "", "En attente", t - 3 * HEURE, 0, 0, 2, 0);
        db.execSQL("INSERT INTO avis (id_signalement, id_technicien, note, commentaire) VALUES (1, 4, 5, 'Intervention rapide')");

        // 4) Une coupure générale d'exemple
        db.execSQL("INSERT INTO coupure (type, zone, description, debut, fin) VALUES ('Eau', 'Ariana', 'Travaux sur la conduite principale', '05/12/2026 08:00', '05/12/2026 16:00')");
    }

    // Petite méthode d'aide pour onCreate() : ajoute un signalement d'exemple.
    // ContentValues = un ensemble « nom de colonne → valeur » pour l'insertion.
    private void exemple(SQLiteDatabase db, String type, String portee, String zone, String adresse, String description,
                         String gravite, String statut, long creation, long debut, long resolution, int idCitoyen, int idTechnicien) {
        ContentValues v = new ContentValues();
        v.put("type", type);
        v.put("portee", portee);
        v.put("zone", zone);
        v.put("adresse", adresse);
        v.put("description", description);
        v.put("gravite", gravite);
        v.put("statut", statut);
        v.put("date_creation", creation);
        v.put("date_debut", debut);
        v.put("date_resolution", resolution);
        v.put("id_citoyen", idCitoyen);
        v.put("id_technicien", idTechnicien);
        db.insert("signalement", null, v);
    }

    // Appelée quand le numéro de version augmente (ancienne base sur le téléphone) :
    // on supprime toutes les anciennes tables puis on recrée tout avec onCreate().
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS utilisateur");
        db.execSQL("DROP TABLE IF EXISTS signalement");
        db.execSQL("DROP TABLE IF EXISTS confirmation");   // tables d'une ancienne version
        db.execSQL("DROP TABLE IF EXISTS intervention");
        db.execSQL("DROP TABLE IF EXISTS coupure");
        db.execSQL("DROP TABLE IF EXISTS avis");
        onCreate(db);
    }

    // Transforme une date en millisecondes en texte lisible, ex : 16/11/2026 14:30.
    // Retourne "-" si la date vaut 0 (l'étape n'a pas encore eu lieu).
    public static String date(long millis) {
        if (millis == 0) {
            return "-";
        }
        return new SimpleDateFormat("dd/MM/yyyy HH:mm").format(new Date(millis));
    }

    // ===================== UTILISATEURS =====================

    // Connexion : cherche un utilisateur avec cet email ET ce mot de passe.
    // Retourne l'utilisateur trouvé, ou null si les identifiants sont faux.
    public Utilisateur connecter(String email, String motdepasse) {
        SQLiteDatabase db = this.getReadableDatabase();
        // Les « ? » sont remplacés par les valeurs du tableau (plus sûr que de concaténer)
        Cursor c = db.rawQuery("SELECT * FROM utilisateur WHERE email = ? AND motdepasse = ?", new String[]{email, motdepasse});
        Utilisateur u = null;
        if (c.moveToFirst()) {          // moveToFirst() = vrai s'il y a au moins une ligne
            u = lireUtilisateur(c);
        }
        c.close();                      // toujours fermer le Cursor
        return u;
    }

    // Vérifie si un email est déjà utilisé (l'email doit être unique).
    public boolean emailExiste(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT id FROM utilisateur WHERE email = ?", new String[]{email});
        boolean existe = c.getCount() > 0;   // getCount() = nombre de lignes trouvées
        c.close();
        return existe;
    }

    // Ajoute un utilisateur dans la table.
    // Utilisée par l'inscription du citoyen (role "citoyen")
    // et par l'administrateur pour créer un technicien (role "technicien").
    public void ajouterUtilisateur(String nom, String email, String motdepasse, String role, String specialite, String zone) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("nom", nom);
        v.put("email", email);
        v.put("motdepasse", motdepasse);
        v.put("role", role);
        v.put("specialite", specialite);
        v.put("zone", zone);
        db.insert("utilisateur", null, v);
    }

    // Liste des techniciens.
    //  - specialite = ""  : tous les techniciens, triés par nom (écran Techniciens) ;
    //  - sinon            : seulement ceux de ce type, ceux de la zone donnée en premier
    //                       (écran Affectation : « ORDER BY zone = ? DESC » met la même zone en haut).
    public ArrayList<Utilisateur> getTechniciens(String specialite, String zone) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c;
        if (specialite.equals("")) {
            c = db.rawQuery("SELECT * FROM utilisateur WHERE role = 'technicien' ORDER BY nom", null);
        } else {
            c = db.rawQuery("SELECT * FROM utilisateur WHERE role = 'technicien' AND specialite = ? ORDER BY zone = ? DESC, nom",
                    new String[]{specialite, zone});
        }
        // On parcourt toutes les lignes du résultat et on les met dans une liste
        ArrayList<Utilisateur> liste = new ArrayList<Utilisateur>();
        while (c.moveToNext()) {
            liste.add(lireUtilisateur(c));
        }
        c.close();
        return liste;
    }

    // Retourne un utilisateur à partir de son id (ou null s'il n'existe plus).
    public Utilisateur getUtilisateur(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM utilisateur WHERE id = " + id, null);
        Utilisateur u = null;
        if (c.moveToFirst()) {
            u = lireUtilisateur(c);
        }
        c.close();
        return u;
    }

    // Le citoyen modifie ses informations personnelles (nom, mot de passe, zone).
    // update(table, valeurs, condition WHERE, valeurs des « ? »)
    public void modifierProfil(int id, String nom, String motdepasse, String zone) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("nom", nom);
        v.put("motdepasse", motdepasse);
        v.put("zone", zone);
        db.update("utilisateur", v, "id = ?", new String[]{String.valueOf(id)});
    }

    // Supprime un technicien.
    // Avant, ses signalements pas encore résolus (« Affecté » ou « En cours ») repassent
    // « En attente », sans technicien, pour que l'administrateur les affecte à quelqu'un d'autre.
    public void supprimerTechnicien(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL("UPDATE signalement SET id_technicien = 0, statut = 'En attente', date_debut = 0 WHERE id_technicien = " + id
                + " AND (statut = 'Affecté' OR statut = 'En cours')");
        db.delete("utilisateur", "id = ?", new String[]{String.valueOf(id)});
    }

    // Lit la ligne courante du Cursor et la transforme en objet Utilisateur.
    // Les numéros 0, 1, 2... sont les colonnes dans l'ordre du CREATE TABLE.
    private Utilisateur lireUtilisateur(Cursor c) {
        Utilisateur u = new Utilisateur();
        u.id = c.getInt(0);
        u.nom = c.getString(1);
        u.email = c.getString(2);
        u.motdepasse = c.getString(3);
        u.role = c.getString(4);
        u.specialite = c.getString(5);
        u.zone = c.getString(6);
        return u;
    }

    // ===================== SIGNALEMENTS =====================

    // Enregistre un nouveau signalement du citoyen connecté.
    // Au départ : statut « En attente », pas de gravité, pas de technicien,
    // date de création = maintenant.
    public void ajouterSignalement(Signalement s) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("type", s.type);
        v.put("portee", s.portee);
        v.put("zone", s.zone);
        v.put("adresse", s.adresse);
        v.put("description", s.description);
        v.put("gravite", "");
        v.put("statut", "En attente");
        v.put("date_creation", System.currentTimeMillis());
        v.put("date_debut", 0);
        v.put("date_resolution", 0);
        v.put("id_citoyen", Session.id);   // l'auteur = l'utilisateur connecté
        v.put("id_technicien", 0);
        db.insert("signalement", null, v);
    }

    // Retourne UN signalement à partir de son id (ou null s'il n'existe pas).
    public Signalement getSignalement(int id) {
        ArrayList<Signalement> liste = chercher("SELECT * FROM signalement WHERE id = " + id);
        if (liste.size() == 0) {
            return null;
        }
        return liste.get(0);
    }

    // Signalements d'un citoyen.
    //  historique = false : ceux qui ne sont pas encore résolus (écran « Suivi ») ;
    //  historique = true  : ceux qui sont résolus (écran « Historique »).
    public ArrayList<Signalement> getSignalementsCitoyen(int idCitoyen, boolean historique) {
        return chercher("SELECT * FROM signalement WHERE id_citoyen = " + idCitoyen + condition(historique) + " ORDER BY id DESC");
    }

    // Signalements d'un technicien : SEULEMENT ceux qui lui sont affectés (règle de gestion).
    // Même principe pour historique : résolus ou non.
    public ArrayList<Signalement> getSignalementsTechnicien(int idTechnicien, boolean historique) {
        return chercher("SELECT * FROM signalement WHERE id_technicien = " + idTechnicien + condition(historique) + " ORDER BY id DESC");
    }

    // Petite aide : la fin de la requête SQL selon qu'on veut l'historique ou non.
    private String condition(boolean historique) {
        if (historique) {
            return " AND statut = 'Résolu'";
        }
        return " AND statut <> 'Résolu'";   // <> veut dire « différent de »
    }

    // Administrateur : tous les signalements reçus.
    // « ORDER BY statut = 'En attente' DESC » met d'abord ceux à affecter, puis les plus récents.
    public ArrayList<Signalement> getTousLesSignalements() {
        return chercher("SELECT * FROM signalement ORDER BY statut = 'En attente' DESC, id DESC");
    }

    // L'administrateur affecte un technicien (et la gravité si elle est connue) :
    // le statut passe de « En attente » à « Affecté ».
    public void affecter(int idSignalement, int idTechnicien, String gravite) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("id_technicien", idTechnicien);
        v.put("gravite", gravite);
        v.put("statut", "Affecté");
        db.update("signalement", v, "id = ?", new String[]{String.valueOf(idSignalement)});
    }

    // Le technicien commence l'intervention : statut « En cours »
    // et on garde l'heure de début (pour calculer le temps de réparation).
    public void commencer(int idSignalement) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("statut", "En cours");
        v.put("date_debut", System.currentTimeMillis());
        db.update("signalement", v, "id = ?", new String[]{String.valueOf(idSignalement)});
    }

    // Le technicien a terminé la réparation : statut « Résolu »
    // et on garde l'heure de résolution.
    public void resoudre(int idSignalement) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("statut", "Résolu");
        v.put("date_resolution", System.currentTimeMillis());
        db.update("signalement", v, "id = ?", new String[]{String.valueOf(idSignalement)});
    }

    // Exécute une requête SELECT sur la table signalement et retourne
    // la liste des objets Signalement (une ligne = un objet).
    private ArrayList<Signalement> chercher(String sql) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery(sql, null);
        ArrayList<Signalement> liste = new ArrayList<Signalement>();
        while (c.moveToNext()) {
            Signalement s = new Signalement();
            s.id = c.getInt(0);
            s.type = c.getString(1);
            s.portee = c.getString(2);
            s.zone = c.getString(3);
            s.adresse = c.getString(4);
            s.description = c.getString(5);
            s.gravite = c.getString(6);
            s.statut = c.getString(7);
            s.dateCreation = c.getLong(8);     // getLong : les dates sont de grands nombres
            s.dateDebut = c.getLong(9);
            s.dateResolution = c.getLong(10);
            s.idCitoyen = c.getInt(11);
            s.idTechnicien = c.getInt(12);
            liste.add(s);
        }
        c.close();
        return liste;
    }

    // ===================== COUPURES GÉNÉRALES =====================

    // L'administrateur publie une coupure générale.
    public void ajouterCoupure(Coupure co) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("type", co.type);
        v.put("zone", co.zone);
        v.put("description", co.description);
        v.put("debut", co.debut);
        v.put("fin", co.fin);
        db.insert("coupure", null, v);
    }

    // Toutes les coupures publiées, la plus récente en premier.
    public ArrayList<Coupure> getCoupures() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM coupure ORDER BY id DESC", null);
        ArrayList<Coupure> liste = new ArrayList<Coupure>();
        while (c.moveToNext()) {
            Coupure co = new Coupure();
            co.id = c.getInt(0);
            co.type = c.getString(1);
            co.zone = c.getString(2);
            co.description = c.getString(3);
            co.debut = c.getString(4);
            co.fin = c.getString(5);
            liste.add(co);
        }
        c.close();
        return liste;
    }

    // ===================== AVIS =====================

    // Enregistre l'avis du citoyen (note + commentaire) pour un signalement résolu.
    public void ajouterAvis(Avis a) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("id_signalement", a.idSignalement);
        v.put("id_technicien", a.idTechnicien);
        v.put("note", a.note);
        v.put("commentaire", a.commentaire);
        db.insert("avis", null, v);
    }

    // Vrai si un avis existe déjà pour ce signalement (un seul avis autorisé).
    public boolean avisExiste(int idSignalement) {
        return compter("SELECT COUNT(*) FROM avis WHERE id_signalement = " + idSignalement) > 0;
    }

    // ===================== TABLEAU DE BORD =====================

    // Exécute une requête « SELECT COUNT(*) ... » et retourne le nombre obtenu.
    public int compter(String sql) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery(sql, null);
        int nb = 0;
        if (c.moveToFirst()) {
            nb = c.getInt(0);
        }
        c.close();
        return nb;
    }

    // Les 3 zones qui ont le plus de signalements, sous forme de texte.
    // GROUP BY zone regroupe les signalements par zone, COUNT(*) les compte,
    // ORDER BY nb DESC met la plus grande en premier, LIMIT 3 garde les 3 premières.
    public String zonesLesPlusTouchees() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT zone, COUNT(*) AS nb FROM signalement GROUP BY zone ORDER BY nb DESC LIMIT 3", null);
        String texte = "";
        while (c.moveToNext()) {
            texte = texte + "\n" + c.getString(0) + " : " + c.getInt(1) + " panne(s)";
        }
        c.close();
        if (texte.equals("")) {
            return "\nAucune panne";
        }
        return texte;
    }

    // Temps moyen de réparation, en heures.
    // AVG() fait la moyenne de (date de résolution - date de début) sur les signalements résolus.
    // Le résultat est en millisecondes, on le divise par HEURE pour avoir des heures.
    public double tempsMoyenReparation() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT AVG(date_resolution - date_debut) FROM signalement WHERE statut = 'Résolu'", null);
        double heures = 0;
        if (c.moveToFirst()) {
            heures = c.getDouble(0) / HEURE;
        }
        c.close();
        return heures;
    }

    // Meilleur technicien de la semaine (Top 1) : celui qui a résolu le plus
    // de signalements pendant les 7 derniers jours.
    // La requête relie les deux tables (s.id_technicien = u.id) pour avoir le nom.
    // En cas d'égalité, on prend le premier par ordre alphabétique (u.nom).
    public String meilleurTechnicien() {
        long ilYaUneSemaine = System.currentTimeMillis() - 7 * JOUR;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT u.nom, COUNT(*) AS nb FROM signalement s, utilisateur u WHERE s.id_technicien = u.id"
                + " AND s.statut = 'Résolu' AND s.date_resolution >= " + ilYaUneSemaine
                + " GROUP BY u.id ORDER BY nb DESC, u.nom LIMIT 1", null);
        String texte = "Aucun cette semaine";
        if (c.moveToFirst()) {
            texte = c.getString(0) + " (" + c.getInt(1) + " résolu(s))";
        }
        c.close();
        return texte;
    }
}
