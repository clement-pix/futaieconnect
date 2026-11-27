/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package pj_futaieconnect;

import at.favre.lib.crypto.bcrypt.BCrypt;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import javax.swing.JOptionPane;

/**
 *
 * @author mussetc
 */
/** Relie les fenêtres Swing aux modèles et vérifie les droits avant chaque action. */
public class C_FutaieConnect {

    private Db_mariadb baseFU;
    private V_Main fm_Main;
    private V_Categs fm_Categs;
    private V_Etudiants fm_Etudiants;
    private V_Classes fm_Classes;
    private V_Utilisateur_Admin fm_Utilisateur_Admin;
    private V_MonCompte fm_MonCompte;
    private V_Locations fm_Locations;
    private LinkedHashMap<Integer, M_Categorie> lesCategories;
    private LinkedHashMap<Integer, M_Utilisateur> lesUtilisateurs;
    private LinkedHashMap<Integer, M_Role> lesRoles;
    private LinkedHashMap<String, M_Classe> lesClasses;
    private LinkedHashMap<Integer, M_Etudiant> lesEtudiants;
    private LinkedHashMap<String, M_Regime> lesRegimes;
    private LinkedHashMap<Integer, M_Location> lesLocations;
    private LinkedHashMap<String, M_Chambre> lesChambres;
    private LinkedHashMap<Integer, M_Prise> lesPrises;
    private M_Categorie uneCateg;
    private M_Utilisateur unUtil;
    private M_Role unRole;
    private M_Regime unRegime;
    private M_Etudiant unEtudiant;
    private M_Location uneLocation;
    private M_Chambre uneChambre;
    private M_Prise unePrise;
    //gère les utilisateurs connectés
    private M_Utilisateur utilConnecte;

    C_FutaieConnect(Db_mariadb database) {
        baseFU = database;
    }

    /** Relit les droits en base pour tenir compte d’une désactivation ou d’un changement de rôle. */
    void verifierDroit(String permission) throws SQLException {
        if (utilConnecte == null) throw new java.sql.SQLInvalidAuthorizationSpecException("Connectez-vous pour continuer.");
        try (var statement = baseFU.prepare("""
                SELECT 1 FROM FU_UTILISATEUR u
                JOIN FU_AUTORISER r ON r.idRole = u.idRole
                JOIN FU_AUTORISATION a ON a.id = r.id
                WHERE u.idUtilisateur = ? AND u.actif = TRUE AND a.code = ?
                """)) {
            statement.setInt(1, utilConnecte.getIdUtilisateur());
            statement.setString(2, permission);
            try (var result = statement.executeQuery()) {
                if (!result.next()) throw new java.sql.SQLInvalidAuthorizationSpecException("Vous n’avez pas le droit d’effectuer cette action.");
            }
        }
    }

    public C_FutaieConnect() throws Exception {
        this.connecterBase();
        fm_Main = new V_Main(this);
        fm_Categs = new V_Categs(fm_Main, true, this);
        fm_Etudiants = new V_Etudiants(fm_Main, true, this);
        fm_Classes = new V_Classes(fm_Main, true, this);
        fm_Locations = new V_Locations(fm_Main, true, this);
        fm_Utilisateur_Admin = new V_Utilisateur_Admin(fm_Main, true, this);
        fm_MonCompte = new V_MonCompte(fm_Main, true, this);
        fm_Main.afficher();
    }

    public M_Utilisateur testLog(String login, String motPasse) throws SQLException {
        utilConnecte = M_Utilisateur.connection_log(baseFU, login, motPasse);

        return utilConnecte;
    }

    public void deconnexion() {
        utilConnecte = null;
    }

    public void aff_V_Utilisateur_Admin() throws SQLException {
        verifierDroit("mi_Utilisateurs");
        lesUtilisateurs = M_Utilisateur.getRecords(baseFU);
        lesRoles = M_Role.getRecords(baseFU);
        fm_Utilisateur_Admin.afficher(lesUtilisateurs, lesRoles);

    }

    public void aff_V_Categs() throws SQLException {
        verifierDroit("mi_Categs");
        lesCategories = M_Categorie.getRecords(baseFU);
        fm_Categs.afficher(lesCategories);
    }

    public void aff_V_Etudiants() throws SQLException {
        aff_V_Etudiants(null, null);
    }

    void aff_V_Etudiants(String codeClasse, String codeAs) throws SQLException {
        verifierDroit("mi_Etudiants");
        lesEtudiants = M_Etudiant.getRecords(baseFU);
        lesClasses = M_Classe.getRecords(baseFU);
        lesRegimes = M_Regime.getRecords(baseFU);
        fm_Etudiants.afficher(lesEtudiants, lesClasses, lesRegimes, codeClasse, codeAs);
    }

