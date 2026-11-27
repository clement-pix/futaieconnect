/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package pj_futaieconnect;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.LinkedHashMap;

/** Représente un étudiant et son rattachement à une classe, une année et un régime. */
public class M_Etudiant {

    private Db_mariadb db;
    private int idEtudiant;
    private String nom, prenom, telephone, mail, codePostal, ville, codeClasse, codeAs;
    private char codeRegime;
    private LocalDate dateNaissance;

    public M_Etudiant(Db_mariadb db, int idEtudiant, String nom, String prenom, LocalDate dateNaissance,
                      String telephone, String mail, String codePostal, String ville, String codeClasse, String codeAs, char codeRegime) {
        this.db = db;
        this.idEtudiant = idEtudiant;
        this.nom = nom;
        this.prenom = prenom;
        this.dateNaissance = dateNaissance;
        this.telephone = telephone;
        this.mail = mail;
        this.codePostal = codePostal;
        this.ville = ville;
        this.codeClasse = codeClasse;
        this.codeAs = codeAs;
        this.codeRegime = codeRegime;
    }

    public M_Etudiant(Db_mariadb db, String nom, String prenom, LocalDate dateNaissance,
                      String telephone, String mail, String codePostal, String ville, String codeClasse, String codeAs, char codeRegime) throws SQLException {
        this.db = db;
        this.nom = nom;
        this.prenom = prenom;
        this.dateNaissance = dateNaissance;
        this.telephone = telephone;
        this.mail = mail;
        this.codePostal = codePostal;
        this.ville = ville;
        this.codeClasse = codeClasse;
        this.codeAs = codeAs;
        this.codeRegime = codeRegime;

        String sql = "INSERT INTO FU_ETUDIANT (nom, prenom, dateNaissance, telephone, mail, codePostal, ville, codeClasse, codeAs, codeRegime) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (var requete = db.prepareInsert(sql)) {
            renseignerEtudiant(requete);
            requete.executeUpdate();
            try (var cles = requete.getGeneratedKeys()) {
                if (!cles.next()) throw new SQLException("Identifiant étudiant non retourné.");
                this.idEtudiant = cles.getInt(1);
            }
        }
    }

    public M_Etudiant (Db_mariadb db, int idEtudiant) throws SQLException {
        String sql = "SELECT * FROM FU_ETUDIANT WHERE idEtudiant = " + idEtudiant;
        this.db = db;
        this.idEtudiant = idEtudiant;
        ResultSet res = db.sqlSelect(sql);
        if (res.first()) {
            this.nom = res.getString("nom");
            this.prenom = res.getString("prenom");
            this.dateNaissance = res.getDate("dateNaissance").toLocalDate();
            this.telephone = res.getString("telephone");
            this.mail = res.getString("mail");
            this.codePostal = res.getString("codePostal");
            this.ville = res.getString("ville");
            this.codeClasse = res.getString("codeClasse");
            this.codeAs = res.getString("codeAs");
            this.codeRegime = res.getString("codeRegime").charAt(0);
        }
    }

    public void update() throws SQLException {
        String sql = "UPDATE FU_ETUDIANT SET nom=?, prenom=?, dateNaissance=?, telephone=?, mail=?, codePostal=?, ville=?, codeClasse=?, codeAs=?, codeRegime=? WHERE idEtudiant=?";
        try (var requete = db.prepare(sql)) {
            renseignerEtudiant(requete);
            requete.setInt(11, idEtudiant);
            requete.executeUpdate();
        }
    }

    /** Renseigne les champs communs à l’ajout et à la modification d’un étudiant. */
    private void renseignerEtudiant(java.sql.PreparedStatement requete) throws SQLException {
        requete.setString(1, nom);
        requete.setString(2, prenom);
        requete.setDate(3, java.sql.Date.valueOf(dateNaissance));
        requete.setString(4, telephone);
        requete.setString(5, mail);
        requete.setString(6, codePostal);
        requete.setString(7, ville);
        requete.setString(8, codeClasse);
        requete.setString(9, codeAs);
        requete.setString(10, String.valueOf(codeRegime));
    }

    public void delete() throws SQLException {
        String sql = "DELETE FROM FU_ETUDIANT WHERE idEtudiant = " + idEtudiant + ";";
        db.sqlExec(sql);
    }

    public int getIdEtudiant() {
        return idEtudiant;
    }
    
    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public String getMail() {
        return mail;
    }

    public void setMail(String mail) {
        this.mail = mail;
    }

    public String getCodePostal() {
        return codePostal;
    }

    public void setCodePostal(String codePostal) {
        this.codePostal = codePostal;
    }

    public String getVille() {
        return ville;
    }

    public void setVille(String ville) {
        this.ville = ville;
    }

    public String getCodeClasse() {
        return codeClasse;
    }

    public void setCodeClasse(String codeClasse) {
        this.codeClasse = codeClasse;
    }

    public void setCodeAs(String codeAs) {
        this.codeAs = codeAs;
    }

    public void setCodeRegime(char codeRegime) {
        this.codeRegime = codeRegime;
    }

    public String getCodeAs() {
        return codeAs;
    }

    public char getCodeRegime() {
        return codeRegime;
    }

    public LocalDate getDateNaissance() {
        return dateNaissance;
    }

    public void setDateNaissance(LocalDate dateNaissance) {
        this.dateNaissance = dateNaissance;
    }

    public static LinkedHashMap<Integer, M_Etudiant> getRecords(Db_mariadb db) throws SQLException {
        LinkedHashMap<Integer, M_Etudiant> lesEtudiants = new LinkedHashMap<>();
        String sql = "SELECT * FROM FU_ETUDIANT ORDER BY idEtudiant ASC";
        ResultSet res = db.sqlSelect(sql);
        while (res.next()) {
            int cle = res.getInt("idEtudiant");
            String nom = res.getString("nom");
            String prenom = res.getString("prenom");
            LocalDate dateNaissance = res.getDate("dateNaissance").toLocalDate();
            String telephone = res.getString("telephone");
            String mail = res.getString("mail");
            String codePostal = res.getString("codePostal");
            String ville = res.getString("ville");
            String codeClasse = res.getString("codeClasse");
            String codeAs = res.getString("codeAs");
            char codeRegime = res.getString("codeRegime").charAt(0);
            
                M_Etudiant unEtud = new M_Etudiant(db, cle, nom, prenom, dateNaissance, telephone, mail, codePostal, ville, codeClasse, codeAs, codeRegime);
            lesEtudiants.put(cle, unEtud);
        }
        return lesEtudiants;
    }

    @Override
    public String toString() {
        return "M_Etudiant{" + "idEtudiant=" + idEtudiant + ", nom='" + nom + "', prenom='" + prenom + "', dateNaissance='" + dateNaissance +
                "', telephone='" + telephone + "', mail='" + mail + "', codePostal='" + codePostal + "', ville='" + ville + "', codeClasse='" + codeClasse + "', codeAs='" + codeAs + "', codeRegime='" + codeRegime + "'}";
    }

    public static void main(String[] args) throws Exception {
    // Connexion à la base de données
    Db_mariadb maBase = new Db_mariadb(System.getenv("FUTAIE_DB"), System.getenv("FUTAIE_USER"), System.getenv("FUTAIE_PASSWORD"));
    M_Etudiant unEtudiant;

    
        // 1er constructeur
//         unEtudiant = new M_Etudiant(maBase, "Dupont", "Jean", LocalDate.of(2002, 5, 20),
//                "0601020304", "jean.dupont@example.com", "75001", "Paris", "SIO2", "23-24", "E");
//        System.out.println(unEtudiant.toString());
        // 2eme constructeur
//         unEtudiant = new M_Etudiant(maBase,"24" "Dupont", "Martin", LocalDate.of(2001, 7, 09),
//                "0601020304", "Martin.dupont@example.com", "75001", "Paris", "SIO2", "23-24", "Z");
//        System.out.println(unEtudiant.toString());

        // 3eme constructeur
//         unEtudiant = new M_Etudiant(maBase,23);
//        System.out.println(unEtudiant.toString());

        //tests getteurs/setteurs
//        unEtudiant.setNom("muss");
//        System.out.println(unEtudiant.getNom());
//
//        unEtudiant.setPrenom("clem");
//        System.out.println(unEtudiant.getPrenom());
//
//        unEtudiant.setTelephone("0606811419");
//        System.out.println(unEtudiant.getTelephone());
        
        
        //test update
//        unEtudiant.update();
        //test delete
//        unEtudiant.delete();

        //Appel de getRecords
//        LinkedHashMap<Integer, M_Etudiant> lesEtudiants;
//
//        lesEtudiants = M_Etudiant.getRecords(maBase);
//        
//        //Parcourir le dictionnaire pour afficher son contenu
//        for (Integer uneCle : lesEtudiants.keySet()) {
//            unEtudiant = lesEtudiants.get(uneCle);
//            System.out.println(unEtudiant.toString());
//         }
    }
}
