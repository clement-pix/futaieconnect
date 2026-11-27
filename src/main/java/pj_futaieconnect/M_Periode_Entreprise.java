/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package pj_futaieconnect;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.LinkedHashMap;

public class M_Periode_Entreprise {

    private Db_mariadb db;
    private int idPE;
    private String libelle, codeAs, codeClasse;
    private LocalDate dateDebut, dateFin;

    public M_Periode_Entreprise(Db_mariadb db, int idPE, String libelle, LocalDate dateDebut, LocalDate dateFin, String codeAs, String codeClasse) {
        this.db = db;
        this.idPE = idPE;
        this.libelle = libelle;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.codeAs = codeAs;
        this.codeClasse = codeClasse;
    }

    public M_Periode_Entreprise(Db_mariadb db, String libelle, LocalDate dateDebut, LocalDate dateFin, String codeAs, String codeClasse) throws SQLException {
        this.db = db;
        this.libelle = libelle;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.codeAs = codeAs;
        this.codeClasse = codeClasse;

        db.executer("INSERT INTO FU_PERIODE_ENTREPRISE (libelle, dateDebut, dateFin, codeAs, codeClasse) VALUES (?, ?, ?, ?, ?)", libelle, dateDebut, dateFin, codeAs, codeClasse);
    }

    public M_Periode_Entreprise(Db_mariadb db, int idPE) throws SQLException {
        String sql = "SELECT * FROM FU_PERIODE_ENTREPRISE WHERE idPE = " + idPE;
        this.db = db;
        this.idPE = idPE;
        ResultSet res = db.sqlSelect(sql);
        if (res.first()) {
            this.libelle = res.getString("libelle");
            this.dateDebut = res.getDate("dateDebut").toLocalDate();
            this.dateFin = res.getDate("dateFin").toLocalDate();
            this.codeAs = res.getString("codeAs");
            this.codeClasse = res.getString("codeClasse");
        }

    }

    public int getIdPE() {
        return idPE;
    }

    public void setIdPE(int idPE) {
        this.idPE = idPE;
    }

    public String getLibelle() {
        return libelle;
    }

    public void setLibelle(String libelle) {
        this.libelle = libelle;
    }

    public LocalDate getDateDebut() {
        return dateDebut;
    }

    public void setDateDebut(LocalDate dateDebut) {
        this.dateDebut = dateDebut;
    }

    public LocalDate getDateFin() {
        return dateFin;
    }

    public void setDateFin(LocalDate dateFin) {
        this.dateFin = dateFin;
    }

    public String getCodeAs() {
        return codeAs;
    }

    public void setCodeAs(String codeAs) {
        this.codeAs = codeAs;
    }

    public String getCodeClasse() {
        return codeClasse;
    }

    public void setCodeClasse(String codeClasse) {
        this.codeClasse = codeClasse;
    }

    public void update() throws SQLException {
        db.executer("UPDATE FU_PERIODE_ENTREPRISE SET libelle=?, dateDebut=?, dateFin=?, codeAs=?, codeClasse=? WHERE idPE=?", libelle, dateDebut, dateFin, codeAs, codeClasse, idPE);
    }

    public void delete() throws SQLException {
        String sql = "DELETE FROM FU_PERIODE_ENTREPRISE WHERE idPE = " + idPE + ";";
        db.sqlExec(sql);
    }

    public static LinkedHashMap<Integer, M_Periode_Entreprise> getRecords(Db_mariadb db) throws SQLException {
        LinkedHashMap<Integer, M_Periode_Entreprise> lesPeriodes = new LinkedHashMap<>();
        String sql = "SELECT * FROM FU_PERIODE_ENTREPRISE ORDER BY idPE ASC";
        ResultSet res = db.sqlSelect(sql);
        while (res.next()) {
            int cle = res.getInt("idPE");
            String libelle = res.getString("libelle");
            LocalDate dateDebut = res.getDate("dateDebut").toLocalDate();
            LocalDate dateFin = res.getDate("dateFin").toLocalDate();
            String codeAs = res.getString("codeAs");
            String codeClasse = res.getString("codeClasse");

            M_Periode_Entreprise unePeriode = new M_Periode_Entreprise(db, cle, libelle, dateDebut, dateFin, codeAs, codeClasse);
            lesPeriodes.put(cle, unePeriode);
        }
        return lesPeriodes;
    }

    @Override
    public String toString() {
        return "M_Periode_Entreprise{" + "idPE=" + idPE + ", libelle='" + libelle + "', dateDebut='" + dateDebut + "', dateFin='" + dateFin
                + "', codeAs='" + codeAs + "', codeClasse='" + codeClasse + "'}";
    }

    public static void main(String[] args) throws Exception {
        // Connexion à la base de données
        Db_mariadb maBase = new Db_mariadb(System.getenv("FUTAIE_DB"), System.getenv("FUTAIE_USER"), System.getenv("FUTAIE_PASSWORD"));
        M_Periode_Entreprise unePeriode;
    
    
    // 1er constructeur
//    unePeriode = new M_Periode_Entreprise(maBase, "stage en entreprise", LocalDate.of(2023, 9, 20), LocalDate.of(2023, 11, 15), "23-24", "SIO2");
//        System.out.println(unePeriode.toString());

    // 2eme constructeur
//    unePeriode = new M_Periode_Entreprise(maBase, 1, "stage en entreprise", LocalDate.of(2023, 9, 20), LocalDate.of(2023, 11, 15), "23-24", "SIO1");
//    System.out.println (unePeriode.toString());
    // 3eme constructeur
//            unePeriode = new M_Periode_Entreprise(maBase, 1);
//        System.out.println(unePeriode.toString());

    //tests getteurs/setteurs
    }
}