    public void aff_V_Classes() throws SQLException {
        fm_Classes.afficher(listeClasses());
    }

    java.util.List<M_Classe> listeClasses() throws SQLException {
        verifierDroit("mi_Classes");
        return M_Classe.listeAvecEffectifs(baseFU);
    }

    void modif_Classe(String codeClasse, String codeAs, String libelle, Integer capaciteMax) throws SQLException {
        verifierDroit("mi_Classes");
        M_Classe.modifierParametres(baseFU, codeClasse, codeAs, libelle, capaciteMax);
    }

    public void aff_V_Locations() throws SQLException {
        verifierDroit("mi_Locations");
        lesLocations = M_Location.getRecords(baseFU);
        lesChambres = M_Chambre.getRecords(baseFU);
        lesCategories = M_Categorie.getRecords(baseFU);
        lesEtudiants = M_Etudiant.getRecords(baseFU);
        fm_Locations.afficher(lesLocations, lesChambres, lesCategories, lesEtudiants);
    }

    /** Retourne le nombre de places garanties libres par chambre sur la période. */
    public LinkedHashMap<String, Integer> placesDisponibles(LocalDate debut, LocalDate fin) throws SQLException {
        verifierDroit("mi_Locations");
        var resultats = new LinkedHashMap<String, Integer>();
        for (String code : M_Chambre.getRecords(baseFU).keySet()) {
            resultats.put(code, M_Location.placesDisponibles(baseFU, code, debut, fin, 0, false));
        }
        return resultats;
    }

    public void aff_V_MonCompte() throws SQLException {
        verifierDroit("mi_MonCompte");
        if (utilConnecte != null) {
            fm_MonCompte.afficher(utilConnecte);
        } else {
            throw new SQLException("Aucun utilisateur connecté.");
        }
    }

    public void modif_MonCompte(String nom, String prenom, String login, String telephone) throws SQLException {
        verifierDroit("mi_MonCompte");
        utilConnecte.setNom(nom);
        utilConnecte.setPrenom(prenom);
        utilConnecte.setLogin(login);
        utilConnecte.setTelephone(telephone);
        utilConnecte.updateProfile();
        this.aff_V_MonCompte();
    }

    public boolean modif_Mdp(String mp, String nouveauMdp) throws SQLException {
        verifierDroit("mi_MonCompte");
        boolean modifOK;
        modifOK = utilConnecte.setMp(mp, nouveauMdp);
        if (modifOK) {
            utilConnecte.updatePassword();
        }
        return modifOK;
    }

    private void connecterBase() throws Exception {
        baseFU = new Db_mariadb(configuration("FUTAIE_DB"), configuration("FUTAIE_USER"), configuration("FUTAIE_PASSWORD"));
    }

    /** Vérifie la présence des réglages sans afficher leurs valeurs. */
    static String configuration(String nom) {
        String valeur = System.getenv(nom);
        if (valeur == null || valeur.isBlank()) {
            throw new IllegalStateException("Variable manquante : " + nom);
        }
        return valeur;
    }

    public LinkedHashMap<Integer, M_Autorisation> autorisationsRoles(int idRole) throws SQLException {
        return M_Autoriser.getlesAutorisations(baseFU, idRole);
    }

    /** Vérifie la capacité de la classe et inscrit l’étudiant dans la même transaction. */
    public void ajout_Etudiant(String nom, String prenom, LocalDate dateNaissance,
            String telephone, String mail, String codePostal, String ville, String codeClasse, String codeAs, char codeRegime) throws SQLException {
        verifierDroit("mi_Etudiants");
        baseFU.inTransaction(() -> {
            M_Classe.verifierPlace(baseFU, codeClasse, codeAs, 0);
            unEtudiant = new M_Etudiant(baseFU, nom, prenom, dateNaissance, telephone, mail, codePostal, ville, codeClasse, codeAs, codeRegime);
        });
        this.aff_V_Etudiants();
    }

    public void ajout_Categorie(Integer capaciteMax, float prix, String descriptif) throws SQLException {
        verifierDroit("mi_Categs");
        uneCateg = new M_Categorie(baseFU, capaciteMax, prix, descriptif);
        this.aff_V_Categs();
    }

    public void ajout_utilisateur(int uneCle, String nom, String prenom, String login, String mp, LocalDateTime datedermodifmp, String telephone, String mail, boolean actif, int idRole) throws SQLException {
        verifierDroit("mi_Utilisateurs");
        unUtil = new M_Utilisateur(baseFU, nom, prenom, login, mp, telephone, mail, actif, idRole);
        aff_V_Utilisateur_Admin();
    }

    public void ajout_Location(LocalDate dateDebut, LocalDate dateFin, String codeChambre, int idEtudiant) throws SQLException {
        verifierDroit("mi_Locations");
        uneLocation = new M_Location(baseFU, dateDebut, dateFin, codeChambre, null, idEtudiant);
        this.aff_V_Locations();
    }

    public void modif_Etudiant(int uneCle, String nom, String prenom, LocalDate dateNaissance,
            String telephone, String mail, String codePostal, String ville, String codeClasse, String codeAs, char codeRegime) throws SQLException {
        verifierDroit("mi_Etudiants");
        unEtudiant = new M_Etudiant(baseFU, uneCle);
        unEtudiant.setNom(nom);
        unEtudiant.setPrenom(prenom);
        unEtudiant.setDateNaissance(dateNaissance);
        unEtudiant.setTelephone(telephone);
        unEtudiant.setMail(mail);
        unEtudiant.setCodePostal(codePostal);
        unEtudiant.setVille(ville);
        unEtudiant.setCodeClasse(codeClasse);
        unEtudiant.setCodeAs(codeAs);
        unEtudiant.setCodeRegime(codeRegime);
        baseFU.inTransaction(() -> {
            M_Classe.verifierPlace(baseFU, codeClasse, codeAs, uneCle);
            unEtudiant.update();
        });
        this.aff_V_Etudiants();
    }

    public void modif_Categorie(int uneCle, int capaciteMax, float prix, String descriptif) throws SQLException {
        verifierDroit("mi_Categs");
        uneCateg = lesCategories.get(uneCle);
        uneCateg.setCapaciteMax(capaciteMax);
        uneCateg.setPrix(prix);
        uneCateg.setDescriptif(descriptif);
        uneCateg.update();
        this.aff_V_Categs();
    }

    public void modif_utilisateur(int uneCle, String nom, String prenom, String login, LocalDateTime datedermodifmp, String telephone, String mail, boolean actif, int idRole) throws SQLException {
        verifierDroit("mi_Utilisateurs");
        unUtil = lesUtilisateurs.get(uneCle);
        unUtil.setNom(nom);
        unUtil.setPrenom(prenom);
        unUtil.setLogin(login);
        unUtil.setTelephone(telephone);
        unUtil.setMail(mail);
        unUtil.setActif(actif);
        unUtil.setIdRole(idRole);
        unUtil.update();
        this.aff_V_Utilisateur_Admin();
    }

    public void modif_Location(int idLocation, LocalDate dateDebut, LocalDate dateFin, String codeChambre, int idEtudiant) throws SQLException {
        verifierDroit("mi_Locations");
        var previous = lesLocations.get(idLocation);
        if (previous == null) throw new M_Location.InvalidBooking("Location introuvable.");
        var change = new M_Location(baseFU, idLocation, dateDebut, dateFin, codeChambre, previous.getCodeAs(), idEtudiant);
        change.update();
        this.aff_V_Locations();
    }

    public void sup_utilisateur(int uneCle) throws SQLException {
        verifierDroit("mi_Utilisateurs");
        unUtil = lesUtilisateurs.get(uneCle);
        unUtil.delete();
        this.aff_V_Utilisateur_Admin();
    }

    public void supprimer_Categorie(int uneCle) throws SQLException {
        verifierDroit("mi_Categs");
        uneCateg = lesCategories.get(uneCle);
        uneCateg.delete();
        this.aff_V_Categs();
    }

    public void supprimer_Etudiant(int uneCle) throws SQLException {
        verifierDroit("mi_Etudiants");
        unEtudiant = lesEtudiants.get(uneCle);
        unEtudiant.delete();
        this.aff_V_Etudiants();
    }

    public void supprimer_Location(int uneCle) throws SQLException {
        verifierDroit("mi_Locations");
        uneLocation = lesLocations.get(uneCle);
        uneLocation.delete();
        this.aff_V_Locations();
    }

    public static void main(String[] args) throws Exception {
        if (args.length == 1 && "--creer-admin".equals(args[0])) {
            CreerAdministrateur.lancer();
        } else if (args.length == 0) {
            new C_FutaieConnect();
        } else {
            throw new IllegalArgumentException("Option inconnue.");
        }
    }

}
